package dev.couchcraft.input;

public final class HotbarWheelTest {
    public static void main(String[] args) {
        if (HotbarWheel.sector(0, 0) != -1 || HotbarWheel.sector(.2f, -.2f) != -1)
            throw new AssertionError("Stick drift must cancel");
        for (int slot = 0; slot < 9; slot++) {
            for (int offset : new int[]{-19, 0, 19}) {
                double a = Math.toRadians(40 * slot + offset);
                int result = HotbarWheel.sector((float)Math.sin(a), (float)-Math.cos(a));
                if (result != slot) throw new AssertionError(slot + " vs " + result);
            }
        }
    }
}
