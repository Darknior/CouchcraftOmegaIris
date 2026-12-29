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
	private static final String[] SORTS = {"popular", "players", "ping"};
	private List<Catalog.Item> snapshot;
	private String language, country = "";
	private int sort, total, pickerPage;
	private boolean picking, countries;
	private List<String> choices;
	private List<ServerData> lastPage = List.of();
	private final Screen parent;
	private final boolean lan;
	private final Map<ServerData, Button> visible = new LinkedHashMap<>();
	private final List<ServerData> servers = new ArrayList<>();
	private final Map<ServerData, Catalog.Item> tags = new HashMap<>();
	private ServerList favorites;
	private LanServerDetector detector;
	private LanServerList local;
	private ServerStatusPinger pinger;
	private ExecutorService workers;
	private int tab, page, mode, age;
	private enum Packs { ASK, AUTO, REFUSE }
	private static final java.nio.file.Path PACK_MODE = net.fabricmc.loader.api.FabricLoader
		.getInstance().getConfigDir().resolve("couchcraft-server-packs.txt");
	private Packs packs = readMode();

	private static Packs readMode() {
		try {
			return Packs.valueOf(java.nio.file.Files.readString(PACK_MODE).trim());
		} catch (IOException | IllegalArgumentException ignored) {
			return Packs.ASK;
		}
	}

	private void cyclePacks() {
		var modes = Packs.values();
		var next = modes[(packs.ordinal() + 1) % modes.length];
		try {
			java.nio.file.Files.writeString(PACK_MODE, next.name());
			packs = next;
			layout();
		} catch (IOException e) {
			org.slf4j.LoggerFactory.getLogger(Browser.class).warn("Cannot save server pack mode", e);
		}
	}
	private boolean compatible, dirty;
	private String empty;

	Browser(Screen parent, boolean lan) {
		super(text(lan ? "join" : "internet"));
		this.parent = parent;
		this.lan = lan;
	}

	@Override protected void init() {
		// Returning from cancellation or a failed connection releases the staged controllers.
        if (lan) dev.couchcraft.gui.PartyScreen.reset();
        if (language == null) language = Catalog.language(System.getenv().getOrDefault(
			"BATO_ES_LANGUAGE", minecraft.getLanguageManager().getSelected()));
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
		} else if (tab == 2) {
			for (var entry : Servers.read(false)) servers.add(entry.server());
		} else {
			snapshot = Catalog.items;
			var merged = new LinkedHashMap<String,Catalog.Item>();
			for (var entry : Servers.read(true)) {
				merged.put(entry.address(), new Catalog.Item(entry.name(), entry.address(),
					List.of(Catalog.language(entry.language())), "", entry.modes(), 0, -1, false));
			}
			for (var item : snapshot) merged.put(item.address(), item);
			for (var item : merged.values()) {
				var server = new ServerData(item.name(), item.address(), ServerData.Type.OTHER);
				tags.put(server, item);
				servers.add(server);
			}
		}
	}

	private void ping(List<ServerData> rows) {
		if (lan || lastPage.equals(rows)) return;
		stop();
		lastPage = rows;
		age = 0;
		pinger = new ServerStatusPinger();
		workers = Executors.newFixedThreadPool(4, Thread.ofPlatform().daemon().factory());
		var session = pinger;
		var client = minecraft;
		boolean directory = tab == 1;
		for (ServerData server : rows) {
			if (server.state() == ServerData.State.SUCCESSFUL || server.state() == ServerData.State.INCOMPATIBLE) continue;
			server.setState(ServerData.State.PINGING);
			workers.submit(() -> {
				try {
					if (directory && !Catalog.publicHost(server.ip)) throw new IOException();
					if (Thread.currentThread().isInterrupted()) return;
					session.pingServer(server, () -> {}, () -> client.execute(() -> {
						if (session != pinger) return;
						server.setState(server.protocol == SharedConstants.getCurrentVersion().protocolVersion()
							? ServerData.State.SUCCESSFUL : ServerData.State.INCOMPATIBLE);

					}), EventLoopGroupHolder.remote(false));
				} catch (Exception e) {
					client.execute(() -> { if (session == pinger) server.setState(ServerData.State.UNREACHABLE); });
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
		lastPage = List.of();
	}

	@Override public void removed() { stop(); }
	@Override public void onClose() { if (picking) { picking = false; layout(); } else minecraft.gui.setScreen(parent); }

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
		boolean game = switch (mode) {
			case 1 -> entry.modes().contains("games") || entry.modes().contains("minigames");
			case 2 -> entry.modes().contains("creative") || entry.modes().contains("creative-mode");
			case 3 -> entry.modes().contains("survival") || entry.modes().contains("survival-mode");
			default -> true;
		};
		return (language.isEmpty() || entry.languages().contains(language))
			&& (country.isEmpty() || country.equals(entry.country())) && game
			&& (!compatible || entry.compatible() || s.state() == ServerData.State.SUCCESSFUL || ServerProtocols.supports(s));
	}

	private Component option(String code, boolean region) {
		if (code.isEmpty()) return text(region ? "countries" : "languages");
		var locale = Locale.forLanguageTag(minecraft.getLanguageManager().getSelected().replace('_','-'));
		return Component.literal(region ? Locale.of("", code).getDisplayCountry(locale)
			: Locale.forLanguageTag(code).getDisplayLanguage(locale));
	}

	private void choose(boolean region) {
		picking = true;
		countries = region;
		pickerPage = 0;
		var codes = new TreeSet<String>();
		for (var entry : tags.values()) {
			if (region) codes.add(entry.country());
			else codes.addAll(entry.languages());
		}
		codes.remove("");
		choices = new ArrayList<>(codes);
		choices.sort(Comparator.comparing(c -> option(c, region).getString()));
		choices.addFirst("");
		layout();
	}

	private void picker() {
		int w = Math.min(width-16, 420), x = (width-w)/2, count = 3*Math.max(1,(height-60)/24);
		for (int i = 0; i < count && pickerPage*count+i < choices.size(); i++) {
			String code = choices.get(pickerPage*count+i);
			button(x+i%3*(w/3),26+i/3*24,w/3-3,option(code,countries), () -> {
				if (countries) country = code; else language = code;
				picking = false;
				filter();
			});
		}
		button(x,height-27,36,Component.literal("<"), () -> { pickerPage--; layout(); }).active = pickerPage > 0;
		button(x+w-36,height-27,36,Component.literal(">"), () -> { pickerPage++; layout(); }).active = (pickerPage+1)*count < choices.size();
		button(x+40,height-27,w-80,Component.translatable("gui.back"),this::onClose);
	}

	private void layout() {
		clearWidgets();
		if (picking) { picker(); return; }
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
				button(x,y,third,option(language,false), () -> choose(false));
				button(x+third+4,y,third,option(country,true), () -> choose(true));
				button(x+2*(third+4),y,third,text(MODES[mode]), () -> { mode = (mode + 1) % MODES.length; filter(); });
				y += 24;
				button(x,y,third,text(compatible ? "compatible" : "versions"), () -> { compatible = !compatible; filter(); });
				button(x+third+4,y,third,text(SORTS[sort]), () -> { sort = (sort+1)%SORTS.length; filter(); });
				button(x+2*(third+4),y,third,text("reset"), () -> {
					language = country = "";
					mode = sort = 0;
					compatible = false;
					filter();
				});
				y += 24;
			}
		}
		int count = Math.max(1, (height - 56 - y) / 24);
		var stream = servers.stream().filter(this::matches);
		if (tab == 1) stream = stream.sorted(Comparator.comparingInt(
			(ServerData s) -> sort == 1 ? tags.get(s).players() : tags.get(s).popularity()).reversed());
		var list = stream.toList();
		total = list.size();
		int pages = Math.max(1, (list.size() + count - 1) / count);
		page = Math.min(page, pages - 1);
		var rows = list.stream().skip((long)page * count).limit(count).toList();
		ping(rows);
		if (tab == 1 && sort == 2) rows = rows.stream().sorted(Comparator.comparingLong(
			s -> s.state() == ServerData.State.SUCCESSFUL ? s.ping : Long.MAX_VALUE)).toList();
		for (ServerData s : rows) {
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
		int refresh = lan ? w-80 : (w-84)*2/5;
		var pagesLabel = Component.literal((page+1)+"/"+pages);
		var refreshLabel = Component.translatable("selectServer.refresh").append(" ").append(pagesLabel);
		button(x+40,footer,refresh,font.width(refreshLabel) <= refresh-8 ? refreshLabel : pagesLabel, () -> select(tab))
			.setTooltip(Tooltip.create(Component.translatable("selectServer.refresh")));
		if (!lan) button(x+44+refresh,footer,w-84-refresh,
			text("packs." + packs.name().toLowerCase(Locale.ROOT)), this::cyclePacks);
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
		if (!minecraft.allowsMultiplayer() || !ServerAddress.isValidAddress(s.ip)) return;
		if (lan) {
            ServerData target = s;
            var party = new dev.couchcraft.gui.PartyScreen(this, () -> {
                if (!minecraft.allowsMultiplayer()) {
                    minecraft.gui.setScreen(this);
                    return;
                }
                ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(target.ip), target, false, null);
            }).network(target);
            minecraft.gui.setScreen(party);
            return;
        }
        else {
            var ping = s;
			if (packs == Packs.ASK) {
				// Vanilla only saves prompt decisions for entries already in servers.dat.
				var known = favorites.get(s.ip);
				if (known != null) s = known;
				else {
					favorites.add(s, true);
					favorites.save();
				}
			} else {
				s = new ServerData(s.name, s.ip, ServerData.Type.OTHER);
				s.setResourcePackStatus(packs == Packs.AUTO ? ServerData.ServerPackStatus.ENABLED
					: ServerData.ServerPackStatus.DISABLED);
			}
			s = ServerProtocols.forConnection(ping, s);
		}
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
			case INCOMPATIBLE -> ServerProtocols.supports(s) ? "§eViaFabricPlus · " + s.version.getString()
				: "§c" + text("mismatch").getString() + " " + s.version.getString();
			case UNREACHABLE -> "§7" + text("unknown").getString();
			default -> "…";
		};
		String lang = "";
		if (tab == 1) {
			var item = tags.get(s);
			String codes = String.join("/", item.languages().stream().sorted(Comparator.comparing(code -> !code.equals(language))).limit(3).toList());
			if (!item.country().isEmpty()) codes += " " + item.country();
			if (!codes.isBlank()) lang = " (" + codes.strip() + ")";
		}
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
		if (picking) return;
		if (tab == 1 && snapshot != Catalog.items) { load(); dirty = true; }
		if (tab == 1 && sort == 2 && age > 0 && age <= 200 &&
			lastPage.stream().noneMatch(s -> s.state() == ServerData.State.PINGING)) {
			age = 201;
			dirty = true;
		}
		if (dirty) { dirty = false; layout(); }
		if (!lan && age % 5 == 0) visible.forEach((s,b) -> b.setMessage(label(s)));
	}

	@Override public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		Component header = picking ? text(countries ? "countries" : "languages") : tab == 1
			? Component.literal("Modrinth · " + total + "/" + servers.size() + " · ").append(text(Catalog.status)) : title;
		graphics.centeredText(font, header, width/2, 8, 0xffffffff);
		if (!picking && visible.isEmpty()) graphics.centeredText(font, text(empty), width/2, (height + (tab == 1 ? 46 : 0))/2, 0xffc7dae7);
	}
}
