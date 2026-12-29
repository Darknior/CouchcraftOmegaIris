package dev.couchcraft.net;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.client.multiplayer.LevelLoadTracker;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import net.minecraft.server.network.EventLoopGroupHolder;
import org.jspecify.annotations.Nullable;

public final class GuestConnector {
	private static final Map<IntegratedServer, SocketAddress> MEMORY_ADDRESSES = new WeakHashMap<>();

	private GuestConnector() {
	}

	public static @Nullable InetSocketAddress lanTarget(Minecraft mc) {
		var listener = mc.getConnection();
		if (listener == null || !mc.allowsMultiplayer() || mc.hasSingleplayerServer()) return null;
		Connection primary = listener.getConnection();
		if (!primary.isConnected() || !LanProfiles.local(mc, listener.getServerData(), primary.getRemoteAddress())) return null;
		return (InetSocketAddress)primary.getRemoteAddress();
	}

	public static Connection connect(final Minecraft minecraft, final PlayerContext guest) {
		IntegratedServer server = minecraft.getSingleplayerServer();
		if (server != null) {
			SocketAddress address = MEMORY_ADDRESSES.computeIfAbsent(server, s -> s.getConnection().startMemoryChannel());
			Connection connection = Connection.connectToLocalServer(address);
			start(minecraft, guest, connection, null, address.toString(), 0);
			return connection;
		}

		InetSocketAddress peer = lanTarget(minecraft);
		if (peer == null) throw new IllegalStateException("LAN session ended");
		Connection connection = new Connection(PacketFlow.CLIENTBOUND);
		var host = minecraft.getConnection();
		var data = host.getServerData();
		Connection.connect(peer, EventLoopGroupHolder.remote(false), connection).addListener(result ->
			minecraft.execute(() -> {
				if (!result.isSuccess() || guest.isRemoved() || host != minecraft.getConnection() || !peer.equals(lanTarget(minecraft))) {
					if (connection.isConnected()) connection.disconnect(Component.translatable("disconnect.genericReason", "LAN"));
					if (!guest.isRemoved()) Couch.requestRemove(guest);
					return;
				}
				start(minecraft, guest, connection, data, peer.getAddress().getHostAddress(), peer.getPort());
			}));
		return connection;
	}

	private static void start(Minecraft minecraft, PlayerContext guest, Connection connection, @Nullable ServerData data, String host, int port) {
		try (Couch.Scope ignored = Couch.enter(guest)) {
			ClientHandshakePacketListenerImpl listener = new ClientHandshakePacketListenerImpl(
				connection, minecraft, data, null, false, null, status -> {}, new LevelLoadTracker(), null
			);
			connection.initiateServerboundPlayConnection(net.minecraft.network.ServerConnectionDetails.fromIntentPacket(host, port), listener);
			connection.send(new ServerboundHelloPacket(guest.name, guest.profileId));
			// Vanilla ticks a connection that is still logging in through Minecraft.pendingConnection.
			((dev.couchcraft.mixin.access.MinecraftAccessor)minecraft).couchcraft$setPendingConnection(connection);
		}
	}
}
