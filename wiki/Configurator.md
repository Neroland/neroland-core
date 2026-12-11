# Configurator

The Configurator is the wrench for [Side Configuration](Side-Config.md). It works on every Nero
mod's machines: one tool for NeroTech, NeroPower, Nerospace, NeroLogistics and the rest.

> Added to Core in `1.33.0`. Before that, several mods shipped a Configurator of their own. Those
> items (for example `nerotech:configurator`) turn into `nerolandcore:configurator` when an old
> world loads.

## Controls

**Configure mode** (the default):

- **Right-click a machine face**: change that face to its next mode (input, output, both,
  disabled, ...).
- **Sneak + right-click a machine face**: show the face's current mode without changing it.

**Copy/paste mode:**

- **Right-click a machine**: copy its whole side configuration onto the Configurator.
- **Sneak + right-click a machine**: paste it. This works on any machine, not only one of the same
  kind: each copied channel is applied where the target has that channel. Some machines carry one
  more setting that copies along with the faces (NeroTech's overclock preset, for example).

**In the air:**

- **Right-click**: choose the channel the Configurator changes: Automatic, Items, Fluids, Gas,
  Power, then back to Automatic.
- **Sneak + right-click**: switch between configure and copy/paste mode.

With a channel chosen, the Configurator changes that channel on machines that have it. On
Automatic (or on a machine without the chosen channel) it changes items, or power when the machine
has no items, or else the machine's first channel.

Messages appear above the hotbar, so wrenching many machines does not fill the chat.

Other mods can give the Configurator extra uses on their own blocks, such as pairing two blocks or
opening a pipe's face panel. Their pages describe those.

## Crafting

Shaped, in a crafting table:

```text
I . I
. N .
. I .
```

- `I`: Iron Ingot
- `N`: Nero Alloy Ingot (anything in `c:ingots/nero_alloy`)

## Details

- ID: `nerolandcore:configurator` · Stacks to 1
- Shown with the tools highlight (see [Item Highlights](Item-Highlights.md)).
- The Configurator stores its mode, chosen channel and copied configuration on the item itself.
  It records nothing about you.

## See also

- [Side Configuration](Side-Config.md)
- [Upgrade Modules](Upgrade-Modules.md)
- [Machines, Power & Upgrades](Machines-Power-and-Upgrades.md)
- [Home](Home.md)
