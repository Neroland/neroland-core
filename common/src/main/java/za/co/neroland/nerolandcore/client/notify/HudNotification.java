package za.co.neroland.nerolandcore.client.notify;

import java.util.Objects;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

/**
 * One card for Core's shared HUD notification stack ({@link NeroNotifications}). Build it with
 * {@link #builder(String)} and post it from client code.
 *
 * <p>A plain card is a dark panel with a coloured bar, an optional item icon, a title line in the accent colour
 * (with "+N more" when notifications were folded into it) and an optional second line. A mod that wants its own
 * look gives a {@link Painter} and a fixed size instead; the stack still owns where the card sits, how it slides
 * and how long it stays.
 *
 * <p>Client only. Carry no personal data you would not show the player anyway: a card is drawn for this player
 * alone and Core never logs or sends it.
 *
 * @since 1.28.0
 */
public final class HudNotification {

    /** Draws a custom card at the origin, inside {@code width x height} GUI pixels. Render thread only. */
    @FunctionalInterface
    public interface Painter {
        /**
         * @param graphics the HUD graphics, translated so the card's top-left is (0, 0)
         * @param font     the GUI font
         * @param ageMs    milliseconds since the card appeared, paused while the HUD is hidden
         * @param more     how many other notifications were folded into this card
         */
        void paint(GuiGraphicsExtractor graphics, Font font, long ageMs, int more);
    }

    /** Default time fully on screen. */
    public static final long DEFAULT_DURATION_MS = 4_000L;

    /** Default accent: Neroland cyan. */
    public static final int DEFAULT_ACCENT = 0xFF52D9F2;

    private final String source;
    private final Component title;
    @Nullable
    private final Component body;
    private final ItemStack icon;
    private final int accent;
    private final long durationMs;
    @Nullable
    private final String collapseKey;
    private final int more;
    @Nullable
    private final Painter painter;
    private final int width;
    private final int height;

    private HudNotification(Builder b) {
        this.source = b.source;
        this.title = b.title;
        this.body = b.body;
        this.icon = b.icon;
        this.accent = b.accent;
        this.durationMs = b.durationMs;
        this.collapseKey = b.collapseKey == null ? null : b.source + "/" + b.collapseKey;
        this.more = b.more;
        this.painter = b.painter;
        this.width = b.width;
        this.height = b.height;
    }

    /** Starts a card from the mod with this id. */
    public static Builder builder(String modId) {
        return new Builder(modId);
    }

    /** The posting mod's id. */
    public String source() {
        return this.source;
    }

    public Component title() {
        return this.title;
    }

    @Nullable
    public Component body() {
        return this.body;
    }

    public ItemStack icon() {
        return this.icon;
    }

    public int accent() {
        return this.accent;
    }

    public long durationMs() {
        return this.durationMs;
    }

    /** The collapse key, namespaced by the source mod so two mods never fold into each other. */
    @Nullable
    public String collapseKey() {
        return this.collapseKey;
    }

    public int more() {
        return this.more;
    }

    @Nullable
    public Painter painter() {
        return this.painter;
    }

    /** A painted card's width; 0 for a plain card (the stack sizes it). */
    public int width() {
        return this.width;
    }

    /** A painted card's height; 0 for a plain card. */
    public int height() {
        return this.height;
    }

    /** Builds a {@link HudNotification}. */
    public static final class Builder {
        private final String source;
        private Component title = Component.empty();
        @Nullable
        private Component body;
        private ItemStack icon = ItemStack.EMPTY;
        private int accent = DEFAULT_ACCENT;
        private long durationMs = DEFAULT_DURATION_MS;
        @Nullable
        private String collapseKey;
        private int more;
        @Nullable
        private Painter painter;
        private int width;
        private int height;

        private Builder(String source) {
            this.source = Objects.requireNonNull(source, "modId");
        }

        /** The first line, drawn in the accent colour. */
        public Builder title(Component title) {
            this.title = Objects.requireNonNull(title, "title");
            return this;
        }

        /** The second line. */
        public Builder body(@Nullable Component body) {
            this.body = body;
            return this;
        }

        /** A 16x16 item icon on the left. */
        public Builder icon(ItemStack icon) {
            this.icon = icon == null ? ItemStack.EMPTY : icon;
            return this;
        }

        /** ARGB accent for the bar and title; alpha 0 is taken as opaque. */
        public Builder accent(int argb) {
            this.accent = (argb >>> 24) == 0 ? 0xFF000000 | argb : argb;
            return this;
        }

        /** Time fully on screen, clamped to 1..15 s (shorter while other cards wait). */
        public Builder duration(long millis) {
            this.durationMs = NotificationStack.clampHold(millis);
            return this;
        }

        /**
         * Cards from the same mod with the same key fold into one "+N more" card while they wait, so a burst
         * never floods the corner.
         */
        public Builder collapseKey(@Nullable String key) {
            this.collapseKey = key;
            return this;
        }

        /** How many other notifications this card already stands for (shown as "+N more"). */
        public Builder more(int more) {
            this.more = Math.max(0, more);
            return this;
        }

        /** Draw the card yourself, {@code width x height} GUI pixels (each clamped to 16..256). */
        public Builder painter(int width, int height, Painter painter) {
            this.painter = Objects.requireNonNull(painter, "painter");
            this.width = Math.max(16, Math.min(256, width));
            this.height = Math.max(16, Math.min(256, height));
            return this;
        }

        public HudNotification build() {
            return new HudNotification(this);
        }
    }
}
