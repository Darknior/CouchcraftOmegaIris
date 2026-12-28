package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.couchcraft.context.Couch;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Limit only the optional cloth pass. Vanilla draws flags outside the budget. */
@Mixin(value = BannerRenderer.class, priority = 1100)
abstract class BannerBudgetMixin {
    @Unique private LongOpenHashSet couchcraft$near;
    @Unique private long couchcraft$until;
    @Unique private int couchcraft$range;

    @Unique private static final java.lang.reflect.Field couchcraft$radius = couchcraft$lookup();

    @Unique
    private static java.lang.reflect.Field couchcraft$lookup() {
        try {
            var field = Class.forName("net.diebuddies.config.ConfigClient").getField("bannerPhysicsRange");
            return field.getType() == double.class && java.lang.reflect.Modifier.isStatic(field.getModifiers())
                && !java.lang.reflect.Modifier.isFinal(field.getModifiers()) ? field : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    @com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/BannerBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/BannerRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V")
    private void couchcraft$budget(net.minecraft.world.level.block.entity.BannerBlockEntity entity,
            net.minecraft.client.renderer.blockentity.state.BannerRenderState state, float tick,
            net.minecraft.world.phys.Vec3 camera,
            net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay overlay,
            Operation<Void> original) throws IllegalAccessException {
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (dev.couchcraft.render.FrameGeometry.FIXED_CLOTH || couchcraft$radius == null || mc.player == null || !mc.isSameThread()) {
            original.call(entity, state, tick, camera, overlay);
            return;
        }
        if (couchcraft$near == null) {
            couchcraft$near = new LongOpenHashSet(132);
            couchcraft$range = 12;
        }
        var pos = entity.getBlockPos();
        double distance = mc.player.blockPosition().distSqr(pos);
        long now = System.nanoTime();
        if (couchcraft$until == 0 || now - couchcraft$until >= 0) {
            int count = couchcraft$near.size();

            int budget = 32 / Math.max(1, Couch.contexts().size());
            int range = count > 4*budget ? 2 : count > 2*budget ? 4 : count > budget ? 7 : 12;
            if (range != couchcraft$range && Boolean.getBoolean("couchcraft.traceGeometry")) {
                System.out.println("Couchcraft cloth radius " + range + " near " + count);
            }
            couchcraft$range = range;
            couchcraft$until = now + 500_000_000L;
            couchcraft$near.clear();
        }
        if (distance < 144 && couchcraft$near.size() < 130)
            couchcraft$near.add(BlockPos.asLong(pos.getX(), pos.getY(), pos.getZ()));
        if (distance < couchcraft$range*couchcraft$range) {
            original.call(entity, state, tick, camera, overlay);
            return;
        }
        double prior = couchcraft$radius.getDouble(null);
        if (prior <= couchcraft$range || distance >= prior*prior) {
            original.call(entity, state, tick, camera, overlay);
            return;
        }
        try {
            couchcraft$radius.setDouble(null, couchcraft$range);
            original.call(entity, state, tick, camera, overlay);
        } finally {
            couchcraft$radius.setDouble(null, prior);
        }
    }
}
