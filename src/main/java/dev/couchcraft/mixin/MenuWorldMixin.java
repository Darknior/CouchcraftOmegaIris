package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.TextureTarget;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.ViewWork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class MenuWorldMixin {
	@Unique private TextureTarget couchcraft$background;
	@Unique private boolean couchcraft$menu, couchcraft$reuse;
	@Unique private static final long couchcraft$interval = 1_000_000_000L / 15;
	@Unique private long couchcraft$next;
	@Unique private Object couchcraft$world;

	// Only gate world extraction. Gui.extractRenderState still sees the real level flag.
	@ModifyExpressionValue(method = "extract", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 0,
		target = "Lnet/minecraft/client/renderer/state/GameRenderState;shouldRenderLevel:Z"))
	private boolean couchcraft$sampleWorld(boolean visible) {
		var view = Couch.current();
		var mc = Minecraft.getInstance();
		var target = ((GameRenderer)(Object)this).mainRenderTarget();
		couchcraft$menu = visible && Couch.isSplit() && view != null && ViewWork.inMenu(view)
			&& mc.gui.overlay() == null && mc.level != null && mc.player != null
			&& target.width > 0 && target.height > 0;
		long now = System.nanoTime();
		couchcraft$reuse = couchcraft$menu && couchcraft$world == mc.level
			&& couchcraft$background != null && target.width == couchcraft$background.width
			&& target.height == couchcraft$background.height && now < couchcraft$next;
		if (couchcraft$menu && !couchcraft$reuse) {
			// Spread background refreshes over four slots, independent of the display rate.
			long offset = view.slot * (couchcraft$interval / 4);
			couchcraft$next = now + couchcraft$interval - Math.floorMod(now - offset, couchcraft$interval);
		}
		return visible && !couchcraft$reuse;
	}

	@ModifyExpressionValue(method = "render", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, ordinal = 2,
		target = "Lnet/minecraft/client/renderer/state/GameRenderState;shouldRenderLevel:Z"))
	private boolean couchcraft$renderWorld(boolean visible) {
		return visible && !couchcraft$reuse;
	}

	// Copy after post-processing and before the GUI, so the cursor and slots never get cached.
	@Inject(method = "render", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/renderer/fog/FogRenderer;endFrame()V"))
	private void couchcraft$menuBackground(CallbackInfo ci) {
		if (!couchcraft$menu) {
			couchcraft$release();
			return;
		}
		var target = ((GameRenderer)(Object)this).mainRenderTarget();
		if (couchcraft$background != null && (target.width != couchcraft$background.width
			|| target.height != couchcraft$background.height)) couchcraft$release();
		if (couchcraft$reuse && couchcraft$background != null) {
			target.copyColorFrom(couchcraft$background);
			return;
		}
		if (couchcraft$background == null) {
			couchcraft$background = new TextureTarget("Couchcraft menu", target.width, target.height,
				target.getColorTexture().getFormat(), null);
		}
		couchcraft$background.copyColorFrom(target);
		couchcraft$world = Minecraft.getInstance().level;
	}

	@Unique
	private void couchcraft$release() {
		if (couchcraft$background != null) couchcraft$background.destroyBuffers();
		couchcraft$background = null;
		couchcraft$world = null;
		couchcraft$next = 0;
	}

	@Inject(method = "close", at = @At("HEAD"))
	private void couchcraft$close(CallbackInfo ci) {
		couchcraft$release();
	}
}
