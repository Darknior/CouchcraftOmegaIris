package dev.couchcraft.input;

public final class ActionWheelTest {
    public static void main(String[] args) {
        if (ActionWheel.sector(0, 0) != -1 || ActionWheel.sector(.2f, -.2f) != -1)
            throw new AssertionError("Stick drift must cancel");
        for (int slot = 0; slot < 8; slot++) {
            for (int offset : new int[]{-19, 0, 19}) {
                double a = Math.toRadians(45 * slot + offset);
                int result = ActionWheel.sector((float)Math.sin(a), (float)-Math.cos(a));
                if (result != slot) throw new AssertionError(slot + " vs " + result);
            }
        }
    }
}
