package dev.couchcraft.mixin.access;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MouseHandler.class)
public interface MousePosition {
	@Accessor("xpos") double couchcraft$x();
	@Accessor("ypos") double couchcraft$y();
}
