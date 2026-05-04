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
    accessWidenerPath.set(file("src/main/resources/dv4dclient.accesswidener"))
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
    minecraft("com.mojang:minecraft:1.21.10")
    mappings("net.fabricmc:yarn:1.21.10+build.2:v2")
    modImplementation("net.fabricmc:fabric-loader:0.17.3")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.136.0+1.21.10")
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