package za.co.neroland.nerolandcore.client.notify;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import za.co.neroland.nerolandcore.NerolandCoreCommon;
import za.co.neroland.nerolandcore.config.CoreConfig;

/**
 * Draws Core's shared notification stack ({@link NeroNotifications}): one HUD layer, registered by each loader's
 * client setup above every vanilla layer. Cards stack downward from the chosen top corner, below any reserved
 * panel, and slide in from that side. On the right the stack starts below the status-effect icons. On narrow
 * screens a plain card narrows to keep clear of the boss bar.
 *
 * <p>Nothing is drawn, and nothing ages, while the debug screen (F3) is open or the HUD is hidden (F1). Leaving a
 * world or server forgets every card. Render thread only.
 *
 * @since 1.28.0
 */
public final class NotificationHud {

    private static final int MARGIN = 4;
    private static final int GAP = 3;
    private static final int PLAIN_HEIGHT = 26;
    private static final int TEXT_X = 26;
    private static final int MIN_WIDTH = 110;
    private static final int MAX_WIDTH = 190;
    /** Width of the vanilla boss bar, kept clear in the top centre. */
    private static final int BOSS_BAR_WIDTH = 182;
    /** Bottom of the vanilla status-effect icons in the top-right corner. */
    private static final int EFFECTS_BOTTOM = 52;
    /** How quickly a card moves up into a freed place. */
    private static final float SETTLE_MS = 80.0F;

    private static final int PANEL = 0xFF0D1322;
    private static final int PANEL_EDGE = 0xFF26344F;
    private static final int TITLE = 0xFFE6F2FF;
    private static final int SUBTLE = 0xFF93A4BF;

    private static final NotificationStack<HudNotification> STACK = new NotificationStack<>();
    private static final Set<String> BROKEN_PAINTERS = new HashSet<>();
    private static Object lastConnection;
    private static long lastFrame;

    private NotificationHud() {
    }

