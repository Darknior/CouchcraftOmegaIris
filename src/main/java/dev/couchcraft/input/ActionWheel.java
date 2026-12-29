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
            if(this==AVATAR){mc.gui.setScreen(new LookScreen(null,c.localId()));return;}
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
    static int nextPage(int page,int step){return Math.floorMod(page+step,3);}
    static int sector(float x,float y,int count){
        if(x*x+y*y<.16f)return -1;
        return Math.floorMod((int)Math.round(Math.atan2(x,-y)*count/(2*Math.PI)),count);
    }
    // Only the stick that closed this wheel is reserved, never a guest's pad.
    private Gamepad returning;
    private long closedAt;
    static boolean waitingForCenter(long elapsed,float x,float y,float deadzone){
        return elapsed<1_000_000_000L && (Math.abs(x)>deadzone || Math.abs(y)>deadzone);
    }
    boolean holdsStick(Gamepad pad,long now){
        if(returning==null)return false;
        if(returning!=pad || !waitingForCenter(now-closedAt,pad.rightX(),pad.rightY(),
                dev.couchcraft.CouchConfig.get().stickDeadzone))returning=null;
        return returning!=null;
    }
    public void cancel(){
        if(owner!=null){
            returning=owner;
            closedAt=net.minecraft.util.Util.getNanos();
            holdsStick(owner,closedAt);
        }
        owner=null;choice=-1;edited=false;
    }
    boolean update(Gamepad pad,Minecraft mc,PlayerContext c){
        if(pad!=owner)cancel();
        if(pad.pressed(Gamepad.DPAD_LEFT)){
            returning=null;owner=pad;page=0;
            if(!c.localId().equals(profile)){
                profile=c.localId();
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
            if(!edited && choice>=0 && pad.released(Gamepad.DPAD_LEFT)){
                if(page==0)mc.player.getInventory().setSelectedSlot(choice);
                else slots[8*(page-1)+choice].run(mc,c);
            }
            cancel();
        }else{
            if(pad.pressed(Gamepad.LB))page=nextPage(page,1);
            else if(pad.pressed(Gamepad.RB))page=nextPage(page,-1);
            choice=sector(pad.rightX(),pad.rightY(),page==0?9:8);
            if(page!=0 && choice>=0 && (pad.pressed(Gamepad.Y)||pad.pressed(Gamepad.X))){
                int idx=(page-1)*8+choice;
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
        boolean hot=page==0;
        int count=hot?9:8;
        var inv=mc.player.getInventory();
        g.centeredText(mc.font,hot?"Relâcher · Équiper    LB/RB · Page    B · Annuler":"LB/RB · Page   B · Annuler   X/Y · Modifier   Relâcher · OK",0,-108,-1);
        g.blit(GuiPipeline.TEXTURED,Identifier.fromNamespaceAndPath("couchcraft","textures/gui/"+(hot?"belt":"wheel")+(choice+1)+".png"),-89,-93,0,0,178,178,178,178);
        for(int i=0;i<count;i++){
            double angle=2*Math.PI*i/count;
            int x=(int)Math.round(65*Math.sin(angle)),y=-4-(int)Math.round(65*Math.cos(angle));
            var item=hot?inv.getItem(i):new ItemStack(slots[(page-1)*8+i].icon);
            if(hot && i==inv.getSelectedSlot())g.fill(x-10,y+13,x+10,y+15,color|0xff000000);
            if(item.isEmpty())g.centeredText(mc.font,hot?""+(i+1):"+",x,y-4,-1);
            else {
                g.pose().pushMatrix();g.pose().translate(x,y);g.pose().scale(1.42f);
                g.item(item,-8,-8);
                if(hot)g.itemDecorations(mc.font,item,-8,-8);
                g.pose().popMatrix();
            }
        }
        String label=choice<0?"Stick droit":hot?"Case "+(choice+1):slots[(page-1)*8+choice].label;
        g.centeredText(mc.font,"Page "+(page+1)+" / 3",0,-18,0xff93efce);
        g.centeredText(mc.font,label,0,-5,-1);
        g.centeredText(mc.font,edited?"Enregistré":hot?"Barre rapide":"Raccourcis",0,8,0xffb0cbd9);
        g.pose().popMatrix();
    }
}
