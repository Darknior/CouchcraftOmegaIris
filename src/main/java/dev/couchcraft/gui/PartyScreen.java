package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import dev.couchcraft.net.GuestConnector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Staged pads stay unclaimed until the local world has actually opened. */
public final class PartyScreen extends Screen {
    private record Seat(Gamepad pad, Profile profile) {}
    private static final List<Seat> queued = new ArrayList<>();
    private final List<Seat> seats = new ArrayList<>();
    private final Screen parent;
    private final Runnable play;
    private static final int[] COLORS = {0xff427ac6,0xffbb4944,0xff318964,0xffba832d};

    public PartyScreen(Screen parent, Runnable play) {
        super(Component.translatable("couchcraft.party.title"));
        this.parent = parent;
        this.play = play;
    }

    private Profile host;
    private boolean solo;
    private ServerData target;
    private record NetworkParty(ServerData target,Profile leader) {}
    private static volatile NetworkParty pending;

    public PartyScreen network(ServerData server) {
        target=server;
        solo=!"0".equals(Minecraft.getInstance().getUser().getAccessToken());
        return this;
    }
    public static Profile leader(ServerData server) {
        var party=pending;
        return party!=null && party.target==server?party.leader:null;
    }
    private static Component text(String key){
        return Component.translatable("couchcraft.party."+key);
    }
    public PartyScreen solo(){solo=true;return this;}
    private static Gamepad editor;
    private static Screen editing;
    private final net.minecraft.client.gui.components.PlayerSkinWidget[] models=new net.minecraft.client.gui.components.PlayerSkinWidget[4];

    public static void reset() {
        pending=null; queued.clear(); editor=null; editing=null;
        dev.couchcraft.profile.TravelInventory.host=null;
        if (Couch.ready()) {
            var c=Couch.primary();
            c.profile=null;
            c.name=Minecraft.getInstance().getUser().getName();
            c.profileId=Minecraft.getInstance().getUser().getProfileId();
        }
    }
    public static boolean editing(Screen screen){return editing!=null && editing==screen;}
    public static Gamepad driver(Screen screen,Gamepad normal) {
        return editing!=null && screen==editing && editor!=null && editor.isConnected()?editor:normal;
    }
    private Profile profile(int i){return i==0?host:seats.get(i-1).profile;}
    private java.util.UUID id(int i){
        var profile=profile(i);
        return profile==null?minecraft.getUser().getProfileId():profile.id();
    }
    private void select(int i,Profile p){
        if(i==0)host=p;
        else seats.set(i-1,new Seat(seats.get(i-1).pad,p));
    }
    private void edit(int i, Gamepad pad,boolean create) {
        editor=pad;
        if(pad!=null)pad.consumeAll();
        editing=create?new NameEntryScreen(this,Component.translatable("couchcraft.profiles.new_title").append(" · "+(i+1)),
            Profiles.suggestName(),null,name->{select(i,Profiles.create(name));minecraft.gui.setScreen(this);},null)
            :new LookScreen(this,id(i));
        minecraft.gui.setScreen(editing);
    }
    private void cycle(int i,int delta) {
        var all=new ArrayList<>(Profiles.all());
        if(i==0)all.add(0,null);
        for(int j=1;j<=all.size();j++) {
            var p=all.get(Math.floorMod(all.indexOf(profile(i))+delta*j,all.size()));
            if(p==null||free(p)){select(i,p);break;}
        }
    }
    public static boolean reserved(Gamepad pad) {
        for (Seat s : queued) if (s.pad == pad) return true;
        return false;
    }

    public static void joinReady(Minecraft mc) {
        if (queued.isEmpty() || mc.player == null || mc.gui.screen() != null) return;
        if (pending!=null) {
            if (mc.getConnection()==null) return;
            if (mc.getConnection().getServerData()!=pending.target || GuestConnector.lanTarget(mc)==null) {
                queued.clear();
                pending=null;
                mc.player.sendSystemMessage(text("unavailable"));
                return;
            }
        } else if (!mc.hasSingleplayerServer()) { queued.clear(); return; }
        if (!Couch.canAddGuest(mc) || Couch.contexts().stream().anyMatch(c -> c.player() == null || c.gui.screen() instanceof net.minecraft.client.gui.screens.LevelLoadingScreen)) return;
        Seat seat = queued.removeFirst();
        if (seat.pad.isConnected() && seat.pad.owner() == null && !Profiles.inUse(seat.profile))
            Couch.requestAddGuest(seat.pad, seat.profile);
    }

