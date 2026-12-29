package dev.couchcraft.gui;

import dev.couchcraft.mixin.SkinModels;
import dev.couchcraft.profile.Looks;
import dev.couchcraft.profile.AvatarTexture;
import dev.couchcraft.profile.Wardrobe;
import static dev.couchcraft.profile.Wardrobe.*;
import dev.couchcraft.profile.Profiles;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import static net.minecraft.world.entity.player.PlayerModelPart.*;

public final class LookScreen extends Screen {
    private static String tr(String key){return Component.translatable("couchcraft.avatar."+key).getString();}
    private final String[] cuts={tr("short"),tr("long"),tr("leftSide"),tr("rightSide"),tr("bald")};
    private final String[] outfits={tr("jacket"),tr("overalls"),tr("sailor"),tr("explorer")};
    private final String[] tabs={tr("portrait"),tr("outfit"),tr("layers"),tr("model")};
    private final String[][] colors={
        {"reset","sand","honey","copper","ebony","ivory","cream","peach","clay","bronze","coffee","night","mint","sky","lilac","lime"},
        {"reset","black","brown","blond","silver","ginger","red","gold","white","night","pink","purple","blue","mint","green","hazel"},
        {"reset","blue","green","hazel","purple","red","black","silver","sky","jade","lime","gold","ginger","pink","lilac","white"},
        {"reset","ocean","red","jade","amber","plum","slate","forest","black","white","brown","ginger","pink","mint","lime","sky"}
    };
    private final UUID id;
    private final Screen parent;
    private final String name;
    private long n,code;
    private int mask,tab,skinSlot;
    private final int[] outfitSlots=new int[3];
    private static final int[] SKIN_FIELDS={SKIN,SKIN_SHADE};
    private static final int[][] OUTFIT_FIELDS={{DYE,TRIM},{PANTS,PANTS_TRIM},{SHOES,SOLES}};
    private static final String[] GARMENTS={"jacket","pants","shoes"};
    private final Wardrobe.Variants variants=new Wardrobe.Variants();
    private HumanoidArm hand;
    private boolean error,back;
    private int x,y;
    private AvatarWidget model;

