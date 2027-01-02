# Project context for AI coding agents — nerolandcore

> Modrinth is temporarily being removed from the upload and is no longer being referenced. Avoid making references to modrinth.

> This and `CLAUDE.md` are kept identical; update both together.

## The mod

- **Neroland Core** — the foundation **library** for the Neroland sci-fi Minecraft mod ecosystem.
  Core ships APIs, registries, materials, tags, and base implementations — **not gameplay content**.
  Downstream mods (Nerospace, Nerotech, NeroPower, NeroEconomy, NeroFactions, NeroQuests, NeroEvents)
  build on it. Add shared content under `common/` and wire it through each loader entry point.
- Mod id: **`nerolandcore`** (matches the registry namespace + every loader manifest). Package root:
  `za.co.neroland.nerolandcore`. Author: **Neroland**.
- Version: **1.46.0** — the V1 foundation is complete and additive 1.x APIs continue to land. Treat the
  public API as **frozen between majors**; see [`docs/API-STABILITY.md`](docs/API-STABILITY.md).
- Targets **MC 1.20 through 26.4.1** (`mc_versions`) on **NeoForge, MinecraftForge/Forge, and Fabric** (NeoForge from 1.20.2;
  Forge without 1.20.5) → **60 cells**.
  **Java 25.** Mappings = official Mojang names (26.x ships de-obfuscated; no Parchment).

## Core systems (V1 — all shipped)

Six public systems, each a contract downstream mods code against. Reach every one through a small
facade; per-loader wiring is Core's job. Deep developer docs live in [`docs/`](docs/); player- and
pack-maker-facing pages live in [`wiki/`](wiki/Home.md).

- **Materials & tags** — Nero Alloy, Starsteel, Ferronickel, Iridium, Void Crystal, Plasma Glass and their forms, exposed via
  `c:` (interop) and `neroland:` (ecosystem) tags. `registry/` + `data/`; [`docs/TAGS-AND-DATAPACKS.md`](docs/TAGS-AND-DATAPACKS.md).
- **Config** — typed schema registration, validation, hot-reload, server→client sync. `config/`
  (`ConfigManager`/`ConfigSchema`/`ConfigValue`/`CoreConfig`); [`docs/CONFIG.md`](docs/CONFIG.md).
- **Progression gates** — server-authoritative, datapack-overridable milestones. `progression/`
  (`ProgressionGates`/`CoreGates`); [`docs/PROGRESSION.md`](docs/PROGRESSION.md).
- **Currency & reputation** — contracts only; Core stores nothing (NeroEconomy / NeroFactions implement).
  `economy/` + `reputation/`; [`docs/ECONOMY-REPUTATION.md`](docs/ECONOMY-REPUTATION.md).
- **Machine / power / upgrade framework** — Nero energy, `AbstractMachineBlockEntity`, upgrade modules.
  `energy/` + `machine/` + `upgrade/` + `platform/EnergyLookup`; [`docs/MACHINES-POWER-UPGRADES.md`](docs/MACHINES-POWER-UPGRADES.md).
- **Data & compliance** — shared per-player erasure, retention, opt-out. `data/`
  (`PlayerDataErasure`); [`docs/COMPLIANCE.md`](docs/COMPLIANCE.md).

Additive 1.x additions on top of those six: decor contracts (1.9.0 — `palette/`,
`link/display/`, `decor/DecorTags`; [`docs/DECOR-CONTRACTS.md`](docs/DECOR-CONTRACTS.md)) and,
in 1.10.0, the **space tags** `neroland:space/*` (`worldgen/SpaceTags` — biome +
dimension-type vocabulary for off-Earth places, membership shipped `"required": false` so the
tags are legitimately empty without a planet mod) and the **entity registration seam**
(`entity/EntityRegistrationSupport` — default attributes + spawn placements declared from
common code, flushed by per-loader plumbing); both in
[`docs/SPACE-TAGS-AND-ENTITIES.md`](docs/SPACE-TAGS-AND-ENTITIES.md).

In 1.19.0 the **map layer API** (`map/` — `MapLayerProvider` SPI, `MapLayerRegistry` facade with the
guarded `query`, `MapEvents`, and the `MapLayerConformance` fixture) lets mods offer viewer-scoped
markers and areas to a map mod; Core renders and stores nothing. See the *Map layers* section of
[`USING-CORE.md`](USING-CORE.md). In 1.27.0 it also carries lines, per-chunk fields (with the
`FieldMeasured` event), travel ranges, area height bands, a system chart, marker cards and transient located
alerts (`MapAlerts`), all additive and still rendered and stored by nobody in Core.

