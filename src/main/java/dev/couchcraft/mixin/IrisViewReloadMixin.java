package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.couchcraft.context.IrisRebuild;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"net.irisshaders.iris.pipeline.IrisRenderingPipeline",
	"net.irisshaders.iris.pipeline.PipelineManager"}, remap = false)
public abstract class IrisViewReloadMixin {
	@WrapOperation(method = {"beginLevelRendering", "preparePipeline"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/extract/LevelExtractor;allChanged()V"))
	private void couchcraft$viewReload(LevelExtractor level, Operation<Void> original) {
		IrisRebuild.rebuild(() -> original.call(level));
	}
}
