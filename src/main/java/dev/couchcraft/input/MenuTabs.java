package dev.couchcraft.input;

import dev.couchcraft.mixin.TabAccess.*;
import java.util.ArrayList;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.tabs.TabNavigationBar;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;

/** Use vanilla selection callbacks, including recipe filters and server advancement notifications. */
public final class MenuTabs {
    public static void move(Screen screen,int step){
        if(screen instanceof dev.couchcraft.gui.AvatarProfiles profiles){profiles.cycle(step);return;}
        if(screen instanceof dev.couchcraft.gui.LookScreen editor){editor.turn(step);return;}
        if(screen instanceof Progress a){
            var tabs=new ArrayList<>(a.couchcraft$tabs().values());
            if(tabs.isEmpty())return;
            int next=Math.floorMod(tabs.indexOf(a.couchcraft$current())+step,tabs.size());
            a.couchcraft$progress().setSelectedTab(tabs.get(next).getRootAdvancement(),true);
        }else if(screen instanceof AbstractRecipeBookScreen<?> inventory){
            var book=((Inventory)screen).couchcraft$book();
            if(!book.isVisible()){
                book.toggleVisibility();
                inventory.updateScreenPositions();
            }
            cycle(((Book)book).couchcraft$bar(),step);
        }else{
            for(var child:screen.children())if(child instanceof TabNavigationBar bar && bar.isVisible()){
                cycle(bar,step);
                break;
            }
        }
    }
    private static void cycle(TabNavigationBar bar,int step){
        if(bar==null)return;
        var buttons=bar.children();
        int current=buttons.indexOf(bar.currentTabButton());
        for(int d=1;d<=buttons.size();d++){
            int next=Math.floorMod(current+d*step,buttons.size());
            if(buttons.get(next) instanceof TabButton b && b.isActive() && b.isVisible()){
                bar.selectTab(next,true);
                return;
            }
        }
    }
}
