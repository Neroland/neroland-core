package za.co.neroland.nerolandcore.config;

import za.co.neroland.nerolandcore.NerolandCoreCommon;

/**
 * Neroland Core's own config schema — the shared tuning surface later phases read.
 * Registered once from {@link NerolandCoreCommon#init()}.
 *
 * <p>Gameplay-affecting balance values are {@code serverAuthoritative} so a server
 * dictates them to every client; local-only toggles (debug, telemetry opt-out) are
 * not. All of this is also datapack-adjacent — see {@code docs/TAGS-AND-DATAPACKS.md}.
 */
public final class CoreConfig {

    public static final ConfigSchema SCHEMA =
            ConfigSchema.create(NerolandCoreCommon.MOD_ID, "Neroland Core configuration.");

    // --- Material stat baselines (server-authoritative) ---------------------
    public static final ConfigValue<Double> MATERIAL_HARDNESS_MULTIPLIER = SCHEMA.doubleRange(
            "materialHardnessMultiplier", 1.0D, 0.1D, 10.0D, true,
            "Global multiplier on Nero material block hardness.");
    public static final ConfigValue<Double> MATERIAL_BLAST_MULTIPLIER = SCHEMA.doubleRange(
            "materialBlastResistanceMultiplier", 1.0D, 0.1D, 10.0D, true,
            "Global multiplier on Nero material block blast resistance.");

    // --- Upgrade-module framework (read by Phase 6) -------------------------
    public static final ConfigValue<Integer> UPGRADE_MODULE_SLOT_CAP = SCHEMA.intRange(
            "upgradeModuleSlotCap", 4, 1, 16, true,
            "Maximum upgrade-module slots any machine may expose.");
    public static final ConfigValue<Double> UPGRADE_STACKING_DIMINISH = SCHEMA.doubleRange(
            "upgradeStackingDiminish", 1.0D, 0.1D, 1.0D, true,
            "Diminishing factor on stacked identical upgrade modules (1.0 = linear, lower = stronger falloff).");

    // --- Energy conversion (read by Phase 6) --------------------------------
    public static final ConfigValue<Double> NERO_ENERGY_TO_FE = SCHEMA.doubleRange(
            "neroEnergyToForgeEnergyRatio", 1.0D, 0.01D, 100.0D, true,
            "Conversion ratio: 1 Nero Flux (NF) equals N Forge Energy (rough parity by default).");

    // --- Meteor Material Registry (server-authoritative; read by the grinder) ---
    // The primary balance levers for the Meteor Material Registry resolution
    // algorithm (see docs/METEOR-MATERIAL-REGISTRY.md). All hot-reloadable via
    // /neroland config reload; the resolver reads them live on every roll.
    public static final ConfigValue<Integer> METEOR_TIER_WEIGHT_COMMON = SCHEMA.intRange(
            "meteorTierBaseWeightCommon", 60, 0, 100000, true,
            "Base selection weight for common-tier grindable meteor materials (primary pool).");
    public static final ConfigValue<Integer> METEOR_TIER_WEIGHT_UNCOMMON = SCHEMA.intRange(
            "meteorTierBaseWeightUncommon", 25, 0, 100000, true,
            "Base selection weight for uncommon-tier grindable meteor materials (primary pool).");
    public static final ConfigValue<Integer> METEOR_TIER_WEIGHT_RARE = SCHEMA.intRange(
            "meteorTierBaseWeightRare", 12, 0, 100000, true,
            "Base selection weight for rare-tier grindable meteor materials (primary pool).");
    public static final ConfigValue<Double> METEOR_PLANET_BIAS = SCHEMA.doubleRange(
            "meteorPlanetBias", 2.0D, 0.0D, 1000.0D, true,
            "Weight multiplier applied to a material when grinding inside its bound planet's dimension.");
    public static final ConfigValue<Double> METEOR_EXOTIC_CHANCE = SCHEMA.doubleRange(
            "meteorExoticChance", 0.08D, 0.0D, 1.0D, true,
            "Probability per finished grind that the separate exotic bonus pool also fires.");

    // --- Machine side configuration (server-authoritative balance) ----------
    // The shared auto-eject / auto-input rate for the universal side-config system
    // (see docs/SIDE-CONFIG.md). Per-face throughput limits are deferred to
    // NeroLogistics; v1 uses this single global rate. Hot-reloadable.
    public static final ConfigValue<Integer> SIDE_CONFIG_TRANSFER_RATE = SCHEMA.intRange(
            "sideConfigAutoTransferRate", 256, 0, 1_000_000, true,
            "Per-tick auto-eject/auto-input transfer rate per face: NF for energy, mB for fluid/gas, "
                    + "item count for the item channel. 0 disables auto-transfer (manual/pipe routing only).");

