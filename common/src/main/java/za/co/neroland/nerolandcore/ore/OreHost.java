package za.co.neroland.nerolandcore.ore;

import java.util.Locale;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The rock around an ore: the values of the {@code host} block state property of every ore that is found in more than
 * one rock. It only changes how the block looks. Each ore has just the rocks it generates in, and the first one is its
 * default: what a placed ore shows, and an ore from a world saved before 1.40.0.
 *
 * <p>The mod that generates an ore names the rock in its worldgen data, for example
 * {@code {"Name": "nerolandcore:nerosteel_ore", "Properties": {"host": "deepslate"}}}.
 *
 * @since 1.40.0
 */
public enum OreHost implements StringRepresentable {

    STONE, DEEPSLATE, BLACKSTONE,
    // Stones of Nerospace's worlds. Core only draws them; it never names Nerospace's blocks.
    ANORTHOSITE, LUNAR_BASALT, REGOLITH, MARTIAN_SANDSTONE, RED_REGOLITH, SHELL_ICE, EUROPA_ICE, LINEAE_SALT, NYX_STONE;

    /** Xertz Quartz, Cindrite, Glacite and Amber Sap Ore. */
    public static final EnumProperty<OreHost> OVERWORLD_STONES = property(STONE, DEEPSLATE);
    public static final EnumProperty<OreHost> NEROSIUM = property(STONE, ANORTHOSITE, LUNAR_BASALT);
    public static final EnumProperty<OreHost> NEROSTEEL = property(STONE, DEEPSLATE, ANORTHOSITE, LUNAR_BASALT);
    public static final EnumProperty<OreHost> ILMENITE = property(LUNAR_BASALT, ANORTHOSITE, REGOLITH);
    public static final EnumProperty<OreHost> CHEESE = property(REGOLITH, ANORTHOSITE);
    public static final EnumProperty<OreHost> HEMATITE = property(RED_REGOLITH, MARTIAN_SANDSTONE, STONE, DEEPSLATE);
    public static final EnumProperty<OreHost> VOIDGLASS = property(NYX_STONE, BLACKSTONE, STONE, DEEPSLATE);
    public static final EnumProperty<OreHost> BRINE_SALT = property(SHELL_ICE, EUROPA_ICE, LINEAE_SALT);

    private static EnumProperty<OreHost> property(OreHost... hosts) {
        return EnumProperty.create("host", OreHost.class, hosts);
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
