package rie_zel.komakit.plugin.template

import rie_zel.komakit.plugin.api.KomaKitPlugin
import rie_zel.komakit.plugin.api.PluginCapabilities
import rie_zel.komakit.plugin.api.PluginDescriptor
import rie_zel.komakit.plugin.api.PluginPlatform
import rie_zel.komakit.plugin.api.ProvisionalPluginApi
import rie_zel.komakit.plugin.api.capability.PluginSettingsProvider
import rie_zel.komakit.plugin.api.capability.ReaderOverlayPlugin
import rie_zel.komakit.plugin.api.model.NormalizedRect
import rie_zel.komakit.plugin.api.model.OverlayBox
import rie_zel.komakit.plugin.api.model.OverlayResult
import rie_zel.komakit.plugin.api.model.PageContext
import rie_zel.komakit.plugin.api.model.PageImage
import rie_zel.komakit.plugin.api.model.SettingItem
import rie_zel.komakit.plugin.api.model.SettingValue
import rie_zel.komakit.plugin.api.model.SettingsSchema

/**
 * A plugin offers a nullable slot per capability in [PluginCapabilities]; this one fills two:
 * a reader overlay and a settings page. Keep the slots you need, delete the rest, and keep the
 * CAPABILITIES meta-data in the manifest in step with them.
 */
class TemplatePlugin : KomaKitPlugin {

    override val descriptor = PluginDescriptor(
        // Replace: a stable, unique id; the host keys the plugin's settings and trust decision on it.
        id = "rie_zel.komakit.plugin.template",
        name = "KomaKit plugin template",
        version = "0.1.0",
        description = "Draws one fixed box on every page.",
        // Keep in step with the PLATFORMS meta-data in the manifest. No Android imports in this file.
        platforms = setOf(PluginPlatform.ANDROID, PluginPlatform.DESKTOP),
    )

    private val overlay = FixedBoxOverlay()
    private val settings = TemplateSettings(overlay)

    // The constructor also has slots for provisional capabilities (tracker, browse, metadata); unused here.
    @OptIn(ProvisionalPluginApi::class)
    override val capabilities = PluginCapabilities(readerOverlay = overlay, settings = settings)
}

/** Replace the body of [processPage] with your own page analysis (OCR, translation, ...). */
private class FixedBoxOverlay : ReaderOverlayPlugin {
    @Volatile
    var enabled = true

    override suspend fun processPage(page: PageContext, image: PageImage): OverlayResult {
        if (!enabled) return OverlayResult()
        val box = OverlayBox(
            id = "${page.pageKey}:template",
            rect = NormalizedRect.of(left = 0.1f, top = 0.1f, right = 0.9f, bottom = 0.2f),
            originalText = "template",
            translatedText = "Hello from the template plugin",
        )
        return OverlayResult(boxes = listOf(box))
    }
}

/** The host renders [settingsSchema], stores the values and reports them back in [onSettingsChanged]. */
private class TemplateSettings(private val overlay: FixedBoxOverlay) : PluginSettingsProvider {
    override suspend fun settingsSchema() = SettingsSchema(
        items = listOf(
            SettingItem.Toggle(
                key = KEY_ENABLED,
                title = "Show the box",
                summary = "Turn the fixed box on or off",
                default = true,
            ),
        ),
    )

    override suspend fun onSettingsChanged(values: Map<String, SettingValue>) {
        val enabled = values[KEY_ENABLED] as? SettingValue.Bool
        overlay.enabled = enabled?.value ?: true
    }

    private companion object {
        const val KEY_ENABLED = "enabled"
    }
}
