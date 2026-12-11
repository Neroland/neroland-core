package za.co.neroland.nerolandcore.upgrade;

import java.util.Locale;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * The shared upgrade modules every Nero machine accepts. Hand {@link #CLASSIFIER} to an
 * {@link UpgradeContainer} and the machine takes Core's four module cards ({@link UpgradeModuleItem}) and any
 * item a mod or data pack adds to one of the four {@code neroland:upgrades/*} item tags:
 *
 * <ul>
 *   <li>{@link #SPEED_TAG} {@code neroland:upgrades/speed}</li>
 *   <li>{@link #EFFICIENCY_TAG} {@code neroland:upgrades/efficiency}</li>
 *   <li>{@link #RANGE_TAG} {@code neroland:upgrades/range}</li>
 *   <li>{@link #CAPACITY_TAG} {@code neroland:upgrades/capacity}</li>
 * </ul>
 *
 * <p>An item in more than one tag counts as the first type in that order.
 *
 * @since 1.33.0
 */
public final class UpgradeModules {

    public static final TagKey<Item> SPEED_TAG = tag(UpgradeType.SPEED);
    public static final TagKey<Item> EFFICIENCY_TAG = tag(UpgradeType.EFFICIENCY);
    public static final TagKey<Item> RANGE_TAG = tag(UpgradeType.RANGE);
    public static final TagKey<Item> CAPACITY_TAG = tag(UpgradeType.CAPACITY);

    /** The classifier every machine built on Core's upgrade framework should use. */
    public static final UpgradeContainer.Classifier CLASSIFIER = UpgradeModules::typeOf;

    private UpgradeModules() {
    }

    /** The upgrade type {@code stack} provides, or {@code null} if it is not an upgrade module. */
    @Nullable
    public static UpgradeType typeOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        UpgradeType card = UpgradeModuleItem.typeOf(stack);
        if (card != null) {
            return card;
        }
        for (UpgradeType type : UpgradeType.values()) {
            if (stack.is(tagFor(type))) {
                return type;
            }
        }
        return null;
    }

    /** Whether {@code stack} is an upgrade module of any type. */
    public static boolean isModule(ItemStack stack) {
        return typeOf(stack) != null;
    }

    /** The {@code neroland:upgrades/<type>} item tag for {@code type}. */
    public static TagKey<Item> tagFor(UpgradeType type) {
        return switch (type) {
            case SPEED -> SPEED_TAG;
            case EFFICIENCY -> EFFICIENCY_TAG;
            case RANGE -> RANGE_TAG;
            case CAPACITY -> CAPACITY_TAG;
        };
    }

    private static TagKey<Item> tag(UpgradeType type) {
        return TagKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("neroland", "upgrades/" + type.name().toLowerCase(Locale.ROOT)));
    }
}