    public LookScreen(Screen parent,UUID id) {
        super(Component.literal(tr("title")));
        var mc=Minecraft.getInstance();
        this.id=id;
        this.parent=parent;
        name=Profiles.all().stream().filter(p->id.equals(p.id())).map(p->p.name()).findFirst()
            .orElse(mc.getUser().getName());
        n=Looks.index(id);code=AvatarTexture.editable(id,n);
        mask=Looks.mask(id,Looks.defaults());
        hand=Looks.hand(id,mc.options.mainHand().get());
    }
    private int value(int key){return Wardrobe.get(code,key);}
    private void update(long next){code=next;n=next;}
    private void change(int key,int delta){update(cycle(code,key,delta));}
    private void base(int delta){
        int next=Math.floorMod(value(CUT)+delta,NAMES.length);
        update(preset(next,value(BUILD)==1));
    }
    public void turn(int step){
        tab=Math.floorMod(tab+step,tabs.length);
        rebuildWidgets();
    }
    private Button button(String text,int dx,int dy,int w,Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text),b->action.run())
            .bounds(x+dx,y+dy,w,18).build());
    }
    private void row(int row,Runnable prev,Runnable next) {
        button("<",103,39+row*21,19,prev);
        button(">",277,39+row*21,19,next);
    }
    private void choice(int row,int key){row(row,()->change(key,-1),()->change(key,1));}
    private String skinLabel(){
        return tr(skinSlot==0?"skin":"shadow")+"  "+(skinSlot+1)+"/2  >";
    }
    private void colorRow(int row){
        row(row,()->change(palette(tab,row),-1),()->change(palette(tab,row),1));
        if(tab==0){
            addRenderableWidget(Button.builder(Component.literal(skinLabel()),b->{
                skinSlot=1-skinSlot;
                b.setMessage(Component.literal(skinLabel()));
            }).bounds(x+103,y+145,193,18).build());
            return;
        }
        int i=row-1;
        addRenderableWidget(Button.builder(garmentLabel(i),b->{
            outfitSlots[i]=1-outfitSlots[i];
            b.setMessage(garmentLabel(i));
        }).bounds(x+124,y+39+row*21,81,18).build());
    }
    private Component garmentLabel(int i){
        return Component.literal(tr(GARMENTS[i])+" "+(outfitSlots[i]+1)+"/2");
    }
    private void toggle(int row,PlayerModelPart part){
        Runnable flip=()->mask^=part.getMask();
        row(row,flip,flip);
    }
    private void rotate(){
        ((SkinModels)(Object)model).couchcraft$rotate(back?210:30);
    }
    @Override protected void init(){
        x=(width-300)/2;
        y=(height-190)/2;
        model=new AvatarWidget(91,117,()->Looks.preview(id,n),()->mask);
        rotate();
        model.setPosition(x+4,y+15);
        addRenderableWidget(model);
        for(int i=0;i<tabs.length;i++){
            int k=i;
            var b=button(tabs[i],103+i*49,16,47,()->turn(k-tab));
            b.active=i!=tab;
        }
        if(tab==0){
            choice(0,CUT);colorRow(1);choice(2,HAIR);choice(3,EYES);
            button(tr("random"),103,124,193,()->{
                update(variants.next(code));
                mask|=HAT.getMask()|JACKET.getMask()|LEFT_SLEEVE.getMask()|RIGHT_SLEEVE.getMask()
                    |LEFT_PANTS_LEG.getMask()|RIGHT_PANTS_LEG.getMask();
            });
        }else if(tab==1){
            choice(0,OUTFIT);
            for(int i=1;i<=3;i++)colorRow(i);
            toggle(4,CAPE);
        }else if(tab==2){
            toggle(0,LEFT_SLEEVE);toggle(1,RIGHT_SLEEVE);
            toggle(2,LEFT_PANTS_LEG);toggle(3,RIGHT_PANTS_LEG);
            button(tr("show"),103,124,193,()->mask=127);
        }else{
            row(0,()->base(-1),()->base(1));
            choice(1,BUILD);
            Runnable flip=()->hand=hand==HumanoidArm.RIGHT?HumanoidArm.LEFT:HumanoidArm.RIGHT;
            row(2,flip,flip);
        }
        button(tr("rotate"),5,133,89,()->{back=!back;rotate();});
        button(Component.translatable("gui.cancel").getString(),4,170,94,this::onClose);
        button(tr("reset"),103,170,92,()->{n=-1;code=AvatarTexture.editable(id,n);mask=Looks.defaults();hand=minecraft.options.mainHand().get();});
        button(tr("save"),200,170,96,this::save);
    }
    private void save(){
        if(!Looks.save(id,Map.of("look",""+n,"layers",""+mask,"hand",hand.name()))){
            error=true;
            return;
        }
        var c=dev.couchcraft.context.Couch.current();
        if(c!=null && id.equals(c.localId()) && minecraft.player!=null) minecraft.options.broadcastOptions();
        onClose();
    }
    private void label(GuiGraphicsExtractor g,int row,String key,String value){
        int line=y+44+21*row;
        g.text(font,key,x+127,line,0xffdce6ef);
        g.text(font,value,x+272-font.width(value),line,0xff8bf0d0);
    }
    private int palette(int page,int row){
        if(row==1 && page==0)return SKIN_FIELDS[skinSlot];
        if(page==0 && row>=2 && row<=3)return row-1;
        return page==1 && row>=1 && row<=3?OUTFIT_FIELDS[row-1][outfitSlots[row-1]]:-1;
    }
    private int paletteX(){return x+(tab==1?208:182);}
    private int cell(){return tab==1?8:11;}
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean twice){
        double u=event.x()-paletteX(),v=event.y()-y-39;
        if(event.isLeftMouse() && u>=0 && u<8*cell() && v>=0 && v<84 && v%21<19){
            int field=palette(tab,(int)v/21);
            if(field>=0){
                update(Wardrobe.set(code,field,(int)u/cell()+(v%21>=9.5?8:0)));
                return true;
            }
        }
        return super.mouseClicked(event,twice);
    }
    private void swatches(GuiGraphicsExtractor g,int row,String key){
        int field=palette(tab,row);
        int paletteIndex=paletteFor(field);
        int sy=y+39+row*21;
        if(tab==0){
            g.text(font,tr(key),x+125,sy+1,-1);
            g.text(font,tr(colors[paletteIndex][value(field)]),x+125,sy+10,0xff8bf0d0);
        }
        int w=cell()-2;
        for(int i=0;i<16;i++){
            int left=paletteX()+1+i%8*cell(),top=sy+1+i/8*10;
            if(value(field)==i)g.fill(left-1,top-1,left+w+1,top+8,-1);
            g.fill(left,top,left+w,top+7,0xff000000|COLORS[paletteIndex][i]);
            if(i==0){
                g.fill(left,top,left+w/2,top+4,0xffb4bcc7);
                g.fill(left+w/2,top+4,left+w,top+7,0xffb4bcc7);
            }
        }
    }
    private void layer(GuiGraphicsExtractor g,int row,PlayerModelPart part){
        label(g,row,part.getName().getString(),Component.translatable((mask&part.getMask())!=0?"gui.yes":"gui.no").getString());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        g.fill(x-2,y-2,x+302,y+192,0xdb0d1926);
        g.fill(x+4,y+16,x+95,y+132,0xff213749);
        for(int i=0;i<5;i++)g.fill(x+104,y+39+i*21,x+295,y+57+i*21,0xff1a2e3e);
        super.extractRenderState(g);
        g.centeredText(font,tr("title")+"  ·  "+name,width/2,y+2,-1);
        int start=x+103+tab*49;
        g.fill(start,y+33,start+46,y+35,0xff8bf0d0);
        if(tab==0){
            int cut=value(CUT);
            label(g,0,tr("cut"),cut<9?NAMES[cut]:cuts[cut-9]);
            swatches(g,1,"skin");swatches(g,2,"hair");swatches(g,3,"eyes");
        }else if(tab==1){
            int outfit=value(OUTFIT);
            label(g,0,tr("outfit"),outfit<9?NAMES[outfit]:outfits[outfit-9]);
            for(int i=1;i<=3;i++)swatches(g,i,GARMENTS[i-1]);
            layer(g,4,CAPE);
            g.centeredText(font,"1 "+tr("shade")+"   ·   2 "+tr("trim"),x+199,y+151,0xff8bf0d0);
        }else if(tab==2){
            layer(g,0,LEFT_SLEEVE);layer(g,1,RIGHT_SLEEVE);
            layer(g,2,LEFT_PANTS_LEG);layer(g,3,RIGHT_PANTS_LEG);
        }else{
            int base=value(CUT);
            label(g,0,tr("model"),base<9 && code==preset(base,value(BUILD)==1)?NAMES[base]:tr("custom"));
            label(g,1,tr("arms"),tr(value(BUILD)==1?"slim":"wide"));
            label(g,2,tr("main"),hand==HumanoidArm.RIGHT?tr("right"):tr("left"));
            g.centeredText(font,tr("presetHint"),x+199,y+108,0xffced7de);
        }
        String hint=tab==1?"LB / RB   ·   "+tr("capeHint"):"LB / RB   ·   "+tr("tabs");
        if(tab<2)g.centeredText(font,error?tr("failed"):"LB / RB",x+50,y+155,error?0xffff8777:0xffced7de);
        else g.centeredText(font,error?tr("failed"):hint,width/2,y+155,error?0xffff8777:0xffced7de);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
