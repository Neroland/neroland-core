package za.co.neroland.nerolandcore.forge;

//? if >=1.20.5 {
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
//? if <1.21.6 {
/*import net.minecraftforge.eventbus.api.IEventBus;
*///?} else if <1.21.9 {
/*import net.minecraftforge.eventbus.api.bus.BusGroup;
*///?}

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.client.notify.NotificationHud;

/**
 * The shared HUD notification layer (1.28.0). Only this class names Forge's overlay-layer event, so the client
 * wiring still links on a Forge build that predates it (checked with {@link #EVENT_CLASS} first). Before 1.20.5
 * the layer is drawn from {@code RenderGuiEvent.Post} in {@link ForgeClientSetup} instead.
 */
final class ForgeNotificationHud {

    static final String EVENT_CLASS = "net.minecraftforge.client.event.AddGuiOverlayLayersEvent";

    private ForgeNotificationHud() {
    }

    private static Identifier id() {
        return Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, "notifications");
    }

    //? if >=1.21.9 {
    static void register() {
        AddGuiOverlayLayersEvent.BUS.addListener(event -> event.getLayeredDraw().add(id(),
                (graphics, delta) -> NotificationHud.render(graphics)));
    }
    //?} else if >=1.21.6 {
    /*static void register(BusGroup modBusGroup) {
        AddGuiOverlayLayersEvent.getBus(modBusGroup).addListener(event -> event.getLayeredDraw().add(id(),
                (graphics, delta) -> NotificationHud.render(graphics)));
    }
    *///?} else {
    /*static void register(IEventBus modEventBus) {
        modEventBus.addListener((AddGuiOverlayLayersEvent event) -> event.getLayeredDraw().add(id(),
                (graphics, delta) -> NotificationHud.render(graphics)));
    }
    *///?}
}
//?}