    @Override protected void init() {
        editor=null;editing=null;
        int x=width/2,y=height-24;
        for(int i=0;i<4;i++){
            int seat=i;
            models[i]=new AvatarWidget(44,Math.max(34,h()-16),
                ()->dev.couchcraft.profile.Looks.preview(id(seat),dev.couchcraft.profile.Looks.index(id(seat))),
                ()->dev.couchcraft.profile.Looks.mask(id(seat),dev.couchcraft.profile.Looks.defaults()));
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.back"),b->onClose()).bounds(x-149,y,59,20).build());
        addRenderableWidget(Button.builder(Component.literal("X · ").append(text("add")),b->edit(0,Couch.primary().pad,true)).bounds(x-87,y,65,20).build());
        addRenderableWidget(Button.builder(Component.literal("Y · ").append(text("avatar")),b->edit(0,Couch.primary().pad,false)).bounds(x-19,y,65,20).build());
        addRenderableWidget(Button.builder(target==null?Component.literal("START · ").append(text("worlds")):text("connect"),
            b->proceed()).bounds(x+49,y,100,20).build());
    }

    private void proceed(){
            pending=target==null?null:new NetworkParty(target,host);
            dev.couchcraft.profile.TravelInventory.host=target==null?host:null;
            if(host!=null){
                var c=Couch.primary();
                c.profile=host;c.name=host.name();c.profileId=host.id();
            }
            queued.clear();queued.addAll(seats);play.run();

    }

    @Override public void onClose(){reset();minecraft.gui.setScreen(parent);}
    private boolean free(Profile p){
        return p!=null && p!=host && !Profiles.inUse(p) && seats.stream().noneMatch(s->s.profile==p);
    }
    public void poll(){
        seats.removeIf(s->!s.pad.isConnected()||s.pad.owner()!=null);
        var primary=Couch.primary().pad;
        if(target==null && primary!=null && primary.isConnected() && primary.pressed(Gamepad.START)){
            primary.consumeAll();
            proceed();
            return;
        }
        for(Gamepad pad:Gamepads.connected()){
            int i=0;
            if(pad!=Couch.primary().pad){
                if(solo)continue;
                if(pad.owner()!=null)continue;
                for(i=1;i<=seats.size() && seats.get(i-1).pad!=pad;i++){}
                if(i>seats.size()){
                    if(i>3||!pad.pressed(Gamepad.A))continue;
                    var p=Profiles.suggestFor(pad.deviceKey());
                    if(!free(p))p=Profiles.all().stream().filter(this::free).findFirst().orElse(null);
                    if(p==null){
                        editor=pad;
        if(pad!=null)pad.consumeAll();
                        editing=new NameEntryScreen(this,Component.translatable("couchcraft.profiles.new_title"),Profiles.suggestName(),null,
                            name->{seats.add(new Seat(pad,Profiles.create(name)));minecraft.gui.setScreen(this);},null);
                        minecraft.gui.setScreen(editing);return;
                    }
                    seats.add(new Seat(pad,p));pad.identify();continue;
                }
                if(pad.pressed(Gamepad.B)){seats.remove(i-1);continue;}
            }
            if(pad.pressed(Gamepad.DPAD_LEFT))cycle(i,-1);
            if(pad.pressed(Gamepad.DPAD_RIGHT))cycle(i,1);
            if(pad.pressed(Gamepad.X)||pad.pressed(Gamepad.Y)){
                edit(i,pad,pad.pressed(Gamepad.X));return;
            }
        }
    }
    private int h(){return Math.min(110,(height-72)/2);}
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        super.extractRenderState(g);
        g.centeredText(font,title,width/2,5,-1);
        int w=Math.min(232,width/2-7),h=h();
        for(int i=0;i<4;i++){
            int x=width/2+(i%2==0?-w-2:2),y=(height-72-2*h)/2+18+(i/2)*(h+3);
            if(solo){if(i>0)break;x=(width-w)/2;y=(height-h)/2-12;}
            g.fill(x,y,x+w,y+h,0xe0121923);
            g.fill(x,y,x+w,y+12,COLORS[i]);
            g.text(font,Component.translatable("couchcraft.party.player",i+1).getString(),x+4,y+2,-1,false);
            if(i>seats.size()){
                g.centeredText(font,text("press"),x+w/2,y+h/2,0xff85ffc4);continue;
            }
            var pad=i==0?Couch.primary().pad:seats.get(i-1).pad;
            var p=profile(i);
            String name=p==null?minecraft.getUser().getName():p.name();
            models[i].setPosition(x+1,y+13);models[i].extractRenderState(g);
            g.centeredText(font,"‹ "+name+" ›",x+w/2+20,y+h/2-10,-1);
            String device=pad==null?text("keyboard").getString():Gamepads.number(pad)+" · "+pad.name();
            g.centeredText(font,font.plainSubstrByWidth(device,w-50),x+w/2+20,y+h/2+2,0xffb4cfdf);
            String progress=dev.couchcraft.profile.TravelInventory.summary(id(i));
            g.centeredText(font,font.plainSubstrByWidth(progress,w-50),x+w/2+20,y+h/2+14,0xff85ffc4);
        }
        if(target!=null && solo)g.centeredText(font,text("unavailable"),width/2,height-54,0xffffd182);
        g.centeredText(font,text(solo?"singleHint":"groupHint"),width/2,height-41,-1);
    }
}