In 1.28.0 the **HUD notification stack** (`client/notify/` — `NeroNotifications.post(HudNotification)`,
`reserve` for steady corner panels, drawn by `NotificationHud`, timing in the pure `NotificationStack`) gives
every Nero mod one shared, client-only place for on-screen notifications, so cards stack in one corner (top
left by default) instead of overlapping. Mods post to it; they do not add their own toasts or corner cards.

In 1.33.0 Core ships the **Configurator** (`sideconfig/ConfiguratorItem`, `nerolandcore:configurator`, state in the
`nerolandcore:configurator_state` data component, hook `ConfiguratorTool.Tunable`) and the four **upgrade modules**
(`upgrade/UpgradeModuleItem`, `upgrade/UpgradeModules.CLASSIFIER`, item tags `neroland:upgrades/*`) that the content
mods used to register themselves; their old ids load as the Core items (`registry/LegacyIds`).

In 1.34.0 Core adds **vein mining** (`veinmine/`: hold the Vein Mine key,
`client/veinmine/VeinMineKeys`, while breaking a block in `nerolandcore:vein_mineable`; `ServerPlayerGameModeMixin`
starts the vein and `VeinMining` breaks it one block at a time through `destroyBlock`; levels from XP in
`VeinMineState`, `nerolandcore:vein_mining`, erased and exported; pure rules in `VeinRules`/`VeinScan`;
each extra block adds food exhaustion and a vein stops at `veinMiningMinFoodLevel`; the client sends the key only
after Core's config sync, `VeinMineSession`). Each loader's server tick calls `CoreServerTick`.

In 1.35.0 Core adds **upgrade slot hints**: a menu slot implementing `upgrade.HintedSlot` returns lines built with
`upgrade.UpgradeHints`, and screens show them for an empty hovered slot through `client.UpgradeSlotTooltip`.

In 1.38.0 Core adds Ferronickel, Iridium and Volatile Ice (`ore/CoreOres`, `registry/ModItems`; Nerospace generates
them), the **Field Repair Kit** (`repair/FieldRepairable`, `FieldRepairKitItem`), **tethers** (pure `tether/TetherRules`,
`client/tether/`), **holograms** (pure capped `client/mesh/QuadMesh`, `client/hologram/`) and **radiation**
(`radiation/Radiation`, a place's level from 0 to 100). `tools/gen_textures.py` paints their textures (`--check`). The gallery's
hologram and tether are drawn by the dev-only `GalleryHologramScene`. Check the exhibit with
`:fabric:26.4.1:captureDemo`.

In 1.38.2 Core carries the Nero mods' data through a **Minecraft upgrade**: `DataFixTypesMixin` runs
`data/NestedDataUpgrade` after every vanilla data fix, and `SavedDataRecovery` runs `data/SavedDataUpgrade` on a store's
first access (moves pre-26.1 files, upgrades the items in them). Both find a mod's data by the `nero` prefix of its keys
and ids, so save under a namespaced key and store items with `ItemStack`'s own codec.

In 1.39.0 Core adds **freight** (`freight/`: the `Freight` facade, the `FreightProvider` SPI, `FreightHold` for a
provider's goods in care, `FreightConformance`) and the entity type tag `neroland:raiders` (`entity/EntityTags`). Goods
exist once, a failed run returns them, and no player id appears in the contract; Core moves and stores nothing.

In 1.41.0 Core adds **Heartsap and living wood** (`wood/`: `LivingWoodTags`, the three living wood blocks, `WoodFire`): the
item `heartsap` and the blocks `living_planks`, `living_stairs` and `living_slab`. Core has no source for them. The item tag
`neroland:living_logs` stays empty here; the mod that fills it ships the planks recipe, so Core never has a dead recipe.

In 1.42.0 Core adds **building plans** (`plan/`: the pure `Plan`, `Placement` and `PlanCode`, share codes `NP1-`; `PlanBlocks`
for the world side: capture, turning, two-block pieces, materials): never the contents of a block, never a player, never a chunk
loaded. A code comes from a stranger, so cap every size while reading. The format of `NP1-` codes only ever grows. Check it with
`:fabric:26.4.1:testPlans`. It also adds **deeds** (`deed/`: the `Deeds` facade, `Deed`, `DeedListener`): a mod reports what a player did, every
time, and another mod may count it. Core passes it on and stores nothing; `Deed.toString()` leaves the player out.
And it adds **businesses** (`economy/Businesses`, `BusinessProvider`, `Business`): a till of any mod asks which companies its owner belongs
to and pays one of them. NeroEconomy is the provider. The contract never names a player, and a company's name is never logged.
And it adds the **pack server** (`client/servers/`, `ServerListMixin`): a pack that ships `config/nerolandcore/pack-server.json` gets its
server in the Multiplayer list once. The rules are in the pure `PackServer`; off without the file. Check it with `:fabric:26.4.1:testPackServer`.

In 1.43.0 Core adds **problem reports of the Neroland 2 modpack** (`telemetry/pack/`; no API). They run only with the pack's marker
file `config/neroland-2-pack.properties` and go to the Sentry project `mc-neroland-2`. Owner's rule: errors of other mods are
sent only from before a player joins a world, never after. What the Nero mods report themselves is left out. Every text
goes through `PackScrubber`; `PackReportReader` is pure and tested with real logs. Try it with
`-Dnerolandcore.packReportsTo=http://key@127.0.0.1:<port>/1` (this computer only). Update `PRIVACY.md` before widening it.

In 1.44.0 Core joins Nero energy to **other mods' energy**, both ways (`platform/*EnergyHandlers`, `NeoForgeCommonEnergy`,
`ForgeCommonEnergy`, `FabricCommonEnergy` with Team Reborn's API in the jar, one `energy_api_version_<mc>` a line). It goes by
what the mods register with Core, so never register the common energy in a Nero mod. Rounding never makes energy (pure
`energy/EnergyBridge`), and inside another mod's transaction nothing touches a Nero storage before the final commit
(`energy/PendingEnergy`; storages that several blocks share answer `sharedBy()`).

In 1.45.0 Core names the pack's server in the **Discord status** of Simple Discord Rich Presence (`client/servers/PackServerPresence`,
`SdrpStateMixin`; no dependency, `require = 0`): only the server of `pack-server.json`, never another one.

In 1.46.0 Core adds **weather** (`weather/`: the `Weathers` facade, `WeatherProvider`). Core stores nothing and loads no chunk, and no player
appears in the contract. NeroSkies is the provider. It also adds **parties** (`party/`: the `Parties` facade, `PartyProvider`): who plays
together, ids only, never stored or logged, and **incapacity** (`player/Incapacity`): whether a player can't act right now, such as while
downed. NeroParty answers both. Ask `Incapacity.of` before letting a player fly, dash or fire.

Cross-cutting: ServiceLoader platform seams (`platform/`, `network/`), a unified `event/CoreEvents`
bus facade, and Sentry telemetry (`telemetry/`, opt-out via `telemetryEnabled`). Commands live under
`/neroland …` (`command/CoreCommands`).

## Working rules

- **Keep responses concise and direct** — minimal verbosity, minimal formatting.
- **POPIA & GDPR**: keep all logging/telemetry/scripts compliant — only public version strings, never
  personal data; minimise data, set retention limits, support export/erasure and opt-out.
- **NEVER commit or push automatically.** Leave changes **staged**; the developer reviews and commits
  with native git (the source of truth).
- **Use relative paths only** — never hard-code machine-specific absolute paths in committed files.
- **Never run commands against production databases.** Treat any DB command as illustrative.

## Repo layout — flattened cross-loader build

- **The build IS the repo root.** `common/` (shared source spliced into every node), `neoforge/`
  (ModDevGradle), `forge/` (ForgeGradle), `fabric/` (Fabric Loom). Root build files: `settings.gradle.kts`,
  `stonecutter.gradle.kts` (the REAL root build script — Stonecutter repoints `buildFileName` here; the
  root `build.gradle.kts` is a comment-only file kept for Dependabot), `gradle.properties`, `gradlew`, `gradle/`. Every build script is **Kotlin DSL**
  (`.gradle.kts`); each loader's `build.gradle.kts` is the central script for all of its nodes.
- **Version/loader axis = Stonecutter.** Each loader×MC is a real node `:<loader>:<mc>`
  (`:fabric:26.1.2 :fabric:26.2 :fabric:26.3 :neoforge:26.1.2 :neoforge:26.2 :neoforge:26.3 :forge:26.1.2 :forge:26.2 :forge:26.3`). `common` is
  NOT a node — its source is spliced via `rootProject.ext.commonJava` / `commonResources`. Dependency pins
  live in `gradle.properties` as `*_version_<mc>` keys; `mc_versions=26.1.2,26.2,26.3`.
- **Version-specific code in `common/`.** Non-active nodes run `common/` through Stonecutter (`stonecutterProcessCommon`), so shared code uses the same `//? if >=26.3 {` blocks as the loader `src/` trees. Keep the files in the vcsVersion state, and never put a `*/` inside a disabled block. Datapack files whose format differs by version go in `common/src/main/resources-<mc>/`, which is merged over `common/src/main/resources` for every node at or above `<mc>` (`mergeCommonResources`).

- **Shared build conventions.** The scripts apply the `za.co.neroland.*` convention plugins from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle) (`settings`, `controller`, `neoforge`, `forge`,
  `fabric`) and hold only what this mod does differently, through the `neroland { }` extension. Change shared build
  behaviour in neroland-gradle, not here; plugin and loader-tool versions are pinned there.

## Build & verify

- Build the cells with the Gradle wrapper, e.g. `./gradlew :fabric:26.2:build` or all nine:
  `:neoforge:26.1.2:build :neoforge:26.2:build :neoforge:26.3:build :forge:26.1.2:build :forge:26.2:build :forge:26.3:build
  :fabric:26.1.2:build :fabric:26.2:build :fabric:26.3:build`.
- Static analysis: `./gradlew :fabric:26.2:ecjCheck` (the VS Code Problems panel, via `tools/ecj.prefs`).
  The task only FAILS on errors.
- A Cowork agent sandbox cannot decompile Minecraft — run builds natively (or via the local gradle MCP)
  on the developer's machine.
- **Verify the cells build before marking a task done.** Never sign off on an uncompiled change.

## Conventions (cross-loader)

- **Resources are HAND-AUTHORED in `common/src/main/resources`** — the multiloader does not run datagen.
  Validate JSON after edits.
- **Block textures go through `tools/neroland_style.py`** (`save_block(img, path)` in a generator; `--check` finds an
  unfinished one). It keeps every pixel's colour and changes only shading, with one fixed curve for every texture.
  Natural blocks (by name) and see-through textures are left as drawn. Never run a hue change over a block.
- **Ores are set into their host stone by `tools/gen_textures.py`** (1.40.0): an ore's own mineral (`tools/ore_art/mineral/`,
  never recoloured) over every stone it generates in. `ORES` there lists each ore's stones, the default first; an ore with
  more than one is a `HostedOreBlock` with the block state property `host` (`ore/OreHost`, same stones, same order;
  `OreHostTest`), and the generator writes its block state, models (`<ore>_ore_<host>`) and textures. One block id per ore:
  never add a block for another stone. The mod with the worldgen names the host in every target. **Never ship Mojang's
  pixels:** on stone, deepslate and blackstone the texture is a clear overlay on `models/block/ore_in_stone.json`, which
  names vanilla's texture by id; the others are baked on Nerospace's stones (`tools/ore_art/host/`, refreshed with
  `--sync-hosts ../nerospace`; Core never names a `nerospace:` texture). The overlay is a cutout: the model's `render_type`
  on Forge and NeoForge (`cutout` in `resources-1.21.11/`), `NerolandCoreFabricClient` on Fabric below 26.1. A new ore in
  vanilla stone goes in that class.
