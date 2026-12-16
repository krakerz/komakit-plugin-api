package rie_zel.komakit.plugin.api.capability

import rie_zel.komakit.plugin.api.ProvisionalPluginApi
import rie_zel.komakit.plugin.api.model.ContentType
import rie_zel.komakit.plugin.api.model.PageContext
import rie_zel.komakit.plugin.api.model.PageImage
import rie_zel.komakit.plugin.api.model.PageTransformResult
import rie_zel.komakit.plugin.api.model.ReaderRenderConfig

/** Supplies reader render/display tweaks or per-page image transformations. */
@ProvisionalPluginApi
interface ReaderRenderPlugin {
    suspend fun renderConfig(contentType: ContentType): ReaderRenderConfig

    /** Returns transformed image bytes, or null to keep the original page unchanged. */
    suspend fun transformPage(page: PageContext, image: PageImage): PageTransformResult? = null
}
