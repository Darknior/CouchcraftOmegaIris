package dev.couchcraft.profile;

import dev.couchcraft.context.Couch;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import java.nio.file.*;
import java.io.IOException;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.*;

public final class Looks {
    private static final Properties prefs = new Properties();
    private static final Path path = FabricLoader.getInstance().getConfigDir().resolve("couchcraft-local.properties");
    private static final PlayerSkin[] skins = new PlayerSkin[1536];
    static {
        if (Files.exists(path)) try (var in=Files.newInputStream(path)) { prefs.load(in); }
        catch (IOException | IllegalArgumentException e) { com.mojang.logging.LogUtils.getLogger().warn("Local preferences",e); }
    }
    public static String get(UUID id,String key,String fallback) {
        return prefs.getProperty(id+"."+key,fallback);
    }
    public static void set(UUID id,String key,String value) {
        save(id,Map.of(key,value));
    }
    public static boolean save(UUID id,Map<String,String> values) {
        Properties next=new Properties();
        next.putAll(prefs);
        values.forEach((key,value)->next.setProperty(id+"."+key,value));
        try {
            var temp = Files.createTempFile(path.getParent(),"cc-",".tmp");
            try (var out=Files.newOutputStream(temp)) { next.store(out,"Local co-op"); }
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
            prefs.putAll(next);
            return true;
        } catch (IOException e) {
            com.mojang.logging.LogUtils.getLogger().warn("Saving local preferences",e);
            return false;
        }
    }
    private static int visibleLayers(int mask){
        return mask|PlayerModelPart.HAT.getMask()|PlayerModelPart.JACKET.getMask();
    }
    public static int defaults() {
        int result=0;
        for(var part:PlayerModelPart.values())
            if(Minecraft.getInstance().options.isModelPartEnabled(part)) result|=part.getMask();
        return visibleLayers(result);
    }
    public static int mask(UUID id,int fallback) {
        try {
            int value=Integer.parseInt(get(id,"layers",String.valueOf(fallback)));
            return visibleLayers(value>=0 && value<=127?value:fallback);
        } catch(NumberFormatException e){return visibleLayers(fallback);}
    }
    public static HumanoidArm hand(UUID id,HumanoidArm fallback) {
        try {return HumanoidArm.valueOf(get(id,"hand",fallback.name()));}
        catch(IllegalArgumentException e){return fallback;}
    }
    public static long index(UUID id) {
        try { long n=Long.parseLong(get(id,"look","-1")); return (n>=0 && n<skins.length)||Wardrobe.valid(n)?n:-1; }
        catch (NumberFormatException e) { return -1; }
    }
    private static java.util.function.Supplier<PlayerSkin> account;
    public static long accents(UUID id) {
        try { return Long.parseLong(get(id,"accents","0")) & 0xffffffffffL; }
        catch(NumberFormatException e){return 0;}
    }
    public static PlayerSkin preview(UUID id,long n) {
        return preview(id,n,accents(id));
    }
    public static PlayerSkin preview(UUID id,long n,long extra) {
        if(Wardrobe.valid(n))return AvatarTexture.resolve(n,extra);
        var mc=Minecraft.getInstance();
        if(n>=0 || !id.equals(mc.getUser().getProfileId())) return skin(id,n);
        if(account==null) account=mc.getSkinManager().createLookup(mc.getGameProfile(),false);
        return account.get();
    }
    public static PlayerSkin skin(UUID id,long n) {
        if(Wardrobe.valid(n))return AvatarTexture.resolve(n,accents(id));
        if (n<0 || n>=skins.length) return DefaultPlayerSkin.get(id);
        if (skins[(int)n]==null) skins[(int)n]=PlayerSkin.insecure(new ClientAsset.ResourceTexture(
            Identifier.fromNamespaceAndPath("couchcraft","looks/p"+n)),null,null,PlayerModelType.WIDE);
        return skins[(int)n];
    }
    public static PlayerSkin local(UUID id,PlayerSkin fallback) {
        if (!Couch.ready()) return fallback;
        for(var c:Couch.contexts()) {
            if(c.profileId.equals(id) || c.player()!=null && c.player().getUUID().equals(id)) {
                long n=index(c.localId());
                if(n>=0) {
                    var local=skin(c.localId(),n);
                    if(id.equals(c.profileId) && fallback.cape()!=null)
                        return PlayerSkin.insecure(local.body(),fallback.cape(),fallback.elytra(),local.model());
                    return local;
                }
                if(!c.localId().equals(id)) return DefaultPlayerSkin.get(c.localId());
            }
        }
        return fallback;
    }
}
