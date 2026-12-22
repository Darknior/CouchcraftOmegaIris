package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.logging.LogUtils;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.JoinDistance;
import dev.couchcraft.context.JoinLoad;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkMap.class)
public abstract class GuestTrackingMixin {
	@Unique private static final boolean couchcraft$trace = Boolean.getBoolean("couchcraft.traceJoins");

	// Server thread only. The connection survives respawns and dimension changes.
	@Unique private static final Map<ServerGamePacketListenerImpl, JoinDistance> couchcraft$joins = new WeakHashMap<>();

	@ModifyReturnValue(method = "getPlayerViewDistance", at = @At("RETURN"))
	private int couchcraft$joinRadius(int requested, ServerPlayer player) {
		if (player.connection == null || !player.getUUID().equals(Couch.guestId(player.getGameProfile().name()))) return requested;
		long now = System.nanoTime() / 1_000_000L;
		JoinDistance join = couchcraft$joins.computeIfAbsent(player.connection, key -> new JoinDistance(requested, now));
		int radius = join.update(requested, now, JoinLoad.frameTime(now), player.level().getServer().getCurrentSmoothedTickTime());
		if (radius == requested) JoinLoad.delivered(player.getUUID(), now);
		if (couchcraft$trace
			&& (!(player.getChunkTrackingView() instanceof ChunkTrackingView.Positioned view) || view.viewDistance() != radius)) {
			LogUtils.getLogger().info("[Couchcraft] tracking entity={} radius={}/{}", player.getId(), radius, requested);
		}
		return radius;
	}
}
