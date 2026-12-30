package dev.couchcraft.profile;

import static dev.couchcraft.profile.Wardrobe.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

/** Compose only requested combinations. The game owns the source skins and reloads providers. */
public final class AvatarTexture extends TextureProvider2d {
    private record Key(long code,long extra){}
    private static final LinkedHashMap<Key,PlayerSkin> CACHE=new LinkedHashMap<>(64,.75f,true);
    private final long code,extra;
    private final boolean slim;
    private AvatarTexture(long code,long extra){this.code=code;this.extra=extra;slim=get(code,BUILD)==1;}

    public static long editable(UUID id,long n){
        if(valid(n))return n;
        if(n>=0 && n<1536)return legacy((int)n);
        var original=DefaultPlayerSkin.get(id);
        String path=original.body().texturePath().getPath();
        for(int i=0;i<NAMES.length;i++)if(path.endsWith("/"+NAMES[i].toLowerCase(Locale.ROOT)+".png"))
            return preset(i,original.model()==PlayerModelType.SLIM);
        return preset(6,false);
    }

    static PlayerSkin resolve(long code,long extra){
        var key=new Key(code,extra);
        var cached=CACHE.get(key);
        if(cached!=null)return cached;
        var texture=new ClientAsset.ResourceTexture(Identifier.fromNamespaceAndPath("couchcraft","avatar/"+code+"/"+extra));
        var manager=Minecraft.getInstance().getTextureManager();
        var provider=new AvatarTexture(code,extra);
        manager.registerProvider(texture.texturePath(),provider);
        var skin=PlayerSkin.insecure(texture,null,null,provider.slim?PlayerModelType.SLIM:PlayerModelType.WIDE);
        CACHE.put(key,skin);
        if(CACHE.size()>64)manager.release(CACHE.pollFirstEntry().getValue().body().texturePath());
        return skin;
    }
    private NativeImage source(ResourceManager rm,int index,boolean head)throws IOException{
        var path=index<9?Identifier.withDefaultNamespace("textures/entity/player/"+(slim?"slim/":"wide/")+
            NAMES[index].toLowerCase(Locale.ROOT)+".png"):Identifier.fromNamespaceAndPath("couchcraft",
            "textures/looks/p"+(head?0:(index-9)*384)+".png");
        try(var stream=rm.open(path)){
            var img=NativeImage.read(stream);
            if(img.getWidth()==64 && img.getHeight()==64)return img;
            img.close();
        }
        try(var stream=Minecraft.class.getResourceAsStream("/assets/"+path.getNamespace()+"/"+path.getPath())){
            if(stream==null)throw new IOException(path.toString());
            return NativeImage.read(stream);
        }
    }

