package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Options.class)
public abstract class ProfileFovMixin {
	// Options serialization uses the original field. Only redirect reads in a guest's scope.
	@ModifyReturnValue(method = "fov", at = @At("RETURN"))
	private OptionInstance<Integer> couchcraft$profileFov(OptionInstance<Integer> host) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft == null || !minecraft.isSameThread()) return host;
		PlayerContext player = Couch.current();
		if (player == null || player.primary || player.profile == null) return host;
		return player.profile.fieldOfView(host);
	}
}
