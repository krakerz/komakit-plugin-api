package rie_zel.komakit.plugin.api

import java.io.File

/**
 * What a plugin gets from its host instead of reaching for Android's `Context`, so the same plugin code runs on
 * every platform. Created by the platform adapter and passed to the plugin factory.
 *
 * Ownership: everything handed out here is owned by the caller who receives it. In particular every
 * [PluginBitmap] must be closed by whoever holds it. Invalid arguments throw [IllegalArgumentException].
 */
@ProvisionalPluginApi
interface PluginContext {
    val platform: PluginPlatform

    /**
     * The API version the adapter was built with. It is informational and is not negotiated with the host
     * (see [PluginContract.API_VERSION] for the wire version that is).
     */
    val hostApiVersion: Int

    /** Private, persistent directory of the plugin. */
    val filesDir: File

    /** Private directory the system may clear when space is low. */
    val cacheDir: File

    val storage: PluginStorage
    val images: PluginImages
    val log: PluginLogger
}

/** Small persistent key/value store private to the plugin. Safe to use from any thread. */
@ProvisionalPluginApi
interface PluginStorage {
    fun getString(key: String): String?

    fun putString(key: String, value: String)

    fun remove(key: String)

    fun keys(): Set<String>
}

/** Image decoding and creation. Every returned [PluginBitmap] is owned, and must be closed, by the caller. */
@ProvisionalPluginApi
interface PluginImages {
    /**
     * Decodes [bytes], subsampled by [sampleSize] (a value of 4 gives a quarter of the width and height).
     * Returns null when [bytes] is not an image.
     *
     * @throws IllegalArgumentException when [sampleSize] is below 1
     */
    fun decode(bytes: ByteArray, sampleSize: Int = 1): PluginBitmap?

    /**
     * Creates a bitmap from non-premultiplied ARGB pixels (`0xAARRGGBB`, row by row); alpha is kept.
     *
     * @throws IllegalArgumentException when a dimension is not positive or `argb.size != width * height`
     */
    fun fromPixels(width: Int, height: Int, argb: IntArray): PluginBitmap
}

@ProvisionalPluginApi
enum class PluginImageFormat { PNG, JPEG }

/** A raster image. Closing releases its memory; using it afterwards throws [IllegalStateException]. */
@ProvisionalPluginApi
interface PluginBitmap : AutoCloseable {
    val width: Int
    val height: Int

    /**
     * A new bitmap with the given region. The result is independent of this one: closing either leaves the
     * other usable, even when the region covers the whole image.
     *
     * @throws IllegalArgumentException when the region is empty or not inside the bitmap
     */
    fun crop(x: Int, y: Int, width: Int, height: Int): PluginBitmap

    /**
     * A new bitmap of the given size, independent of this one as for [crop].
     *
     * @throws IllegalArgumentException when a dimension is not positive
     */
    fun scale(width: Int, height: Int): PluginBitmap

    /** All pixels as non-premultiplied ARGB (`0xAARRGGBB`), row by row. */
    fun pixels(): IntArray

    /** [quality] is 0-100 and is ignored for [PluginImageFormat.PNG]. */
    fun encode(format: PluginImageFormat, quality: Int = 90): ByteArray

    override fun close()
}

@ProvisionalPluginApi
interface PluginLogger {
    fun debug(message: String, throwable: Throwable? = null)

    fun warn(message: String, throwable: Throwable? = null)

    fun error(message: String, throwable: Throwable? = null)
}
