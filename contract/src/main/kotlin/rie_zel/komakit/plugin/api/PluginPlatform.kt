package rie_zel.komakit.plugin.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** A platform a plugin declares that it runs on; see [PluginContract.META_PLATFORMS]. */
@Serializable
enum class PluginPlatform(val wireName: String) {
    @SerialName("android")
    ANDROID("android"),

    @SerialName("desktop")
    DESKTOP("desktop"),
    ;

    companion object {
        fun fromWire(name: String): PluginPlatform? = entries.firstOrNull { it.wireName == name }
    }
}
