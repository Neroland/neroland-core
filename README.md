# Neroland Core

> The foundation library of the Neroland sci-fi Minecraft mod ecosystem.

**Status:** V1 foundation complete — version `1.0.0`. The full Core API surface is in
place (materials, config, progression gates, currency/reputation contracts, and the
machine/power/upgrade framework) on the platform, registration and networking seams.
Core is a **library**, not a content mod. All nine cells build; runtime client/server
testing is the recommended next step before tagging a release.

## Build targets

- **Minecraft:** 1.20 through 26.4 (Forge: no 1.20.5, and no 26.4 until Forge releases it)
- **Loaders:** NeoForge, MinecraftForge/Forge, Fabric (the "9 cells")
- **Java:** 25
- **Minecraft 1.20–1.20.6:** Fabric covers every release in this range. Forge covers 1.20–1.20.4
  and 1.20.6. NeoForge covers 1.20.2–1.20.6, with NeoForge 20.3.8-beta for 1.20.3 and
  20.5.21-beta for 1.20.5. Use the Forge 1.20.1 jar on NeoForge 1.20.1.
  Java 17 is required through 1.20.4 and Java 21 for 1.20.5 and 1.20.6.
- Mod id: `nerolandcore` · package `za.co.neroland.nerolandcore`

## Layout

The build is the repo root, with a flattened cross-loader structure driven by Stonecutter:

- `common/` — shared, loader-agnostic source spliced into every loader node
- `fabric/` — Fabric Loom
- `forge/` — ForgeGradle
- `neoforge/` — ModDevGradle
- `stonecutter.gradle.kts` — the real root build script (every build script is Kotlin DSL; the root `build.gradle.kts` is a comment-only file kept for Dependabot)

## Building

```sh
./gradlew :fabric:26.2:build          # one cell
./gradlew :neoforge:26.1.2:build :neoforge:26.2:build :neoforge:26.3:build \
          :forge:26.1.2:build :forge:26.2:build :forge:26.3:build \
          :fabric:26.1.2:build :fabric:26.2:build :fabric:26.3:build   # all nine
```

See [`AGENTS.md`](AGENTS.md) / [`CLAUDE.md`](CLAUDE.md) for agent and contributor context.

## Documentation

- [wiki/Home.md](wiki/Home.md) — player- and pack-maker-facing wiki (materials, recipes, commands, FAQ)
- [docs/V1-PLAN.md](docs/V1-PLAN.md) · [docs/V1-CHECKLIST.md](docs/V1-CHECKLIST.md) — the V1 plan and progress
- [docs/USING-CORE.md](docs/USING-CORE.md) — how to depend on Core and use each system
- [docs/API-STABILITY.md](docs/API-STABILITY.md) — public API surface + versioning policy
- [docs/TAGS-AND-DATAPACKS.md](docs/TAGS-AND-DATAPACKS.md) — materials, `c:`/`neroland:` tags, datapack hooks
- [docs/CONFIG.md](docs/CONFIG.md) — the config framework
- [docs/PROGRESSION.md](docs/PROGRESSION.md) — progression gates
- [docs/ECONOMY-REPUTATION.md](docs/ECONOMY-REPUTATION.md) — currency & reputation APIs
- [docs/MACHINES-POWER-UPGRADES.md](docs/MACHINES-POWER-UPGRADES.md) — machine / power / upgrade framework
- [docs/COMPLIANCE.md](docs/COMPLIANCE.md) — POPIA/GDPR: erasure, retention, logging

## Developer docs

Deep developer documentation lives in [`docs/`](docs/); player- and pack-maker-facing
pages live in the [wiki](wiki/Home.md).
