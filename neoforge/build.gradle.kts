import za.co.neroland.gradle.nerolandNode

// A NeoForge node (:neoforge:<mc>). Everything shared - ModDevGradle, the jar name, common/ source, Maven
// publishing, Sentry JarJar, JEI/EMI, unit tests, neoforge.mods.toml tokens, runs, ecjCheck - is
// za.co.neroland.neoforge; this file holds only what Neroland Core does differently.
plugins {
    id("za.co.neroland.neoforge")
}

// A NeoForge beta changes its API between builds (26.4 renamed the GUI layer event in 26.4.0.6-beta and gave the
// player events a ServerPlayer getEntity() in 26.4.0.16-beta), so on a beta line require at least the beta this jar
// compiles against: an older one gets the loader's "update NeoForge" screen instead of a crash. Stable lines accept any.
val neoPin = nerolandNode.prop("neo_version_${nerolandNode.mc}")
nerolandNode.tokens["neoforge_version_range"] = if (neoPin != null && neoPin.endsWith("-beta")) "[$neoPin,)" else "[0,)"
