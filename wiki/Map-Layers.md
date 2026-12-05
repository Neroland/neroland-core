# Map Layers

*Added in Neroland Core 1.19.0; lines, fields, ranges, height bands, the system chart, marker cards and
located alerts added in 1.27.0. For mod developers; players never see this API directly.*

Neroland Core ships a small **map layer API** (`za.co.neroland.nerolandcore.map`) so that any Neroland
mod can put its things on a map (stations, colony borders, event areas) and a map mod such as
**NeroMaps** can draw them, without either mod depending on the other. Both depend only on Core.

## What Core does and does not do

- Core defines the types, the registry and the change-hint bus. That is all.
- Core **renders nothing, stores nothing and never calls a provider on its own**. A map mod calls
  providers through `MapLayerRegistry.query`; on a server without a map mod, registering a provider
  costs one map entry.
- Core holds **no map data** and logs nothing about map queries (see [Privacy & Data](Privacy-and-Data.md)).

## The pieces

| Type | What it is |
| ---- | ---------- |
| `MapLayerProvider` | The interface your mod implements: `modId()`, `layers()`, `query(viewer, dimension, bounds, sink)` and an optional `dimensionBadges(viewer)` |
| `MapLayerRegistry` | `register(provider)` once at init; consumers call `query(modId, viewer, dimension, bounds)` |
| `MapLayerInfo` | One layer: id, title lang key, icon id, default visibility on the world map and minimap, `MapScope`, cap |
| `MapScope` | `OWNER`, `MEMBERS`, `PROXIMITY`, `DISCOVERED` or `PUBLIC`: one per layer |
| `MapMarker` / `MapArea` | A point, or a rectangle, circle, chunk set or polygon, each with an id stable within its layer |
| `MapLabel` | A lang key with arguments, or a short literal; sanitised and length-limited |
| `MapViewer` | Who is asking: their id, and while online their dimension and position. `within(...)` is the one proximity test |
| `MapLayerSink` | The capped sink a provider writes into; it refuses other mods' layers, wrong dimensions, out-of-bounds items, duplicate ids and anything over the cap |
| `MapQueryResult` | What a query returned, with reject counts and elapsed time |
| `MapEvents` | "This layer changed here" hints so a map mod refreshes without polling, and (1.27.0) "this player took a reading here" for fields |
| `MapLine` (1.27.0) | A line of 2 to 64 points, optionally directed, with a flow state (`FLOWING`, `IDLE`, `STALLED`): ducts, power lines, routes |
| `MapFieldInfo` / `MapFieldSink` (1.27.0) | A value per chunk for a heat map (pollution, radiation, ore richness, terraform stage), with a range and a colour ramp |
| `MapRange` (1.27.0) | How far the viewer can still travel on oxygen, battery or fuel, with safe points to top up |
| `MapBody` / `MapBodyLink` / `MapSystem` (1.27.0) | Worlds, moons and stations as bodies on a system chart, and the links between them |
| `MapCard` (1.27.0) | Points a marker at a section of the mod's companion-app (link) module, shown when the marker is selected |
| `MapAlert` / `MapAlerts` (1.27.0) | A short-lived alert pinned at a thing's position, such as a stalled duct or a reactor running hot |
| `MapLayerConformance` | A test fixture your mod runs to prove its provider follows the rule below |

## The rule every provider follows

A provider returns only what **that viewer** is entitled to see:

- Where the mod records an **owner or a member list**, that is the whole rule.
- **Proximity** is only for things with **no owner at all**, measured from the viewer's own position on
  the server (never from the area being looked at), in the same dimension, within 64 blocks for
  player-built things or 128 for world hazards, and nothing while the viewer is offline. A map mod never
  keeps proximity results after the viewer leaves range.
- World features (ruins, lairs) appear only once **that viewer** has discovered them.
- Never a server-wide list, never a "nearest player" lookup, and **no other player's name, id or
  online state** in any label.

The 1.27.0 additions follow the same rule:

- A **field** describes the world, so every viewer sees the same values, and no value may reveal where
  one player is or what they did. When a field is marked "measured only", a map shows it only where that
  player took a reading with an in-game instrument; Core keeps no record of readings.
- A **range** is the viewer's own, and only while they are online.
- On the **system chart**, public worlds may be shown to everyone; "visited", stations and routes are the
  viewer's own or ones they are a member of.
- A **marker card** shows only what the companion-app module already shows that player, and an action on it
  is checked by that module as usual.
- A **located alert** goes only to the owner or members of the thing, at the thing's position. Core stores
  and logs no alert.

## Limits

At most 16 layers per mod. Per query, each layer holds at most its cap (default 128, never above 512)
items, 8 192 chunks and 2 048 polygon vertices across its areas. An area spans at most 16 384 blocks
per axis. Labels are at most 48 characters; markers carry at most four detail lines.

Since 1.27.0: lines count towards the layer's cap and hold at most 2 048 points per layer per query; a mod
declares at most 8 fields, and a field query returns at most 4 096 chunks; at most 4 ranges with 8 safe
points each; a system chart holds at most 64 bodies and 128 links; an alert lives 5 to 600 seconds. An
area can carry a height band (lowest and highest block) so a map can show one floor of a structure.

## Icons

A layer or marker names an **icon id**; the map mod draws it from its own atlas and falls back to a
generic icon, so mods ship no map art. The ids available are listed in
[`USING-CORE.md`](../USING-CORE.md#map-layers).

## Getting started

The full walkthrough with code (declare layers, register, fire hints, run the conformance fixture) is
the **Map layers** section of [`USING-CORE.md`](../USING-CORE.md#map-layers). See also
[For Developers](For-Developers.md).
