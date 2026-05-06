plugins {
    id("fabric-loom") version "1.12-SNAPSHOT"
    `maven-publish`
}

version = "1.0.0"
group = "dev.polymorphism"

base {
    archivesName.set("dv4d-client")
}

repositories {
}

loom {
    runs {
        named("client") {
            // Fixes crashes on low default heap and silences JNA native-access warnings on newer JDKs.
            // Keep heap moderate to leave room for LWJGL/native allocations on low-RAM systems.
            vmArgs(
                "-Xmx768m",
                // Avoid native OOM on some Windows setups by forcing the heap above the low 4G/32G ranges.
                "-XX:HeapBaseMinAddress=32g",
                // Reduce JIT/native pressure on low-commit systems.
                "-XX:CICompilerCount=2",
                "-XX:-TieredCompilation",
                "-XX:ReservedCodeCacheSize=128m",
                // Lower native reservation footprint vs G1 on some systems.
                "-XX:+UseSerialGC",
                "--enable-native-access=ALL-UNNAMED",
            )
        }
    }
}

configurations.all {
    resolutionStrategy {
        eachDependency {
            if (requested.group == "org.lwjgl" && requested.name.startsWith("lwjgl")) {
                useVersion("3.3.3")
            }
        }
    }
}

dependencies {
    compileOnly("org.projectlombok:lombok:1.18.42")
    annotationProcessor("org.projectlombok:lombok:1.18.42")
    minecraft("com.mojang:minecraft:1.21.11")
    mappings("net.fabricmc:intermediary:1.21.11:v2")
    modImplementation("net.fabricmc:fabric-loader:0.17.3")
    // Only pull the Fabric Resource Loader subset.
    // Full Fabric API currently fails under this project's intermediary setup due to mixin signature mismatches.
    modImplementation("net.fabricmc.fabric-api:fabric-api-base:1.0.3+bedab31ede")
    modImplementation("net.fabricmc.fabric-api:fabric-resource-conditions-api-v1:5.0.32+bf3e27eade")
    modImplementation("net.fabricmc.fabric-api:fabric-resource-loader-v0:3.2.6+bf3e27eade")
    modImplementation("net.fabricmc.fabric-api:fabric-resource-loader-v1:1.0.6+bedab31ede")
    implementation("org.lwjgl:lwjgl-nanovg:3.3.3")
    implementation("org.lwjgl:lwjgl-nanovg::natives-windows")
    implementation("org.lwjgl:lwjgl-nanovg::natives-macos-arm64")
    implementation("io.github.spair:imgui-java-binding:1.90.0")
    implementation("io.github.spair:imgui-java-lwjgl3:1.90.0")
    implementation("io.github.spair:imgui-java-natives-windows:1.90.0")
    implementation("io.github.spair:imgui-java-natives-linux:1.90.0")
    implementation("io.github.spair:imgui-java-natives-macos:1.90.0")
}

