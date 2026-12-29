package dev.couchcraft.mixin;

import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerSkinWidget.class)
public interface SkinModels {
    @Accessor("wideModel") Model.Simple couchcraft$wide();
    @Accessor("slimModel") Model.Simple couchcraft$slim();
    @Accessor("rotationY") void couchcraft$rotate(float angle);
}
