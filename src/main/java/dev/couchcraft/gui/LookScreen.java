package dev.couchcraft.gui;

import dev.couchcraft.mixin.SkinModels;
import dev.couchcraft.profile.Looks;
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
    private final String[][] VALUES = {
        {tr("sand"),tr("honey"),tr("copper"),tr("ebony")}, {tr("black"),tr("brown"),tr("blond"),tr("silver")},
        {tr("blue"),tr("green"),tr("hazel"),tr("purple")}, {tr("ocean"),tr("red"),tr("jade"),tr("amber"),tr("plum"),tr("slate")},
        {tr("jacket"),tr("overalls"),tr("sailor"),tr("explorer")}
    };
    private static final int[][] PALETTES={
        {0xf2bc92,0xc78356,0x85513c,0x523128},{0x30222b,0x80412c,0xe6b653,0xc3c8d6},
        {0x388db7,0x51865f,0x673c25,0x81548f},{0x2764b7,0xc73943,0x25866b,0xd18c28,0x734498,0x344454}
    };
    private static final int[] STEP={1,4,16,64,384};
    private final String[] LABEL={tr("skin"),tr("hair"),tr("eyes"),tr("shade"),tr("outfit")};
    private final String[] TABS={tr("portrait"),tr("outfit"),tr("layers")};
    private final UUID id;
    private final Screen parent;
    private final String name;
    private int n,mask,tab;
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
        n=Looks.index(id);
        mask=Looks.mask(id,Looks.defaults());
        hand=Looks.hand(id,mc.options.mainHand().get());
    }
    private int value(int i){return Math.max(0,n)/STEP[i]%VALUES[i].length;}
    private void change(int i,int delta) {
        int v=value(i);
        n=Math.max(0,n)+(Math.floorMod(v+delta,VALUES[i].length)-v)*STEP[i];
    }
    public void turn(int step){
        tab=Math.floorMod(tab+step,TABS.length);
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
        for(int i=0;i<TABS.length;i++){
            int k=i;
            var b=button(TABS[i],103+i*65,16,63,()->turn(k-tab));
            b.active=i!=tab;
        }
        if(tab==0){
            choice(0,0);choice(1,1);choice(2,2);
            Runnable flip=()->hand=hand==HumanoidArm.RIGHT?HumanoidArm.LEFT:HumanoidArm.RIGHT;
            row(3,flip,flip);
            button(tr("random"),103,124,193,()->n=java.util.concurrent.ThreadLocalRandom.current().nextInt(1536));
        }else if(tab==1){
            choice(0,4);choice(1,3);
            toggle(2,HAT);toggle(3,JACKET);toggle(4,CAPE);
        }else{
            toggle(0,LEFT_SLEEVE);toggle(1,RIGHT_SLEEVE);
            toggle(2,LEFT_PANTS_LEG);toggle(3,RIGHT_PANTS_LEG);
            button(tr("show"),103,124,193,()->mask=127);
        }
        button(tr("rotate"),5,133,89,()->{back=!back;rotate();});
        button(Component.translatable("gui.cancel").getString(),4,170,94,this::onClose);
        button(tr("reset"),103,170,92,()->{n=-1;mask=Looks.defaults();hand=minecraft.options.mainHand().get();});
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
    private void style(GuiGraphicsExtractor g,int row,int key){
        label(g,row,LABEL[key],n<0?tr("reset"):VALUES[key][value(key)]);
        if(key<PALETTES.length && n>=0) {
            int sx=x+168,sy=y+44+21*row;
            for(int i=0;i<PALETTES[key].length;i++,sx+=9) {
                if(value(key)==i)g.fill(sx-1,sy-1,sx+8,sy+8,-1);
                g.fill(sx,sy,sx+7,sy+7,0xff000000|PALETTES[key][i]);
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
        int start=x+103+tab*65;
        g.fill(start,y+33,start+63,y+35,0xff8bf0d0);
        if(tab==0){
            for(int i=0;i<3;i++)style(g,i,i);
            label(g,3,tr("main"),hand==HumanoidArm.RIGHT?tr("right"):tr("left"));
        }else if(tab==1){
            style(g,0,4);style(g,1,3);
            layer(g,2,HAT);layer(g,3,JACKET);layer(g,4,CAPE);
        }else{
            layer(g,0,LEFT_SLEEVE);layer(g,1,RIGHT_SLEEVE);
            layer(g,2,LEFT_PANTS_LEG);layer(g,3,RIGHT_PANTS_LEG);
        }
        String hint=tab==1?"LB / RB   ·   "+tr("capeHint"):"LB / RB   ·   "+tr("tabs");
        if(n<0 && tab!=2) hint=tr("local");
        g.centeredText(font,error?tr("failed"):hint,width/2,y+155,error?0xffff8777:0xffced7de);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
