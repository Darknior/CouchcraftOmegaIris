package dev.couchcraft.render;

import dev.couchcraft.context.Couch;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import java.lang.ref.WeakReference;

public final class Enclosure {
    private static final Enclosure[] views = { new Enclosure(), new Enclosure(), new Enclosure(), new Enclosure() };
    private final CameraProbe probe = new CameraProbe();
    private WeakReference<Object> level = new WeakReference<>(null);
    private volatile long expiry;
    private long position;
    private boolean enclosed;

    private int frameMode;

    private static Enclosure current() {
        var ctx = Couch.current();
        int slot = ctx == null ? 0 : ctx.slot;
        return slot >= 0 && slot < views.length ? views[slot] : null;
    }

    // Freeze the decision across the shadow pass and every shader in this view.
    public static void begin(boolean supported) {
        var view = current();
        if (view != null) view.frameMode = supported ? view.mode() : 0;
    }

    public static int uniform() {
        var view = current();
        return view == null ? 0 : view.frameMode;
    }

    private int mode() {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer == null) return 0;
        var camera = mc.gameRenderer.mainCamera();
        if (camera == null) return 0;
        long now = System.nanoTime();
        long key = camera.blockPosition().asLong();
        if (expiry == 0 || now >= expiry || position != key || level.get() != mc.level) {
            if (level.get() != mc.level) level = new WeakReference<>(mc.level);
            position = key;
            expiry = now + 150_000_000L;
            enclosed = probe.enclosed(mc.level, camera);
        }
        return enclosed ? 1 : 0;
    }

    public static void invalidate(BlockPos pos) {
        for (var view : views) {
            if (view.expiry != 0 && pos.distManhattan(BlockPos.of(view.position)) <= 48) view.expiry = 0;
        }
    }
}
