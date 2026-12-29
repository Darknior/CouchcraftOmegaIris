package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.net.LanProfiles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.login.ServerboundHelloPacket;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.gui.screens.ConnectScreen$1")
abstract class LanNameMixin {
	@Shadow @Final private ServerData val$server;

	// Shared installations can use the same local name. Scope the alias to outgoing LAN play.
	@WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;send(Lnet/minecraft/network/protocol/Packet;)V"))
	private void couchcraft$localName(Connection connection, Packet<?> packet, Operation<Void> send) {
		if (packet instanceof ServerboundHelloPacket hello && LanProfiles.local(Minecraft.getInstance(), val$server, connection.getRemoteAddress())) {
			var leader = dev.couchcraft.gui.PartyScreen.leader(val$server);
            String name = leader==null ? LanProfiles.primary(hello.name()) : LanProfiles.guest(leader.name(),leader.id());
			packet = new ServerboundHelloPacket(name, UUIDUtil.createOfflinePlayerUUID(name));
		}
		send.call(connection, packet);
	}
}
