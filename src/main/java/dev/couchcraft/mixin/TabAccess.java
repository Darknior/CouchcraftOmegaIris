package dev.couchcraft.mixin;

import java.util.Map;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.advancements.*;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.multiplayer.ClientAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

public interface TabAccess {
    @Mixin(AbstractRecipeBookScreen.class)
    interface Inventory {
        @Accessor("recipeBookComponent") RecipeBookComponent<?> couchcraft$book();
    }
    @Mixin(RecipeBookComponent.class)
    interface Book {
        @Accessor("tabBar") TabNavigationBar couchcraft$bar();
    }
    @Mixin(AdvancementsScreen.class)
    interface Progress {
        @Accessor("tabs") Map<AdvancementHolder,AdvancementTab> couchcraft$tabs();
        @Accessor("selectedTab") AdvancementTab couchcraft$current();
        @Accessor("advancements") ClientAdvancements couchcraft$progress();
    }
}
