package dev.couchcraft.network;

import com.google.gson.Gson;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.fabricmc.loader.api.FabricLoader;

public final class Servers {
	private static final Gson JSON = new Gson();
	private static final Path HISTORY = FabricLoader.getInstance().getConfigDir().resolve("couchcraft-recent.json");

	record Entry(String name, String address, String language, List<String> modes) {
		ServerData server() { return new ServerData(name, address, ServerData.Type.OTHER); }
	}

	static List<Entry> read(boolean catalog) {
		if (!catalog && !Files.isRegularFile(HISTORY)) return List.of();
		try (Reader reader = catalog
				? new InputStreamReader(Servers.class.getResourceAsStream("/couchcraft-servers.json"), StandardCharsets.UTF_8)
				: Files.newBufferedReader(HISTORY)) {
			return Arrays.stream(JSON.fromJson(reader, Entry[].class))
				.filter(e -> e != null && e.name != null && e.address != null && e.language != null && e.modes != null)
				.filter(e -> ServerAddress.isValidAddress(e.address)).limit(64).toList();
		} catch (IOException | RuntimeException e) {
			return List.of();
		}
	}

	static void clearHistory() {
		try { Files.deleteIfExists(HISTORY); } catch (IOException ignored) {}
	}

	public static void remember(ServerData data) {
		if (data == null || data.isLan() || data.isRealm()) return;
		var entries = new ArrayList<>(read(false));
		entries.removeIf(e -> e.address.equalsIgnoreCase(data.ip));
		entries.addFirst(new Entry(data.name, data.ip, "", List.of()));
		try {
			Path tmp = Files.createTempFile(HISTORY.getParent(), "cc-recent", ".tmp");
			Files.writeString(tmp, JSON.toJson(entries.stream().limit(12).toList()));
			Files.move(tmp, HISTORY, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException ignored) {}
	}
}
