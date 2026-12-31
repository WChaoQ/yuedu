package com.yuedu.reader.data

import androidx.compose.ui.graphics.Color
import com.yuedu.reader.R
import com.yuedu.reader.engine.ReaderPalette

object ReaderOptions {
    val readerThemes = listOf(
        ReaderThemeSpec(R.string.theme_light, Color(ReaderPalette.LIGHT.background), Color(ReaderPalette.LIGHT.text)),
        ReaderThemeSpec(R.string.theme_warm, Color(ReaderPalette.WARM.background), Color(ReaderPalette.WARM.text)),
        ReaderThemeSpec(R.string.theme_eye_care, Color(ReaderPalette.EYE_CARE.background), Color(ReaderPalette.EYE_CARE.text)),
        ReaderThemeSpec(R.string.theme_dark, Color(ReaderPalette.DARK.background), Color(ReaderPalette.DARK.text))
    )

    val translateTools = listOf(R.string.translate_auto, R.string.translate_google, R.string.translate_device)
    val darkModes = listOf(R.string.dark_mode_system, R.string.theme_light, R.string.theme_dark)
}
