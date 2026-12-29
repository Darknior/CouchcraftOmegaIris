package dev.couchcraft.gui;

import dev.couchcraft.profile.Looks;
import java.util.UUID;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class LookScreen extends Screen {
    private static final String[][] VALUES = {
        {"Sable","Miel","Cuivre","Ébène"}, {"Noir","Châtain","Blond","Argent"},
        {"Bleu","Vert","Noisette","Violet"}, {"Océan","Rouge","Jade","Ambre","Prune","Ardoise"}, {"Veste","Salopette","Marinière","Aventurier"}
    };
    private static final String[] LABEL={"Peau","Cheveux","Yeux","Couleur","Tenue"};
    private final UUID id;
    private final Screen parent;
    private int n;
    public LookScreen(Screen parent,UUID id) {
        super(Component.literal("Personnaliser mon personnage"));
        this.id=id;this.parent=parent;n=Looks.index(id);
    }
    private int value(int i){return Math.max(0,n)/(i==4?384:1<<(2*i))%VALUES[i].length;}
    private void change(int i,int delta) {
        int v=value(i);
        n=Math.max(0,n)+(Math.floorMod(v+delta,VALUES[i].length)-v)*(i==4?384:1<<(2*i));
    }
    @Override protected void init(){
        int x=width/2-145,y=(height-190)/2;
        var model=new PlayerSkinWidget(95,124,minecraft.getEntityModels(),()->Looks.skin(id,n));
        model.setPosition(x,y+15);addRenderableWidget(model);
        for(int i=0;i<5;i++){
            int k=i;
            for(int d:new int[]{-1,1}) addRenderableWidget(Button.builder(Component.literal(d<0?"<":">"),b->change(k,d))
                .bounds(x+(d<0?100:270),y+23+i*23,20,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Origine"),b->n=-1).bounds(x+101,y+140,188,19).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"),b->onClose()).bounds(x,y+164,142,20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->{Looks.set(id,"look",""+n);onClose();}).bounds(x+148,y+164,142,20).build());
    }
    @Override public void extractRenderState(net.minecraft.client.gui.GuiGraphicsExtractor g){
        super.extractRenderState(g);
        int y=(height-190)/2;
        g.centeredText(font,title,width/2,y,-1);
        for(int i=0;i<5;i++)g.centeredText(font,LABEL[i]+"  "+(n<0?"—":VALUES[i][value(i)]),width/2+50,y+29+i*23,-1);
    }
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
