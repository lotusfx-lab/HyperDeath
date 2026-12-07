plugins {
    `java-library`
}

dependencies {
    implementation(project(":common"))
    compileOnly("org.spongepowered:spongeapi:8.1.0")
}
