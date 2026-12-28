package dev.couchcraft.profile;

import dev.couchcraft.context.Couch;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.*;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Owned by one integrated server. Bind once, before login packets, even if a pad leaves before save. */
public final class TravelInventory {
    public static volatile Profile host;
    private static final Path ROOT=FabricLoader.getInstance().getConfigDir().resolve("couchcraft-inventories");
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private final Map<UUID,UUID> owners=new HashMap<>();
    private final Map<UUID,Long> offsets=new HashMap<>();
    private static final Map<UUID,Progress> summaries=new java.util.concurrent.ConcurrentHashMap<>();
    private static CompoundTag read(Path path)throws IOException{
        return NbtIo.readCompressed(path,NbtAccounter.create(64L<<20));
    }
    private record Progress(int level,long ticks,long since) {}
    private record Legacy(Path player,long ticks) {}
    private static final Map<UUID,Legacy> history=new java.util.concurrent.ConcurrentHashMap<>();
    private static Legacy legacy(UUID id){
        return history.computeIfAbsent(id,key->{
            Legacy best=new Legacy(null,0);
            Path saves=FabricLoader.getInstance().getGameDir().resolve("saves");
            if(!Files.isDirectory(saves))return best;
            try(var worlds=Files.list(saves)){
                for(var world:worlds.toList()){
                    var players=world.resolve("players");
                    var data=players.resolve("data/"+key+".dat");
                    var stats=players.resolve("stats/"+key+".json");
                    if(!Files.isRegularFile(data)||!Files.isRegularFile(stats))continue;
                    try(var reader=Files.newBufferedReader(stats)){
                        var custom=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject()
                            .getAsJsonObject("stats").getAsJsonObject("minecraft:custom");
                        if(custom!=null&&custom.has("minecraft:play_time")){
                            long ticks=custom.get("minecraft:play_time").getAsLong();
                            if(ticks>best.ticks)best=new Legacy(data,ticks);
                        }
                    }catch(IOException|RuntimeException e){LOG.warn("Cannot read {}",stats,e);}
                }
            }catch(IOException e){LOG.warn("Cannot read local saves",e);}
            return best;
        });
    }
    private static Progress progress(UUID id){
        return summaries.computeIfAbsent(id,key->{
            try{
                if(Files.exists(file(key))){
                    var bag=read(file(key));
                    return new Progress(bag.getIntOr("XpLevel",0),bag.getLongOr("ticks",0),0);
                }
                var old=legacy(key);
                return new Progress(old.player==null?0:read(old.player).getIntOr("XpLevel",0),old.ticks,0);
            }catch(IOException ex){return new Progress(0,0,0);}
        });
    }
    public static String duration(UUID id){
        var info=progress(id);
        long minutes=(info.ticks+(info.since==0?0:(System.nanoTime()-info.since)/50000000L))/1200;
        return minutes==0?"< 1 min":minutes/60+" h "+minutes%60+" min";
    }
    public static String summary(UUID id){return net.minecraft.network.chat.Component.translatable("couchcraft.party.level",progress(id).level).getString()+" · "+duration(id);}
    private static Path file(UUID id){return ROOT.resolve(id+".dat");}