    // --- Data retention (POPIA/GDPR) ----------------------------------------
    public static final ConfigValue<Integer> DATA_RETENTION_DAYS = SCHEMA.intRange(
            "dataRetentionDays", 0, 0, 3650, false,
            "Days of inactivity after which a player's stored data is purged (0 = never; opt-in).");
    // Core 1.18.0: run the dataRetentionDays sweep automatically (at server start, then daily) instead of
    // only via /neroland data purge-inactive. Does nothing while dataRetentionDays is 0.
    public static final ConfigValue<Boolean> DATA_RETENTION_SCHEDULED = SCHEMA.bool(
            "dataRetentionScheduledPurge", true, false,
            "Run the dataRetentionDays inactivity purge automatically at server start and once a day "
                    + "(has no effect while dataRetentionDays is 0). Logs counts only.");

    // --- NeroLink alert store caps (server-side) ------------------------------
    // Bound the per-player alert store so a chatty module cannot grow link_alerts.dat without limit
    // (data minimisation). Over a cap, the oldest acknowledged alert is evicted first, then the oldest.
    public static final ConfigValue<Integer> LINK_ALERTS_MAX_PER_PLAYER = SCHEMA.intRange(
            "linkAlertsMaxPerPlayer", 50, 1, 1000, false,
            "Maximum NeroLink alerts stored per player across all modules. Over the cap the oldest "
                    + "acknowledged alert is evicted first, then the oldest.");
    public static final ConfigValue<Integer> LINK_ALERTS_MAX_PER_MODULE = SCHEMA.intRange(
            "linkAlertsMaxPerModule", 25, 1, 1000, false,
            "Maximum NeroLink alerts stored per player from any single module. Same eviction order.");

    // --- Item highlights (client-side, local-only) --------------------------
    // Subtle coloured slot borders on Nero ecosystem items, keyed to the
    // neroland:highlight/* item tags (see client/ItemHighlights).
    public static final ConfigValue<Boolean> ITEM_HIGHLIGHTS_ENABLED = SCHEMA.bool(
            "itemHighlightsEnabled", true, false,
            "Draw subtle coloured borders on Nero ecosystem items in inventory slots (client-side).");
    public static final ConfigValue<Integer> ITEM_HIGHLIGHT_OPACITY = SCHEMA.intRange(
            "itemHighlightOpacity", 65, 0, 100, false,
            "Item highlight border opacity in percent (0 = invisible, 100 = solid).");
    public static final ConfigValue<Integer> ITEM_HIGHLIGHT_THICKNESS = SCHEMA.intRange(
            "itemHighlightThickness", 3, 1, 4, false,
            "Item highlight border thickness in pixels; rings fade inwards like a glow.");

    // --- Nero Mods Demo (client-side, local-only) ------------------------------
    // Core 1.20.0: the "Nero Mods Demo" button on the singleplayer world list. Pack authors can hide it.
    public static final ConfigValue<Boolean> DEMO_BUTTON_ENABLED = SCHEMA.bool(
            "demoButtonEnabled", true, false,
            "Show the Nero Mods Demo button on the singleplayer world list (client-side).");

    // --- HUD notifications (client-side, local-only) ---------------------------
    // Core 1.28.0: the shared notification stack every Nero mod posts to (client/notify).
    public static final ConfigValue<Boolean> HUD_NOTIFICATIONS_ENABLED = SCHEMA.bool(
            "hudNotificationsEnabled", true, false,
            "Show Nero mods' on-screen notifications (trophies, unlocked quests and similar) in one stack (client-side).");
    public static final ConfigValue<Integer> HUD_NOTIFICATIONS_MAX_VISIBLE = SCHEMA.intRange(
            "hudNotificationsMaxVisible", 3, 1, 5, false,
            "Most notifications on screen at once; the rest wait their turn.");
    public static final ConfigValue<String> HUD_NOTIFICATIONS_CORNER = SCHEMA.string(
            "hudNotificationsCorner", "TOP_LEFT", false,
            "Where the notifications stack: TOP_LEFT or TOP_RIGHT.");

