package dev.couchcraft.gui;

import dev.couchcraft.mixin.SkinModels;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import static net.minecraft.world.entity.player.PlayerModelPart.*;

public final class AvatarWidget extends PlayerSkinWidget {
    private final IntSupplier layers;
    private int previous=-1;

    public AvatarWidget(int w,int h,Supplier<PlayerSkin> skin,IntSupplier layers) {
        super(w,h,Minecraft.getInstance().getEntityModels(),skin);
        this.layers=layers;
    }

    private static void update(ModelPart root,int mask) {
        root.getChild("head").getChild("hat").visible=(mask&HAT.getMask())!=0;
        root.getChild("body").getChild("jacket").visible=(mask&JACKET.getMask())!=0;
        root.getChild("left_arm").getChild("left_sleeve").visible=(mask&LEFT_SLEEVE.getMask())!=0;
        root.getChild("right_arm").getChild("right_sleeve").visible=(mask&RIGHT_SLEEVE.getMask())!=0;
        root.getChild("left_leg").getChild("left_pants").visible=(mask&LEFT_PANTS_LEG.getMask())!=0;
        root.getChild("right_leg").getChild("right_pants").visible=(mask&RIGHT_PANTS_LEG.getMask())!=0;
    }

    @Override protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int mask=layers.getAsInt();
        if(previous!=mask) {
            var models=(SkinModels)(Object)this;
            update(models.couchcraft$wide().root(),mask);
            update(models.couchcraft$slim().root(),mask);
            previous=mask;
        }
        super.extractWidgetRenderState(graphics);
    }
}
