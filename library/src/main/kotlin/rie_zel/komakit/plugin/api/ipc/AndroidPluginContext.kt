package rie_zel.komakit.plugin.api.ipc

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import rie_zel.komakit.plugin.api.PluginBitmap
import rie_zel.komakit.plugin.api.PluginContext
import rie_zel.komakit.plugin.api.PluginContract
import rie_zel.komakit.plugin.api.PluginImageFormat
import rie_zel.komakit.plugin.api.PluginImages
import rie_zel.komakit.plugin.api.PluginLogger
import rie_zel.komakit.plugin.api.PluginPlatform
import rie_zel.komakit.plugin.api.PluginStorage
import rie_zel.komakit.plugin.api.ProvisionalPluginApi
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * [PluginContext] on top of Android. Only common Android calls are used on purpose: the desktop host runs this
 * same class on its Android compatibility layer, and tells it so with [PluginContract.SYSTEM_PROPERTY_PLATFORM].
 */
@OptIn(ProvisionalPluginApi::class)
internal class AndroidPluginContext(private val context: Context) : PluginContext {
    override val platform: PluginPlatform
        get() = if (System.getProperty(PluginContract.SYSTEM_PROPERTY_PLATFORM) == PLATFORM_DESKTOP) {
            PluginPlatform.DESKTOP
        } else {
            PluginPlatform.ANDROID
        }

    override val hostApiVersion: Int = PluginContract.API_VERSION

    override val filesDir: File get() = context.filesDir

    override val cacheDir: File get() = context.cacheDir

    override val storage: PluginStorage by lazy { SharedPreferencesStorage(context) }

    override val images: PluginImages = AndroidImages

    override val log: PluginLogger = AndroidLogger

    private companion object {
        const val PLATFORM_DESKTOP = "desktop"
    }
}

@OptIn(ProvisionalPluginApi::class)
private class SharedPreferencesStorage(context: Context) : PluginStorage {
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }

    override fun keys(): Set<String> = prefs.all.keys.toSet()

    private companion object {
        const val PREFS_NAME = "komakit_plugin_storage"
    }
}

@OptIn(ProvisionalPluginApi::class)
private object AndroidImages : PluginImages {
    override fun decode(bytes: ByteArray, sampleSize: Int): PluginBitmap? {
        require(sampleSize >= 1) { "sampleSize must be at least 1, was $sampleSize" }
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.let(::AndroidBitmap)
    }

    override fun fromPixels(width: Int, height: Int, argb: IntArray): PluginBitmap {
        require(width > 0 && height > 0) { "Size must be positive: ${width}x$height" }
        require(argb.size.toLong() == width.toLong() * height) {
            "Expected ${width.toLong() * height} pixels for ${width}x$height, got ${argb.size}"
        }
        // ARGB_8888 with setPixels keeps alpha; the colors are treated as non-premultiplied.
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(argb, 0, width, 0, 0, width, height)
        return AndroidBitmap(bitmap)
    }
}

@OptIn(ProvisionalPluginApi::class)
private class AndroidBitmap(bitmap: Bitmap) : PluginBitmap {
    @Volatile
    private var bitmap: Bitmap? = bitmap

    private val live: Bitmap get() = bitmap ?: throw IllegalStateException("Bitmap is closed")

    override val width: Int get() = live.width

    override val height: Int get() = live.height

    override fun crop(x: Int, y: Int, width: Int, height: Int): PluginBitmap {
        val src = live
        require(width > 0 && height > 0) { "Size must be positive: ${width}x$height" }
        require(x >= 0 && y >= 0 && x <= src.width - width && y <= src.height - height) {
            "Region $x,$y ${width}x$height is outside ${src.width}x${src.height}"
        }
        return AndroidBitmap(src.independent(Bitmap.createBitmap(src, x, y, width, height)))
    }

    override fun scale(width: Int, height: Int): PluginBitmap {
        val src = live
        require(width > 0 && height > 0) { "Size must be positive: ${width}x$height" }
        return AndroidBitmap(src.independent(Bitmap.createScaledBitmap(src, width, height, true)))
    }

    override fun pixels(): IntArray {
        val src = live
        // getPixels returns non-premultiplied ARGB.
        return IntArray(src.width * src.height).also { src.getPixels(it, 0, src.width, 0, 0, src.width, src.height) }
    }

    override fun encode(format: PluginImageFormat, quality: Int): ByteArray {
        require(quality in 0..100) { "quality must be 0-100, was $quality" }
        val androidFormat = when (format) {
            PluginImageFormat.PNG -> Bitmap.CompressFormat.PNG
            PluginImageFormat.JPEG -> Bitmap.CompressFormat.JPEG
        }
        val out = ByteArrayOutputStream()
        check(live.compress(androidFormat, quality, out)) { "Could not encode the bitmap as $format" }
        return out.toByteArray()
    }

    override fun close() {
        bitmap?.recycle()
        bitmap = null
    }

    /** createBitmap/createScaledBitmap may return the source itself; closing it would recycle both. */
    private fun Bitmap.independent(result: Bitmap): Bitmap =
        if (result === this) {
            result.copy(result.config ?: Bitmap.Config.ARGB_8888, true) ?: error("Could not copy the bitmap")
        } else {
            result
        }
}

@OptIn(ProvisionalPluginApi::class)
private object AndroidLogger : PluginLogger {
    private const val TAG = "KomaKitPlugin"

    override fun debug(message: String, throwable: Throwable?) {
        if (throwable == null) Log.d(TAG, message) else Log.d(TAG, message, throwable)
    }

    override fun warn(message: String, throwable: Throwable?) {
        if (throwable == null) Log.w(TAG, message) else Log.w(TAG, message, throwable)
    }

    override fun error(message: String, throwable: Throwable?) {
        if (throwable == null) Log.e(TAG, message) else Log.e(TAG, message, throwable)
    }
}
