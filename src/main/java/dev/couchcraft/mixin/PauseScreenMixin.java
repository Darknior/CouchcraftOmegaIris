package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.context.Couch;
import dev.couchcraft.network.NetworkPlay;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds "Couch Co-op…" to the pause menu, just above Save and Quit. */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
	protected PauseScreenMixin(final Component title) {
		super(title);
	}

	@Inject(
		method = "createPauseMenu",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/network/chat/CommonComponents;disconnectButtonLabel(Z)Lnet/minecraft/network/chat/Component;")
	)
	private void couchcraft$addCouchButton(final CallbackInfo ci, @Local final GridLayout.RowHelper helper) {
		var server = minecraft.getSingleplayerServer();
		boolean host = server != null && !Couch.isGuestActive() && minecraft.allowsMultiplayer();
		helper.addChild(Button.builder(Component.translatable("couchcraft.avatar.title"), b ->
			minecraft.gui.setScreen(new dev.couchcraft.gui.LookScreen(this, Couch.current().localId()))).width(204).build(),2);
		helper.addChild(
			Button.builder(
					Component.translatableWithFallback("couchcraft.screen.open", "Couch Co-op…"),
					button -> this.minecraft.gui.setScreen(new CouchScreen(this))
				)
				.width(host ? 98 : 204)
				.build(),
			host ? 1 : 2
		);
		if (host) {
			var share = Button.builder(NetworkPlay.text(server.isPublished() ? "status" : "open"), button -> {
				minecraft.gui.setScreen(null);
				NetworkPlay.publish(minecraft);
			}).width(98).build();
			if (server.isPublished()) share.setTooltip(Tooltip.create(NetworkPlay.details(server)));
			helper.addChild(share);
		}
	}
}
