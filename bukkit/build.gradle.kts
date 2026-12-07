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

    // PlaceholderAPI (optional).
    compileOnly("me.clip:placeholderapi:2.11.6")

    // Kyori Adventure (shaded for 1.8+ compatibility).
    implementation("net.kyori:adventure-api:4.17.0")
    implementation("net.kyori:adventure-text-minimessage:4.17.0")
    implementation("net.kyori:adventure-text-serializer-legacy:4.17.0")
    implementation("net.kyori:adventure-platform-bukkit:4.3.4")
}

tasks.shadowJar {
    archiveClassifier.set("")
    archiveFileName.set("HyperDeath-Bukkit-${project.version}.jar")
    // Do NOT relocate Adventure: PacketEvents and other plugins expect the standard package.
    // Relocating breaks type compatibility with PacketEvents wrappers.
    mergeServiceFiles()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