    // --- Stamina (server-authoritative) ----------------------------------------
    // Core 1.34.0: one stamina pool per player (stamina/Stamina), spent by vein mining and open to other mods.
    // Held in memory only, never saved.
    public static final ConfigValue<Integer> STAMINA_MAX = SCHEMA.intRange(
            "staminaMax", 100, 1, 10000, true,
            "Size of every player's stamina pool.");
    public static final ConfigValue<Double> STAMINA_REGEN_PER_SECOND = SCHEMA.doubleRange(
            "staminaRegenPerSecond", 10.0D, 0.0D, 10000.0D, true,
            "Stamina regained per second once a player has rested for staminaRegenDelayTicks.");
    public static final ConfigValue<Integer> STAMINA_REGEN_DELAY_TICKS = SCHEMA.intRange(
            "staminaRegenDelayTicks", 40, 0, 72000, true,
            "Ticks without spending stamina before it starts to refill (20 ticks = 1 second).");

    // --- Vein mining (server-authoritative) ---------------------------------------
    // Core 1.34.0: hold the Vein Mine key while breaking a block in the nerolandcore:vein_mineable tag and the
    // touching blocks of the same kind break one after another. Levels are saved per player (veinmine/).
    public static final ConfigValue<Boolean> VEIN_MINING_ENABLED = SCHEMA.bool(
            "veinMiningEnabled", true, true,
            "Allow vein mining (hold the Vein Mine key while breaking an ore or log).");
    public static final ConfigValue<Boolean> VEIN_MINING_ANY_BLOCK = SCHEMA.bool(
            "veinMiningAnyBlock", false, true,
            "Vein mine any block, not only those in the nerolandcore:vein_mineable tag (block entities never).");
    public static final ConfigValue<Integer> VEIN_MINING_MAX_LEVEL = SCHEMA.intRange(
            "veinMiningMaxLevel", 30, 1, 100, true,
            "Highest vein mining level.");
    public static final ConfigValue<Integer> VEIN_MINING_XP_PER_LEVEL = SCHEMA.intRange(
            "veinMiningXpPerLevel", 20, 1, 100000, true,
            "Vein mining XP for level N to N+1 is this times N. One XP per extra block a vein breaks.");
    public static final ConfigValue<Integer> VEIN_MINING_BLOCKS_AT_FIRST_LEVEL = SCHEMA.intRange(
            "veinMiningBlocksAtFirstLevel", 6, 2, 1024, true,
            "Most blocks one vein breaks at level 1, the first block included.");
    public static final ConfigValue<Integer> VEIN_MINING_BLOCKS_AT_MAX_LEVEL = SCHEMA.intRange(
            "veinMiningBlocksAtMaxLevel", 64, 2, 1024, true,
            "Most blocks one vein breaks at the highest level; levels in between grow evenly.");
    public static final ConfigValue<Integer> VEIN_MINING_TICKS_PER_BLOCK_AT_FIRST_LEVEL = SCHEMA.intRange(
            "veinMiningTicksPerBlockAtFirstLevel", 4, 1, 200, true,
            "Ticks between two blocks of a vein at level 1 (20 ticks = 1 second).");
    public static final ConfigValue<Integer> VEIN_MINING_TICKS_PER_BLOCK_AT_MAX_LEVEL = SCHEMA.intRange(
            "veinMiningTicksPerBlockAtMaxLevel", 2, 1, 200, true,
            "Ticks between two blocks of a vein at the highest level.");
    public static final ConfigValue<Double> VEIN_MINING_STAMINA_COST_AT_FIRST_LEVEL = SCHEMA.doubleRange(
            "veinMiningStaminaCostAtFirstLevel", 2.0D, 0.0D, 10000.0D, true,
            "Stamina each extra block of a vein costs at level 1. The vein stops when stamina runs out.");
    public static final ConfigValue<Double> VEIN_MINING_STAMINA_COST_AT_MAX_LEVEL = SCHEMA.doubleRange(
            "veinMiningStaminaCostAtMaxLevel", 1.25D, 0.0D, 10000.0D, true,
            "Stamina each extra block of a vein costs at the highest level.");

    // --- Local-only toggles -------------------------------------------------
    public static final ConfigValue<Boolean> DEBUG_LOGGING = SCHEMA.bool(
            "debugLogging", false, false,
            "Verbose Neroland Core debug logging (local only).");
    public static final ConfigValue<Boolean> TELEMETRY_ENABLED = SCHEMA.bool(
            "telemetryEnabled", true, false,
            "Send anonymous, Neroland-Core-only crash reports (Sentry, EU servers): stack trace, mod/MC/loader/OS/Java versions, your other installed mods, this mod's config, and anonymous stability/timing data; no IP, username, UUID, world data or chat; file paths are scrubbed of your account name. Set false to opt out. See PRIVACY.md.");

    private CoreConfig() {
    }

    /** Register + load Core's schema. Called once from common init. */
    public static void init() {
        ConfigManager.register(SCHEMA);
    }
}
