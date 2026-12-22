package dev.couchcraft.context;

public final class IrisRebuild {
	private static int localDepth;

	private IrisRebuild() {}

	public static boolean localRebuild() {
		return localDepth != 0;
	}

	/** Shader initialization for another view of the same dimension does not invalidate its neighbours. */
	public static void rebuild(Runnable action) {
		boolean local = Couch.isGuestActive() && Couch.primary().player() != null
			&& Couch.current().player() != null
			&& Couch.primary().player().level().dimension().equals(Couch.current().player().level().dimension());
		if (local) localDepth++;
		try {
			action.run();
		} finally {
			if (local) localDepth--;
		}
	}
}
