package dev.couchcraft.context;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.fabricmc.loader.api.FabricLoader;

/** Optional adapter for the experimental multi-view Iris build. */
final class IrisViews {
	private static final MethodHandle SELECT = resolve("selectView");
	private static final MethodHandle RELEASE = resolve("releaseView");

	private static MethodHandle resolve(String method) {
		if (!FabricLoader.getInstance().isModLoaded("iris")) return null;
		try {
			Class<?> type = Class.forName("net.irisshaders.iris.pipeline.PipelineManager");
			return MethodHandles.publicLookup().findStatic(type, method, MethodType.methodType(void.class, int.class));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Couchcraft requires the multi-view Iris build", e);
		}
	}

	private static void invoke(MethodHandle handle, int slot) {
		if (handle == null) return;
		try {
			handle.invokeExact(slot);
		} catch (Throwable t) {
			throw new IllegalStateException("Iris view " + slot, t);
		}
	}

	static void select(int slot) { invoke(SELECT, slot); }
	static void release(int slot) { invoke(RELEASE, slot); }
}
