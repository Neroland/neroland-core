# Consuming Neroland Core

Every Nero mod hard-depends on **Neroland Core** and resolves it as a normal Maven
artifact, one per loader × Minecraft version:

```
za.co.neroland.nerolandcore:nerolandcore-<loader>-<mc>:<version>
# e.g. za.co.neroland.nerolandcore:nerolandcore-fabric-26.1.2:1.2.0
```

The version a mod wants is set once in its `gradle.properties` (`nerolandcore_version=…`)
and used by all six of its loader cells.

## Where Core comes from

Core is published to two places:

- **Maven Local (`~/.m2`)** — for local development, via `./gradlew publishToMavenLocal`
  in the Core repo. Listed first in each consumer's `repositories {}`, so a locally built
  Core always wins on a dev machine.
- **GitHub Packages** — `https://maven.pkg.github.com/Neroland/neroland-core`. This is the
  remote that CI runners and fresh clones (which have an empty `~/.m2`) resolve from. Core's
  `publish.yml` pushes the six per-loader artifacts here whenever a new `mod_version` is
  released — a publish step in the `build` job, reusing the jars that job just built (no second
  build). CurseForge / GitHub Releases carry the player-facing
  jars only — they are **not** Gradle-consumable, which is why GitHub Packages exists.

> Before this was wired up, Core had no remote Maven at all. Consumer CI checked Core out and
> ran `publishToMavenLocal` against a hard-coded `ref:` — which silently drifted from
> `nerolandcore_version` and broke every dependent build with
> `Could not find …:nerolandcore-fabric-…`. That checkout step has been removed everywhere.

## Authentication

Gradle reads credentials for the GitHub Packages repo from, in order:

1. Gradle properties `gpr.user` / `gpr.key` (put these in `~/.gradle/gradle.properties`), else
2. environment variables `GITHUB_ACTOR` / `GITHUB_TOKEN`.

Credentials are evaluated lazily, so a local build that resolves Core from Maven Local never
needs a token. You only need one when actually fetching Core from GitHub Packages.

### Local developers

Easiest: build Core once and forget the token —

```
cd ../neroland-core
./gradlew publishToMavenLocal
```

Or, to pull Core from GitHub Packages without building it, add to `~/.gradle/gradle.properties`:

```
gpr.user=<your-github-username>
gpr.key=<a personal access token with read:packages>
```

### CI

Each consumer's `publish.yml` grants `packages: read` and passes
`GITHUB_ACTOR` / `GITHUB_TOKEN` to Gradle. For the automatic `GITHUB_TOKEN` to read a package
that lives in **another** repo of the org, the package must be reachable from the consumer
repo. Pick one:

- **Recommended:** set each Core package's visibility to **Internal** (GitHub → the
  `neroland-core` packages → Package settings → Change visibility → Internal). All org repos
  can then read it with their own `GITHUB_TOKEN`, no extra secret.
- **Or:** create an organisation secret (e.g. `PACKAGES_READ_TOKEN`) holding a PAT with
  `read:packages`, and swap it in for `GITHUB_TOKEN` in the consumer build steps.

## Required one-time setup

1. **Publish-side token.** Core's `build` job publishes with the workflow's own `GITHUB_TOKEN`
   (`packages: write`) — no secret to create.
2. **Read access** for consumers — choose Internal visibility or the org PAT secret above.
3. **Backfill the versions consumers already pin.** The `maven` job only runs for a *new*
   `mod_version` (one whose `v<version>` tag does not exist yet). Versions that were tagged
   before GitHub Packages existed are not there yet, so publish them once from their tags:

   ```
   cd neroland-core
   git checkout v1.2.0          # the version nerospace pins
   ./gradlew \
     :fabric:26.1.2:publish :fabric:26.2:publish \
     :neoforge:26.1.2:publish :neoforge:26.2:publish \
     :forge:26.1.2:publish :forge:26.2:publish \
     -Pgpr.user=<user> -Pgpr.key=<token-with-write:packages>
   ```

   Repeat for any other pinned version (currently **nerotech pins `1.0.1`**). Alternatively,
   bump the lagging consumer's `nerolandcore_version` to a version that is already published.

## Keep versions aligned

A consumer's `nerolandcore_version` must name a Core version that exists in GitHub Packages
(or Maven Local for local builds). If you bump Core, either publish that version and point the
consumer at it, or leave the consumer on the older pinned version (Core accepts the 1.0–2.0
range at runtime; the build-time pin just has to resolve).

### Minimum versions for the newer APIs

Core's API is additive within 1.x, so a consumer must pin at least the version that introduced
the API it calls (and floor its manifest `versionRange` at the same number — a `[1.0,2.0)`
floor loads happily against a Core that is too old and then fails at runtime):

