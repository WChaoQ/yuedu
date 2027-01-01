package com.yuedu.reader.engine

import android.graphics.Typeface
import android.graphics.fonts.Font
import android.graphics.fonts.FontFamily
import android.os.Build
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Shared thread-safe [Typeface] factory for both text measurement ([AndroidTextShaper])
 * and Canvas rendering ([DisplayListPainter]) so glyph metrics and fallback fonts always match.
 */
object TypefaceFactory {
    private val cache = ConcurrentHashMap<String, Typeface>()

    fun resolve(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SANS -> Typeface.SANS_SERIF
            ReaderPreferences.FONT_SERIF -> Typeface.SERIF
            else -> {
                val path = fontFilePath?.takeIf(String::isNotBlank) ?: return Typeface.SERIF
                cache.getOrPut(path) { loadCustomTypeface(path) }
            }
        }
    }

    private fun loadCustomTypeface(fontFilePath: String): Typeface {
        return runCatching {
            val file = File(fontFilePath)
            if (!file.exists()) return@runCatching Typeface.SERIF
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val userFont = Font.Builder(file).build()
                val userFamily = FontFamily.Builder(userFont).build()
                Typeface.CustomFallbackBuilder(userFamily)
                    .setSystemFallback("serif")
                    .build()
            } else {
                Typeface.createFromFile(file)
            }
        }.getOrDefault(Typeface.SERIF)
    }

    fun clearCache() {
        cache.clear()
    }
}
