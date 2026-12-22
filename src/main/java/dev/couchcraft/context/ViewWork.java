package dev.couchcraft.context;

import com.mojang.logging.LogUtils;

/** The render thread samples submissions. Workers only read their lane's published limit. */
public final class ViewWork {
	private static final boolean TRACE = Boolean.getBoolean("couchcraft.traceJoins");
	private static final ViewWork[] lanes = {new ViewWork(), new ViewWork(), new ViewWork(), new ViewWork()};
	private static int capacity, mask;
	private static long nextSample;
	private volatile int limit = Integer.MAX_VALUE;
	private int jobs, weight, share;
	private long lastBusy;

	private ViewWork() {}

	public static ViewWork current() {
		PlayerContext player = Couch.current();
		return lanes[player == null ? 0 : player.slot];
	}

	public static void capacity(int workers) {
		if (capacity != workers) {
			capacity = workers;
			nextSample = 0;
		}
	}

	public void submitted() {
		jobs++;
	}

	public int limit() {
		return limit;
	}

	public static void sample() {
		int active = 0;
		var players = Couch.contexts();
		for (int i = 0; i < players.size(); i++) active |= 1 << players.get(i).slot;
		long now = System.nanoTime() / 1_000_000L;
		if (capacity == 0 || (mask == active && now < nextSample)) return;
		nextSample = now + 150;
		int count = Integer.bitCount(active);
		for (int i = 0; i < lanes.length; i++) {
			ViewWork lane = lanes[i];
			if ((active & (1 << i)) == 0) {
				lane.share = lane.weight = 0;
				lane.lastBusy = 0;
			} else {
				if (lane.jobs >= 12) lane.lastBusy = now;
				lane.weight = lane.jobs >= 48 ? 8 : lane.jobs >= 12 ? 4 : lane.jobs >= 3 ? 2 : 1;
				lane.share = 1;
			}
			lane.jobs = 0;
		}
		// Weighted fair allocation, with one guaranteed worker per live queue.
		for (int n = count; n > 0 && n < capacity; n++) {
			ViewWork best = null;
			for (ViewWork lane : lanes) {
				if (lane.weight > 0 && (best == null || lane.weight * (best.share + 1) > best.weight * (lane.share + 1))) best = lane;
			}
			best.share++;
		}
		boolean changed = active != mask;
		mask = active;
		for (ViewWork lane : lanes) {
			int value = lane.share == 0 ? capacity : lane.share;
			changed |= lane.limit != value;
			lane.limit = value;
		}
		if (changed) {
			synchronized (ViewWork.class) {
				ViewWork.class.notifyAll();
			}
			if (TRACE) LogUtils.getLogger().info("[Couchcraft] terrain workers {} {} {} {}",
				lanes[0].share, lanes[1].share, lanes[2].share, lanes[3].share);
		}
	}

	public static long upload(long estimate, boolean time) {
		if (capacity == 0 || Integer.bitCount(mask) < 2 || estimate <= 0) return estimate;
		int workers = current().limit;
		long budget = time ? Math.min(estimate, 7_000_000L) : estimate;
		return Math.min(estimate, Math.max(time ? 1_000_000L : 262_144L, budget / capacity * workers));
	}
}
