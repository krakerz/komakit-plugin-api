# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.5.0] — 2026-12-29

### Added
- `OverlayResult.partial` so overlay plugins can report partially failed pages for "Retry failed pages"

## [0.4.0] — 2026-12-16

### Added
- New plain Kotlin/JVM module `contract/` (`:plugin-contract`) with the capability interfaces, models and wire format, free of Android imports so a desktop host can use it
- Provisional `PluginContext` (`PluginStorage`, `PluginImages`, `PluginBitmap`, `PluginLogger`, `PluginImageFormat`) so a plugin needs no Android `Context`
- `PluginPlatform`, `PluginDescriptor.platforms` and `PluginContract.META_PLATFORMS`; a plugin without them is Android only
- `KomaKitPluginService.createPlugin(context)` for plugins that run on every platform; `createPlugin()` keeps working
- `PluginContract.SYSTEM_PROPERTY_PLATFORM`, set by a desktop host so `PluginContext.platform` reports `DESKTOP`
- Tests for the contract module, the platform declaration and the service

### Changed
- The Kotlin sources and the round-trip test moved from `library/` to `contract/`; packages, wire format and `API_VERSION` are unchanged
- `library/` now exposes the contract with `api(project(":plugin-contract"))`; a host must include both modules
- `PluginDescriptor` decoding drops capability, content type and platform names it does not know instead of failing
- The template plugin implements `createPlugin(context)` and declares `android,desktop` platforms
- The pull request check also runs the contract tests

## [0.3.0] — 2026-12-14

### Added
- `PluginDescriptor.prefetchChapterPages` and `PluginContract.META_PREFETCH_CHAPTER_PAGES` so plugins can declaratively request chapter download-ahead
- `PageContext.forceRefresh` so the host can ask overlay plugins to bypass cached results on single-page re-translate
- Provisional `Capability.READER_RENDER` (`ReaderRenderPlugin`, `ReaderRenderConfig`, `PageTransformResult`) for reader display tweaks and page transformations
- Provisional `Capability.NOVEL_READER` (`NovelReaderPlugin`, `NovelDocument`) for future novel/EPUB document processing

## [0.2.0] — 2026-12-12

### Added
- `KomaKitPlugin.clearCache()` and `PluginMethods.CLEAR_CACHE` so the host can ask plugins to clear their caches

## [0.1.0] — 2026-12-11

### Added
- Plugin API library: capability interfaces for reader overlay, reader actions, reading sessions, translation, settings, tracker, browse features and metadata
- Serializable models and the AIDL service that carry plugin calls between the host and a plugin APK
- `KomaKitPluginService`, the base class for the service of an external plugin
- Template plugin APK to copy when starting a plugin
- Pull request check that runs formatting, tests, the library build and the template build
- `BoxTextStyle.drawText`: a box can show a plugin-rendered patch without host text
