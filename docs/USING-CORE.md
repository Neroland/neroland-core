# Depending on Neroland Core

How another Nero mod (or a third-party mod) builds against Neroland Core. Part of
[V1](V1-PLAN.md) Phase 7.

## Declare the dependency

**Manifests** — Core must load first, so declare it a required dependency:

- Fabric (`fabric.mod.json`): `"depends": { "nerolandcore": ">=1.0.0" }`
- NeoForge (`neoforge.mods.toml`): a `[[dependencies.<modid>]]` on `nerolandcore`,
  `type = "required"`, `versionRange = "[1.0,2.0)"`, `ordering = "AFTER"`.
- Forge (`mods.toml`): the equivalent required dependency, ordered `AFTER`.

Pin to a **major range** (`[1.0,2.0)`) — see [API-STABILITY.md](API-STABILITY.md).

**Gradle** — add Core's published artifact to each loader module's dependencies
(once Core is on a Maven you publish to), matching the loader (`nerolandcore-fabric`,
`-neoforge`, `-forge`).

## Use the systems

Every system is reached through a small facade; the per-loader wiring is Core's job.

| You want to… | Use | Docs |
| ------------ | --- | ---- |
| Require a material by tag | `c:ingots/<m>` / `neroland:materials/<m>` | [TAGS-AND-DATAPACKS](TAGS-AND-DATAPACKS.md) |
| Register your own config | `ConfigManager.register(schema)` | [CONFIG](CONFIG.md) |
| Gate content on progress | `ProgressionGates.isOpen(player, gate)` | [PROGRESSION](PROGRESSION.md) |
| Read/move money | `CurrencyApi` | [ECONOMY-REPUTATION](ECONOMY-REPUTATION.md) |
| Adjust faction standing | `ReputationApi` | [ECONOMY-REPUTATION](ECONOMY-REPUTATION.md) |
| Build a machine | extend `AbstractMachineBlockEntity` | [MACHINES-POWER-UPGRADES](MACHINES-POWER-UPGRADES.md) |
| Expose/find energy | `EnergyLookup` + `*EnergyLookup.ENERGY` | [MACHINES-POWER-UPGRADES](MACHINES-POWER-UPGRADES.md) |
| Ask "is this place off-Earth?" | `SpaceTags` (`isSpace` / `biomeIn`) | [SPACE-TAGS-AND-ENTITIES](SPACE-TAGS-AND-ENTITIES.md) |
| Register mob attributes / spawn placement | `EntityRegistrationSupport.get(modId)` | [SPACE-TAGS-AND-ENTITIES](SPACE-TAGS-AND-ENTITIES.md) |
| Put your things on a map | `map.MapLayerRegistry.register(provider)`; prove it with `MapLayerConformance` | [../USING-CORE.md#map-layers](../USING-CORE.md#map-layers) |
| Store player data | register a `PlayerDataEraser` | [COMPLIANCE](COMPLIANCE.md) |
| Count/draw a player's items across mods | `item.ItemSources` (register an `ItemSource`) | [ECONOMY-REPUTATION](ECONOMY-REPUTATION.md) |
| Publish/observe a threshold crossing | `event.ThresholdEvents` (`fire(sourceModId, crossing)`) | [ECONOMY-REPUTATION](ECONOMY-REPUTATION.md) |
| Copy a small building or room, share it as a code, build it again | `plan.PlanBlocks`, `plan.PlanCode` | [../USING-CORE.md#building-plans](../USING-CORE.md#building-plans) |
| Report what a player does again and again, or count it | `deed.Deeds` (`report`, `listen`) | [../USING-CORE.md#deeds](../USING-CORE.md#deeds) |
| Pay a company instead of the player who owns a till | `economy.Businesses` (`next`, `payee`) | [../USING-CORE.md#businesses](../USING-CORE.md#businesses) |
| Ask what the weather is at a place, or make weather travel | `weather.Weathers` | [../USING-CORE.md#weather](../USING-CORE.md#weather) |
| Ask who plays together | `party.Parties` (`together`, `membersOf`) | [../USING-CORE.md#parties](../USING-CORE.md#parties) |
| Ask or say that a player can't act right now | `player.Incapacity` (`of`, `supply`) | [../USING-CORE.md#incapacity](../USING-CORE.md#incapacity) |

Put loader-agnostic logic in your `common` module and reach loader specifics through
Core's seams (or your own), mirroring Core's structure.

## Implement a Core provider (NeroEconomy / NeroFactions)

Core defines the contract and stores nothing; your mod registers the store:

```java
CurrencyApi.setProvider(new MyCurrencyStore());      // NeroEconomy
ReputationApi.setProvider(new MyReputationStore());  // NeroFactions
```

## If you store player data

Register a `PlayerDataEraser` so one erase request clears your data too, and route
player-keyed storage through it — see [COMPLIANCE.md](COMPLIANCE.md).

Then **prove it** from your own test suite with Core's reusable harness (it lives in the main
source set, so it comes with the artifact you already depend on):

```java
ErasureConformance.create()
        .probe("mymod:player_rows", uuid -> myState.has(uuid))
        .verify(null, player);   // pass the real MinecraftServer from a game test
```

If any store keeps its state in a vanilla `SavedData`, load it through
`SavedDataRecovery.get(level, TYPE, MyStore::new, "mymod:my_store")` rather than
`getDataStorage().computeIfAbsent(TYPE)` — a corrupt `.dat` otherwise hard-crashes the tick loop
on every access. That helper also keeps a last-known-good backup of the file, which holds the same
player-keyed rows, so call `SavedDataRecovery.backupNow(...)` right after purging a player.
Backups are encoded with the level's registry-aware ops, so stores holding item stacks or other
registry-backed data back up correctly on 26.x; pass a `HolderLookup.Provider` (for example
`server.registryAccess()`) to the 5-argument `backupNow` if you hold one. On 26.x vanilla does
not throw for an undecodable file: it hands back an empty store. `get` re-checks each store's
primary file the first time it is loaded, restores the backup if the codec rejects the file, and
reports it.

### Worlds from an older Minecraft version (1.38.2)

Vanilla upgrades only the data it knows. Core upgrades the rest for every mod whose id starts with `nero`: item stacks,
block states and carried block entities inside a block entity or entity of yours, inside your item components, under your
keys on a player, and in `SavedData` files read through `SavedDataRecovery` (which also moves them from the file name
used before 26.1). There is nothing to call, but the data has to be recognisable:

- Write item stacks with `ItemStack`'s own codec, so they have vanilla's shape (`id` and `count`).
- Put your data under a key with your namespace (`mymod:contents`) wherever it sits beside another mod's.
- Below 1.20.5, keep what will become an item component in the item tag under the component's id. Core moves it from
  `minecraft:custom_data` to the component when the world is upgraded.
