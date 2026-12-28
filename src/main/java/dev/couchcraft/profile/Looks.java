package dev.couchcraft.profile;

import dev.couchcraft.context.Couch;
import java.util.*;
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
        prefs.setProperty(id+"."+key,value);
        try {
            var temp = Files.createTempFile(path.getParent(),"cc-",".tmp");
            try (var out=Files.newOutputStream(temp)) { prefs.store(out,"Local co-op"); }
            Files.move(temp,path,StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) { com.mojang.logging.LogUtils.getLogger().warn("Saving local preferences",e); }
    }
    public static int index(UUID id) {
        try { return Integer.parseInt(get(id,"look","-1")); }
        catch (NumberFormatException e) { return -1; }
    }
    public static PlayerSkin skin(UUID id,int n) {
        if (n<0 || n>=skins.length) return DefaultPlayerSkin.get(id);
        if (skins[n]==null) skins[n]=PlayerSkin.insecure(new ClientAsset.ResourceTexture(
            Identifier.fromNamespaceAndPath("couchcraft","looks/p"+n)),null,null,PlayerModelType.WIDE);
        return skins[n];
    }
    public static PlayerSkin local(UUID id,PlayerSkin fallback) {
        if (!Couch.ready()) return fallback;
        for(var c:Couch.contexts()) {
            if(c.profileId.equals(id) || c.player()!=null && c.player().getUUID().equals(id)) {
                int n=index(c.profileId);
                if(n>=0) return skin(c.profileId,n);
                if(c.primary && !c.profileId.equals(id)) return DefaultPlayerSkin.get(c.profileId);
            }
        }
        return fallback;
    }
}
