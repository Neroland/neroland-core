# For Developers

This page is the contributor- and integrator-facing entry point. The deep API reference lives in the
repo's [`../docs/`](../docs/USING-CORE.md) folder; this page orients you and links there.

## Building on Core

Core is the single, stable foundation every Neroland mod depends on. Declare it a **required**
dependency ordered **after** Core, and pin to a major range (`[1.0,2.0)`):

- Fabric (`fabric.mod.json`): `"depends": { "nerolandcore": ">=1.0.0" }`
- NeoForge (`neoforge.mods.toml`): a required `[[dependencies.<modid>]]` on `nerolandcore`, `ordering = "AFTER"`.
- Forge (`mods.toml`): the equivalent required, `AFTER` dependency.

Full instructions: [`../docs/USING-CORE.md`](../docs/USING-CORE.md).

## The systems and their facades

Every system is reached through a small facade; per-loader wiring is Core's job.

| You want to… | Use | Wiki | Developer doc |
| ------------ | --- | ---- | ------------- |
| Require a material by tag | `c:ingots/<m>` / `neroland:materials/<m>` | [Tags & Datapacks](Tags-and-Datapacks.md) | [TAGS-AND-DATAPACKS](../docs/TAGS-AND-DATAPACKS.md) |
| Register your own config | `ConfigManager.register(schema)` | [Configuration](Configuration.md) | [CONFIG](../docs/CONFIG.md) |
| Add a text, number or true/false command argument that works on 26.4 | `CommandArguments.word()` / `integer(min, max)` / `bool()` …, read back with Brigadier's getters | — | — |
| Add custom tab completion that works on 26.4 | `.suggests(CommandArguments.suggest((context, builder) -> ...))` | — | — |
| Gate a command on something other than a permission on 26.4 | Keep `.requires(...)`: on 26.4 Core moves the check into the command (it still refuses, but shows in tab completion); prefer `Commands.hasPermission(...)` where a permission fits | — | — |
| Gate content on progress | `ProgressionGates.isOpen(player, gate)` | [Progression Gates](Progression-Gates.md) | [PROGRESSION](../docs/PROGRESSION.md) |
| Read/move money | `CurrencyApi` | [Economy & Reputation](Economy-and-Reputation.md) | [ECONOMY-REPUTATION](../docs/ECONOMY-REPUTATION.md) |
| Adjust faction standing | `ReputationApi` | [Economy & Reputation](Economy-and-Reputation.md) | [ECONOMY-REPUTATION](../docs/ECONOMY-REPUTATION.md) |
| Build a machine | extend `AbstractMachineBlockEntity` | [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) | [MACHINES-POWER-UPGRADES](../docs/MACHINES-POWER-UPGRADES.md) |
| Expose/find energy | `EnergyLookup` + `*EnergyLookup.ENERGY` | [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) | [MACHINES-POWER-UPGRADES](../docs/MACHINES-POWER-UPGRADES.md) |
| Store/expose a fluid | `NeroFluidStorage` / `FluidBuffer` + `nerolandcore:fluid` | [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) | [MACHINES-POWER-UPGRADES](../docs/MACHINES-POWER-UPGRADES.md) |
| Store/expose a gas | `NeroGasStorage` / `GasBuffer` / `NeroGases` + `nerolandcore:gas` | [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) | [MACHINES-POWER-UPGRADES](../docs/MACHINES-POWER-UPGRADES.md) |
| Hint what an upgrade slot takes | `HintedSlot` + `UpgradeHints` + `UpgradeSlotTooltip` | [Upgrade Modules](Upgrade-Modules.md) | [MACHINES-POWER-UPGRADES](../docs/MACHINES-POWER-UPGRADES.md) |
| Let the Field Repair Kit mend your block | implement `FieldRepairable` | [Field Repair Kit](Field-Repair-Kit.md) | [USING-CORE](../USING-CORE.md#field-repair-kit) |
| Draw a hologram | `QuadMesh` + `HologramCache` + `HologramRenderer` | [Holograms and Tethers](Holograms-and-Tethers.md) | [USING-CORE](../USING-CORE.md#holograms-and-tethers) |
| Tie something to a line | `TetherRules` + `TetherRenderer` | [Holograms and Tethers](Holograms-and-Tethers.md) | [USING-CORE](../USING-CORE.md#holograms-and-tethers) |
| Ask or say how radioactive a place is | `Radiation.levelAt(level, pos)` / `Radiation.register(provider)` | [Radiation](Radiation.md) | [USING-CORE](../USING-CORE.md#radiation) |
| Send goods, or carry them for others | `Freight.quotes` / `Freight.ship`, or `Freight.register(provider)` | [Freight](Freight.md) | [USING-CORE](../USING-CORE.md#freight) |
| Copy a small building or room, share it as a code, build it again | `PlanBlocks.capture`, `PlanCode.encode` / `decode` | [Building Plans](Building-Plans.md) | [USING-CORE](../USING-CORE.md#building-plans) |
| Report what a player does again and again, or count it | `Deeds.report(player, id)`, or `Deeds.listen(listener)` | [Deeds](Deeds.md) | [USING-CORE](../USING-CORE.md#deeds) |
| Pay a company instead of the player who owns a till | `Businesses.payee(owner, chosen)` | [Economy & Reputation](Economy-and-Reputation.md) | [USING-CORE](../USING-CORE.md#businesses) |
| Ask what the weather is at a place, or make weather travel | `Weathers.storm(level, x, z)` / `Weathers.setProvider(provider)` | [Weather, Parties & Incapacity](Weather-Parties-and-Incapacity.md) | [USING-CORE](../USING-CORE.md#weather) |
| Ask who plays together | `Parties.together(server, one, other)` | [Weather, Parties & Incapacity](Weather-Parties-and-Incapacity.md) | [USING-CORE](../USING-CORE.md#parties) |
| Ask or say that a player can't act right now | `Incapacity.of(player)` / `Incapacity.supply(source, test)` | [Weather, Parties & Incapacity](Weather-Parties-and-Incapacity.md) | [USING-CORE](../USING-CORE.md#incapacity) |
| Ask whether a mob raids bases | `EntityTags.RAIDERS` (`neroland:raiders`) | [Tags & Datapacks](Tags-and-Datapacks.md) | [TAGS-AND-DATAPACKS](../docs/TAGS-AND-DATAPACKS.md) |
| Ask "is this place off-Earth?" | `SpaceTags.isSpace(level)` / `SpaceTags.biomeIn(...)` | [Space Tags & Entity Registration](Space-Tags-and-Entities.md) | [SPACE-TAGS-AND-ENTITIES](../docs/SPACE-TAGS-AND-ENTITIES.md) |
| Register mob attributes / spawn placement | `EntityRegistrationSupport.get(modId)` | [Space Tags & Entity Registration](Space-Tags-and-Entities.md) | [SPACE-TAGS-AND-ENTITIES](../docs/SPACE-TAGS-AND-ENTITIES.md) |
| Put your things on a map | `MapLayerRegistry.register(provider)` + `MapLayerConformance` in tests | [Map Layers](Map-Layers.md) | [USING-CORE](../USING-CORE.md#map-layers) |
| Define or award trophies | `neroland_trophies/` JSON; `TrophyApi.award(player, id)` | [Trophies](Trophies.md) | [USING-CORE](../USING-CORE.md#trophies) |
| Store player data | register a `PlayerDataEraser` | [Privacy & Data](Privacy-and-Data.md) | [COMPLIANCE](../docs/COMPLIANCE.md) |
| Count/draw a player's items across mods | `ItemSources` + an `ItemSource` | [Economy & Reputation](Economy-and-Reputation.md) | [ECONOMY-REPUTATION](../docs/ECONOMY-REPUTATION.md) |

## Implementing a Core provider

Core defines the contracts and stores nothing for economy/reputation; your mod registers the store:

- `CurrencyApi.setProvider(new MyCurrencyStore())` — NeroEconomy.
- `ReputationApi.setProvider(new MyReputationStore())` — NeroFactions.

## API stability

Core follows semantic versioning on its **public API**, frozen between majors. Implementation types are
marked `@ApiStatus.Internal` and may change at any time — reference materials by tag and use the
facades, never the internals. See [`../docs/API-STABILITY.md`](../docs/API-STABILITY.md).

## Contributing

- Resources are **hand-authored** in `common/src/main/resources` — validate JSON after edits.
- Keep `common/` free of loader-specific imports; use the platform seams.
- Whenever you add, change, or remove a feature, **update this wiki in the same change**.
- See [`../AGENTS.md`](../AGENTS.md) / [`../CLAUDE.md`](../CLAUDE.md) for the full build-and-verify rules.

## See also

- [Getting Started](Getting-Started.md)
- [Home](Home.md)
- [Tags & Datapacks](Tags-and-Datapacks.md)
