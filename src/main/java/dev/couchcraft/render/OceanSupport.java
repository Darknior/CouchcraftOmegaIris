package dev.couchcraft.render;

import net.minecraft.client.Minecraft;

/** Check the selected graphics backend on the render thread, after device creation. */
public final class OceanSupport {
    private static boolean checked;
    public static void check(Minecraft mc) {
        if (checked || mc.level==null || mc.player==null) return;
        checked=true;
        try {
            Class<?> config=Class.forName("net.diebuddies.config.ConfigClient");
            var mode=config.getField("oceanRenderer");
            if (mode.getInt(null)!=1) return;
            boolean supported=false;
            try {
                var renderer=Class.forName("net.diebuddies.render.fft.FftOceanRenderer");
                supported=Boolean.TRUE.equals(renderer.getMethod("supportsFftOcean").invoke(null));
            } finally {
                if (!supported) mode.setInt(null,0);
                com.mojang.logging.LogUtils.getLogger().info("[Couchcraft] Ocean: {}",supported?"FFT":"classic (FFT unavailable)");
            }
        } catch (ClassNotFoundException | NoSuchFieldException absent) {
            // Standard Physics Mod and installations without Physics Pro.
        } catch (ReflectiveOperationException | LinkageError error) {
            com.mojang.logging.LogUtils.getLogger().warn("Ocean capabilities unavailable",error);
        }
    }
}
