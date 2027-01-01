# Configuration

Neroland Core provides one config service so every Neroland mod registers its
config with Core instead of hand-rolling file I/O. Each mod gets one
`<modId>.properties` file in the loader's config directory, with a typed schema,
defaults, validation, hot-reload, and optional server-to-client sync.

## How config files behave

- the file is created with documented defaults on first run
- numeric values clamp to their `[min, max]` range
- bad or blank entries fall back to the default
- new keys are migrated into an existing file automatically
- your edits and comments are otherwise left untouched

## Typed builders

Schemas are built from typed entries. Each takes a key, a default, (range
bounds where applicable), a `serverAuthoritative` flag, and a comment.

- `bool`
- `intRange`
- `longRange`
- `doubleRange`
- `string`

## Server-authoritative values

A value is marked `serverAuthoritative = true` when the server must dictate it
to every client — typically gameplay balance. Core pushes a snapshot to each
player on join and after a reload. Local-only values (debug toggles, client
visuals) stay `false` and are read from the local file.

The sync payload carries only config keys and values — never player identity.

## Core's own schema (`CoreConfig`)

| Key | Purpose |
| --- | --- |
| `materialHardnessMultiplier` | Scales material block hardness |
| `materialBlastResistanceMultiplier` | Scales material block blast resistance |
| `upgradeModuleSlotCap` | Clamps upgrade module slot count |
| `upgradeStackingDiminish` | Diminishing-returns curve for stacked upgrades |
| `neroEnergyToForgeEnergyRatio` | How much of other mods' energy (FE or E) one NF is worth, on every loader (default 1, from 0.01 to 100) |
| `itemHighlightsEnabled` | Coloured slot borders on Nero items (see Item Highlights) |
| `itemHighlightOpacity` | Highlight border opacity, 0-100 percent |
| `itemHighlightThickness` | Highlight border thickness in pixels, 1-4 |
| `demoButtonEnabled` | Show the Nero Mods Demo button on the singleplayer world list (default `true`; client-side) |
| `hudNotificationsEnabled` | Show Nero mods' on-screen notifications (default `true`; client-side, see HUD Notifications) |
| `hudNotificationsMaxVisible` | Most notifications on screen at once, 1-5 (default `3`) |
| `hudNotificationsCorner` | Where notifications stack: `TOP_LEFT` (default) or `TOP_RIGHT` |
| `debugLogging` | Enables verbose debug logging |
| `telemetryEnabled` | Anonymous Neroland-Core-only crash reports via Sentry (EU servers); default `true`, set `false` to opt out. Client-local, not synced. In the Neroland 2 modpack it also covers the reports about a game that does not start (see Privacy and Data) |
| `dataRetentionDays` | Inactive-player retention; 0 = never |
| `dataRetentionScheduledPurge` | Run the `dataRetentionDays` purge automatically at server start and daily (default `true`; no effect while `dataRetentionDays` is 0) |
| `linkAlertsMaxPerPlayer` | Most NeroLink alerts kept per player (default 50); oldest acknowledged evicted first |
| `linkAlertsMaxPerModule` | Most NeroLink alerts kept per player from one mod (default 25) |

## Commands

Both require op level 2.

| Command | Effect |
| --- | --- |
| `/neroland config reload` | Re-reads every schema and re-syncs |
| `/neroland config list` | Prints each schema's values, flagging server-authoritative ones |

## For developers

The full config API is documented in [../docs/CONFIG.md](../docs/CONFIG.md).

## See also

- [Machines, Power, and Upgrades](Machines-Power-and-Upgrades.md)
- [Privacy and Data](Privacy-and-Data.md)
- [Commands](Commands.md)
- [Home](Home.md)
