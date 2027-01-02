# Neroland Core — API Stability & Versioning

Once downstream mods ship against Core, breaking changes cascade across the whole
lineup. This is the contract for what's stable and how versions move. Part of
[V1](V1-PLAN.md) Phase 7.

## Versioning policy

Neroland Core follows semantic versioning on its **public API**:

- **Major** (`1.x → 2.0`) — the only releases allowed to make breaking API changes.
  The public API is **frozen between majors**.
- **Minor** (`1.0 → 1.1`) — additive only: new APIs, new gates/currencies/upgrade
  types, new config keys. Existing signatures, tag names and ids keep working.
- **Patch** (`1.0.0 → 1.0.1`) — bug fixes, no API or data-contract changes.

Downstream mods should depend on a Core major (e.g. `[1.0,2.0)`).

### 1.27.0 — additive minor

`1.27.0` extends the **map layer API** with lines, fields, travel ranges, area height bands, a system
chart, marker cards and located alerts. All additive: every existing constructor, factory and method keeps
its signature and behaviour. Where a record gained a component (`MapMarker.card`, `MapQueryResult.lines`,
the height band on the `MapArea` shapes), the earlier constructor stays as a secondary constructor. New
`MapLayerProvider` methods are defaults that return nothing.

### 1.19.0 — additive minor

`1.19.0` adds the **map layer API** (`za.co.neroland.nerolandcore.map`), all additive: nothing
existing changed. Map mods consume it through `MapLayerRegistry.query`; Core never calls a provider
itself and stores no map data. See the *Map layers* section of [`../USING-CORE.md`](../USING-CORE.md).

### 1.9.0 — additive minor

`1.9.0` adds the **decor contracts** (see [`DECOR-CONTRACTS.md`](DECOR-CONTRACTS.md)),
all additive: the **palette export** (`palette.PaletteRegistry` / `Finish` / `CoreFinishes`
plus the `neroland:` finish ids), the **dashboard content contract**
(`link.display.DisplaySurface` / `DisplaySurfaces` / `DisplayAddress` / `DisplayPayload`),
the **`neroland:decor/*` block-tag family** (`decor.DecorTags` + empty base tag files), and
a second creative tab (`CoreCreativeTab.NEROLAND_DECOR` / `addDecor(...)`,
`itemGroup.nerolandcore.decor`). Nothing was removed: every existing API signature, tag,
id and capability still works unchanged. All new surfaces are cosmetic-only and carry no
player data.

### 1.1.0 — additive minor

`1.1.0` is an additive minor: it adds the four passive storage blocks (Battery, Fluid Tank,
Gas Tank, Item Store, plus their Creative variants) and the generic **fluid** and **gas**
storage APIs (`NeroFluidStorage` / `FluidBuffer` / `nerolandcore:fluid`; `NeroGasStorage` /
`GasBuffer` / `NeroGases` / `nerolandcore:gas`), mirroring the existing energy seam. Nothing
was removed: every existing API signature, tag, id, and capability still works unchanged.

## What is public (frozen) API

These are the surfaces downstream mods are meant to use; they will not break within a
major:

- **Registration / platform** — `RegistrationProvider`, `Services`, `IPlatformHelper`,
  `NetworkPlatform`, `EnergyLookup`, and the per-loader energy capability objects
  (`*EnergyLookup.ENERGY`).
- **Materials & tags** — the registered material items/blocks and the `c:` + `neroland:`
  tag set (see `TAGS-AND-DATAPACKS.md`). Tag ids are a frozen contract.
- **Config** — `ConfigManager`, `ConfigSchema`, `ConfigValue` and the `CoreConfig` keys.
- **Progression** — `ProgressionGates`, `CoreGates` ids, `GateScope`, `GateEvents`,
  `ClientGates`, `MaterialMilestones`, `MaterialMilestone`, `MaterialObservation`,
  `MaterialMilestoneEvents`, `ClientMaterialMilestones`, and the `neroland_gates` /
  `neroland_material_milestones` datapack formats.
- **Economy / reputation** — `CurrencyApi`, `Currency`, `CurrencyProvider`,
  `CurrencyEvents`; `ReputationApi`, `ReputationProvider`, `ReputationEvents`.