tasks.processResources {
    // Some workspaces keep duplicate assets (e.g. changelog) in both
    // `src/main/resources` and an extra `../ethane assets` folder.
    // We want the build to be resilient and keep only one copy.
    duplicatesStrategy = org.gradle.api.file.DuplicatesStrategy.EXCLUDE
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release.set(21)
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

sourceSets {
    main {
        // Use this Gradle project's sources/resources (required for mixins to exist at runtime).
        java.setSrcDirs(listOf("src/main/java"))
        java {
            // Optional scripting system (LuaJ not included by default)
            exclude("dev/ethane/feature/scripting/**")
            exclude("dev/ethane/feature/command/defined/ScriptsCommand.java")

            // Optional disabler mode depending on ViaFabricPlus/ViaVersion
            exclude("dev/ethane/feature/module/defined/other/disabler/modes/MiniBloxDisabler.java")

            // Optional networking/proto stack (gRPC/protobuf/bouncycastle not included by default)
            exclude("dev/ethane/network/**")
            exclude("dev/ethane/proto/**")

            // Temporarily exclude modules with unresolved 1.21.11 port issues.
            //
            // This is currently the fastest way to get the client to *start without compile errors*.
            exclude("dev/ethane/feature/module/defined/combat/AutoPotModule.java")
            exclude("dev/ethane/feature/module/defined/combat/AutoSoupModule.java")
            exclude("dev/ethane/feature/module/defined/combat/BacktrackModule.java")

            // Client-start blockers (compile errors detected in runClient log).
            exclude("dev/ethane/feature/module/defined/combat/KillAuraModule.java")
            exclude("dev/ethane/feature/module/defined/combat/TickBaseModule.java")
            exclude("dev/ethane/feature/module/defined/combat/WTapModule.java")
            exclude("dev/ethane/feature/module/defined/movement/AntiWebModule.java")
            exclude("dev/ethane/feature/module/defined/movement/InventoryMoveModule.java")
            exclude("dev/ethane/feature/module/defined/movement/ScaffoldModule.java")
            exclude("dev/ethane/feature/module/defined/player/AntiAimModule.java")
            exclude("dev/ethane/feature/module/defined/player/AutoGGModule.java")
            exclude("dev/ethane/feature/module/defined/render/BedESPModule.java")
            exclude("dev/ethane/feature/module/defined/render/ESPModule.java")
            exclude("dev/ethane/feature/module/defined/render/FullbrightModule.java")
            exclude("dev/ethane/feature/module/defined/render/NametagsModule.java")
            exclude("dev/ethane/feature/module/defined/render/TrailModule.java")
            exclude("dev/ethane/feature/module/defined/render/XrayModule.java")
            exclude("dev/ethane/feature/module/defined/render/TargetHUDModule.java")
            exclude("dev/ethane/feature/module/defined/render/elements/TargetHUDDraggableElement.java")

            // Additional client-start blockers (compile errors found via compileJava log).
            exclude("dev/ethane/feature/module/defined/combat/FakeLagModule.java")
            exclude("dev/ethane/feature/module/defined/movement/SpidermanModule.java")
            exclude("dev/ethane/feature/module/defined/other/AntiLogBypassModule.java")
            exclude("dev/ethane/feature/module/defined/player/AntiVoidModule.java")
            exclude("dev/ethane/feature/module/defined/player/AutoToolModule.java")
            exclude("dev/ethane/feature/module/defined/player/FastPlaceModule.java")
            exclude("dev/ethane/feature/module/defined/player/NoClipModule.java")
            exclude("dev/ethane/feature/module/defined/render/ChatModule.java")
            exclude("dev/ethane/feature/module/defined/render/KillEffectModule.java")
            exclude("dev/ethane/feature/module/defined/render/ZoomModule.java")

            // These mixin classes are not listed in `ethane.mixins.json`, so excluding
            // them is safe and reduces compilation blockers.
            exclude("dev/ethane/mixin/client/entity/EntityMixin.java")
            exclude("dev/ethane/mixin/client/entity/PlayerEntityMixin.java")
            exclude("dev/ethane/mixin/render/AnimationsMixin.java")

            // The simulation subsystem is currently not needed for client boot.
            // Excluding it avoids protected/private member access mismatches in 1.21.11.
            exclude("dev/ethane/utils/simulation/SimulatedPlayer.java")
            exclude("dev/ethane/utils/simulation/SimulatedPlayerCache.java")
            exclude("dev/ethane/utils/simulation/SimulatedPlayerSnapshot.java")
            exclude("dev/ethane/utils/simulation/PlayerSimulationCache.java")
            exclude("dev/ethane/utils/simulation/CachedPlayerSimulation.java")
        }
        resources.setSrcDirs(listOf("src/main/resources"))

        // Optional: also include workspace assets folder if present.
        // (Helps when the workspace keeps resources outside this Gradle project.)
        val extraAssets = rootDir.resolve("../ethane assets")
        if (extraAssets.exists()) {
            resources.srcDir(extraAssets)
        }
    }
}

tasks.jar {
    inputs.property("archivesName", project.base.archivesName)
    from("LICENSE") {
        rename { "${it}_${inputs.properties["archivesName"]}" }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "dv4d-client"
            from(components["java"])
        }
    }
    repositories {
    }
}