package dev.couchcraft.gui;

import dev.couchcraft.profile.Looks;
import dev.couchcraft.profile.Profiles;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Selecting an avatar never reassigns the host, a controller or a save. */
public final class AvatarProfiles extends Screen {
    private static String tr(String key){return Component.translatable("couchcraft.avatar."+key).getString();}
    private record Entry(UUID id,String name) {}
    private final Screen parent;
    private final ArrayList<Entry> entries=new ArrayList<>();
    private int index;
    private Button select;

    public AvatarProfiles(Screen parent) {
        super(Component.literal(tr("choose")));
        this.parent=parent;
    }

    private Entry selected(){return entries.get(index);}
    public void cycle(int step) {
        index=Math.floorMod(index+step,entries.size());
        select.setMessage(Component.literal(selected().name()));
    }
    private Button button(String text,int x,int y,int w,Runnable action) {
        return addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,20).build());
    }
    @Override protected void init(){
        UUID last=entries.isEmpty()?null:selected().id();
        entries.clear();
        entries.add(new Entry(minecraft.getUser().getProfileId(),minecraft.getUser().getName()));
        for(var p:Profiles.all()) entries.add(new Entry(p.id(),p.name()));
        index=0;
        for(int i=0;i<entries.size();i++) if(entries.get(i).id().equals(last)) index=i;
        int x=width/2-140,y=height/2-89;
        var model=new AvatarWidget(96,138,()->Looks.preview(selected().id(),Looks.index(selected().id())),
            ()->Looks.mask(selected().id(),Looks.defaults()));
        model.setPosition(x,y+21);
        addRenderableWidget(model);
        Runnable open=()->minecraft.gui.setScreen(new LookScreen(this,selected().id()));
        button("<",x+100,y+48,20,()->cycle(-1));
        select=button(selected().name(),x+122,y+48,136,open);
        button(">",x+260,y+48,20,()->cycle(1));
        button(tr("edit"),x+100,y+74,180,open);
        button(tr("create"),x+100,y+98,180,()->minecraft.gui.setScreen(
            new NameEntryScreen(this,Component.literal(tr("create")),Profiles.suggestName(),null,name->{
                var profile=Profiles.create(name);
                entries.add(new Entry(profile.id(),profile.name()));
                index=entries.size()-1;
                minecraft.gui.setScreen(new LookScreen(this,profile.id()));
            },null)));
        button(Component.translatable("gui.back").getString(),x+100,y+133,180,this::onClose);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        int x=width/2-140,y=height/2-89;
        g.fill(x-6,y-4,x+286,y+181,0xdb0d1926);
        g.fill(x,y+21,x+96,y+159,0xff213749);
        g.centeredText(font,"LB / RB   ·   "+tr("switch"),width/2,y+166,0xffced7de);
        super.extractRenderState(g);
        g.centeredText(font,title,width/2,height/2-87,-1);
        g.centeredText(font,tr("profile")+"  "+(index+1)+" / "+entries.size(),width/2+50,height/2-55,0xff85edcd);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
