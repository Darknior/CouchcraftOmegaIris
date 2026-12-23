package dev.couchcraft.context;

import com.mojang.logging.LogUtils;

/** The render thread samples submissions. Workers only read their lane's published limit. */
public final class ViewWork {
	private static final java.util.List<PlayerContext> PLAYERS = Couch.contexts();
	private static final boolean TRACE = Boolean.getBoolean("couchcraft.traceJoins");
	private static final ViewWork[] lanes = {new ViewWork(), new ViewWork(), new ViewWork(), new ViewWork()};
	private static int capacity, mask, menus, budget;
	private static long nextSample;
	private volatile int limit = Integer.MAX_VALUE;
	private int jobs, weight, share;
	private boolean backlog;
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

	public void backlog(long queuedNanos) {
		if (queuedNanos >= 2_000_000L) backlog = true;
	}

	public int limit() {
		return limit;
	}

	public static boolean inMenu(PlayerContext view) {
		var player = view.player();
		return player != null && player.isAlive() && player.hurtTime == 0
			&& (view.gui.screen() != null || view.gui.overlay() != null);
	}

	public static void sample() {
		int active = 0, background = 0;
		for (int i = 0; i < PLAYERS.size(); i++) {
			PlayerContext view = PLAYERS.get(i);
			int bit = 1 << view.slot;
			active |= bit;
			if (inMenu(view)) background |= bit;
		}
		if (background == active) background = 0;
		long now = System.nanoTime() / 1_000_000L;
		if (capacity == 0 || (mask == active && menus == background && now < nextSample)) return;
		nextSample = now + 220;
		int count = Integer.bitCount(active);
		// Leave CPU time for simulation and rendering while new terrain is arriving.
		double frameMs = JoinLoad.frameTime(now);
		if (count <= 1 || budget == 0 || budget > capacity) budget = capacity;
		else if (frameMs > 28) budget = Math.max(Math.min(capacity, count + 1), budget - 1);
		else if (frameMs < 21) budget = Math.min(capacity, budget + 1);
		int playing = count - Integer.bitCount(background);
		int floor = budget >= count + playing ? 2 : 1;
		menus = background;
		for (int i = 0; i < lanes.length; i++) {
			ViewWork lane = lanes[i];
			if ((active & (1 << i)) == 0) {
				lane.share = lane.weight = 0;
				lane.lastBusy = 0;
			} else {
				if (lane.backlog || lane.jobs >= 12) lane.lastBusy = now;
				lane.weight = lane.backlog || lane.jobs >= 48 ? 8 : lane.jobs >= 12 ? 4 : lane.jobs >= 3 ? 2 : 1;
				if ((background & (1 << i)) != 0) {
					lane.weight = 0;
					lane.share = 1;
				} else {
					lane.share = floor;
				}
			}
			lane.jobs = 0;
			lane.backlog = false;
		}
		// Weighted fair allocation, with a guaranteed minimum per live queue.
		for (int n = count + playing * (floor - 1); n > 0 && n < budget; n++) {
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

	public static boolean settled(int slot, long now) {
		ViewWork lane = lanes[slot];
		return !lane.backlog && lane.jobs < 12 && now - lane.lastBusy >= 660;
	}

	public static long upload(long estimate, boolean time) {
		if (capacity == 0 || Integer.bitCount(mask) < 2 || estimate <= 0) return estimate;
		int workers = current().limit;
		long budget = time ? Math.min(estimate, 8_000_000L) : estimate;
		return Math.min(estimate, Math.max(time ? 1_000_000L : 262_144L, budget / capacity * workers));
	}
}
