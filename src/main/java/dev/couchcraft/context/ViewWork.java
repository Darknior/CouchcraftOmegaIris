package dev.couchcraft.context;

import com.mojang.logging.LogUtils;

/** Shared scheduling state. Only the render thread reads Couch's list of live views. */
public final class ViewWork {
	private ViewWork() {}

	private static int players = 1;
	private static int capacity;
	private static volatile int limit = Integer.MAX_VALUE;

	public static synchronized void capacity(int workers) {
		if (capacity != workers) {
			capacity = workers;
			update();
		}
	}

	public static synchronized void players(int count) {
		count = Math.max(1, count);
		if (players != count) {
			players = count;
			update();
		}
	}

	private static void update() {
		if (capacity == 0) return;
		limit = Math.max(1, Math.round((float)capacity / players));
		ViewWork.class.notifyAll();
		LogUtils.getLogger().info("[Couchcraft] views={} active terrain workers per view={} capacity={}", players, limit, capacity);
	}

	public static int limit() {
		return limit;
	}
}
