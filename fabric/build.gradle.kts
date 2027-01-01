import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.api.fabricapi.FabricApiExtension
import za.co.neroland.gradle.nerolandNode

// A Fabric node (:fabric:<mc>). Everything shared - Loom (or loom-remap on obfuscated lines), common/ source,
// Maven publishing, Sentry, JEI/EMI, fabric.mod.json tokens, the access widener, runs, ecjCheck - is
// za.co.neroland.fabric; this file holds only what Neroland Core does differently.
plugins {
    id("za.co.neroland.fabric")
}

// 1.20.x: run the tests that cover the legacy network, trophy and saved-data code paths (the full suite runs on
// NeoForge only, and NeoForge has no 1.20/1.20.1 node).
val mc = nerolandNode.mc

// The Team Reborn Energy API, the energy most Fabric mods share. It goes inside Core's jar like Sentry does, and like
// in every other mod that uses it; Fabric loads the newest copy. Each Minecraft line has its own release.
val energyApi = "teamreborn:energy:${property("energy_api_version_$mc")}"
dependencies {
    if (stonecutter.eval(mc, "<26.1")) {
        "modCompileOnly"(energyApi)
        "modLocalRuntime"(energyApi)
    } else {
        compileOnly(energyApi)
        "localRuntime"(energyApi)
    }
    "include"(energyApi)
}

if (mc == "1.20" || mc.startsWith("1.20.")) {
    sourceSets.test.get().java {
        srcDir("${rootProject.projectDir}/common/src/test/java")
        include("**/LegacyNetworkCodecTest.java", "**/SavedDataUpgradeTest.java", "**/TrophyTriggerCodecTest.java")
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

// ------------------------------------------------------------------------------------------------------------
// Gallery capture (DEV ONLY, LOCAL ONLY, Fabric 26.4.1 cell only). A Fabric client game test in its own `gametest`
// source set (fabric/src/gametest) opens the game, builds the gallery scene and writes 1920x1080 PNGs to art/gallery/.
//   ./gradlew :fabric:26.4.1:captureGallery        (see art/gallery/README.md)
// It opens a game window, so it is opt-in: nothing here is a dependency of build/check/assemble/publish, and the
// gametest source set is never packed into `jar`.
// ------------------------------------------------------------------------------------------------------------
if (nerolandNode.mc == "26.4.1") {
    val galleryBranchDir = project.parent!!.projectDir
    (project.extensions.getByName("fabricApi") as FabricApiExtension).configureTests {
        createSourceSet.set(true)
        modId.set("nerolandcore_gallery")
        enableGameTests.set(false)
        enableClientGameTests.set(true)
        eula.set(true)
        clearRunDirectory.set(false) // never let Loom delete a run dir; this one is runs/gallery (ignored)
    }
    sourceSets.maybeCreate("gametest").apply {
        java.setSrcDirs(listOf("$galleryBranchDir/src/gametest/java"))
        resources.setSrcDirs(listOf("$galleryBranchDir/src/gametest/resources"))
    }
    val galleryRunDir = "runs/gallery"
    extensions.getByType<LoomGradleExtensionAPI>().runs.matching { it.name == "clientGameTest" }.configureEach {
        runDir(galleryRunDir)
        property("neroland.gallery.outDir", rootProject.file("art/gallery").absolutePath)
    }
    // Capture runs must not report to Sentry: seed the run dir's mod configs with telemetry off.
    val prepareGalleryRun = tasks.register("prepareGalleryRun") {
        doLast {
            val cfgDir = file("$galleryRunDir/config")
            cfgDir.mkdirs()
            listOf("nerolandcore").forEach { id ->
                val f = File(cfgDir, "$id.properties")
                var text = if (f.exists()) f.readText(Charsets.UTF_8) else ""
                text = if (text.contains("telemetryEnabled="))
                    text.replace(Regex("""(?m)^telemetryEnabled=.*$"""), "telemetryEnabled=false")
                else
                    text + "telemetryEnabled=false\n"
                f.writeText(text, Charsets.UTF_8)
            }
            // OpenGL for the capture: the Vulkan backend loses the device on some drivers when a screen opens.
            val options = file("$galleryRunDir/options.txt")
            val backend = "preferredGraphicsBackend:\"opengl\""
            val lines = if (options.exists()) options.readLines(Charsets.UTF_8) else emptyList()
            options.writeText((lines.filterNot { it.startsWith("preferredGraphicsBackend:") } + backend)
                .joinToString("\n", postfix = "\n"), Charsets.UTF_8)
        }
    }
    tasks.matching { it.name == "runClientGameTest" }.configureEach { dependsOn(prepareGalleryRun) }
    tasks.register("captureGallery") {
        group = "gallery"
        description = "Opens the game (Fabric 26.4.1) and captures the gallery images into art/gallery/. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val captureGalleryPath = "${project.path}:captureGallery"
    gradle.taskGraph.whenReady {
        if (hasTask(captureGalleryPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.gallery.capture", "true")
            }
        }
    }

    // The Nero Mods Demo exhibit, through the real world list, picker and demo world; same rules as captureGallery.
    //   ./gradlew :fabric:26.4.1:captureDemo          (shots go to build/demo-capture/, listed in demo_shots.json)
    val demoOutDir = layout.buildDirectory.dir("demo-capture")
    tasks.register("captureDemo") {
        group = "gallery"
        description = "Opens the game (Fabric 26.4.1), builds the Nero Mods Demo world and screenshots it. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val captureDemoPath = "${project.path}:captureDemo"
    gradle.taskGraph.whenReady {
        if (hasTask(captureDemoPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.demo.capture", "true")
                systemProperty("neroland.demo.outDir", demoOutDir.get().asFile.absolutePath)
            }
        }
    }

    // Plans (USING-CORE.md, "Building plans") with the real blocks of the game, in a world of its own.
    //   ./gradlew :fabric:26.4.1:testPlans
    tasks.register("testPlans") {
        group = "verification"
        description = "Opens the game (Fabric 26.4.1) and draws, shares and rebuilds a room. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val testPlansPath = "${project.path}:testPlans"
    gradle.taskGraph.whenReady {
        if (hasTask(testPlansPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.plans.test", "true")
            }
        }
    }

    // The modpack's server in the Multiplayer list (wiki/Pack-Server.md), with the game's own list and files.
    //   ./gradlew :fabric:26.4.1:testPackServer
    tasks.register("testPackServer") {
        group = "verification"
        description = "Opens the game (Fabric 26.4.1) and adds, moves and deletes a pack server. Local only."
        dependsOn(prepareGalleryRun, "runClientGameTest")
    }
    val testPackServerPath = "${project.path}:testPackServer"
    gradle.taskGraph.whenReady {
        if (hasTask(testPackServerPath)) {
            tasks.named<JavaExec>("runClientGameTest").configure {
                systemProperty("neroland.packserver.test", "true")
            }
        }
    }
}
