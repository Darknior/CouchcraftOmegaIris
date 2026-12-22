package dev.couchcraft.context;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class JoinLoad {
	private static final ConcurrentHashMap<UUID, Long> complete = new ConcurrentHashMap<>();

	public static void delivered(UUID id, long now) {
		if (!complete.containsKey(id)) complete.put(id, now);
	}

	public static boolean ready(UUID id, long now) {
		Long time = complete.get(id);
		return time != null && now - time >= 750;
	}

	public static void forget(UUID id) {
		complete.remove(id);
	}

	private static volatile long lastFrame;
	private static volatile double averageMs;

	private JoinLoad() {}

	public static void frame(long now) {
		long elapsed = now - lastFrame;
		averageMs = lastFrame == 0 ? 0 : averageMs * 0.875 + Math.min(elapsed, 250) * 0.125;
		lastFrame = now;
	}

	public static double frameTime(long now) {
		return Math.max(averageMs, now - lastFrame);
	}
}
