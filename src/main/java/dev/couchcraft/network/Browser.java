package dev.couchcraft.network;

import static dev.couchcraft.network.NetworkPlay.text;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.server.LanServerDetection.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.EventLoopGroupHolder;

final class Browser extends Screen {
	private static final String[] TABS = {"favorites", "public", "recent"};
	private static final String[] MODES = {"allModes", "games", "creative", "survival"};
	private static final String[] LANGS = {"", "FR", "EN"};
	private final Screen parent;
	private final boolean lan;
	private final Map<ServerData, Button> visible = new LinkedHashMap<>();
	private final List<ServerData> servers = new ArrayList<>();
	private final Map<ServerData, Servers.Entry> tags = new HashMap<>();
	private ServerList favorites;
	private LanServerDetector detector;
	private LanServerList local;
	private ServerStatusPinger pinger;
	private ExecutorService workers;
	private int tab, page, language, mode, age;
	private boolean compatible, dirty;
	private String empty;

	Browser(Screen parent, boolean lan) {
		super(text(lan ? "join" : "internet"));
		this.parent = parent;
		this.lan = lan;
	}

	@Override protected void init() {
		if (pinger == null) load();
		layout();
	}

	private void load() {
		stop();
		servers.clear();
		tags.clear();
		age = 0;
		pinger = new ServerStatusPinger();
		empty = lan ? "search" : "empty";
		if (lan) {
			local = new LanServerList();
			try {
				detector = new LanServerDetector(local);
				detector.start();
			} catch (IOException e) { empty = "unavailable"; }
			return;
		}
		favorites = new ServerList(minecraft);
		favorites.load();
		if (tab == 0) {
			for (int i = 0; i < favorites.size(); i++) servers.add(favorites.get(i));
		} else {
			for (var entry : Servers.read(tab == 1)) {
				ServerData server = entry.server();
				tags.put(server, entry);
				servers.add(server);
			}
		}
		workers = Executors.newFixedThreadPool(4, Thread.ofPlatform().daemon().factory());
		var session = pinger;
		var client = minecraft;
		for (ServerData server : servers) {
			server.setState(ServerData.State.PINGING);
			workers.submit(() -> {
				try {
					session.pingServer(server, () -> {}, () -> client.execute(() -> {
						if (session != pinger) return;
						server.setState(server.protocol == SharedConstants.getCurrentVersion().protocolVersion()
							? ServerData.State.SUCCESSFUL : ServerData.State.INCOMPATIBLE);
						dirty |= tab == 1 && compatible;
					}), EventLoopGroupHolder.remote(false));
				} catch (Exception e) {
					client.execute(() -> server.setState(ServerData.State.UNREACHABLE));
				} finally {
					client.execute(() -> { if (session != pinger) session.removeAll(); });
				}
			});
		}
	}

	private void stop() {
		if (detector != null) detector.interrupt();
		detector = null;
		if (workers != null) workers.shutdownNow();
		if (pinger != null) pinger.removeAll();
		pinger = null;
	}

	@Override public void removed() { stop(); }
	@Override public void onClose() { minecraft.gui.setScreen(parent); }

	private Button button(int x, int y, int w, Component label, Runnable action) {
		return addRenderableWidget(Button.builder(label, b -> action.run()).bounds(x, y, w, 20).build());
	}

	private void select(int next) {
		page = 0;
		tab = next;
		load();
		layout();
	}

	private void filter() { page = 0; layout(); }

	private boolean matches(ServerData s) {
		if (tab != 1) return true;
		var entry = tags.get(s);
		return (language == 0 || LANGS[language].equals(entry.language()))
			&& (mode == 0 || entry.modes().contains(MODES[mode]))
			&& (!compatible || s.state() == ServerData.State.SUCCESSFUL);
	}

