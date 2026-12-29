package dev.couchcraft.render;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

/** Render thread only. GPU atlas and original images remain usable at every distance. */
public final class MipCache {
    public interface Entry {
        long lastUpload();
        long discardCopies();
    }

    private static final ArrayDeque<WeakReference<Entry>> pending = new ArrayDeque<>();
    private static final long SECOND = 1_000_000_000L;
    private static final long GRACE = Math.clamp(Long.getLong("couchcraft.mipSeconds", 120), 5, 600) * SECOND;
    private static long nextScan, released, reportAt;
    private static final boolean PROFILE = Boolean.getBoolean("couchcraft.mipStats");

    public static void add(Entry sprite) {
        pending.addLast(new WeakReference<>(sprite));
    }

    public static void tick() {
        if (pending.isEmpty()) return;
        long now = System.nanoTime();
        if (now < nextScan) return;
        nextScan = now + SECOND / 20;
        // Bound both the time and the bytes retired in one tick, including after a long pause.
        long bytes = 0;
        int count = Math.min(64, pending.size());
        for (int i=0; i<count && bytes < 1024*1024; i++) {
            var ref = pending.removeFirst();
            Entry sprite = ref.get();
            if (sprite == null || sprite.lastUpload() == 0) continue;
            if (now - sprite.lastUpload() < GRACE) pending.addLast(ref);
            else bytes += sprite.discardCopies();
            if (System.nanoTime() - now > 300_000) break;
        }
        released += bytes;
        if (PROFILE && (now > reportAt || pending.isEmpty())) {
            System.out.println("MipCache pending=" + pending.size() + " releasedBytes=" + released);
            reportAt = now + 5*SECOND;
        }
    }
}
