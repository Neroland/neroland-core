package za.co.neroland.nerolandcore.mixin;

import java.util.Map;
import java.util.function.Function;

import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Loads structure templates outside the template cache's lock. Vanilla loads one inside
 * {@code ConcurrentHashMap.computeIfAbsent}. A template saved by an older Minecraft version is upgraded while it
 * loads, and that upgrade may wait for a worker; the waiting world-generation thread then picks up another chunk's
 * structures and asks the cache for a second template, which the map refuses with "Recursive update" and the world
 * crashes. Mod structures are usually saved once for many Minecraft versions, so this mostly happens with mods.
 *
 * <p>Two threads may now load the same template at once; the first one stored is the one both use.
 * {@code require = 0}: if another mod already replaced the call, its version stays.
 */
@Mixin(StructureTemplateManager.class)
public abstract class StructureTemplateManagerMixin {

    @Redirect(method = "get", require = 0, at = @At(value = "INVOKE",
            target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"))
    private <K, V> V nerolandcore$loadOutsideTheCacheLock(Map<K, V> cache, K id, Function<? super K, ? extends V> load) {
        V cached = cache.get(id);
        if (cached != null) {
            return cached;
        }
        V loaded = load.apply(id);
        if (loaded == null) {
            return null;
        }
        V first = cache.putIfAbsent(id, loaded);
        return first != null ? first : loaded;
    }
}
