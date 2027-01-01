package com.yuedu.reader.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "reader_settings"
)

data class ReaderSettingsSnapshot(
    val fontSizeSp: Int = 18,
    val lineHeightRatio: Float = 1.7f,
    val themeIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val fontKey: String = "serif",
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val autoSync: Boolean = true,
    val autoDownload: Boolean = false,
    val wifiOnly: Boolean = true,
    val longPressSelect: Boolean = true,
    val volumeKeyPage: Boolean = false,
    val keepScreenOn: Boolean = true,
    val webDavUrl: String = "",
    val webDavUser: String = "",
    val deviceId: String = ""
)

/**
 * Asynchronous, atomic preferences store powered by Jetpack DataStore.
 * Replaces reader settings previously mixed into the monolithic JSON state file.
 */
class ReaderSettingsDataStore(private val context: Context) {

    val settingsFlow: Flow<ReaderSettingsSnapshot> = context.readerSettingsDataStore.data.map { prefs ->
        ReaderSettingsSnapshot(
            fontSizeSp = (prefs[KEY_FONT_SIZE_SP] ?: 18).coerceIn(12, 36),
            lineHeightRatio = (prefs[KEY_LINE_HEIGHT] ?: 1.7f).coerceIn(1.2f, 2.6f),
            themeIndex = prefs[KEY_THEME_INDEX] ?: 0,
            darkModeIndex = prefs[KEY_DARK_MODE_INDEX] ?: 0,
            fontKey = prefs[KEY_FONT_KEY] ?: "serif",
            isVerticalScroll = prefs[KEY_VERTICAL_SCROLL] ?: false,
            isDualPage = prefs[KEY_DUAL_PAGE] ?: false,
            autoSync = prefs[KEY_AUTO_SYNC] ?: true,
            autoDownload = prefs[KEY_AUTO_DOWNLOAD] ?: false,
            wifiOnly = prefs[KEY_WIFI_ONLY] ?: true,
            longPressSelect = prefs[KEY_LONG_PRESS_SELECT] ?: true,
            volumeKeyPage = prefs[KEY_VOLUME_KEY_PAGE] ?: false,
            keepScreenOn = prefs[KEY_KEEP_SCREEN_ON] ?: true,
            webDavUrl = prefs[KEY_WEBDAV_URL].orEmpty(),
            webDavUser = prefs[KEY_WEBDAV_USER].orEmpty(),
            deviceId = prefs[KEY_DEVICE_ID].orEmpty()
        )
    }

    suspend fun setFontSizeSp(value: Int) {
        context.readerSettingsDataStore.edit { it[KEY_FONT_SIZE_SP] = value.coerceIn(12, 36) }
    }

    suspend fun setLineHeightRatio(value: Float) {
        context.readerSettingsDataStore.edit { it[KEY_LINE_HEIGHT] = value.coerceIn(1.2f, 2.6f) }
    }

    suspend fun setThemeIndex(value: Int) {
        context.readerSettingsDataStore.edit { it[KEY_THEME_INDEX] = value }
    }

    suspend fun setDarkModeIndex(value: Int) {
        context.readerSettingsDataStore.edit { it[KEY_DARK_MODE_INDEX] = value }
    }

    suspend fun setFontKey(value: String) {
        context.readerSettingsDataStore.edit { it[KEY_FONT_KEY] = value }
    }

    suspend fun setVerticalScroll(value: Boolean) {
        context.readerSettingsDataStore.edit { it[KEY_VERTICAL_SCROLL] = value }
    }

    suspend fun setDualPage(value: Boolean) {
        context.readerSettingsDataStore.edit { it[KEY_DUAL_PAGE] = value }
    }

    suspend fun setWebDavAccount(url: String, user: String) {
        context.readerSettingsDataStore.edit {
            it[KEY_WEBDAV_URL] = url
            it[KEY_WEBDAV_USER] = user
        }
    }

    companion object {
        private val KEY_FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        private val KEY_LINE_HEIGHT = floatPreferencesKey("line_height_ratio")
        private val KEY_THEME_INDEX = intPreferencesKey("theme_index")
        private val KEY_DARK_MODE_INDEX = intPreferencesKey("dark_mode_index")
        private val KEY_FONT_KEY = stringPreferencesKey("font_key")
        private val KEY_VERTICAL_SCROLL = booleanPreferencesKey("vertical_scroll")
        private val KEY_DUAL_PAGE = booleanPreferencesKey("dual_page")
        private val KEY_AUTO_SYNC = booleanPreferencesKey("auto_sync")
        private val KEY_AUTO_DOWNLOAD = booleanPreferencesKey("auto_download")
        private val KEY_WIFI_ONLY = booleanPreferencesKey("wifi_only")
        private val KEY_LONG_PRESS_SELECT = booleanPreferencesKey("long_press_select")
        private val KEY_VOLUME_KEY_PAGE = booleanPreferencesKey("volume_key_page")
        private val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        private val KEY_WEBDAV_URL = stringPreferencesKey("webdav_url")
        private val KEY_WEBDAV_USER = stringPreferencesKey("webdav_user")
        private val KEY_DEVICE_ID = stringPreferencesKey("device_id")
    }
}