    private static CompoundTag snapshot(ServerPlayer p){
        var inv=p.getInventory();
        var ops=p.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var stacks=new ArrayList<ItemStack>();
        for(int i=0;i<inv.getContainerSize();i++) stacks.add(inv.getItem(i));
        var tag=new CompoundTag();
        tag.put("items",ItemStack.OPTIONAL_CODEC.listOf().encodeStart(ops,stacks).getOrThrow());
        tag.putInt("selected",inv.getSelectedSlot());
        tag.putInt("XpLevel",p.experienceLevel);
        tag.putInt("XpTotal",p.totalExperience);
        tag.putFloat("XpP",p.experienceProgress);
        return tag;
    }
    private static void write(Path path,CompoundTag data)throws IOException{
        Files.createDirectories(path.getParent());
        var temp=Files.createTempFile(path.getParent(),"inventory-", ".tmp");
        try{
            NbtIo.writeCompressed(data,temp);
            if(Files.exists(path)) Files.copy(path,path.resolveSibling(path.getFileName()+".bak"),StandardCopyOption.REPLACE_EXISTING);
            Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(temp);}
    }
    private static void importLegacy(ServerPlayer p,CompoundTag old){
        var inv=p.getInventory();
        var ops=p.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        var items=ItemStackWithSlot.CODEC.listOf().parse(ops,old.getListOrEmpty("Inventory")).getOrThrow();
        var gear=EntityEquipment.CODEC.parse(ops,old.getCompoundOrEmpty("equipment")).getOrThrow();
        restoreXp(p,old);
        inv.clearContent();
        for(var item:items)if(item.slot()>=0 && item.slot()<36)inv.setItem(item.slot(),item.stack());
        for(var e:Inventory.EQUIPMENT_SLOT_MAPPING.int2ObjectEntrySet())inv.setItem(e.getIntKey(),gear.get(e.getValue()));
        inv.setSelectedSlot(Math.clamp(old.getIntOr("SelectedItemSlot",0),0,8));
    }
    public void enter(PlayerList list,ServerPlayer p){
        var server=list.getServer();
        var actual=p.getUUID();
        if(server.isDedicatedServer())return;
        boolean primary=server.isSingleplayerOwner(new NameAndId(p.getGameProfile()));
        if(!primary && !actual.equals(Couch.guestId(p.getGameProfile().name())))return;
        var chosen=host;
        UUID id=primary && chosen!=null?chosen.id():actual;
        if(owners.containsValue(id)&&!id.equals(owners.get(actual)))throw new IllegalStateException("Profil déjà utilisé");
        try{
            var dest=file(id);
            var inv=p.getInventory();
            var ops=p.registryAccess().createSerializationContext(NbtOps.INSTANCE);
            var original=snapshot(p);
            long ticks=0;
            if(!inv.isEmpty() || p.experienceLevel>0){
                var backup=ROOT.resolve("migration").resolve(actual+"-"+Integer.toHexString(original.hashCode())+".dat");
                if(!Files.exists(backup) && (Files.notExists(dest)||!original.get("items").equals(read(dest).get("items"))))write(backup,original);
            }
            if(!actual.equals(id) && Files.notExists(file(actual))){
                var prior=legacy(actual);
                if(prior.player!=null)importLegacy(p,read(prior.player));
                var owner=snapshot(p);
                owner.putLong("ticks",prior.ticks);
                write(file(actual),owner);
            }
            if(Files.exists(dest)){
                var tag=read(dest);
                ticks=tag.getLongOr("ticks",0);
                var items=ItemStack.OPTIONAL_CODEC.listOf().parse(ops,tag.get("items")).getOrThrow();
                int selected=tag.getIntOr("selected",-1);
                if(items.size()!=inv.getContainerSize()||selected<0||selected>=9)throw new IOException("Format inventaire invalide");
                for(int i=0;i<items.size();i++)inv.setItem(i,items.get(i));
                inv.setSelectedSlot(selected);
                restoreXp(p,tag);
            }else{
                var prior=legacy(id);
                ticks=prior.ticks;
                if(prior.player!=null)importLegacy(p,read(prior.player));
                else if(!actual.equals(id))importLegacy(p,list.loadPlayerData(new NameAndId(id,chosen.name())).orElseGet(CompoundTag::new));
                var initial=snapshot(p);
                initial.putLong("ticks",ticks);
                write(dest,initial);
            }
            summaries.put(id,new Progress(p.experienceLevel,ticks,System.nanoTime()));
            offsets.put(actual,ticks-server.getTickCount());
            owners.put(actual,id);
            inv.setChanged();
        }catch(IOException ex){throw new IllegalStateException("Lecture du profil impossible",ex);}
    }
    private static void restoreXp(ServerPlayer p,CompoundTag data){
        p.experienceLevel=data.getIntOr("XpLevel",0);
        p.totalExperience=data.getIntOr("XpTotal",0);
        p.experienceProgress=data.getFloatOr("XpP",0);
    }
    public void save(ServerPlayer p){
        UUID id=owners.get(p.getUUID());
        if(id==null)return;
        try{
            var data=snapshot(p);
            data.putLong("ticks",offsets.get(p.getUUID())+p.level().getServer().getTickCount());
            write(file(id),data);
            summaries.put(id,new Progress(p.experienceLevel,data.getLongOr("ticks",0),System.nanoTime()));
        }
        catch(IOException|RuntimeException ex){LOG.error("Cannot save profile inventory {}",id,ex);}
    }
    public void leave(ServerPlayer p){UUID id=owners.remove(p.getUUID());offsets.remove(p.getUUID());if(id!=null)summaries.remove(id);}
}
