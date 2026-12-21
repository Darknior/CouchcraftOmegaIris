package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.CouchConfig;
import dev.couchcraft.render.CompactDebug;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	// Only intercept a resolved overlay toggle. Vanilla still handles remaps and F3 chords.
	@WrapOperation(method = "keyPress", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/gui/components/debug/DebugScreenEntryList;toggleDebugOverlay()V"))
	private void couchcraft$cycle(DebugScreenEntryList entries, Operation<Void> original) {
		if (!CompactDebug.toggle(entries, CouchConfig.get().compactDebug)) original.call(entries);
	}
}
