package dev.couchcraft.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.zip.GZIPInputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.multiplayer.resolver.ServerNameResolver;

public final class Catalog {
	private static final Gson JSON = new Gson();
	private static final String FILTER = URLEncoder.encode(
		"[[\"project_types:minecraft_java_server\"],[\"minecraft_java_server.content.kind:vanilla\"]]", StandardCharsets.UTF_8);
	private static final String URL = "https://api.modrinth.com/v3/search?limit=100&facets=" + FILTER;
	private static final int LIMIT = 3000;
	private static final System.Logger LOG = System.getLogger("Couchcraft");
	static volatile List<Item> items = List.of();
	static volatile String status = "loading";
	private static boolean started;

	record Item(String name, String address, List<String> languages, String country, List<String> modes,
				int popularity, int players, boolean compatible) {}

	static String language(String value) {
		return value == null ? "" : value.split("[-_]", 2)[0].toLowerCase(Locale.ROOT);
	}

	static String address(String raw) {
		if (raw == null || raw.length() > 253) return "";
		String s = raw.strip().toLowerCase(Locale.ROOT);
		if (s.endsWith(":25565")) s = s.substring(0, s.length()-6);
		if (!s.matches("(?:[a-z0-9][a-z0-9-]{0,62}\\.)+[a-z]{2,63}(?::[0-9]{1,5})?")) return "";
		String host = s.split(":")[0];
		if (host.matches(".*\\.(local|internal|localhost|home|lan|invalid|test|example|arpa)")) return "";
		if (s.contains(":") && Integer.parseInt(s.split(":")[1]) < 1024) return "";
		return ServerAddress.isValidAddress(s) ? s : "";
	}

	static boolean publicHost(String host) {
		var endpoint = ServerNameResolver.DEFAULT.resolveAddress(ServerAddress.parseString(host));
		if (endpoint.isEmpty() || endpoint.get().getPort() < 1024) return false;
		InetAddress ip = endpoint.get().asInetSocketAddress().getAddress();
		if (ip == null || ip.isSiteLocalAddress() || ip.isLoopbackAddress() || ip.isLinkLocalAddress()
			|| ip.isAnyLocalAddress() || ip.isMulticastAddress()) return false;
		byte[] b = ip.getAddress();
		if (b.length == 16) return (b[0] & 0xe0) == 0x20;
		int first = Byte.toUnsignedInt(b[0]), second = Byte.toUnsignedInt(b[1]);
		return first > 0 && first < 224 && !(first == 100 && second >= 64 && second <= 127);
	}

	static List<String> codes(com.google.gson.JsonArray a) {
		if (a == null) return List.of();
		return a.asList().stream().map(v -> v.getAsString().toLowerCase(Locale.ROOT))
			.filter(v -> v.matches("[a-z][a-z0-9_-]{0,30}")).limit(48).distinct().toList();
	}

	static Item parse(JsonObject hit, String version, int protocol) {
		var java = hit.getAsJsonObject("minecraft_java_server");
		var server = hit.getAsJsonObject("minecraft_server");
		var content = java.getAsJsonObject("content");
		if (!"vanilla".equals(content.get("kind").getAsString())) return null;
		String address = address(java.get("address").getAsString());
		if (address.isEmpty()) return null;
		String name = hit.get("name").getAsString().replaceAll("[§\\p{C}]", "").strip();
		if (name.isBlank() || name.length() > 128) return null;
		var languages = codes(server.getAsJsonArray("languages")).stream()
			.map(Catalog::language).filter(v -> v.length() <= 3).distinct().toList();
		String country = server.has("country") && server.get("country").isJsonPrimitive()
			? server.get("country").getAsString().toUpperCase(Locale.ROOT) : "";
		if (!country.matches("[A-Z]{2}")) country = "";
		boolean match = content.has("supported_game_versions") && content.get("supported_game_versions").isJsonArray()
			&& content.getAsJsonArray("supported_game_versions").asList().stream().anyMatch(v -> version.equals(v.getAsString()));
		int players = -1;
		if (java.has("ping") && java.get("ping").isJsonObject()) {
			var pong = java.getAsJsonObject("ping").get("data");
			if (pong != null && pong.isJsonObject()) {
				var data = pong.getAsJsonObject();
				match |= number(data,"version_protocol",-1) == protocol;
				players = number(data,"players_online",-1);
			}
		}
		return new Item(name, address, languages, country, codes(hit.getAsJsonArray("categories")),
			number(java,"verified_plays_2w",0), players, match);
	}

