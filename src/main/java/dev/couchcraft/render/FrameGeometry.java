package dev.couchcraft.render;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.core.Direction;

/** Only immutable model geometry crosses camera boundaries. */
public final class FrameGeometry {
    public static final boolean FULL_DETAIL = Boolean.getBoolean("couchcraft.fullFrames");
    public static final boolean FIXED_CLOTH = Boolean.getBoolean("couchcraft.fixedCloth");
    private static final IdentityHashMap<ItemQuads, ItemQuads> CACHE = new IdentityHashMap<>();
    public static final ThreadLocal<Boolean> DISTANT = ThreadLocal.withInitial(() -> false);

    public static synchronized ItemQuads distant(ItemQuads source) {
        if (source == null || source.all().size() < 12) return source;
        var hit = CACHE.get(source);
        if (hit != null) return hit;
        if (CACHE.size() >= 2048) CACHE.clear();
        var result = simplify(source);
        if (result != source && CACHE.size() < 10 && Boolean.getBoolean("couchcraft.traceGeometry"))
            System.out.println("Couchcraft item faces " + source.all().size() + " -> " + result.all().size());
        CACHE.put(source, result);
        return result;
    }

    // Generated sprites have two full faces, plus thin strips around the alpha contour.
    // Reject transforms, cubes, custom depths and any unexpected geometry.
    private static ItemQuads simplify(ItemQuads source) {
        var faces = new ArrayList<BakedQuad>();
        int balance = 0;
        for (var q : source.all()) {
            int front = 0;
            for (int i = 0; i < 4; i++) {
                float z = q.position(i).z();
                if (Math.abs(z - 7.5f/16) < 0.0008f) front++;
                else if (Math.abs(z - 8.5f/16) >= 0.0008f) return source;
            }
            if (q.direction().getAxis() == Direction.Axis.Z) {
                if (front != 0 && front != 4) return source;
                faces.add(q);
                balance += q.direction() == Direction.NORTH ? 1 : -1;
            } else if (front != 2) return source;
        }
        return faces.size() == 2 && balance == 0 ? ItemQuads.split(java.util.List.copyOf(faces)) : source;
    }
}
