package za.co.neroland.nerolandcore.neoforge;

import net.neoforged.bus.api.IEventBus;
//? if >=1.20.4 <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

import za.co.neroland.nerolandcore.client.TrashCanScreen;
import za.co.neroland.nerolandcore.registry.ModMenuTypes;

/**
 * NeoForge client setup — registers the screens for Core's shared block menus.
 * Loaded only on the client (gated behind {@code Dist.CLIENT} in the entry point),
 * so its client-only references never touch a dedicated server.
 */
public final class NeoForgeClientSetup {

    private NeoForgeClientSetup() {
    }

    /** The shared HUD notification stack every Nero mod posts to (1.28.0), above every vanilla layer. */
    private static void registerNotifications(IEventBus modEventBus) {
        //? if >=26.4 {
        // NeoForge renamed gui layers to hud layers during the 26.4 beta (26.4.0.6-beta).
        modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterHudLayersEvent event) ->
                event.registerAboveAll(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                        za.co.neroland.nerolandcore.NerolandCoreCommon.MOD_ID, "notifications"),
                        graphics -> za.co.neroland.nerolandcore.client.notify.NotificationHud.render(graphics)));
        //?} else if >=1.20.5 {
        /*modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiLayersEvent event) ->
                event.registerAboveAll(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                        za.co.neroland.nerolandcore.NerolandCoreCommon.MOD_ID, "notifications"),
                        (graphics, delta) -> za.co.neroland.nerolandcore.client.notify.NotificationHud.render(graphics)));
        *///?} else {
        /*modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterGuiOverlaysEvent event) ->
                event.registerAboveAll(net.minecraft.resources.Identifier.fromNamespaceAndPath(
                        za.co.neroland.nerolandcore.NerolandCoreCommon.MOD_ID, "notifications"),
                        (gui, graphics, delta, width, height) ->
                                za.co.neroland.nerolandcore.client.notify.NotificationHud.render(graphics)));
        *///?}
    }

    /** Vein mining (1.34.0): the Vein Mine key and the client tick that reports it. */
    private static void registerVeinMining(IEventBus modEventBus) {
        modEventBus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) ->
                za.co.neroland.nerolandcore.client.veinmine.VeinMineKeys.all().forEach(event::register));
        //? if >=1.20.5 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ClientTickEvent.Post event) ->
                        za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick());
        //?} else {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.TickEvent.ClientTickEvent event) -> {
                    if (event.phase == net.neoforged.neoforge.event.TickEvent.Phase.END) {
                        za.co.neroland.nerolandcore.client.veinmine.VeinMineClient.tick();
                    }
                });
        *///?}
    }

    //? if >=1.20.4 {
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(NeoForgeClientSetup::onRegisterScreens);
        registerNotifications(modEventBus);
        registerVeinMining(modEventBus);
        // Nero Mods Demo (26.3+): the button on the singleplayer world list.
        //? if >=26.3 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) ->
                        za.co.neroland.nerolandcore.demo.DemoClient.afterScreenInit(event.getScreen(), event::addListener));
        //?}
    }

    //? if >=26.4 {
    // 26.4 keeps menu screens in a client registry, filled through RegisterEvent.
    private static void onRegisterScreens(net.neoforged.neoforge.registries.RegisterEvent event) {
        event.register(net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN, helper -> {
            screen(helper, ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
            screen(helper, ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
        });
    }

    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void screen(net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper<
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<?, ?>> helper,
                    net.minecraft.world.inventory.MenuType<M> type,
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> constructor) {
        helper.register(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), constructor);
    }
    //?} else {
    /*private static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
        event.register(ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
    }
    *///?}
    //?} else {
    /*public static void init(IEventBus modEventBus) {
        registerNotifications(modEventBus);
        registerVeinMining(modEventBus);
        modEventBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
                event.enqueueWork(() -> {
                    net.minecraft.client.gui.screens.MenuScreens.register(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
                    net.minecraft.client.gui.screens.MenuScreens.register(ModMenuTypes.ORE_RECLAIMER.get(),
                            za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
                }));
    }
    *///?}
}