- **Events & attribution** — `event.ThresholdEvents` (+ `ThresholdCrossing`, and
  `SourcedCrossing` from 1.15.0) and `event.SourceIds` (1.15.0). `event.ListenerGuard` is
  `@ApiStatus.Internal`.
- **Item sources** (added in 1.15.0) — `item.ItemSource`, `item.ItemSources`.
- **Machines / power / upgrades** — `NeroEnergyStorage`, `EnergyBuffer`,
  `EnergyConversions`, `AbstractMachineBlockEntity`, `UpgradeType`, `UpgradeContainer`,
  `UpgradeModifiers`. Added in 1.33.0: `upgrade.UpgradeModules` (`CLASSIFIER`, `typeOf`,
  `isModule`, `tagFor` and the four tag keys), `upgrade.UpgradeModuleItem`, the
  `neroland:upgrades/*` item-tag ids and the item ids `nerolandcore:speed_module`,
  `efficiency_module`, `range_module`, `capacity_module`.
- **Side configuration tools** (added in 1.33.0) — `sideconfig.ConfiguratorItem` (its public
  static helpers), `sideconfig.ConfiguratorState` (+ `Link`, `Snapshot`), the
  `ConfiguratorTool.Tunable` hook, the `nerolandcore:configurator` item id and the
  `nerolandcore:configurator_state` component id. `registry.ModDataComponents` is reached
  through the `ConfiguratorItem` helpers.
- **Storage (fluid / gas)** — `NeroFluidStorage`, `FluidBuffer`, `NeroGasStorage`,
  `GasBuffer`, `NeroGases`, and the `nerolandcore:fluid` / `nerolandcore:gas` capabilities
  (added in 1.1.0; see below).
- **Data / compliance** — `PlayerDataErasure`, `PlayerDataEraser`, `SavedDataRecovery`
  (the crash-safe `SavedData` accessor every Neroland store loads through) and
  `ErasureConformance` (+ `ErasureConformance.Report`), the reusable erasure-conformance harness
  downstream test suites call. `PlayerDataErasure.unregister` / `registeredCount` are
  `@ApiStatus.Internal` — test teardown and diagnostics only.
- **Decor contracts** (added in 1.9.0; see [`DECOR-CONTRACTS.md`](DECOR-CONTRACTS.md)) —
  the palette export (`palette.PaletteRegistry`, `palette.Finish`, `palette.CoreFinishes`
  and the `neroland:` finish ids), the dashboard content contract
  (`link.display.DisplaySurface`, `DisplaySurfaces`, `DisplayAddress`, `DisplayPayload`),
  the `neroland:decor/*` block-tag ids (`decor.DecorTags`), and the decor creative-tab seam
  (`CoreCreativeTab.NEROLAND_DECOR` / `CoreCreativeTab.addDecor`). Cosmetic-only. **The
  creative-tab seam (`add`, `addDecor`, `addStack`, `NEROLAND_DECOR`) is deprecated since 1.16.0 and
  scheduled for removal in 2.0**: Core's tabs list only Core items, and each mod registers its own tab.
- **NeroLink link API** (`za.co.neroland.nerolandcore.link`, added in 1.4.0) — the provider SPI
  the NeroLink Bridge and mods integrate against: `NeroLinkRegistry`, `LinkModuleInfo`,
  `LinkSnapshotProvider`, `LinkActionHandler`, `LinkActionResult` (+ `LinkActionResult.Error`),
  `LinkEvent`, `LinkEventBus`, `LinkAlert` (+ `LinkAlert.Severity`). `LinkAlerts` (the `SavedData`
  store) is `@ApiStatus.Internal` — reach it only through `LinkAlerts.get(server)`.

- **Freight** (`za.co.neroland.nerolandcore.freight`, added in 1.39.0) — `Freight`, `FreightProvider`, `FreightPlace`,
  `FreightQuote`, `FreightTicket`, `FreightState`, `FreightStatus`, `FreightHold` (+ `Shipment`) and
  `FreightConformance` (+ `Carrier`). The saved forms of `FreightTicket` and `FreightHold` stay readable.
