package dev.couchcraft.gui;

import dev.couchcraft.mixin.SkinModels;
import dev.couchcraft.profile.Looks;
import dev.couchcraft.profile.AvatarTexture;
import dev.couchcraft.profile.Wardrobe;
import dev.couchcraft.profile.Details;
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
    private long n,code,extra;
    private int mask,tab;
    private final int[] slots=new int[5];
    private final Button[] switches=new Button[5];
    private final Button[][] arrows=new Button[5][2];
    private static final String[] PARTS={"skin","hair","jacket","pants","shoes"};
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
        extra=Looks.accents(id);n=Looks.index(id);code=AvatarTexture.editable(id,n);
        mask=Looks.mask(id,Looks.defaults());
        hand=Looks.hand(id,mc.options.mainHand().get());
    }
    private int value(int key){return Details.value(code,extra,key);}
    private void update(long next){
        if(value(CUT)!=get(next,CUT))slots[0]=slots[1]=0;
        if(value(OUTFIT)!=get(next,OUTFIT))slots[2]=slots[3]=slots[4]=0;
        code=next;n=next;
        refresh();
    }
    private void pick(int key,int v){
        if(key>=Details.SKIN3){
            extra=Details.setExtra(extra,key,v);
            n=code;
        }else update(Wardrobe.set(code,key,v));
    }
    private void change(int key,int delta){
        if(key<0)return;
        if(key>=Details.SKIN3)pick(key,Math.floorMod(value(key)+delta,16));
        else update(cycle(code,key,delta));
    }
    private void base(int delta){
        int next=Math.floorMod(value(CUT)+delta,NAMES.length);
        extra=0;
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
    private void refresh(){
        for(int i=0;i<switches.length;i++){
            Button b=switches[i];
            if(b==null)continue;
            int count=Details.count(code,i);
            if(slots[i]>=count)slots[i]=0;
            b.active=count>1;
            for(var arrow:arrows[i])arrow.active=count>0;
            b.setMessage(Component.literal(tr(PARTS[i])+(count>1?" "+(slots[i]+1)+"/"+count:"")));
        }
    }
    private void colorRow(int row){
        int group=(tab==0?0:2)+row-1;
        int top=39+row*21;
        arrows[group][0]=button("<",103,top,19,()->change(palette(tab,row),-1));
        arrows[group][1]=button(">",277,top,19,()->change(palette(tab,row),1));
        switches[group]=button("",124,39+row*21,81,()->{
            int count=Details.count(code,group);
            if(count<2)return;
            slots[group]=(slots[group]+1)%count;
            refresh();
        });
        refresh();
    }
    private void toggle(int row,PlayerModelPart part){
        Runnable flip=()->mask^=part.getMask();
        row(row,flip,flip);
    }
    private void rotate(){
        ((SkinModels)(Object)model).couchcraft$rotate(back?210:30);
    }
    @Override protected void init(){
        java.util.Arrays.fill(switches,null);
        x=(width-300)/2;
        y=(height-190)/2;
        model=new AvatarWidget(91,117,()->Looks.preview(id,n,extra),()->mask);
        rotate();
        model.setPosition(x+4,y+15);
        addRenderableWidget(model);
        for(int i=0;i<tabs.length;i++){
            int k=i;
            var b=button(tabs[i],103+i*49,16,47,()->turn(k-tab));
            b.active=i!=tab;
        }
        if(tab==0){
            choice(0,CUT);colorRow(1);colorRow(2);choice(3,EYES);
            button(tr("random"),103,124,193,()->{
                extra=0;update(variants.next(code));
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
        button(tr("reset"),103,170,92,()->{extra=0;update(AvatarTexture.editable(id,-1));n=-1;mask=Looks.defaults();hand=minecraft.options.mainHand().get();});
        button(tr("save"),200,170,96,this::save);
    }
    private void save(){
        if(!Looks.save(id,Map.of("look",""+n,"accents",""+extra,"layers",""+mask,"hand",hand.name()))){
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
        if(page==0 && row==3)return EYES;
        if(row<1 || !(page==0 && row<=2 || page==1 && row<=3))return -1;
        int group=(page==0?0:2)+row-1;
        return Details.count(code,group)==0?-1:Details.key(group,slots[group]);
    }
    private int paletteX(){return x+208;}
    private int cell(){return 8;}
    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean twice){
        double u=event.x()-paletteX(),v=event.y()-y-39;
        if(event.isLeftMouse() && u>=0 && u<8*cell() && v>=0 && v<84 && v%21<19){
            int field=palette(tab,(int)v/21);
            if(field>=0){
                pick(field,(int)u/cell()+(v%21>=9.5?8:0));
                return true;
            }
        }
        return super.mouseClicked(event,twice);
    }
    private void swatches(GuiGraphicsExtractor g,int row){
        int field=palette(tab,row);
        if(field<0)return;
        int paletteIndex=Details.palette(field);
        int sy=y+39+row*21;
        if(field==EYES){
            g.text(font,tr("eyes"),x+125,sy+1,-1);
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
            for(int i=1;i<=3;i++)swatches(g,i);
        }else if(tab==1){
            int outfit=value(OUTFIT);
            label(g,0,tr("outfit"),outfit<9?NAMES[outfit]:outfits[outfit-9]);
            for(int i=1;i<=3;i++)swatches(g,i);
            layer(g,4,CAPE);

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
        if(tab<2)g.centeredText(font,"1 "+tr("shade")+"   ·   2+ "+tr("trim"),x+199,y+151,0xff8bf0d0);
        String hint=tab==1?"LB / RB   ·   "+tr("capeHint"):"LB / RB   ·   "+tr("tabs");
        if(tab<2)g.centeredText(font,error?tr("failed"):"LB / RB",x+50,y+155,error?0xffff8777:0xffced7de);
        else g.centeredText(font,error?tr("failed"):hint,width/2,y+155,error?0xffff8777:0xffced7de);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