    /** HUD layer body. */
    public static void render(GuiGraphicsExtractor graphics) {
        long now = System.currentTimeMillis();
        long frameMs = lastFrame == 0L ? 0L : Math.max(0L, Math.min(250L, now - lastFrame));
        lastFrame = now;
        Minecraft mc = Minecraft.getInstance();
        Object connection = mc.getConnection();
        if (connection != lastConnection) {
            lastConnection = connection;
            STACK.clear();
            NeroNotifications.drain();
        }
        if (mc.player != null && !hidden(mc)) {
            // Core's stamina bar (1.34.0) shares this layer, so no loader needs a second one.
            za.co.neroland.nerolandcore.client.veinmine.StaminaHud.render(graphics, mc);
        }
        if (!NeroNotifications.enabled()) {
            STACK.clear();
            NeroNotifications.drain();
            return;
        }
        if (mc.player == null) {
            return;
        }
        for (HudNotification next = NeroNotifications.poll(); next != null; next = NeroNotifications.poll()) {
            STACK.offer(next, next.durationMs(), next.collapseKey(), next.more());
        }
        boolean paused = hidden(mc);
        STACK.update(now, paused, CoreConfig.HUD_NOTIFICATIONS_MAX_VISIBLE.get());
        if (paused || STACK.visible().isEmpty()) {
            return;
        }

        NeroNotifications.Corner corner = NeroNotifications.corner();
        boolean right = corner == NeroNotifications.Corner.TOP_RIGHT;
        int reserved = NeroNotifications.reservedHeight(corner);
        int cursor = MARGIN + (reserved > 0 ? reserved + GAP : 0);
        if (right && !mc.player.getActiveEffects().isEmpty()) {
            cursor = Math.max(cursor, EFFECTS_BOTTOM);
        }
        Font font = mc.font;
        int screenW = graphics.guiWidth();
        int maxPlain = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, (screenW - BOSS_BAR_WIDTH) / 2 - 2 * MARGIN));
        List<NotificationStack.Slot<HudNotification>> visible = STACK.visible();
        for (NotificationStack.Slot<HudNotification> slot : visible) {
            HudNotification card = slot.item();
            boolean painted = card.painter() != null;
            int h = painted ? card.height() : PLAIN_HEIGHT;
            int w = painted ? card.width() : plainWidth(font, card, slot.more(), maxPlain);

            if (Float.isNaN(slot.animY) || frameMs == 0L) {
                slot.animY = cursor;
            } else {
                slot.animY += (cursor - slot.animY) * Math.min(1.0F, frameMs / SETTLE_MS);
            }
            int y = Math.round(slot.animY);
            float slide = easeOut(STACK.slide(slot, now));
            int hidden = Math.round((w + MARGIN) * (1.0F - slide));
            int x = right ? screenW - MARGIN - w + hidden : MARGIN - hidden;

            if (painted) {
                paint(graphics, font, card, slot, now, x, y);
            } else {
                drawPlain(graphics, font, card, slot.more(), x, y, w);
            }
            cursor += h + GAP;
        }
    }

    private static int plainWidth(Font font, HudNotification card, int more, int maxWidth) {
        int line1 = font.width(card.title()) + (more > 0 ? 6 + font.width(moreText(more)) : 0);
        int line2 = card.body() == null ? 0 : font.width(card.body());
        return Math.min(maxWidth, Math.max(MIN_WIDTH, TEXT_X + Math.max(line1, line2) + 6));
    }

    private static Component moreText(int more) {
        return Component.translatable("hud.nerolandcore.notification.more", Integer.valueOf(more));
    }

    private static void drawPlain(GuiGraphicsExtractor graphics, Font font, HudNotification card, int more, int x,
            int y, int width) {
        int h = PLAIN_HEIGHT;
        graphics.fill(x, y, x + width, y + h, PANEL);
        graphics.fill(x, y, x + width, y + 1, PANEL_EDGE);
        graphics.fill(x, y + h - 1, x + width, y + h, PANEL_EDGE);
        graphics.fill(x + width - 1, y, x + width, y + h, PANEL_EDGE);
        graphics.fill(x, y, x + 2, y + h, card.accent());
        boolean icon = !card.icon().isEmpty();
        if (icon) {
            //? if >=26.1 {
            graphics.item(card.icon(), x + 6, y + 5);
            //?} else {
            /*graphics.renderItem(card.icon(), x + 6, y + 5);
            *///?}
        }
        int textX = x + (icon ? TEXT_X : 8);
        int room = x + width - 6 - textX;
        int moreW = more > 0 ? 6 + font.width(moreText(more)) : 0;
        FormattedCharSequence title = firstLine(font, card.title(), Math.max(10, room - moreW));
        graphics.text(font, title, textX, y + (card.body() == null ? 9 : 4), card.accent(), false);
        if (more > 0) {
            graphics.text(font, moreText(more).getVisualOrderText(), textX + font.width(title) + 6,
                    y + (card.body() == null ? 9 : 4), SUBTLE, false);
        }
        if (card.body() != null) {
            graphics.text(font, firstLine(font, card.body(), room), textX, y + 15, TITLE, false);
        }
    }

    private static FormattedCharSequence firstLine(Font font, Component text, int width) {
        List<FormattedCharSequence> lines = font.split(text, Math.max(1, width));
        return lines.isEmpty() ? FormattedCharSequence.EMPTY : lines.get(0);
    }

    private static void paint(GuiGraphicsExtractor graphics, Font font, HudNotification card,
            NotificationStack.Slot<HudNotification> slot, long now, int x, int y) {
        push(graphics);
        try {
            translate(graphics, x, y);
            card.painter().paint(graphics, font, slot.age(now), slot.more());
        } catch (RuntimeException e) {
            if (BROKEN_PAINTERS.add(card.source())) {
                NerolandCoreCommon.LOGGER.warn("[Neroland Core] A HUD notification painter from '{}' failed: {}",
                        card.source(), e.getClass().getName());
            }
        } finally {
            pop(graphics);
        }
    }

    private static float easeOut(float t) {
        float clamped = Math.max(0.0F, Math.min(1.0F, t));
        float inv = 1.0F - clamped;
        return 1.0F - inv * inv * inv;
    }

    private static void push(GuiGraphicsExtractor graphics) {
        //? if >=1.21.6 {
        graphics.pose().pushMatrix();
        //?} else {
        /*graphics.pose().pushPose();
        *///?}
    }

    private static void pop(GuiGraphicsExtractor graphics) {
        //? if >=1.21.6 {
        graphics.pose().popMatrix();
        //?} else {
        /*graphics.pose().popPose();
        *///?}
    }

    private static void translate(GuiGraphicsExtractor graphics, float x, float y) {
        //? if >=1.21.6 {
        graphics.pose().translate(x, y);
        //?} else {
        /*graphics.pose().translate(x, y, 0.0F);
        *///?}
    }

    /** F3 open or the HUD hidden (F1). */
    private static boolean hidden(Minecraft mc) {
        //? if >=26.2 {
        boolean hudHidden = mc.gui.hud.isHidden();
        //?} else {
        /*boolean hudHidden = mc.options.hideGui;
        *///?}
        //? if >=1.20.2 {
        return hudHidden || mc.getDebugOverlay().showDebugScreen();
        //?} else {
        /*return hudHidden || mc.options.renderDebug;
        *///?}
    }
}
