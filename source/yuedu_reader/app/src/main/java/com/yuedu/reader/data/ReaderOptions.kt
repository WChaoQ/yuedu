package com.yuedu.reader.data

import androidx.compose.ui.graphics.Color
import com.yuedu.reader.R
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.engine.ReaderPreferences

object ReaderOptions {
    const val FONT_SIZE_DEFAULT_SP = ReaderPreferences.DEFAULT_FONT_SIZE_SP
    const val FONT_SIZE_MIN_SP = 14
    const val FONT_SIZE_MAX_SP = 26
    const val LINE_HEIGHT_DEFAULT = ReaderPreferences.DEFAULT_LINE_HEIGHT_RATIO
    const val LINE_HEIGHT_MIN = 1.4f
    const val LINE_HEIGHT_MAX = 2.4f

    val readerThemes = listOf(
        ReaderThemeSpec(R.string.theme_system, Color(ReaderPalette.LIGHT.background), Color(ReaderPalette.LIGHT.text)),
        ReaderThemeSpec(R.string.theme_light, Color(ReaderPalette.LIGHT.background), Color(ReaderPalette.LIGHT.text)),
        ReaderThemeSpec(R.string.theme_warm, Color(ReaderPalette.WARM.background), Color(ReaderPalette.WARM.text)),
        ReaderThemeSpec(R.string.theme_dark, Color(ReaderPalette.DARK.background), Color(ReaderPalette.DARK.text))
    )

    val translateTools = listOf(R.string.translate_auto, R.string.translate_google, R.string.translate_device)
    val darkModes = listOf(R.string.dark_mode_system, R.string.theme_light, R.string.theme_dark)
}
