package za.co.neroland.nerolandcore.client.hologram;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import za.co.neroland.nerolandcore.client.mesh.QuadMesh;

/**
 * A small set of built hologram meshes, each kept until what it shows changes. The least recently drawn goes first
 * when there are more than the limit. Use it on the render thread only, and {@link #clear} it when the client leaves
 * a world.
 *
 * @param <K> what a mesh belongs to, such as a block position
 * @since 1.38.0
 */
public final class HologramCache<K> {

    private record Entry(long version, QuadMesh mesh) {
    }

    private final int limit;
    private final Map<K, Entry> entries = new LinkedHashMap<>(16, 0.75F, true);

    /** A cache of at most {@code limit} meshes (at least one). */
    public HologramCache(int limit) {
        this.limit = Math.max(1, limit);
    }

    /**
     * The mesh for {@code key}, built again only when {@code version} differs from the last call's. Use a counter or a
     * hash of what the mesh shows as the version.
     */
    public QuadMesh get(K key, long version, Supplier<QuadMesh> build) {
        Entry entry = this.entries.get(key);
        if (entry == null || entry.version() != version) {
            entry = new Entry(version, build.get());
            this.entries.put(key, entry);
            if (this.entries.size() > this.limit) {
                Iterator<K> oldest = this.entries.keySet().iterator();
                oldest.next();
                oldest.remove();
            }
        }
        return entry.mesh();
    }

    /** Forgets one mesh, such as that of a block that was removed. */
    public void forget(K key) {
        this.entries.remove(key);
    }

    /** Forgets everything. */
    public void clear() {
        this.entries.clear();
    }

    public int size() {
        return this.entries.size();
    }
}
