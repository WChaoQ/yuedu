package com.yuedu.reader.ui.screens

import android.os.Build
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.SwitchSettingKey
import com.yuedu.reader.ui.theme.ReaderFontSans
import com.yuedu.reader.ui.theme.ReaderFontSerif
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.err
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.mid
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val (_, syncColor, _) = syncIndicatorVisual(uiState.syncStatus)
    val syncStatusText = when (uiState.syncStatus) {
        SyncStatus.OK -> stringResource(R.string.sync_status_success, stringResource(uiState.syncAtTextRes))
        SyncStatus.SYNCING -> stringResource(R.string.sync_status_syncing)
        SyncStatus.OFFLINE -> stringResource(R.string.sync_error_offline)
        SyncStatus.AUTH_EXPIRED -> stringResource(R.string.sync_error_webdav_auth)
        SyncStatus.VERSION_OLD -> stringResource(R.string.sync_error_version_old)
        SyncStatus.UNSET -> stringResource(R.string.sync_not_enabled)
    }

    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (uiState.fromReadingToSettings) {
                IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back_to_reading), tint = c.on)
                }
            }
            Text(stringResource(R.string.nav_settings), fontSize = 22.sp, color = c.on, modifier = Modifier.padding(start = 12.dp))
        }
        Column(modifier = Modifier.weight(1f).widthIn(max = 640.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).padding(bottom = 96.dp)) {
            if (uiState.hasAccount) {
                val initial = uiState.webDavForm.user.firstOrNull()?.uppercase() ?: "W"
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = c.mid),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            Modifier.weight(1f).clickable { actions.dispatch(ReaderAction.PushScreen(Screen.WEBDAV_FORM)) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(Modifier.size(40.dp), shape = CircleShape, color = c.pri, contentColor = c.onPri) {
                                Box(contentAlignment = Alignment.Center) { Text(initial, color = c.onPri, fontWeight = FontWeight.Medium) }
                            }
                            Column {
                                Text(uiState.webDavForm.user, fontSize = 16.sp, color = c.on)
                                Text(syncStatusText, fontSize = 14.sp, color = syncColor)
                                Text(stringResource(R.string.provider_webdav), fontSize = 12.sp, color = c.variant)
                            }
                        }
                        IconButton(onClick = { actions.dispatch(ReaderAction.SyncNow) }) {
                            Icon(Icons.Default.Sync, stringResource(R.string.sync_now), tint = c.onSc)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                    if (uiState.syncStatus in listOf(SyncStatus.AUTH_EXPIRED, SyncStatus.VERSION_OLD, SyncStatus.OFFLINE)) {
                        val fixRes = when (uiState.syncStatus) {
                            SyncStatus.AUTH_EXPIRED -> R.string.sync_action_change_password
                            SyncStatus.OFFLINE -> R.string.retry
                            else -> R.string.sync_action_check_updates
                        }
                        TextButton(onClick = {
                            when (uiState.syncStatus) {
                                SyncStatus.AUTH_EXPIRED -> actions.dispatch(ReaderAction.PushScreen(Screen.WEBDAV_FORM))
                                SyncStatus.OFFLINE -> actions.dispatch(ReaderAction.SyncNow)
                                else -> actions.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.open_app_store))
                            }
                        }) { Text(stringResource(fixRes), color = c.pri) }
                    }
                    TextButton(onClick = { actions.dispatch(ReaderAction.SetOverlay(OverlayState.LogoutConfirm)) }) {
                        Text(stringResource(R.string.logout_sync), color = c.pri)
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = c.mid),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.CloudOff, null, tint = c.variant)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.sync_not_enabled), fontSize = 16.sp, color = c.on)
                            Text(stringResource(R.string.sync_share_devices), fontSize = 14.sp, color = c.variant)
                        }
                        Button(
                            onClick = { actions.dispatch(ReaderAction.PushScreen(Screen.WEBDAV_FORM)) },
                            shape = MaterialTheme.shapes.large,
                            colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                            modifier = Modifier.height(40.dp)
                        ) { Text(stringResource(R.string.sync_setup), fontSize = 14.sp) }
                    }
                }
            }

            GroupHeader(stringResource(R.string.settings_sync))
            SwitchRow(stringResource(R.string.setting_auto_sync), stringResource(R.string.setting_auto_sync_description), uiState.switches.autoSync) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.AUTO_SYNC, !uiState.switches.autoSync))
            }
            SwitchRow(stringResource(R.string.setting_auto_download), stringResource(R.string.setting_auto_download_description), uiState.switches.autoDownload) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.AUTO_DOWNLOAD, !uiState.switches.autoDownload))
            }
            SwitchRow(stringResource(R.string.setting_wifi_only), stringResource(R.string.setting_save_mobile_data), uiState.switches.wifiOnly) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.WIFI_ONLY, !uiState.switches.wifiOnly))
            }

            GroupHeader(stringResource(R.string.settings_appearance))
            PickRow(stringResource(R.string.setting_dark_mode), stringResource(uiState.darkModes[uiState.darkModeIndex])) {
                actions.dispatch(ReaderAction.OpenRadioPicker("dark"))
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SwitchRow(stringResource(R.string.setting_dynamic_color), stringResource(R.string.setting_dynamic_color_description), uiState.switches.useDynamicColor) {
                    actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.DYNAMIC_COLOR, !uiState.switches.useDynamicColor))
                }
            }

            GroupHeader(stringResource(R.string.settings_reading))
            SwitchRow(stringResource(R.string.setting_long_press_select), stringResource(R.string.setting_long_press_select_description), uiState.switches.longPressSelect) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.LONG_PRESS_SELECT, !uiState.switches.longPressSelect))
            }
            SwitchRow(stringResource(R.string.setting_volume_page), stringResource(R.string.setting_volume_page_description), uiState.switches.volumeKeyPage) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.VOLUME_KEY_PAGE, !uiState.switches.volumeKeyPage))
            }
            SwitchRow(stringResource(R.string.setting_keep_screen_on), stringResource(R.string.setting_keep_screen_on_description), uiState.switches.keepScreenOn) {
                actions.dispatch(ReaderAction.SetSwitch(SwitchSettingKey.KEEP_SCREEN_ON, !uiState.switches.keepScreenOn))
            }

            GroupHeader(stringResource(R.string.settings_translation))
            PickRow(stringResource(R.string.setting_translate_tool), stringResource(uiState.translateTools[uiState.translateToolIndex])) {
                actions.dispatch(ReaderAction.OpenRadioPicker("tr"))
            }

            GroupHeader(stringResource(R.string.settings_fonts))
            val fontDesc = if (uiState.importedFonts.isNotEmpty()) {
                stringResource(R.string.font_imported_count, uiState.importedFonts.size)
            } else {
                stringResource(R.string.font_not_imported)
            }
            LinkRow(stringResource(R.string.font_management_import), fontDesc) {
                actions.dispatch(ReaderAction.PushScreen(Screen.FONTS))
            }
        }
    }
}

