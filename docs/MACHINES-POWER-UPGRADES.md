# Neroland Core — Machine / Power / Upgrade Framework

The shared base Nerotech, NeroPower and any other machine mod build on, so energy,
upgrade modules and machine boilerplate behave identically across the ecosystem.
Part of [V1](V1-PLAN.md) Phase 6.

## Power type: Nero Flux (NF)

`NeroEnergyStorage` is the loader-neutral energy contract every Nero machine,
generator and cable exposes. `EnergyBuffer` is the ready-made bounded
implementation:

```java
EnergyBuffer energy = new EnergyBuffer(capacity, maxIO, maxIO, this::setChanged);
energy.generate(8);          // a generator producing NF (bypasses the input limit)
energy.consume(work * cost); // a machine spending NF
energy.insert(amount, false);// external input (cables), bounded by maxIO
```

Energy is displayed to players as **Nero Flux (NF)**. The existing Java API and persisted values retain
their `NeroEnergy*` names for 1.x binary/save compatibility. `EnergyConversions` converts to/from Forge
Energy using the config ratio `neroEnergyToForgeEnergyRatio` (`CoreConfig`); this naming change does not
alter the FE bridge ratio or semantics.

## Base machine block-entity

Extend `AbstractMachineBlockEntity` instead of re-implementing the boilerplate — it
bundles an `EnergyBuffer` + an `UpgradeContainer` and persists both:

```java
public final class GrinderBlockEntity extends AbstractMachineBlockEntity {
    public GrinderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRINDER.get(), pos, state,
              /*capacity*/ 100_000, /*maxIO*/ 1_000, /*upgradeSlots*/ 4,
              GrinderBlockEntity::classifyUpgrade);
    }

    @Override
    protected void serverTick(Level level, BlockPos pos, BlockState state) {
        UpgradeModifiers mods = modifiers();
        int cost = (int) Math.round(BASE_COST * mods.energyMultiplier());
        if (energyBuffer().has(cost)) { energyBuffer().consume(cost); /* do work */ }
    }
}
```

Register a ticker that calls `AbstractMachineBlockEntity.tick(level, pos, state, be)`,
and override `saveAdditional`/`loadAdditional` for your own extra state (call
`super` — the base saves energy + upgrades).

## Upgrade modules

`UpgradeType` (SPEED, EFFICIENCY, RANGE, CAPACITY) describes a module's effect. A
machine embeds an `UpgradeContainer` of slots and supplies a `Classifier` mapping a
stack to its type. Since 1.33.0 Core ships the four module items
(`nerolandcore:speed_module`, `efficiency_module`, `range_module`, `capacity_module`,
class `upgrade.UpgradeModuleItem`) and the shared classifier, so every machine should use:

```java
this.upgrades = new UpgradeContainer(4, UpgradeModules.CLASSIFIER, this::setChanged);
```

`UpgradeModules.CLASSIFIER` returns the type of a Core module card, or of any item in
the item tags `neroland:upgrades/speed`, `neroland:upgrades/efficiency`,
`neroland:upgrades/range` and `neroland:upgrades/capacity` (`UpgradeModules.SPEED_TAG`,
`EFFICIENCY_TAG`, `RANGE_TAG`, `CAPACITY_TAG`, or `UpgradeModules.tagFor(type)`); `null`
otherwise. `UpgradeModules.typeOf(stack)` and `isModule(stack)` answer the same question
directly. A mod with its own module-like item adds it to a tag rather than writing its
own classifier. Each module ships a crafting recipe from vanilla items and a Nero Alloy
ingot (`#c:ingots/nero_alloy`), and is in `neroland:highlight/upgrades`.

Old ids from the mods that used to register their own copies (for example
`nerotech:speed_module`, `nerocolonies:capacity_module`) load as the Core items
(`registry/LegacyIds`).

`UpgradeModifiers` turns module counts into multipliers — `speedMultiplier()`,
`energyMultiplier()`, `capacityMultiplier()`, `rangeBonus()` — applying a
configurable diminishing curve (`upgradeStackingDiminish`) and hard caps. Slot count
is clamped to `upgradeModuleSlotCap`. Because every machine across every mod uses this
one resolver, modules are interchangeable and balance is tuned in one place
(`CoreConfig`).

### Slot hints (1.35.0)

An empty upgrade slot can say what it takes. Implement `upgrade.HintedSlot` on the menu's
upgrade `Slot` and return lines from `upgrade.UpgradeHints`; on the client, call
`client.UpgradeSlotTooltip.show(graphics, font, hoveredSlot, mouseX, mouseY)` from the
screen's render pass (after the screen's own parts, so a pre-1.21.6 tooltip sits on top):

