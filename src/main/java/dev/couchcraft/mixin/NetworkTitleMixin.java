package dev.couchcraft.mixin;

import dev.couchcraft.network.NetworkPlay;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TitleScreen.class)
abstract class NetworkTitleMixin extends Screen {
	protected NetworkTitleMixin(Component title) { super(title); }

	@Inject(method = "createNormalMenuOptions", at = @At("RETURN"))
	private void couchcraft$network(int y, int spacing, CallbackInfoReturnable<Integer> cir) {
		NetworkPlay.reset();
		dev.couchcraft.gui.PartyScreen.reset();
		Button solo = null, multi = null;
		for (var child : children()) {
			if (!(child instanceof Button b) || !(b.getMessage().getContents() instanceof TranslatableContents t)) continue;
			if (t.getKey().equals("menu.singleplayer")) solo = b;
			if (t.getKey().equals("menu.multiplayer")) multi = b;
		}
		if (solo == null || multi == null) return;
		Button play = solo, join = multi;
		int x = play.getX();
		play.setWidth(46);
		play.setMessage(Component.translatable("couchcraft.party.solo"));
		addRenderableWidget(Button.builder(Component.translatable("couchcraft.party.coop"), b ->
			minecraft.gui.setScreen(new dev.couchcraft.gui.PartyScreen(this, () -> play.onPress(null))))
			.bounds(x+49,play.getY(),49,20).build()).active=play.active;
		Button host = addRenderableWidget(Button.builder(NetworkPlay.text("host"), b -> {
			NetworkPlay.host();
			play.onPress(null);
		}).bounds(x + 102, play.getY(), 98, 20).build());
		host.active = join.active && play.active;
		removeWidget(join);
		Button internet = addRenderableWidget(Button.builder(NetworkPlay.text("internet"), b -> {
			NetworkPlay.browse(this, false);
			join.onPress(null);
		}).bounds(x + 102, join.getY(), 98, 20).build());
		internet.active = join.active;
		Button local = addRenderableWidget(Button.builder(NetworkPlay.text("join"), b -> {
			NetworkPlay.browse(this, true);
			join.onPress(null);
		}).bounds(x, join.getY(), 98, 20).build());
		local.active = join.active;
	}
}