    private static int distance(int a,int b){
        return Math.abs((a>>16&255)-(b>>16&255))+Math.abs((a>>8&255)-(b>>8&255))+Math.abs((a&255)-(b&255));
    }
    private static int light(int p){return ((p>>16&255)*3+(p>>8&255)*6+(p&255))/10;}
    private static int tint(int pixel,int base,int target){
        if((base&0xffffff)==(target&0xffffff))return pixel;
        int delta=Math.clamp(light(pixel)-light(base),-65,65);
        int result=pixel&0xff000000;
        for(int k=0;k<=16;k+=8)result|=Math.clamp((target>>k&255)+delta,0,255)<<k;
        return result;
    }
    private int color(int key,int fallback){
        int v=Details.value(code,extra,key);
        return v==0?fallback:COLORS[Details.palette(key)][v];
    }
    private boolean chosen(int key){return key>=0 && Details.value(code,extra,key)!=0;}
    private int lockTint(int pixel,int cut,int hair,int locks){
        int key=Details.hair(cut,pixel&0xffffff);
        return chosen(key)?tint(pixel,pixel,color(key,pixel)):tint(pixel,hair,locks);
    }
    private int skinTint(int p,int base,int face){
        if(get(code,SKIN_SHADE)!=0 && light(p)<light(base)-6)
            return tint(p,base,color(SKIN_SHADE,face));
        return tint(p,base,face);
    }
    private int cloth(int p,int x,int y,int suit,int shirt,int trousers){
        int rgb=p&0xffffff;
        boolean leg=x<16 || (y>=48 && x<32);
        boolean main=suit<9?distance(p,shirt)<116:rgb==0x2764b7 || rgb==0x1b4680;
        boolean fabric=suit<9?distance(p,trousers)<130:rgb==0x28364c;
        // Both outer leg layers occupy the first 16 columns of the lower half.
        // Also include contrast bands sewn onto the base, above the boots.
        if(leg && get(code,PANTS_TRIM)!=0 && ((x<16 && y>=32) || (!fabric && y%16<13)))
            return tint(p,suit<9?trousers:0x413331,color(PANTS_TRIM,trousers));
        if(leg && get(code,PANTS)!=0 && fabric)
            return tint(p,trousers,color(PANTS,trousers));
        if(!leg && get(code,TRIM)!=0 && !main){
            int base=switch(suit){
                case 9 -> 0xeff1df;
                case 10 -> 0x254469;
                case 11 -> 0xffeed5;
                case 12 -> 0x613a28;
                default -> shirt;
            };
            if(suit<9 || distance(p,base)<145)
                return tint(p,suit<9?0x808080:base,color(TRIM,base));
        }
        return !leg && main?tint(p,shirt,color(DYE,shirt)):p;
    }
    private static boolean hair(int p,int reference,int skin){
        return distance(p,reference)<105 && distance(p,reference)<distance(p,skin);
    }
    // Long hair continues on the outer torso UV, separately from the shirt underneath.
    private static java.util.Set<Integer> strands(NativeImage img,int index){
        var palette=new java.util.HashSet<Integer>();
        if(index==0 || index==1 || index==4 || index==5){
            for(int y=8;y<10;y++)for(int x=0;x<32;x++)palette.add(img.getPixel(x,y));
        }
        return palette;
    }
    // Compress only the horizontal faces of the wide sleeves for slim arms.
    private int armU(int x,int y){
        int start=y>=48?(x>=48?48:x>=32?32:-1):x>=40?40:-1;
        if(!slim||start<0)return x;
        int u=x-start;
        if(u>=14)return -1;
        if(y%16<4)return u>=10?-1:x+(u>=7?1:0);
        return x+(u>=11?1:0)+(u>=7?1:0);
    }
    @Override public TextureContents prepareState(ResourceManager rm,Identifier path)throws IOException{
        int cut=get(code,CUT),suit=get(code,OUTFIT);
        try(var head=source(rm,cut,true);var body=source(rm,suit,false)){
            int skin=head.getPixel(11,11),hair=head.getPixel(9,8),shirt=body.getPixel(20,24);
            if(cut==7)skin=head.getPixel(11,13);
            if(suit>=9)shirt=0x2764b7;
            int bodySkin=body.getPixel(11,suit==7?13:11),bodyHair=body.getPixel(9,8);
            int trousers=body.getPixel(5,23);
            int face=color(SKIN,skin),locks=color(HAIR,hair);
            int skinCount=Details.count(code,0);
            var fromHead=strands(head,cut);
            var fromSuit=strands(body,suit);
            int shoe=body.getPixel(5,30),sole=body.getPixel(5,31);
            var out=new NativeImage(64,64,true);
            for(int y=0;y<64;y++)for(int x=0;x<64;x++){
                int u=y>=16 && suit>=9?armU(x,y):x;
                if(u<0)continue;
                int p=(y<16?head:body).getPixel(u,y);
                if(x>=16 && x<40 && y>=32 && y<48){
                    int strand=head.getPixel(x,y);
                    if(fromHead.contains(strand)){
                        out.setPixel(x,y,lockTint(strand,cut,hair,locks));
                        continue;
                    }
                    if(fromSuit.contains(p))continue;
                }
                if((p>>>24)==0)continue;
                int rgb=p&0xffffff;
                int skinKey=Details.skin(y<16?cut:suit,rgb);
                if((skinKey==Details.SKIN4 && skinCount<4)||(skinKey==Details.SKIN3 && skinCount<3))
                    skinKey=SKIN_SHADE;
                if(y<16){
                    if(y==12 && (x==10||x==13))p=color(EYES,p)|0xff000000;
                    else if(y==12 && (x==9||x==14)){ /* Preserve the whites. */ }
                    else if(chosen(skinKey))p=tint(p,p,color(skinKey,p));
                    else if(hair(p,hair,skin)||Details.hair(cut,rgb)>=0)p=lockTint(p,cut,hair,locks);
                    else if(distance(p,skin)<110)p=skinTint(p,skin,face);
                }else{
                    boolean leg=u<16 || (y>=48 && u<32);
                    int boot=footwear(suit,u,y);
                    // The belt overlay occupies the same rows as the boot underneath.
                    if(suit>=9 && leg && (rgb==0x413331 || rgb==0xc69458))boot=-1;
                    int detail=Details.garment(suit,rgb,leg,boot>=0);
                    if(chosen(detail))p=tint(p,p,color(detail,p));
                    else if(chosen(skinKey))p=tint(p,p,color(skinKey,p));
                    else if(boot>=0 && rgb!=(bodySkin&0xffffff) && skinKey<0){
                        int base=boot==SHOES?shoe:sole;
                        p=tint(p,base,color(boot,base));
                    }else if(skinKey>=0 || (distance(p,bodySkin)<65 && !hair(p,bodyHair,bodySkin))){
                        p=skinTint(p,bodySkin,face);
                    }else p=cloth(p,u,y,suit,shirt,trousers);
                }
                out.setPixel(x,y,p);
            }
            if(cut>=10)style(out,cut,face|0xff000000,locks|0xff000000);
            return new TextureContents(out,null);
        }
    }

    private void style(NativeImage img,int cut,int face,int locks){
        if(cut==13){
            for(int y=0;y<16;y++)for(int x=0;x<64;x++){
                if(x>=32)img.setPixel(x,y,0);
                else if(y<11||x<8||x>=16)img.setPixel(x,y,face);
            }
            return;
        }
        for(int i=0;i<8;i++){
            int length=cut==10?7-Math.abs(3-i)/2:cut==11?7-i:1+i;
            for(int j=0;j<length;j++){
                int c=(i+j/4)%3==0 ? color(Details.HAIR2,tint(locks,0x333333,0x202020))|0xff000000
                        : tint(locks,0x333333,0x393939);
                img.setPixel(32+i,36+j,c);
                if(cut==10 ? i!=3 && i!=4 : cut==11 ? i<2 : i>5)img.setPixel(27-i,36+j,c);
            }
            for(int y=9;y<16;y++){
                if(cut!=12)img.setPixel(i+32,y,locks);
                if(cut!=11)img.setPixel(i+48,y,locks);
            }
            if(cut!=10)img.setPixel(40+i,10+(cut==11?7-i:i)/5,locks);
        }
    }
}
