package dev.couchcraft.input;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Inventory;

/** One instance per viewport. Releasing in the dead zone cancels the gesture. */
public final class HotbarWheel {
    private static final int COUNT = Inventory.getSelectionSize();
    private static final double STEP = 2 * Math.PI / COUNT;
    private Gamepad owner;
    private int choice = -1;

    static int sector(float x, float y) {
        if (x*x + y*y < .16f) return -1;
        return Math.floorMod((int)Math.round(Math.atan2(x, -y) / STEP), COUNT);
    }

    public void cancel() {
        owner = null;
        choice = -1;
    }

    boolean update(Gamepad pad, Inventory inventory) {
        if (pad != owner) cancel();
        if (pad.pressed(Gamepad.DPAD_LEFT)) owner = pad;
        if (owner == null) return false;
        if (pad.held(Gamepad.B) || pad.held(Gamepad.BACK) || pad.held(Gamepad.START)) {
            cancel();
            return !pad.held(Gamepad.START);
        }
        if (!pad.held(Gamepad.DPAD_LEFT)) {
            if (choice >= 0 && pad.released(Gamepad.DPAD_LEFT)) inventory.setSelectedSlot(choice);
            cancel();
        } else {
            choice = sector(pad.rightX(), pad.rightY());
        }
        return true;
    }

    public void draw(GuiGraphicsExtractor g, Minecraft mc, int color) {
        if (owner == null || mc.player == null || mc.gui.screen() != null) return;
        var inventory = mc.player.getInventory();
        int cx = g.guiWidth()/2, cy = g.guiHeight()/2;
        float scale = Math.min(1.25f, Math.min(cx / 78f, cy / 76f));
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale);
        for (int i=0; i<COUNT; i++) {
            int x = (int)Math.round(46*Math.sin(i*STEP));
            int y = (int)Math.round(-46*Math.cos(i*STEP));
            boolean active = choice == i;
            g.fill(x-13,y-13,x+13,y+13,active ? color : 0xe50b1421);
            g.outline(x-13,y-13,26,26,active ? -1 : i == inventory.getSelectedSlot() ? color : 0x808594a9);
            var stack = inventory.getItem(i);
            if (stack.isEmpty()) g.centeredText(mc.font, ""+(i+1),x,y-4,0xffb7bfcc);
            else g.item(stack,x-8,y-8);
        }
        g.fill(-23,-10,23,10,0xdb101820);
        g.centeredText(mc.font, choice < 0 ? "RS" : ""+(choice+1),0,-4,-1);
        if (choice >= 0 && !inventory.getItem(choice).isEmpty()) {
            String name = mc.font.plainSubstrByWidth(inventory.getItem(choice).getHoverName().getString(), 148);
            g.centeredText(mc.font,name,0,61,-1);
        }
        g.pose().popMatrix();
    }
}