| API | Since |
| --- | ----- |
| Palette export, dashboard surfaces, `neroland:decor/*` tags | `1.9.0` |
| `SpaceTags` (`neroland:space/*`) and `EntityRegistrationSupport` | `1.10.0` |
| Map layer API (`za.co.neroland.nerolandcore.map`) | `1.19.0` |
| Trophy API (`za.co.neroland.nerolandcore.trophy`) | `1.20.0` |
| Demo worlds API (`za.co.neroland.nerolandcore.demo`) | `1.20.0` |
| Nero ores (`ore.CoreOres`, `ore.OreBehaviours`), Ore Reclaimer, `registry.LegacyIds` | `1.25.0` |
| Titan ore (`CoreOres.CLATHRATE_ORE`, `CoreOres.METHANE_CLATHRATE`) | `1.26.0` |
| Map lines, fields, ranges, height bands, system chart, marker cards, located alerts | `1.27.0` |
| HUD notification stack (`za.co.neroland.nerolandcore.client.notify`) | `1.28.0` |
| Configurator and upgrade modules (`sideconfig.ConfiguratorItem`, `ConfiguratorTool.Tunable`, `upgrade.UpgradeModules`) | `1.33.0` |
| Vein mining (`veinmine`, tag `nerolandcore:vein_mineable`) | `1.34.0` |
| Upgrade slot hints (`upgrade.HintedSlot`, `upgrade.UpgradeHints`, `client.UpgradeSlotTooltip`) | `1.35.0` |
| Breathable air (`oxygen.BreathableAir`), `gas.NeroGases.OXYGEN`, renamed legacy ids | `1.36.0` |
| Ferronickel, Iridium, Volatile Ice, Field Repair Kit (`repair.FieldRepairable`), tethers (`tether.TetherRules`), holograms (`client.mesh`, `client.hologram`), `radiation.Radiation` | `1.38.0` |
| Freight (`za.co.neroland.nerolandcore.freight`), entity type tag `neroland:raiders` (`entity.EntityTags`) | `1.39.0` |
| Heartsap and living wood, tags `neroland:heartsap`, `neroland:living_wood`, `neroland:living_logs` (`wood.LivingWoodTags`) | `1.41.0` |
| Building plans (`za.co.neroland.nerolandcore.plan`), block tag `nerolandcore:never_in_plans` | `1.42.0` |
| Deeds (`za.co.neroland.nerolandcore.deed`) | `1.42.0` |
| Businesses (`economy.Businesses`, `economy.Business`, `economy.BusinessProvider`) | `1.42.0` |
| Weather (`weather.Weathers`), parties (`party.Parties`), incapacity (`player.Incapacity`) | `1.46.0` |

## Map layers

Since **1.19.0** any Nero mod can put its things on a map (NeroMaps, the companion app) by depending only
on Core. Pin `nerolandcore_version=1.19.0` or later. Core renders nothing, stores nothing and never calls
your provider itself; the map mod calls it through `MapLayerRegistry.query`.

**1. Declare layers and implement the provider** (common code, in a `map` package of your mod):

```java
public final class MyMapLayers implements MapLayerProvider {
    static final Identifier BASES = Identifier.fromNamespaceAndPath("mymod", "bases");
    static final Identifier PADS = Identifier.fromNamespaceAndPath("mymod", "pads_nearby");

    @Override public String modId() { return "mymod"; }

    @Override public List<MapLayerInfo> layers() {
        return List.of(
                MapLayerInfo.of(BASES, "map.layer.mymod.bases",
                        Identifier.fromNamespaceAndPath("mymod", "base"), MapScope.OWNER),
                MapLayerInfo.proximityBuilt(PADS, "map.layer.mymod.pads_nearby",
                        Identifier.fromNamespaceAndPath("mymod", "pad")));   // 64 blocks, minimap off
    }

    @Override public void query(MapViewer viewer, ResourceKey<Level> dim, MapBounds bounds, MapLayerSink sink) {
        for (Base b : store().basesOwnedBy(viewer.id(), dim)) {            // owner-scoped: the whole rule
            if (sink.isFull(BASES)) break;
            sink.marker(MapMarker.builder("base." + b.number(), BASES, dim, b.pos())
                    .label(MapLabel.literal(b.name())).build());          // the viewer's own base name
        }
        for (Pad p : store().unownedPads(dim)) {                         // no owner field at all
            if (viewer.within(dim, p.x(), p.z(), MapLayerInfo.BUILT_PROXIMITY)) {
                sink.marker(MapMarker.builder("pad." + p.number(), PADS, dim, p.pos()).build());
            }
        }
    }
}
```

**2. Register it once** during common init: `MapLayerRegistry.register(new MyMapLayers());`

**3. Fire a hint when something changes** (not for things that merely move):
`MapEvents.fire(BASES, dim, MapBounds.around(pos, 16));`, or `MapEvents.fireFor(playerId, ...)` when
only one player's view changed (for example they were removed from a member list).

**4. Prove the scoping** from your test suite with the fixture that ships in Core's main source set:

```java
MapLayerConformance.create(new MyMapLayers())
        .viewers(MapViewer.forTest(owner, null, overworld, new BlockPos(0, 64, 0)),
                 MapViewer.forTest(stranger, null, overworld, new BlockPos(4, 64, 0)))
        .dimensions(overworld, someDimensionYouKnowNothingAbout)
        .bounds(MapBounds.around(0, 0, 512))
        .farBounds(MapBounds.around(20_000, 20_000, 256))
        .forbiddenText("ThirdPlayerName").forbiddenIds(thirdPlayer)   // seed a third player's base
        .expectEntitledSees(MyMapLayers.BASES, 1)
        .expectEntitledSees(MyMapLayers.PADS, 1)
        .verify();
```

