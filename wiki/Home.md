# Neroland Core Wiki

Player- and contributor-facing documentation for **Neroland Core**, the foundation
library of the Neroland ecosystem.

> **Status:** V1 foundation complete — version `1.3.0`. Core is a **library, not a content mod**:
> it ships materials, tags, and a stack of APIs that other Neroland mods (Nerospace, Nerotech,
> NeroPower, NeroEconomy, NeroFactions, NeroQuests, NeroEvents) build on. On its own it adds a few
> crafting materials, a creative tab, and a set of passive storage blocks (Battery, Fluid Tank, Gas
> Tank, Item Store, Trash Can); the gameplay — machines, generators, planets — lives in the mods that depend on it.

Built for **Minecraft 26.1.2 and 26.2** on **NeoForge, Forge, and Fabric**.

## Start here

- [Getting Started](Getting-Started.md) — what Core is, who it's for, and how to install it.
- [Commands](Commands.md) — every `/neroland …` command in one place.
- [FAQ](FAQ.md) — quick answers.

## Content & systems

- [Materials](Materials.md) — Nero Alloy, Starsteel, Void Crystal, Ferronickel, Iridium, Plasma Glass and their forms.
- [Living Wood and Heartsap](Living-Wood-and-Heartsap.md) — glowing planks and the sap of living trees (1.41.0).
- [Recipes](Recipes.md) — the compaction recipes Core ships.
- [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md) — the Nero Flux + machine framework.
- [Energy with Other Mods](Energy-with-Other-Mods.md) — Nero power and other mods' cables and machines, both ways.
- [Side Configuration](Side-Config.md) — the per-face input/output/power/disabled control every machine shares.
- [Configurator](Configurator.md) — the one wrench every Nero mod's machines answer to (1.33.0).
- [Upgrade Modules](Upgrade-Modules.md) — the Speed, Efficiency, Range and Capacity Modules every machine accepts (1.33.0).
- [Field Repair Kit](Field-Repair-Kit.md) — mends damaged Nero blocks out in the field (1.38.0).
- [Vein Mining](Vein-Mining.md) — hold a key to break a whole ore vein or tree, costing hunger, with levels (1.34.0).
- Storage blocks — passive endpoints Core ships: [Battery](Battery.md), [Fluid Tank](Fluid-Tank.md),
  [Gas Tank](Gas-Tank.md), [Item Store](Item-Store.md), [Trash Can](Trash-Can.md), and the [Creative Source Blocks](Creative-Source-Blocks.md).
- [Ores](Ores.md) — every Nero ore and its raw material, owned by Core since 1.25.0.
- [Ore Reclaimer](Ore-Reclaimer.md) — turns ores from a missing mod into vanilla materials (1.25.0).
- [Progression Gates](Progression-Gates.md) — the shared milestone system.
- [Meteor Material Registry](Meteor-Material-Registry.md) — the shared list of grindable random-output materials.
- [Economy & Reputation](Economy-and-Reputation.md) — currency and faction-standing contracts.
- [Item Highlights](Item-Highlights.md) — the coloured slot borders that mark Nero items in inventories.
- [HUD Notifications](HUD-Notifications.md) — the one stack where every Nero mod's on-screen notifications appear.
- [Breathable Air](Breathable-Air.md) — how the Nero mods agree where you can breathe, and how colony oxygen keeps you alive (1.36.0).
- [Radiation](Radiation.md) — how the Nero mods agree which places are radioactive (1.38.0).
- [Freight](Freight.md) — how the Nero mods carry goods for each other (1.39.0).
- [Building Plans](Building-Plans.md) — the codes players use to share rooms and buildings (1.42.0).
- [Deeds](Deeds.md) — how the Nero mods tell each other what a player did (1.42.0).
- [Holograms and Tethers](Holograms-and-Tethers.md) — the shared drawing and line rules behind hologram tables and tether lines (1.38.0).
- [Configuration](Configuration.md) — the config file and reload command.
- [Pack Server](Pack-Server.md) — how a modpack puts its own server in the Multiplayer list and in the Discord status (1.42.0).
- [Weather, Parties & Incapacity](Weather-Parties-and-Incapacity.md) — three small questions any mod can ask Core (1.46.0).
- [Tags & Datapacks](Tags-and-Datapacks.md) — `c:`/`neroland:` tags and pack retuning.
- [Decor Contracts](Decor-Contracts.md) — palette export, dashboard surfaces, and `neroland:decor/*` tags.
- [Space Tags & Entity Registration](Space-Tags-and-Entities.md) — the `neroland:space/*` biome
  vocabulary and the cross-loader mob-registration seam.
- [Map Layers](Map-Layers.md) — the API mods use to put their things on a map (1.19.0).
- [Trophies](Trophies.md) — data-driven trophy definitions and the award API (1.20.0).
- [Nero Mods Demo](Nero-Mods-Demo.md) — a ready-made creative showroom of your installed Nero mods (1.20.0).
- [Create Compatibility](Create-Compatibility.md) — optional crushing, milling and pressing recipes that load only with Create.
- [Privacy & Data](Privacy-and-Data.md) — POPIA/GDPR, erasure, and retention.

## For developers

- [For Developers](For-Developers.md) — how to depend on Core and use each system.
- Deeper API docs live in [`../docs/`](../docs/USING-CORE.md).

## See also

- [Build & contributor context](../AGENTS.md)
