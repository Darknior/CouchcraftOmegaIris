package dev.couchcraft.render;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.profile.Looks;
import dev.couchcraft.profile.TravelInventory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;

/** Scoped to one view. Keep the four previews only while this panel is in use. */
public final class PartyOverlay {
    private final PlayerSkinWidget[] models=new PlayerSkinWidget[4];
    private int height;
    private static net.minecraft.world.entity.player.PlayerSkin skin(PlayerContext c){
        if(c.player()!=null)return c.player().getSkin();
        return Looks.skin(c.profileId,Looks.index(c.profileId));
    }
    public void draw(GuiGraphicsExtractor g,Minecraft mc){
        int w=Math.min(210,g.guiWidth()/2-5),h=Math.min(112,(g.guiHeight()-40)/2);
        if(h!=height){java.util.Arrays.fill(models,null);height=h;}
        int index=0;
        for(var c:Couch.contexts()){
            int x=g.guiWidth()/2+(index%2==0?-w-2:2);
            int y=(g.guiHeight()-2*h)/2+(index/2)*(h+2);
            if(Couch.contexts().size()<=2)y=(g.guiHeight()-h)/2;
            index++;
            g.fill(x,y,x+w,y+h,0xf00c1724);
            g.fill(x,y,x+w,y+2,c.color());
            if(models[c.slot]==null)models[c.slot]=new dev.couchcraft.gui.AvatarWidget(43,h-6,()->skin(c),()->Looks.mask(c.profileId,Looks.defaults()));
            var model=models[c.slot];
            model.setPosition(x+6,y+3);
            model.extractRenderState(g);
            int t=y+h/2-20;
            int textOffset=43+6+Math.min(14,Math.max(8,w/14));
            var player=c.player();
            String[] lines={"J"+(c.slot+1)+" · "+c.name,c.pad==null?"Clavier":c.pad.name(),
                player==null?"Connexion…":"Niv. "+player.experienceLevel+" · "+TravelInventory.duration(c.profileId),
                player==null?"":"Vie "+(int)Math.ceil(player.getHealth())+" · Armure "+player.getArmorValue()};
            for(int j=0;j<4;j++)g.text(mc.font,mc.font.plainSubstrByWidth(lines[j],w-textOffset-5),x+textOffset,t+j*11,j==0?c.color():j==2?0xff94efce:-1,false);
        }
    }
}