- **Platform seams via ServiceLoader (no Architectury).** Put loader-agnostic code in `common/`; ship one
  impl per loader plus a `META-INF/services` entry. Keep `common/` free of `net.neoforged.*` /
  `net.fabricmc.*` / `net.minecraftforge.*` imports.
- Loader entry points: `NerolandCoreFabric` (+ `NerolandCoreFabricClient`), `NerolandCoreForge`,
  `NerolandCoreNeoForge` — each calls `NerolandCoreCommon.init()` during construction.
- NeoForge/Forge debug tasks use `-PnerolandcoreDebug`; Fabric Loom honours Gradle `--debug-jvm`.

## IDE (VS Code) run & debug

- Workspace: **`nerolandcore.code-workspace`** (single-root `"."`). Import the Stonecutter nodes as **static
  Eclipse projects**: `./gradlew eclipse` (live Buildship/Loom import is disabled —
  `java.import.gradle.enabled=false`). Re-run `./gradlew eclipse` after dependency changes, then reload
  VS Code. Per-node Eclipse project names are `nerolandcore-<loader>-<mc>`.
- **Run/Debug** a cell from `tasks.json` / `launch.json`.

## Wiki — keep `wiki/` updated

- This mod has its own **dedicated wiki** in `wiki/` at the repo root: the player- and
  contributor-facing docs for Neroland Core (features, blocks/items, machines, progression, recipes, FAQ).
- **Whenever you add, change, or remove a feature, update `wiki/` in the same change** — treat the
  wiki as part of "done"; code without a matching wiki update is incomplete.
- One page per topic; keep `wiki/Home.md` as the index that links every page, with relative links
  between pages. Validate Markdown via the gradle MCP `markdown_check` (honours `.markdownlint.json`).
- The wiki is **per-mod** — document only Neroland Core here; cross-mod / ecosystem concepts belong in the
  relevant other mod's own wiki.

## DO NOT

- Commit or push automatically — leave changes staged for the developer.
- Hard-code absolute machine paths in committed files.
- Add loader-specific code to `common/` — use the platform seams.

## Translation workflow

English is the source language for new and changed text. Community translations are intended to be contributed through Weblate; other-language translations are not required when implementing a feature. Preserve existing translations. This supersedes older instructions that require translating every change.
