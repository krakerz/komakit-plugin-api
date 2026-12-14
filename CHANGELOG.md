# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
