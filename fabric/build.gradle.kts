import za.co.neroland.gradle.nerolandNode

// A Fabric node (:fabric:<mc>). Everything shared - Loom (or loom-remap on obfuscated lines), common/ source,
// Maven publishing, Sentry, JEI/EMI, fabric.mod.json tokens, the access widener, runs, ecjCheck - is
// za.co.neroland.fabric; this file holds only what Neroland Core does differently.
plugins {
    id("za.co.neroland.fabric")
}

// 1.20.x: run the two codec tests that cover the legacy network and trophy code paths (the full suite runs on
// NeoForge only, and NeoForge has no 1.20/1.20.1 node).
val mc = nerolandNode.mc
if (mc == "1.20" || mc.startsWith("1.20.")) {
    sourceSets.test.get().java {
        srcDir("${rootProject.projectDir}/common/src/test/java")
        include("**/LegacyNetworkCodecTest.java", "**/TrophyTriggerCodecTest.java")
    }
    dependencies {
        testImplementation(platform("org.junit:junit-bom:6.1.3"))
        testImplementation("org.junit.jupiter:junit-jupiter")
        testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    }
    tasks.named<Test>("test") {
        useJUnitPlatform()
        workingDir = temporaryDir
    }
}