@Composable private fun GroupHeader(title: String) {
    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp))
}
@Composable private fun SwitchRow(name: String, desc: String, checked: Boolean, onToggle: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() }).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(name, fontSize = 16.sp, color = c.on); Text(desc, fontSize = 14.sp, color = c.variant) }
        Spacer(Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = true,
            colors = SwitchDefaults.colors(
                checkedThumbColor = c.onPri,
                checkedTrackColor = c.pri,
                uncheckedThumbColor = c.out,
                uncheckedTrackColor = c.high
            )
        )
    }
}
@Composable private fun PickRow(name: String, desc: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(name, fontSize = 16.sp, color = c.on); Text(desc, fontSize = 14.sp, color = c.variant) }
        Icon(Icons.Default.ArrowDropDown, null, tint = c.on)
    }
}
@Composable private fun LinkRow(name: String, desc: String, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(name, fontSize = 16.sp, color = c.on); Text(desc, fontSize = 14.sp, color = c.variant) }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.on)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WebDavFormScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme; val f = uiState.webDavForm
    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(stringResource(R.string.webdav_sync), fontSize = 22.sp, color = c.on)
        }
        Column(modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState()).imePadding().padding(24.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.sync_webdav_description), fontSize = 14.sp, color = c.variant)
            OutlinedTextField(f.url, { actions.dispatch(ReaderAction.SetWebDavUrl(it)) }, label = { Text(stringResource(R.string.server_address)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(f.user, { actions.dispatch(ReaderAction.SetWebDavUser(it)) }, label = { Text(stringResource(R.string.account)) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(f.password, { actions.dispatch(ReaderAction.SetWebDavPassword(it)) }, label = { Text(stringResource(R.string.app_password)) }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            f.errorRes?.let { Text(stringResource(it), fontSize = 14.sp, color = c.err) }
            if (f.busy) LinearProgressIndicator(Modifier.fillMaxWidth(), color = c.pri, trackColor = c.sc)
            Button(
                onClick = { actions.dispatch(ReaderAction.SaveWebDav) },
                enabled = !f.busy,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(if (f.busy) R.string.sync_testing else R.string.test_and_save), fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FontsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val builtIn = listOf(
        Triple(stringResource(R.string.font_system), ReaderFontSans, false),
        Triple(stringResource(R.string.font_source_han_serif), ReaderFontSerif, false)
    )
    Box(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
                }
                Text(stringResource(R.string.font_management), fontSize = 22.sp, color = c.on)
            }
            Column(Modifier.fillMaxWidth().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).verticalScroll(rememberScrollState())) {
                builtIn.forEachIndexed { index, (name, family, _) ->
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 88.dp).clickable { actions.dispatch(ReaderAction.SetFont(index)) }.padding(start = 24.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(name, fontSize = 16.sp, color = c.on)
                            Text(stringResource(R.string.font_preview_text), fontFamily = family, fontSize = 20.sp, lineHeight = 32.sp, color = c.variant)
                        }
                    }
                }
                uiState.importedFonts.forEachIndexed { i, fontName ->
                    val optionIndex = i + 2
                    val fontPath = uiState.importedFontFiles[fontName]
                    val previewFamily = remember(fontPath) {
                        if (!fontPath.isNullOrBlank() && File(fontPath).exists()) {
                            runCatching { FontFamily(Typeface.createFromFile(File(fontPath))) }.getOrDefault(ReaderFontSerif)
                        } else ReaderFontSerif
                    }
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 88.dp).clickable { actions.dispatch(ReaderAction.SetFont(optionIndex)) }.padding(start = 24.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(fontName, fontSize = 16.sp, color = c.on)
                            Text(stringResource(R.string.font_preview_text), fontFamily = previewFamily, fontSize = 20.sp, lineHeight = 32.sp, color = c.variant)
                        }
                        IconButton(onClick = { actions.dispatch(ReaderAction.RemoveImportedFont(fontName)) }) {
                            Icon(Icons.Default.Delete, stringResource(R.string.delete_font), tint = c.on)
                        }
                    }
                }
                Text(stringResource(R.string.font_import_help), fontSize = 14.sp, color = c.variant, modifier = Modifier.padding(24.dp, 16.dp))
            }
        }
        ExtendedFloatingActionButton(
            onClick = { actions.dispatch(ReaderAction.RequestImportFont) },
            shape = RoundedCornerShape(16.dp), containerColor = c.sc, contentColor = c.onSc,
            icon = { Icon(Icons.Default.Add, null) }, text = { Text(stringResource(R.string.import_font), fontSize = 16.sp, fontWeight = FontWeight.Medium) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp, 16.dp, 16.dp, 40.dp)
        )
    }
}
