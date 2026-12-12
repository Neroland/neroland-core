package za.co.neroland.nerolandcore.upgrade;

import java.util.List;

import net.minecraft.network.chat.Component;

/**
 * A menu slot that can explain, on hover, what it accepts. Implement it on a {@link net.minecraft.world.inventory.Slot}
 * subclass (usually an upgrade or module slot) and return the lines from {@link UpgradeHints}. The client draws them
 * through {@code za.co.neroland.nerolandcore.client.UpgradeSlotTooltip} while the slot is empty and hovered.
 *
 * <p>The lines are fixed text built from translation keys: never put a player name or any other personal data in
 * them.
 *
 * @since 1.35.0
 */
public interface HintedSlot {

    /** The hover lines for this slot while it is empty; an empty list shows nothing. */
    List<Component> slotHint();
}
