package rie_zel.komakit.plugin.api

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.SetSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import rie_zel.komakit.plugin.api.model.ContentType

/**
 * Encodes exactly like the plain set serializer, but when decoding drops names this version does not know
 * (a newer plugin may declare a capability or platform an older host has never heard of). Only unknown names
 * are dropped: anything that is not an array of strings still fails.
 */
internal open class TolerantSetSerializer<E : Enum<E>>(
    private val element: KSerializer<E>,
) : KSerializer<Set<E>> {
    private val delegate = SetSerializer(element)

    override val descriptor: SerialDescriptor = delegate.descriptor

    override fun serialize(encoder: Encoder, value: Set<E>) = delegate.serialize(encoder, value)

    override fun deserialize(decoder: Decoder): Set<E> {
        val json = (decoder as? JsonDecoder) ?: return delegate.deserialize(decoder)
        val array = json.decodeJsonElement() as? JsonArray
            ?: throw SerializationException("Expected a JSON array")
        return buildSet {
            for (item in array) {
                if (item !is JsonPrimitive || !item.isString) throw SerializationException("Expected a name, got $item")
                try {
                    add(json.json.decodeFromJsonElement(element, item))
                } catch (_: SerializationException) {
                    // Unknown name: ignored.
                }
            }
        }
    }
}

internal object CapabilitySetSerializer : TolerantSetSerializer<Capability>(serializer<Capability>())

internal object ContentTypeSetSerializer : TolerantSetSerializer<ContentType>(serializer<ContentType>())

internal object PluginPlatformSetSerializer : TolerantSetSerializer<PluginPlatform>(serializer<PluginPlatform>())
