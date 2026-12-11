package za.co.neroland.nerolandcore.client.veinmine;

import java.util.List;

import net.minecraft.client.KeyMapping;
//? if >=1.21.9 {
import net.minecraft.resources.Identifier;
//?}


import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Neroland Core's key mappings (category {@code key.category.nerolandcore.nerolandcore}): Vein Mine, held while
 * breaking a block, default the grave accent key. Each loader's client setup registers {@link #all()}. Client only.
 *
 * @since 1.34.0
 */
public final class VeinMineKeys {

    /** GLFW_KEY_GRAVE_ACCENT; GLFW is not on the 26.x compile classpath. */
    private static final int GRAVE_ACCENT = 96;

    //? if >=1.21.9 {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(NerolandCoreCommon.MOD_ID, NerolandCoreCommon.MOD_ID));
    //?} else {
    /*public static final String CATEGORY = "key.category.nerolandcore.nerolandcore";
    *///?}

    public static final KeyMapping VEIN_MINE =
            new KeyMapping("key.nerolandcore.vein_mine", GRAVE_ACCENT, CATEGORY);

    private static final List<KeyMapping> ALL = List.of(VEIN_MINE);

    private VeinMineKeys() {
    }

    /** Every mapping, for the loaders' registration events. */
    public static List<KeyMapping> all() {
        return ALL;
    }
}
