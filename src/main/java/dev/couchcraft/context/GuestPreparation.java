package dev.couchcraft.context;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class GuestPreparation {
	private static final MethodHandle PREPARE = findHook();
	private static PlayerContext prepared;
	private static final java.util.List<PlayerContext> PLAYERS = Couch.contexts();

	private GuestPreparation() {}

	private static MethodHandle findHook() {
		if (!FabricLoader.getInstance().isModLoaded("iris")) return null;
		try {
			Class<?> type = Class.forName("net.irisshaders.iris.pipeline.PipelineManager");
			return MethodHandles.publicLookup().findStatic(type, "prepareGuest", MethodType.methodType(void.class));
		} catch (ReflectiveOperationException ignored) {
			return null;
		}
	}

	public static void release(PlayerContext player) {
		if (prepared == player) prepared = null;
		JoinLoad.forget(player.profileId);
	}

	public static void tick(Minecraft minecraft) {
		if (PREPARE == null || !Couch.isSplit() || minecraft.level == null || Couch.isGuestActive()) return;
		if (prepared != null && prepared.profile == null) return;
		PlayerContext next = null;
		long now = System.nanoTime() / 1_000_000L;
		for (int i = 1; i < PLAYERS.size(); i++) {
			PlayerContext player = PLAYERS.get(i);
			if (player.profile == null) {
				if (next == null) next = player;
			} else if (player.player() == null || !JoinLoad.ready(player.profileId, now)
					|| !ViewWork.settled(player.slot, now)) return;
		}
		if (next == null || JoinLoad.frameTime(now) > 40 || !ViewWork.settled(0, now)) return;
		prepared = next;
		try (var ignored = Couch.enter(next)) {
			PREPARE.invokeExact();
		} catch (Throwable failure) {
			if (failure instanceof Error error) throw error;
			com.mojang.logging.LogUtils.getLogger().warn("Guest preparation failed, deferring to login", failure);
		}
	}
}
