package za.co.neroland.nerolandcore.client;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.upgrade.HintedSlot;
import za.co.neroland.nerolandcore.upgrade.UpgradeHints;

/**
 * Client side of {@link HintedSlot}: shows an empty hinted slot's lines as a tooltip at the mouse. Call it from a
 * container screen's render pass with its hovered slot (deferred on 1.21.6+, drawn at once before that, so call it
 * after the screen's own parts there).
 *
 * @since 1.35.0
 */
public final class UpgradeSlotTooltip {

    private UpgradeSlotTooltip() {
    }

    /** Shows {@code hovered}'s hint if it is an empty {@link HintedSlot}; returns whether anything was shown. */
    public static boolean show(GuiGraphicsExtractor graphics, Font font, @Nullable Slot hovered, int mouseX,
            int mouseY) {
        List<Component> lines = UpgradeHints.linesFor(hovered);
        if (lines.isEmpty()) {
            return false;
        }
        //? if >=1.21.6 {
        graphics.setComponentTooltipForNextFrame(font, lines, mouseX, mouseY);
        //?} else {
        /*graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        *///?}
        return true;
    }
}
