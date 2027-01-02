# Changelog

All notable changes to **Neroland Core** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).
See [`docs/API-STABILITY.md`](docs/API-STABILITY.md) for the versioning policy.

## [1.46.0] - 2027-01-02

### Added

- For mod developers: `weather/Weathers` answers what the weather is at a place: wind, rain, how dangerous it is and when
  a storm arrives. NeroSkies answers it with weather that travels; without it the answers come from Minecraft's own weather.
- For mod developers: `party/Parties` answers who plays together, so that a turret, a beam or a challenge can treat a party
  as one side. A mod that keeps parties, such as NeroParty, answers it. Core stores nothing about it.
- For mod developers: `player/Incapacity` answers whether a player can't act right now, for example while downed and waiting
  for help. Any mod can supply a reason, and any mod can ask before it lets a player do something special.

## [1.45.0] - 2027-01-02

### Added

- While you play on your modpack's own server, the Discord status of Simple Discord Rich Presence says so, for example
  "In Overworld on the Neroland 2 server". It works in packs that ship a server file (`config/nerolandcore/pack-server.json`).
  No other server is ever named.

### Changed

- Updated NeoForge for Minecraft 26.4.1.

## [1.44.1] - 2027-01-02

### Changed

- Updated NeoForge for Minecraft 26.1.2, 26.2, 26.3 and 26.4.1.

### Fixed

- On Minecraft 26.4, when another mod's command or tab completion failed, the error was reported to us as Neroland
  Core's, because Core hands those calls on. Only Core's own errors are reported now. Seen with Chunky 1.5.123, whose
  permission check does not match NeoForge 26.4.1.4 and later; its commands need an update of Chunky.

## [1.44.0] - 2027-01-01

### Added

- Energy flows both ways between Nero mods and other mods, on Fabric, NeoForge and Forge. Cables and machines of mods such
  as Energized Power fill and empty every Nero battery and machine, and Nero batteries, generators and pipes power
  theirs. Nothing needs to be set up, and the other Nero mods need no update for it.
  - On Fabric this is new in both directions. It uses the Team Reborn Energy API ("E"), the energy most Fabric mods share;
    Core's Fabric jar contains it.
  - On NeoForge and Forge, Nero blocks could already push power into blocks with Forge Energy ("FE"). Now other mods can
    also reach Nero blocks.
  - One NF is worth one FE or E. The setting `neroEnergyToForgeEnergyRatio` changes that, now on every loader.
- A wiki page about it: Energy with Other Mods.
- For mod developers: `NeroEnergyStorage.sharedBy()`, for a storage that several blocks share. A mod that registers its
  energy with Core needs nothing else.

### Changed

- Updated NeoForge for Minecraft 26.4.1.

### Fixed

- At an energy ratio other than 1, moving power to another mod's block could make a little energy or lose more than a
  fraction of it.
- For contributors: `tools/launch.py`, which the Run, Debug and Server tasks use, also starts on Python 3.8.

## [1.43.0] - 2027-01-01

### Added

- In the Neroland 2 modpack, Neroland Core now tells the developers when the game does not start, also when another mod is
  the cause, such as one with a missing library. Only problems from before you join a world are sent, never a crash of
  another mod while you play. The reports are anonymous and go to servers in the EU. Outside the modpack nothing changes.
  To switch them off, set `enabled=false` in `config/neroland-2-reports.properties`; `telemetryEnabled=false` in
  `config/nerolandcore.properties` switches them off as well. See `PRIVACY.md`.

## [1.42.0] - 2027-01-01

### Added

- For modpack makers: a pack can put its own server in the Multiplayer list by shipping
  `config/nerolandcore/pack-server.json`. It is added once, a player who deletes it never gets it back, and it follows when
  a pack update changes the address. Without that file nothing changes.
- For developers: building plans. A mod can draw a small building or a room into a plan, turn it, list what it costs and
  share it as a text code. The first users are the Room Planner in NeroDecor and players' own buildings in NeroColonies.
- For developers: deeds. A mod can report what a player did, every time they do it, and another mod can count it. Neroland
  Core passes it on and stores nothing. Trophy Seasons in NeroTrophies use it.
- For developers: businesses. A till in any mod, such as a restaurant, a ferry or a ride, can pay a company of NeroEconomy
  instead of the player who owns it. Without a mod that keeps companies nothing changes.

## [1.41.1] - 2026-12-30

### Fixed

- On Minecraft 1.20 to 1.21.4, data that a mod saves as a plain list was put back to an older backup each time the world
  loaded, although its file was fine. This affected Scrap Eggs incubating in NeroCompanion: an egg could lose progress,
  disappear or come back.
- The same data was not read after a world moved from one of those versions to Minecraft 1.21.5 or newer.

### Changed

- Updated Forge for Minecraft 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3 and 26.4.1.

## [1.41.0] - 2026-12-29

### Added

- Heartsap, the glowing sap of living trees, and living wood: Living Planks, Living Stairs and Living Slabs. The wood is
  warm and honey-coloured with a faint light in its veins. It burns, and works as fuel, like other wood. Core has no
  source of its own for them: Nero mods that grow living trees supply them.
- For mod developers: the tags `neroland:heartsap`, `neroland:living_wood` and `neroland:living_logs`, as constants in
  `wood.LivingWoodTags`. `neroland:living_logs` ships empty, and the mod that fills it also ships the recipe from its logs
  to Living Planks. See the wiki page Living Wood and Heartsap.

## [1.40.0] - 2026-12-29

### Changed

- Block textures have new, slightly brighter shading. Every block keeps its own colours.
- Ores now sit in the stone around them. Each ore keeps its own crystals and colours, but the rock behind them is the rock
  it is found in: Minecraft's own stone or deepslate (from your resource pack, if you use one), or the stone of its
  planet. Ilmenite is redrawn as chunky slate plates, so you can spot it on the Moon.
- Eleven ores are found in more than one rock, and they now show the one they are in: Nerosteel in deepslate looks
  like deepslate, not like stone. An ore that you place, and one from an older world, shows its usual rock.
- Volatile Ice, Embedded Meteor Ore, Plasma Glass and the Block of Void Crystal look exactly as before.
- For contributors: block textures are finished by `tools/neroland_style.py` (`--check` finds an unfinished one). Ores are put
  together by `tools/gen_textures.py` from the minerals and planet stones in `tools/ore_art/`.
- For mod developers: those eleven ores have a `host` block state property (`ore.OreHost`), which the mod that generates
  the ore sets in its worldgen data. See `USING-CORE.md`.
- On Forge and NeoForge, when another mod fails while the game registers its blocks and items, every mod after it fails
  too. Core no longer sends a crash report for that, because nothing in Core caused it. Other Neroland mods can use the
  same check (`telemetry/RegistrationKnockOn`).

## [1.39.2] - 2026-12-28

### Fixed

- On Forge, joining a server that does not have one of the Nero mods you have installed no longer crashes the game with
  "Registry Object not present". Forge takes the content of such a mod away while you are connected, and a mod that
  looked for its own item in your hand (NeroCreatures and its Field Scanner, for one) failed on it.

### Changed

- Updated NeoForge for 1.21.1 to 21.1.269, and NeoForm for 26.1.2 and 26.3.

## [1.39.1] - 2026-12-27

### Fixed

- On Forge for Minecraft 1.21.8 and 1.21.10, newly generated chunks could fail to save when they held a block with stored
  data (a chest, a vault, a spawner) and any mod adds Forge capabilities to such blocks. Forge asks the block for its
  world while saving, and a block in a chunk that is still being generated has none yet. Core now leaves out those
  capabilities for such a block, so the chunk is saved.

### Changed

- For contributors: the Run, Debug and Server tasks in the workspace now build the Neroland mods they need before the game
  starts, through `tools/launch.py`, and the Fabric jars Gradle asks for whichever loader you start. They also cover
  Minecraft 26.4.1.

## [1.39.0] - 2026-12-27

### Added

- For mod developers, all additive: `freight.Freight`, a shared way to ask whether trains, rockets or ships can carry
  goods from one place to another, and to send them. A mod with a way of moving goods registers a `FreightProvider`;
  `FreightHold` keeps the goods it has in its care and `FreightConformance` checks it. Goods exist once, and a run that
  can't be finished returns them. Core moves and stores nothing.
- The entity type tag `neroland:raiders` (`entity.EntityTags.RAIDERS`): mobs that come to attack a base. It holds
  Minecraft's raiders and vexes, NeroCreatures' Space Pirates, Rogue Drones and Rogue Androids, and NeroEvents'
  Scavengers.

## [1.38.2] - 2026-12-27

### Fixed

- Opening a world on a newer Minecraft version no longer damages what the Nero mods keep in it. Items inside a Nero
  mod's block, backpack or other item, on a player and in a mod's saved data are now upgraded together with the world.
  Before, a stack could shrink to a single item, lose its enchantments and name, or disappear, and a filled backpack
  or crate item from before Minecraft 1.20.5 came out empty.
- Opening a world from before Minecraft 26.1 on 26.1 or newer no longer resets what the Nero mods remember about it
  (progression, balances, colonies, shared storage and so on). The saved data is moved to its new place, and erasing a
  player's data also removes copies left at the old one.

### Changed

- Built against NeoForge 26.4.1.7-beta and version 0.6.3 of the Neroland build plugins.

## [1.38.1] - 2026-12-26

### Fixed

- Crash reports: when another mod's broken mixin stops a screen from opening and the button is clicked again, Core no
  longer reports the crash as its own.

## [1.38.0] - 2026-12-25

### Added

- Ferronickel and Iridium: an ore, raw form, ingot, nugget, dust, plate and storage block each, with their own
  textures, tags, smelting, compaction and plate recipes, Create processing recipes and Ore Reclaimer recipes.
- Volatile Ice and its Volatile Ice Shards: a faintly glowing block of frozen gases. As with every Nero ore, Core
  does not generate these three; Nerospace places them in the world.
- Field Repair Kit: right-click a block that takes repairs to mend it. One kit is one repair.
- For mod developers, all additive: `repair.FieldRepairable` (a block or block entity that takes the kit),
  `tether.TetherRules` and `client.tether.TetherRenderer` (a line that holds, reels, snaps and is drawn as a sagging
  cord), `client.mesh.QuadMesh` and `client.hologram.HologramRenderer` (a capped mesh built once and drawn as a
  hologram on every Minecraft version), and `radiation.Radiation` (how radioactive a place is).

### Changed

- Core's exhibit in the Nero Mods Demo world shows the two new materials, and its block names are brighter and no longer
  overlap.

## [1.37.4] - 2026-12-24

### Fixed

- A running server no longer crashes when a pipe, generator or machine first moves energy, fluid or gas after the
  Neroland Core jar in the mods folder was replaced. Core now loads those parts at startup. Still stop the server
  before you update mods: other parts of a replaced jar can fail while it runs.

### Changed

- Dependencies: Forge 1.20.6-50.2.17, 1.21.1-52.1.22 and 1.21.11-61.2.6.
- Rewritten store page description: shorter, current, with a first-hour guide.

## [1.37.3] - 2026-12-24

### Fixed

- A new world, or new terrain, no longer sometimes crashes with "Recursive update" while structures from NeroRuins,
  NeroFactions or another mod generate. Minecraft upgrades structures saved by an older version while it loads them,
  and could trip over its own structure cache doing so.
- Minecraft 1.21.1 and 1.21.3: 40 of Core's blocks are no longer shown as the purple and black missing texture in the
  inventory, in hand and in recipe screens.

### Changed

- Updated the Neroland build plugins to 0.6.1.

## [1.37.2] - 2026-12-24

### Fixed

