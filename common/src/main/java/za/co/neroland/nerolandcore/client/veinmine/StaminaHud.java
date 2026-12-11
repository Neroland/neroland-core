package za.co.neroland.nerolandcore.client.veinmine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;

import za.co.neroland.nerolandcore.stamina.ClientStamina;

/**
 * The stamina bar: a thin upright bar just right of the hotbar, shown while stamina is not full or the Vein Mine
 * key is held, and hidden otherwise. Drawn from Core's HUD layer ({@code NotificationHud}), which already skips it
 * with F1 and F3. Client only.
 *
 * @since 1.34.0
 */
public final class StaminaHud {

    private static final int WIDTH = 3;
    private static final int HEIGHT = 20;
    private static final int GAP = 4;
    private static final int OFFHAND_SLOT = 29;

    private static final int BACK = 0xA0101420;
    private static final int EDGE = 0xFF26344F;
    private static final int FULL = 0xFFF2C14E;
    private static final int LOW = 0xFFE0533D;

    private StaminaHud() {
    }

    public static void render(GuiGraphicsExtractor graphics, Minecraft mc) {
        if (mc.player == null || ClientStamina.max() <= 0.0F || mc.player.isCreative() || mc.player.isSpectator()) {
            return;
        }
        float fraction = ClientStamina.fraction();
        if (fraction >= 1.0F && !VeinMineClient.held()) {
            return;
        }
        int x = graphics.guiWidth() / 2 + 91 + GAP;
        if (mc.player.getMainArm() == HumanoidArm.LEFT && !mc.player.getOffhandItem().isEmpty()) {
            x += OFFHAND_SLOT;
        }
        int bottom = graphics.guiHeight() - 2;
        int top = bottom - HEIGHT;
        graphics.fill(x - 1, top - 1, x + WIDTH + 1, bottom + 1, EDGE);
        graphics.fill(x, top, x + WIDTH, bottom, BACK);
        int filled = Math.round(HEIGHT * fraction);
        if (filled > 0) {
            graphics.fill(x, bottom - filled, x + WIDTH, bottom, fraction < 0.25F ? LOW : FULL);
        }
    }
}
