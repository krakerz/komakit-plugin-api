package rie_zel.komakit.plugin.api.capability

import rie_zel.komakit.plugin.api.ProvisionalPluginApi
import rie_zel.komakit.plugin.api.model.NovelDocument

/** Transforms or enriches reflowable novel/EPUB documents before display. */
@ProvisionalPluginApi
interface NovelReaderPlugin {
    /** Returns a replacement document, or null to leave [document] unchanged. */
    suspend fun processDocument(document: NovelDocument): NovelDocument? = null
}
