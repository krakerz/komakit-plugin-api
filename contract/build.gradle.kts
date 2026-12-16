// Works in two builds: this repository (own root build) and KomaKit, which includes it as ":plugin-contract".
// Plain Kotlin/JVM with no Android imports, so a desktop host can use it as is. The Java version comes from
// "mihonx" when it exists (KomaKit) and from "libs" otherwise, so nothing here depends on convention plugins.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

val versionCatalog = versionCatalogs.find("mihonx").orElseGet { versionCatalogs.named("libs") }

fun catalogVersion(alias: String): String = versionCatalog.findVersion(alias).get().requiredVersion

val javaVersion = JavaVersion.toVersion(catalogVersion("java"))

java {
    sourceCompatibility = javaVersion
    targetCompatibility = javaVersion
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(javaVersion.toString()))
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.serialization.json)

    testImplementation(libs.bundles.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}
