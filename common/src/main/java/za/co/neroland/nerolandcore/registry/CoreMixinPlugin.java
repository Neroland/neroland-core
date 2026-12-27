package za.co.neroland.nerolandcore.registry;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Mixin config plugin for {@code nerolandcore-common.mixins.json}. Every mixin in the config applies as listed;
 * the plugin only adds the loader-specific ones, which exist only in that loader's jar:
 *
 * <ul>
 *   <li>MinecraftForge: {@code forge.ForgeRegistryLegacyAliasMixin}, which keeps a saved Forge registry alias for
 *       a moved id ({@link LegacyIds}) from hiding the old id while its home mod still registers it.</li>
 *   <li>MinecraftForge for 1.21.6 to 1.21.10: {@code forge.BlockEntityCapsSaveMixin}, which lets a chunk that is still
 *       being generated save a block entity that has capabilities.</li>
 * </ul>
 *
 * <p>The loader is recognised by a resource lookup, so no loader class is loaded early.
 *
 * @since 1.37.1
 */
public final class CoreMixinPlugin implements IMixinConfigPlugin {

    private static final String FORGE_REGISTRY = "net/minecraftforge/registries/ForgeRegistry.class";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        ClassLoader loader = CoreMixinPlugin.class.getClassLoader();
        if (loader != null && loader.getResource(FORGE_REGISTRY) != null) {
            //? if >=1.21.6 && <1.21.11 {
            /*return List.of("forge.ForgeRegistryLegacyAliasMixin", "forge.BlockEntityCapsSaveMixin");
            *///?} else {
            return List.of("forge.ForgeRegistryLegacyAliasMixin");
            //?}
        }
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
