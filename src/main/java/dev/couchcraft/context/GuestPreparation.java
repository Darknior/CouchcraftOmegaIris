package dev.couchcraft.context;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

public final class GuestPreparation {
	private static final MethodHandle PREPARE = findHook();
	private static PlayerContext prepared, staged;
	private static long retryAt;
	private static final java.util.List<PlayerContext> PLAYERS = Couch.contexts();

	private GuestPreparation() {}

	private static MethodHandle findHook() {
		if (!FabricLoader.getInstance().isModLoaded("iris")) return null;
		try {
			Class<?> type = Class.forName("net.irisshaders.iris.pipeline.PipelineManager");
			var lookup = MethodHandles.publicLookup();
			try {
				return lookup.findStatic(type, "prepareGuestStep", MethodType.methodType(boolean.class, boolean.class));
			} catch (NoSuchMethodException legacy) {
				return lookup.findStatic(type, "prepareGuest", MethodType.methodType(void.class));
			}
		} catch (ReflectiveOperationException ignored) {
			return null;
		}
	}

	public static void release(PlayerContext player) {
		if (prepared == player) prepared = null;
		if (staged == player) staged = null;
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
		if (next == null || now < retryAt || JoinLoad.frameTime(now) > 40 || !ViewWork.settled(0, now)) return;
		try (var ignored = Couch.enter(next)) {
			if (PREPARE.type().parameterCount() == 0) {
				PREPARE.invokeExact();
			} else {
				boolean build = staged == next;
				if (!(boolean) PREPARE.invokeExact(build)) {
					retryAt = now + 250;
					return;
				}
				if (!build) {
					staged = next;
					retryAt = now + 50;
					if (Boolean.getBoolean("couchcraft.traceJoins"))
						com.mojang.logging.LogUtils.getLogger().info("Staged programs for view {}", next.slot);
					return;
				}
			}
			staged = null;
			prepared = next;
		} catch (Throwable failure) {
			prepared = next;
			if (failure instanceof Error error) throw error;
			com.mojang.logging.LogUtils.getLogger().warn("Guest preparation failed, deferring to login", failure);
		}
	}
}
