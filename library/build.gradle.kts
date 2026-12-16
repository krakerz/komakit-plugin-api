// Works in two builds: this repository (own root build) and KomaKit, which includes it as ":plugin-api".
// Both define the same catalog aliases; the SDK and Java versions come from "mihonx" when it exists
// (KomaKit) and from "libs" otherwise, so nothing here depends on KomaKit's convention plugins.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
}

val versionCatalog = versionCatalogs.find("mihonx").orElseGet { versionCatalogs.named("libs") }

fun catalogVersion(alias: String): String = versionCatalog.findVersion(alias).get().requiredVersion

val javaVersion = JavaVersion.toVersion(catalogVersion("java"))

android {
    namespace = "rie_zel.komakit.plugin.api"

    val (compileMajor, compileMinor) = catalogVersion("android-sdk-compile").split(".", limit = 2).let {
        it[0].toInt() to it.getOrNull(1)?.toInt()
    }
    compileSdk {
        version = release(compileMajor) { minorApiLevel = compileMinor }
    }

    defaultConfig {
        minSdk = catalogVersion("android-sdk-min").toInt()
    }

    compileOptions {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    buildFeatures {
        aidl = true
    }

    testOptions {
        // Service and Binder are stubs in JVM unit tests; their methods return defaults instead of throwing.
        unitTests.isReturnDefaultValues = true
    }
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
    api(project(":plugin-contract"))
    api(libs.kotlinx.coroutines.core)
    api(libs.kotlinx.serialization.json)

    testImplementation(libs.bundles.test)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}
