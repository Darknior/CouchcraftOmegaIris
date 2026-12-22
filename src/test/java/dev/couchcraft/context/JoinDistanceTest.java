package dev.couchcraft.context;

public final class JoinDistanceTest {
	private static void expect(int expected, int actual) {
		if (actual != expected) throw new AssertionError(actual + " != " + expected);
	}

	public static void main(String[] args) {
		JoinDistance fast = new JoinDistance(32, 0);
		JoinDistance slow = new JoinDistance(32, 0);
		for (int step = 0; step <= 6; step++) {
			expect(8 + step * 4, fast.update(32, step * 550, 16, 20));
		}
		expect(8, slow.update(32, 950, 16, 55));
		expect(12, slow.update(32, 1900, 60, 55));
		expect(16, slow.update(32, 2450, 16, 20));
		expect(32, slow.update(32, 12000, 120, 80));
		expect(6, new JoinDistance(6, 0).update(6, 0, 16, 20));
		expect(11, new JoinDistance(11, 0).update(11, 950, 30, 40));

		JoinDistance changed = new JoinDistance(32, 0);
		expect(16, changed.update(16, 500, 33, 40));
		expect(32, changed.update(32, 600, 33, 40));
	}
}
