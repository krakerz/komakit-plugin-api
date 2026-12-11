package rie_zel.komakit.plugin.template

import rie_zel.komakit.plugin.api.KomaKitPlugin
import rie_zel.komakit.plugin.api.ipc.KomaKitPluginService

/**
 * The service the host binds to. Replace [TemplatePlugin] with your own plugin; everything else
 * (IPC, threading, caller check) is handled by [KomaKitPluginService].
 */
class TemplatePluginService : KomaKitPluginService() {
    override fun createPlugin(): KomaKitPlugin = TemplatePlugin()
}
