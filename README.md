# komakit-plugin-api

The standardized plugin API for KomaKit, plus a template plugin to start from.

## Description

This repository holds only the contract between KomaKit (the host) and its plugins: the Kotlin capability interfaces, the `@Serializable` models, the AIDL service that carries calls between two APKs, and the plugin-side `KomaKitPluginService` base class that implements it. It is split in two modules: `contract/` (`:plugin-contract`, plain Kotlin/JVM without Android imports: interfaces, models, wire format, `PluginContext`) and `library/` (`:library`, the Android adapter: the service and the AIDL files; it exposes the contract with `api`). It contains no host code and no real plugin. `template/` is a minimal plugin APK to copy when you write your own.

A plugin is an Android app that exposes one exported service. The host finds it through an intent action and manifest meta-data, binds to it and calls it over IPC; page images and result payloads travel through pipes, everything else as JSON.

## Features

- **Capabilities**: reader overlay (boxes drawn over a page), reader actions, reading-session hook, translation provider and plugin settings are stable; tracker, browse feature and metadata hook are marked `@ProvisionalPluginApi` and may still change.
- **One contract**: `KomaKitPlugin` offers a nullable slot per capability in `PluginCapabilities`; a null slot means the plugin does not offer it.
- **Typed models**: `@Serializable` data classes for pages, overlays, settings, tracking, browse and translation, with a shared JSON configuration.
- **Ready-made service**: `KomaKitPluginService` handles the AIDL binder, coroutine scope, cancellation, error codes, payload pipes and the caller check, so a plugin only implements `createPlugin(context)`.
- **Portable plugins**: `PluginContext` offers files, key/value storage, image decode/crop/scale/encode and logging without Android's `Context`, and a plugin declares the platforms it supports with the `PLATFORMS` meta-data. Desktop support in KomaKit is planned and has not shipped yet; Android works today.
- **Versioned wire contract**: `PluginContract.API_VERSION` and `MIN_SUPPORTED_API_VERSION`; unknown capability names are ignored so a newer plugin keeps working on an older host.
- **Template plugin**: a reader overlay that returns one fixed box and a settings page with one toggle.

## Dependencies

### Build

- JDK 17 or newer (Java 17 bytecode)
- Android SDK with platform 37.2 (`ANDROID_HOME` set or `local.properties` with `sdk.dir`)
- Gradle 9.8.2 (included as the wrapper)

## Installation

### As a submodule of the host

Add it at `plugin-api`:

```bash
git submodule add https://github.com/krakerz/komakit-plugin-api plugin-api
```

then include both modules in the host's `settings.gradle.kts` (the library depends on `:plugin-contract`, so the project name must be exactly that):

```kotlin
include(":plugin-contract")
project(":plugin-contract").projectDir = file("plugin-api/contract")
include(":plugin-api")
project(":plugin-api").projectDir = file("plugin-api/library")
```

and depend on it with `api(projects.pluginApi)`. Clone the host with `git clone --recurse-submodules`, and set `submodules: true` on `actions/checkout` in CI.

Git submodules need a SHA-256 object format on both sides, so this repository can only be added to a SHA-256 repository; a SHA-1 repository cannot take it as a submodule.

### In a plugin

Start from `template/` (see Usage). It depends on the library as a project module; copy `contract/` and `library/` next to your plugin, or include this repository the same way as above.

## Building from source

```bash
git clone https://github.com/krakerz/komakit-plugin-api
cd komakit-plugin-api

# Format check, tests, library AAR and the template APK
./gradlew spotlessCheck :plugin-contract:test :library:testDebugUnitTest :library:assembleRelease :template:assembleDebug
```

The template APK is written to `template/build/outputs/apk/debug/`. The library uses Spotless with ktlint (`./gradlew spotlessApply` formats).

## Usage

Write a plugin by copying `template/`:

1. **Application id and package**: change `namespace` and `applicationId` in `template/build.gradle.kts` and move the Kotlin package to match.
2. **Service**: subclass `KomaKitPluginService`, override `createPlugin(context)` (the `PluginContext` argument replaces Android's `Context`; the older `createPlugin()` still works for Android-only plugins), and declare it in the manifest as an exported service with the bind action:

   ```xml
   <service android:name=".MyPluginService" android:exported="true">
       <intent-filter><action android:name="rie_zel.komakit.plugin.BIND" /></intent-filter>
       <meta-data android:name="rie_zel.komakit.plugin.API_VERSION" android:value="1" />
       <meta-data android:name="rie_zel.komakit.plugin.CAPABILITIES" android:value="reader_overlay,settings" />
       <meta-data android:name="rie_zel.komakit.plugin.CONTENT_TYPES" android:value="manga,webtoon" />
       <meta-data android:name="rie_zel.komakit.plugin.PLATFORMS" android:value="android,desktop" />
   </service>
   ```

   `CONTENT_TYPES`, `PLATFORMS` and `DESCRIPTION` are optional; the content types default to `manga,webtoon`. `PLATFORMS` is a comma list of `android` and `desktop` (unknown names are ignored) and defaults to `android`: a plugin without it is Android only, meaning not declared for desktop (a host may still offer to try it). Set `platforms` in the `PluginDescriptor` to match. Native libraries and plugin-owned Android screens are not portable, so a plugin that uses them should not declare `desktop`.
3. **Capabilities**: return a `KomaKitPlugin` with a `PluginDescriptor` (stable unique `id`) and a `PluginCapabilities` that fills one slot per capability you offer. Keep the `CAPABILITIES` meta-data in step with the filled slots. Capability wire names: `reader_overlay`, `reader_action`, `reading_session`, `tracker`, `browse_feature`, `metadata`, `settings`, `translation`.
4. **API version**: `API_VERSION` in the manifest is the wire contract version your plugin was built against (the current value is `PluginContract.API_VERSION`). It is not this repository's release number.
5. **Trust model**: the service refuses calls from any package that is not one of `PluginContract.HOST_PACKAGES` (KomaKit's own application ids); override `isCallerAllowed(uid)` to tighten or relax that. The host reads each discovered plugin's signing certificate digest and exported flag when it scans, so treat a plugin as code running next to the reader: request only the permissions it needs.
6. **Build**: `./gradlew :template:assembleDebug` (or your renamed module), install the APK next to KomaKit and enable the plugin in the host.

## FAQ

**Which version number is which?**
The repository version (`version` in `gradle.properties`, see `CHANGELOG.md`) tracks releases of this repository. `PluginContract.API_VERSION` is the wire contract between host and plugin and changes only when that contract does.

**Why a submodule and not a published artifact?**
The host builds the library from source together with its own code, so a contract change and the host change that needs it land in one commit.

**Why do some capabilities warn about a provisional API?**
Tracker, browse feature and metadata hook are not declared stable yet; opt in with `@OptIn(ProvisionalPluginApi::class)` and expect changes.

**Can a plugin be written without Kotlin coroutines?**
No. The capability interfaces are `suspend` functions.

---

### Notes

Built and maintained with the help of AI.
