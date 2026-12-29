package dev.couchcraft.render;

public final class CompactDebugTest {
    public static void main(String[] args) {
        if (CompactDebug.backendColor("OpenGL") != 0xFF61B7FF
            || CompactDebug.backendColor("Vulkan") != 0xFFFF6464
            || CompactDebug.backendColor("Other") != 0xFFFFFFFF)
            throw new AssertionError("Unexpected renderer colour");
    }
}
