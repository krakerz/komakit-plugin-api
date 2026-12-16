@file:OptIn(ProvisionalPluginApi::class)

package rie_zel.komakit.plugin.api.ipc

import android.content.Context
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.mockk
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import rie_zel.komakit.plugin.api.KomaKitPlugin
import rie_zel.komakit.plugin.api.PluginCapabilities
import rie_zel.komakit.plugin.api.PluginContext
import rie_zel.komakit.plugin.api.PluginContract
import rie_zel.komakit.plugin.api.PluginDescriptor
import rie_zel.komakit.plugin.api.PluginPlatform
import rie_zel.komakit.plugin.api.ProvisionalPluginApi

private fun plugin(id: String) = object : KomaKitPlugin {
    override val descriptor = PluginDescriptor(id = id, name = id)
    override val capabilities = PluginCapabilities()
}

private val appContext = mockk<Context>(relaxed = true)

private abstract class TestService : KomaKitPluginService() {
    override fun getApplicationContext(): Context = appContext

    fun describeViaBinder(): String = (onBind(null) as IKomaKitPluginService).describe()
}

class KomaKitPluginServiceTest {
    private val platformKey = PluginContract.SYSTEM_PROPERTY_PLATFORM
    private val originalPlatform: String? = System.getProperty(platformKey)

    @AfterEach
    fun restoreProperty() {
        if (originalPlatform == null) System.clearProperty(platformKey) else System.setProperty(platformKey, originalPlatform)
    }

    @Test
    fun `old style service overriding only createPlugin works`() {
        val service = object : TestService() {
            override fun createPlugin(): KomaKitPlugin = plugin("old")
        }
        service.describeViaBinder() shouldBe describeJson(plugin("old"))
    }

    @Test
    fun `new style service gets a context`() {
        var received: PluginContext? = null
        val service = object : TestService() {
            override fun createPlugin(context: PluginContext): KomaKitPlugin {
                received = context
                return plugin("new")
            }
        }
        service.describeViaBinder() shouldBe describeJson(plugin("new"))
        received!!.hostApiVersion shouldBe PluginContract.API_VERSION
    }

    @Test
    fun `overriding neither gives the clear error`() {
        val service = object : TestService() {}
        val e = shouldThrow<IllegalStateException> { service.describeViaBinder() }
        e.message shouldBe "Override createPlugin(context) or createPlugin()"
    }

    @Test
    fun `platform is android by default and desktop when the host sets the property`() {
        var captured: PluginContext? = null
        val service = object : TestService() {
            override fun createPlugin(context: PluginContext): KomaKitPlugin {
                captured = context
                return plugin("p")
            }
        }
        System.clearProperty(platformKey)
        service.describeViaBinder()
        val context = captured!!
        context.platform shouldBe PluginPlatform.ANDROID
        System.setProperty(platformKey, "desktop")
        context.platform shouldBe PluginPlatform.DESKTOP
        System.setProperty(platformKey, "something-else")
        context.platform shouldBe PluginPlatform.ANDROID
    }

    private fun describeJson(plugin: KomaKitPlugin): String = PluginCallDispatcher(plugin).describeJson()
}