- **Building plans** (`za.co.neroland.nerolandcore.plan`, added in 1.42.0) — `Plan`, `PlanLimits`, `PlanProblem`,
  `PlanResult`, `PlanCode`, `Placement`, `PlanProperties` and `PlanBlocks`. Codes that start with `NP1-` stay readable.
- **Deeds** (`za.co.neroland.nerolandcore.deed`, added in 1.42.0) — `Deeds`, `Deed`, `DeedListener`.
- **Businesses** (`za.co.neroland.nerolandcore.economy`, added in 1.42.0) — `Businesses`, `Business`, `BusinessProvider`.
- **Weather** (`za.co.neroland.nerolandcore.weather`, added in 1.46.0) — `Weathers`, `WeatherProvider`.
- **Parties** (`za.co.neroland.nerolandcore.party`, added in 1.46.0) — `Parties`, `PartyProvider`.
- **Incapacity** (`za.co.neroland.nerolandcore.player`, added in 1.46.0) — `Incapacity`.
- **Entity tags** (added in 1.39.0) — `entity.EntityTags.RAIDERS`, the entity type tag `neroland:raiders`.
- **Map layer API** (`za.co.neroland.nerolandcore.map`, added in 1.19.0) — `MapLayerProvider`,
  `MapLayerRegistry`, `MapLayerInfo`, `MapScope`, `MapMarker` (+ `Builder`), `MapArea` (`Rect`, `Circle`,
  `Chunks`, `Polygon`), `MapAreaStyle`, `MapLabel`, `MapBounds`, `MapViewer`, `MapLayerSink`
  (+ `Reject`), `MapQueryResult`, `MapDimensionBadge`, `MapEvents` (+ `LayerChanged`) and the
  `MapLayerConformance` fixture (+ `Report`). `MapViewer.forTest` and `MapLayerRegistry.clearForTest`
  are `@ApiStatus.Internal`.
  Added in 1.27.0: `MapLine` (+ `Builder`), `MapFlow`, `MapFieldInfo` (+ `Ramp`), `MapFieldSink`,
  `MapFieldResult`, `MapEvents.FieldMeasured`, `MapRange` (+ `SafePoint`), `MapBody` (+ `Kind`),
  `MapBodyLink`, `MapSystem`, `MapCard`, `MapAlert` and `MapAlerts` (+ `Cleared`).

## What is internal (may change any time)

Implementation types are **marked `@org.jetbrains.annotations.ApiStatus.Internal`**,
so IDEs and tooling flag any downstream use. This is the enforced api/impl boundary:
anything annotated `@ApiStatus.Internal` (or living in a loader module —
`fabric` / `forge` / `neoforge`) is not API and may change in any release.

Internal includes:

- Loader-specific classes behind the seams (`FabricPlatformHelper`,
  `NeoForgeRegistrationFactory`, the loader `*Network` / `*EnergyLookup` impls — note
  the `*EnergyLookup.ENERGY` capability fields they expose *are* API).
- Core's content-registration internals (`ModBlocks`, `ModItems`, `CoreRegistries`),
  the in-memory providers, the `SavedData` stores (`ProgressionState`, `MaterialMilestoneState`,
  `PlayerActivity`), the gate loader (`GateDefinitions`), and the wire payloads
  (`ConfigSyncPayload`, `GateSyncPayload`, `MaterialMilestoneSyncPayload`) — all
  `@ApiStatus.Internal`. Use the
  facade/interface and reference materials by tag, never these classes.
- Procedural placeholder textures and exact balance constants (config- or
  datapack-tunable; expected to be re-skinned / re-tuned).

> The boundary is enforced by annotation rather than a separate package tree, which
> keeps the ServiceLoader wiring and downstream imports stable. A future minor may
> additionally relocate internals into `…internal` packages; because they are already
> `@ApiStatus.Internal`, that move can't break any supported (non-internal) usage.

## Deprecation

When an API must change within a major, the old form is kept and marked
`@Deprecated` (with the replacement named) for at least one minor release before it's
removed in the next major. Tag ids and datapack formats are deprecated the same way —
never silently repurposed.
