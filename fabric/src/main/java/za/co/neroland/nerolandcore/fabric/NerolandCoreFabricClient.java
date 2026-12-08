package za.co.neroland.nerolandcore.fabric;

import net.fabricmc.api.ClientModInitializer;
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.Identifier;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.client.TrashCanScreen;
import za.co.neroland.nerolandcore.client.notify.NotificationHud;
import za.co.neroland.nerolandcore.registry.ModMenuTypes;

/** Fabric client entry point for Neroland Core. */
public final class NerolandCoreFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        NerolandCoreCommon.LOGGER.info("[Neroland Core] Fabric client bootstrap");
        // Clientbound receivers (client-only API) — registered here, off the dedicated server.
        FabricNetwork.registerClient();
        // Menu screens for Core's shared block GUIs.
        //? if >=26.4 {
        /*menuScreen(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
        menuScreen(ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
        *///?} else {
        MenuScreens.register(ModMenuTypes.TRASH_CAN.get(), TrashCanScreen::new);
        MenuScreens.register(ModMenuTypes.ORE_RECLAIMER.get(), za.co.neroland.nerolandcore.client.OreReclaimerScreen::new);
        //?}
        // The shared HUD notification stack every Nero mod posts to (1.28.0).
        //? if >=1.21.6 {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "notifications"),
                //? if >=26.4 {
                /*graphics -> NotificationHud.render(graphics));
                *///?} else {
                (graphics, delta) -> NotificationHud.render(graphics));
                //?}
        //?} else {
        /*HudRenderCallback.EVENT.register((graphics, delta) -> NotificationHud.render(graphics));
        *///?}
        // Nero Mods Demo (26.3+): the button on the singleplayer world list.
        //? if >=26.3 {
        /*net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, w, h) ->
                za.co.neroland.nerolandcore.demo.DemoClient.afterScreenInit(screen,
                        net.fabricmc.fabric.api.client.screen.v1.Screens.getWidgets(screen)::add));
        *///?}
    }
    //? if >=26.4 {

    /*// 26.4 keeps menu screens in a client registry; Fabric leaves it open until mod initialisation ends.
    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void menuScreen(net.minecraft.world.inventory.MenuType<M> type, MenuScreens.ScreenConstructor<M, U> constructor) {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN,
                net.minecraft.resources.ResourceKey.create(net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN,
                        net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type)),
                constructor);
    }
    *///?}
}
