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
		Button solo = null, multi = null, realms = null;
		for (var child : children()) {
			if (!(child instanceof Button b) || !(b.getMessage().getContents() instanceof TranslatableContents t)) continue;
			if (t.getKey().equals("menu.singleplayer")) solo = b;
			if (t.getKey().equals("menu.multiplayer")) multi = b;
			if (t.getKey().equals("menu.online")) realms = b;
		}
		if (solo == null || multi == null) return;
		Button play = solo, join = multi;
		int x = play.getX();
		String token = minecraft.getUser().getAccessToken();
		boolean offline = token == null || token.length() < 12;
		if (offline && realms != null) removeWidget(realms);
		int w = Math.min(width-18,Math.max(290,Math.max(
            font.width(NetworkPlay.text("menu.host"))+16,
            font.width(NetworkPlay.text("menu.join"))+(offline?16:110))));
		x = (width-w)/2;
		int row=play.getY();
		if (!offline && realms!=null) { realms.setX(x+w-90);realms.setWidth(90);realms.setMessage(Component.literal("Realms")); }
        removeWidget(play);
        addRenderableWidget(Button.builder(NetworkPlay.text("menu.local"),b ->
            minecraft.gui.setScreen(new dev.couchcraft.gui.PartyScreen(this,()->play.onPress(null)).solo()))
            .bounds(x,row,(w-4)/2,20).build()).active=play.active;
		removeWidget(join);
		addRenderableWidget(Button.builder(NetworkPlay.text("menu.online"), b -> {
			NetworkPlay.browse(this, false);
			join.onPress(null);
		}).bounds(x+(w+4)/2,row,(w-4)/2,20).build()).active=join.active;
		addRenderableWidget(Button.builder(NetworkPlay.text("menu.host"), b ->
			minecraft.gui.setScreen(new dev.couchcraft.gui.PartyScreen(this, () -> {
				NetworkPlay.host();
				play.onPress(null);
			}))).bounds(x,row+24,w,20).build()).active=play.active;
		addRenderableWidget(Button.builder(NetworkPlay.text("menu.join"), b -> {
			NetworkPlay.browse(this, true);
			join.onPress(null);
		}).bounds(x,row+48,offline?w:w-94,20).build()).active=join.active;
	}
}
