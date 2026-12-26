package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.diebuddies.config.ConfigClient", remap = false)
public abstract class PhysicsOceanMixin {
    @Unique private static final MethodHandle couchcraft$pack = couchcraft$findPack();

    @Unique
    private static MethodHandle couchcraft$findPack() {
        try {
            Class<?> iris = Class.forName("net.irisshaders.iris.Iris", false, PhysicsOceanMixin.class.getClassLoader());
            return MethodHandles.publicLookup().findStatic(iris, "getCurrentPackName", MethodType.methodType(String.class));
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @ModifyReturnValue(method = "areOceanPhysicsEnabled()Z", at = @At("RETURN"), require = 0)
    private static boolean couchcraft$keepWater(boolean enabled) {
        if (!enabled || couchcraft$pack == null) return enabled;
        try {
            return !"Derivative.zip".equalsIgnoreCase((String) couchcraft$pack.invokeExact());
        } catch (Throwable ignored) {
            return enabled;
        }
    }
}
