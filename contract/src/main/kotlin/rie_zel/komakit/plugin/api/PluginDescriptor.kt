
package rie_zel.komakit.plugin.api

import kotlinx.serialization.Serializable
import rie_zel.komakit.plugin.api.model.ContentType

@Serializable
data class PluginDescriptor(
    val id: String,
    val name: String,
    val version: String = "",
    val description: String = "",
    val apiVersion: Int = PluginContract.API_VERSION,
    @Serializable(with = CapabilitySetSerializer::class)
    val capabilities: Set<Capability> = emptySet(),
    @Serializable(with = ContentTypeSetSerializer::class)
    val contentTypes: Set<ContentType> = setOf(ContentType.MANGA, ContentType.WEBTOON),
    val enabledByDefault: Boolean = false,
    /** When true, the host downloads/prefetches upcoming chapter pages ahead of reading. */
    val prefetchChapterPages: Boolean = false,
    /** Platforms the plugin declares support for; a plugin that declares nothing is Android only. */
    @Serializable(with = PluginPlatformSetSerializer::class)
    val platforms: Set<PluginPlatform> = setOf(PluginPlatform.ANDROID),
) {
    fun supports(contentType: ContentType): Boolean = contentType in contentTypes
}
