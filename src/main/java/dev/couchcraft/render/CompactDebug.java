package dev.couchcraft.render;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugScreenEntryList;

/** A single readout for the entire frame, drawn in the primary viewport only. */
public final class CompactDebug {
	private static boolean visible;
	private static long nextSample;
	private static String timing = "", device = "";

	private CompactDebug() {}

	public static boolean toggle(DebugScreenEntryList entries, boolean enabled) {
		visible = enabled && !entries.isOverlayVisible() && !visible;
		nextSample = 0;
		return visible;
	}

	// Optional AMDGPU counters for a device explicitly selected by the launcher.
	private static String hardware(Minecraft client) {
		String card = System.getProperty("couchcraft.drmCard", "");
		if (card.matches("card[0-9]+")) {
			Path root = Path.of("/sys/class/drm", card, "device");
			try {
				int busy = Integer.parseInt(Files.readString(root.resolve("gpu_busy_percent")).trim());
				long used = Long.parseLong(Files.readString(root.resolve("mem_info_vram_used")).trim());
				long total = Long.parseLong(Files.readString(root.resolve("mem_info_vram_total")).trim());
				return String.format(Locale.ROOT, "GPU %d%%  |  VRAM %.1f / %.0f GiB", busy, used / 1073741824.0, total / 1073741824.0);
			} catch (IOException | NumberFormatException | SecurityException ignored) {
				// Device is unavailable. Use the game's own timing if provided.
			}
		}
		double gpu = client.getGpuUtilization();
		return gpu > 0 ? String.format(Locale.ROOT, "GPU %.0f%%", gpu) : "";
	}

	public static boolean draw(GuiGraphicsExtractor graphics, Minecraft client, boolean enabled) {
		if (!enabled || client.level == null || client.debugEntries.isOverlayVisible()) visible = false;
		if (!visible || client.gui.hud.isHidden() || client.gui.screen() != null) return false;
		long now = System.nanoTime();
		if (nextSample == 0 || now - nextSample >= 0) {
			nextSample = now + 500_000_000L;
			int fps = client.getFps();
			timing = String.format(Locale.ROOT, "%d FPS  |  %.1f ms", fps, 1000.0 / Math.max(1, fps));
			device = hardware(client);
		}
		int width = Math.max(client.font.width(timing), client.font.width(device));
		graphics.fill(3, 3, 11 + width, device.isEmpty() ? 17 : 28, 0xC0101520);
		graphics.text(client.font, timing, 7, 6, 0xFFA5F2D4, false);
		if (!device.isEmpty()) graphics.text(client.font, device, 7, 17, 0xFFFFFFFF, false);
		return true;
	}
}
