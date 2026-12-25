package dev.couchcraft.network;

import dev.couchcraft.context.Couch;
import java.net.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer.MultiplayerScope;
import net.minecraft.util.HttpUtil;

public final class NetworkPlay {
	private static boolean hosting, lan;
	private static Screen parent;

	public static Component text(String key, Object... args) {
		return Component.translatable("couchcraft.network." + key, args);
	}

	public static void reset() {
		hosting = false;
		parent = null;
	}

	public static void host() {
		hosting = true;
	}

	public static void browse(Screen title, boolean local) {
		parent = title;
		lan = local;
	}

	// Let Minecraft handle its multiplayer restrictions and safety prompt first.
	public static Screen route(Screen next) {
		if (parent == null || !(next instanceof JoinMultiplayerScreen)) return next;
		Screen previous = parent;
		parent = null;
		return new Browser(previous, lan);
	}

	public static void tick(Minecraft mc) {
		if (!hosting || mc.player == null || mc.getConnection() == null || mc.gui.screen() != null || Couch.isGuestActive()) return;
		hosting = false;
		if (mc.getSingleplayerServer() != null) publish(mc);
	}

	public static void publish(Minecraft mc) {
		IntegratedServer server = mc.getSingleplayerServer();
		if (server == null || mc.player == null || Couch.isGuestActive() || !mc.allowsMultiplayer()) return;
		if (!server.isPublished()) {
			String old = server.getMotd();
			try {
				server.setMotd(server.getWorldData().getLevelName().replace("[/MOTD]", ""));
				if (!server.publishServer(MultiplayerScope.LAN, false, HttpUtil.getAvailablePort())) {
					mc.player.sendSystemMessage(text("failure"));
					return;
				}
			} finally {
				if (!server.isPublished()) server.setMotd(old);
			}
		}
		mc.player.sendSystemMessage(details(server));
	}

	public static Component details(IntegratedServer server) {
		List<String> addresses = new ArrayList<>();
		try {
			for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
				if (!nic.isUp() || nic.isLoopback()) continue;
				for (InetAddress ip : Collections.list(nic.getInetAddresses())) {
					if (ip instanceof Inet4Address && ip.isSiteLocalAddress())
						addresses.add(ip.getHostAddress() + ":" + server.getPort());
				}
			}
		} catch (SocketException ignored) {}
		return text("active", server.getWorldData().getLevelName(),
			addresses.isEmpty() ? "Port " + server.getPort() : String.join(" / ", addresses));
	}
}
