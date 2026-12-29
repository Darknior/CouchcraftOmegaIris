package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.Gamepads;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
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

    public static void reset() { queued.clear(); }
    public static boolean reserved(Gamepad pad) {
        for (Seat s : queued) if (s.pad == pad) return true;
        return false;
    }

    public static void joinReady(Minecraft mc) {
        if (queued.isEmpty() || mc.player == null || mc.gui.screen() != null) return;
        if (!mc.hasSingleplayerServer()) { reset(); return; }
        if (!Couch.canAddGuest(mc) || Couch.contexts().stream().anyMatch(c -> c.player() == null || c.gui.screen() instanceof net.minecraft.client.gui.screens.LevelLoadingScreen)) return;
        Seat seat = queued.removeFirst();
        if (seat.pad.isConnected() && seat.pad.owner() == null && !Profiles.inUse(seat.profile))
            Couch.requestAddGuest(seat.pad, seat.profile);
    }

    @Override protected void init() {
        int x = width/2, y = height-26;
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose()).bounds(x-125,y,120,20).build());
        addRenderableWidget(Button.builder(Component.translatable("couchcraft.party.worlds"), b -> {
            queued.clear();
            queued.addAll(seats);
            play.run();
        }).bounds(x+5,y,120,20).build());
    }

    @Override public void onClose() {
        reset();
        minecraft.gui.setScreen(parent);
    }

    private boolean free(Profile profile) {
        return profile != null && !Profiles.inUse(profile) && seats.stream().noneMatch(s -> s.profile.equals(profile));
    }

    public void poll() {
        seats.removeIf(s -> !s.pad.isConnected() || s.pad.owner()!=null);
        for (Gamepad pad : Gamepads.connected()) {
            if (pad.owner()!=null) continue;
            Seat seat = seats.stream().filter(s -> s.pad==pad).findFirst().orElse(null);
            if (seat == null) {
                if (seats.size()==3 || !pad.pressed(Gamepad.A)) continue;
                Profile profile = Profiles.suggestFor(pad.deviceKey());
                if (!free(profile)) profile = Profiles.all().stream().filter(this::free).findFirst()
                        .orElseGet(() -> Profiles.create(Profiles.suggestName()));
                seats.add(new Seat(pad,profile));
                pad.identify();
            } else if (pad.pressed(Gamepad.B)) {
                seats.remove(seat);
            } else {
                int dir = pad.pressed(Gamepad.DPAD_LEFT) ? -1 : pad.pressed(Gamepad.DPAD_RIGHT) ? 1 : 0;
                if (dir == 0) continue;
                var all = Profiles.all();
                for (int i=1;i<all.size();i++) {
                    var p = all.get(Math.floorMod(all.indexOf(seat.profile)+dir*i,all.size()));
                    if (free(p)) { seats.set(seats.indexOf(seat),new Seat(pad,p)); break; }
                }
            }
        }
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        g.centeredText(font,title,width/2,9,-1);
        int w=Math.min(196,width/2-9), h=Math.min(78,(height-78)/2);
        for (int i=0;i<4;i++) {
            int x=width/2+(i%2==0?-w-2:2), y=height/2-h-9+(i/2)*(h+4);
            var pad=i==0?Couch.primary().pad:i<=seats.size()?seats.get(i-1).pad:null;
            g.fill(x,y,x+w,y+h,0xe0121923);
            g.fill(x,y,x+w,y+13,COLORS[i]);
            String name=i==0?Couch.primary().name:i<=seats.size()?seats.get(i-1).profile.name():"—";
            g.text(font,"P"+(i+1)+"   "+name,x+5,y+3,-1,false);
            var device=pad!=null?pad.name():i==0?"⌨":"A  +";
            g.centeredText(font,font.plainSubstrByWidth(device,w-8),x+w/2,y+h/2+2,0xffc7dae7);
        }
        g.centeredText(font,Component.translatable("couchcraft.party.help"),width/2,height-42,-1);
    }
}