	private static int number(JsonObject o, String key, int fallback) {
		return o.has(key) && o.get(key).isJsonPrimitive() ? Math.max(fallback, o.get(key).getAsInt()) : fallback;
	}

	private static JsonObject request(HttpClient client, int offset) throws Exception {
		var req = HttpRequest.newBuilder(URI.create(URL + "&offset=" + offset))
			.timeout(Duration.ofSeconds(10)).header("Accept-Encoding", "gzip")
			.header("User-Agent","Darknior/CouchcraftOmegaIris/0.4.0-TEST (github.com/Darknior/CouchcraftOmegaIris)").build();
		var response = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
		try (InputStream stream = response.body()) {
			if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
			InputStream input = response.headers().firstValue("Content-Encoding").orElse("").equalsIgnoreCase("gzip")
				? new GZIPInputStream(stream) : stream;
			byte[] bytes = input.readNBytes(3_000_001);
			if (bytes.length > 3_000_000) throw new IOException("Oversized directory page");
			return JSON.fromJson(new String(bytes,StandardCharsets.UTF_8), JsonObject.class);
		}
	}

	public static synchronized void start() {
		if (started) return;
		started = true;
		var version = SharedConstants.getCurrentVersion();
		Path cache = FabricLoader.getInstance().getConfigDir().resolve("couchcraft-modrinth-" + version.id() + ".json");
		Thread.ofPlatform().daemon().name("Couchcraft catalog").start(() -> refresh(cache,version.id(),version.protocolVersion()));
	}

	static void refresh(Path cache, String version, int protocol) {
		try {
			if (Files.isRegularFile(cache) && Files.size(cache) <= 6_000_000) {
				var data = JSON.fromJson(Files.readString(cache), Item[].class);
				items = Arrays.stream(data).limit(LIMIT).filter(i -> !address(i.address()).isEmpty()
					&& i.name() != null && i.languages() != null && i.country() != null && i.modes() != null).toList();
			}
		} catch (Exception ignored) {}
		var found = new LinkedHashMap<String,Item>();
		try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()) {
			int total = LIMIT;
			for (int offset = 0; offset < total; offset += 100) {
				var page = request(client, offset);
				total = Math.min(LIMIT,page.get("total_hits").getAsInt());
				var hits = page.getAsJsonArray("hits");
				if (hits.isEmpty()) break;
				for (var raw : hits) {
					try {
						var item = parse(raw.getAsJsonObject(),version,protocol);
						if (item != null) found.putIfAbsent(item.address(),item);
					} catch (RuntimeException ignored) {}
				}
				if (items.isEmpty() && !found.isEmpty()) items = List.copyOf(found.values());
			}
			if (found.isEmpty()) throw new IOException("Empty catalog");
			items = List.copyOf(found.values());
			status = "live";
			LOG.log(System.Logger.Level.INFO, "Modrinth Java catalog: " + items.size());
			var tmp = Files.createTempFile(cache.getParent(),"cc-modrinth-", ".tmp");
			try {
				Files.writeString(tmp, JSON.toJson(items));
				Files.move(tmp, cache, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} finally { Files.deleteIfExists(tmp); }
		} catch (Exception e) {
			if (items.isEmpty() && !found.isEmpty()) items = List.copyOf(found.values());
			status = "offline";
			LOG.log(System.Logger.Level.WARNING, "Catalog fallback: " + e.getClass().getSimpleName() + " " + e.getMessage());
		}
	}
}