**The rule** (it is on `MapLayerProvider`'s javadoc and the fixture enforces it): return only what *that
viewer* may see. Owner UUID or member list where you record one, and that is the whole rule. Proximity
(`viewer.within`, from the viewer's own server-side position, never from `bounds`) only for things with
no owner at all. World features only once that viewer has discovered them. One `MapScope` per layer:
split a layer that would mix owned and unowned things. Never a server-wide roster, never
`getNearestPlayer`, and no other player's name, UUID or online state in any id, label, detail or
colour. Read in-memory state only: never load a chunk or touch disk in `query`.

**Limits.** At most 16 layers per provider; per query each layer holds at most `maxPerQuery` items
(default 128, hard cap 512) and 8 192 chunks / 2 048 polygon vertices across its areas; areas span at
most 16 384 blocks per axis. Programmer errors (bad ids, keys, vertex or chunk counts) throw
`IllegalArgumentException`; data-derived values (label length, extra details, circle radius) clamp.

### More than markers and areas (1.27.0)

Pin `nerolandcore_version=1.27.0` or later for any of these. Every one is additive and optional: the new
`MapLayerProvider` methods default to nothing, a consumer reaches each through `MapLayerRegistry` (guarded
like `query`), and the scoping rule above still applies.

- **Lines** (`MapLine`): a polyline of 2 to 64 points with a `directed` flag and a `MapFlow`
  (`FLOWING`, `IDLE`, `STALLED`), for ducts, power lines and routes. Offer them with `sink.line(..)`; they
  share the layer's id space and `maxPerQuery` with markers and areas, must intersect the bounds, and a layer
  holds at most 2 048 line points per query. `MapQueryResult.lines()` returns them.
- **Fields** (`MapFieldInfo`, from `fields()`, at most 8): a value per chunk for a heat map (pollution,
  radiation, ore richness, terraform stage) with a range, a unit key and a colour ramp. `queryField` writes
  into a `MapFieldSink` (at most 4 096 chunks; NaN, out-of-bounds and duplicate chunks are refused, values
  are clamped). A field describes the world: every viewer gets the same values, nothing traceable to one
  player's presence or activity, in-memory state only. An instrument fires
  `MapEvents.fireMeasured(player, field, dim, chunkX, chunkZ, radius)` when its holder takes a reading;
  Core stores nothing, and a map honours `measuredOnly` with it.
- **Ranges** (`MapRange`, from `ranges(viewer)`, at most 4): how far the viewer can still travel on oxygen,
  battery or fuel, in their current dimension, with up to 8 safe points they are already entitled to see.
  `reachBlocks` is the total remaining distance, so a there-and-back ring is drawn at half. Nothing for an
  offline viewer.
- **Height bands**: every `MapArea` shape has `withHeight(minY, maxY)`, so a map can show one floor.
- **System chart** (`MapBody`, `MapBodyLink`, `MapSystem`, from `system(viewer)`): worlds as bodies with
  parents, orbits and sizes, plus links between them. Public world bodies may be listed for everyone;
  `visited`, stations and links follow the scoping rule.
- **Marker cards** (`MapCard`, `MapMarker.Builder.card(..)`): point a marker at a link module section, with up
  to 4 parameters and 4 action ids. The consumer asks `NeroLinkRegistry` as the viewer, so a card adds no data
  path, and every action still runs the handler's own checks.
- **Located alerts** (`MapAlert`, `MapAlerts.raise(player, alert)` / `clear(..)`): a transient pin with a
  severity and a time to live of 5 to 600 seconds, raised only to the owner or a member of the thing, at the
  thing's position. Core stores and logs nothing; with no listener a raise does nothing.

```java
sink.line(MapLine.builder("duct.7", DUCTS, dim)
        .point(10, 10).point(40, 10).point(40, 60)
        .directed(true).flow(MapFlow.FLOWING).build());
```

```java
static final MapFieldInfo SMOG = MapFieldInfo.of(Identifier.fromNamespaceAndPath("mymod", "smog"),
        "map.field.mymod.smog", 0f, 100f, MapFieldInfo.Ramp.TOXIC);

@Override public List<MapFieldInfo> fields() { return List.of(SMOG); }

@Override public void queryField(MapViewer viewer, Identifier field, ResourceKey<Level> dim, MapBounds bounds,
        MapFieldSink sink) {
    for (SmogCell c : store().cellsIn(dim, bounds)) {                  // loaded, in-memory state only
        if (sink.isFull()) break;
        sink.chunk(c.chunkX(), c.chunkZ(), c.level());
    }
}
```

`MapLayerConformance` runs lines through the same checks as markers and areas, checks that every field
gives every viewer the same values, that ranges stay in the viewer's namespace and dimension, and that a
stranger receives no station or link on the system chart.

**Icon ids.** Name an icon id; NeroMaps draws it from its shared atlas and falls back to
`neromaps:generic`, so your mod ships no map art. Ids the atlas carries for 0.1.0: `neromaps:generic`,
`neromaps:area`, `neromaps:star_chart`; `nerospace:station`, `nerospace:launch_pad`, `nerospace:rocket`,
`nerospace:terraform_region`; `nerotech:pollution`; `neropower:reactor`, `neropower:beam_link`,
`neropower:scorch_zone`; `nerologistics:drone_port`, `nerologistics:train_station`;
`nerocolonies:colony_border`, `nerocolonies:colony_building`, `nerocolonies:colony_storage`,
`nerocolonies:outpost`; `nerofactions:outpost` (with the badges `neromaps:badge_hostile`,
`neromaps:badge_neutral`, `neromaps:badge_friendly`); `neroeconomy:my_shop`;
`nerosecurity:installation`, `nerosecurity:field`; `neroevents:event`, `neroevents:storm`,
`neroevents:war_zone`; `neroruins:ruin`, `neroruins:vault_claimed`, `neroruins:expedition_target`;
`nerocreatures:my_creature`; `nerocompanion:companion`, `nerocompanion:companion_lost`,
`nerocompanion:home_bay`.

## Trophies

Since **1.20.0** trophies are a data-driven registry in Core (package
`za.co.neroland.nerolandcore.trophy`). Any mod or datapack defines trophies by shipping JSON; any mod
awards one by calling `TrophyApi.award` with only a Core dependency. Core **evaluates nothing and stores
nothing**: its default provider is a no-op, so without a trophy mod (NeroTrophies) every award returns
`false` and no trophy data exists. Pin `nerolandcore_version=1.20.0` or later.

### The JSON

Trophies live at `data/<ns>/neroland_trophies/<path>.json` (id `<ns>:<path>`), collections at
`data/<ns>/neroland_trophy_collections/<path>.json`. `<path>` may contain `/`.

```json
{
  "schema": 1,
  "icon": "nerospace:rocket_tier_1",
  "tier": "gold",
  "trigger": { "type": "advancement", "advancement": "nerospace:worlds/mars/arrive" },
  "hidden": false,
  "title": "trophy.mymod.mars.title",
  "description": "trophy.mymod.mars.desc",
  "requires_mod": "nerospace",
  "category": "nerospace",
  "order": 10,
  "reward": { "coins": 50 }
}
```

- Required: `icon` (item id), `tier` (`bronze` | `silver` | `gold` | `nero`).
- `trigger` is optional. Without one the trophy is earned only through `TrophyApi.award` (or as a
  collection's completion `trophy`).
- `title` / `description` are lang keys (`[a-z0-9_.-]{1,128}`); defaults `trophy.<ns>.<path>.title` /
  `.desc` with `/` turned into `.`.
- `requires_mod`: one mod id or a list of up to 8; if any is absent the file is skipped quietly.
- `category` defaults to the first `requires_mod`, else the namespace. `order` (default 0) sorts within it.
- `reward.coins` 0 to 10 000. `schema` defaults to 1; unknown keys of any shape are ignored.

Triggers (a flat object dispatched on `type`; target ids are never checked against registries):

```json
{ "type": "advancement", "advancement": "minecraft:story/enter_the_nether" }
{ "type": "nero_event", "event": "gate", "gate": "mymod:reactor_online" }
{ "type": "nero_event", "event": "material_milestone", "milestone": "nerolandcore:material_discovered", "material": "nerospace:mars_iron" }
{ "type": "nero_event", "event": "reputation", "faction": "nerofactions:traders", "at_least": 500 }
{ "type": "nero_event", "event": "currency", "currency": "nerolandcore:credits", "at_least": 10000 }
{ "type": "stat", "stat_type": "minecraft:killed", "stat": "nerocreatures:cinder_tyrant", "at_least": 1 }
{ "type": "item_obtained", "item": "minecraft:diamond", "count": 64 }
{ "type": "block_placed", "block": "nerodecor:hull_panel", "count": 500 }
{ "type": "dimension_visited", "dimension": "minecraft:the_end" }
```

`gate` and `material_milestone` award only for **player-scope** definitions. `"event": "threshold"` is
reserved and rejected. New trigger types may be added in a minor version: a consumer that switches over
`TrophyTrigger` must keep a `default` branch.

A collection:

```json
{ "schema": 1, "icon": "nerospace:mars_regolith", "trim": "orbital_plasma",
  "members": ["mymod:luna", "mymod:mars"], "trophy": "mymod:astronaut", "requires_mod": "nerospace" }
```

Load rules, in sorted id order: files over 16 KiB, beyond 8 192 per folder, 4 096 trophies, 512
collections or 256 members are rejected (`too_large` / `limit`); unreadable or invalid files are
rejected (`malformed`); an absent `requires_mod` or unregistered icon is skipped quietly. A collection
drops members skipped quietly, drops a `trophy` that did not load, is rejected for a member that never
had a loadable file (`unknown_member`) or an id shared with a trophy (`id_clash`), and is skipped when
fewer than two members remain. `TrophyDefinitions.report()` returns the counts and up to 64 issues
(file id + reason token). One summary log line per load; file content is never logged.

### Awarding a trophy from your mod

```java
// Server thread. False (and nothing happens) if no trophy mod is installed or the id is not loaded.
boolean newlyEarned = TrophyApi.award(serverPlayer, Identifier.fromNamespaceAndPath("mymod", "first_boss"));
```

Ship the definition as JSON in your own namespace (usually with no `trigger`) and call `award` where the
thing happens. `TrophyApi.definitions(server)` / `definition(server, id)` read the loaded data;
`has` / `earned` are for in-process logic only: never show one player's trophies to another player, a
link client or a log. `TrophyEvents.onAwarded(...)` (also `onRevoked`, `onCollectionCompleted`,
`onRecordErased`) lets you react; events carry a UUID in-process only, so never persist or log it.

### Becoming the trophy provider

One mod owns the store. It implements `TrophyProvider` (`award` returning true only when newly earned,
`has`, `earned`, optionally `revoke`) and registers it at init with `TrophyApi.setProvider(provider)`.
`TrophyApi` checks the id is a loaded definition, calls the provider and fires `Awarded` only on a new
award. The provider fires `TrophyEvents.fireCollectionCompleted` / `fireRecordErased` itself (both are
inert while no real provider is bound). Core registers no trophy eraser: the provider stores the
player data, so it must register its own `PlayerDataEraser` and cover the data in its privacy notice.
To notice a `/reload`, poll `TrophyApi.definitions(server).generation()`.

## HUD notifications

Since 1.28.0 Core draws one stack of on-screen notifications for every Nero mod, top left by default, so cards
from different mods stack instead of overlapping. Post to it from client code instead of adding a vanilla toast
or a corner card of your own:

```java
NeroNotifications.post(HudNotification.builder(MOD_ID)
        .title(Component.translatable("hud.mymod.unlocked"))
        .body(Component.translatable(thing.titleKey()))
        .icon(new ItemStack(MyItems.THING.get()))
        .accent(0xFF52D9F2)
        .duration(4000)
        .collapseKey("unlocked") // a burst folds into one "+N more" card
        .build());
```

- A card with its own look: `.painter(width, height, (graphics, font, ageMs, more) -> ...)`. The graphics are
  translated so the card's top-left is (0, 0); Core still places, slides and times the card.
- A steady panel in a corner (a needs list, a status strip): call
  `NeroNotifications.reserve(id, Corner.TOP_LEFT, () -> panelBottomY)` once, and return 0 while the panel is
  hidden. Cards then start below it.
- Play your own sound. Core draws nothing on a dedicated server, stores nothing and logs no card text.
- Players choose `hudNotificationsEnabled`, `hudNotificationsMaxVisible` and `hudNotificationsCorner` in
  `config/nerolandcore.properties`; a card posted while notifications are off is dropped.

## Ores

Since `1.25.0` every Nero ore and the raw material it drops is a Core block or item (`ore.CoreOres`,
`nerolandcore:` ids). Core generates none of them: the home mod keeps its worldgen and points it at the Core ids.
Reference the `CoreOres` entries or the `c:ores/*`, `c:raw_materials/*` and `c:gems/*` tags, never the old
`nerospace:`, `neroevents:` or `neropower:` ids. Those still load in old worlds (`registry.LegacyIds`), but new data
should not use them.

A home mod that needs extra ore behaviour registers it at init:

```java
OreBehaviours.register(CoreOres.HEMATITE_ORE.id(), new MyOreBehaviour()); // modifyDrops / afterPlayerBreak
```

An ore that is found in more than one rock has a `host` block state property since `1.40.0` (`ore.OreHost`, blocks of the
type `ore.HostedOreBlock`); it only changes how the block looks. Name the rock in every target of the ore feature:

```json
{"state": {"Name": "nerolandcore:nerosteel_ore", "Properties": {"host": "deepslate"}},
 "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:deepslate_ore_replaceables"}}
```

From Minecraft 26.3 the state is written `{"id": "nerolandcore:nerosteel_ore", "properties": {"host": "deepslate"}}`.
Without it the ore shows its first rock. Always compare the block, never the state, to find an ore.

Add an Ore Reclaimer conversion for a new ore with a datapack file in `data/<namespace>/neroland/ore_reclaiming/`
(see the wiki's *Ore Reclaimer* page).

## Vein mining

Since **1.34.0** Core vein mines ores and logs; each extra block costs the player food exhaustion (the hunger bar).

To make your ores vein mineable, add them to the block tag `nerolandcore:vein_mineable` (blocks in `c:ores` are
already in it). Blocks with a block entity are never vein mined.

## Configurator and upgrade modules

Since **1.33.0** Core ships the Configurator (`nerolandcore:configurator`) and the Speed, Efficiency, Range and
Capacity Modules (`nerolandcore:speed_module`, `efficiency_module`, `range_module`, `capacity_module`). Do not
register your own copies: old ids from the mods that did (`nerotech:`, `nerocolonies:`, `neroagriculture:`,
`nerospace:`, `nerologistics:`, `nerosecurity:`) load as the Core items through `registry.LegacyIds`.

Since **1.36.0** `LegacyIds` can also rename on the way in: Nerospace's `void_shard` loads as
`nerolandcore:void_crystal_shard`. Use Core's Void Crystal Shard rather than a shard of your own.

- Upgrade slots: `new UpgradeContainer(slots, UpgradeModules.CLASSIFIER, onChange)`. The classifier accepts Core's
  cards and any item in `neroland:upgrades/speed`, `efficiency`, `range` or `capacity`
  (`UpgradeModules.SPEED_TAG` and so on). To make another item a module, tag it.
- Machine blocks that open a GUI let the Configurator through: return `PASS` from the use handler while a
  `ConfiguratorTool` item is held.
- Block-specific wrench behaviour: implement `ConfiguratorTool.Target` on the block entity. Keep a pending link
  on the tool with `ConfiguratorItem.linkSource(stack)` / `setLinkSource(stack, link)`, read the player's channel
  with `ConfiguratorItem.selectedChannel(stack)`, answer with `ConfiguratorItem.tell(player, message)`.
- An extra setting copied and pasted with the side config (an overclock preset, say): implement
  `ConfiguratorTool.Tunable`.

See [`docs/SIDE-CONFIG.md`](docs/SIDE-CONFIG.md) and [`docs/MACHINES-POWER-UPGRADES.md`](docs/MACHINES-POWER-UPGRADES.md).

## Breathable air

Since **1.36.0** `oxygen.BreathableAir` is the shared answer to "can you breathe here?":

- A mod with airless worlds registers one `BreathableAirProvider` at init (Nerospace does). It answers
  `airless(level)`, `pressureAt(level, pos, ignoredNamespace)` on a 0 to 15 scale (6 and up is breathable), and
  accepts supplies.
- Any other mod asks `BreathableAir.airless(level)`, `pressureAt(level, pos)` or `breathable(level, pos)`. Pass your
  own mod id as `ignoredNamespace` to ask whether there is air that your machines did not put there.
- A machine that makes air calls `BreathableAir.supply(level, id, centre, radius, strength, ticks)` (radius at most
  64, strength 1 to 15, at most an hour) and refreshes it while it runs; `withdraw(level, id)` when it stops. Name the
  supply after the machine (`yourmod:generator/<packed pos>`), never after a player.
- Oxygen in tanks and pipes is the gas `NeroGases.OXYGEN` (`nerospace:oxygen`).

With no provider installed every dimension has air and supplies are ignored. Core stores nothing.

## Field Repair Kit

Since **1.38.0** a block or block entity that can be damaged implements `repair.FieldRepairable`:

```java
@Override
public Result fieldRepair(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
    if (health >= maxHealth) return Result.NOT_NEEDED;
    health = Math.min(maxHealth, health + 40);
    setChanged();
    return Result.REPAIRED;
}
```

If both implement it, the block entity answers. Core asks `ClaimChecks` first, then uses up one kit for `REPAIRED`
and tells the player what happened. A block that opens a screen on right-click returns `PASS` while
`FieldRepairKitItem.isKit(stack)` is true, or calls `FieldRepairKitItem.tryRepair(...)` itself.

## Holograms and tethers

Since **1.38.0**, for client rendering code:

- `client.mesh.QuadMesh`: an immutable, capped list of coloured quads (`builder(maxQuads)`, then `quad`, `box`, `edges`
  and `build`). It has no Minecraft types, so a unit test can check it. `truncated()` says that the cap was reached.
- `client.hologram.HologramCache`: keeps built meshes by key and version, up to a limit. Clear it when the client
  leaves a world.
- `client.hologram.HologramRenderer.submit(mesh, style, texture, poseStack, target)`: draws it full bright, see-through
  and visible from both sides. `target` is the `SubmitNodeCollector` from 1.21.9 and the `MultiBufferSource` below.
  Use `PLAIN`, `SCANLINES` or your own texture. `HologramStyle.steady(tint)` or `sweeping(...)` sets colour and
  strength for the frame without a rebuild.
- `tether.TetherRules`: pure rules for one tick of a line, from a `Spec` (rest length, break length, pull, top speed):
  `hold`, `reel`, `snapped`, `arrived`, `tension`, and `share` for a line between two moving things. Run them on the
  server for anything that matters.
- `client.tether.TetherRenderer`: `line(to, lineLength, width)` builds the cord, which sags while it is slack, and
  `submit` draws it.

## Radiation

Since **1.38.0** `radiation.Radiation` is the shared answer to "how radioactive is this place?", 0 to 100, harmful from
50 (`Radiation.HARMFUL_LEVEL`).

- A mod with radioactive places registers a `RadiationProvider` at init. It answers for a place only, never for a
  player or what they wear, and must not load a chunk. The highest answer wins.
- Any other mod calls `Radiation.levelAt(level, pos)` or `Radiation.harmful(level, pos)`.

Core deals no damage and stores nothing.

## Freight

Since **1.39.0** `freight.Freight` answers "can anything carry goods from here to there?", so that a sender needs no
code for trains, rockets or ships.

**To send goods:**

```java
FreightPlace from = new FreightPlace(level.dimension(), centre, claimRadius);   // ground you have authority over
for (FreightQuote quote : Freight.quotes(server, from, to)) {                   // best first
    List<ItemStack> goods = ...;                                                // whole stacks, at most quote.maxStacks()
    Optional<FreightTicket> ticket = Freight.ship(server, quote.provider(), from, to, goods);
    if (ticket.isPresent()) {
        // The goods are the provider's now: drop your own copy and save the ticket (FreightTicket.CODEC).
        break;
    }
}
```

Later, `Freight.status(server, ticket)` says where the goods are: `WAITING`, `MOVING`, `ARRIVED`, `RETURNED` or
`UNKNOWN`. When `state().collectable()` is true, `Freight.collect(server, ticket)` hands them out once. At `ARRIVED` they
are at the destination, at `RETURNED` back at the origin. `Freight.recall` calls back a shipment that still waits. Keep a
ticket that answers `UNKNOWN`: its provider's mod may be missing for the moment.

**To carry goods**, register a `FreightProvider` at init:

- `quote` finds your own station, pad or berth inside both places and answers empty when either end has none. Do not load a
  chunk: keep a saved record of your stations. Use only equipment that its owner lets anyone use, or that has no owner.
- A run without a timetable, such as a ship with a captain, quotes `FreightQuote.NEXT_CARRIER`.
- `accept` takes all of the goods or none. Hold them in your own `SavedData` until `collect`; a `FreightHold` in it does
  the bookkeeping: `accept`, `depart`, `delay`, `arrive` or `tick`, `turnBack`, `recall`, `collect`. Give it
  `onChange(this::setDirty)` after creating or loading it.
- A run that can't be finished ends in `RETURNED`. Never drop or delete goods, and never store a player for a shipment.
- Run `FreightConformance` in a test.

All of it runs on the server thread. Times are the overworld's game time. Core moves and stores nothing.

## Building plans

Since **1.42.0** `plan` holds what a mod needs to copy a small building and put it up again somewhere else. A `Plan` is a
box of blocks with a name and the side its front is on. It never holds what is inside a block (chest contents, sign text,
energy, owners) and never a player.

```java
PlanResult drawn = PlanBlocks.capture(level, cornerA, cornerB, front, PlanLimits.ROOM, state -> true);
if (drawn.plan() == null) {
    player.sendSystemMessage(Component.translatable(drawn.problem().langKey()));   // why not
}
String code = PlanCode.encode(plan);                               // "NP1-...", null when it is too long for a text
PlanResult read = PlanCode.decode(pasted, PlanLimits.ROOM);        // never throws, whatever was pasted
Map<Item, Integer> cost = PlanBlocks.materials(plan);
List<String> unknown = PlanBlocks.missing(plan);                   // blocks of mods that are not installed

Placement at = Placement.ahead(plan, x, y, z, towards, turns);     // in front of the player, front to them
List<BlockState> states = PlanBlocks.states(plan);                 // null where a block is missing here
for (Plan.Cell cell : plan.cells()) {
    BlockPos pos = new BlockPos(at.worldX(cell.x(), cell.z()), at.worldY(cell.y()), at.worldZ(cell.x(), cell.z()));
    BlockState wanted = PlanBlocks.turned(states.get(cell.block()), at.turns());
    for (PlanBlocks.Part part : PlanBlocks.parts(wanted)) { /* a door, bed or tall block has two */ }
}
```

- `Plan`, `Placement`, `PlanCode` and `PlanLimits` are plain Java, so rules built on them can be unit-tested. `PlanBlocks`
  is the side that knows blocks.
- Limits: `PlanLimits.ROOM` is 32 x 32, 16 high and 1,024 blocks. `PlanLimits.LARGEST` is 48 a side. Pass your own.
- `capture` reads loaded chunks only and answers `NOT_LOADED` otherwise. `leftOut()` counts the blocks it could not take:
  air and fluids don't count, creative-only blocks, blocks without an item and half a door do. The last argument is your
  own filter.
- A copied block keeps the properties that say how it stands and what it costs (facing, half, shape, layers). If your
  blocks have looks or colours as block state properties, name them once at init:
  `PlanProperties.keep("mymod", "color", "look")`.
- A block that must never be in a plan goes in the block tag `nerolandcore:never_in_plans`.
- `PlanBlocks.stands(world, wanted)` says whether a block already stands as planned; `looksOf` gives the block in the world
  the planned looks where that costs nothing.
- `Plan.extra()` is a small map of texts for your own mod (at most 16). Read it as something a stranger wrote.
- `PlanCode.pack` and `unpack` are the same as bytes, for files and data components.
- Core places nothing. Asking `ClaimChecks`, taking the materials and never breaking a block are the caller's work.

## Deeds

A progression gate opens once. Since **1.42.0** `deed.Deeds` is for what a player does again and again, so that another
mod (NeroTrophies' seasons) can count it:

```java
Deeds.report(player, Identifier.fromNamespaceAndPath("mymod", "wreck_salvaged"));       // once
Deeds.report(player, Identifier.fromNamespaceAndPath("mymod", "crops_sold"), 64);       // many at once
Deeds.reportTimed(player, Identifier.fromNamespaceAndPath("mymod", "lap"), ticks);      // and how long it took
Deeds.report(server, uuid, id, amount, Deed.UNTIMED);                                   // a player who may be offline
```

- Report where your mod already knows who did it, never the nearest player, and only when it is done.
- Never report for a gallery, an exhibit or a command.
- A deed id is a public contract: never rename one. Mods list theirs on their own wiki.
- A report never throws, and costs next to nothing while nobody listens.

**To count deeds**, call `Deeds.listen((server, deed) -> ...)` at init. The listener runs inside the reporting mod's call,
on the server thread. `deed.player()` is personal data: a store that keeps it needs erasure, export and a retention limit
(see [`docs/COMPLIANCE.md`](docs/COMPLIANCE.md)). Core itself stores nothing.

## Businesses

Players can run a company together in NeroEconomy. Since **1.42.0** `economy.Businesses` lets a till of any mod pay that
company instead of the player who owns the till:

```java
if (Businesses.available()) { /* show the choice, for the owner only */ }
chosen = Businesses.next(owner, chosen);                      // one button: me, each of my companies, me again
Businesses.chosen(owner, chosen).map(Business::name);         // what to show; empty means the owner is paid
CurrencyApi.transfer(buyer, Businesses.payee(owner, chosen), currency, price, MOD_ID, "ride_ticket");
```

- Keep only the chosen account id, beside the owner. Clear it when the owner changes or is erased.
- Ask `payee` at every payment. It falls back to the owner when the company has closed or the owner has left it.
- Another mod may pay a company and can never charge it.
- A company's name was written by a player: show it, and never log it or put it in telemetry, an alert, a push or a link payload.
- The contract never says who owns a company or who works there. Core stores nothing.

**To keep companies**, implement `BusinessProvider` and call `Businesses.setProvider` at init. Company ids must never be a
player's id, and a closed company must not be found any more.

## Weather

Since **1.46.0** `weather.Weathers` says what the weather is at a place. With a mod that makes weather travel, such as
NeroSkies, rain and storms have a place and a way. Without one the answers come from Minecraft's own weather, with no wind.
So ask here, and never whether any mod is installed:

```java
if (Weathers.storm(level, x, z) > 0.5F) { /* dangerous here right now */ }
int ticks = Weathers.stormIn(serverLevel, x, z);               // 0 = it is here, -1 = none is known to come
double push = Weathers.windX(level, x, z);                     // 1 is a gale; below 0 it blows west
```

Nothing here loads a chunk or knows a player. Ask `stormIn` and `start` on the server thread; the rest works on either side.
**To make weather travel**, implement `WeatherProvider` and call `Weathers.setProvider` at init.

## Parties

Since **1.46.0** `party.Parties` says who plays together, so that what one player owns can spare their friends:

```java
if (Parties.together(server, owner, target)) { return; }       // never shoot at a friend
```

- Without a mod that keeps parties nobody is in one. Ask on the server thread.
- Who somebody plays with is personal data. Use an answer and forget it: never store, log or send it, and never show it to
  anybody outside that party. Core stores nothing, and there are no names in it.

**To keep parties**, implement `PartyProvider` and call `Parties.setProvider` at init.

## Incapacity

Since **1.46.0** `player.Incapacity` says whether a player can't act right now, for example while downed and waiting for help:

```java
if (Incapacity.of(player)) { return; }                         // before flying, dashing or firing
Incapacity.supply("myparty:downed", player -> isDowned(player)); // at init
```

Ask on the server for every player, and on a client only for its own player. A test is asked every tick, so answer from
memory. A test that fails counts as "can act".

## Demo worlds

Since **1.20.0** a mod can add an exhibit to the **Nero Mods Demo** world (a fixed-seed creative
showroom created from the singleplayer world list) by registering a `DemoModule` with `DemoRegistry`
(package `za.co.neroland.nerolandcore.demo`). Core lays out the hub and plots, calls each module's `build`
once, and stores only a build-once marker with no player data. The runtime needs Minecraft 26.3. See
[`docs/DEMO-WORLDS.md`](docs/DEMO-WORLDS.md).

## Item energy, land protection and data export

Since **1.21.0**:

- **Item energy** (`energy.ItemEnergyLookup`): a mod whose items hold Nero energy (cells, batteries,
  charged tools) registers an `ItemEnergyProvider` once at init; chargers and tools call
  `ItemEnergyLookup.find(stack)` to fill or drain any of them. It works the same on Fabric, Forge and
  NeoForge.
- **Land protection** (`protection.ClaimChecks`): claims mods register a `ClaimCheck`; every other mod
  asks `ClaimChecks.isProtected(level, pos)` before a world effect with no player (radiation,
  explosions, spreading) and `ClaimChecks.mayInteract(player, level, pos)` before a player action. With
  no claims mod installed nothing is protected. A throwing check fails closed.
- **Data export** (`data.PlayerDataExport`): every mod that registers a `PlayerDataEraser` should also
  register a `PlayerDataExporter` under its mod id, returning the player's own records as JSON (or
  `null`). Players run `/neroland data exportme`; operators run `/neroland data export <uuid>`. The
  document says whether the player has been erased (yes/no only) and is never written to disk or logged.

## What to call once it resolves

This page is about **getting** Core on the classpath. For the APIs themselves start at
[`docs/USING-CORE.md`](docs/USING-CORE.md), which indexes every system and its deep doc —
including [`docs/SPACE-TAGS-AND-ENTITIES.md`](docs/SPACE-TAGS-AND-ENTITIES.md) for the
`neroland:space/*` biome vocabulary and the cross-loader mob-registration seam.

## Privacy

Publishing and resolving Core handles only build artifacts and version strings — no personal
data — so it stays POPIA/GDPR-clean.
