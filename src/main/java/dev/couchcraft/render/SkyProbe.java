package dev.couchcraft.render;
import java.util.Arrays;

final class SkyProbe {
    enum Cell { WALL, OPEN, SKY, UNKNOWN }
    interface Grid { Cell read(int x, int y, int z); }
    private static final int R = 16, N = R * 2 + 1, P = N * N;
    private static final int[] STEP = {1,-1,N,-N,P,-P};
    private final byte[] seen = new byte[P*N];
    private final int[] queue = new int[4096];
    private byte epoch;

    boolean enclosed(Grid grid, int x, int y, int z) {
        if (++epoch == 0) {
            Arrays.fill(seen, (byte)0);
            epoch = 1;
        }
        int head = 0, tail = 1;
        queue[0] = R * (P + N + 1);
        seen[queue[0]] = epoch;
        while (head < tail) {
            int i = queue[head++];
            int dx = i % N - R, dy = i / N % N - R, dz = i / P - R;
            Cell c = grid.read(x+dx, y+dy, z+dz);
            if (c == Cell.WALL && head > 1) continue;
            if (c != Cell.OPEN || Math.abs(dx)==R || Math.abs(dy)==R || Math.abs(dz)==R) return false;
            for (int step : STEP) {
                int next = i + step;
                if (seen[next] == epoch) continue;
                if (tail == queue.length) return false;
                seen[next] = epoch;
                queue[tail++] = next;
            }
        }
        return true;
    }
}
