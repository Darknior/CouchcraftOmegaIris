package dev.couchcraft.mixin;

import dev.couchcraft.CouchConfig;
import dev.couchcraft.context.Couch;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenEntryList.class)
public abstract class DebugCrosshairMixin {
	@Inject(method = "isCurrentlyEnabled", at = @At("HEAD"), cancellable = true)
	private void couchcraft$guestCrosshair(ResourceKey<?> id, CallbackInfoReturnable<Boolean> cir) {
		if (id.equals(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR) && Couch.isGuestActive()
				&& !CouchConfig.get().debugPerPlayer) cir.setReturnValue(false);
	}
}
