package rie_zel.komakit.plugin.api

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import org.junit.jupiter.api.Test
import rie_zel.komakit.plugin.api.ipc.PluginJson
import rie_zel.komakit.plugin.api.model.ContentType

class DescriptorWireTest {
    private val descriptor = PluginDescriptor(
        id = "x",
        name = "X",
        version = "1.0",
        description = "d",
        capabilities = linkedSetOf(Capability.READER_OVERLAY, Capability.TRANSLATION),
        contentTypes = linkedSetOf(ContentType.MANGA, ContentType.NOVEL),
        enabledByDefault = true,
    )

    // JSON produced by PluginJson before `platforms` existed (captured from the 0.3.0 code).
    private val legacyJson =
        """{"id":"x","name":"X","version":"1.0","description":"d","apiVersion":1,""" +
            """"capabilities":["READER_OVERLAY","TRANSLATION"],"contentTypes":["manga","novel"],""" +
            """"enabledByDefault":true,"prefetchChapterPages":false}"""

    @Test
    fun `known values encode exactly as before, platforms being the only addition`() {
        val encoded = PluginJson.encodeToString(PluginDescriptor.serializer(), descriptor)
        val withoutPlatforms = JsonObject(PluginJson.parseToJsonElement(encoded).jsonObject - "platforms")
        Json.encodeToString(JsonObject.serializer(), withoutPlatforms) shouldBe legacyJson
    }

    @Test
    fun `legacy json without platforms decodes to android only`() {
        val decoded = PluginJson.decodeFromString(PluginDescriptor.serializer(), legacyJson)
        decoded.platforms shouldBe setOf(PluginPlatform.ANDROID)
        decoded.capabilities shouldBe setOf(Capability.READER_OVERLAY, Capability.TRANSLATION)
        decoded.contentTypes shouldBe setOf(ContentType.MANGA, ContentType.NOVEL)
    }

    @Test
    fun `platforms are encoded by wire name`() {
        val encoded = PluginJson.encodeToString(
            PluginDescriptor.serializer(),
            descriptor.copy(platforms = linkedSetOf(PluginPlatform.ANDROID, PluginPlatform.DESKTOP)),
        )
        PluginJson.parseToJsonElement(encoded).jsonObject["platforms"] shouldBe
            JsonArray(listOf(JsonPrimitive("android"), JsonPrimitive("desktop")))
    }

    @Test
    fun `unknown capability, content type and platform names are dropped`() {
        val json =
            """{"id":"x","name":"X","capabilities":["READER_OVERLAY","FUTURE_THING"],""" +
                """"contentTypes":["manga","comic"],"platforms":["desktop","tv"]}"""
        val decoded = PluginJson.decodeFromString(PluginDescriptor.serializer(), json)
        decoded.capabilities shouldBe setOf(Capability.READER_OVERLAY)
        decoded.contentTypes shouldBe setOf(ContentType.MANGA)
        decoded.platforms shouldBe setOf(PluginPlatform.DESKTOP)
    }

    @Test
    fun `only unknown platforms give an empty set, not the default`() {
        val json = """{"id":"x","name":"X","platforms":["tv"]}"""
        PluginJson.decodeFromString(PluginDescriptor.serializer(), json).platforms shouldBe emptySet()
    }

    @Test
    fun `malformed structure still fails`() {
        shouldThrow<SerializationException> {
            PluginJson.decodeFromString(PluginDescriptor.serializer(), """{"id":"x","name":"X","platforms":"android"}""")
        }
        shouldThrow<SerializationException> {
            PluginJson.decodeFromString(PluginDescriptor.serializer(), """{"id":"x","name":"X","capabilities":[1]}""")
        }
        shouldThrow<SerializationException> {
            PluginJson.decodeFromString(PluginDescriptor.serializer(), """{"id":"x","name":"X","capabilities":[{"a":1}]}""")
        }
    }

    @Test
    fun `fromWire finds known platforms only`() {
        PluginPlatform.fromWire("desktop") shouldBe PluginPlatform.DESKTOP
        PluginPlatform.fromWire("tv") shouldBe null
    }
}
