package za.co.neroland.nerolandcore.forge;

import net.minecraft.client.gui.screens.MenuScreens;
//? if >=1.21.6 {
import net.minecraftforge.eventbus.api.bus.BusGroup;
//?} else {
/*import net.minecraftforge.eventbus.api.IEventBus;
*///?}
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.client.TrashCanScreen;
import za.co.neroland.nerolandcore.registry.ModMenuTypes;

/**
 * Forge client setup — registers the screens for Core's shared block menus on the
 * main thread during {@code FMLClientSetupEvent}. Loaded only on the client (gated
 * behind {@code Dist.CLIENT} in the entry point).
 */
public final class ForgeClientSetup {

    private ForgeClientSetup() {
    }

    //? if >=1.21.9 {
    public static void init(BusGroup modBusGroup) {
        FMLClientSetupEvent.getBus(modBusGroup).addListener(ForgeClientSetup::onClientSetup);
        registerNotifications(() -> ForgeNotificationHud.register());
        // Vein mining (1.34.0): the Vein Mine key and the client tick that reports it.
        net.minecraftforge.client.event.RegisterKeyMappingsEvent.BUS.addListener(event ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineKeys.all().forEach(event::register));
        net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(event ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick());
    }
    //?} else if >=1.21.6 {
    /*public static void init(BusGroup modBusGroup) {
        FMLClientSetupEvent.getBus(modBusGroup).addListener(ForgeClientSetup::onClientSetup);
        registerNotifications(() -> ForgeNotificationHud.register(modBusGroup));
        net.minecraftforge.client.event.RegisterKeyMappingsEvent.getBus(modBusGroup).addListener(event ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineKeys.all().forEach(event::register));
        net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(event ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick());
    }
    *///?} else if >=1.20.5 {
    /*public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ForgeClientSetup::onClientSetup);
        registerNotifications(() -> ForgeNotificationHud.register(modEventBus));
        modEventBus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineKeys.all().forEach(event::register));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.TickEvent.ClientTickEvent.Post event) ->
                        za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick());
    }
    *///?} else {
    /*public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ForgeClientSetup::onClientSetup);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.client.event.RenderGuiEvent.Post event) ->
                        za.co.neroland.nerolandcore.client.notify.NotificationHud.render(event.getGuiGraphics()));
        modEventBus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineKeys.all().forEach(event::register));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.TickEvent.ClientTickEvent event) -> {
                    if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                        za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick();
                    }
                });
    }
    *///?}

    //? if >=1.20.5 {
    /** The shared HUD notification stack (1.28.0), unless this Forge build predates the overlay-layer event. */
    private static void registerNotifications(Runnable register) {
        try {
            Class.forName(ForgeNotificationHud.EVENT_CLASS, false, ForgeClientSetup.class.getClassLoader());
            register.run();
        } catch (ClassNotFoundException | LinkageError e) {
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] This Forge build has no GUI overlay layer event; Nero "
                    + "mods' HUD notifications are off. Update Forge to the latest build for your version.");
        }
    }
    //?}

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ForgeClientSetup::registerScreens);
        // Nero Mods Demo (26.3+): the button on the singleplayer world list.
        //? if >=26.3 {
        net.minecraftforge.client.event.ScreenEvent.Init.Post.BUS.addListener(e ->
                za.co.neroland.nerolandcore.demo.DemoClient.afterScreenInit(e.getScreen(), e::addListener));
        //?}
    }

    private static void registerScreens() {
        try {
            //? if >=26.4 {
            screen(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
            screen(ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
            //?} else {
            /*MenuScreens.register(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
            MenuScreens.register(ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
            *///?}
        } catch (NoClassDefFoundError | ExceptionInInitializerError brokenMenuScreens) {
            // MC-NEROLAND-CORE-8: vanilla's MenuScreens failed its static initialiser before we got here,
            // because another mod's mixin into a screen class it loads crashed (MixinTransformerError). The JVM
            // then refuses the class for everyone, so this call is only a secondary victim: the original failure
            // has already been logged and reported by the mod that first touched MenuScreens, and the client
            // cannot finish loading either way. Log at WARN (not reported) instead of adding a misleading
            // Neroland-attributed crash on top of the real one.
            NerolandCoreCommon.LOGGER.warn("[Neroland Core] Could not register the Trash Can screen: vanilla's "
                    + "MenuScreens failed to initialise earlier in startup, which is usually another mod's mixin "
                    + "failing to apply. Check the log above for the first MenuScreens / MixinTransformerError.",
                    brokenMenuScreens);
        }
    }

    //? if >=26.4 {
    // 26.4 keeps menu screens in a client registry. Forge 26.4 freezes the client registries before mods load and
    // fires no register event for them, so the registry is opened just long enough to add Core's two screens.
    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void screen(net.minecraft.world.inventory.MenuType<? extends M> type, MenuScreens.ScreenConstructor<M, U> ctor) {
        registerClient(net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN,
                net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), ctor);
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerClient(net.minecraft.core.Registry<T> registry,
            net.minecraft.resources.Identifier id, T value) {
        net.minecraft.core.MappedRegistry<T> mapped = (net.minecraft.core.MappedRegistry<T>) registry;
        mapped.unfreeze();
        try {
            net.minecraft.core.Registry.register(mapped, id, value);
        } finally {
            mapped.freeze();
        }
    }
    //?}
}
