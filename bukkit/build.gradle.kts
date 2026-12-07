plugins {
    `java-library`
    id("com.gradleup.shadow") version "8.3.6"
}

dependencies {
    implementation(project(":common"))

    // Base Bukkit API (1.8.8) for maximum backward compatibility.
    compileOnly("org.spigotmc:spigot-api:1.8.8-R0.1-SNAPSHOT")

    // PacketEvents for client-side packet control (version-agnostic).
    compileOnly("com.github.retrooper:packetevents-spigot:2.7.0")
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveFileName.set("HyperDeath-Bukkit-${project.version}.jar")
    // No relocations needed because PacketEvents is compileOnly (provided by server/admin) by default.
    // If you want to bundle it, switch to implementation and add relocations.
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
