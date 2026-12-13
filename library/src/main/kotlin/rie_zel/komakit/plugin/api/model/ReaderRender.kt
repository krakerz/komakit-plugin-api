package rie_zel.komakit.plugin.api.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import rie_zel.komakit.plugin.api.ProvisionalPluginApi

/** Declarative reader rendering and layout tweaks requested by a plugin. */
@ProvisionalPluginApi
@Serializable
data class ReaderRenderConfig(
    val invertColors: Boolean = false,
    val grayscale: Boolean = false,
    val contrast: Float = 1f,
    val brightness: Float = 0f,
    val cropBorders: Boolean = false,
    val customCss: String? = null,
)

/** Optional transformed page image returned out-of-band over the binder pipe. */
@ProvisionalPluginApi
@Serializable
data class PageTransformResult(
    val mimeType: String = "image/png",
    @Transient val payload: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PageTransformResult) return false
        return mimeType == other.mimeType && payload.contentEquals(other.payload)
    }

    override fun hashCode(): Int = 31 * mimeType.hashCode() + (payload?.contentHashCode() ?: 0)
}
