package com.yuedu.reader.engine

import android.content.Context
import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily
import android.os.Build
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Shared thread-safe [Typeface] factory for both text measurement ([AndroidTextShaper])
 * and Canvas rendering ([DisplayListPainter]) so glyph metrics and fallback fonts always match.
 */
object TypefaceFactory {
    private val cache = ConcurrentHashMap<String, Typeface>()
    private val builtInFonts = ConcurrentHashMap<String, Pair<android.content.res.Resources, Int>>()

    fun registerBuiltInFont(context: Context, fontKey: String, @FontRes fontRes: Int) {
        builtInFonts[fontKey] = context.applicationContext.resources to fontRes
        cache.remove("builtin:$fontKey")
    }

    fun resolve(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SYSTEM -> Typeface.DEFAULT
            ReaderPreferences.FONT_SOURCE_HAN_SERIF -> {
                val cacheKey = "builtin:$fontKey"
                cache.getOrPut(cacheKey) {
                    val (resources, fontRes) = builtInFonts[fontKey]
                        ?: error("Built-in typeface is not registered: $fontKey")
                    ResourcesCompat.getFont(resources, fontRes)
                        ?: error("Unable to load built-in typeface: $fontKey")
                }
            }
            else -> {
                val path = fontFilePath?.takeIf(String::isNotBlank) ?: return Typeface.DEFAULT
                cache.getOrPut(path) { loadCustomTypeface(path) }
            }
        }
    }

    private fun loadCustomTypeface(fontFilePath: String): Typeface {
        return runCatching {
            val file = File(fontFilePath)
            if (!file.exists()) return@runCatching Typeface.DEFAULT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val userFont = Font.Builder(file).build()
                val userFamily = FontFamily.Builder(userFont).build()
                Typeface.CustomFallbackBuilder(userFamily)
                    .setSystemFallback("serif")
                    .build()
            } else {
                Typeface.createFromFile(file)
            }
        }.getOrDefault(Typeface.DEFAULT)
    }

    fun clearCache() {
        cache.clear()
    }
}
