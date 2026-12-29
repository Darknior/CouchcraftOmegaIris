package dev.couchcraft.input;

import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.gui.LookScreen;
import dev.couchcraft.gui.CouchScreen;
import dev.couchcraft.profile.Looks;
import dev.couchcraft.mixin.access.KeyMappingAccessor;
import java.util.UUID;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

public final class ActionWheel {
    private enum Action {
        ADVANCEMENTS("Progrès",Items.BOOK), VIEW("Caméra",Items.ENDER_EYE),
        CHAT("Discussion",Items.PAPER), SWAP("Changer de main",Items.SHIELD),
        AVATAR("Personnage",Items.LEATHER_CHESTPLATE), COOP("Coop locale",Items.COMPASS),
        PACK("Inventaire",Items.CHEST), STATS("Statistiques",Items.WRITABLE_BOOK),
        COMMAND("Commande",Items.COMMAND_BLOCK), PICK("Sélectionner",Items.GRASS_BLOCK),
        HUD("Interface",Items.SPYGLASS), PHOTO("Capture",Items.PAINTING),
        SMOOTH("Caméra douce",Items.FEATHER), PLAYERS("Joueurs",Items.PLAYER_HEAD),
        REPEAT("Répéter",Items.CRAFTING_TABLE), EMPTY("Libre",Items.AIR);
        final String label;
        final Item icon;
        Action(String label, Item item){this.label=label;icon=item;}
        void run(Minecraft mc,PlayerContext c){
            var o=mc.options;
            if(this==AVATAR){mc.gui.setScreen(new LookScreen(null,c.profileId));return;}
            if(this==COOP){mc.gui.setScreen(new CouchScreen(new net.minecraft.client.gui.screens.PauseScreen(true)));return;}
            if(this==STATS){mc.gui.setScreen(new net.minecraft.client.gui.screens.achievement.StatsScreen(null,mc.player.getStats()));return;}
            if(this==PHOTO){Screenshot.grab(mc,false);return;}
            if(this==HUD){mc.gui.hud.toggle();return;}
            if(this==SMOOTH){o.smoothCamera=!o.smoothCamera;return;}
            KeyMapping mapping=switch(this){
                case ADVANCEMENTS -> o.keyAdvancements;
                case VIEW -> o.keyTogglePerspective;
                case CHAT -> o.keyChat;
                case SWAP -> o.keySwapOffhand;
                case PACK -> o.keyInventory;
                case COMMAND -> o.keyCommand;
                case PICK -> o.keyPickItem;
                case PLAYERS -> o.keyOtherPlayers;
                case REPEAT -> o.keyRepeatRecipeOrTrade;
                default -> null;
            };
            if(mapping!=null){
                var access=(KeyMappingAccessor)mapping;
                access.couchcraft$setClickCount(access.couchcraft$clickCount()+1);
            }
        }
    }
    private final Action[] slots=Action.values();
    private UUID profile;
    private Gamepad owner;
    private int choice=-1,page;
    private boolean edited;
    private static final double STEP=Math.PI/4;
    static int sector(float x,float y){
        if(x*x+y*y<.16f)return -1;
        return Math.floorMod((int)Math.round(Math.atan2(x,-y)/STEP),8);
    }
    public void cancel(){owner=null;choice=-1;edited=false;}
    boolean update(Gamepad pad,Minecraft mc,PlayerContext c){
        if(pad!=owner)cancel();
        if(pad.pressed(Gamepad.DPAD_LEFT)){
            owner=pad;page=0;
            if(!c.profileId.equals(profile)){
                profile=c.profileId;
                var defaults=Action.values();
                for(int i=0;i<slots.length;i++){
                    try{slots[i]=Action.valueOf(Looks.get(profile,"slot"+i,defaults[i].name()));}
                    catch(IllegalArgumentException ex){slots[i]=defaults[i];}
                }
            }
        }
        if(owner==null)return false;
        if(pad.held(Gamepad.B)||pad.held(Gamepad.BACK)||pad.held(Gamepad.START)){
            cancel();return !pad.held(Gamepad.START);
        }
        if(!pad.held(Gamepad.DPAD_LEFT)){
            if(!edited && choice>=0 && pad.released(Gamepad.DPAD_LEFT))slots[8*page+choice].run(mc,c);
            cancel();
        }else{
            if(pad.pressed(Gamepad.RB)||pad.pressed(Gamepad.LB))page=1-page;
            choice=sector(pad.rightX(),pad.rightY());
            if(choice>=0 && (pad.pressed(Gamepad.Y)||pad.pressed(Gamepad.X))){
                int idx=page*8+choice;
                var actions=Action.values();
                slots[idx]=actions[Math.floorMod(slots[idx].ordinal()+(pad.pressed(Gamepad.Y)?1:-1),actions.length)];
                Looks.set(profile,"slot"+idx,slots[idx].name());
                edited=true;
            }
        }
        return true;
    }
    public void draw(GuiGraphicsExtractor g,Minecraft mc,int color){
        if(owner==null||mc.gui.screen()!=null||mc.player==null)return;
        float scale=Math.min(g.guiWidth()/336f,g.guiHeight()/226f);
        g.pose().pushMatrix();g.pose().translate(g.guiWidth()/2f,g.guiHeight()/2f);g.pose().scale(scale);
        g.fill(-166,-111,166,-97,0xe0121923);
        g.centeredText(mc.font,"Relâcher · Choisir    RB · Page    B · Annuler    X/Y · Modifier",0,-108,-1);
        g.blit(GuiPipeline.TEXTURED,Identifier.fromNamespaceAndPath("couchcraft","textures/gui/wheel"+(choice+1)+".png"),-89,-93,0,0,178,178,178,178);
        for(int i=0;i<8;i++){
            int x=(int)Math.round(65*Math.sin(i*STEP)),y=-4-(int)Math.round(65*Math.cos(i*STEP));
            var action=slots[page*8+i];
            if(action==Action.EMPTY)g.centeredText(mc.font,"+",x,y-4,-1);
            else {g.pose().pushMatrix();g.pose().translate(x,y);g.pose().scale(1.42f);g.item(new ItemStack(action.icon),-8,-8);g.pose().popMatrix();}
        }
        g.centeredText(mc.font,"Page "+(page+1)+" / 2",0,-18,0xff93efce);
        g.centeredText(mc.font,choice<0?"Stick droit":slots[page*8+choice].label,0,-5,-1);
        g.centeredText(mc.font,edited?"Enregistré":"← Maintenir",0,8,0xffb0cbd9);
        g.pose().popMatrix();
    }
}
