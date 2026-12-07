plugins {
    `java-library`
}

/*
 * Fabric adapter skeleton.
 * A production Fabric mod would use fabric-loom and Fabric API.
 * This module keeps the shared core wiring visible and compile-ready as plain Java.
 */
dependencies {
    implementation(project(":common"))
}