```java
private static final List<Component> HINT = UpgradeHints.builder()
        .accepts(UpgradeType.SPEED, UpgradeType.EFFICIENCY)
        .accepts(Component.translatable("item.mymod.heat_sink"))
        .build();

class UpgradeSlot extends Slot implements HintedSlot {
    @Override public List<Component> slotHint() { return HINT; }
}
```

The tooltip reads "Upgrade slot / Accepts: / • Speed Module / • Efficiency Module / • Heat
Sink". List only the types the machine uses; `UpgradeHints.linesFor(slot)` gives the lines
(empty when the slot holds an item, so the item's own tooltip wins).

## Configurator

Core ships the Configurator (`nerolandcore:configurator`, `sideconfig.ConfiguratorItem`)
since 1.33.0: the wrench for side configuration on every Nero mod's machines. Its
controls, state and hooks (`ConfiguratorTool.Target`, `PowerReadout`, `Tunable`) are in
[`SIDE-CONFIG.md`](SIDE-CONFIG.md#configurator).

## Cross-loader energy interop

Core owns the shared `nerolandcore:energy` capability/lookup on each loader, exposed
through the `EnergyLookup` seam:

```java
NeroEnergyStorage neighbour = EnergyLookup.INSTANCE.find(level, pos, side);
if (neighbour != null && neighbour.canReceive()) {
    long moved = neighbour.insert(energyBuffer().extract(budget, true), false);
    energyBuffer().extract(moved, false);
}
```

A downstream machine **registers its block-entity against Core's capability** so other
Nero machines (in any mod) can find it:

- **NeoForge** — in `RegisterCapabilitiesEvent`:
  `event.registerBlockEntity(NeoForgeEnergyLookup.ENERGY, MY_BE.get(), (be, side) -> be.getEnergy());`
- **Fabric** — `FabricEnergyLookup.ENERGY.registerForBlockEntity((be, side) -> be.getEnergy(), MY_BE.get());`
- **Forge** — attach a provider for `ForgeEnergyLookup.ENERGY` in `AttachCapabilitiesEvent`.

### Other mods' energy

That one registration also shares the machine's energy with every other mod (since 1.44.0). Core offers each block that
has Nero energy on the loader's common energy, and `EnergyLookup.find` falls back to it for a neighbour that has no Nero
energy:

| Loader | Common energy |
| --- | --- |
| NeoForge | `Capabilities.Energy.BLOCK` (`Capabilities.EnergyStorage.BLOCK` up to Minecraft 1.21.8) |
| Forge | `ForgeCapabilities.ENERGY` |
| Fabric | the Team Reborn Energy API (`teamreborn:energy`), which Core's jar contains |

- **Don't register the common energy yourself.** A block that does keeps its own answer, and Core adds nothing to it.
- On Forge, block entities are recognised by a registry namespace that starts with `nero`.
- Amounts are converted with `neroEnergyToForgeEnergyRatio`. Rounding may lose a fraction of a unit, and never makes energy.
- On Fabric and on NeoForge from Minecraft 1.21.9, other mods move energy in transactions. Your storage is called only once
  a transaction is final, so `insert` and `extract` need no undo. They must keep what a simulated call promised in the same
  tick.
- If several blocks share one storage (a pooled battery bank, for example), return the shared object from
  `NeroEnergyStorage.sharedBy()`, so that one transaction across several of them can't count the same energy twice.
- Only blocks are shared, not items.

## Generic fluid and gas storage

Core mirrors the energy seam for two more resource types, so a downstream mod can pipe
fluids and gases the same way it pipes NF. These are **generic**: Core ships no specific
fluids or gases, only the storage contracts and their cross-loader capabilities.

### Fluid

`NeroFluidStorage` is the loader-neutral fluid contract; `FluidBuffer` is the ready-made
bounded implementation (single-fluid, mB-measured), shaped like `EnergyBuffer`:

```java
FluidBuffer fluid = new FluidBuffer(capacity, this::setChanged);
fluid.fill(stack, false);     // external input (pipes/buckets), bounded by capacity
fluid.drain(amount, false);   // external output
```

Core owns the shared `nerolandcore:fluid` capability/lookup on each loader, exactly like
`nerolandcore:energy`.

**Third-party pipes (since `1.12.0`).** Core's lookup is Nero-only, so a tank registered on it
alone is invisible to every other mod's pipe. Register the same storage on the loader's standard
fluid capability as well, through the adapters Core ships:

- **NeoForge** — `event.registerBlockEntity(Capabilities.Fluid.BLOCK, MY_BE.get(),
  (be, side) -> NeoForgeFluidHandlers.asResourceHandler(be.getTank()));`
- **Fabric** — `FluidStorage.SIDED.registerForBlockEntity((be, side) ->
  FabricFluidHandlers.asFluidStorage(be.getTank()), MY_BE.get());`
- **Forge** — return `ForgeFluidHandlers.asFluidHandler(tank)` for `ForgeCapabilities.FLUID_HANDLER`.

The reverse direction needs nothing: `FluidLookup.find(...)` already falls back to the standard
capability, so a third-party tank or pipe next door is a Nero neighbour. Amounts are millibuckets
on NeoForge and Forge; the Fabric adapter converts droplets at 81 per mB, flooring.

### Gas

`NeroGasStorage` is the gas contract; `GasBuffer` is its bounded implementation. A gas is
identified by an `Identifier` (Core ships no concrete gases — `NeroGases` is the helper for
naming and resolving them), so a buffer learns which gas it holds from the first gas inserted:

```java
GasBuffer gas = new GasBuffer(capacity, this::setChanged);
gas.insert(NeroGases.of(myGasId), amount, false); // claims the gas until drained empty
gas.extract(amount, false);
```

Core owns the shared `nerolandcore:gas` capability/lookup on each loader.

## Storage blocks Core ships

Core ships five **passive storage endpoints** — the foundation library's first
block-entities — plus a Creative variant of the first four. They hold (or void) a resource and
expose it on a capability for pipes/hoppers; they are not *machines* (no processing, no
generation, no upgrade slots):

| Block | Holds | Capability exposed |
| --- | --- | --- |
| **Battery** (`nerolandcore:battery`) | Nero Flux (NF) | `nerolandcore:energy` |
| **Fluid Tank** (`nerolandcore:fluid_tank`) | one fluid | `nerolandcore:fluid` + the standard fluid handler |
| **Gas Tank** (`nerolandcore:gas_tank`) | one gas | `nerolandcore:gas` |
| **Item Store** (`nerolandcore:item_store`) | items (vanilla `Container`) | the standard item handler |
| **Trash Can** (`nerolandcore:trash_can`) | nothing — voids what is inserted | `nerolandcore:fluid` (+ the standard fluid handler), `nerolandcore:gas`, and the item handler (input-only) |

The Battery rides Core's energy API (`EnergyBuffer`); the Fluid Tank and Gas Tank ride the
new `FluidBuffer` / `GasBuffer`. The Item Store is a plain vanilla `Container` — it opens the
vanilla chest GUI and interoperates with hoppers and pipes through the standard item
capability, so Core registers nothing extra for it. The **Trash Can** is a bottomless void
sink: it accepts items, fluid, and gas on every side and discards them (input-only, no
extraction), and it opens a vanilla chest-style GUI with a single drop slot that voids on the
next insert. It brought Core's **first `MenuType` plus the client screen registration
infrastructure**. All five are pickaxe / iron-tier mineable, drop themselves, and ship crafting
recipes that reference the existing `#c:` material tags (the Trash Can is cactus + `#c:ingots/iron`).

The Creative variants (`nerolandcore:creative_*`, creative-tab only, unbreakable, no recipe)
are endless sources and sinks for testing networks. Because Core is generic, two of them are
configured in-world rather than hard-wired:

- **Creative Fluid Tank** starts **empty**; right-click it with a filled bucket to set the
  endless fluid it provides.
- **Creative Gas Tank** **learns its gas from the first gas piped into it** (it is not tied
  to any particular gas).
- **Creative Battery** is an endless energy source/sink as shipped.
- **Creative Item Store** provides an endless stream of one configured item.

### Per-loader capability exposure

Each storage block registers its block-entity against Core's matching capability on every
loader — energy/fluid/gas through Core's `*Lookup` seams, plus the vanilla item handler for
the Item Store — using the same registration as any downstream machine. Downstream mods
register **their own** block-entities against `nerolandcore:fluid` / `nerolandcore:gas`
exactly as they already do against `nerolandcore:energy` (see the energy examples above),
so a downstream tank and a Core tank are interchangeable on the same pipe network.

## What Core does not ship

Core provides the framework plus these passive storage endpoints, the shared upgrade
modules and the Configurator — but still **no concrete machines or generators**, and no
specific fluids or gases. Nerotech and NeroPower add those, extending
`AbstractMachineBlockEntity`, registering against the energy/fluid/gas capabilities, using
`UpgradeModules.CLASSIFIER`, and naming their own fluids/gases.
