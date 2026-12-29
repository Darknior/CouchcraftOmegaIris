package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.couchcraft.render.FrameGeometry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemFrameRenderer.class)
abstract class FrameDistanceMixin {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V"))
    private void couchcraft$frame(ItemStackRenderState item, PoseStack pose, SubmitNodeCollector nodes,
            int light, int overlay, int outline, Operation<Void> original, ItemFrameRenderState frame) {
        if (FrameGeometry.FULL_DETAIL) {
            original.call(item, pose, nodes, light, overlay, outline);
            return;
        }
        var previous = FrameGeometry.DISTANT.get();
        FrameGeometry.DISTANT.set(frame.distanceToCameraSq >= 36);
        try {
            original.call(item, pose, nodes, light, overlay, outline);
        } finally {
            FrameGeometry.DISTANT.set(previous);
        }
    }
}
