package dev.couchcraft.network;

import java.lang.reflect.Method;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.multiplayer.ServerData;

/** Optional ViaFabricPlus API. Do not change the global client or LAN protocol. */
final class ServerProtocols {
    private record Adapter(Object translator, Method registered, Method lookup, Method assign) {}
    private static final Adapter VIA = load();

    private static Adapter load() {
        if (!FabricLoader.getInstance().isModLoaded("viafabricplus")) return null;
        try {
            var protocol = Class.forName("com.viaversion.viaversion.api.protocol.version.ProtocolVersion");
            var api = Class.forName("com.viaversion.viafabricplus.ViaFabricPlus").getMethod("api");
            var translation = api.getReturnType().getMethod("protocolTranslation");
            return new Adapter(translation.invoke(api.invoke(null)),
                protocol.getMethod("isRegistered", int.class), protocol.getMethod("getProtocol", int.class),
                translation.getReturnType().getMethod("setServerVersion", ServerData.class, protocol));
        } catch (ReflectiveOperationException | LinkageError e) {
            System.getLogger("Couchcraft").log(System.Logger.Level.WARNING, "ViaFabricPlus API unavailable", e);
            return null;
        }
    }

    static boolean supports(ServerData server) {
        int id = server.protocol;
        if (VIA == null || server.state() != ServerData.State.INCOMPATIBLE
                || id < 47 || id >= SharedConstants.getCurrentVersion().protocolVersion()) return false;
        try {
            return (boolean) VIA.registered.invoke(null, id);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    static ServerData forConnection(ServerData ping, ServerData selected) {
        if (!supports(ping)) return selected;
        try {
            // Keep the override off the saved favorite, including when pack policy creates a new entry.
            var target = new ServerData(selected.name, selected.ip, ServerData.Type.OTHER);
            target.copyFrom(selected);
            target.setResourcePackStatus(selected.getResourcePackStatus());
            VIA.assign.invoke(VIA.translator, target, VIA.lookup.invoke(null, ping.protocol));
            return target;
        } catch (ReflectiveOperationException e) {
            System.getLogger("Couchcraft").log(System.Logger.Level.WARNING, "Cannot select server protocol", e);
            return selected;
        }
    }
}
