package dev.couchcraft.render;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.WeakHashMap;

/** Patch Iris's in-memory sources only. A partial match never enables shadow skipping. */
public final class DerivativeViews {
    private static final String SUN = "/shaders/world0/deferred5.fsh";
    private static final String FOG = "/shaders/world0/composite.fsh";
    private static final String GI = "/shaders/program/Deferred2.glsl";
    private static final String UNIFORM = "uniform int ccEnclosedView;\n";
    private static final Map<FileSystem, Integer> loaded = new WeakHashMap<>();
    private static volatile WeakReference<Object> active = new WeakReference<>(null);

    private DerivativeViews() {}

    public static boolean supports(Object pack) {
        return pack != null && active.get() == pack;
    }

    public static synchronized void finish(Path directory, Object pack) {
        Integer mask = loaded.remove(directory.getFileSystem());
        active = new WeakReference<>(Integer.valueOf(7).equals(mask) ? pack : null);
    }

    public static String transform(Path file, String source) {
        String path = file.toAbsolutePath().normalize().toString();
        int bit = switch (path) {
            case SUN -> 1;
            case FOG -> 2;
            case GI -> 4;
            default -> 0;
        };
        if (bit == 0) return source;
        String uri = file.toUri().toString();
        if (!uri.endsWith("/Derivative.zip!" + path) && !uri.endsWith("/Derivative-Pro.zip!" + path))
            return source;
        String expected = switch (path) {
            case SUN -> "e78fbd17dba18b5610e0c82dc4f6e6b1811d4aff085f5e4fdead3b2111dc9a9a";
            case FOG -> "86984d6566055cd8c3fcf48cc440cd8550036a2673d0eb458472f488036e811d";
            default -> "0e7791447284396dc2d0fb88de1b07dd0e9ebe119697948e8c5b4cc1c729c9da";
        };
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8));
            if (!HexFormat.of().formatHex(digest).equals(expected)) return source;
        } catch (NoSuchAlgorithmException e) {
            return source;
        }
        String patched = switch (path) {
            case SUN -> source.replace("void main()", UNIFORM + "void main()")
                .replace("vec2 blockerSearch = BlockerSearch", "vec2 blockerSearch = ccEnclosedView != 0 ? vec2(0.0) : BlockerSearch")
                .replace("if (sssAmount > 1e-4)", "if (ccEnclosedView == 0 && sssAmount > 1e-4)")
                .replace("if (NdotL > 1e-3)", "if (ccEnclosedView == 0 && NdotL > 1e-3)");
            case FOG -> source.replace("void main()", UNIFORM + "void main()")
                .replace("fogData = vec4(0.0, 0.0, 0.0, 1.0);", "fogData = vec4(0.0, 0.0, 0.0, 1.0);\n    if (ccEnclosedView != 0) return;");
            default -> UNIFORM + source.replace("currLight.rgb = CalculateRSM", "if (ccEnclosedView == 0) currLight.rgb = CalculateRSM");
        };
        synchronized (DerivativeViews.class) {
            loaded.merge(file.getFileSystem(), bit, (a, b) -> a | b);
        }
        return patched;
    }
}
