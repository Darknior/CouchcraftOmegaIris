package dev.couchcraft.mixin;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.GuestPreparation;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Couch.class, remap = false)
public abstract class GuestPreparationMixin {
	@Inject(method = "frameStart", at = @At("TAIL"))
	private static void couchcraft$prepare(Minecraft minecraft, CallbackInfo ci) {
		GuestPreparation.tick(minecraft);
	}

	@Inject(method = "removeGuestNow", at = @At("TAIL"))
	private static void couchcraft$release(Minecraft minecraft, PlayerContext player, CallbackInfo ci) {
		GuestPreparation.release(player);
	}
}
