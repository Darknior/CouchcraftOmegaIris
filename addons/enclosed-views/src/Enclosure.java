package lab.walk;

import dev.couchcraft.context.Couch;
import net.irisshaders.iris.Iris;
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

    public static int uniform() {
        var ctx = Couch.current();
        if (ctx == null || ctx.slot < 0 || ctx.slot >= views.length ||
            !"Cave-TEST.zip".equals(Iris.getCurrentPackName())) return 0;
        return views[ctx.slot].mode();
    }

    private int mode() {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.gameRenderer == null) return 0;
        var camera = mc.gameRenderer.mainCamera();
        if (camera == null) return 0;
        long now = System.nanoTime();
        long key = camera.blockPosition().asLong();
        if (now >= expiry || position != key || level.get() != mc.level) {
            if (level.get() != mc.level) level = new WeakReference<>(mc.level);
            position = key;
            expiry = now + 150_000_000L;
            enclosed = probe.enclosed(mc.level, camera);
        }
        return enclosed ? 3 : 0;
    }

    public static void invalidate(BlockPos pos) {
        for (var view : views) {
            if (view.expiry != 0 && pos.distManhattan(BlockPos.of(view.position)) <= 48) view.expiry = 0;
        }
    }
}
