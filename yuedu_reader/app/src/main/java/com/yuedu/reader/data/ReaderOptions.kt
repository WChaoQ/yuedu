package com.yuedu.reader.data

import androidx.compose.ui.graphics.Color
import com.yuedu.reader.R

object ReaderOptions {
    val readerThemes = listOf(
        ReaderThemeSpec(R.string.theme_light, Color(0xFFFFFFFF), Color(0xFF1F1F1F)),
        ReaderThemeSpec(R.string.theme_warm, Color(0xFFFBF0D9), Color(0xFF3C3022)),
        ReaderThemeSpec(R.string.theme_eye_care, Color(0xFFE3F0DF), Color(0xFF1B2A18)),
        ReaderThemeSpec(R.string.theme_dark, Color(0xFF131314), Color(0xFFC4C7C5))
    )

    val translateTools = listOf(R.string.translate_unset, R.string.translate_google, R.string.translate_device)
    val darkModes = listOf(R.string.dark_mode_system, R.string.theme_light, R.string.theme_dark)
}
