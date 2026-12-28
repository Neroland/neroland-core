package za.co.neroland.nerolandcore.registry;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.bus.BusGroup;
//?} else {
/*import net.minecraftforge.eventbus.api.IEventBus;
*///?}
//? if >=26.4 {
import net.minecraftforge.fml.ActiveModContainer;
//?} else {
/*import net.minecraftforge.fml.ModLoadingContext;
*///?}
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Forge {@link RegistrationProvider.Factory}: each provider wraps a Forge
 * {@link DeferredRegister}. The registers are collected per mod as they are created
 * (during that mod's {@code init()}) and attached to that mod's bus group by its
 * loader entry point via {@link #registerAll(BusGroup)}.
 *
 * <p>Registered via {@code META-INF/services/
 * za.co.neroland.nerolandcore.registry.RegistrationProvider$Factory}.
 */
public final class ForgeRegistrationFactory implements RegistrationProvider.Factory {

    // Mod constructors create providers concurrently; additions and attachment must share a lock.
    private static final PendingRegistrations<DeferredRegister<?>> REGISTERS = new PendingRegistrations<>();

    /**
     * Attach the calling mod's DeferredRegisters to its bus group. Call it from the mod's constructor: the loader's
     * active container says which mod is calling, and other mods' registers are left for their own call.
     */
    //? if >=1.21.6 {
    public static void registerAll(BusGroup modBusGroup) {
    //?} else {
    /*public static void registerAll(IEventBus modBusGroup) {
    *///?}
        REGISTERS.attach(callingMod(), register -> register.register(modBusGroup));
    }

    private static String callingMod() {
        //? if >=26.4 {
        return ActiveModContainer.getNamespace();
        //?} else {
        /*return ModLoadingContext.get().getActiveNamespace();
        *///?}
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
        //? if >=1.21.6 {
        registerAll((BusGroup) loaderEventBus);
        //?} else {
        /*registerAll((IEventBus) loaderEventBus);
        *///?}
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
            KeptValue<I> value = new KeptValue<>(() -> factory.apply(key));
            RegistryObject<I> holder = register.register(name, value::create);
            return new RegistryEntry<>() {
                @Override
                public I get() {
                    return value.get(holder::isPresent, holder);
                }

                @Override
                public Identifier id() {
                    return id;
                }
            };
        }
    }
}