	private void layout() {
		clearWidgets();
		visible.clear();
		int w = Math.min(420, width - 16), x = (width - w) / 2, third = (w - 8) / 3;
		int y = 26;
		if (!lan) {
			for (int i = 0; i < 3; i++) {
				int index = i;
				button(x + i * (third + 4), y, third, text(TABS[i]), () -> select(index)).active = i != tab;
			}
			y += 24;
			if (tab == 1) {
				button(x,y,third,language == 0 ? text("languages") : Component.literal(LANGS[language]),
					() -> { language = (language + 1) % LANGS.length; filter(); });
				button(x+third+4,y,third,text(MODES[mode]), () -> { mode = (mode + 1) % MODES.length; filter(); });
				button(x+2*(third+4),y,third,text(compatible ? "compatible" : "versions"),
					() -> { compatible = !compatible; filter(); });
				y += 24;
			}
		}
		int count = Math.max(1, (height - 56 - y) / 24);
		var list = servers.stream().filter(this::matches).toList();
		int pages = Math.max(1, (list.size() + count - 1) / count);
		page = Math.min(page, pages - 1);
		for (ServerData s : list.stream().skip((long)page * count).limit(count).toList()) {
			int extra = tab == 0 ? 0 : 26;
			var row = button(x, y, w-extra, label(s), () -> connect(s));
			row.setTooltip(Tooltip.create(Component.literal(s.ip)));
			visible.put(s, row);
			if (extra != 0) {
				boolean saved = saved(s.ip);
				var star = button(x+w-22,y,22,Component.literal(saved ? "★" : "☆"), () -> save(s));
				star.active = !saved;
				star.setTooltip(Tooltip.create(text("favorite")));
			}
			y += 24;
		}
		int footer = height - 51;
		button(x,footer,36,Component.literal("<"), () -> { page--; layout(); }).active = page > 0;
		button(x+w-36,footer,36,Component.literal(">"), () -> { page++; layout(); }).active = page+1 < pages;
		button(x+40,footer,w-80,Component.translatable("selectServer.refresh").append("   "+(page+1)+"/"+pages), () -> select(tab));
		button(x,height-27,third,text(lan ? "direct" : "add"), this::add);
		if (tab == 2) button(x+third+4,height-27,third,text("clear"), () ->
			minecraft.gui.setScreen(new ConfirmScreen(ok -> {
				if (ok) Servers.clearHistory();
				page = 0;
				minecraft.gui.setScreen(this);
			}, text("clear"), text("clearPrompt"))));
		else button(x+third+4,height-27,third,text("manage"), () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
		button(x+2*(third+4),height-27,third,Component.translatable("gui.back"), this::onClose);
	}

	private void connect(ServerData s) {
		if (minecraft.allowsMultiplayer() && ServerAddress.isValidAddress(s.ip))
			ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(s.ip), s, false, null);
	}

	private boolean saved(String address) {
		for (int i = 0; i < favorites.size(); i++)
			if (favorites.get(i).ip.equalsIgnoreCase(address)) return true;
		return false;
	}

	private void favorite(ServerData s) {
		if (saved(s.ip)) return;
		var hidden = favorites.unhide(s.ip);
		if (hidden != null) hidden.name = s.name;
		favorites.add(hidden == null ? s : hidden, false);
		favorites.save();
	}

	private void save(ServerData s) {
		favorite(s);
		layout();
	}

	private void add() {
		var data = new ServerData("", "", lan ? ServerData.Type.LAN : ServerData.Type.OTHER);
		if (lan) {
			minecraft.gui.setScreen(new DirectJoinServerScreen(this, ok -> {
				if (ok) connect(data); else minecraft.gui.setScreen(this);
			}, data));
		} else {
			minecraft.gui.setScreen(new ManageServerScreen(this, Component.translatable("manageServer.add.title"), ok -> {
				if (ok) {
					favorite(data);
					tab = page = 0;
				}
				minecraft.gui.setScreen(this);
			}, data));
		}
	}

	private Component label(ServerData s) {
		if (lan) return Component.literal(s.name + "   ·   " + s.ip);
		String players = s.players == null ? "" : s.players.online()+"/"+s.players.max()+"   ";
		String state = switch (s.state()) {
			case SUCCESSFUL -> "§aOK  " + players + s.ping + " ms";
			case INCOMPATIBLE -> "§c" + text("mismatch").getString() + " " + s.version.getString();
			case UNREACHABLE -> "§7" + text("unknown").getString();
			default -> "…";
		};
		String lang = tab == 1 ? " (" + tags.get(s).language() + ")" : "";
		return Component.literal(s.name + lang + "    " + state);
	}

	@Override public void tick() {
		if (pinger == null) return;
		pinger.tick();
		if (lan) {
			var found = local.takeDirtyServers();
			if (found != null) {
				servers.clear();
				for (var s : found) servers.add(new ServerData(s.getMotd(), s.getAddress(), ServerData.Type.LAN));
				dirty = true;
			}
		} else if (++age == 200) {
			for (var s : servers) if (s.state() == ServerData.State.PINGING) s.setState(ServerData.State.UNREACHABLE);
		}
		if (dirty) { dirty = false; layout(); }
		if (!lan && age % 5 == 0) visible.forEach((s,b) -> b.setMessage(label(s)));
	}

	@Override public void extractRenderState(GuiGraphicsExtractor graphics, int mx, int my, float delta) {
		super.extractRenderState(graphics, mx, my, delta);
		graphics.centeredText(font, title, width/2, 8, 0xffffffff);
		if (visible.isEmpty()) graphics.centeredText(font, text(empty), width/2, height/2, 0xffc7dae7);
	}
}
