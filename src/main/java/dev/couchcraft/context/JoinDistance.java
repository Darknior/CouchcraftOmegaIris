package dev.couchcraft.context;

/** Limits only the initial delivery of chunks. All distances are in chunks, times in milliseconds. */
public final class JoinDistance {
	private static final int INITIAL = 8;
	private static final int STEP = 4;
	private static final int DEADLINE = 12_000;
	private final int target;
	private final long start;
	private long lastStep;
	private int radius;
	private boolean done;

	public JoinDistance(int target, long now) {
		this.target = target;
		start = lastStep = now;
		radius = Math.min(INITIAL, target);
		done = radius == target;
	}

	public int update(int requested, long now, double frameMs, double tickMs) {
		if (done) return requested;
		if (requested != target || now - start >= DEADLINE) {
			done = true;
			return requested;
		}

		long delay = frameMs <= 21 && tickMs <= 38 ? 550
			: frameMs <= 34 && tickMs <= 48 ? 950 : 1_900;
		if (now - lastStep >= delay) {
			radius = Math.min(target, radius + STEP);
			lastStep = now;
			done = radius == target;
		}
		return radius;
	}
}
