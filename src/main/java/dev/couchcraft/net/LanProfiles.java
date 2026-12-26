package dev.couchcraft.net;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

public final class LanProfiles {
	private LanProfiles() {}

	// Batocera can share the entire game directory between PCs.
	private static final class Station {
		static final String ID = load();

		private static String load() {
			Path local = Path.of("/userdata/system/configs");
			Path dir = Files.isDirectory(local) ? local.resolve("bato-minecraft") : FabricLoader.getInstance().getConfigDir();
			Path file = dir.resolve("couchcraft-station.txt");
			try {
				Files.createDirectories(dir);
				if (!Files.exists(file)) Files.writeString(file, UUID.randomUUID().toString(), StandardOpenOption.CREATE_NEW);
				return UUID.fromString(Files.readString(file).trim()).toString().substring(0, 8);
			} catch (IOException | IllegalArgumentException e) {
				LogUtils.getLogger().warn("Cannot persist station ID. LAN names will last one session", e);
				return UUID.randomUUID().toString().substring(0, 8);
			}
		}
	}

	public static boolean local(Minecraft mc, @Nullable ServerData data, SocketAddress address) {
		if (data == null || !data.isLan() || !"0".equals(mc.getUser().getAccessToken())) return false;
		if (!(address instanceof InetSocketAddress peer) || peer.isUnresolved()) return false;
		var ip = peer.getAddress();
		return ip.isSiteLocalAddress() || ip.isLoopbackAddress() || ip.isLinkLocalAddress();
	}

	public static String primary(String name) {
		return name.substring(0, Math.min(7, name.length())) + "_" + Station.ID;
	}

	public static String guest(String name, UUID profile) {
		String id = UUIDUtil.createOfflinePlayerUUID(Station.ID + "_" + profile).toString().substring(0, 8);
		return name.substring(0, Math.min(7, name.length())) + "_" + id;
	}
}
