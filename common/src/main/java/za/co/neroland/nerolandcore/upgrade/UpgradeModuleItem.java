package za.co.neroland.nerolandcore.upgrade;

import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.ore.TooltipItem;

/**
 * A machine upgrade-module card ({@code nerolandcore:speed_module}, {@code efficiency_module},
 * {@code range_module}, {@code capacity_module}). Each registered item fixes its {@link UpgradeType}, so a
 * card is identified by its item alone (no data component) and fits every machine built on Core's upgrade
 * framework, whichever mod ships the machine. Machines recognise cards through
 * {@link UpgradeModules#CLASSIFIER}, which also accepts any item in the {@code neroland:upgrades/*} tags.
 *
 * @since 1.33.0
 */
public class UpgradeModuleItem extends TooltipItem {

    private final UpgradeType type;

    public UpgradeModuleItem(Properties properties, UpgradeType type) {
        super(properties, tooltipKeyFor(type), ChatFormatting.GRAY);
        this.type = type;
    }

    /** The upgrade type this card provides. */
    public UpgradeType moduleType() {
        return this.type;
    }

    /** The upgrade type of {@code stack} if it is one of these cards, else {@code null}. */
    @Nullable
    public static UpgradeType typeOf(ItemStack stack) {
        return stack.getItem() instanceof UpgradeModuleItem module ? module.moduleType() : null;
    }

    /** The tooltip translation key of a card of {@code type}, e.g. {@code item.nerolandcore.speed_module.tooltip}. */
    public static String tooltipKeyFor(UpgradeType type) {
        return "item.nerolandcore." + type.name().toLowerCase(Locale.ROOT) + "_module.tooltip";
    }
}
