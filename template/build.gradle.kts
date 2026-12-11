plugins {
    alias(libs.plugins.android.application)
}

android {
    // Replace with your own application id (and the package of the classes below).
    namespace = "rie_zel.komakit.plugin.template"

    val (compileMajor, compileMinor) = libs.versions.android.sdk.compile.get().split(".", limit = 2).let {
        it[0].toInt() to it.getOrNull(1)?.toInt()
    }
    compileSdk {
        version = release(compileMajor) { minorApiLevel = compileMinor }
    }

    defaultConfig {
        applicationId = "rie_zel.komakit.plugin.template"
        minSdk = libs.versions.android.sdk.min.get().toInt()
        targetSdk = libs.versions.android.sdk.target.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    compileOptions {
        val java = JavaVersion.toVersion(libs.versions.java.get())
        sourceCompatibility = java
        targetCompatibility = java
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget(libs.versions.java.get()))
    }
}

dependencies {
    // Outside this repository, depend on the library the way your build includes it (see the README).
    implementation(project(":library"))
}
