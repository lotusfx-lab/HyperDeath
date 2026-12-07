pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.spongepowered.org/repository/maven-public/")
        maven("https://maven.fabricmc.net/")
    }
}

rootProject.name = "HyperDeath"

include("common")
include("bukkit")
include("sponge")
include("fabric")
include("forge")
