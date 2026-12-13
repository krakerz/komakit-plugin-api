package rie_zel.komakit.plugin.api.model

import kotlinx.serialization.Serializable
import rie_zel.komakit.plugin.api.ProvisionalPluginApi

/** A reflowable novel/EPUB chapter document passed to novel plugins for transformation or enrichment. */
@ProvisionalPluginApi
@Serializable
data class NovelDocument(
    val chapterId: Long = 0L,
    val title: String = "",
    val html: String = "",
    val css: String? = null,
    val isVertical: Boolean? = null,
    val language: String? = null,
    val epubHref: String? = null,
)
