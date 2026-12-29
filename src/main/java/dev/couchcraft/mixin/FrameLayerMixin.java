package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.couchcraft.render.FrameGeometry;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStackRenderState.LayerRenderState.class)
abstract class FrameLayerMixin {
    @ModifyExpressionValue(method = "submit", at = @At(value = "FIELD",
        target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;quads:Lnet/minecraft/client/resources/model/geometry/ItemQuads;"))
    private ItemQuads couchcraft$distant(ItemQuads source) {
        return FrameGeometry.DISTANT.get() ? FrameGeometry.distant(source) : source;
    }
}
