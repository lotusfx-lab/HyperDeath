plugins {
    `java-library`
}

/*
 * Forge adapter skeleton.
 * A production Forge mod would use ForgeGradle/NeoGradle and Forge events.
 * This module keeps the shared core wiring visible and compile-ready as plain Java.
 */
dependencies {
    implementation(project(":common"))
}
