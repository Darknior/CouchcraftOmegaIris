package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.diebuddies.render.fft.VulkanOceanComputeBackend", remap = false)
public abstract class PhysicsFftLimitsMixin {
    @ModifyExpressionValue(method = "unavailableReason", require = 0, at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/vulkan/VkPhysicalDeviceLimits;maxComputeWorkGroupCount(I)I"))
    private static int couchcraft$unsignedGroupLimit(int count) {
        // Vulkan returns uint32_t. Saturate only for the signed minimum comparisons.
        return count < 0 ? Integer.MAX_VALUE : count;
    }
}
