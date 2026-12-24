package za.co.neroland.nerolandcore.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * The deferred registers waiting for their mod's event bus, kept per mod. Mods are constructed in parallel, so one
 * mod's {@link #attach} may run while another is still creating registers: it must only take its own, or a sibling's
 * registers would sit on its bus and be skipped together with it when it fails.
 */
final class PendingRegistrations<T> {

    private final Map<String, Owner<T>> owners = new TreeMap<>();

    /** Hold a register until its mod attaches; if the mod already has, attach it straight away. */
    synchronized void add(String modId, T register) {
        Owner<T> owner = owner(modId);
        owner.pending.add(register);
        if (owner.attach != null) {
            owner.drain();
        }
    }

    /** Attach everything {@code modId} has created so far, and whatever it creates later. */
    synchronized void attach(String modId, Consumer<? super T> attach) {
        Owner<T> owner = owner(modId);
        owner.attach = attach;
        owner.drain();
    }

    /** The mods that created registers but never attached them. */
    synchronized List<String> unattached() {
        List<String> modIds = new ArrayList<>();
        owners.forEach((modId, owner) -> {
            if (owner.attach == null) {
                modIds.add(modId);
            }
        });
        return modIds;
    }

    private Owner<T> owner(String modId) {
        return owners.computeIfAbsent(modId, id -> new Owner<>());
    }

    private static final class Owner<T> {

        private final List<T> pending = new ArrayList<>();
        private Consumer<? super T> attach;

        /** A register leaves the list only once attached, so a failed one is retried by the next attach. */
        private void drain() {
            while (!pending.isEmpty()) {
                attach.accept(pending.get(0));
                pending.remove(0);
            }
        }
    }
}
