plugins {
    id("fabric-loom") version "1.12-SNAPSHOT"
    `maven-publish`
}

version = "1.0.0"
group = "dev.polymorphism"

base {
    archivesName.set("dv4d-client")
}
//test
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
        java {
            exclude("dev/ethane/feature/scripting/**")
            exclude("dev/ethane/feature/command/defined/ScriptsCommand.java")
            exclude("dev/ethane/network/**")
            exclude("dev/ethane/proto/**")
            exclude("dev/ethane/utils/simulation/CachedPlayerSimulation.java")
            exclude("dev/ethane/utils/simulation/PlayerSimulation.java")
            exclude("dev/ethane/utils/simulation/PlayerSimulationCache.java")
            exclude("dev/ethane/utils/simulation/SimulatedPlayer.java")
            exclude("dev/ethane/utils/simulation/SimulatedPlayerCache.java")
            exclude("dev/ethane/utils/simulation/SimulatedPlayerSnapshot.java")
            exclude("dev/ethane/feature/module/defined/other/disabler/**")
            exclude("dev/ethane/feature/module/defined/other/AntiLogBypassModule.java")
            exclude("dev/ethane/feature/module/defined/render/ChatModule.java")
            exclude("dev/ethane/mixin/client/entity/EntityMixin.java")
            exclude("dev/ethane/mixin/render/ChatComponentMixin.java")
            exclude("dev/ethane/mixin/render/ChatScreenMixin.java")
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