package com.yuedu.reader.engine

import kotlin.math.pow

/** Semantic color roles shared between layout display lists, Compose UI, and Android Canvas painter. */
enum class ColorRole {
    BACKGROUND,
    TEXT,
    TEXT_SECONDARY,
    LINK,
    SELECTION,
    HANDLE,
    CODE_BACKGROUND,
    RULE,
    TABLE_HEADER,
    PLACEHOLDER
}

/**
 * Color token stored inside immutable [DrawItem] display lists so theme changes
 * only require repainting without re-paginating or clearing layout caches.
 */
sealed interface InkColor {
    data class Role(val role: ColorRole) : InkColor
    data class Book(val argb: Long, val on: Long? = null) : InkColor
}

/**
 * Single source of truth for reading theme palettes (zero Compose dependencies).
 */
data class ReaderPalette(
    val id: String,
    val isDark: Boolean,
    val background: Int,
    val text: Int,
    val textSecondary: Int,
    val link: Int,
    val selection: Int,
    val handle: Int,
    val codeBackground: Int,
    val rule: Int,
    val tableHeader: Int,
    val placeholder: Int
) {
    fun colorFor(role: ColorRole): Int = when (role) {
        ColorRole.BACKGROUND -> background
        ColorRole.TEXT -> text
        ColorRole.TEXT_SECONDARY -> textSecondary
        ColorRole.LINK -> link
        ColorRole.SELECTION -> selection
        ColorRole.HANDLE -> handle
        ColorRole.CODE_BACKGROUND -> codeBackground
        ColorRole.RULE -> rule
        ColorRole.TABLE_HEADER -> tableHeader
        ColorRole.PLACEHOLDER -> placeholder
    }

    /**
     * Resolves an [InkColor] against this palette:
     * - [InkColor.Role] always maps directly to the semantic palette entry.
     * - [InkColor.Book] keeps the original book color on light themes.
     *   On dark / eye-care themes, only adjusts when contrast against its actual background
     *   ([InkColor.Book.on] or this palette's [background]) is below 4.5:1.
     */
    fun adaptBackgroundForTheme(bgArgb: Long): Long {
        if (!isDark) return bgArgb
        val a = (bgArgb shr 24) and 0xFF
        if (a < 0x10L) return bgArgb
        if (!isLightColor(bgArgb) && relativeLuminance(bgArgb) <= 0.35) return bgArgb
        // Darken light author backgrounds consistently on dark theme instead of dropping them,
        // keeping a subtle tinted dark surface so card boundaries remain legible.
        val r = ((bgArgb shr 16) and 0xFF).toInt()
        val g = ((bgArgb shr 8) and 0xFF).toInt()
        val b = (bgArgb and 0xFF).toInt()
        val baseR = 0x24
        val baseG = 0x24
        val baseB = 0x28
        val nr = (baseR + (r - baseR) * 0.16f).toInt().coerceIn(0, 255)
        val ng = (baseG + (g - baseG) * 0.16f).toInt().coerceIn(0, 255)
        val nb = (baseB + (b - baseB) * 0.16f).toInt().coerceIn(0, 255)
        val outA = maxOf(a, 0xE6L)
        return (outA shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
    }

    fun resolve(ink: InkColor, isForeground: Boolean = true): Int = when (ink) {
        is InkColor.Role -> colorFor(ink.role)
        is InkColor.Book -> {
            if (!isForeground) {
                adaptBackgroundForTheme(ink.argb).toInt()
            } else {
                // Pair foreground with the ACTUAL adapted background on ALL themes.
                val effectiveBg = ink.on?.let { adaptBackgroundForTheme(it) }
                    ?: (background.toLong() and 0xFFFFFFFFL)
                // Near-black body text on default background adopts the theme text color.
                if (ink.on == null && StylePolicy.isNearBlack(ink.argb)) {
                    text
                } else {
                    val fgCandidate = if (StylePolicy.isNearBlack(ink.argb) && isDark) {
                        text.toLong() and 0xFFFFFFFFL
                    } else {
                        ink.argb
                    }
                    adaptForContrast(fgCandidate, text.toLong() and 0xFFFFFFFFL, effectiveBg).toInt()
                }
            }
        }
    }

    companion object {
        val LIGHT = ReaderPalette(
            id = "light",
            isDark = false,
            background = 0xFFFFFFFF.toInt(),
            text = 0xFF1F1F1F.toInt(),
            textSecondary = 0xFF444746.toInt(),
            link = 0xFF0B57D0.toInt(),
            selection = 0x3D0B57D0.toInt(),
            handle = 0xFF0B57D0.toInt(),
            codeBackground = 0x101F1F1F.toInt(),
            rule = 0x381F1F1F.toInt(),
            tableHeader = 0x121F1F1F.toInt(),
            placeholder = 0xFF757575.toInt()
        )

        val WARM = ReaderPalette(
            id = "warm",
            isDark = false,
            background = 0xFFFBF0D9.toInt(),
            text = 0xFF3C3022.toInt(),
            textSecondary = 0xFF5E4E3B.toInt(),
            link = 0xFF0B57D0.toInt(),
            selection = 0x3D0B57D0.toInt(),
            handle = 0xFF0B57D0.toInt(),
            codeBackground = 0x123C3022.toInt(),
            rule = 0x383C3022.toInt(),
            tableHeader = 0x143C3022.toInt(),
            placeholder = 0xFF7A6A56.toInt()
        )

        val EYE_CARE = ReaderPalette(
            id = "eye_care",
            isDark = false,
            background = 0xFFE3F0DF.toInt(),
            text = 0xFF1B2A18.toInt(),
            textSecondary = 0xFF3B4D37.toInt(),
            link = 0xFF0B57D0.toInt(),
            selection = 0x3D0B57D0.toInt(),
            handle = 0xFF0B57D0.toInt(),
            codeBackground = 0x121B2A18.toInt(),
            rule = 0x381B2A18.toInt(),
            tableHeader = 0x141B2A18.toInt(),
            placeholder = 0xFF5F705B.toInt()
        )

        val DARK = ReaderPalette(
            id = "dark",
            isDark = true,
            background = 0xFF131314.toInt(),
            text = 0xFFE3E3E3.toInt(),
            textSecondary = 0xFFC4C7C5.toInt(),
            link = 0xFFA8C7FA.toInt(),
            selection = 0x52A8C7FA.toInt(),
            handle = 0xFFA8C7FA.toInt(),
            codeBackground = 0x1AE3E3E3.toInt(),
            rule = 0x38E3E3E3.toInt(),
            tableHeader = 0x14E3E3E3.toInt(),
            placeholder = 0xFF9AA0A6.toInt()
        )

        // Index mapping matches ReaderOptions.readerThemes: 0=系统(跟随深浅模式), 1=浅色, 2=暖色, 3=深色
        val ALL: List<ReaderPalette> = listOf(LIGHT, LIGHT, WARM, DARK)

        fun forIndex(themeIndex: Int): ReaderPalette = ALL.getOrElse(themeIndex) { LIGHT }

        /**
         * Single authoritative function determining effective dark mode and reader theme index
         * from (readerThemeIndex, darkModeSetting, isSystemDark).
         * - darkModeSetting: 0 = follow system, 1 = force light, 2 = force dark.
         */
        fun resolveEffectiveDark(darkModeSetting: Int, isSystemDark: Boolean): Boolean = when (darkModeSetting) {
            1 -> false
            2 -> true
            else -> isSystemDark
        }

        fun resolveEffectiveThemeIndex(
            readerThemeIndex: Int,
            darkModeSetting: Int,
            isSystemDark: Boolean
        ): Int {
            val isDark = resolveEffectiveDark(darkModeSetting, isSystemDark)
            return if (readerThemeIndex == 0) {
                if (isDark) 3 else 1
            } else {
                readerThemeIndex.coerceIn(1, ALL.lastIndex)
            }
        }

        fun isLightColor(argb: Long): Boolean {
            val r = ((argb shr 16) and 0xFF).toInt()
            val g = ((argb shr 8) and 0xFF).toInt()
            val b = (argb and 0xFF).toInt()
            return (0.299 * r + 0.587 * g + 0.114 * b) > 200
        }

        fun relativeLuminance(argb: Long): Double {
            fun ch(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
            }
            val r = ((argb shr 16) and 0xFF).toInt()
            val g = ((argb shr 8) and 0xFF).toInt()
            val b = (argb and 0xFF).toInt()
            return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)
        }

        fun contrastRatio(l1: Double, l2: Double): Double {
            val lighter = maxOf(l1, l2)
            val darker = minOf(l1, l2)
            return (lighter + 0.05) / (darker + 0.05)
        }

        /**
         * Adjusts [fgArgb] toward [fallbackFgArgb] only when contrast ratio against [bgArgb]
         * is below 4.5:1. Preserves readable colors verbatim (including white text on dark backgrounds).
         */
        fun adaptForContrast(fgArgb: Long, fallbackFgArgb: Long, bgArgb: Long): Long {
            val bgLum = relativeLuminance(bgArgb)
            val fgLum = relativeLuminance(fgArgb)
            if (contrastRatio(fgLum, bgLum) >= 4.5) return fgArgb

            val a = (fgArgb shr 24) and 0xFF
            val r = ((fgArgb shr 16) and 0xFF).toInt()
            val g = ((fgArgb shr 8) and 0xFF).toInt()
            val b = (fgArgb and 0xFF).toInt()
            val targetR = ((fallbackFgArgb shr 16) and 0xFF).toInt()
            val targetG = ((fallbackFgArgb shr 8) and 0xFF).toInt()
            val targetB = (fallbackFgArgb and 0xFF).toInt()

            var mix = 0.2f
            while (mix <= 1.0f) {
                val nr = (r + (targetR - r) * mix).toInt().coerceIn(0, 255)
                val ng = (g + (targetG - g) * mix).toInt().coerceIn(0, 255)
                val nb = (b + (targetB - b) * mix).toInt().coerceIn(0, 255)
                val candidate = (a shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
                if (contrastRatio(relativeLuminance(candidate), bgLum) >= 4.5) {
                    return candidate
                }
                mix += 0.15f
            }
            return fallbackFgArgb
        }
    }
}