- NeoForge and Forge: each mod's blocks, items and other registrations are now kept apart until that mod starts.
  Mods start in parallel, so one mod could pick up another's registrations, and when it then failed to load the
  other mod lost its content too and was blamed in the crash report.

### Changed

- Core logs a warning naming any mod that created registrations but never attached them.
- Crash reports name two tags differently (`mc_side` and `build`), because Sentry reserves the old names. They carry
  the same values as before.
- Dependencies: NeoForge 26.4.1.5-beta; Forge 26.1.2-64.1.8, 26.2-65.1.10, 26.3-66.1.13 and 26.4.1-68.0.2; Fabric API
  0.170.0 for 26.3 and 0.170.1 for 26.4.1.

## [1.37.1] - 2026-12-20

### Fixed

- Forge: opening a world with an older version of a Nero mod that still registers an item Core has since taken
  over (for example NeroSecurity's Range Module before 0.14.0) no longer leaves that mod's item missing and its
  creative tab failing with "Registry Object not present". A world saved without the old item carries a Forge
  alias from the old id to Core's; Core now ignores that alias while a mod in the game still registers the old id.

## [1.37.0] - 2026-12-20

### Added

- Minecraft 26.4.1 on NeoForge, Fabric and Forge.

### Changed

- The Minecraft 26.4 builds now declare 26.4 only; 26.4.1 has its own builds.
- Requires Neroland Core 1.37.0.
- Updated NeoForge for 26.4 to 26.4.0.34-beta and Forge for 26.4 to 26.4-67.0.8.

## [1.36.1] - 2026-12-20

### Fixed

- Nero Mods Demo: when Minecraft cannot prepare a new world (usually an installed data pack or mod with broken
  world-generation data, which makes Minecraft's own Create World fail too), Core now writes a warning to the game
  log instead of an error, and no longer sends it as a Neroland Core crash report. The player still sees the
  "could not create" notification and returns to the demo picker.

## [1.36.0] - 2026-12-17

### Added

- Breathable air (`oxygen.BreathableAir`, `oxygen.BreathableAirProvider`): one place where every Nero mod asks
  whether the air somewhere is breathable and where a machine that makes air can supply it, without naming the
  mod that owns the atmosphere. Nerospace answers for its airless worlds; NeroColonies' Colony Oxygen Generator
  supplies air through it. With no provider every dimension has air.
- `NeroGases.OXYGEN`, the shared `nerospace:oxygen` gas id.
- `LegacyIds` can rename an id on the way in (`blockOrItemAliases()`, `blockEntityTypeAliases()`).

### Changed

- Nerospace's Void Shard is now Core's Void Crystal Shard: `nerospace:void_shard` in a saved world loads as
  `nerolandcore:void_crystal_shard` on every loader.

## [1.35.4] - 2026-12-17

### Added

- Gallery images in `art/gallery/`, taken by the new `captureGallery` Gradle task (a Fabric 26.4 client game test that
  builds the gallery scene and saves 1920x1080 screenshots; see `art/gallery/README.md`).

### Fixed

- The side configuration's closed "Cfg" tab is as wide as its label.

## [1.35.3] - 2026-12-17

### Fixed

- Forge 1.21 and newer: vein mining, the legacy id aliases (old Configurator and module ids loading as Core's), the item highlight borders and the 26.4 command fix did not work. Forge reads mixin configs only from the jar manifest, which did not name them, so these mixins never ran there. The jar now lists them (Neroland convention plugins 0.6.0).

## [1.35.2] - 2026-12-14

### Changed

- Build: Gradle 9.9.4 and the Neroland convention plugins 0.5.0 (Stonecutter 0.10.1, Fabric Loom 1.20.2,
  ForgeGradle 7.0.42).
- Dependencies: NeoForge 26.4.0.31-beta, Fabric API 0.155.5+26.1.2, Fabric API 0.161.2+26.2, Fabric API 0.169.4+26.3,
  Fabric API 0.169.4+26.4, Sentry 8.68.0.
- CI: every GitHub Action now follows its latest major tag, so fixes and minor updates arrive without a change here.
- Tooling: markdownlint 0.42.2 for the local Gradle helper server.

## [1.35.1] - 2026-12-13

### Fixed

- A saved-data file written as plain (uncompressed) NBT was treated as corrupt: Core moved it aside and restored the
  older backup, although Minecraft itself reads such files. Core now reads both forms, like Minecraft does.
- NeoForge 26.4: on an older NeoForge beta the game crashed at start-up or when a player joined, because NeoForge
  renamed the HUD layer event and changed the player events during the 26.4 betas. On a NeoForge beta line Core now
  requires at least the beta it is built against, so the loader asks to update NeoForge instead of crashing.

### Changed

- Dependencies: NeoForge 26.4 updated to 26.4.0.25-beta and Forge 26.2 to 65.1.8.

## [1.35.0] - 2026-12-12

### Added

- **Upgrade slot hints.** An empty upgrade slot can show, on hover, which modules its machine accepts ("Upgrade
  slot / Accepts: / • Speed Module ..."). New API: `upgrade.HintedSlot` (a slot that explains itself),
  `upgrade.UpgradeHints` (builds the lines from Core's module types, a mod's own module names and notes) and
  `client.UpgradeSlotTooltip` (draws them for the hovered slot on every Minecraft line).

### Changed

- NeoForge 26.4 updated to 26.4.0.24-beta and Forge 26.4 to 67.0.4.

## [1.34.0] - 2026-12-11

### Added

- **Vein mining.** Hold the new Vein Mine key (default the grave accent key, rebindable under Neroland) while
  breaking an ore or a log, and the touching blocks of the same kind break one after another, each as if broken by
  hand (tool wear, drops, Fortune and Silk Touch, protection checks). A vein stops when the key is let go, the player
  is too hungry, the player walks away or changes dimension, or the tool would break. Never in Creative.
- Vein mining **levels** 1 to 30: one XP per extra block; level N to N+1 takes 20 x N XP. Veins grow from 6 blocks at
  level 1 to 64 at level 30 and speed up from 5 to 10 blocks a second. A message shows each new level.
- Vein mining uses the **hunger bar**: each extra block adds 0.3 food exhaustion at level 1, down to 0.15 at level 30,
  and no vein starts or continues at food level 6 or lower.
- Block tag `nerolandcore:vein_mineable`: every vanilla ore, Nether quartz ore, Ancient Debris, every log and
  `c:ores`.
- `/neroland veinmine` (your level) and `/neroland veinmine setlevel <level>` (operators).
- Config keys `veinMiningEnabled`, `veinMiningAnyBlock`, `veinMiningMaxLevel`, `veinMiningXpPerLevel`,
  `veinMiningBlocksAtFirstLevel`, `veinMiningBlocksAtMaxLevel`, `veinMiningTicksPerBlockAtFirstLevel`,
  `veinMiningTicksPerBlockAtMaxLevel`, `veinMiningHungerCostAtFirstLevel`, `veinMiningHungerCostAtMaxLevel` and
  `veinMiningMinFoodLevel`, all set by the server.
- Wiki page *Vein Mining*.

### Changed

- Vein mining XP is stored per player in `vein_mining.dat`, included in data exports and removed on erasure.
- NeoForge 26.4 updated to 26.4.0.19-beta.

## [1.33.0] - 2026-12-11

### Added

- The **Configurator** (`nerolandcore:configurator`, `sideconfig.ConfiguratorItem`): one wrench for side configuration
  on every Nero mod's machines. Right-click a machine face to cycle its mode, sneak + right-click to read it; in
  copy/paste mode right-click copies a machine's side config and sneak + right-click pastes it onto any machine (only
  the channels the target has). Right-click the air to choose the channel (automatic, items, fluids, gas, power);
  sneak + right-click the air to switch modes. Shaped recipe from iron and a Nero Alloy Ingot.
- `ConfiguratorTool.Tunable`: a block entity's extra setting (such as NeroTech's overclock preset) that the
  Configurator copies and pastes along with the side config.
- `ConfiguratorItem` helpers for other mods' `ConfiguratorTool.Target` hooks: `state`, `setState`,
  `selectedChannel`, `linkSource`, `setLinkSource`, `tell` and `channelName`. `sideconfig.ConfiguratorState` holds the
  tool's mode, channel, clipboard and pending link source in the new `nerolandcore:configurator_state` data component
  (stack NBT before Minecraft 1.20.5).
- The **Speed, Efficiency, Range and Capacity Modules** (`nerolandcore:speed_module`, `efficiency_module`,
  `range_module`, `capacity_module`, `upgrade.UpgradeModuleItem`), each with a tooltip and a shaped recipe from
  vanilla items and a Nero Alloy Ingot.
- `upgrade.UpgradeModules.CLASSIFIER`: the upgrade classifier every machine should hand to its `UpgradeContainer`. It
  accepts Core's modules and any item in the new item tags `neroland:upgrades/speed`, `neroland:upgrades/efficiency`,
  `neroland:upgrades/range` and `neroland:upgrades/capacity`.
- The five items are in Core's creative tab, the Configurator in `neroland:highlight/tools` and the modules in
  `neroland:highlight/upgrades`.
- Wiki pages *Configurator* and *Upgrade Modules*.

### Changed

- Old worlds keep their tools: the Configurators and modules NeroTech, NeroColonies, NeroAgriculture, Nerospace,
  NeroLogistics and NeroSecurity registered (and Nerospace's `sentry_test` block) load as the Core items
  (`registry/LegacyIds`) once those mods stop registering them.
- Dependencies: checked; every loader and library pin was already the newest patch release.

## [1.32.1] - 2026-12-11

### Fixed

- NeoForge 26.4: the game no longer crashes at startup on current NeoForge 26.4 builds. NeoForge renamed its HUD
  layer classes (gui layers became hud layers) during the 26.4 beta, and the shared HUD notification stack was
  registered through the old name.

### Changed

- Store page: the NeroLink app is out of beta, so the description now links to the app instead of the beta sign-up.
- Dependencies: NeoForge 26.4.0.16-beta, Forge 26.4-67.0.2.
- Build: the main development target is now Minecraft 26.4 (settings plugin 0.4.0); older lines are backports.

## [1.32.0] - 2026-12-10

### Added

- `command/CommandArguments`: text, number and true/false command arguments (`word`, `string`, `greedyString`,
  `integer`, `longArg`, `doubleArg`, `floatArg`, `bool`) that load on every Minecraft line. Minecraft 26.4 accepts
  only its own argument types, so a raw Brigadier `StringArgumentType`, `IntegerArgumentType` and so on stops world
  creation there; these return Minecraft's own types on 26.4 and Brigadier's before. Read the values back with
  Brigadier's getters, as before.
- `CommandArguments.suggest(provider)`: custom tab completion that loads on every line. Minecraft 26.4 also rejects
  a plain Brigadier `SuggestionProvider` in the command tree; on 26.4 this runs the provider on the server with the
  asking player's command source, and before 26.4 it returns the provider unchanged.

### Fixed

- Minecraft 26.4: one mod's command could stop world creation for everyone. 26.4 builds its command trees only from
  permission checks and its own suggestion types, so any other `.requires(...)` check or plain suggestion provider
  threw while the world's commands loaded. Core now adapts the finished command tree on 26.4: such a check moves into
  the command itself (the command still refuses anyone who fails it, as if it were not there) and plain suggestion
  providers are wrapped. The commands show in tab completion for everyone now.

### Changed

- Release workflow: Maven uploads to GitHub Packages now retry on a transient server error (5xx) as they do on a rate limit.
- Release workflow: a Maven upload that GitHub Packages left half done (the jar stored, the POM refused with 409) now
  finishes on the next try by uploading the POM alone, instead of stopping the release.
- Core's own `/neroland` commands use `CommandArguments`.

## [1.31.1] - 2026-12-10

### Fixed

- Minecraft 26.4: loading a world crashed on Fabric, because the `/neroland gate` and `/neroland data` commands
  used a text argument that Minecraft 26.4 no longer accepts. They now use Minecraft's own text argument, and the
  commands work as before.
- A progression gate opening or closing could crash the server when a fake player from another mod (such as an AI
  companion) was in the player list, because Core tried to send that player the updated gates over a connection it
  does not have (seen on NeoForge 26.3). Core now skips any player it cannot send to: the gate change is still
  saved and every real player still gets the update. Config and material-milestone updates are sent the same way.

## [1.31.0] - 2026-12-10

### Added

- Minecraft 26.4 on Forge (Forge 26.4-67.0.0), so Core now ships for 26.4 on all three loaders.

### Changed

- On Forge 26.4 the Trash Can and Ore Reclaimer screens are added to Minecraft's menu screen registry directly,
  because Forge 26.4 does not offer a register event for the new client registries yet.
- Dependencies: NeoForge 26.4.0.4-beta, Fabric API 0.169.3+26.4.

## [1.30.1] - 2026-12-08

### Fixed

- Crash reporting could crash the game. When another mod logged an error whose exception chain loops back on
  itself (an exception suppressed by its own cause), Core's log listener followed the loop until the stack
  overflowed, and the logging call that should only have reported the error threw instead (seen with Flywheel's
  shader warm-up on Fabric 26.3). The listener now walks each chain once, stops after 64 exceptions, and never lets
  a failure of its own reach the code that was logging.
- The check that skips other mods' mixin failures stops after 32 causes, so a looping cause chain cannot hang it.

## [1.30.0] - 2026-12-08

### Added

- Minecraft 26.4 on NeoForge (26.4.0.0-beta) and Fabric (Fabric API 0.169.2+26.4). Forge has no 26.4 release yet,
  so there is no Forge 26.4 jar; the Forge 26.3 jar stays limited to 26.3.
- The 26.4 jars follow Minecraft 26.4's changes: block sounds use the new sound sets, menu slots declare their
  section, the Trash Can and Ore Reclaimer screens register through the new menu-screen registry, the shared HUD
  notification stack uses the new layer callback, and the item-highlight border is drawn by each slot widget.

### Changed

- Build: the Neroland convention plugins 0.3.0 (ModDevGradle 2.0.150, Fabric Loom 1.19.7, ForgeGradle 7.0.41).
- Dependencies: Forge 26.2-65.1.7 and 26.3-66.1.11.

## [1.29.0] - 2026-12-06

### Added

- Nine solar-system ores for Nerospace, each needing an iron pickaxe and dropping its raw material (more with
  Fortune; Silk Touch keeps the ore block): Cinnabar Ore (Mercury), Tesserite Ore (Venus), Jovium Ore (Jupiter),
  Cronium Ore (Saturn), Caelite Ore (Uranus), Abyssite Ore (Neptune), Charonite Ore (Pluto), Ganymedite Ore
  (Ganymede) and Callistite Ore (Callisto), with Raw Cinnabar, Raw Tesserite, Raw Jovium, Raw Cronium, Raw Caelite,
  Raw Abyssite, Raw Charonite, Raw Ganymedite and Raw Callistite. Nerospace generates them on those worlds; Core
  places none in the world. All appear in Core's creative tab and carry the `c:ores/<material>` and
  `c:raw_materials/<material>` tags.
- Without Nerospace, the Ore Reclaimer turns them into vanilla materials: Cinnabar into Redstone Ore and 2 Redstone
  Dust, Tesserite and Cronium into Gold Ore and Raw Gold, Jovium and Ganymedite into Iron Ore and Raw Iron, Caelite
  and Abyssite into Lapis Lazuli Ore and 3 Lapis Lazuli, Charonite into a Block of Amethyst and 2 Amethyst Shards,
  and Callistite into Copper Ore and Raw Copper.
- Optional Create crushing recipes for the nine ores, like the other Nero ores.

### Dependencies

- Updated JEI (Minecraft 26.1.2) from 29.53.0.115 to 29.54.0.123.
- Updated JEI (Minecraft 26.3) from 31.17.0.113 to 31.25.0.136.

## [1.28.1] - 2026-12-06

### Fixed

- Minecraft 1.20 to 1.21.4: a saved-data store whose codec encodes to a list or a single value (not a compound)
  could not be saved, so every autosave failed for it (seen with NeroCompanion's incubator store). Such stores
  are now written under a `nerolandcore:value` entry and read back from it; compound stores are unchanged.
- Item highlights no longer crash a screen when another mod's inventory slot throws while being read; the
  highlight for that slot is skipped.

## [1.28.0] - 2026-12-05

### Added

- HUD notifications: one shared, client-only notification stack for every Nero mod (`client.notify`). A mod
  posts a card with `NeroNotifications.post(HudNotification)` (title, optional second line, item icon, accent
  colour, duration, and an optional painter for a card with its own look); Core draws them in one corner, top
  left by default, so notifications from different mods stack instead of overlapping. Up to three cards show at
  once and the rest wait their turn; cards from one mod that share a collapse key fold into one "+N more" card;
  nothing moves while the HUD is hidden (F1) or the debug screen is open (F3). A mod with a steady panel in a
  corner calls `NeroNotifications.reserve` so cards stack below it.
- Client config: `hudNotificationsEnabled`, `hudNotificationsMaxVisible` (1 to 5, default 3) and
  `hudNotificationsCorner` (`TOP_LEFT` or `TOP_RIGHT`).

## [1.27.0] - 2026-12-04

### Added

- Map layer API: providers can draw lines (`MapLine`, offered through `MapLayerSink.line`) with a direction and a
  flow state (`MapFlow`). Lines share each layer's id space and cap with markers and areas, and each layer may
  return up to 2 048 line points per query. `MapQueryResult` gains a `lines` list.
- Map layer API: fields, a value per chunk for heat maps such as pollution or radiation. A provider declares
  them with `MapLayerProvider.fields()` (`MapFieldInfo`) and fills a capped `MapFieldSink` from `queryField`; a
  consumer calls `MapLayerRegistry.queryField`, guarded like `query`. A field describes the world, so every
  viewer gets the same values. `MapEvents.fireMeasured` tells a map consumer that a player took a reading with
  an instrument; Core stores nothing.
- Map layer API: travel ranges (`MapRange`, from `MapLayerProvider.ranges`), so a map can show how far a player
  can still go on oxygen or battery and where they can top up. Only the viewer's own ranges, only while online.
- Map layer API: every area shape can carry an optional height band (`withHeight`, `hasHeight`, `minY`, `maxY`),
  so a map can show one floor of a structure.
- Map layer API: a system chart (`MapBody`, `MapBodyLink`, `MapSystem`, from `MapLayerProvider.system`) for a
  solar-system view of worlds, stations and routes.
- Map layer API: a marker can point at a NeroLink module section with `MapCard`; a consumer fetches it through the
  link registry as the viewer, so the card adds no data path of its own.
- Map layer API: located, transient alerts (`MapAlert`, `MapAlerts`) for the owner or members of a thing. Nothing
  is stored or logged.
- `MapLayerConformance` also checks lines, fields, ranges and the system chart.
- Every existing constructor, factory and method of the map API is unchanged.
- Optional Create recipes (data only, loaded only when Create is installed; Create ships for Forge 1.20.1,
  Fabric 1.20.1 and NeoForge 1.21.1): crushing for every Nero ore (one drop, 75% a second, 75% an Experience
  Nugget, 12.5% the vanilla host stone), milling Void Crystal into Void Crystal Dust, and pressing Nero Alloy and
  Starsteel ingots into plates. See `wiki/Create-Compatibility.md`.

### Changed

- Build: newer loader patches on the same Minecraft lines: NeoForge 21.1.268, 26.1.2.130, 26.2.0.95 and
  26.3.0.119; Forge 26.3-66.1.9; Fabric API 0.92.13+1.20.1, 0.116.19+1.21.1, 0.141.7+1.21.11, 0.155.4+26.1.2,
  0.161.1+26.2 and 0.169.0+26.3.

## [1.26.4] - 2026-12-03

### Fixed

- Fabric: mods that declare entity attributes through `EntityRegistrationSupport` no longer lose them when
  another mod in the pack has made the vanilla default-attribute map read-only. Fabric API's `register` threw
  `UnsupportedOperationException` for every entity (seen with NeroCreatures and NeroRuins in a 225-mod pack),
  so those entities had no attributes. Core now keeps such attributes in its own fallback and answers
  `DefaultAttributes.getSupplier`/`hasSupplier` from it, and logs one warning instead of an error per entity.

## [1.26.3] - 2026-12-03

### Changed

- Build: the Gradle scripts use neroland-gradle 0.2.0. Maven Central dependencies are fetched through Google's
  mirror first, so release builds stall less often when Maven Central is slow (`-Pneroland.centralMirror=false`
  turns the mirror off).
- The GitHub wiki copy of each page now opens with a link to the same page on nerolandmc.net (wiki publish workflow only; the mod is unchanged).

### Fixed

- Build: the Fabric, NeoForge, Forge and Stonecutter mavens are searched before the Gradle plugin portal, so
  plugin downloads no longer fail when the portal is under load. The jars are unchanged.

## [1.26.2] - 2026-12-02

### Changed

- Build: the Gradle scripts now use the shared Neroland convention plugins (`za.co.neroland.*` from
  [neroland-gradle](https://github.com/Neroland/neroland-gradle)), so they hold only what Core does differently.
  The jars are unchanged apart from the fix below.

### Fixed

- Fabric: on Minecraft 26.x, `fabric.mod.json` now asks for Java 25, which those versions need, instead of Java 21.
- Build: a comment-only root `build.gradle.kts` is back so Dependabot's Gradle updates work again; Gradle never
  evaluates it.

## [1.26.1] - 2026-12-01

### Changed

- Build: every Gradle script is now Kotlin DSL (`settings.gradle.kts`, `stonecutter.gradle.kts` and each loader's
  `build.gradle.kts`). The conversion is one to one: the jars, their contents and the build tasks are unchanged.
  The unused root `build.gradle` is gone.

## [1.26.0] - 2026-11-27

### Added

- Clathrate Ore, Titan's ore: methane-laden ice that needs an iron pickaxe. It drops Methane Clathrate
  (more with Fortune), and Silk Touch keeps the ore block. Nerospace generates it on Titan; Core places
  none in the world. Both appear in Core's creative tab and carry the `c:ores/clathrate` and
  `c:raw_materials/clathrate` tags.
- Without Nerospace, the Ore Reclaimer turns Clathrate Ore into Packed Ice and Methane Clathrate into Ice.

## [1.25.0] - 2026-11-27

### Added

- Every Nero ore now lives in Core, with the material it drops: Nerospace's planet ores (Nerosium,
  Deepslate Nerosium, Nerosteel, Xertz Quartz, Amber Sap, Ilmenite, Cheese, Hematite, Cindrite, Glacite,
  Voidglass, Brine Salt, Vent Sulfide and Europium Ore), the Block of Raw Nerosium, NeroEvents' Embedded
  Meteor Ore and NeroPower's Pallurite Dust. They use `nerolandcore:` ids and appear in Core's creative tab.
  Core does not generate them; each home mod still places them in the world.
- Old worlds keep these blocks and items. Their old ids (`nerospace:`, `neroevents:`, `neropower:`) load
  as the new Core ids on every loader and Minecraft line, including in chunks, containers and inventories.
  This also works after the old home mod is removed.
- `ore.OreBehaviours` lets a home mod attach extra behaviour to a Core ore, such as custom drops or an
  effect after a player breaks it.
- The Ore Reclaimer, an unpowered block that slowly turns a Nero ore or raw material into a vanilla one.
  It only does this when the ore's home mod is not installed. Conversions are datapack files in
  `neroland/ore_reclaiming/`, and hoppers and pipes can feed and empty it.
- The Ore Reclaimer has its own block art: a hopper intake on top, an outlet underneath and a grinding window
  on the front. It faces the player who placed it and animates while it is converting.

## [1.24.0] - 2026-11-26

### Added

- Minecraft 1.20.2, 1.20.3 and 1.20.5 on NeoForge. The 1.20.3 and 1.20.5 targets
  use NeoForge 20.3.8-beta and 20.5.21-beta, respectively.
- A shared Configurator API lets mods expose their own controls and power readouts.
  Configurators can also use Core's existing machine side configuration.
- A rolling 20-tick energy meter tracks generation, transfer and consumption for in-game readouts.

## [1.23.0] - 2026-11-26

### Added

- Minecraft Java Edition 1.20.1 through 1.20.6 builds for Fabric.
- Forge builds for Minecraft 1.20.1, 1.20.2, 1.20.3, 1.20.4 and 1.20.6.
- NeoForge builds for Minecraft 1.20.4 and 1.20.6.
- The Forge 1.20.1 jar also passed dedicated-server testing on the legacy NeoForge fork (47.1.106).

## [1.22.0] - 2026-11-26

### Added

- Minecraft Java Edition 1.20 builds for Fabric and Forge, using Java 17.

## [1.21.0] - 2026-11-26

### Added

- Minecraft 1.21.3, 26.1 and 26.1.1 builds for Fabric, Forge and NeoForge.

## [1.20.2] - 2026-11-26

### Fixed

- **Telemetry no longer goes silent when another mod starts Sentry.** Every Nero mod ships the same
  deduplicated Sentry jar, so each mod's global `Sentry.init` replaced the previous one and only the last
  mod to start kept reporting. Core now reports through its own isolated Sentry client and scopes and never
  touches the global `Sentry` API. Same opt-out (`telemetryEnabled`), same filtering and scrubbing, no new
  data.

## [1.20.1] - 2026-11-26

### Added

- **Item energy seam (`energy.ItemEnergyLookup`, `ItemEnergyProvider`).** Mods register a provider for
  their energy-holding items; any charger or tool finds the stack's `NeroEnergyStorage` through
  `ItemEnergyLookup.find(stack)`. A plain registry, so it works on Fabric too. First match wins; a
  throwing provider is skipped and logged once by class name.
- **Land-protection SPI (`protection.ClaimCheck`, `ClaimChecks`).** Claims mods register a check;
  `isProtected(level, pos)` for world effects with no player and `mayInteract(player, level, pos)` for
  player actions. Any protecting check or any denial wins; no checks means open land; a throwing check
  fails closed.
- **Per-player data export (`data.PlayerDataExport`, `PlayerDataExporter`).** The access/portability
  twin of `PlayerDataErasure`: mods register an exporter under their mod id, and
  `/neroland data exportme` (operators: `/neroland data export <uuid>`) hands the requester one JSON
  document (schema 1) with a section per mod, the mods that store nothing, any exporter that failed,
  and a yes/no `erased` answer from the erasure tombstones. Core exports its own records (per-player
  gates, material milestones, last-seen time, NeroLink alerts). Delivered as click-to-copy chat, capped
  at 256 KiB, never written to disk or logged.
- Documented `c:steam` and `c:heavy_water` as ecosystem fluid tags (declared by NeroPower) in
  `docs/TAGS-AND-DATAPACKS.md`.

### Fixed

- A hand-edited `NaN` in a double config value now falls back to the (clamped) default instead of
  passing the range clamp.

## [1.20.0] - 2026-11-17

### Added

- **Trophy API (`za.co.neroland.nerolandcore.trophy`).** A purely additive, data-driven trophy registry.
  Trophies load from `data/<ns>/neroland_trophies/*.json` and collections from
  `data/<ns>/neroland_trophy_collections/*.json`, reload-safely (cached on the server and its resource
  manager, held weakly; no lifecycle hook). Types: `TrophyDefinition` (icon, tier, optional trigger,
  hidden, lang-key title/description, `requires_mod` as one id or a list, category, order, optional
  `TrophyReward`, schema), `TrophyTier` (bronze, silver, gold, nero), `TrophyTrigger` with six codecs
  (`advancement`, `nero_event` with `gate` / `material_milestone` / `reputation` / `currency`, `stat`,
  `item_obtained`, `block_placed`, `dimension_visited`; `threshold` reserved and rejected),
  `TrophyCollection` (members, trim, optional completion trophy), `TrophyLoadReport`.
- Quiet skip rules and hard bounds: absent `requires_mod` and missing icon items skip silently; files over
  16 KiB, more than 8 192 files per folder, 4 096 trophies, 512 collections or 256 members are rejected;
  malformed files, unknown collection members and collection/trophy id clashes are reported (at most 64
  issues kept). One summary log line per load, counts only.
- `TrophyApi` (definitions, `award`, `has`, `earned`, `revoke`; server thread only), the `TrophyProvider`
  SPI with a no-op default that stores nothing, `AwardSource`, and `TrophyEvents` (awarded, revoked,
  collection completed, record erased).
- Wiki page "Trophies" and a `USING-CORE.md` section.
- **Nero Mods Demo (`za.co.neroland.nerolandcore.demo`).** A "Nero Mods Demo" button on the singleplayer world
  list opens a picker of every registered demo module whose required mods are loaded, then creates a fixed-seed
  creative world with a void overworld and showroom game rules. On its first start Core builds a hub, a path and
  one plot per selected module in a fixed order, so the same selection always gives the same world. Mods take part
  through `DemoModule` (id, name, icon, sort order, required mods, `DemoFootprint`, guide text, `build`) and
  `DemoRegistry`; `DemoBuildContext` offers labels, guide text and walk-on travel pads. Core registers a small
  exhibit of its own materials and storage blocks. The runtime is Minecraft 26.3 only; the API types compile on
  every line. New config option `demoButtonEnabled` (default `true`, client-side) hides the button.
  `docs/DEMO-WORLDS.md` and the wiki page "Nero Mods Demo".

### Privacy

- Core stores no trophy data; the trophy provider mod does and handles its own erasure.
- A demo world stores one marker (`nerolandcore:demo`, through `SavedDataRecovery`): that it is a demo world, the
  selected module ids and whether the build finished. No player data; other worlds are never touched.

## [1.19.0] - 2026-11-16

### Added

- **Map layer API (`za.co.neroland.nerolandcore.map`).** A purely additive contract through which any Nero
  mod can offer map layers (markers and areas) to a map consumer such as NeroMaps without either side
  depending on the other. Providers implement `MapLayerProvider` and register with
  `MapLayerRegistry.register`; consumers run them only through `MapLayerRegistry.query`, which builds a
  per-provider capped `MapLayerSink`, isolates exceptions, discards a failed provider's partial output,
  seals the sink and returns an immutable `MapQueryResult` (with reject counts by reason and elapsed time).
  Value types: `MapLayerInfo`, `MapScope`, `MapMarker`, `MapArea` (`Rect`, `Circle`, `Chunks`, `Polygon`),
  `MapAreaStyle`, `MapLabel` (sanitised), `MapBounds`, `MapViewer` (id and captured position, never the
  player object), `MapDimensionBadge`. `MapEvents` carries "this layer changed here" hints.
- **The scoping rule is part of the API**: a provider returns only what that viewer may see (owner or
  member list where the mod records one; proximity measured from the viewer's own server-side position
  only for unowned things; discovered-only for world features); never a server-wide roster, never a
  nearest-player lookup, no other player's identity in any label.
- `MapLayerConformance` — a reusable fixture in the main source set (like `ErasureConformance`) that runs a
  provider against an entitled viewer, a stranger beside them, offline and far copies and an absent
  dimension, and checks scopes, proximity radius per item, caps and payload budgets, and identity leaks.
- Core renders nothing, stores nothing and never calls a provider on its own initiative; registering a
  provider costs one map entry. Core holds no map data (see `PRIVACY.md`).

## [1.18.0] - 2026-11-16

### Added

- **Erasure tombstones (`data.ErasureTombstones`).** A shared, minimal record that lets mods release an
  owned entity (pet, drone, companion) that was in an unloaded chunk when its owner's data was erased.
  Core writes a salted one-way hash of the erased player inside every erasure, before any mod's eraser
  runs; mods mark the entities they could not free (`markEntity`), check `shouldRelease(owner, entity)`
  when an unindexed entity loads, and report it freed (`entityFreed`). `ownerReturned` clears the hash
  when a returning player gets a new pet. Owner hashes are kept `max(dataRetentionDays, 365)` days and
  the salt is deleted with the last one; entity markers live until freed. No listing API, never logged,
  hard cap with a WARN count. Documented in `PRIVACY.md` and `docs/COMPLIANCE.md`.
- `ErasureConformance.tombstoneReleases(subsystem, store, entity)` — conformance check that an eraser
  leaves its unloaded entities releasable.
- **Scheduled retention sweep.** The `dataRetentionDays` inactivity purge now runs by itself at server
  start and once a day while `dataRetentionDays` is above 0. New config key `dataRetentionScheduledPurge`
  (default `true`) turns the schedule off; `/neroland data purge-inactive` still runs it on demand. The
  same daily pass expires old erasure tombstones. Logs counts only.
- `SavedDataCompat.saveNow(level)` — writes a level's changed saved data now and waits.

### Changed

- **Erasure is saved to disk before it reports success.** `PlayerDataErasure.eraseAndReport` (both erase
  commands and the retention sweep use it) now backs up the tombstones and saves the overworld's saved
  data at the end of the request, so a crash right after an erasure cannot load the erased rows back from
  the old file. A failed save reports the request as incomplete. The retention sweep saves once per sweep.

### Dependencies

- Updated Fabric Loader from 0.19.5 to 0.20.1.
- Updated Fabric API (Minecraft 1.21.1) from 0.116.17+1.21.1 to 0.116.18+1.21.1.
- Updated Fabric API (Minecraft 26.3) from 0.162.0+26.3 to 0.166.2+26.3.
- Updated NeoForge (Minecraft 1.21.1) from 21.1.265 to 21.1.266.
- Updated NeoForge (Minecraft 26.1.2) from 26.1.2.116 to 26.1.2.126.
- Updated NeoForge (Minecraft 26.2) from 26.2.0.90 to 26.2.0.93.
- Updated NeoForge (Minecraft 26.3) from 26.3.0.76 to 26.3.0.103.
- Updated Forge (Minecraft 1.21.1) from 1.21.1-52.1.20 to 1.21.1-52.1.21.
- Updated Forge (Minecraft 1.21.11) from 1.21.11-61.2.4 to 1.21.11-61.2.5.
- Updated Forge (Minecraft 26.1.2) from 26.1.2-64.1.4 to 26.1.2-64.1.6.
- Updated Forge (Minecraft 26.2) from 26.2-65.1.4 to 26.2-65.1.6.
- Updated Forge (Minecraft 26.3) from 26.3-66.0.11 to 26.3-66.1.8.
- Updated JEI (Minecraft 26.1.2) from 29.47.0.109 to 29.53.0.115.
- Updated JEI (Minecraft 26.2) from 30.42.0.236 to 30.48.0.244.
- Updated JEI (Minecraft 26.3) from 31.12.0.65 to 31.17.0.113.
- Updated the EMI port for Minecraft 26.3 to build+62 on Fabric and NeoForge.
- Updated Stonecutter from 0.9.8 to 0.10.
- Updated the Gradle distribution from 9.8.1 to 9.9.1.
- Updated the Sentry Java SDK from 8.60.0 to 8.64.0.

## [1.17.6] - 2026-11-14

### Fixed

- **A damaged save file no longer causes an error on every world load.** If one of Core's saved-data files can
  no longer be read (for example after a crash part-way through a save), Core now moves it aside as
  `<name>.dat.corrupt` before the game tries to read it, then restores the last good backup or starts that data
  fresh. Before, the damaged file stayed in place and failed again on every load. One `.corrupt` copy is kept per
  store; a newer one replaces it.
- **A successful restore from backup is no longer reported as an error.** Crash reporting now sends it as a
  warning. Losing data with no backup to restore is still reported as an error.
- **Forge: Core no longer reports a crash that another mod caused.** When another mod's mixin stops Minecraft's
  menu screens from loading, Core now logs a warning that points at the earlier error instead of sending a crash
  report against Core. The game still cannot start in that case; the other mod needs fixing or removing.

### Changed

- Data erasure (`/neroland data eraseme`) also deletes a store's `.corrupt` copy, so damaged files are covered by
  erasure requests too.
- Handled errors that Core reports are now grouped by where they happened, so related reports land in one issue.

## [1.17.5] - 2026-11-08

### Fixed

- **Side configuration on Minecraft 26.3: left-click set a face to Disabled instead of cycling it.** Minecraft
  26.3 numbers mouse buttons differently, so the machine side panel mixed up left and right clicks. Left-click
  cycles a face's mode again and right-click sets it to Disabled, as on every other version.
- **Forge jars accepted Forge builds older than the one they were compiled against.** The `forge` dependency
  floor was the major only (for example "any 54.x"), so an early build that lacks API added later in the same
  major could load Core and crash. Each Forge jar now requires at least the Forge build it was compiled against,
  so an older Forge shows a clear "update Forge" message instead.

## [1.17.4] - 2026-11-06

### Changed

- Report erasure and backup failures, retain failed records for retry during retention sweeps, and document world data handling. Allow translations to fall back to English while preserving placeholder checks.

## [1.17.3] - 2026-11-02

### Fixed

- **1.21.x client crash on startup (`Critical injection failure ... could not find any targets
  matching 'extractSlot'`).** The item-highlight mixin on `AbstractContainerScreen` targeted the
  26.x method `extractSlot`, which does not exist before 26.1, so every 1.21.x client failed to
  launch. It now hooks `renderSlot(GuiGraphics, Slot)` on 1.21.1–1.21.10,
  `renderSlot(GuiGraphics, Slot, int, int)` on 1.21.11, and `extractSlot` on 26.x as before.
  Slot highlights now render on 1.21.x as they do on 26.x.

## [1.17.2] - 2026-10-31

### Changed

- Release uploads now target CurseForge and GitHub Releases only.
- Removed automatic project description and gallery uploads.
- Renamed the website overview source to `art/description.md` and refreshed public documentation links.

## [1.17.1] - 2026-10-31

### Fixed

- **Forge creative-tab crash (`Registry Object not present: nerolandcore:nero_alloy_block`).**
  Provider creation and deferred-register attachment now share a lock, preventing parallel mod
  constructors from losing registrations in the shared queue. Applied the same fix on NeoForge.
  Failed attachments remain pending instead of being marked as attached.

[1.17.6]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.6
[1.17.5]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.5

[1.17.3]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.3

[1.17.2]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.2

[1.17.1]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.1

## [1.17.0] - 2026-10-30

Adds Minecraft 1.21.x builds next to the 26.x ones. Additive only on 26.x: no existing public
signature, id, tag, capability or config key changes, and 26.x worlds load unchanged.

### Added

- **Minecraft 1.21.x builds.** Core now also builds for Minecraft **1.21.1, 1.21.4, 1.21.5, 1.21.8,
  1.21.10 and 1.21.11** on NeoForge, Fabric and Forge (18 new jars, next to the nine 26.x ones). The
  1.21.8 jar also runs on 1.21.7 and the 1.21.10 jar on 1.21.9; each jar refuses any other version.
  1.21.x jars target Java 21. Nothing changes on 26.x.
- Compatibility seams so mods built on Core can follow it onto 1.21.x from the same source:
  `data.SavedDataCompat` (declare and load saved data on every version: use
  `SavedDataCompat.type(id, constructor, codec)` instead of `new SavedDataType<>(..)`), stand-ins for
  `SavedDataType`/`SavedData` (1.21.1–1.21.4) and `ValueInput`/`ValueOutput` (1.21.1–1.21.5) in
  `data.compat`, and `registry.PropertiesCompat` / `registry.BlockEntityTypeCompat` for 1.21.1
  registration. On 26.x these are thin pass-throughs.

### Fixed

- **Forge:** the Forge jar now embeds Sentry 8.60.0, the version Core is built against and the one the
  NeoForge and Fabric jars already embed (it embedded 8.45.0). Mods that depend on Core can start a Forge
  development run again: Core's Maven jar no longer asks Forge for an embedded Sentry it does not contain.
- **Rain, snow, mob spawning and world generation treat Neroland Core blocks as solid on Minecraft 26.3.**
  Minecraft 26.3 builds its height maps from a fixed block tag instead of asking each block, so Core's
  material blocks, Plasma Glass, storage blocks and Trash Can were see-through to them: rain and snow
  fell through roofs built from them and features placed on them could be skipped. The 26.3 builds now
  add every Core block to that tag. 26.1.2 and 26.2 were not affected.

### Known limitations

- On Fabric 1.21.4–1.21.8 there is no Fabric API recipe sync, so a client-only JEI on a server without
  JEI shows only vanilla recipes. 1.21.1 is unaffected
  because the game still sends every recipe to the client.
- The 1.21.x builds compile and pass the unit tests but have not yet been play-tested in game.

[1.17.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.17.0

## [1.16.0] - 2026-10-24

### Changed

- **The Neroland creative tab now lists only Neroland Core's own items.** Every Nero mod now has its
  own creative tab, so other mods' items no longer pile into Core's. Items handed to the old
  contribution methods by another mod are ignored when the tab is built (one debug-level log line per
  session). The Neroland Decor tab has no Core items, so it is now empty and Minecraft hides it.

### Deprecated

- `CoreCreativeTab.add(Supplier)`, `CoreCreativeTab.addDecor(Supplier)`, `CoreCreativeTab.addStack(Supplier)`
  and `CoreCreativeTab.NEROLAND_DECOR`, marked for removal in 2.0. Register a creative tab in your own
  mod instead (`RegistrationProvider.get(Registries.CREATIVE_MODE_TAB, MOD_ID)` with
  `CreativeModeTab.builder(Row, int)`). The members still exist, so mods compiled against 1.15.0 and
  earlier keep loading.

### Fixed

- Crafting recipes now unlock in the recipe book the first time a player picks up one of their ingredients (21 recipe-unlock advancements, generated by `tools/gen_recipe_unlocks.py`; run it again after adding a recipe, `--check` verifies).
- **JEI now shows Nero crafting, smelting and stonecutting recipes on servers that do not run JEI.**
  Since Minecraft 26.x the client holds no recipe list, and JEI only asks the server for vanilla-type
  recipes when it is installed there too, so players saw vanilla recipes only. Core now sends the same
  set JEI would (crafting, stonecutting, smelting, smoking, blasting, campfire, smithing) on NeoForge
  and Fabric, so every Nero mod's recipes reach the client. Forge has no JEI build for 26.x and is
  unchanged. No player data is involved.
- **Block and loot drops work as intended on Minecraft 26.3** (NeoForge, Fabric and Forge). Minecraft
  26.3 changed the loot-table file format and silently ignores the old one, so conditions and drop
  modifiers (explosion survival, door/slab block-state checks, drop counts, random chances) were skipped.
  The 26.3 builds now ship every loot table in the new format. 26.1.2 and 26.2 were not affected.
- Plasma Glass blocks and panes now mine at pickaxe speed.

[1.16.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.16.0

## [1.15.0] - 2026-10-11

Integration seams requested by NeroEconomy, plus hardening. Additive only: no existing public
signature, record component, tag, id, capability or config key changes.

### Added

- **Attributed currency calls.** `CurrencyApi.deposit/withdraw(UUID, Currency, long, String sourceModId,
  String reason)` and `CurrencyApi.transfer(UUID, UUID, Currency, long, String, String)`. `sourceModId`
  must match `[a-z0-9_.-]{1,64}` and `reason` must match `[a-z0-9_]{1,32}`; an invalid value returns
  `false` without reaching the provider. `CurrencyProvider` gains matching default overloads that
  delegate to the 3-argument methods, so existing providers are unaffected.
- **`CurrencyEvents.onAttributedChange`** and the new `CurrencyEvents.AttributedChange(change, sourceModId,
  reason)` record. This is a side-channel: `BalanceChange` and `onChange` are unchanged.
- **`event.SourceIds`** holds the shared `SOURCE_MOD_ID` / `REASON` patterns and `isValidSourceModId` /
  `isValidReason`.
- **Threshold publisher identity.** `ThresholdEvents.fire(String sourceModId, ThresholdCrossing)`,
  `ThresholdEvents.onSourcedCrossing(Consumer<SourcedCrossing>)` and the
  `ThresholdEvents.SourcedCrossing(sourceModId, crossing)` record. The existing `fire(crossing)` still
  works and reports a `null` source.
- **Offline progression gates.** `ProgressionGates.isOpen/open/close(MinecraftServer, UUID, Identifier)`
  work for online and offline players. A `TEAM` gate resolves through the player's scoreboard team (looked
  up by their cached profile name) and falls back to the player's own row. These overloads fire the same
  `GateEvents` and re-sync online players.
- **Item lookup seam.** The `item.ItemSource` interface (`count(server, player, itemId)` and
  `extract(server, player, itemId, n, simulate)`) and the `item.ItemSources` registry, keyed by mod id. The
  registry provides `register`, `unregister`, `get`, `modIds`, `count`, `countBySource` and `extract`; it
  aggregates in registration order and isolates failing sources.
- **`SavedDataRecovery.backupNow(ServerLevel, SavedDataType, T, String, HolderLookup.Provider)`** encodes
  with an explicit registry provider.
- **NeroLink alert caps** in new config keys `linkAlertsMaxPerPlayer` (default 50) and
  `linkAlertsMaxPerModule` (default 25). Over a cap, the oldest acknowledged alert is evicted first, then
  the oldest. Each eviction publishes an `alerts` event with `"event": "evicted"`.

### Changed

- **Listener isolation on every Core bus.** `CurrencyEvents`, `ReputationEvents`, `GateEvents`,
  `MaterialMilestoneEvents`, `ThresholdEvents`, `LinkEventBus` and `ItemSources` now catch a listener's
  `RuntimeException`, log it once per listener class (bus, class, exception type and top frame only, never
  the payload or message) and continue with the next listener.
- `LinkAlerts` publishes its `alerts` events under the alert's own module id, falling back to `core` when
  the id is blank. Previously every alert event was published as `core`.
- `SavedDataRecovery` backups are now encoded and decoded with the level's registry-aware ops, so stores
  holding registry-backed data (item stacks with components) back up correctly on 26.x.
- Each loader manifest now caps the Minecraft range per cell, so a jar only loads on its own minor line.
  This avoids cross-line `NoSuchMethodError` crashes.
- `registry.BlockCodecs` now looks up codecs with `MethodHandles` instead of broad reflection.

### Fixed

- **Silent saved-data decode failures on 26.x.** On 26.x vanilla does not throw for an unreadable file or
  a codec error: it returns a fresh or partial store, which the first backup pass then wrote over the good
  backup. `SavedDataRecovery.get` now re-checks each store's primary file on its first load per world. If
  the codec rejects the file, it restores the last-known-good backup and reports the failure through the
  log and the scrubbed handled-error telemetry. With no usable backup, it keeps vanilla's store without
  overwriting the unreadable file.
- Datapack-driven loaders (meteor materials, gates, material milestones) also catch `LinkageError` and
  fall back to their built-in defaults.

[1.15.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.15.0

## [1.14.0] - 2026-09-24

EMI compatibility. No gameplay, id, tag or config change.

### Added

- **EMI support.** Every Neroland Core recipe uses a vanilla recipe type, which EMI shows on its own, so
  nothing needed a plugin. The build now compiles against the community EMI Unofficial Port (Unstable),
  the only EMI build for Minecraft 26.x, and dev clients load it with `-PwithEmi` (default runs stay
  JEI-only). EMI stays optional.

[1.14.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.14.0

## [1.13.0] - 2026-09-20

Minecraft **26.3** support. Additive only: one new API class (`registry.BlockCodecs`); no existing API signature, tag, id, capability or config key changes.

### Added

- **Minecraft 26.3** as a new Stonecutter node on every loader — NeoForge `26.3.0.7-beta`,
  Forge `26.3-66.0.2` and Fabric (fabric-api `0.161.0+26.3`, NeoForm `26.3-1`) — built alongside
  26.1.2 and 26.2, so every release now ships **nine** loader × version jars.
- JEI `31.1.0.12` pinned for the 26.3 node (common + NeoForge/Fabric APIs; Forge stays on the
  common API only, as JEI still publishes no Forge 26.x artifact).

### Changed

- VS Code run/debug configurations (`.vscode/launch.json`, `.vscode/tasks.json`) gain the three
  26.3 cells; the "Build all" task now builds all nine.
- CI (`multiloader.yml`, `publish.yml`) builds, attaches and publishes the 26.3 jars.
- JEI pins moved to the newest published builds on each Minecraft version: `29.40.0.101` (26.1.2), `30.35.0.223` (26.2) and `31.3.0.18` (26.3). Compile-time API only — JEI remains a soft dependency and the shipped jar gains no hard requirement.
- **Fixed (26.3-fatal):** the `battery`, `fluid_tank`, `gas_tank` and `item_store` recipes referenced `c:ingots/nerosium` and `c:ingots/nerosteel` — tags owned by Nerospace, not Core. With Core loaded without Nerospace the tags do not exist, and 26.3 loads recipes as a datapack registry, so a single unresolvable ingredient aborts registry loading and world creation fails outright (26.1.2/26.2 merely skipped the recipe with a warning). The four recipes now ship in Nerospace, which owns those materials and already depends on Core; the recipe ids are unchanged (`nerolandcore:battery`, …), so a Core+Nerospace install crafts exactly as before. Core no longer references a tag it does not define.

### 26.3 port notes

- **`registry.BlockCodecs`** (new API) — version-neutral replacement for `Block.simpleCodec` / `propertiesCodec`. It resolves the vanilla members reflectively on 26.1.2 / 26.2 and returns an inert placeholder on 26.3+, where block-type codecs no longer exist. Core's own storage blocks use it.
- Build: the shared `common/` Java source is now preprocessed by Stonecutter for every non-active node (`stonecutterProcessCommon`), so common code can carry `//? if >=26.3 {` blocks, and `common/src/main/resources-<mc>` overlay folders are merged over the shared resources for matching nodes (`mergeCommonResources`). The active node still compiles the raw `common/` folder.
- NeoForge metadata: the deprecated `logoFile` property is replaced by `iconFile` on 26.2+ (the logo is a square 256x256 PNG) while 26.1.2, whose FML only understands the old key, still gets `logoFile` — the key is chosen per cell when the manifest is expanded. This clears NeoForge 26.2+'s dev-only "uses the deprecated `logoFile` property" warning screen. The Forge manifest is unchanged: `logoFile` is still the only key Forge supports.

[1.13.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.13.0

## [1.12.0] - 2026-09-19

Fluid interoperability with the rest of the modded ecosystem. Additive only — no existing API
signature, tag, id, capability or config key changes.

### Added

**Standard fluid-capability bridge on all three loaders**

- `NeoForgeFluidHandlers`, `ForgeFluidHandlers` and `FabricFluidHandlers` adapt Core's
  `NeroFluidStorage` to and from each loader's own fluid surface — NeoForge
  `Capabilities.Fluid.BLOCK` (a `ResourceHandler<FluidResource>`), Forge
  `ForgeCapabilities.FLUID_HANDLER` (`IFluidHandler`), and Fabric `FluidStorage.SIDED`
  (`Storage<FluidVariant>`). This is the fluid twin of the Forge-Energy bridge added in `1.3.2`,
  and it closes the "deferred enhancement" `NeroFluidStorage` has carried since `1.1.0`.
- `FluidLookup.find(...)` now falls back to the loader's standard fluid capability when a block
  exposes no Nero fluid, so Core tanks and downstream machines treat third-party fluid pipes and
  tanks as first-class neighbours.
- Core's **Fluid Tank**, **Creative Fluid Tank** and **Trash Can** are additionally exposed on the
  standard fluid capability, so any mod's pipes fill and drain them directly — the same way the
  Item Store has always ridden the standard item handler.
- Transactions are honoured in both directions: the NeoForge adapter is a `SnapshotJournal` and the
  Fabric adapter a `SnapshotParticipant`, so an aborted transfer rolls a Nero tank back exactly.
- `GatedFluidView` pairs a raw tank with the permissions a face currently allows, and the adapters
  check those per operation while snapshot and rollback speak to the raw tank. A pre-gated tank would
  have had its rollback refused by the same gate the mutation passed — an insert simulated against an
  input-only face would have stuck, creating fluid out of an aborted transaction. The suppliers are
  read per operation, so a side-config change takes effect without re-resolving the capability.
- `SideConfig.Builder#preset(Channel, SidePreset)` — a per-channel starting preset, for machines
  whose channels want different layouts (power and fluid in on every face while gas leaves on every
  face, which no single preset expresses). `resetToPreset` restores each channel to its own preset.

### Notes

- **Units.** NeoForge and Forge count millibuckets, as Core does, so nothing is converted there.
  Fabric counts droplets at 81 per mB; the adapter floors, and moves fluid in two phases (probe in a
  rolled-back transaction, then transfer exactly the whole-millibucket amount) so no sub-millibucket
  remainder is created or lost at the seam.
- Resources carrying data components are refused rather than silently stripped: a `NeroFluidStorage`
  holds a bare fluid.

[1.12.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.12.0

## [1.11.0] - 2026-08-08

Crash-safety and POPIA/GDPR hardening. No existing API signature, tag, id, capability or config
key changes.

### Added

**Erasure conformance harness** (`za.co.neroland.nerolandcore.data.ErasureConformance`)

- A reusable, mod-agnostic harness in the **main** source set, so any downstream mod can run it from
  its own test suite: `ErasureConformance.create().probe("mymod:rows", uuid -> …).verify(server, uuid)`.
  Erasure is the one contract that spans the whole ecosystem, and this makes it mechanically
  provable instead of assumed.
- A run asserts that every probe held data **before** the request and none **after** (a probe that
  never held data is a failure, not a vacuous pass); that an eraser which throws — `RuntimeException`
  or `Error` — does not stop the erasers registered after it; and that
  `CurrencyProvider.forgetPlayer` / `ReputationProvider.forgetPlayer` were actually reached rather
  than silently inheriting Core's default no-op body.
- Failures are actionable: `ErasureConformance.Report` names each subsystem that retained data and
  `verify(...)` throws an `AssertionError` carrying the summary. The report never carries the player
  UUID. No test dependency is added to Core's main source set.
- `SavedDataRecovery.backupNow(level, type, instance, name)` — forces an immediate last-known-good
  backup refresh, for use straight after erasing a player.
- `PlayerActivity.hasRecord(UUID)` — whether an activity record exists, for subject-access checks
  and conformance probes.
- `PlayerDataErasure.unregister(PlayerDataEraser)` and `registeredCount()`, both
  `@ApiStatus.Internal` — test teardown and diagnostics only.
- Core-side unit tests covering all six of Core's registered erasers, the failure-isolation
  guarantee, and the default-no-op provider case.

### Changed

- **All four of Core's `SavedData` stores now load through `SavedDataRecovery`** —
  `ProgressionState`, `MaterialMilestoneState`, `PlayerActivity` and `LinkAlerts`. A corrupt or
  unreadable `.dat` previously propagated out of `computeIfAbsent` on every access and hard-crashed
  the server tick loop repeatedly (the MC-NEROSPACE-H failure class); it now falls back to the
  last-known-good backup, then to a fresh store, and reports the failure as handled telemetry.
  `getDataStorage()` no longer appears anywhere in Core outside `SavedDataRecovery` itself.
- `SavedDataRecovery` gained the backup ladder and periodic last-known-good backup writing already
  proven in Nerospace (throttled, hash-compared, write-temp-then-atomic-rename), on top of the
  argument validation and null-return handling Core already had.
- Each store gained an `eraseFor(server, uuid)` entry point, and `CoreData` registers those instead
  of bare `forget(uuid)` calls: the recovery backup is a second copy of the same player-keyed rows,
  so an erasure request now refreshes it immediately rather than leaving the erased rows on disk
  until the next periodic pass.
- `CoreData`'s currency and reputation eraser registration is idempotent and split out, so a
  plain-JVM conformance run can guarantee those seams are wired without a live server.

### Documentation

- [`docs/COMPLIANCE.md`](docs/COMPLIANCE.md) — new "Known gap — team-scoped progression rows survive
  individual erasure" section: what survives, why a scoreboard team name is not inherently personal
  data, the residual risk of a single-member team named after its player, and the recommended
  mitigations (naming policy now, membership-aware purge plus a team-scope admin command in the next
  major). Also documents erasure reaching the recovery backups and the conformance harness.
- [`wiki/Privacy-and-Data.md`](wiki/Privacy-and-Data.md) — the same gap in admin-facing terms, plus
  the two stores that were missing from the "what Core stores" list.
- [`docs/USING-CORE.md`](docs/USING-CORE.md) — how a downstream mod runs the conformance harness and
  adopts `SavedDataRecovery`; [`docs/API-STABILITY.md`](docs/API-STABILITY.md) — both new surfaces
  added to the frozen-API list.

## [1.10.0] - 2026-08-04

Additive public-API release for off-Earth content: a shared "where is space?" tag vocabulary
and a cross-loader entity registration seam. **Every existing API signature, tag, id,
capability and config key is unchanged.**

### Added

**Space tags** (`za.co.neroland.nerolandcore.worldgen.SpaceTags`)

- The `neroland:space/*` vocabulary — biome tags `space/dark_biomes`, `space/moon_biomes`,
  `space/crystalline_biomes`, `space/asteroid_biomes` and the umbrella `space/planet_biomes`,
  plus the dimension-**type** tag `space/dimensions`. Core owns the ids; the mods that own the
  planets supply the members.
- Base membership shipped in `data/neroland/tags/worldgen/biome/space/` and
  `data/neroland/tags/dimension_type/space/`, with **every entry `"required": false`** —
  Nerospace's biomes themed from their own JSON plus `nerospace:gravity_*` membership, and
  best-effort Ad Astra entries on the usual tag-mediated, no-hard-dependency footing.
  `space/planet_biomes` includes the four themed tags by reference.
- Helpers `isSpace(ServerLevel)`, `biomeIn(Holder<Biome>, TagKey<Biome>)` and
  `biomeIn(LevelReader, BlockPos, TagKey<Biome>)`. **Empty tags are a supported state** —
  consumers must read an empty tag as "no such place here", never as an error.

**Entity registration seam** (`za.co.neroland.nerolandcore.entity.EntityRegistrationSupport`)

- Declare a mob's **default attributes** and **natural spawn placement** once from common code:
  `get(modId).registerAttributes(typeSupplier, builderSupplier)` and
  `registerSpawnPlacement(typeSupplier, placementType, heightmap, predicate)`. Both take
  suppliers so a `RegistrationProvider.RegistryEntry` can be passed straight in on the
  deferred-register loaders.
- Buffered in common and flushed by per-loader plumbing (a ServiceLoader seam,
  `EntityRegistrationSupport$Plumbing`): NeoForge `EntityAttributeCreationEvent` /
  `RegisterSpawnPlacementsEvent`, Forge `EntityAttributeCreationEvent` /
  `SpawnPlacementRegisterEvent`, Fabric `FabricDefaultAttributeRegistry` plus the vanilla
  `SpawnPlacements.register` applied immediately.
- Requires **no loader wiring downstream** — Core installs the flush listeners during its own
  bootstrap and the events reach every mod. `attach(loaderEventBus)` is offered for parity
  with `RegistrationProvider.attach(...)` and is idempotent; every buffered entry is applied at
  most once, and a failing entry is logged (mod id only) rather than aborting the batch.
- New docs page [`docs/SPACE-TAGS-AND-ENTITIES.md`](docs/SPACE-TAGS-AND-ENTITIES.md) and wiki
  page [`wiki/Space-Tags-and-Entities.md`](wiki/Space-Tags-and-Entities.md).

## [1.9.0] - 2026-07-17

Additive public-API release for **decor contracts** — the surfaces NeroDecor and the NeroLink
dashboard build against. All new surfaces are cosmetic-only and carry **no player data**;
**every existing API signature, tag, id, capability and config key is unchanged**. See
[`docs/DECOR-CONTRACTS.md`](docs/DECOR-CONTRACTS.md).

### Added

**Palette export** (`za.co.neroland.nerolandcore.palette`)

- `PaletteRegistry`, `Finish` and `CoreFinishes` plus the `neroland:` finish ids — the shared
  material/finish vocabulary a decor mod reads so its blocks match the ecosystem's look without
  hard-coding colours.

**Dashboard content contract** (`za.co.neroland.nerolandcore.link.display`)

- `DisplaySurface`, `DisplaySurfaces`, `DisplayAddress` and `DisplayPayload` — the seam through
  which a mod publishes content to an in-world display or dashboard panel. Sits alongside the
  1.4.0 link API and depends only on Core.

**Decor block tags** (`za.co.neroland.nerolandcore.decor.DecorTags`)

- The `neroland:decor/*` block-tag family, with empty base tag files shipped so downstream mods
  and datapacks can add members immediately. Tag ids are a frozen contract as usual.

**Second creative tab**

- `CoreCreativeTab.NEROLAND_DECOR` and `CoreCreativeTab.addDecor(...)`, backed by the
  `itemGroup.nerolandcore.decor` translation key, so decor content no longer crowds the main tab.

### Build & CI

- New `wiki.yml` workflow publishing the wiki from the in-repo `wiki/` folder.
- Publish workflow updates (release metadata).

## [1.8.0] - 2026-07-13

Additive public-API release for cross-mod material discovery.

### Added

- Typed per-material milestone definitions under
  `data/<namespace>/neroland_material_milestones/*.json`, with player/team/server scopes.
- Server-authoritative `MaterialMilestones` observation/query API, validated observation kinds,
  change events, client sync, direct player export, and shared `PlayerDataErasure` integration.
- Canonical `nerolandcore:material_discovered` definition for owner-mod, planet-visit,
  legitimate player-pickup, and administrator observations.
- Downstream registration attachment and configured-stack contributions to the shared Neroland
  creative tab, allowing component-backed variants without per-variant registry ids.

### Changed

- Formalised **NF (Nero Flux)** as the player-facing power name. Existing energy Java types,
  capability ids, persisted values, config keys, and FE conversion semantics are unchanged.

## [1.7.0] - 2026-07-11

Additive minor — a generic **threshold-crossing event system**, so two mods can react to each
other's scalar quantities without either importing the other. Purely additive; **every existing
API signature, tag, id, capability and config key is unchanged**.

> No `1.6.0` was released; the version went straight from `1.5.0` to `1.7.0`.

### Added

**Threshold events** (`za.co.neroland.nerolandcore.event.ThresholdEvents`)

- A mod that tracks a scalar quantity — Nerotech's regional pollution, a reactor's containment
  stress, a colony's food stock — publishes a `ThresholdCrossing` when the value passes a
  threshold, and any mod (the intended consumer is NeroEvents, reacting with dynamic world
  events) subscribes via `onCrossing(...)`. Both sides depend only on Core.
- `ThresholdCrossing` is a record of `channel` (the quantity, namespaced by the publisher, e.g.
  `nerotech:pollution`), `scope` (publisher-defined key for *where* it crossed), `value`,
  `threshold`, and `rising` (`true` crossing upward, `false` recovering back below).
- Unlike `GateEvents`, `fire(...)` is **public**: the publishers are downstream mods, not Core.
  Listeners run on the server thread, so publishers must fire from server-side code only.
- Exposed through the unified facade as `CoreEvents.onThreshold(...)`.
- **Privacy (POPIA/GDPR):** the `scope` key identifies a **place or system** (a region key, a
  dimension id, a machine class) and never a person — publishers must not encode player UUIDs
  or names into crossings.

### Fixed

- Side-config auto-eject rules corrected.

## [1.5.0] - 2026-07-10

Minor release — adds **item highlights**, a client-side quality-of-life feature: a subtle coloured
border inside inventory slots holding Nero ecosystem items (in the spirit of the classic *Item
Borders* mod, but ecosystem-aware and tag-driven). Purely additive; **every existing API signature,
tag, id, capability and config key is unchanged**.

### Added

**Item highlights** (`za.co.neroland.nerolandcore.client.ItemHighlights`)

- A coloured frame drawn just inside the 16×16 slot, beneath the item — concentric one-pixel rings
  (three by default) fading inwards like a soft glow, and fading towards the top of the slot to stay
  subtle. Rendered from Core's first mixin
  (`mixin/AbstractContainerScreenMixin`, hooked at the head of
  `AbstractContainerScreen.extractSlot`), so it appears in every container screen — vanilla and
  modded — on all three loaders.
- **Colour by category, not by mod**, resolved from four new Core-owned item tags
  (`data/neroland/tags/item/highlight/`; most specific wins):
  `neroland:highlight/machines` (amber), `neroland:highlight/tools` (violet),
  `neroland:highlight/upgrades` (green), `neroland:highlight/materials` (teal).
  Downstream Nero mods add their own items to the same tags (entries `"required": false`,
  `"replace": false`, matching the `neroland:meteor/grindable` precedent); datapacks can retune
  membership with no code.
- Core ships its own membership: all four materials in every form → `materials`; Battery, Fluid
  Tank, Gas Tank, Item Store, Trash Can and the creative source blocks → `machines`. `tools` and
  `upgrades` ship empty for downstream mods.
- **Config** (local-only, client-side, hot-reloadable): `itemHighlightsEnabled` (default `true`),
  `itemHighlightOpacity` (percent, default `65`) and `itemHighlightThickness` (pixels, 1-4,
  default `3`).
- New wiki page [`wiki/Item-Highlights.md`](wiki/Item-Highlights.md); tag and config docs updated.

## [1.4.0] - 2026-07-06

Minor release — introduces the **NeroLink integration surface** (`za.co.neroland.nerolandcore.link`),
the provider SPI the NeroLink Bridge and companion app are built on. The version is a **minor bump
only because a new integration surface enters the frozen-between-majors API**; **every existing API
signature, tag, id, capability and config key is unchanged** and no code is removed or altered — a
mod built against `1.3.x` continues to compile and run against `1.4.0`.

### Added

**NeroLink link API** (`za.co.neroland.nerolandcore.link`)

- The small, loader-neutral provider SPI a Nero mod uses to plug into NeroLink, and the one surface
  the (Core-only) NeroLink Bridge reads from. Core ships **only** the SPI, an event bus and an alert
  store — it registers **no** `core` module itself; the bridge provides `core`'s
  energy/storage/gates/alerts directly from Core's capabilities, so a Core-only server is fully
  functional.
- **Discovery** — `LinkModuleInfo` (module id, mod version, per-module `schemaVersion`, data sections,
  action ids). The bridge builds its discovery response and the app builds its UI from
  `NeroLinkRegistry.modules()`.
- **Read side** — `LinkSnapshotProvider` (`moduleId`, `schemaVersion`, `sections`,
  `snapshot(playerId, section, params)` → Gson `JsonObject`). Everything returned is already scoped
  to the player (own-data-only), so authorisation lives at the seam.
- **Write side** — `LinkActionHandler` (`moduleId`, `actionIds`, `execute(...)` on the server thread,
  `allowOffline(actionId)` defaulting to `false`) returning a `LinkActionResult` — ok + resulting
  state, or a stable `LinkActionResult.Error` code (`NOT_OWNER`, `GATE_LOCKED`, `VALIDATION`,
  `ACTION_DISABLED`, `PLAYER_OFFLINE_REQUIRED`, `INTERNAL`).
- **Live events** — `LinkEvent` (module, topic, nullable player for broadcasts, `JsonObject` payload,
  timestamp) published on a thread-safe `LinkEventBus`; the bridge turns these into WebSocket deltas
  and notifications.
- **Registry** — `NeroLinkRegistry`, the central static registry: register snapshot providers and
  action handlers (each with their `LinkModuleInfo`), look them up by module id, enumerate `modules()`
  for discovery, and reach the shared `LinkEventBus`. Thread-safe (`ConcurrentHashMap` / copy-on-write).
- **Alerts** — `LinkAlerts`, a persistent per-player alert store (`LinkAlert`: id, module, severity,
  text, timestamps, acked/snoozed) behind the `core/alerts` section: raise / list / ack / snooze /
  dismiss. Persisted as vanilla `SavedData` on the overworld using the same `SavedDataType` + Codec
  pattern as `ProgressionState` / `PlayerActivity`, so a Core-only server persists alerts with no
  bridge-side storage.
- **Privacy (POPIA/GDPR)** — `LinkAlerts` is registered with the shared `data.PlayerDataErasure`
  hook, so one erasure request purges a player's alerts alongside every other mod's data. Alert rows
  are keyed only by the owning player's UUID and hold non-personal gameplay metadata; snapshots and
  events are player-scoped by contract; nothing here logs player identity at info.

[1.4.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.4.0

## [1.3.2] - 2026-07-06

Additive patch — cross-mod energy interop and battery quality-of-life. No API removals or
signature changes; the `EnergyLookup` contract is unchanged (the fallback widens what it finds).

### Added

**Batteries push power into adjacent blocks**

- The **Battery** and **Creative Battery** now push stored energy directly into adjacent
  receivers every server tick — machines, pipes, and third-party Forge-Energy blocks — so no
  cable is needed between a battery and its consumer. Per-face rate is the Battery's existing
  10,000 NE/t I/O bound.
- A Battery never pushes into another Battery (two half-full batteries would slosh energy back
  and forth forever). The Creative Battery pushes into everything, Batteries included, so
  creative grid testing needs no cables at all.

**Dust smelting recipes**

- The material dusts now have a use in Core itself: **Nero Alloy Dust** and **Starsteel Dust**
  smelt or blast into their ingots, and **Void Crystal Dust** smelts or blasts into the
  **Void Crystal** gem — six furnace/blast-furnace recipes with tuned XP and cook times.

### Changed

**Standard Forge-Energy fallback in the energy lookup (NeoForge + Forge)**

- `EnergyLookup.find(...)` now falls back to the loader's standard energy capability
  (NeoForge `Capabilities.Energy.BLOCK`, Forge `ForgeCapabilities.ENERGY`) when a block
  exposes no Nero energy, adapting FE↔NE with the config-driven `EnergyConversions` ratio.
  Universal Pipes, batteries, and side-config auto-eject therefore treat third-party FE
  cables and machines (e.g. **Energized Power**) as first-class energy neighbours.
- On NeoForge the **Creative Battery** is additionally exposed on the standard energy
  capability as an infinite FE source, so third-party cables connect to and draw from it
  directly. (Exposing the regular Battery on the standard capability — letting external FE
  networks *pull* from it — is a documented follow-up; it already *pushes* into them.)
- The **Fabric** lookup remains Nero-only until the Team Reborn Energy API ports to 26.x.

### Build & CI

- New auto-assign workflow for newly opened issues and PRs; `/forge/versions` is now ignored.

[1.3.2]: https://github.com/Neroland/neroland-core/releases/tag/v1.3.2

## [1.3.1] - 2026-07-04

Maintenance patch — no API or content changes.

### Changed

- Bumped loader/API dependency pins within the current Minecraft line.
- Publish workflow updates (release metadata).

[1.3.1]: https://github.com/Neroland/neroland-core/releases/tag/v1.3.1

## [1.3.0] - 2026-06-29

Additive minor — new APIs and content only; no removals. Every existing API signature,
tag, id, and capability is unchanged (frozen-between-majors policy, see
[`docs/API-STABILITY.md`](docs/API-STABILITY.md)).

### Added

**Universal machine side configuration** (`za.co.neroland.nerolandcore.sideconfig`)

- A Mekanism-style, per-face routing system every machine inherits — by extending the base
  `AbstractMachineBlockEntity`, or by composing a `SideConfigComponent` (so a mod with its own
  machine hierarchy adopts it without re-parenting). See
  [`docs/SIDE-CONFIG.md`](docs/SIDE-CONFIG.md).
- **Model:** `Channel` (`ITEM`/`FLUID`/`GAS`/`ENERGY`), `SideMode`
  (`DISABLED`/`INPUT`/`OUTPUT`/`IO`/`PUSH`), `RelativeFace` (relative to facing, resolved each
  query via `FaceResolver`), `SlotGroup`, `SidePreset`
  (`GENERATOR`/`PROCESSOR`/`STORAGE`/`ALL_INPUT`/`ALL_DISABLED`), and a `SideConfig.builder()`
  author API (declare channels, bind slot groups, set a preset, `allow(...)` to forbid modes).
- **Capability gating:** Core exposes a `(face, channel)` capability only when the resolved
  mode permits it — `INPUT` insert-only, `OUTPUT` extract-only, `IO` full, `DISABLED` none —
  wired to the item / `NeroFluidStorage` / `NeroGasStorage` / energy seams, with neighbour
  update + capability invalidation on every change.
- **Auto-eject / auto-input:** optional per-channel toggles, off by default, bounded by the new
  server-authoritative `sideConfigAutoTransferRate` config value.
- **Persistence & sync:** compact per-channel packed-int NBT (survives unload + dimension
  travel); server-authoritative `SideConfigIntentPayload` / `SideConfigSyncPayload` — clients
  send intents, never mutate routing directly.
- **UI:** a reusable `SideConfigWidget` — flattened cube/net, click-to-cycle, colour-coded
  modes, per-channel sub-tabs, auto-eject/auto-input toggles, copy/paste, reset-to-preset.
- **Configurator API:** `sideconfig.Configurator` (cycle / read / snapshot / apply) for an
  in-world wrench item shipped by a content mod (Nerotech).
- **Privacy:** side config is block/world data keyed by position — no player identity, not
  routed through `PlayerDataErasure`, never logged at info, no telemetry (POPIA/GDPR).

[1.3.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.3.0

## [1.2.0] - 2026-06-29

Additive minor — introduces the **Meteor Material Registry**, the datapack-driven pool the
meteor grinder rolls against. New APIs and content only; no removals. Every existing API
signature, tag, id, and capability is unchanged. See
[`docs/METEOR-MATERIAL-REGISTRY.md`](docs/METEOR-MATERIAL-REGISTRY.md).

### Added

**Meteor Material Registry** (`za.co.neroland.nerolandcore.meteor`)

- `MeteorMaterialRegistry` — the central registry of grindable meteor materials, plus the
  `MeteorMaterialEntry` model, the `MeteorTier` rarity scale (common / uncommon / rare),
  `MeteorPlanets` for planet binding, and `MeteorResolution`, the weighted resolution
  algorithm that picks an output for a finished grind.
- **Datapack format** `data/<namespace>/meteor_materials/*.json`, so a pack or a downstream mod
  contributes materials with no code. Core ships four entries of its own: `nero_alloy`,
  `starsteel`, `void_crystal` and `plasma_glass`.
- **Tags** — `MeteorMaterialTags` and the `neroland:meteor/grindable` item tag naming what the
  grinder will accept as input.
- **Annotation SPI** — `@GrindableMaterial` plus the `MeteorAnnotationScanner` seam, with a
  per-loader scanner on Fabric, Forge and NeoForge, so a mod can declare grindables in code
  instead of JSON. Malformed declarations are logged and skipped rather than failing the load.
- **Config** (server-authoritative, hot-reloadable; read live on every roll) — the base tier
  weights `meteorTierBaseWeightCommon` (60), `meteorTierBaseWeightUncommon` (25) and
  `meteorTierBaseWeightRare` (12), the `meteorPlanetBias` multiplier applied when grinding
  inside a material's bound planet dimension (2.0), and `meteorExoticChance`, the per-grind
  probability that the separate exotic bonus pool also fires (0.08).
- **Commands** — `/neroland meteor list` and `/neroland meteor reload`.

### Build & CI

- Core is now published to **GitHub Packages**, which is how every downstream mod resolves it
  at build time.
- New [`USING-CORE.md`](USING-CORE.md) — the downstream integration guide.

## [1.1.0] - 2026-06-29

Additive minor — new APIs and content only; no removals. Every existing API signature,
tag, id, and capability is unchanged.

### Added

**Storage blocks (moved in from Nerospace)**

- **Battery**, **Fluid Tank**, **Gas Tank**, **Item Store**, and the **Trash Can** — passive
  storage endpoints, plus a **Creative** variant of the first four (`nerolandcore:creative_*`).
  These are Core's first block-entities. New ids: `nerolandcore:battery`,
  `nerolandcore:fluid_tank`, `nerolandcore:gas_tank`, `nerolandcore:item_store`,
  `nerolandcore:trash_can`.
- The **Trash Can** is a bottomless void sink: pipe or hopper items, fluid, or gas into it
  and they are discarded (input-only, no extraction). It opens a vanilla chest-style GUI with
  a single drop slot that voids on the next insert, and brought Core's **first menu type plus
  the client screen infrastructure** (a `MenuType` registration seam and a per-loader client
  screen registration hook).
- All are pickaxe / iron-tier mineable, drop themselves, and ship crafting recipes whose
  ingredients reference the existing `#c:` material tags (the Trash Can is cactus + iron
  ingots).
- Behaviour is unchanged from Nerospace except, because Core ships no specific fluids or
  gases, two generic defaults: the **Creative Fluid Tank** now starts **empty** (right-click
  a filled bucket to set its endless fluid) and the **Creative Gas Tank** now **learns its
  gas from the first gas piped into it**.

**Generic fluid & gas storage APIs**

- **Fluid** — `NeroFluidStorage` (contract) + `FluidBuffer` (bounded impl) + the cross-mod
  `nerolandcore:fluid` capability.
- **Gas** — `NeroGasStorage` (contract) + `GasBuffer` (bounded impl) + `NeroGases` (helper;
  gases identified by an `Identifier`) + the cross-mod `nerolandcore:gas` capability.
- Both mirror the existing energy seam (`NeroEnergyStorage` / `nerolandcore:energy`):
  downstream mods register their own block-entities against `nerolandcore:fluid` /
  `nerolandcore:gas` exactly as they do against `nerolandcore:energy`.

[1.1.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.1.0

## [1.0.1] - 2026-06-28

Maintenance patch — documentation and build plumbing only. No API, content or data-contract
changes.

### Added

- The V1 wiki, and refreshed project docs.

### Build & CI

- Maven-local publishing enabled across all three loaders, so a downstream mod can build
  against an unreleased Core.

## [1.0.0] - 2026-06-28

**First release.** Core's public API opens here and is frozen until `2.0` — see
[`docs/API-STABILITY.md`](docs/API-STABILITY.md). Every mod in the Neroland ecosystem hard-depends
on this and consumes its shared APIs.

### Added

**Platform & registration seams**

- `RegistrationProvider`, `Services`, `IPlatformHelper` and `NetworkPlatform` — the multiloader
  seams that let common code register content and send packets once and run on NeoForge, Forge
  and Fabric alike. Plus the Gradle MCP tooling the whole ecosystem builds with.

**Materials, tags & datapacks**

- The four Core materials and their forms — **Nero Alloy** and **Starsteel** (ingot, nugget,
  dust, plate, block), **Void Crystal** (gem, shard, dust, block) and **Plasma Glass** (item,
  block, pane) — the shared Neroland creative tab, and the `c:` + `neroland:` tag set that is
  the sole integration path to third-party mods. Tag ids are a frozen contract; see
  `docs/TAGS-AND-DATAPACKS.md`.

**Config framework**

- `ConfigManager`, `ConfigSchema`, `ConfigValue` and the `CoreConfig` keys — a typed,
  validated, hot-reloadable config with server-authoritative values synced to clients, plus the
  `/neroland` command framework.

**Progression gates**

- `ProgressionGates`, the `CoreGates` arc ids (`industrial_power`, `reached_orbit`,
  `first_colony`, `deep_space`), `GateScope` (server / team / player), `GateEvents`,
  `ClientGates`, the `neroland_gates` datapack format and the `ProgressionState` store — the
  shared "has the server unlocked this yet?" vocabulary every mod gates content behind.

**Economy & reputation APIs**

- `CurrencyApi`, `Currency`, `CurrencyProvider`, `CurrencyEvents`; `ReputationApi`,
  `ReputationProvider`, `ReputationEvents`. **Core defines these but stores nothing** —
  NeroEconomy and NeroFactions supply the providers; Core ships in-memory defaults so a
  Core-only server still works.

**Machines, energy & upgrades**

- `NeroEnergyStorage`, `EnergyBuffer`, `EnergyConversions` (NE↔FE), `EnergyLookup` and the
  per-loader energy capability objects, `AbstractMachineBlockEntity`, and the upgrade framework
  (`UpgradeType`, `UpgradeContainer`, `UpgradeModifiers`).

**Events facade**

- `CoreEvents`, the unified event-bus facade over Core's individual event surfaces.

**Data & compliance (POPIA/GDPR)**

- `PlayerDataErasure` and `PlayerDataEraser` — the shared per-player erasure hook every
  Core-storing system and downstream mod registers with, so one request purges a player across
  the whole ecosystem. `PlayerActivity` backs the `dataRetentionDays` inactivity sweep. Erasure
  never logs player identity.

**Telemetry**

- Opt-out Sentry error reporting (EU-hosted, `sendDefaultPii` disabled, scrubbed, capped and
  de-duplicated), disabled with `telemetryEnabled=false`. Full disclosure in
  [`PRIVACY.md`](PRIVACY.md). Logo and store assets shipped alongside.

### Notes

- Implementation types are annotated `@ApiStatus.Internal` — that annotation, not a package
  split, is the enforced api/impl boundary.

[1.0.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.0.0
[1.0.1]: https://github.com/Neroland/neroland-core/releases/tag/v1.0.1
[1.2.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.2.0
[1.5.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.5.0
[1.7.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.7.0
[1.8.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.8.0
[1.9.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.9.0
[1.10.0]: https://github.com/Neroland/neroland-core/releases/tag/v1.10.0
