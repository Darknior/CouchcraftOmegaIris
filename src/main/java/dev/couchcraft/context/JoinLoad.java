package dev.couchcraft.context;

public final class JoinLoad {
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
