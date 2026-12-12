package za.co.neroland.nerolandcore.upgrade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

import org.jetbrains.annotations.Nullable;

/**
 * Builds the hover hint for an empty upgrade slot: a title, "Accepts:" and one line per accepted module, for example
 *
 * <pre>
 * Upgrade slot
 * Accepts:
 *  • Speed Module
 *  • Efficiency Module
 * </pre>
 *
 * <p>Core's four module types are named by their item names; a mod adds its own modules with
 * {@link Builder#accepts(Component)} and an extra line (stack limit, effect) with {@link Builder#note(Component)}.
 * Hand the result to a {@link HintedSlot}.
 *
 * @since 1.35.0
 */
public final class UpgradeHints {

    /** Every Core module type, in display order. */
    public static final UpgradeType[] ALL_TYPES = UpgradeType.values();

    private UpgradeHints() {
    }

    /** A builder whose title is "Upgrade slot". */
    public static Builder builder() {
        return new Builder(Component.translatable("upgrade.nerolandcore.slot.title"));
    }

    /** A builder with a custom title, for example "Module slot". */
    public static Builder builder(Component title) {
        return new Builder(title);
    }

    /** The hint for a slot that takes the given Core module types. */
    public static List<Component> forTypes(UpgradeType... types) {
        return builder().accepts(types).build();
    }

    /** The item name of Core's module card for {@code type}, for example "Speed Module". */
    public static Component typeName(UpgradeType type) {
        return Component.translatable("item.nerolandcore." + type.name().toLowerCase(Locale.ROOT) + "_module");
    }

    /**
     * The hint lines for {@code slot} if it is an empty {@link HintedSlot}, otherwise an empty list. Screens call
     * this with their hovered slot.
     */
    public static List<Component> linesFor(@Nullable Slot slot) {
        if (slot instanceof HintedSlot hinted && !slot.hasItem()) {
            List<Component> lines = hinted.slotHint();
            return lines == null ? Collections.emptyList() : lines;
        }
        return Collections.emptyList();
    }

    /** Builds the hint lines. Reusable: {@link #build()} returns a fresh, unmodifiable list each time. */
    public static final class Builder {
        private final Component title;
        private final List<Component> accepted = new ArrayList<>();
        private final List<Component> notes = new ArrayList<>();

        private Builder(Component title) {
            this.title = title;
        }

        /** Accept Core's module cards of these types (and anything in their {@code neroland:upgrades/*} tags). */
        public Builder accepts(UpgradeType... types) {
            for (UpgradeType type : types) {
                this.accepted.add(typeName(type));
            }
            return this;
        }

        /** Accept a module named {@code name}, usually a mod's own item name. */
        public Builder accepts(Component name) {
            this.accepted.add(name);
            return this;
        }

        /** Add a grey line under the list, for example a stack limit. */
        public Builder note(Component note) {
            this.notes.add(note);
            return this;
        }

        public List<Component> build() {
            List<Component> lines = new ArrayList<>();
            lines.add(this.title.copy().withStyle(ChatFormatting.GOLD));
            if (this.accepted.isEmpty()) {
                lines.add(Component.translatable("upgrade.nerolandcore.slot.accepts_nothing")
                        .withStyle(ChatFormatting.GRAY));
            } else {
                lines.add(Component.translatable("upgrade.nerolandcore.slot.accepts").withStyle(ChatFormatting.GRAY));
                for (Component name : this.accepted) {
                    lines.add(Component.translatable("upgrade.nerolandcore.slot.entry", name)
                            .withStyle(ChatFormatting.AQUA));
                }
            }
            for (Component note : this.notes) {
                lines.add(note.copy().withStyle(ChatFormatting.DARK_GRAY));
            }
            return Collections.unmodifiableList(lines);
        }
    }
}
