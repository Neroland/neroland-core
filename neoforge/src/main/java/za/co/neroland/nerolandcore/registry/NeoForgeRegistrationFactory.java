package za.co.neroland.nerolandcore.registry;

import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * NeoForge {@link RegistrationProvider.Factory}: each provider wraps a
 * {@link DeferredRegister}. The registers are collected per mod as they are created
 * (during that mod's {@code init()}) and attached to that mod's event bus by its
 * loader entry point via {@link #registerAll(IEventBus)}.
 *
 * <p>Registered via {@code META-INF/services/
 * za.co.neroland.nerolandcore.registry.RegistrationProvider$Factory}.
 */
public final class NeoForgeRegistrationFactory implements RegistrationProvider.Factory {

    private static final PendingRegistrations<DeferredRegister<?>> REGISTERS = new PendingRegistrations<>();

    /**
     * Attach the calling mod's DeferredRegisters to its event bus. Call it from the mod's constructor: the loader's
     * active container says which mod is calling, and other mods' registers are left for their own call.
     */
    public static void registerAll(IEventBus modEventBus) {
        REGISTERS.attach(ModLoadingContext.get().getActiveNamespace(), register -> register.register(modEventBus));
    }

    /** Name any mod whose registers never reached an event bus; its content is missing. Called once registration is over. */
    public static void reportUnattached() {
        for (String modId : REGISTERS.unattached()) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] {} created registrations but never attached them to its "
                    + "mod bus, so they were not registered", modId);
        }
    }

    @Override
    public void attach(Object loaderEventBus) {
        registerAll((IEventBus) loaderEventBus);
    }

    @Override
    public <T> RegistrationProvider<T> create(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        DeferredRegister<T> register = DeferredRegister.create(registryKey, modId);
        REGISTERS.add(modId, register);
        return new Provider<>(register, registryKey, modId);
    }

    private static final class Provider<T> implements RegistrationProvider<T> {

        private final DeferredRegister<T> register;
        private final ResourceKey<? extends Registry<T>> registryKey;
        private final String modId;

        Provider(DeferredRegister<T> register, ResourceKey<? extends Registry<T>> registryKey, String modId) {
            this.register = register;
            this.registryKey = registryKey;
            this.modId = modId;
        }

        @Override
        public <I extends T> RegistryEntry<I> register(String name, Function<ResourceKey<T>, I> factory) {
            Identifier id = Identifier.fromNamespaceAndPath(modId, name);
            ResourceKey<T> key = ResourceKey.create(registryKey, id);
            Supplier<I> supplier = () -> factory.apply(key);
            DeferredHolder<T, I> holder = register.register(name, supplier);
            return new RegistryEntry<>() {
                @Override
                public I get() {
                    return holder.get();
                }

                @Override
                public Identifier id() {
                    return id;
                }
            };
        }
    }
}
