# Yuedu Reader — 完整源码归档

> 本文档按原仓库路径收录本分支当前成功构建版本的全部 42 个文本文件，包含 Android 应用源码、资源、测试、Gradle 配置及 GitHub Actions workflow。代码块标题中的路径可用于还原文件。
>
> 源码基线为成功构建提交：`1205798ba76256a9eb921848d99dbe8f138aa428`。

## 文件目录

- `.github/workflows/android-build.yml`
- `yuedu_reader/app/build.gradle.kts`
- `yuedu_reader/app/proguard-rules.pro`
- `yuedu_reader/app/src/main/AndroidManifest.xml`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/MainActivity.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/data/CredentialStore.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/data/LocalStore.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/data/Models.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/data/ReaderOptions.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/data/ReaderRepository.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ChineseTextLayout.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/CssSubsetParser.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubDiagnostics.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubLayoutEngine.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubModels.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubPackageParser.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ImportService.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/NativeEngines.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ReaderEngine.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/RealReaderEngine.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/SyncMergeEngine.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderActions.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderUiState.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderViewModel.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/YueduApp.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/components/CommonComponents.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/components/Overlays.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/reading/PageRenderer.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/LibraryAndDetailScreens.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/ReadingAndNotesScreens.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/SettingsAndSyncScreens.kt`
- `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/theme/Theme.kt`
- `yuedu_reader/app/src/main/res/values/strings.xml`
- `yuedu_reader/app/src/main/res/values/themes.xml`
- `yuedu_reader/app/src/main/res/xml/backup_rules.xml`
- `yuedu_reader/app/src/main/res/xml/data_extraction_rules.xml`
- `yuedu_reader/app/src/test/java/com/yuedu/reader/engine/RealReaderEngineTest.kt`
- `yuedu_reader/app/src/test/java/com/yuedu/reader/engine/SyncMergeAndStoreTest.kt`
- `yuedu_reader/build.gradle.kts`
- `yuedu_reader/gradle/libs.versions.toml`
- `yuedu_reader/gradle.properties`
- `yuedu_reader/settings.gradle.kts`

## 完整文件内容

### `.github/workflows/android-build.yml`

```yaml
name: Android build

on:
  push:
    branches:
      - main
      - master
    tags:
      - "v*"
    paths:
      - "yuedu_reader/**"
      - ".github/workflows/android-build.yml"
  pull_request:
    paths:
      - "yuedu_reader/**"
      - ".github/workflows/android-build.yml"
  workflow_dispatch:

permissions:
  contents: read

jobs:
  verify:
    runs-on: ubuntu-latest
    steps:
      - name: Check out repository
        # actions/checkout@v4.2.2
        uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683

      - name: Set up JDK 17
        # actions/setup-java@v4.6.0
        uses: actions/setup-java@3a4f6e1af504cf6a31855fa899c6aa5355ba6c12
        with:
          distribution: temurin
          java-version: "17"

      - name: Set up Android SDK
        # android-actions/setup-android@v3
        uses: android-actions/setup-android@9fc6c4e9069bf8d3d10b2204b1fb8f6ef7065407
        with:
          packages: platform-tools

      - name: Install Android 16 SDK
        run: sdkmanager "platforms;android-36"

      - name: Set up Gradle
        # gradle/actions/setup-gradle@v4
        uses: gradle/actions/setup-gradle@48b5f213c81028ace310571dc5ec0fbbca0b2947
        with:
          gradle-version: "9.9.4"

      - name: Run unit tests, lint, and build debug APK
        run: |
          if [ -x yuedu_reader/gradlew ]; then
            ./yuedu_reader/gradlew -p yuedu_reader testDebugUnitTest lintDebug assembleDebug
          else
            gradle -p yuedu_reader testDebugUnitTest lintDebug assembleDebug
          fi

      - name: Upload debug APK artifact
        # actions/upload-artifact@v4.6.0
        uses: actions/upload-artifact@65c4c4a1ddee5b72f698fdd19549f0f0fb45cf08
        with:
          name: yuedu-debug-apk
          path: yuedu_reader/app/build/outputs/apk/debug/*.apk

  release:
    needs: verify
    if: startsWith(github.ref, 'refs/tags/v')
    runs-on: ubuntu-latest
    permissions:
      contents: write
    steps:
      - name: Check out repository
        # actions/checkout@v4.2.2
        uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683

      - name: Download debug APK artifact
        # actions/download-artifact@v4.1.8
        uses: actions/download-artifact@fa0a91b85d4f404e444e00e005971372dc801d16
        with:
          name: yuedu-debug-apk
          path: release-files

      - name: Publish tagged release
        # softprops/action-gh-release@v2.2.1
        uses: softprops/action-gh-release@c95fe1489396fe8a9eb87c0abf8aa1b2ef2a41da
        with:
          name: Yuedu Reader ${{ github.ref_name }}
          prerelease: ${{ contains(github.ref_name, '-') }}
          files: release-files/*.apk
```

### `yuedu_reader/app/build.gradle.kts`

```kotlin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use(::load)
    }
}

android {
    namespace = "com.yuedu.reader"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.yuedu.reader"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        val storePath = keystoreProps.getProperty("storeFile") ?: System.getenv("YUEDU_KEYSTORE_FILE")
        if (!storePath.isNullOrBlank() && file(storePath).exists()) {
            create("release") {
                storeFile = file(storePath)
                storePassword = keystoreProps.getProperty("storePassword") ?: System.getenv("YUEDU_KEYSTORE_PASSWORD")
                keyAlias = keystoreProps.getProperty("keyAlias") ?: System.getenv("YUEDU_KEY_ALIAS")
                keyPassword = keystoreProps.getProperty("keyPassword") ?: System.getenv("YUEDU_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.androidx.compose.material3.adaptive.layout)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

### `yuedu_reader/app/proguard-rules.pro`

```proguard
-keep interface com.yuedu.reader.engine.** { *; }
```

### `yuedu_reader/app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <application
        android:allowBackup="true"
        android:fullBackupContent="@xml/backup_rules"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.YueduReader"
        android:enableOnBackInvokedCallback="true">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.YueduReader">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/MainActivity.kt`

```kotlin
package com.yuedu.reader

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.yuedu.reader.ui.ReaderViewModel
import com.yuedu.reader.ui.YueduApp

class MainActivity : ComponentActivity() {
    private val viewModel: ReaderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YueduApp(vm = viewModel)
        }
    }

    override fun onStop() {
        viewModel.onAppBackgrounded()
        super.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (viewModel.handleVolumeKeyPage(isNext = true)) true
                else super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (viewModel.handleVolumeKeyPage(isNext = false)) true
                else super.onKeyDown(keyCode, event)
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/data/CredentialStore.kt`

```kotlin
package com.yuedu.reader.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Encrypts sensitive sync credentials (WebDAV password) using Android Keystore AES-256-GCM.
 * Stored in a dedicated SharedPreferences file excluded from cloud backup and device transfer.
 */
class CredentialStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun savePassword(password: String) {
        if (password.isBlank()) {
            clearPassword()
            return
        }
        runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val encrypted = cipher.doFinal(password.toByteArray(Charsets.UTF_8))
            val iv = cipher.iv
            prefs.edit()
                .putString(KEY_CIPHERTEXT, Base64.encodeToString(encrypted, Base64.NO_WRAP))
                .putString(KEY_IV, Base64.encodeToString(iv, Base64.NO_WRAP))
                .apply()
        }
    }

    fun loadPassword(): String {
        val cipherTextB64 = prefs.getString(KEY_CIPHERTEXT, null) ?: return ""
        val ivB64 = prefs.getString(KEY_IV, null) ?: return ""
        return runCatching {
            val cipherText = Base64.decode(cipherTextB64, Base64.NO_WRAP)
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        }.getOrDefault("")
    }

    fun clearPassword() {
        prefs.edit().remove(KEY_CIPHERTEXT).remove(KEY_IV).apply()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        private const val PREFS_NAME = "yuedu_credentials"
        private const val KEY_ALIAS = "yuedu_webdav_key"
        private const val KEY_CIPHERTEXT = "webdav_pw_ct"
        private const val KEY_IV = "webdav_pw_iv"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/data/LocalStore.kt`

```kotlin
package com.yuedu.reader.data

import android.content.Context
import android.util.AtomicFile
import com.yuedu.reader.engine.Locator
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

data class PersistedBookRecord(
    val book: Book,
    val filePath: String? = null,
    val sha256: String = "",
    val locator: Locator? = null,
    val updatedAt: Long = 0L
)

data class PersistedFontRecord(
    val name: String,
    val filePath: String
)

data class PersistedAppState(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val books: List<PersistedBookRecord> = emptyList(),
    val notes: List<ThoughtNote> = emptyList(),
    val deletedNoteIds: Set<String> = emptySet(),
    val deletedBookHashes: Set<String> = emptySet(),
    val fonts: List<PersistedFontRecord> = emptyList(),
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = 18,
    val lineHeightRatio: Float = 1.9f,
    val isVerticalScroll: Boolean = false,
    val translateToolIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val switches: SwitchSettings = SwitchSettings(),
    val hasAccount: Boolean = false,
    val provider: SyncProvider = SyncProvider.WEBDAV,
    val webDavUrl: String = "",
    val webDavUser: String = "",
    val webDavEtag: String? = null
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

sealed interface StoreLoadResult {
    data object NoFile : StoreLoadResult
    data class Success(val state: PersistedAppState, val migratedFromVersion: Int? = null) : StoreLoadResult
    data class Corrupt(val reason: String, val backupPath: String?) : StoreLoadResult
    data class VersionTooNew(val foundVersion: Int, val supportedVersion: Int) : StoreLoadResult
}

/**
 * Crash-safe local persistence using [AtomicFile] with backup & read-only protection.
 *
 * Guarantees:
 * - Distinguishes "no file" (first launch) from "corrupt file" (read failure).
 * - On corrupt or newer-schema files, blocks writes so existing user data is never overwritten.
 * - Persists cloud-only books (nullable [PersistedBookRecord.filePath]), tombstones
 *   ([PersistedAppState.deletedNoteIds], [PersistedAppState.deletedBookHashes]), and timestamps.
 * - Migrates legacy v1 state files (integer note IDs -> UUID, path-hash book IDs -> SHA-256)
 *   while preserving a backup of the original file.
 */
class LocalStore(private val context: Context) {
    private val storeFile: File
        get() = File(context.filesDir, "yuedu_state.json")

    private val backupFile: File
        get() = File(context.filesDir, "yuedu_state.json.bak")

    private val atomicFile: AtomicFile
        get() = AtomicFile(storeFile)

    @Volatile
    var writeBlocked: Boolean = false
        private set

    fun load(): StoreLoadResult {
        val file = storeFile
        if (!file.exists()) {
            writeBlocked = false
            return StoreLoadResult.NoFile
        }
        val raw = runCatching {
            String(atomicFile.readFully(), Charsets.UTF_8)
        }.getOrElse { err ->
            val backupPath = backupCorruptFile(file)
            writeBlocked = true
            return StoreLoadResult.Corrupt(err.message ?: "无法读取状态文件", backupPath)
        }
        val parsed = parseStateJson(raw)
        if (parsed is StoreLoadResult.Corrupt) {
            val backupPath = backupCorruptFile(file)
            writeBlocked = true
            return parsed.copy(backupPath = backupPath)
        }
        if (parsed is StoreLoadResult.VersionTooNew) {
            writeBlocked = true
            return parsed
        }
        if (parsed is StoreLoadResult.Success && parsed.migratedFromVersion != null) {
            runCatching {
                val legacyBackup = File(context.filesDir, "yuedu_state.json.v${parsed.migratedFromVersion}.bak")
                if (!legacyBackup.exists()) {
                    file.copyTo(legacyBackup, overwrite = false)
                }
            }
        }
        writeBlocked = false
        return parsed
    }

    /**
     * Attempts to save [state] atomically. Returns `false` if writes are blocked due to
     * a prior corrupt or newer-schema load failure.
     */
    fun save(state: PersistedAppState): Boolean {
        if (writeBlocked) return false
        val json = serializeStateJson(state.copy(schemaVersion = PersistedAppState.CURRENT_SCHEMA_VERSION))
        val target = atomicFile
        var stream: FileOutputStream? = null
        return try {
            if (storeFile.exists() && storeFile.length() > 0L) {
                runCatching { storeFile.copyTo(backupFile, overwrite = true) }
            }
            stream = target.startWrite()
            stream.write(json.toByteArray(Charsets.UTF_8))
            target.finishWrite(stream)
            true
        } catch (_: Exception) {
            if (stream != null) target.failWrite(stream)
            false
        }
    }

    private fun backupCorruptFile(file: File): String? = runCatching {
        val corruptCopy = File(context.filesDir, "yuedu_state.json.corrupt.${System.currentTimeMillis()}")
        file.copyTo(corruptCopy, overwrite = true)
        corruptCopy.absolutePath
    }.getOrNull()

    companion object {
        fun parseStateJson(raw: String): StoreLoadResult {
            return try {
                val root = JSONObject(raw)
                val schemaVersion = root.optInt("schemaVersion", 1)
                if (schemaVersion > PersistedAppState.CURRENT_SCHEMA_VERSION) {
                    return StoreLoadResult.VersionTooNew(
                        foundVersion = schemaVersion,
                        supportedVersion = PersistedAppState.CURRENT_SCHEMA_VERSION
                    )
                }
                val isLegacyV1 = schemaVersion < 2
                val migratedBookIds = mutableMapOf<String, String>()

                val books = mutableListOf<PersistedBookRecord>()
                root.optJSONArray("books")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val oldId = obj.optString("id")
                        if (oldId.isBlank()) continue
                        val sha256 = obj.optString("sha256")
                        val canonicalId = if (isLegacyV1 && sha256.isNotBlank()) sha256 else oldId
                        migratedBookIds[oldId] = canonicalId

                        val rawPath = obj.optString("filePath")
                        val nullablePath = rawPath.takeIf { it.isNotBlank() }
                        val status = runCatching { BookReadingStatus.valueOf(obj.optString("status")) }
                            .getOrDefault(BookReadingStatus.UNREAD)
                        val updatedAt = obj.optLong("updatedAt", 0L)
                        val book = Book(
                            id = canonicalId,
                            title = obj.optString("title"),
                            author = obj.optString("author"),
                            status = status,
                            progressPct = obj.optInt("progressPct", 0),
                            sizeText = obj.optString("sizeText"),
                            description = obj.optString("description"),
                            isDownloaded = obj.optBoolean("isDownloaded", nullablePath != null),
                            sha256 = sha256.ifBlank { canonicalId },
                            updatedAt = updatedAt
                        )
                        val locator = Locator.deserialize(obj.optString("locator").takeIf(String::isNotBlank))
                        books += PersistedBookRecord(
                            book = book,
                            filePath = nullablePath,
                            sha256 = sha256,
                            locator = locator,
                            updatedAt = updatedAt
                        )
                    }
                }

                val notes = mutableListOf<ThoughtNote>()
                root.optJSONArray("notes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val rawNoteId = obj.optString("id")
                        val noteId = if (rawNoteId.isBlank() || rawNoteId.all { it.isDigit() }) {
                            // Deterministic UUID upgrade for legacy integer IDs so migration is idempotent
                            val seed = "yuedu-legacy-note-$rawNoteId".toByteArray(Charsets.UTF_8)
                            UUID.nameUUIDFromBytes(seed).toString()
                        } else rawNoteId
                        val rawBookId = obj.optString("bookId")
                        val mappedBookId = migratedBookIds[rawBookId] ?: rawBookId
                        notes += ThoughtNote(
                            id = noteId,
                            bookId = mappedBookId,
                            time = obj.optString("time"),
                            quoteText = obj.optString("quoteText"),
                            noteText = obj.optString("noteText"),
                            updatedAt = obj.optLong("updatedAt", 0L)
                        )
                    }
                }

                val deletedNoteIds = mutableSetOf<String>()
                root.optJSONArray("deletedNoteIds")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val value = arr.optString(i)
                        if (value.isNotBlank()) {
                            deletedNoteIds += if (value.all { it.isDigit() }) {
                                UUID.nameUUIDFromBytes("yuedu-legacy-note-$value".toByteArray(Charsets.UTF_8)).toString()
                            } else value
                        }
                    }
                }

                val deletedBookHashes = mutableSetOf<String>()
                root.optJSONArray("deletedBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let(deletedBookHashes::add)
                    }
                }

                val fonts = mutableListOf<PersistedFontRecord>()
                root.optJSONArray("fonts")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name")
                        val path = obj.optString("filePath")
                        if (name.isNotBlank() && path.isNotBlank()) {
                            fonts += PersistedFontRecord(name, path)
                        }
                    }
                }

                val swObj = root.optJSONObject("switches")
                val switches = if (swObj != null) {
                    SwitchSettings(
                        autoSync = swObj.optBoolean("autoSync", true),
                        autoDownload = swObj.optBoolean("autoDownload", false),
                        wifiOnly = swObj.optBoolean("wifiOnly", true),
                        longPressSelect = swObj.optBoolean("longPressSelect", true),
                        volumeKeyPage = swObj.optBoolean("volumeKeyPage", false),
                        keepScreenOn = swObj.optBoolean("keepScreenOn", true)
                    )
                } else SwitchSettings()

                val etag = root.optString("webDavEtag").takeIf(String::isNotBlank)

                StoreLoadResult.Success(
                    state = PersistedAppState(
                        schemaVersion = PersistedAppState.CURRENT_SCHEMA_VERSION,
                        books = books,
                        notes = notes,
                        deletedNoteIds = deletedNoteIds,
                        deletedBookHashes = deletedBookHashes,
                        fonts = fonts,
                        readerThemeIndex = root.optInt("readerThemeIndex", 0),
                        fontIndex = root.optInt("fontIndex", 0),
                        fontSizeSp = root.optInt("fontSizeSp", 18).coerceIn(14, 26),
                        lineHeightRatio = root.optDouble("lineHeightRatio", 1.9).toFloat().coerceIn(1.4f, 2.4f),
                        isVerticalScroll = root.optBoolean("isVerticalScroll", false),
                        translateToolIndex = root.optInt("translateToolIndex", 0),
                        darkModeIndex = root.optInt("darkModeIndex", 0),
                        switches = switches,
                        hasAccount = root.optBoolean("hasAccount", false),
                        provider = SyncProvider.WEBDAV,
                        webDavUrl = root.optString("webDavUrl"),
                        webDavUser = root.optString("webDavUser"),
                        webDavEtag = etag
                    ),
                    migratedFromVersion = if (isLegacyV1) schemaVersion else null
                )
            } catch (e: Exception) {
                StoreLoadResult.Corrupt(e.message ?: "JSON 解析失败", null)
            }
        }

        fun serializeStateJson(state: PersistedAppState): String {
            val root = JSONObject()
            root.put("schemaVersion", state.schemaVersion)

            val booksArr = JSONArray()
            state.books.forEach { rec ->
                booksArr.put(
                    JSONObject().apply {
                        put("id", rec.book.id)
                        put("title", rec.book.title)
                        put("author", rec.book.author)
                        put("status", rec.book.status.name)
                        put("progressPct", rec.book.progressPct)
                        put("sizeText", rec.book.sizeText)
                        put("description", rec.book.description)
                        put("isDownloaded", rec.book.isDownloaded)
                        if (rec.filePath != null) put("filePath", rec.filePath) else put("filePath", JSONObject.NULL)
                        put("sha256", rec.sha256)
                        put("updatedAt", rec.updatedAt)
                        put("locator", rec.locator?.serialize().orEmpty())
                    }
                )
            }
            root.put("books", booksArr)

            val notesArr = JSONArray()
            state.notes.forEach { note ->
                notesArr.put(
                    JSONObject().apply {
                        put("id", note.id)
                        put("bookId", note.bookId)
                        put("time", note.time)
                        put("quoteText", note.quoteText)
                        put("noteText", note.noteText)
                        put("updatedAt", note.updatedAt)
                    }
                )
            }
            root.put("notes", notesArr)

            val delNotesArr = JSONArray()
            state.deletedNoteIds.forEach(delNotesArr::put)
            root.put("deletedNoteIds", delNotesArr)

            val delBooksArr = JSONArray()
            state.deletedBookHashes.forEach(delBooksArr::put)
            root.put("deletedBookHashes", delBooksArr)

            val fontsArr = JSONArray()
            state.fonts.forEach { f ->
                fontsArr.put(
                    JSONObject().apply {
                        put("name", f.name)
                        put("filePath", f.filePath)
                    }
                )
            }
            root.put("fonts", fontsArr)

            root.put("readerThemeIndex", state.readerThemeIndex)
            root.put("fontIndex", state.fontIndex)
            root.put("fontSizeSp", state.fontSizeSp)
            root.put("lineHeightRatio", state.lineHeightRatio.toDouble())
            root.put("isVerticalScroll", state.isVerticalScroll)
            root.put("translateToolIndex", state.translateToolIndex)
            root.put("darkModeIndex", state.darkModeIndex)
            root.put("hasAccount", state.hasAccount)
            root.put("provider", state.provider.name)
            root.put("webDavUrl", state.webDavUrl)
            root.put("webDavUser", state.webDavUser)
            if (!state.webDavEtag.isNullOrBlank()) root.put("webDavEtag", state.webDavEtag)

            root.put(
                "switches",
                JSONObject().apply {
                    put("autoSync", state.switches.autoSync)
                    put("autoDownload", state.switches.autoDownload)
                    put("wifiOnly", state.switches.wifiOnly)
                    put("longPressSelect", state.switches.longPressSelect)
                    put("volumeKeyPage", state.switches.volumeKeyPage)
                    put("keepScreenOn", state.switches.keepScreenOn)
                }
            )
            return root.toString()
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/data/Models.kt`

```kotlin
package com.yuedu.reader.data

import androidx.compose.ui.graphics.Color
import androidx.navigation3.runtime.NavKey
import java.util.UUID

enum class BookReadingStatus {
    IN_PROGRESS,
    UNREAD,
    READ
}

/**
 * Pure domain model for a book. Contains no UI types (no Compose Color or resource IDs).
 * [id] and [sha256] use the EPUB file's SHA-256 digest when available so identity is
 * stable across devices and re-imports.
 */
data class Book(
    val id: String,
    val title: String,
    val author: String,
    val status: BookReadingStatus,
    val progressPct: Int,
    val sizeText: String,
    val description: String,
    val isDownloaded: Boolean = true,
    val sha256: String = id,
    val updatedAt: Long = 0L
)

/**
 * Pure domain model for a highlight/thought note.
 * Uses UUID [id] to prevent collisions across devices or after deleting recent notes.
 */
data class ThoughtNote(
    val id: String = UUID.randomUUID().toString(),
    val bookId: String,
    val time: String,
    val quoteText: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class Screen : NavKey {
    LIBRARY, DETAIL, READING, CONTENTS, NOTES, NOTE_EDIT, SETTINGS, SYNC_SETUP, WEBDAV_FORM, FONTS
}

enum class SyncStatus {
    OK, SYNCING, OFFLINE, AUTH_EXPIRED, VERSION_OLD, UNSET
}

enum class SyncProvider {
    WEBDAV
}

data class ReaderThemeSpec(val labelRes: Int, val bg: Color, val fg: Color)
data class ImportFileCandidate(val name: String, val size: String)
data class ImportResultItem(val name: String, val reason: String, val isSuccess: Boolean, val isError: Boolean)

sealed interface OverlayState {
    data object ReadSettings : OverlayState
    data class ThoughtInput(val quote: String, val draft: String) : OverlayState
    data object DiscardThoughtConfirm : OverlayState
    data object DiscardEditConfirm : OverlayState
    data class NoteActions(val noteId: String) : OverlayState
    data object DeleteBookConfirm : OverlayState
    data object LogoutConfirm : OverlayState
    data object NoTranslateTool : OverlayState
    data object FilePicker : OverlayState
    data object Importing : OverlayState
    data object ImportResult : OverlayState
    data class RadioPicker(
        val key: String,
        val titleRes: Int,
        val options: List<Int>,
        val selectedIndex: Int
    ) : OverlayState
}

data class SnackbarMessage(
    val text: String? = null,
    val textRes: Int? = null,
    val formatArgs: List<Any> = emptyList(),
    val actionLabel: String? = null,
    val actionLabelRes: Int? = null,
    val actionKey: String? = null
)

data class WebDavFormState(
    val url: String = "",
    val user: String = "",
    val password: String = "",
    val errorRes: Int? = null,
    val busy: Boolean = false
)

data class SwitchSettings(
    val autoSync: Boolean = true,
    val autoDownload: Boolean = false,
    val wifiOnly: Boolean = true,
    val longPressSelect: Boolean = true,
    val volumeKeyPage: Boolean = false,
    val keepScreenOn: Boolean = true
)

data class DownloadTask(val bookId: String, val progressPct: Int)
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/data/ReaderOptions.kt`

```kotlin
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
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/data/ReaderRepository.kt`

```kotlin
package com.yuedu.reader.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.File

/**
 * Single data-access gateway for local persistence, encrypted credentials, and network state.
 * Separates storage concerns from ViewModels so UI state holders stay focused.
 */
class ReaderRepository(private val context: Context) {
    private val localStore = LocalStore(context)
    private val credentialStore = CredentialStore(context)

    val booksDir: File
        get() = File(context.filesDir, "books").apply { mkdirs() }

    val fontsDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    val isWriteBlocked: Boolean
        get() = localStore.writeBlocked

    fun loadState(): StoreLoadResult = localStore.load()

    fun saveState(state: PersistedAppState): Boolean = localStore.save(state)

    fun saveWebDavPassword(password: String) = credentialStore.savePassword(password)

    fun loadWebDavPassword(): String = credentialStore.loadPassword()

    fun clearWebDavPassword() = credentialStore.clearPassword()

    /** Returns true if the device currently has an active network connection. */
    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    /** Returns true if the active network is Wi-Fi / Ethernet (unmetered). */
    fun isWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ChineseTextLayout.kt`

```kotlin
package com.yuedu.reader.engine

/**
 * Chinese typography & Unicode-safe sentence segmentation helpers.
 */
object ChineseTextLayout {
    /** Characters prohibited at the start of a line (避头点). */
    val NO_LINE_START: Set<Char> = setOf(
        '，', '。', '、', '；', '：', '？', '！', '）', '】', '》', '〉', '」', '』', '”', '’',
        '…', '—', '～', '·', '％', '‰', ',', '.', ';', ':', '?', '!', ')', ']', '}', '%'
    )

    /** Characters prohibited at the end of a line (避尾点). */
    val NO_LINE_END: Set<Char> = setOf(
        '（', '【', '《', '〈', '「', '『', '“', '‘', '￥', '＄', '(', '[', '{', '$'
    )

    private val SENTENCE_ENDERS = setOf('。', '！', '？', '!', '?', '；', ';')
    private val CLOSING_QUOTES = setOf('”', '’', '"', '\'', '」', '』', '）', ')')

    data class SentenceRange(
        val text: String,
        val startCharIndex: Int,
        val endCharIndex: Int,
        val startCodePoint: Int,
        val endCodePoint: Int
    )

    /**
     * Splits text into sentences preserving accurate UTF-16 and Unicode code-point offsets.
     * Handles CJK punctuation, Latin punctuation, ellipsis, and trailing closing quotes.
     */
    fun splitSentences(text: String): List<SentenceRange> {
        if (text.isBlank()) return emptyList()
        val result = mutableListOf<SentenceRange>()
        var sentenceStart = 0
        var i = 0
        val len = text.length

        while (i < len) {
            val ch = text[i]
            val isEllipsis = ch == '…' && (i + 1 >= len || text[i + 1] != '…')
            val isDotEnd = ch == '.' && isLatinSentencePeriod(text, i)
            val isEnd = ch in SENTENCE_ENDERS || isEllipsis || isDotEnd

            if (isEnd) {
                var end = i + 1
                // Consume repeated punctuation like "？！" or "!!" or "..."
                while (end < len && (text[end] in SENTENCE_ENDERS || text[end] == '…')) {
                    end++
                }
                // Consume trailing closing quotes/brackets
                while (end < len && text[end] in CLOSING_QUOTES) {
                    end++
                }
                addTrimmedSentence(text, sentenceStart, end, result)
                sentenceStart = end
                i = end
            } else {
                i++
            }
        }
        if (sentenceStart < len) {
            addTrimmedSentence(text, sentenceStart, len, result)
        }
        return result
    }


    /** Converts a Unicode code-point offset within [text] into a safe UTF-16 index. */
    fun codePointToUtf16Index(text: String, codePointOffset: Int): Int {
        if (text.isEmpty() || codePointOffset <= 0) return 0
        val totalCp = text.codePointCount(0, text.length)
        if (codePointOffset >= totalCp) return text.length
        return text.offsetByCodePoints(0, codePointOffset)
    }

    /** Converts a UTF-16 character index within [text] into a Unicode code-point offset. */
    fun utf16ToCodePointIndex(text: String, utf16Index: Int): Int {
        if (text.isEmpty() || utf16Index <= 0) return 0
        val safe = utf16Index.coerceIn(0, text.length)
        return text.codePointCount(0, safe)
    }

    /** Finds the sentence containing the given UTF-16 character index. */
    fun sentenceAt(text: String, charIndex: Int): SentenceRange? {
        val sentences = splitSentences(text)
        if (sentences.isEmpty()) return null
        val clamped = charIndex.coerceIn(0, text.lastIndex.coerceAtLeast(0))
        return sentences.firstOrNull { clamped in it.startCharIndex until it.endCharIndex }
            ?: sentences.lastOrNull { clamped >= it.startCharIndex }
            ?: sentences.first()
    }

    /** Estimates visual width in "em" units for CJK + Latin mixed text. */
    fun estimateWidthEm(text: String): Float {
        var em = 0f
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            em += when {
                cp in 0x2E80..0x9FFF || cp in 0xAC00..0xD7AF ||
                    cp in 0xF900..0xFAFF || cp in 0xFF00..0xFFEF ||
                    cp in 0x3000..0x303F || cp in 0x20000..0x2FFFF -> 1.0f
                cp in 0x1F300..0x1FAFF -> 1.15f
                cp == ' '.code -> 0.30f
                cp in 'A'.code..'Z'.code -> 0.68f
                cp in '0'.code..'9'.code -> 0.56f
                else -> 0.50f
            }
            i += charCount
        }
        return em
    }

    /**
     * Estimates how many wrapped lines a paragraph takes given available line width in em units.
     * Applies slight kinsoku adjustment so pagination never under-estimates tall paragraphs.
     */
    fun estimateLineCount(
        text: String,
        lineWidthEm: Float,
        firstLineIndentEm: Float = 0f
    ): Int {
        if (text.isEmpty()) return 0
        val safeWidth = lineWidthEm.coerceAtLeast(4f)
        val lines = text.split('\n')
        var total = 0
        lines.forEachIndexed { idx, part ->
            val indent = if (idx == 0) firstLineIndentEm.coerceAtLeast(0f) else 0f
            val width = estimateWidthEm(part) + indent
            total += kotlin.math.ceil((width / safeWidth).toDouble()).toInt().coerceAtLeast(1)
        }
        return total
    }

    /**
     * Finds a safe split index (near [targetCharCount]) respecting sentence boundaries
     * and kinsoku rules (avoiding breaking before closing punctuation or after opening punctuation).
     */
    fun findSafeBreakIndex(text: String, targetCharCount: Int): Int {
        if (targetCharCount >= text.length) return text.length
        if (targetCharCount <= 0) return 0
        val target = targetCharCount.coerceIn(1, text.length - 1)

        // Prefer a nearby sentence end within [0.55*target, target]
        val minSentence = (target * 0.55f).toInt().coerceAtLeast(1)
        for (i in target downTo minSentence) {
            val ch = text[i - 1]
            if (ch in SENTENCE_ENDERS || ch == '…' || ch == '\n') {
                var cut = i
                while (cut < text.length && text[cut] in CLOSING_QUOTES) cut++
                if (cut <= text.length && isSafeBreakPosition(text, cut)) return cut
            }
        }
        // Fallback: comma/pause or whitespace
        val minComma = (target * 0.75f).toInt().coerceAtLeast(1)
        for (i in target downTo minComma) {
            val ch = text[i - 1]
            if (ch == '，' || ch == ',' || ch == '、' || ch == ' ') {
                if (isSafeBreakPosition(text, i)) return i
            }
        }
        // Avoid splitting a surrogate pair or violating kinsoku
        var cut = target
        if (cut < text.length && Character.isLowSurrogate(text[cut])) cut--
        while (cut > 1 && !isSafeBreakPosition(text, cut)) {
            cut--
            if (cut > 0 && Character.isLowSurrogate(text[cut])) cut--
        }
        return cut.coerceAtLeast(1)
    }

    private fun isSafeBreakPosition(text: String, index: Int): Boolean {
        if (index <= 0 || index >= text.length) return true
        val prev = text[index - 1]
        val next = text[index]
        if (next in NO_LINE_START) return false
        if (prev in NO_LINE_END) return false
        if (Character.isHighSurrogate(prev) && Character.isLowSurrogate(next)) return false
        return true
    }

    private fun isLatinSentencePeriod(text: String, index: Int): Boolean {
        // Avoid breaking decimals like 3.14
        if (index > 0 && index + 1 < text.length &&
            text[index - 1].isDigit() && text[index + 1].isDigit()
        ) return false
        // Avoid breaking abbreviations like "Mr." when next char is non-whitespace lowercase
        if (index + 1 < text.length && text[index + 1].isLetterOrDigit()) return false
        return true
    }

    private fun addTrimmedSentence(
        text: String,
        rawStart: Int,
        rawEnd: Int,
        out: MutableList<SentenceRange>
    ) {
        var s = rawStart
        var e = rawEnd
        while (s < e && text[s].isWhitespace()) s++
        while (e > s && text[e - 1].isWhitespace()) e--
        if (s >= e) return
        out += SentenceRange(
            text = text.substring(s, e),
            startCharIndex = s,
            endCharIndex = e,
            startCodePoint = text.codePointCount(0, s),
            endCodePoint = text.codePointCount(0, e)
        )
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/CssSubsetParser.kt`

```kotlin
package com.yuedu.reader.engine

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * Lightweight, fault-tolerant CSS subset parser tailored for EPUB 2/3 reflowable books.
 * Supports P0 selectors (type, class, id, compound, descendant, child, grouped),
 * specificity-based cascading, common typography/box declarations, @font-face,
 * and theme-aware color contrast adjustment.
 */
class CssStylesheet(
    val rules: List<CssRule> = emptyList(),
    val fontFaces: List<FontFaceRule> = emptyList()
) {
    data class CssRule(
        val selector: CssSelector,
        val declarations: Map<String, String>,
        val order: Int
    )

    data class FontFaceRule(
        val family: String,
        val src: String,
        val weight: String = "normal",
        val style: String = "normal"
    )

    data class CssSelector(
        val raw: String,
        val segments: List<Pair<Combinator, SimpleSelector>>,
        val specificity: Int
    ) {
        enum class Combinator { NONE, DESCENDANT, CHILD }
    }

    data class SimpleSelector(
        val tag: String? = null,
        val id: String? = null,
        val classes: List<String> = emptyList()
    ) {
        fun matches(element: ElementNode): Boolean {
            if (tag != null && tag != "*" && !tag.equals(element.tag, ignoreCase = true)) return false
            if (id != null && !id.equals(element.id, ignoreCase = true)) return false
            if (classes.isNotEmpty() && !classes.all { cls -> element.classes.any { it.equals(cls, ignoreCase = true) } }) {
                return false
            }
            return true
        }
    }

    data class ElementNode(
        val tag: String,
        val id: String? = null,
        val classes: Set<String> = emptySet(),
        val inlineStyle: String? = null
    )

    /** Resolves cascaded declarations for the element stack (root -> leaf). */
    fun resolveDeclarations(stack: List<ElementNode>): Map<String, String> {
        val target = stack.lastOrNull() ?: return emptyMap()
        val matched = rules.filter { matchesSelector(it.selector, stack) }
            .sortedWith(compareBy<CssRule> { it.selector.specificity }.thenBy { it.order })

        val result = linkedMapOf<String, String>()
        for (rule in matched) {
            result.putAll(rule.declarations)
        }
        target.inlineStyle?.let { inline ->
            result.putAll(parseDeclarations(inline))
        }
        return result
    }

    /** Applies resolved CSS declarations onto a base [BlockStyle]. */
    fun applyToBlockStyle(base: BlockStyle, declarations: Map<String, String>): BlockStyle {
        if (declarations.isEmpty()) return base
        var style = base

        declarations["font-size"]?.let { value ->
            parseScale(value, base.fontSizeScale)?.let { scale ->
                style = style.copy(fontSizeScale = scale.coerceIn(0.65f, 2.8f))
            }
        }
        declarations["font-weight"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            val isBold = v == "bold" || v == "bolder" || (v.toIntOrNull()?.let { it >= 600 } == true)
            val isNormal = v == "normal" || v == "lighter" || (v.toIntOrNull()?.let { it < 600 } == true)
            if (isBold) style = style.copy(bold = true)
            else if (isNormal) style = style.copy(bold = false)
        }
        declarations["font-style"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v == "italic" || v == "oblique") style = style.copy(italic = true)
            else if (v == "normal") style = style.copy(italic = false)
        }
        declarations["font-family"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("monospace") || v.contains("courier") || v.contains("consolas")) {
                style = style.copy(monospace = true)
            }
        }
        declarations["text-align"]?.let { value ->
            val align = when (value.lowercase(Locale.ROOT)) {
                "center" -> TextAlignMode.CENTER
                "right", "end" -> TextAlignMode.END
                "justify" -> TextAlignMode.JUSTIFY
                "left", "start" -> TextAlignMode.START
                else -> null
            }
            if (align != null) style = style.copy(textAlign = align)
        }
        declarations["text-indent"]?.let { value ->
            parseEm(value)?.let { style = style.copy(textIndentEm = it.coerceIn(0f, 6f)) }
        }
        declarations["line-height"]?.let { value ->
            parseLineHeight(value)?.let { style = style.copy(lineHeightRatio = it.coerceIn(1.1f, 3.0f)) }
        }
        declarations["letter-spacing"]?.let { value ->
            parseEm(value)?.let { style = style.copy(letterSpacingEm = it.coerceIn(-0.05f, 0.5f)) }
        }
        declarations["margin"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    marginTopEm = sides[0].coerceIn(0f, 4f),
                    marginRightEm = sides[1].coerceIn(0f, 4f),
                    marginBottomEm = sides[2].coerceIn(0f, 4f),
                    marginLeftEm = sides[3].coerceIn(0f, 4f)
                )
            }
        }
        declarations["margin-top"]?.let { parseEm(it)?.let { v -> style = style.copy(marginTopEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(marginBottomEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-left"]?.let { parseEm(it)?.let { v -> style = style.copy(marginLeftEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-right"]?.let { parseEm(it)?.let { v -> style = style.copy(marginRightEm = v.coerceIn(0f, 4f)) } }
        declarations["padding"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    paddingTopEm = sides[0].coerceIn(0f, 3f),
                    paddingBottomEm = sides[2].coerceIn(0f, 3f),
                    paddingLeftEm = sides[3].coerceIn(0f, 3f)
                )
            }
        }
        declarations["padding-top"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingTopEm = v.coerceIn(0f, 3f)) } }
        declarations["padding-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingBottomEm = v.coerceIn(0f, 3f)) } }
        declarations["padding-left"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingLeftEm = v.coerceIn(0f, 3f)) } }
        declarations["color"]?.let { value ->
            parseColorArgb(value)?.let { style = style.copy(colorArgb = it) }
        }
        declarations["background-color"]?.let { value ->
            parseColorArgb(value)?.let { style = style.copy(backgroundColorArgb = it) }
        }
        declarations["background"]?.let { value ->
            if (!value.contains("url(")) {
                parseColorArgb(value.split(' ').firstOrNull().orEmpty())?.let {
                    style = style.copy(backgroundColorArgb = it)
                }
            }
        }
        val breakBefore = (declarations["page-break-before"] ?: declarations["break-before"])?.lowercase(Locale.ROOT)
        if (breakBefore in setOf("always", "page", "left", "right")) {
            style = style.copy(pageBreakBefore = true)
        }
        val breakAfter = (declarations["page-break-after"] ?: declarations["break-after"])?.lowercase(Locale.ROOT)
        if (breakAfter in setOf("always", "page", "left", "right")) {
            style = style.copy(pageBreakAfter = true)
        }
        return style
    }

    private fun matchesSelector(selector: CssSelector, stack: List<ElementNode>): Boolean {
        val segs = selector.segments
        if (segs.isEmpty() || stack.isEmpty()) return false
        var stackIdx = stack.lastIndex
        var segIdx = segs.lastIndex

        if (!segs[segIdx].second.matches(stack[stackIdx])) return false
        var lastCombinator = segs[segIdx].first
        segIdx--
        stackIdx--

        while (segIdx >= 0) {
            val (comb, simple) = segs[segIdx]
            if (lastCombinator == CssSelector.Combinator.CHILD) {
                if (stackIdx < 0 || !simple.matches(stack[stackIdx])) return false
                stackIdx--
            } else {
                var found = false
                while (stackIdx >= 0) {
                    if (simple.matches(stack[stackIdx])) {
                        found = true
                        stackIdx--
                        break
                    }
                    stackIdx--
                }
                if (!found) return false
            }
            lastCombinator = comb
            segIdx--
        }
        return true
    }

    companion object {
        private val COMMENT_REGEX = Regex("/\\*.*?\\*/", setOf(RegexOption.DOT_MATCHES_ALL))
        private val BLOCK_REGEX = Regex("([^{}]+)\\{([^{}]*)\\}")
        private val URL_REGEX = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE)

        fun parse(cssSources: List<String>): CssStylesheet {
            val rules = mutableListOf<CssRule>()
            val fontFaces = mutableListOf<FontFaceRule>()
            var order = 0

            for (raw in cssSources) {
                val clean = raw.replace(COMMENT_REGEX, " ")
                for (match in BLOCK_REGEX.findAll(clean)) {
                    val prelude = match.groupValues[1].trim()
                    val body = match.groupValues[2].trim()
                    if (prelude.isEmpty() || body.isEmpty()) continue

                    if (prelude.equals("@font-face", ignoreCase = true)) {
                        val decls = parseDeclarations(body)
                        val family = decls["font-family"]?.trim('\'', '"', ' ').orEmpty()
                        val srcRaw = decls["src"].orEmpty()
                        val url = URL_REGEX.find(srcRaw)?.groupValues?.getOrNull(1)?.trim().orEmpty()
                        if (family.isNotEmpty() && url.isNotEmpty()) {
                            fontFaces += FontFaceRule(
                                family = family,
                                src = url,
                                weight = decls["font-weight"] ?: "normal",
                                style = decls["font-style"] ?: "normal"
                            )
                        }
                        continue
                    }
                    if (prelude.startsWith("@")) continue

                    val declarations = parseDeclarations(body)
                    if (declarations.isEmpty()) continue

                    prelude.split(',').forEach { part ->
                        parseSelector(part.trim())?.let { selector ->
                            rules += CssRule(selector, declarations, order++)
                        }
                    }
                }
            }
            return CssStylesheet(rules, fontFaces)
        }

        fun parseDeclarations(body: String): Map<String, String> {
            val map = linkedMapOf<String, String>()
            body.split(';').forEach { entry ->
                val colon = entry.indexOf(':')
                if (colon <= 0) return@forEach
                val prop = entry.substring(0, colon).trim().lowercase(Locale.ROOT)
                var value = entry.substring(colon + 1).trim()
                val isImportant = value.endsWith("!important", ignoreCase = true)
                if (isImportant) {
                    value = value.dropLast("!important".length).trim()
                }
                if (prop.isNotEmpty() && value.isNotEmpty()) {
                    if (isImportant || !map.containsKey(prop)) {
                        map[prop] = value
                    } else {
                        map[prop] = value
                    }
                }
            }
            return map
        }

        private fun parseSelector(raw: String): CssSelector? {
            if (raw.isEmpty() || raw.contains('[')) return null
            // Strip simple pseudo-classes/elements that we ignore cleanly
            val cleaned = raw.replace(Regex("::?[a-zA-Z-]+(\\([^)]*\\))?"), "").trim()
            if (cleaned.isEmpty()) return null

            val normalized = cleaned.replace(">", " > ").trim()
            val tokens = normalized.split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (tokens.isEmpty()) return null

            val segments = mutableListOf<Pair<CssSelector.Combinator, SimpleSelector>>()
            var pendingCombinator = CssSelector.Combinator.NONE
            var specificity = 0

            for (token in tokens) {
                if (token == ">") {
                    pendingCombinator = CssSelector.Combinator.CHILD
                    continue
                }
                if (token == "+" || token == "~") return null
                val simple = parseSimpleSelector(token) ?: return null
                val comb = if (segments.isEmpty()) CssSelector.Combinator.NONE
                else if (pendingCombinator == CssSelector.Combinator.CHILD) CssSelector.Combinator.CHILD
                else CssSelector.Combinator.DESCENDANT
                segments += comb to simple
                pendingCombinator = CssSelector.Combinator.NONE

                if (simple.id != null) specificity += 100
                specificity += simple.classes.size * 10
                if (simple.tag != null && simple.tag != "*") specificity += 1
            }
            return CssSelector(raw, segments, specificity)
        }

        private fun parseSimpleSelector(token: String): SimpleSelector? {
            var tag: String? = null
            var id: String? = null
            val classes = mutableListOf<String>()
            var i = 0
            val len = token.length
            while (i < len) {
                val ch = token[i]
                when (ch) {
                    '.' -> {
                        val start = ++i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val cls = token.substring(start, i)
                        if (cls.isNotEmpty()) classes += cls
                    }
                    '#' -> {
                        val start = ++i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val idVal = token.substring(start, i)
                        if (idVal.isNotEmpty()) id = idVal
                    }
                    else -> {
                        val start = i
                        while (i < len && token[i] != '.' && token[i] != '#') i++
                        val tagVal = token.substring(start, i)
                        if (tagVal.isNotEmpty()) tag = tagVal
                    }
                }
            }
            return if (tag != null || id != null || classes.isNotEmpty()) {
                SimpleSelector(tag, id, classes)
            } else null
        }

        private fun parseScale(value: String, currentScale: Float): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "xx-small" -> 0.72f
                v == "x-small" -> 0.8f
                v == "small" -> 0.9f
                v == "medium" -> 1.0f
                v == "large" -> 1.15f
                v == "x-large" -> 1.35f
                v == "xx-large" -> 1.6f
                v == "larger" -> currentScale * 1.15f
                v == "smaller" -> currentScale * 0.88f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()?.let { it * currentScale }
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f) * currentScale }
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                else -> null
            }
        }

        private fun parseEm(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "0" || v == "none" || v == "auto" -> 0f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                v.endsWith("ex") -> v.removeSuffix("ex").toFloatOrNull()?.let { it * 0.5f }
                v.endsWith("ch") -> v.removeSuffix("ch").toFloatOrNull()?.let { it * 0.55f }
                v.startsWith("calc(") && v.endsWith(")") -> evalSimpleCalcEm(v.substring(5, v.length - 1))
                else -> v.toFloatOrNull()
            }
        }

        private fun parseLineHeight(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "normal" -> null
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { it / 100f }
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { it / 16f }
                v.endsWith("pt") -> v.removeSuffix("pt").toFloatOrNull()?.let { it / 12f }
                else -> v.toFloatOrNull()
            }
        }

        private fun parseBoxShorthand(value: String): FloatArray? {
            val parts = value.trim().split(Regex("\\s+")).mapNotNull(::parseEm)
            return when (parts.size) {
                1 -> floatArrayOf(parts[0], parts[0], parts[0], parts[0])
                2 -> floatArrayOf(parts[0], parts[1], parts[0], parts[1])
                3 -> floatArrayOf(parts[0], parts[1], parts[2], parts[1])
                4 -> floatArrayOf(parts[0], parts[1], parts[2], parts[3])
                else -> null
            }
        }

        private fun evalSimpleCalcEm(expr: String): Float? {
            val clean = expr.trim()
            val plusIdx = clean.indexOf('+')
            if (plusIdx > 0) {
                val a = parseEm(clean.substring(0, plusIdx)) ?: return null
                val b = parseEm(clean.substring(plusIdx + 1)) ?: return null
                return a + b
            }
            val minusIdx = clean.lastIndexOf(" - ")
            if (minusIdx > 0) {
                val a = parseEm(clean.substring(0, minusIdx)) ?: return null
                val b = parseEm(clean.substring(minusIdx + 3)) ?: return null
                return a - b
            }
            val mulIdx = clean.indexOf('*')
            if (mulIdx > 0) {
                val a = parseEm(clean.substring(0, mulIdx)) ?: return null
                val b = clean.substring(mulIdx + 1).trim().toFloatOrNull() ?: return null
                return a * b
            }
            val divIdx = clean.indexOf('/')
            if (divIdx > 0) {
                val a = parseEm(clean.substring(0, divIdx)) ?: return null
                val b = clean.substring(divIdx + 1).trim().toFloatOrNull() ?: return null
                return if (b != 0f) a / b else null
            }
            return parseEm(clean)
        }

        fun parseColorArgb(raw: String): Long? {
            val v = raw.trim().lowercase(Locale.ROOT)
            if (v.startsWith("#")) {
                val hex = v.substring(1)
                return when (hex.length) {
                    3 -> {
                        val r = hex[0].toString().repeat(2)
                        val g = hex[1].toString().repeat(2)
                        val b = hex[2].toString().repeat(2)
                        ("FF$r$g$b").toLongOrNull(16)
                    }
                    6 -> ("FF$hex").toLongOrNull(16)
                    8 -> hex.toLongOrNull(16)
                    else -> null
                }
            }
            if (v.startsWith("rgb(") && v.endsWith(")")) {
                val nums = v.substring(4, v.length - 1).split(',').mapNotNull { it.trim().toIntOrNull() }
                if (nums.size == 3) {
                    val r = nums[0].coerceIn(0, 255).toLong()
                    val g = nums[1].coerceIn(0, 255).toLong()
                    val b = nums[2].coerceIn(0, 255).toLong()
                    return (0xFFL shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            return NAMED_COLORS[v]
        }

        /**
         * Adjusts a book text color for the active reading theme:
         * - Neutral/grayscale colors yield to the theme foreground color.
         * - Chromatic colors are kept if contrast is sufficient, otherwise shifted to remain readable.
         */
        fun adaptColorForTheme(bookColorArgb: Long?, themeFgArgb: Long, themeBgArgb: Long): Long? {
            if (bookColorArgb == null) return null
            val r = ((bookColorArgb shr 16) and 0xFF).toInt()
            val g = ((bookColorArgb shr 8) and 0xFF).toInt()
            val b = (bookColorArgb and 0xFF).toInt()
            val saturation = maxOf(abs(r - g), abs(g - b), abs(r - b))
            // Map black/white/gray book colors directly to theme foreground
            if (saturation < 28) return themeFgArgb

            val bgLum = relativeLuminance(themeBgArgb)
            val fgLum = relativeLuminance(bookColorArgb)
            val ratio = contrastRatio(fgLum, bgLum)
            if (ratio >= 4.5) return bookColorArgb

            // Iteratively shift lightness toward theme foreground until WCAG 4.5:1 is met
            val targetR = ((themeFgArgb shr 16) and 0xFF).toInt()
            val targetG = ((themeFgArgb shr 8) and 0xFF).toInt()
            val targetB = (themeFgArgb and 0xFF).toInt()
            var mix = 0.25f
            while (mix <= 1.0f) {
                val nr = (r + (targetR - r) * mix).toInt().coerceIn(0, 255)
                val ng = (g + (targetG - g) * mix).toInt().coerceIn(0, 255)
                val nb = (b + (targetB - b) * mix).toInt().coerceIn(0, 255)
                val candidate = (0xFFL shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
                if (contrastRatio(relativeLuminance(candidate), bgLum) >= 4.5) {
                    return candidate
                }
                mix += 0.15f
            }
            return themeFgArgb
        }

        private fun relativeLuminance(argb: Long): Double {
            fun ch(c: Int): Double {
                val s = c / 255.0
                return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
            }
            val r = ((argb shr 16) and 0xFF).toInt()
            val g = ((argb shr 8) and 0xFF).toInt()
            val b = (argb and 0xFF).toInt()
            return 0.2126 * ch(r) + 0.7152 * ch(g) + 0.0722 * ch(b)
        }

        private fun contrastRatio(l1: Double, l2: Double): Double {
            val lighter = maxOf(l1, l2)
            val darker = minOf(l1, l2)
            return (lighter + 0.05) / (darker + 0.05)
        }

        private val NAMED_COLORS = mapOf(
            "black" to 0xFF000000L,
            "white" to 0xFFFFFFFFL,
            "red" to 0xFFCC2936L,
            "crimson" to 0xFFDC143CL,
            "darkred" to 0xFF8B0000L,
            "blue" to 0xFF1D4ED8L,
            "navy" to 0xFF001F5BL,
            "green" to 0xFF166534L,
            "teal" to 0xFF0F766EL,
            "gray" to 0xFF6B7280L,
            "grey" to 0xFF6B7280L,
            "darkgray" to 0xFF374151L,
            "darkgrey" to 0xFF374151L,
            "brown" to 0xFF78350FL,
            "orange" to 0xFFC2410CL,
            "purple" to 0xFF6B21A8L
        )
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubDiagnostics.kt`

```kotlin
package com.yuedu.reader.engine

import android.util.Log

/**
 * Lightweight diagnostic recorder for graceful EPUB parsing/CSS/layout degradation.
 * Never crashes or blocks opening a book when a single resource or CSS property fails.
 */
object EpubDiagnostics {
    private const val TAG = "YueduEpub"
    private const val MAX_ENTRIES = 200

    data class Entry(
        val book: String,
        val chapter: String,
        val reason: String,
        val timestampMs: Long = System.currentTimeMillis()
    )

    private val entries = ArrayDeque<Entry>()

    @Synchronized
    fun record(book: String, chapter: String, reason: String) {
        if (entries.size >= MAX_ENTRIES) entries.removeFirst()
        entries.addLast(Entry(book, chapter, reason))
        runCatching { Log.d(TAG, "[$book][$chapter] $reason") }
    }

    @Synchronized
    fun snapshot(): List<Entry> = entries.toList()

    @Synchronized
    fun clear() = entries.clear()
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubLayoutEngine.kt`

```kotlin
package com.yuedu.reader.engine

import kotlin.math.ceil
import kotlin.math.max

/**
 * Pure-Kotlin native CSS-subset box layout & BreakToken pagination engine.
 *
 * Zero WebView, zero StaticLayout, zero Android View dependencies — runs directly on JVM
 * for deterministic layout unit tests and browser-reference regression checks.
 *
 * Architecture inspired by native box-layout & fragmentation engines (crengine / CLREQ):
 * - Single layout path serves both horizontal paging (`heightPx = viewportHeight`)
 *   and vertical continuous scrolling (`heightPx = Float.POSITIVE_INFINITY`).
 * - Emits immutable [DrawItem] display lists so drawing never touches DOM/CSS.
 */
data class FloatRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = (right - left).coerceAtLeast(0f)
    val height: Float get() = (bottom - top).coerceAtLeast(0f)
    fun contains(x: Float, y: Float): Boolean = x in left..right && y in top..bottom
}

data class FontMetricsPx(
    val ascent: Float,   // negative distance above baseline
    val descent: Float   // positive distance below baseline
) {
    val lineHeight: Float get() = (descent - ascent).coerceAtLeast(1f)
}

/**
 * Text measurement contract separating pure layout from platform shaping.
 * On Android, implemented via `Paint.measureText` / `Paint.getTextWidths`;
 * on JVM tests, implemented with deterministic metrics.
 */
interface TextShaper {
    fun setFont(fontKey: String, fontFilePath: String?) = Unit
    fun measureText(text: String, fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean, letterSpacingPx: Float): Float
    fun measureCharWidths(text: String, fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean, letterSpacingPx: Float): FloatArray
    fun fontMetrics(fontSizePx: Float, bold: Boolean, italic: Boolean, monospace: Boolean): FontMetricsPx
}

/** Deterministic JVM shaper for pure unit testing without Android framework dependencies. */
class JvmFallbackTextShaper : TextShaper {
    override fun measureText(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): Float {
        if (text.isEmpty()) return 0f
        val widths = measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        var sum = 0f
        for (w in widths) sum += w
        return sum
    }

    override fun measureCharWidths(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        val out = FloatArray(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val count = Character.charCount(cp)
            val em = if (monospace) {
                0.6f
            } else {
                when {
                    cp in 0x2E80..0x9FFF || cp in 0xAC00..0xD7AF ||
                        cp in 0xF900..0xFAFF || cp in 0xFF00..0xFFEF ||
                        cp in 0x3000..0x303F || cp in 0x20000..0x2FFFF -> 1.0f
                    cp in 0x1F300..0x1FAFF -> 1.1f
                    cp == ' '.code -> 0.30f
                    cp in 'A'.code..'Z'.code -> 0.65f
                    cp in '0'.code..'9'.code -> 0.55f
                    else -> 0.50f
                }
            }
            val w = fontSizePx * em + letterSpacingPx
            out[i] = w
            if (count == 2 && i + 1 < text.length) out[i + 1] = 0f
            i += count
        }
        return out
    }

    override fun fontMetrics(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean
    ): FontMetricsPx = FontMetricsPx(ascent = -fontSizePx * 0.85f, descent = fontSizePx * 0.2f)
}

/** Layout viewport space. Use `heightPx = Float.POSITIVE_INFINITY` for vertical scroll. */
data class ConstraintSpace(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val fontSizePx: Float,
    val lineHeightMultiplier: Float,
    val themeFgArgb: Long,
    val themeBgArgb: Long,
    val orphans: Int = 2,
    val widows: Int = 2
) {
    val isInfiniteHeight: Boolean get() = heightPx.isInfinite()
}

/** Immutable continuation marker pointing to the exact next block + UTF-16 char index. */
data class BreakToken(
    val blockIndex: Int,
    val charIndex: Int
)

/** Immutable display-list item produced by [EpubLayoutEngine]. */
sealed interface DrawItem {
    val rect: FloatRect

    data class Background(
        override val rect: FloatRect,
        val colorArgb: Long,
        val cornerRadiusPx: Float = 0f
    ) : DrawItem

    data class Border(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float
    ) : DrawItem

    data class TextItem(
        override val rect: FloatRect,
        val text: String,
        val x: Float,
        val baseline: Float,
        val fontSizePx: Float,
        val colorArgb: Long,
        val bold: Boolean,
        val italic: Boolean,
        val monospace: Boolean,
        val letterSpacingPx: Float,
        val chapterIndex: Int,
        val blockId: String,
        val sourceStartOffset: Int,
        val charPositions: FloatArray,
        val underline: Boolean = false,
        val strikethrough: Boolean = false,
        val spans: List<InlineSpan> = emptyList(),
        val isCompressedEndPunct: Boolean = false
    ) : DrawItem {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is TextItem) return false
            return rect == other.rect && text == other.text && x == other.x &&
                baseline == other.baseline && fontSizePx == other.fontSizePx &&
                colorArgb == other.colorArgb && bold == other.bold && italic == other.italic &&
                monospace == other.monospace && chapterIndex == other.chapterIndex &&
                blockId == other.blockId && sourceStartOffset == other.sourceStartOffset
        }

        override fun hashCode(): Int {
            var r = rect.hashCode()
            r = 31 * r + text.hashCode()
            r = 31 * r + sourceStartOffset
            return r
        }
    }

    data class ImageItem(
        override val rect: FloatRect,
        val entryPath: String,
        val alt: String
    ) : DrawItem

    data class Decoration(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float
    ) : DrawItem
}

data class PageFragmentResult(
    val items: List<DrawItem>,
    val startCharOffset: Int,
    val endCharOffset: Int,
    val usedHeightPx: Float,
    val nextBreakToken: BreakToken?
)

data class ChapterLayoutTable(
    val chapterIndex: Int,
    val pages: List<PageFragmentResult>,
    val tokens: List<BreakToken>
)

private data class MeasuredLine(
    val text: String,
    val startChar: Int,
    val endChar: Int,
    val widthPx: Float,
    val isLastLineOfParagraph: Boolean,
    val endsWithCompressedPunct: Boolean
)

/**
 * Pure-Kotlin CLREQ-aware layout & pagination engine.
 */
class EpubLayoutEngine(private val shaper: TextShaper) {

    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     */
    fun layout(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken? = null
    ): PageFragmentResult {
        if (blocks.isEmpty()) {
            return PageFragmentResult(emptyList(), 0, 0, 0f, null)
        }
        val items = mutableListOf<DrawItem>()
        var y = 0f
        var prevMarginBottom = 0f
        var firstOffset = -1
        var lastOffset = 0
        val startBlock = (resume?.blockIndex ?: 0).coerceIn(0, blocks.lastIndex)
        var startChar = (resume?.charIndex ?: 0).coerceAtLeast(0)
        var nextToken: BreakToken? = null

        val isDarkBg = isDarkColor(space.themeBgArgb)

        for (bIdx in startBlock until blocks.size) {
            val block = blocks[bIdx]
            val style = block.style
            val isResumedBlock = (bIdx == startBlock && startChar > 0)

            // 1. Forced page break before block
            if (!isResumedBlock && style.pageBreakBefore && items.isNotEmpty() && !space.isInfiniteHeight) {
                nextToken = BreakToken(bIdx, 0)
                break
            }

            val fontPx = (space.fontSizePx * style.fontSizeScale).coerceIn(10f * space.density, 44f * space.density)
            val lineHeightRatio = when (block) {
                is EpubBlock.Heading -> style.lineHeightRatio ?: 1.35f
                is EpubBlock.Preformatted -> style.lineHeightRatio ?: 1.45f
                is EpubBlock.BlockQuote, is EpubBlock.ListItem, is EpubBlock.Paragraph -> space.lineHeightMultiplier
                else -> space.lineHeightMultiplier
            }
            val lineHeightPx = fontPx * lineHeightRatio
            val rawMarginTop = if (isResumedBlock) 0f else style.marginTopEm * fontPx
            // Discard top margin at start of page unless forced break
            val collapsedTop = if (items.isEmpty() && !style.pageBreakBefore) 0f
            else max(rawMarginTop, prevMarginBottom)
            val marginBottom = style.marginBottomEm * fontPx
            val leftMargin = style.marginLeftEm * fontPx
            val rightMargin = style.marginRightEm * fontPx

            when (block) {
                is EpubBlock.HorizontalRule -> {
                    val ruleH = max(1f * space.density, 1f)
                    val totalH = collapsedTop + ruleH + 8f * space.density
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val ruleY = y + collapsedTop + 4f * space.density
                    items += DrawItem.Decoration(
                        rect = FloatRect(leftMargin, ruleY, space.widthPx - rightMargin, ruleY + ruleH),
                        colorArgb = applyAlpha(space.themeFgArgb, 0.22f),
                        strokeWidthPx = ruleH
                    )
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ImageBlock -> {
                    val imgH = (space.heightPx.takeIf { it.isFinite() } ?: (360f * space.density))
                        .let { (it * 0.45f).coerceIn(120f * space.density, 360f * space.density) }
                    val totalH = collapsedTop + imgH
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val imgLeft = leftMargin
                    val imgRight = (space.widthPx - rightMargin).coerceAtLeast(imgLeft + 40f)
                    items += DrawItem.ImageItem(
                        rect = FloatRect(imgLeft, y + collapsedTop, imgRight, y + totalH),
                        entryPath = block.entryPath,
                        alt = block.alt
                    )
                    if (firstOffset < 0) firstOffset = block.charOffset
                    lastOffset = max(lastOffset, block.charOffset)
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                else -> {
                    val fullText = block.plainText
                    if (fullText.isEmpty()) {
                        startChar = 0
                        continue
                    }
                    if (startChar >= fullText.length) {
                        startChar = 0
                        continue
                    }

                    val quoteBarPad = if (block is EpubBlock.BlockQuote) 12f * space.density else 0f
                    val prePadH = if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val prePadV = if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val markerReserve = if (block is EpubBlock.ListItem) fontPx * 1.45f else 0f
                    val contentLeft = leftMargin + quoteBarPad + prePadH + markerReserve
                    val contentWidth = (space.widthPx - contentLeft - rightMargin - prePadH)
                        .coerceAtLeast(fontPx * 4f)
                    val firstIndentPx = if (!isResumedBlock && style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val letterSpacingPx = style.letterSpacingEm * fontPx
                    val isMono = style.monospace || block is EpubBlock.Preformatted
                    val metrics = shaper.fontMetrics(fontPx, style.bold, style.italic, isMono)

                    val remaining = fullText.substring(startChar)
                    val lines = breakLinesCLREQ(
                        text = remaining,
                        maxLineWidthPx = contentWidth,
                        firstLineIndentPx = firstIndentPx,
                        fontSizePx = fontPx,
                        bold = style.bold,
                        italic = style.italic,
                        monospace = isMono,
                        letterSpacingPx = letterSpacingPx
                    )
                    if (lines.isEmpty()) {
                        startChar = 0
                        continue
                    }

                    val availableH = space.heightPx - y - collapsedTop - prePadV * 2f
                    val maxLinesFit = if (space.isInfiniteHeight) {
                        lines.size
                    } else {
                        (availableH / lineHeightPx).toInt()
                    }

                    // Heading keep-with-next: avoid stranding heading at bottom of page without body lines
                    if (!space.isInfiniteHeight && block is EpubBlock.Heading && items.isNotEmpty() && lines.size <= 3) {
                        val neededForHeadingAnd2Lines = lines.size * lineHeightPx + space.fontSizePx * space.lineHeightMultiplier * 2f
                        if (neededForHeadingAnd2Lines > availableH) {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                    }

                    val linesToPlace: Int
                    if (space.isInfiniteHeight || maxLinesFit >= lines.size) {
                        linesToPlace = lines.size
                    } else if (maxLinesFit <= 0) {
                        if (items.isEmpty()) {
                            // Rule 7 relaxation: guarantee at least 1 line per page
                            linesToPlace = 1
                        } else {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                    } else {
                        // Orphan/widow control (default 2)
                        var candidate = maxLinesFit
                        val remainingAfter = lines.size - candidate
                        if (candidate < space.orphans && items.isNotEmpty()) {
                            nextToken = BreakToken(bIdx, startChar)
                            break
                        }
                        if (remainingAfter < space.widows && candidate - 1 >= space.orphans) {
                            candidate -= (space.widows - remainingAfter)
                        }
                        linesToPlace = candidate.coerceAtLeast(1)
                    }

                    val blockTop = y + collapsedTop
                    val blockTextHeight = linesToPlace * lineHeightPx
                    val blockBottom = blockTop + blockTextHeight + prePadV * 2f

                    // Optional block background (preformatted or CSS background; transparentize light bg in dark theme)
                    val rawBg = style.backgroundColorArgb
                    val resolvedBg = when {
                        block is EpubBlock.Preformatted -> applyAlpha(space.themeFgArgb, 0.06f)
                        rawBg != null && isDarkBg && isLightColor(rawBg) -> null
                        else -> rawBg
                    }
                    if (resolvedBg != null) {
                        items += DrawItem.Background(
                            rect = FloatRect(leftMargin, blockTop, space.widthPx - rightMargin, blockBottom),
                            colorArgb = resolvedBg,
                            cornerRadiusPx = if (block is EpubBlock.Preformatted) 6f * space.density else 0f
                        )
                    }

                    // Blockquote left bar
                    if (block is EpubBlock.BlockQuote) {
                        items += DrawItem.Border(
                            rect = FloatRect(leftMargin, blockTop + 2f * space.density, leftMargin + 3f * space.density, blockBottom - 2f * space.density),
                            colorArgb = applyAlpha(space.themeFgArgb, 0.25f),
                            strokeWidthPx = 3f * space.density
                        )
                    }

                    val adaptedFg = CssStylesheet.adaptColorForTheme(
                        style.colorArgb,
                        space.themeFgArgb,
                        space.themeBgArgb
                    ) ?: space.themeFgArgb
                    val textColor = if (block is EpubBlock.BlockQuote) applyAlpha(adaptedFg, 0.85f) else adaptedFg

                    var curY = blockTop + prePadV
                    val baselineOffset = (lineHeightPx - metrics.lineHeight) / 2f - metrics.ascent

                    for (lIdx in 0 until linesToPlace) {
                        val line = lines[lIdx]
                        val isFirstLine = (lIdx == 0 && !isResumedBlock)
                        val lineIndent = if (isFirstLine) firstIndentPx else 0f
                        val availableLineW = contentWidth - lineIndent
                        val startX: Float
                        val charPositions: FloatArray

                        val shouldJustify = style.textAlign == TextAlignMode.JUSTIFY &&
                            !line.isLastLineOfParagraph &&
                            line.text.length > 1

                        if (shouldJustify) {
                            startX = contentLeft + lineIndent
                            charPositions = computeJustifiedPositions(
                                text = line.text,
                                startX = startX,
                                targetWidth = availableLineW,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                compressLastPunct = line.endsWithCompressedPunct
                            )
                        } else {
                            startX = when (style.textAlign) {
                                TextAlignMode.CENTER -> contentLeft + lineIndent + (availableLineW - line.widthPx).coerceAtLeast(0f) / 2f
                                TextAlignMode.END -> contentLeft + lineIndent + (availableLineW - line.widthPx).coerceAtLeast(0f)
                                else -> contentLeft + lineIndent
                            }
                            charPositions = computeNaturalPositions(
                                text = line.text,
                                startX = startX,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                compressLastPunct = line.endsWithCompressedPunct
                            )
                        }

                        // List item marker drawn before first line
                        if (block is EpubBlock.ListItem && isFirstLine) {
                            val markerX = leftMargin + quoteBarPad
                            val markerPositions = computeNaturalPositions(
                                text = block.marker,
                                startX = markerX,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f
                            )
                            items += DrawItem.TextItem(
                                rect = FloatRect(markerX, curY, markerX + markerReserve, curY + lineHeightPx),
                                text = block.marker,
                                x = markerX,
                                baseline = curY + baselineOffset,
                                fontSizePx = fontPx,
                                colorArgb = textColor,
                                bold = style.bold,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f,
                                chapterIndex = chapterIndex,
                                blockId = block.id,
                                sourceStartOffset = block.charOffset,
                                charPositions = markerPositions
                            )
                        }

                        val sourceOffset = block.charOffset + fullText.codePointCount(0, startChar + line.startChar)
                        if (firstOffset < 0) firstOffset = sourceOffset
                        lastOffset = sourceOffset + line.text.codePointCount(0, line.text.length)

                        val absLineStart = startChar + line.startChar
                        val absLineEnd = startChar + line.endChar
                        val lineSpans = sliceSpans(blockSpans(block), absLineStart, absLineEnd, space.themeFgArgb, space.themeBgArgb)

                        items += DrawItem.TextItem(
                            rect = FloatRect(contentLeft, curY, contentLeft + contentWidth, curY + lineHeightPx),
                            text = line.text,
                            x = startX,
                            baseline = curY + baselineOffset,
                            fontSizePx = fontPx,
                            colorArgb = textColor,
                            bold = style.bold,
                            italic = style.italic,
                            monospace = isMono,
                            letterSpacingPx = letterSpacingPx,
                            chapterIndex = chapterIndex,
                            blockId = block.id,
                            sourceStartOffset = sourceOffset,
                            charPositions = charPositions,
                            spans = lineSpans,
                            isCompressedEndPunct = line.endsWithCompressedPunct
                        )
                        curY += lineHeightPx
                    }

                    y = blockBottom
                    prevMarginBottom = marginBottom

                    if (linesToPlace < lines.size) {
                        val resumeChar = startChar + lines[linesToPlace].startChar
                        nextToken = BreakToken(bIdx, resumeChar)
                        break
                    }

                    if (!space.isInfiniteHeight && style.pageBreakAfter && bIdx + 1 < blocks.size) {
                        nextToken = BreakToken(bIdx + 1, 0)
                        break
                    }
                }
            }
            startChar = 0
        }

        val safeFirst = if (firstOffset < 0) 0 else firstOffset
        return PageFragmentResult(
            items = items,
            startCharOffset = safeFirst,
            endCharOffset = max(safeFirst, lastOffset),
            usedHeightPx = y,
            nextBreakToken = nextToken
        )
    }

    /** Paginates an entire chapter into a deterministic page table. */
    fun paginateChapter(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace
    ): ChapterLayoutTable {
        val pages = mutableListOf<PageFragmentResult>()
        val tokens = mutableListOf<BreakToken>()
        var token: BreakToken? = BreakToken(0, 0)
        var guard = 0
        while (token != null && guard < 2000) {
            tokens += token
            val page = layout(chapterIndex, blocks, space, token)
            pages += page
            val next = page.nextBreakToken
            if (next == null || next == token) break
            token = next
            guard++
        }
        return ChapterLayoutTable(chapterIndex, pages, tokens)
    }

    /**
     * CLREQ-compliant greedy line breaker with:
     * - No line-start forbidden punctuation (避头点)
     * - No line-end forbidden punctuation (避尾点)
     * - Trailing punctuation compression up to 0.5em
     * - Surrogate-pair safety
     */
    private fun breakLinesCLREQ(
        text: String,
        maxLineWidthPx: Float,
        firstLineIndentPx: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): List<MeasuredLine> {
        val lines = mutableListOf<MeasuredLine>()
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        val len = text.length
        var start = 0
        var isFirst = true

        while (start < len) {
            val lineMax = (maxLineWidthPx - if (isFirst) firstLineIndentPx else 0f).coerceAtLeast(fontSizePx * 2f)
            var width = 0f
            var i = start
            var hitNewline = false

            while (i < len) {
                val ch = text[i]
                if (ch == '\n') {
                    hitNewline = true
                    break
                }
                val cw = widths[i]
                if (width + cw > lineMax && i > start) {
                    // Try trailing punctuation compression up to 0.5em before breaking
                    val compressible = ch in COMPRESSIBLE_END_PUNCT
                    if (compressible && width + cw - fontSizePx * 0.5f <= lineMax) {
                        width += cw - fontSizePx * 0.5f
                        i += if (Character.isHighSurrogate(ch) && i + 1 < len) 2 else 1
                        lines += MeasuredLine(
                            text = text.substring(start, i),
                            startChar = start,
                            endChar = i,
                            widthPx = width,
                            isLastLineOfParagraph = (i >= len),
                            endsWithCompressedPunct = true
                        )
                        start = i
                        isFirst = false
                        width = -1f
                        break
                    }
                    break
                }
                width += cw
                i++
            }

            if (width < 0f) continue // already emitted compressed line

            if (hitNewline) {
                lines += MeasuredLine(
                    text = text.substring(start, i),
                    startChar = start,
                    endChar = i,
                    widthPx = width,
                    isLastLineOfParagraph = true,
                    endsWithCompressedPunct = false
                )
                start = i + 1
                isFirst = true
                continue
            }

            var end = i
            if (end < len) {
                // Avoid splitting surrogate pair
                if (Character.isLowSurrogate(text[end])) end--
                // Apply CLREQ kinsoku rules: pull back if next char is forbidden at line start
                // or previous char is forbidden at line end
                var pullbacks = 0
                while (end > start + 1 && pullbacks < 4) {
                    val prev = text[end - 1]
                    val next = text[end]
                    if (next in ChineseTextLayout.NO_LINE_START || prev in ChineseTextLayout.NO_LINE_END) {
                        end--
                        if (end > start && Character.isLowSurrogate(text[end])) end--
                        pullbacks++
                    } else {
                        break
                    }
                }
                // Recompute width of adjusted slice
                var adjW = 0f
                for (k in start until end) adjW += widths[k]
                width = adjW
            }

            if (end <= start) end = (start + 1).coerceAtMost(len)
            val isLast = end >= len
            lines += MeasuredLine(
                text = text.substring(start, end),
                startChar = start,
                endChar = end,
                widthPx = width,
                isLastLineOfParagraph = isLast,
                endsWithCompressedPunct = false
            )
            start = end
            isFirst = false
        }
        return lines
    }

    private fun computeNaturalPositions(
        text: String,
        startX: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        compressLastPunct: Boolean = false
    ): FloatArray {
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
        }
        pos[text.length] = x
        return pos
    }

    /**
     * CLREQ justified alignment:
     * Distribute extra horizontal space to Latin word spaces first, then CJK inter-character gaps.
     */
    private fun computeJustifiedPositions(
        text: String,
        startX: Float,
        targetWidth: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        compressLastPunct: Boolean = false
    ): FloatArray {
        val widths = shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        var naturalW = 0f
        for (w in widths) naturalW += w
        val extra = (targetWidth - naturalW).coerceAtLeast(0f)

        val spaceIndices = mutableListOf<Int>()
        val cjkGapCount = (text.length - 1).coerceAtLeast(0)
        for (i in 0 until text.lastIndex) {
            if (text[i] == ' ') spaceIndices += i
        }

        val perSpaceExtra = if (spaceIndices.isNotEmpty()) {
            (extra * 0.65f / spaceIndices.size).coerceAtMost(fontSizePx * 0.45f)
        } else 0f
        val remainingExtra = (extra - perSpaceExtra * spaceIndices.size).coerceAtLeast(0f)
        val perCharExtra = if (cjkGapCount > 0) (remainingExtra / cjkGapCount).coerceAtMost(fontSizePx * 0.35f) else 0f

        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
            if (i < text.lastIndex) {
                x += perCharExtra
                if (text[i] == ' ') x += perSpaceExtra
            }
        }
        pos[text.length] = x
        return pos
    }


    private fun blockSpans(block: EpubBlock): List<InlineSpan> = when (block) {
        is EpubBlock.Heading -> block.spans
        is EpubBlock.Paragraph -> block.spans
        is EpubBlock.BlockQuote -> block.spans
        is EpubBlock.ListItem -> block.spans
        else -> emptyList()
    }

    private fun sliceSpans(
        spans: List<InlineSpan>,
        lineStart: Int,
        lineEnd: Int,
        themeFgArgb: Long,
        themeBgArgb: Long
    ): List<InlineSpan> {
        if (spans.isEmpty() || lineEnd <= lineStart) return emptyList()
        return spans.mapNotNull { span ->
            val ovStart = maxOf(span.start, lineStart)
            val ovEnd = minOf(span.end, lineEnd)
            if (ovEnd <= ovStart) return@mapNotNull null
            val adaptedColor = CssStylesheet.adaptColorForTheme(span.colorArgb, themeFgArgb, themeBgArgb)
            span.copy(
                start = ovStart - lineStart,
                end = ovEnd - lineStart,
                colorArgb = adaptedColor
            )
        }
    }

    private fun isDarkColor(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return (0.299 * r + 0.587 * g + 0.114 * b) < 110
    }

    private fun isLightColor(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return (0.299 * r + 0.587 * g + 0.114 * b) > 200
    }

    private fun applyAlpha(argb: Long, alpha: Float): Long {
        val a = (alpha.coerceIn(0f, 1f) * 255f).toInt().toLong()
        return (a shl 24) or (argb and 0x00FFFFFFL)
    }

    companion object {
        private val COMPRESSIBLE_END_PUNCT = setOf('，', '。', '、', '；', '：', '）', '」', '』', '】', '》', '〉', '”', '’')
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubModels.kt`

```kotlin
package com.yuedu.reader.engine

/** Metadata extracted from an EPUB package document (OPF). */
data class BookMetadata(
    val title: String,
    val author: String = "",
    val description: String = "",
    val language: String = "",
    val identifier: String = "",
    val coverEntryPath: String? = null,
    val coverBytes: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BookMetadata) return false
        return title == other.title &&
            author == other.author &&
            description == other.description &&
            language == other.language &&
            identifier == other.identifier &&
            coverEntryPath == other.coverEntryPath &&
            coverBytes.contentEquals(other.coverBytes)
    }

    override fun hashCode(): Int {
        var result = title.hashCode()
        result = 31 * result + author.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + language.hashCode()
        result = 31 * result + identifier.hashCode()
        result = 31 * result + (coverEntryPath?.hashCode() ?: 0)
        result = 31 * result + (coverBytes?.contentHashCode() ?: 0)
        return result
    }
}

data class EpubManifestItem(
    val id: String,
    val href: String,
    val mediaType: String,
    val properties: String = ""
)

data class EpubTocEntry(
    val id: String,
    val title: String,
    val href: String,
    val fragment: String = "",
    val chapterIndex: Int = 0
)

/** Resolved inline text styling for a span inside a block. */
data class InlineSpan(
    val start: Int,
    val end: Int,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val superscript: Boolean = false,
    val subscript: Boolean = false,
    val monospace: Boolean = false,
    val colorArgb: Long? = null,
    val href: String? = null
)

enum class TextAlignMode {
    START, CENTER, END, JUSTIFY
}

/** Style properties resolved from CSS subset for a block element. */
data class BlockStyle(
    val fontSizeScale: Float = 1f,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val textAlign: TextAlignMode = TextAlignMode.JUSTIFY,
    val textIndentEm: Float = 0f,
    val lineHeightRatio: Float? = null,
    val letterSpacingEm: Float = 0f,
    val marginTopEm: Float = 0f,
    val marginBottomEm: Float = 0.65f,
    val marginLeftEm: Float = 0f,
    val marginRightEm: Float = 0f,
    val paddingLeftEm: Float = 0f,
    val paddingTopEm: Float = 0f,
    val paddingBottomEm: Float = 0f,
    val colorArgb: Long? = null,
    val backgroundColorArgb: Long? = null,
    val pageBreakBefore: Boolean = false,
    val pageBreakAfter: Boolean = false,
    val monospace: Boolean = false
)

sealed interface EpubBlock {
    val id: String
    val anchorIds: Set<String>
    val charOffset: Int
    val codePointLength: Int
    val plainText: String
    val style: BlockStyle

    data class Heading(
        override val id: String,
        val level: Int,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(
            fontSizeScale = when (level) {
                1 -> 1.45f
                2 -> 1.3f
                3 -> 1.18f
                4 -> 1.08f
                else -> 1.0f
            },
            bold = true,
            textAlign = TextAlignMode.START,
            marginTopEm = if (level <= 2) 1.0f else 0.7f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class Paragraph(
        override val id: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class BlockQuote(
        override val id: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f,
            marginLeftEm = 1.0f,
            paddingLeftEm = 0.75f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class ListItem(
        override val id: String,
        val marker: String,
        val text: String,
        val spans: List<InlineSpan> = emptyList(),
        val depth: Int = 0,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginBottomEm = 0.35f,
            marginLeftEm = 1.2f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class Preformatted(
        override val id: String,
        val text: String,
        override val style: BlockStyle = BlockStyle(
            fontSizeScale = 0.88f,
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f,
            paddingTopEm = 0.5f,
            paddingBottomEm = 0.5f,
            paddingLeftEm = 0.7f,
            monospace = true
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = text
        override val codePointLength: Int get() = text.codePointCount(0, text.length)
    }

    data class ImageBlock(
        override val id: String,
        val entryPath: String,
        val alt: String = "",
        val widthRatio: Float? = null,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.CENTER,
            marginTopEm = 0.6f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = alt
        override val codePointLength: Int get() = 0
    }

    data class HorizontalRule(
        override val id: String,
        override val style: BlockStyle = BlockStyle(
            marginTopEm = 0.8f,
            marginBottomEm = 0.8f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = ""
        override val codePointLength: Int get() = 0
    }
}

data class EpubChapter(
    val id: String,
    val href: String,
    val title: String,
    val blocks: List<EpubBlock>,
    val textLength: Int = blocks.sumOf { it.codePointLength }
) {
    /** Plain paragraph texts for sentence iteration and search. */
    val paragraphs: List<String>
        get() = blocks.mapNotNull { it.plainText.takeIf(String::isNotBlank) }
}

data class EpubBookData(
    val metadata: BookMetadata,
    val chapters: List<EpubChapter>,
    val toc: List<TocItem>,
    val tocEntries: List<EpubTocEntry>,
    val imageEntries: Map<String, String> = emptyMap(),
    val fontEntries: Map<String, ByteArray> = emptyMap()
) {
    val totalChars: Int = chapters.sumOf { it.textLength }.coerceAtLeast(1)
    val chapterStartOffsets: IntArray = IntArray(chapters.size).also { starts ->
        var acc = 0
        for (i in chapters.indices) {
            starts[i] = acc
            acc += chapters[i].textLength
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/EpubPackageParser.kt`

```kotlin
package com.yuedu.reader.engine

import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.net.URLDecoder
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest
import java.util.Collections
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import javax.xml.parsers.SAXParserFactory
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.helpers.DefaultHandler

/**
 * Pure-Kotlin EPUB 2/3 package parser.
 *
 * Handles container.xml, OPF metadata/manifest/spine, DRM vs font obfuscation detection,
 * IDPF/Adobe font de-obfuscation, NAV/NCX TOC resolution to spine chapter indices,
 * CSS subset collection, embedded images, and rich XHTML chapter extraction.
 */
object EpubPackageParser {
    const val MAX_FILE_BYTES = 200L * 1024L * 1024L
    private const val MAX_ENTRY_BYTES = 20 * 1024 * 1024
    private const val IDPF_OBFUSCATION = "http://www.idpf.org/2008/embedding"
    private const val ADOBE_OBFUSCATION = "http://ns.adobe.com/pdf/enc#RC"

    sealed interface ParseResult {
        data class Success(val book: EpubBookData) : ParseResult
        data class Corrupt(val reason: String) : ParseResult
        data class DrmProtected(val reason: String) : ParseResult
    }


    /**
     * Fast metadata-only parser used during batch EPUB import so we do not parse
     * every chapter or allocate heavy reading sessions for books the user hasn't opened.
     */
    fun parseMetadataOnly(bookFile: File): ParseResult {
        if (!bookFile.exists() || !bookFile.isFile) {
            return ParseResult.Corrupt("找不到 EPUB 文件")
        }
        if (!bookFile.extension.equals("epub", ignoreCase = true)) {
            return ParseResult.Corrupt("文件格式不是 EPUB")
        }
        if (bookFile.length() == 0L) {
            return ParseResult.Corrupt("EPUB 文件为空")
        }
        if (bookFile.length() > MAX_FILE_BYTES) {
            return ParseResult.Corrupt("EPUB 文件超过 200 MB")
        }
        return try {
            ZipFile(bookFile).use { archive ->
                val entries = Collections.list(archive.entries())
                if (entries.isEmpty()) return@use ParseResult.Corrupt("EPUB 文件为空")
                if (entries.size > 10_000) return@use ParseResult.Corrupt("EPUB 条目数超过 10000")
                val entryMap = buildEntryMap(entries)
                val hasHardDrm = entries.any { entry ->
                    val name = entry.name.lowercase(Locale.ROOT)
                    name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
                }
                if (hasHardDrm) return@use ParseResult.DrmProtected("该 EPUB 受 DRM 保护")
                readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                    for (item in EncryptionParser.parse(encXml)) {
                        val isFontObf = item.algorithm == IDPF_OBFUSCATION || item.algorithm == ADOBE_OBFUSCATION
                        if (!isFontObf) return@use ParseResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                    }
                }
                val container = readTextEntry(archive, entryMap, "META-INF/container.xml")
                    ?: return@use ParseResult.Corrupt("缺少 META-INF/container.xml")
                val opfPath = ContainerParser.parseRootfile(container)
                    ?: return@use ParseResult.Corrupt("container.xml 未指定 OPF 文件")
                val opfText = readTextEntry(archive, entryMap, opfPath)
                    ?: return@use ParseResult.Corrupt("缺少 OPF 文件")
                val opf = OpfParser.parse(opfText)
                    ?: return@use ParseResult.Corrupt("OPF 文件格式无效")
                if (opf.fixedLayout) return@use ParseResult.Corrupt("暂不支持固定版式 EPUB")
                if (opf.spine.isEmpty()) return@use ParseResult.Corrupt("EPUB 没有可读正文")
                val metadata = BookMetadata(
                    title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                    author = opf.author.orEmpty(),
                    description = opf.description.orEmpty(),
                    language = opf.language.orEmpty(),
                    identifier = opf.identifier.orEmpty()
                )
                ParseResult.Success(
                    EpubBookData(
                        metadata = metadata,
                        chapters = emptyList(),
                        toc = emptyList(),
                        tocEntries = emptyList()
                    )
                )
            }
        } catch (_: Exception) {
            ParseResult.Corrupt("EPUB 文件结构损坏")
        }
    }

    fun parse(bookFile: File): ParseResult {
        if (!bookFile.exists() || !bookFile.isFile) {
            return ParseResult.Corrupt("找不到 EPUB 文件")
        }
        if (!bookFile.extension.equals("epub", ignoreCase = true)) {
            return ParseResult.Corrupt("文件格式不是 EPUB")
        }
        if (bookFile.length() == 0L) {
            return ParseResult.Corrupt("EPUB 文件为空")
        }
        if (bookFile.length() > MAX_FILE_BYTES) {
            return ParseResult.Corrupt("EPUB 文件超过 200 MB")
        }

        return try {
            ZipFile(bookFile).use { archive ->
                val entries = Collections.list(archive.entries())
                if (entries.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 文件为空")
                }

                // Spec Section 2.4 ZIP safety guards: <= 10000 entries, <= 1 GB uncompressed, no '..' escape
                if (entries.size > 10_000) {
                    return@use ParseResult.Corrupt("EPUB 条目数超过 10000")
                }
                var declaredSize = 0L
                val maxUncompressed = 1024L * 1024L * 1024L
                entries.forEach { entry ->
                    val segs = entry.name.replace('\\', '/').split('/')
                    if (segs.any { it == ".." }) {
                        EpubDiagnostics.record(bookFile.name, entry.name, "ZIP路径包含非法..")
                        return@use ParseResult.Corrupt("EPUB 路径不安全")
                    }
                    if (entry.size > 0) declaredSize += entry.size
                    if (declaredSize > maxUncompressed) {
                        return@use ParseResult.Corrupt("EPUB 解压总量超过 1 GB")
                    }
                }

                val entryMap = buildEntryMap(entries)

                // Check unambiguous DRM marker files first
                val hasHardDrm = entries.any { entry ->
                    val name = entry.name.lowercase(Locale.ROOT)
                    name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
                }
                if (hasHardDrm) {
                    return@use ParseResult.DrmProtected("该 EPUB 受 DRM 保护")
                }

                // Parse encryption.xml carefully: distinguish DRM from benign font obfuscation
                val obfuscatedFonts = mutableMapOf<String, String>()
                readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                    val encItems = EncryptionParser.parse(encXml)
                    for (item in encItems) {
                        val isFontObfuscation = item.algorithm == IDPF_OBFUSCATION ||
                            item.algorithm == ADOBE_OBFUSCATION
                        if (!isFontObfuscation) {
                            return@use ParseResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                        }
                        obfuscatedFonts[normalizeZipKey(item.uri)] = item.algorithm
                    }
                }

                val container = readTextEntry(archive, entryMap, "META-INF/container.xml")
                if (container == null) {
                    EpubDiagnostics.record(bookFile.name, "container", "缺少 META-INF/container.xml")
                    return@use ParseResult.Corrupt("缺少 META-INF/container.xml")
                }
                val opfPath = ContainerParser.parseRootfile(container)
                    ?: return@use ParseResult.Corrupt("container.xml 未指定 OPF 文件")
                val opfText = readTextEntry(archive, entryMap, opfPath)
                    ?: return@use ParseResult.Corrupt("缺少 OPF 文件")
                val opf = OpfParser.parse(opfText)
                if (opf == null) {
                    EpubDiagnostics.record(bookFile.name, opfPath, "OPF 文件格式无效")
                    return@use ParseResult.Corrupt("OPF 文件格式无效")
                }
                if (opf.fixedLayout) {
                    return@use ParseResult.Corrupt("暂不支持固定版式 EPUB")
                }

                val opfBase = opfPath.substringBeforeLast('/', "")

                // Spec Section 2 cover lookup order: cover-image -> meta[name=cover] -> filename contains cover
                val coverItem = opf.manifest.values.firstOrNull {
                    it.properties.split(Regex("\\s+")).contains("cover-image")
                } ?: opf.coverId?.let { opf.manifest[it] }
                    ?: opf.manifest.values.firstOrNull {
                        it.mediaType.startsWith("image/", ignoreCase = true) &&
                            it.href.substringAfterLast('/').contains("cover", ignoreCase = true)
                    }
                val coverPath = coverItem?.let { resolveEntryPath(opfBase, it.href) }
                val coverBytes = coverPath?.let { readBytesEntry(archive, entryMap, it, 4 * 1024 * 1024) }

                // Collect global CSS stylesheets from manifest
                val globalCssSources = mutableListOf<String>()
                opf.manifest.values
                    .filter {
                        it.mediaType.equals("text/css", ignoreCase = true) ||
                            it.href.endsWith(".css", ignoreCase = true)
                    }
                    .forEach { cssItem ->
                        val cssPath = resolveEntryPath(opfBase, cssItem.href)
                        readTextEntry(archive, entryMap, cssPath)?.let(globalCssSources::add)
                    }

                // Collect embedded TTF/OTF font entries (with IDPF/Adobe de-obfuscation)
                val fontEntries = mutableMapOf<String, ByteArray>()
                opf.manifest.values
                    .filter { item ->
                        val lower = item.href.lowercase(Locale.ROOT)
                        lower.endsWith(".ttf") || lower.endsWith(".otf") ||
                            item.mediaType.contains("font-sfnt", ignoreCase = true) ||
                            item.mediaType.contains("truetype", ignoreCase = true) ||
                            item.mediaType.contains("opentype", ignoreCase = true)
                    }
                    .forEach { fontItem ->
                        val path = resolveEntryPath(opfBase, fontItem.href)
                        val rawBytes = readBytesEntry(archive, entryMap, path, 20 * 1024 * 1024) ?: return@forEach
                        val alg = obfuscatedFonts[normalizeZipKey(path)]
                        val finalBytes = when (alg) {
                            IDPF_OBFUSCATION -> deobfuscateIdpf(rawBytes, opf.identifier)
                            ADOBE_OBFUSCATION -> deobfuscateAdobe(rawBytes, opf.identifier)
                            else -> rawBytes
                        }
                        fontEntries[path] = finalBytes
                        fontEntries[fontItem.href.substringAfterLast('/')] = finalBytes
                    }

                // Build image path lookup map
                val imageEntries = mutableMapOf<String, String>()
                opf.manifest.values
                    .filter { it.mediaType.startsWith("image/", ignoreCase = true) }
                    .forEach { item ->
                        val resolved = resolveEntryPath(opfBase, item.href)
                        imageEntries[normalizeZipKey(resolved)] = resolved
                    }

                // Parse spine chapters in reading order
                val chapters = mutableListOf<EpubChapter>()
                val spinePathToChapterIndex = mutableMapOf<String, Int>()
                val baseStylesheet = CssStylesheet.parse(globalCssSources)

                opf.spine.forEach { itemId ->
                    val item = opf.manifest[itemId] ?: return@forEach
                    val chapterPath = resolveEntryPath(opfBase, item.href)
                    val chapterBase = chapterPath.substringBeforeLast('/', "")
                    val chapterText = readTextEntry(archive, entryMap, chapterPath)
                        ?: readTextEntry(archive, entryMap, item.href)
                        ?: return@forEach

                    val parsed = ChapterXhtmlParser.parse(
                        xhtml = chapterText,
                        chapterBase = chapterBase,
                        chapterIndex = chapters.size,
                        stylesheet = baseStylesheet,
                        readCss = { href ->
                            val cssPath = resolveEntryPath(chapterBase, href)
                            readTextEntry(archive, entryMap, cssPath)
                        },
                        resolveImagePath = { src ->
                            val resolved = resolveEntryPath(chapterBase, src)
                            if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                        }
                    )

                    if (parsed.blocks.isNotEmpty()) {
                        val idx = chapters.size
                        spinePathToChapterIndex[normalizeZipKey(chapterPath)] = idx
                        chapters += EpubChapter(
                            id = "chapter-$idx",
                            href = chapterPath,
                            title = parsed.title ?: "第 ${idx + 1} 章",
                            blocks = parsed.blocks
                        )
                    }
                }

                if (chapters.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 没有可读正文")
                }

                // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine chapters)
                val rawToc = parseToc(archive, entryMap, opfBase, opf)
                val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                    val cleanHref = entry.href.substringBefore('#')
                    val fragment = entry.href.substringAfter('#', "")
                    val resolvedHref = if (cleanHref.isNotEmpty()) {
                        val candidate = resolveEntryPath(entry.baseDir, cleanHref)
                        candidate
                    } else ""
                    val chapterIdx = resolveChapterIndex(
                        resolvedHref = resolvedHref,
                        rawHref = cleanHref,
                        spinePathToChapterIndex = spinePathToChapterIndex,
                        chapters = chapters,
                        fallbackIdx = idx.coerceIn(0, chapters.lastIndex)
                    )
                    EpubTocEntry(
                        id = "chapter-$chapterIdx",
                        title = entry.title,
                        href = resolvedHref,
                        fragment = fragment,
                        chapterIndex = chapterIdx
                    )
                }

                val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                    resolvedTocEntries
                } else {
                    chapters.mapIndexed { idx, ch ->
                        EpubTocEntry(id = ch.id, title = ch.title, href = ch.href, chapterIndex = idx)
                    }
                }

                val tocItems = tocEntries.mapIndexed { idx, entry ->
                    TocItem(id = entry.id, title = entry.title, index = entry.chapterIndex, fragment = entry.fragment)
                }

                // Backfill generic chapter titles from TOC if available
                val enrichedChapters = chapters.mapIndexed { idx, ch ->
                    if (ch.title.startsWith("第 ") && ch.title.endsWith(" 章")) {
                        val tocTitle = tocEntries.firstOrNull { it.chapterIndex == idx }?.title
                        if (!tocTitle.isNullOrBlank()) ch.copy(title = tocTitle) else ch
                    } else ch
                }

                val metadata = BookMetadata(
                    title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                    author = opf.author.orEmpty(),
                    description = opf.description.orEmpty(),
                    language = opf.language.orEmpty(),
                    identifier = opf.identifier.orEmpty(),
                    coverEntryPath = coverPath,
                    coverBytes = coverBytes
                )

                ParseResult.Success(
                    EpubBookData(
                        metadata = metadata,
                        chapters = enrichedChapters,
                        toc = tocItems,
                        tocEntries = tocEntries,
                        imageEntries = imageEntries,
                        fontEntries = fontEntries
                    )
                )
            }
        } catch (_: IllegalArgumentException) {
            ParseResult.Corrupt("EPUB 解压内容超过限制或结构无效")
        } catch (_: Exception) {
            ParseResult.Corrupt("EPUB 文件结构损坏")
        }
    }

    /** Reads raw image bytes from an EPUB archive for a given resolved entry path. */
    fun readEntryBytes(bookFile: File, entryPath: String, maxBytes: Int = 8 * 1024 * 1024): ByteArray? {
        if (!bookFile.exists()) return null
        return runCatching {
            ZipFile(bookFile).use { archive ->
                val map = buildEntryMap(Collections.list(archive.entries()))
                readBytesEntry(archive, map, entryPath, maxBytes)
            }
        }.getOrNull()
    }

    private fun resolveChapterIndex(
        resolvedHref: String,
        rawHref: String,
        spinePathToChapterIndex: Map<String, Int>,
        chapters: List<EpubChapter>,
        fallbackIdx: Int
    ): Int {
        if (resolvedHref.isNotEmpty()) {
            spinePathToChapterIndex[normalizeZipKey(resolvedHref)]?.let { return it }
        }
        val fileName = rawHref.substringAfterLast('/').lowercase(Locale.ROOT)
        if (fileName.isNotEmpty()) {
            val idx = chapters.indexOfFirst {
                it.href.substringAfterLast('/').equals(fileName, ignoreCase = true)
            }
            if (idx >= 0) return idx
        }
        return fallbackIdx
    }

    private data class RawTocItem(val href: String, val title: String, val baseDir: String)

    private fun parseToc(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        opfBase: String,
        opf: ParsedOpf
    ): List<RawTocItem> {
        val navItem = opf.manifest.values.firstOrNull { item ->
            item.properties.split(Regex("\\s+")).any { it.equals("nav", ignoreCase = true) }
        }
        if (navItem != null) {
            val path = resolveEntryPath(opfBase, navItem.href)
            val baseDir = path.substringBeforeLast('/', "")
            readTextEntry(archive, entryMap, path)?.let { text ->
                val items = NavParser.parse(text).map { RawTocItem(it.first, it.second, baseDir) }
                if (items.isNotEmpty()) return items
            }
        }
        val ncxItem = opf.manifest.values.firstOrNull {
            it.mediaType.equals("application/x-dtbncx+xml", ignoreCase = true) ||
                it.href.endsWith(".ncx", ignoreCase = true)
        }
        if (ncxItem != null) {
            val path = resolveEntryPath(opfBase, ncxItem.href)
            val baseDir = path.substringBeforeLast('/', "")
            readTextEntry(archive, entryMap, path)?.let { text ->
                val items = NcxParser.parse(text).map { RawTocItem(it.first, it.second, baseDir) }
                if (items.isNotEmpty()) return items
            }
        }
        return emptyList()
    }

    private fun buildEntryMap(entries: List<ZipEntry>): Map<String, ZipEntry> {
        val map = LinkedHashMap<String, ZipEntry>(entries.size * 2)
        entries.forEach { entry ->
            map[entry.name] = entry
            map[normalizeZipKey(entry.name)] = entry
        }
        return map
    }

    private fun normalizeZipKey(path: String): String {
        val decoded = urlDecodeSafe(path)
        return decoded.replace('\\', '/').trimStart('/').lowercase(Locale.ROOT)
    }

    private fun urlDecodeSafe(value: String): String =
        runCatching { URLDecoder.decode(value, "UTF-8") }.getOrDefault(value)

    private fun readBytesEntry(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        path: String,
        maxBytes: Int = MAX_ENTRY_BYTES
    ): ByteArray? {
        val entry = entryMap[path] ?: entryMap[normalizeZipKey(path)] ?: return null
        return archive.getInputStream(entry).use { input ->
            readBounded(input, maxBytes)
        }
    }

    private fun readBounded(input: InputStream, maxBytes: Int): ByteArray? {
        val buffer = ByteArray(8192)
        val out = java.io.ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }

    private fun readTextEntry(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        path: String
    ): String? {
        val bytes = readBytesEntry(archive, entryMap, path, MAX_ENTRY_BYTES) ?: return null
        return decodeTextBytes(bytes)
    }

    private fun decodeTextBytes(bytes: ByteArray): String {
        if (bytes.isEmpty()) return ""
        // BOM detection
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        }
        // Check XML encoding declaration in first 256 bytes
        val head = String(bytes, 0, minOf(bytes.size, 256), Charsets.ISO_8859_1)
        val encMatch = Regex("encoding\\s*=\\s*['\"]([^'\"]+)['\"]", RegexOption.IGNORE_CASE).find(head)
        val charset = encMatch?.groupValues?.getOrNull(1)?.let { name ->
            runCatching { Charset.forName(name) }.getOrNull()
        } ?: Charsets.UTF_8
        return charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE)
            .decode(ByteBuffer.wrap(bytes))
            .toString()
    }

    private fun deobfuscateIdpf(data: ByteArray, identifier: String?): ByteArray {
        if (identifier.isNullOrBlank() || data.size < 1040) return data
        val cleanId = identifier.replace(Regex("\\s+"), "")
        val key = MessageDigest.getInstance("SHA-1").digest(cleanId.toByteArray(Charsets.UTF_8))
        val out = data.copyOf()
        val limit = minOf(1040, out.size)
        for (i in 0 until limit) {
            out[i] = (out[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return out
    }

    private fun deobfuscateAdobe(data: ByteArray, identifier: String?): ByteArray {
        if (identifier.isNullOrBlank() || data.size < 1024) return data
        val hex = identifier.removePrefix("urn:uuid:").replace("-", "").replace(Regex("\\s+"), "")
        if (hex.length < 32) return data
        val key = ByteArray(16) { idx ->
            hex.substring(idx * 2, idx * 2 + 2).toIntOrNull(16)?.toByte() ?: 0
        }
        val out = data.copyOf()
        val limit = minOf(1024, out.size)
        for (i in 0 until limit) {
            out[i] = (out[i].toInt() xor key[i % key.size].toInt()).toByte()
        }
        return out
    }

    fun resolveEntryPath(base: String, href: String): String {
        val decoded = urlDecodeSafe(href.substringBefore('#').substringBefore('?')).replace('\\', '/')
        if (decoded.startsWith("/")) {
            return normalizePathSegments(decoded.trimStart('/'))
        }
        val combined = if (base.isEmpty()) decoded else "$base/$decoded"
        return normalizePathSegments(combined)
    }

    private fun normalizePathSegments(path: String): String {
        val resolved = mutableListOf<String>()
        path.split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> if (resolved.isNotEmpty()) resolved.removeAt(resolved.lastIndex)
                else -> resolved += segment
            }
        }
        return resolved.joinToString("/")
    }
}

private data class EncryptedItem(val uri: String, val algorithm: String)

private object EncryptionParser {
    fun parse(xml: String): List<EncryptedItem> {
        val items = mutableListOf<EncryptedItem>()
        val handler = object : DefaultHandler() {
            private var inEncryptedData = false
            private var algorithm = ""
            private var uri = ""

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "encrypteddata" -> {
                        inEncryptedData = true
                        algorithm = ""
                        uri = ""
                    }
                    "encryptionmethod" -> if (inEncryptedData) {
                        algorithm = attrs?.getValue("Algorithm").orEmpty()
                    }
                    "cipherreference" -> if (inEncryptedData) {
                        uri = attrs?.getValue("URI").orEmpty()
                    }
                }
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "encrypteddata" && inEncryptedData) {
                    if (uri.isNotEmpty()) items += EncryptedItem(uri, algorithm)
                    inEncryptedData = false
                }
            }
        }
        parseXmlSafe(xml, handler)
        return items
    }
}

private object ContainerParser {
    fun parseRootfile(xml: String): String? {
        var rootfile: String? = null
        val handler = object : DefaultHandler() {
            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "rootfile" && rootfile == null) {
                    rootfile = attrs?.getValue("full-path")
                }
            }
        }
        parseXmlSafe(xml, handler)
        return rootfile
    }
}

private data class ParsedOpf(
    val title: String?,
    val author: String?,
    val description: String?,
    val language: String?,
    val identifier: String?,
    val coverId: String?,
    val manifest: Map<String, EpubManifestItem>,
    val spine: List<String>,
    val fixedLayout: Boolean
)

private object OpfParser {
    fun parse(opfText: String): ParsedOpf? {
        val handler = OpfHandler()
        parseXmlSafe(opfText, handler) ?: return null
        return ParsedOpf(
            title = handler.title,
            author = handler.authors.joinToString("、").ifBlank { null },
            description = handler.description,
            language = handler.language,
            identifier = handler.identifier,
            coverId = handler.coverId,
            manifest = handler.manifest,
            spine = handler.spine,
            fixedLayout = handler.fixedLayout
        )
    }

    private class OpfHandler : DefaultHandler() {
        val manifest = linkedMapOf<String, EpubManifestItem>()
        val spine = mutableListOf<String>()
        val authors = mutableListOf<String>()
        var title: String? = null
        var description: String? = null
        var language: String? = null
        var identifier: String? = null
        var coverId: String? = null
        var fixedLayout = false

        private var inMetadata = false
        private var inSpine = false
        private var captureTag: String? = null
        private var currentMetaProperty: String? = null
        private val textBuf = StringBuilder()

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            val attributes = attrs ?: return
            when (name) {
                "metadata" -> inMetadata = true
                "spine" -> {
                    inSpine = true
                    if (attributes.getValue("rendition:layout")?.equals("pre-paginated", true) == true) {
                        fixedLayout = true
                    }
                }
                "item" -> {
                    val id = attributes.getValue("id").orEmpty()
                    if (id.isNotEmpty()) {
                        manifest[id] = EpubManifestItem(
                            id = id,
                            href = attributes.getValue("href").orEmpty(),
                            mediaType = attributes.getValue("media-type").orEmpty(),
                            properties = attributes.getValue("properties").orEmpty()
                        )
                    }
                }
                "itemref" -> if (inSpine) {
                    val linear = attributes.getValue("linear")
                    if (linear == null || !linear.equals("no", ignoreCase = true)) {
                        attributes.getValue("idref")?.let(spine::add)
                    }
                }
                "meta" -> if (inMetadata) {
                    val metaName = attributes.getValue("name")
                    if (metaName.equals("cover", ignoreCase = true)) {
                        coverId = attributes.getValue("content")
                    }
                    val prop = attributes.getValue("property")
                    if (prop.equals("rendition:layout", ignoreCase = true)) {
                        currentMetaProperty = "rendition:layout"
                        textBuf.clear()
                    }
                }
                "title", "creator", "description", "language", "identifier" -> if (inMetadata) {
                    captureTag = name
                    textBuf.clear()
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (ch == null) return
            if (captureTag != null || currentMetaProperty != null) {
                textBuf.appendRange(ch, start, start + length)
            }
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            when (name) {
                "metadata" -> inMetadata = false
                "spine" -> inSpine = false
                "meta" -> if (currentMetaProperty == "rendition:layout") {
                    if (textBuf.toString().trim().equals("pre-paginated", ignoreCase = true)) {
                        fixedLayout = true
                    }
                    currentMetaProperty = null
                    textBuf.clear()
                }
                "title" -> if (captureTag == "title") {
                    if (title == null) title = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
                "creator" -> if (captureTag == "creator") {
                    textBuf.toString().trim().takeIf(String::isNotEmpty)?.let(authors::add)
                    captureTag = null
                }
                "description" -> if (captureTag == "description") {
                    if (description == null) {
                        description = stripTags(textBuf.toString()).trim().ifBlank { null }
                    }
                    captureTag = null
                }
                "language" -> if (captureTag == "language") {
                    if (language == null) language = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
                "identifier" -> if (captureTag == "identifier") {
                    if (identifier == null) identifier = textBuf.toString().trim().ifBlank { null }
                    captureTag = null
                }
            }
        }
    }
}

private object NavParser {
    fun parse(xml: String): List<Pair<String, String>> {
        val entries = mutableListOf<Pair<String, String>>()
        val handler = object : DefaultHandler() {
            private var inNav = false
            private var navDepth = 0
            private var captureLink = false
            private var href = ""
            private val linkText = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "nav") {
                    if (inNav) {
                        navDepth++
                    } else {
                        val epubType = attrs?.getValue("epub:type")
                            ?: attrs?.getValue("http://www.idpf.org/2007/ops", "type")
                            ?: attrs?.getValue("type")
                        if (epubType?.contains("toc", ignoreCase = true) == true) {
                            inNav = true
                            navDepth = 1
                        }
                    }
                }
                if (inNav && name == "a") {
                    captureLink = true
                    href = attrs?.getValue("href").orEmpty()
                    linkText.clear()
                }
            }

            override fun characters(ch: CharArray?, start: Int, length: Int) {
                if (captureLink && ch != null) linkText.appendRange(ch, start, start + length)
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                if (name == "a" && captureLink) {
                    val title = normalizeWhitespace(linkText)
                    if (title.isNotEmpty()) entries += href to title
                    captureLink = false
                }
                if (name == "nav" && inNav) {
                    navDepth--
                    if (navDepth <= 0) inNav = false
                }
            }
        }
        parseXmlSafe(xml, handler)
        return entries
    }
}

private object NcxParser {
    private data class Frame(var title: String = "", var src: String = "")

    fun parse(xml: String): List<Pair<String, String>> {
        val entries = mutableListOf<Pair<String, String>>()
        val handler = object : DefaultHandler() {
            private val stack = ArrayDeque<Frame>()
            private var inNavLabel = false
            private var inText = false
            private val textBuf = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "navpoint" -> stack.addLast(Frame())
                    "navlabel" -> inNavLabel = true
                    "text" -> if (inNavLabel) {
                        inText = true
                        textBuf.clear()
                    }
                    "content" -> if (stack.isNotEmpty()) {
                        val src = attrs?.getValue("src").orEmpty()
                        if (stack.last().src.isEmpty()) stack.last().src = src
                    }
                }
            }

            override fun characters(ch: CharArray?, start: Int, length: Int) {
                if (inText && ch != null) textBuf.appendRange(ch, start, start + length)
            }

            override fun endElement(u: String?, localName: String?, qName: String?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "text" -> if (inText) {
                        val t = normalizeWhitespace(textBuf)
                        if (t.isNotEmpty() && stack.isNotEmpty() && stack.last().title.isEmpty()) {
                            stack.last().title = t
                        }
                        inText = false
                    }
                    "navlabel" -> inNavLabel = false
                    "navpoint" -> if (stack.isNotEmpty()) {
                        val frame = stack.removeLast()
                        if (frame.title.isNotEmpty()) entries += frame.src to frame.title
                    }
                }
            }
        }
        parseXmlSafe(xml, handler)
        return entries
    }
}

private data class ExtractedChapterContent(val title: String?, val blocks: List<EpubBlock>)

private object ChapterXhtmlParser {
    private val SKIP_TAGS = setOf("script", "style", "head", "noscript", "title")
    private val BLOCK_TAGS = setOf(
        "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote", "pre", "dd", "dt", "tr", "div", "section", "article"
    )
    private val HEADING_TAGS = setOf("h1", "h2", "h3", "h4", "h5", "h6")

    fun parse(
        xhtml: String,
        chapterBase: String,
        chapterIndex: Int,
        stylesheet: CssStylesheet,
        readCss: (String) -> String?,
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        // Collect per-chapter <link rel="stylesheet"> and <style> blocks
        val localCssSources = mutableListOf<String>()
        Regex("<link[^>]+href\\s*=\\s*['\"]([^'\"]+\\.css)['\"][^>]*>", RegexOption.IGNORE_CASE)
            .findAll(xhtml).forEach { match ->
                val href = match.groupValues[1]
                readCss(href)?.let(localCssSources::add)
            }
        Regex("(?is)<style[^>]*>(.*?)</style>").findAll(xhtml).forEach { match ->
            localCssSources += match.groupValues[1]
        }
        val mergedCss = if (localCssSources.isNotEmpty()) {
            val extra = CssStylesheet.parse(localCssSources)
            CssStylesheet(stylesheet.rules + extra.rules, stylesheet.fontFaces + extra.fontFaces)
        } else stylesheet

        // Pre-extract <title> from <head> as fallback
        val headTitle = Regex("(?is)<title[^>]*>(.*?)</title>").find(xhtml)
            ?.groupValues?.getOrNull(1)
            ?.let(::decodeHtmlEntities)
            ?.let(::normalizeWhitespace)
            ?.takeIf(String::isNotBlank)

        val handler = ChapterHandler(chapterIndex, mergedCss, resolveImagePath)
        val ok = parseXmlSafe(xhtml, handler)
        if (ok == null || handler.blocks.isEmpty()) {
            return parseFallback(xhtml, headTitle, chapterIndex, resolveImagePath)
        }
        return ExtractedChapterContent(
            title = handler.firstHeading ?: headTitle,
            blocks = handler.blocks
        )
    }

    private fun parseFallback(
        xhtml: String,
        headTitle: String?,
        chapterIndex: Int,
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        val cleaned = xhtml
            .replace(Regex("(?is)<head[^>]*>.*?</head>"), " ")
            .replace(Regex("(?is)<(script|style|noscript)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|h[1-6]|li|blockquote|tr|section|article)>"), "\n")

        val blocks = mutableListOf<EpubBlock>()
        var charOffset = 0
        var blockIdx = 0

        val plain = decodeHtmlEntities(cleaned.replace(Regex("(?is)<[^>]+>"), " "))
        plain.split(Regex("\\n+")).forEach { rawLine ->
            val text = normalizeWhitespace(rawLine)
            if (text.isNotEmpty()) {
                val block = EpubBlock.Paragraph(
                    id = "c$chapterIndex-b${blockIdx++}",
                    text = text,
                    charOffset = charOffset
                )
                blocks += block
                charOffset += block.codePointLength
            }
        }
        return ExtractedChapterContent(headTitle, blocks)
    }

    private class ChapterHandler(
        private val chapterIndex: Int,
        private val stylesheet: CssStylesheet,
        private val resolveImagePath: (String) -> String?
    ) : DefaultHandler() {
        val blocks = mutableListOf<EpubBlock>()
        var firstHeading: String? = null

        private val elementStack = mutableListOf<CssStylesheet.ElementNode>()
        private var skipDepth = 0
        private var charOffset = 0
        private var blockCounter = 0

        private var activeBlockTag: String? = null
        private var activeBlockStyle: BlockStyle = BlockStyle()
        private var activeAnchors = mutableSetOf<String>()
        private val inlineText = StringBuilder()
        private val activeSpans = mutableListOf<InlineSpan>()
        private val openSpanStack = ArrayDeque<OpenSpan>()
        private val listCounters = ArrayDeque<Int?>() // null = ul, int = ol counter

        private data class OpenSpan(
            val tag: String,
            val start: Int,
            val bold: Boolean = false,
            val italic: Boolean = false,
            val underline: Boolean = false,
            val strikethrough: Boolean = false,
            val superscript: Boolean = false,
            val subscript: Boolean = false,
            val monospace: Boolean = false,
            val colorArgb: Long? = null,
            val href: String? = null
        )

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                skipDepth++
                return
            }
            if (skipDepth > 0) return

            val idAttr = attrs?.getValue("id")?.takeIf(String::isNotBlank)
            val classAttr = attrs?.getValue("class").orEmpty()
                .split(Regex("\\s+")).filter(String::isNotBlank).toSet()
            val styleAttr = attrs?.getValue("style")

            val node = CssStylesheet.ElementNode(name, idAttr, classAttr, styleAttr)
            elementStack += node

            if (idAttr != null) activeAnchors += idAttr

            when (name) {
                "ul" -> listCounters.addLast(null)
                "ol" -> listCounters.addLast(0)
                "br" -> if (activeBlockTag != null) inlineText.append('\n')
                "hr" -> {
                    flushBlock()
                    val decls = stylesheet.resolveDeclarations(elementStack)
                    val style = stylesheet.applyToBlockStyle(BlockStyle(marginTopEm = 0.8f, marginBottomEm = 0.8f), decls)
                    blocks += EpubBlock.HorizontalRule(
                        id = "c$chapterIndex-b${blockCounter++}",
                        style = style,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset
                    )
                    activeAnchors.clear()
                }
                "img", "image" -> {
                    val src = attrs?.getValue("src")
                        ?: attrs?.getValue("xlink:href")
                        ?: attrs?.getValue("href")
                    if (!src.isNullOrBlank()) {
                        val resolved = resolveImagePath(src)
                        if (resolved != null) {
                            flushBlock()
                            val alt = attrs?.getValue("alt").orEmpty()
                            val decls = stylesheet.resolveDeclarations(elementStack)
                            val style = stylesheet.applyToBlockStyle(
                                BlockStyle(textAlign = TextAlignMode.CENTER, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                                decls
                            )
                            blocks += EpubBlock.ImageBlock(
                                id = "c$chapterIndex-b${blockCounter++}",
                                entryPath = resolved,
                                alt = alt,
                                style = style,
                                anchorIds = activeAnchors.toSet(),
                                charOffset = charOffset
                            )
                            activeAnchors.clear()
                        }
                    }
                }
                in BLOCK_TAGS -> {
                    if (inlineText.isNotEmpty()) flushBlock()
                    if (name == "li" && listCounters.isNotEmpty()) {
                        val top = listCounters.last()
                        if (top != null) {
                            listCounters.removeLast()
                            listCounters.addLast(top + 1)
                        }
                    }
                    activeBlockTag = name
                    val decls = stylesheet.resolveDeclarations(elementStack)
                    val base = defaultStyleForTag(name)
                    activeBlockStyle = stylesheet.applyToBlockStyle(base, decls)
                }
                "b", "strong", "i", "em", "u", "s", "del", "sup", "sub", "code", "a", "span" -> {
                    val decls = styleAttr?.let(CssStylesheet::parseDeclarations).orEmpty()
                    val color = decls["color"]?.let(CssStylesheet::parseColorArgb)
                    val isBold = name == "b" || name == "strong" ||
                        decls["font-weight"]?.let { it == "bold" || (it.toIntOrNull() ?: 0) >= 600 } == true
                    val isItalic = name == "i" || name == "em" || decls["font-style"] == "italic"
                    val isUnderline = name == "u" || decls["text-decoration"]?.contains("underline") == true
                    val isStrike = name == "s" || name == "del" || decls["text-decoration"]?.contains("line-through") == true
                    val isMono = name == "code"
                    val href = if (name == "a") attrs?.getValue("href") else null
                    openSpanStack.addLast(
                        OpenSpan(
                            tag = name,
                            start = inlineText.length,
                            bold = isBold,
                            italic = isItalic,
                            underline = isUnderline,
                            strikethrough = isStrike,
                            superscript = name == "sup",
                            subscript = name == "sub",
                            monospace = isMono,
                            colorArgb = color,
                            href = href
                        )
                    )
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (skipDepth > 0 || ch == null) return
            inlineText.appendRange(ch, start, start + length)
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                if (skipDepth > 0) skipDepth--
                return
            }
            if (skipDepth > 0) return

            if (openSpanStack.isNotEmpty() && openSpanStack.last().tag == name) {
                val span = openSpanStack.removeLast()
                val end = inlineText.length
                if (end > span.start && (span.bold || span.italic || span.underline || span.strikethrough ||
                        span.superscript || span.subscript || span.monospace || span.colorArgb != null || span.href != null)
                ) {
                    activeSpans += InlineSpan(
                        start = span.start,
                        end = end,
                        bold = span.bold,
                        italic = span.italic,
                        underline = span.underline,
                        strikethrough = span.strikethrough,
                        superscript = span.superscript,
                        subscript = span.subscript,
                        monospace = span.monospace,
                        colorArgb = span.colorArgb,
                        href = span.href
                    )
                }
            }

            if (name in BLOCK_TAGS) flushBlock()
            if ((name == "ul" || name == "ol") && listCounters.isNotEmpty()) listCounters.removeLast()
            if (elementStack.isNotEmpty()) elementStack.removeAt(elementStack.lastIndex)
        }

        private fun flushBlock() {
            val raw = inlineText.toString()
            val tag = activeBlockTag ?: "p"
            val preservePre = tag == "pre"

            val (text, spans) = if (preservePre) {
                raw.trim('\r', '\n') to emptyList()
            } else {
                normalizeWithSpans(raw, activeSpans)
            }

            inlineText.clear()
            activeSpans.clear()
            openSpanStack.clear()

            if (text.isNotEmpty()) {
                val blockId = "c$chapterIndex-b${blockCounter++}"
                val anchors = activeAnchors.toSet()
                activeAnchors.clear()

                val block: EpubBlock = when {
                    tag in HEADING_TAGS -> {
                        val level = tag.substring(1).toIntOrNull() ?: 1
                        if (firstHeading == null) firstHeading = text
                        EpubBlock.Heading(blockId, level, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "blockquote" -> {
                        EpubBlock.BlockQuote(blockId, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "li" -> {
                        val depth = (listCounters.size - 1).coerceAtLeast(0)
                        val counter = listCounters.lastOrNull()
                        val marker = if (counter != null) "$counter." else "•"
                        EpubBlock.ListItem(blockId, marker, text, spans, depth, activeBlockStyle, anchors, charOffset)
                    }
                    tag == "pre" -> {
                        EpubBlock.Preformatted(blockId, text, activeBlockStyle, anchors, charOffset)
                    }
                    else -> {
                        EpubBlock.Paragraph(blockId, text, spans, activeBlockStyle, anchors, charOffset)
                    }
                }
                blocks += block
                charOffset += block.codePointLength
            }
            activeBlockTag = null
            activeBlockStyle = BlockStyle()
        }

        private fun defaultStyleForTag(tag: String): BlockStyle = when (tag) {
            "h1" -> BlockStyle(fontSizeScale = 1.45f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 1.0f, marginBottomEm = 0.6f)
            "h2" -> BlockStyle(fontSizeScale = 1.3f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.9f, marginBottomEm = 0.55f)
            "h3" -> BlockStyle(fontSizeScale = 1.18f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.7f, marginBottomEm = 0.45f)
            "h4" -> BlockStyle(fontSizeScale = 1.08f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.4f)
            "h5", "h6" -> BlockStyle(fontSizeScale = 1.0f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.35f)
            "blockquote" -> BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, marginLeftEm = 0.9f, paddingLeftEm = 0.75f)
            "pre" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, paddingTopEm = 0.5f, paddingBottomEm = 0.5f, paddingLeftEm = 0.7f, monospace = true)
            "li" -> BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.35f, marginLeftEm = 1.2f)
            else -> BlockStyle()
        }
    }
}

private fun normalizeWithSpans(raw: String, spans: List<InlineSpan>): Pair<String, List<InlineSpan>> {
    if (raw.isEmpty()) return "" to emptyList()
    val indexMap = IntArray(raw.length + 1)
    val out = StringBuilder(raw.length)
    var prevSpace = true // trims leading spaces

    for (i in raw.indices) {
        val ch = raw[i]
        indexMap[i] = out.length
        when {
            ch == '\n' -> {
                if (out.isNotEmpty() && out.last() != '\n') {
                    out.append('\n')
                    prevSpace = true
                }
            }
            ch == '\r' || ch == '\t' || ch == ' ' || ch == '\u00A0' -> {
                if (!prevSpace) {
                    out.append(' ')
                    prevSpace = true
                }
            }
            else -> {
                out.append(ch)
                prevSpace = false
            }
        }
    }
    while (out.isNotEmpty() && (out.last() == ' ' || out.last() == '\n')) {
        out.deleteCharAt(out.lastIndex)
    }
    indexMap[raw.length] = out.length
    val finalText = out.toString()
    if (spans.isEmpty() || finalText.isEmpty()) return finalText to emptyList()

    val mappedSpans = spans.mapNotNull { span ->
        val ns = indexMap[span.start.coerceIn(0, raw.length)].coerceIn(0, finalText.length)
        val ne = indexMap[span.end.coerceIn(0, raw.length)].coerceIn(0, finalText.length)
        if (ne > ns) span.copy(start = ns, end = ne) else null
    }
    return finalText to mappedSpans
}

private val DOCTYPE_REGEX = Regex("""(?is)<!DOCTYPE\s+[^\]>]+(?:\[[^\]]*\])?\s*>""")
private val HTML_ENTITY_NUMERIC_MAP = mapOf(
    "nbsp" to "&#160;",
    "ensp" to "&#8194;",
    "emsp" to "&#8195;",
    "thinsp" to "&#8201;",
    "mdash" to "&#8212;",
    "ndash" to "&#8211;",
    "hellip" to "&#8230;",
    "ldquo" to "&#8220;",
    "rdquo" to "&#8221;",
    "lsquo" to "&#8216;",
    "rsquo" to "&#8217;",
    "middot" to "&#183;",
    "copy" to "&#169;",
    "reg" to "&#174;",
    "trade" to "&#8482;",
    "laquo" to "&#171;",
    "raquo" to "&#187;",
    "times" to "&#215;",
    "divide" to "&#247;",
    "plusmn" to "&#177;",
    "deg" to "&#176;",
    "sect" to "&#167;",
    "para" to "&#182;",
    "bull" to "&#8226;",
    "rarr" to "&#8594;",
    "larr" to "&#8592;",
    "shy" to "&#173;",
    "zwj" to "&#8205;",
    "zwnj" to "&#8204;"
)
private val NAMED_ENTITY_REGEX = Regex("&([a-zA-Z]+);")

/**
 * Strips DOCTYPE declarations safely (preventing XXE while avoiding SAX rejection of
 * standard XHTML 1.1 EPUBs) and replaces common HTML named entities with numeric references.
 */
internal fun preprocessXhtmlForSax(xml: String): String {
    val noDoctype = DOCTYPE_REGEX.replace(xml, "")
    return NAMED_ENTITY_REGEX.replace(noDoctype) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp", "lt", "gt", "quot", "apos" -> m.value
            else -> HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)] ?: " "
        }
    }
}

private fun parseXmlSafe(xml: String, handler: DefaultHandler): Boolean? {
    return try {
        val sanitized = preprocessXhtmlForSax(xml)
        val factory = SAXParserFactory.newInstance().apply {
            isNamespaceAware = true
            runCatching {
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                setFeature("http://xml.org/sax/features/external-general-entities", false)
                setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            }
        }
        val parser = factory.newSAXParser()
        parser.xmlReader.contentHandler = handler
        parser.xmlReader.parse(InputSource(ByteArrayInputStream(sanitized.toByteArray(Charsets.UTF_8))))
        true
    } catch (_: Throwable) {
        null
    }
}

private fun normalizeWhitespace(text: CharSequence): String =
    text.toString()
        .replace(Regex("[\\u00A0\\t\\r\\n]+"), " ")
        .replace(Regex(" +"), " ")
        .trim()

private fun stripTags(text: String): String =
    decodeHtmlEntities(text.replace(Regex("(?is)<[^>]+>"), " "))
        .replace(Regex("\\s+"), " ")
        .trim()

internal fun decodeHtmlEntities(text: String): String {
    var s = text
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&apos;", "'")
        .replace("&nbsp;", " ")
        .replace("&mdash;", "—")
        .replace("&ndash;", "–")
        .replace("&hellip;", "…")
        .replace("&ldquo;", "“")
        .replace("&rdquo;", "”")
        .replace("&lsquo;", "‘")
        .replace("&rsquo;", "’")
        .replace("&middot;", "·")
        .replace("&copy;", "©")
    s = Regex("&#x([0-9a-fA-F]+);").replace(s) { m ->
        val cp = m.groupValues[1].toIntOrNull(16) ?: return@replace m.value
        runCatching { String(Character.toChars(cp)) }.getOrDefault(m.value)
    }
    s = Regex("&#([0-9]+);").replace(s) { m ->
        val cp = m.groupValues[1].toIntOrNull() ?: return@replace m.value
        runCatching { String(Character.toChars(cp)) }.getOrDefault(m.value)
    }
    return s
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ImportService.kt`

```kotlin
package com.yuedu.reader.engine

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.PersistedFontRecord
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ImportOutcome(
    val importedIndices: Set<Int>,
    val failures: Map<Int, String>,
    val importedFiles: Map<Int, File> = emptyMap(),
    val importedHashes: Map<Int, String> = emptyMap()
) {
    val succeeded: Boolean get() = importedIndices.isNotEmpty()
}

object ImportHashHelper {
    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buf)
                if (read < 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}

interface ImportService {
    suspend fun candidatesFromUris(uris: List<Uri>): List<ImportFileCandidate>
    suspend fun importFiles(selectedIndices: Set<Int>): ImportOutcome
    suspend fun importFontFromUri(uri: Uri): Result<PersistedFontRecord>
    fun registerExistingHashes(hashes: Set<String>) = Unit
}

private data class ImportUriSource(
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long
)

/**
 * Storage Access Framework (SAF) importer.
 * Zero broad storage permissions required — works solely with URIs returned by
 * `OpenMultipleDocuments` (EPUB) and `OpenDocument` (TTF/OTF fonts).
 * Stores imported EPUBs atomically under `filesDir/books/<sha256>.epub`.
 */
class RealImportService(
    private val context: Context
) : ImportService {
    private var candidates = emptyList<ImportUriSource>()
    private val existingHashes = mutableSetOf<String>()

    override fun registerExistingHashes(hashes: Set<String>) {
        existingHashes.clear()
        existingHashes.addAll(hashes.filter(String::isNotBlank))
    }

    override suspend fun candidatesFromUris(uris: List<Uri>): List<ImportFileCandidate> =
        withContext(Dispatchers.IO) {
            candidates = uris.mapNotNull { uri ->
                val name = getName(uri).substringAfterLast('/')
                if (name.endsWith(".epub", ignoreCase = true) || isEpubMime(uri)) {
                    ImportUriSource(uri, name.ifBlank { "book.epub" }, getSize(uri))
                } else null
            }
            candidates.map { src -> ImportFileCandidate(src.displayName, formatSize(src.sizeBytes)) }
        }

    override suspend fun importFiles(selectedIndices: Set<Int>): ImportOutcome =
        withContext(Dispatchers.IO) {
            if (selectedIndices.isEmpty()) return@withContext ImportOutcome(emptySet(), emptyMap())
            val importedIndices = mutableSetOf<Int>()
            val importedFiles = mutableMapOf<Int, File>()
            val importedHashes = mutableMapOf<Int, String>()
            val batchHashes = mutableSetOf<String>()
            val failures = linkedMapOf<Int, String>()

            val booksDir = File(context.filesDir, "books").apply { mkdirs() }
            selectedIndices.forEach { index ->
                val source = candidates.getOrNull(index)
                if (source == null) {
                    failures[index] = "文件不存在"
                    return@forEach
                }
                val input = runCatching { context.contentResolver.openInputStream(source.uri) }.getOrNull()
                    ?: run {
                        failures[index] = "无法读取文件"
                        return@forEach
                    }

                val tempTarget = File(booksDir, "tmp-${System.nanoTime()}.epub")
                try {
                    val digest = MessageDigest.getInstance("SHA-256")
                    var copied = 0L
                    var headerRead = 0
                    val header = ByteArray(4)

                    input.use { src ->
                        tempTarget.outputStream().use { destination ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            while (true) {
                                val read = src.read(buffer)
                                if (read < 0) break
                                if (headerRead < 4) {
                                    val copyLen = minOf(4 - headerRead, read)
                                    System.arraycopy(buffer, 0, header, headerRead, copyLen)
                                    headerRead += copyLen
                                }
                                copied += read
                                if (copied > EpubPackageParser.MAX_FILE_BYTES) {
                                    throw FileTooLargeException()
                                }
                                digest.update(buffer, 0, read)
                                destination.write(buffer, 0, read)
                            }
                        }
                    }

                    if (copied == 0L) {
                        tempTarget.delete()
                        failures[index] = "EPUB 文件为空"
                        return@forEach
                    }
                    val isZip = headerRead >= 2 && header[0] == 'P'.code.toByte() && header[1] == 'K'.code.toByte()
                    if (!isZip) {
                        tempTarget.delete()
                        failures[index] = "EPUB 文件已损坏"
                        return@forEach
                    }

                    val hash = digest.digest().joinToString("") { "%02x".format(it) }
                    if (hash in existingHashes || hash in batchHashes) {
                        tempTarget.delete()
                        failures[index] = "该图书已在书库中"
                        return@forEach
                    }

                    // Store strictly by SHA-256 digest: books/<sha256>.epub
                    val target = File(booksDir, "$hash.epub")
                    if (target.exists()) target.delete()
                    if (!tempTarget.renameTo(target)) {
                        tempTarget.copyTo(target, overwrite = true)
                        tempTarget.delete()
                    }
                    batchHashes += hash
                    existingHashes += hash
                    importedIndices += index
                    importedFiles[index] = target
                    importedHashes[index] = hash
                } catch (_: FileTooLargeException) {
                    tempTarget.delete()
                    failures[index] = "超过 200 MB"
                } catch (_: Exception) {
                    tempTarget.delete()
                    failures[index] = "文件读取失败"
                }
            }
            ImportOutcome(importedIndices, failures, importedFiles, importedHashes)
        }

    /** Copies a real TTF/OTF font file selected via SAF into `filesDir/fonts/` (max 50 MB). */
    override suspend fun importFontFromUri(uri: Uri): Result<PersistedFontRecord> =
        withContext(Dispatchers.IO) {
            val rawName = getName(uri).substringAfterLast('/')
            val lower = rawName.lowercase()
            if (!lower.endsWith(".ttf") && !lower.endsWith(".otf")) {
                return@withContext Result.failure(IllegalArgumentException("仅支持 TTF 或 OTF 字体文件"))
            }
            val fontsDir = File(context.filesDir, "fonts").apply { mkdirs() }
            val safeFileName = sanitizeFileName(rawName)
            val tempFile = File(fontsDir, "tmp-${System.nanoTime()}-$safeFileName")
            try {
                val input = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.failure(IllegalStateException("无法读取字体文件"))
                var copied = 0L
                input.use { src ->
                    tempFile.outputStream().use { dst ->
                        val buf = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val read = src.read(buf)
                            if (read < 0) break
                            copied += read
                            if (copied > MAX_FONT_BYTES) throw FileTooLargeException()
                            dst.write(buf, 0, read)
                        }
                    }
                }
                if (copied < 1024L) {
                    tempFile.delete()
                    return@withContext Result.failure(IllegalArgumentException("字体文件无效"))
                }
                val hash = ImportHashHelper.sha256(tempFile).take(12)
                val finalFile = File(fontsDir, "$hash-$safeFileName")
                if (!tempFile.renameTo(finalFile)) {
                    tempFile.copyTo(finalFile, overwrite = true)
                    tempFile.delete()
                }
                val displayName = rawName.substringBeforeLast('.').ifBlank { "自定义字体" }
                Result.success(PersistedFontRecord(name = displayName, filePath = finalFile.absolutePath))
            } catch (_: FileTooLargeException) {
                tempFile.delete()
                Result.failure(IllegalArgumentException("字体文件超过 50 MB"))
            } catch (e: Exception) {
                tempFile.delete()
                Result.failure(e)
            }
        }

    private class FileTooLargeException : RuntimeException()

    private fun isEpubMime(uri: Uri): Boolean =
        runCatching { context.contentResolver.getType(uri) }
            .getOrNull()?.equals("application/epub+zip", ignoreCase = true) == true

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .replace("..", "_")
            .trim()
            .ifBlank { "font.ttf" }

    private fun getName(uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    if (index >= 0) return cursor.getString(index).orEmpty()
                }
            }
        }
        return uri.lastPathSegment.orEmpty()
    }

    private fun getSize(uri: Uri): Long {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(DocumentsContract.Document.COLUMN_SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    if (index >= 0) return cursor.getLong(index)
                }
            }
        }
        return 0L
    }

    private fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) "%.1f MB".format(mb) else "${bytes / 1024L} KB"
    }

    companion object {
        const val MAX_FONT_BYTES = 50L * 1024L * 1024L
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/NativeEngines.kt`

```kotlin
package com.yuedu.reader.engine

import android.util.Base64
import com.yuedu.reader.R
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class LocalizedEngineException(val messageRes: Int) : IllegalArgumentException()

data class WebDavConfig(
    val baseUrl: String,
    val user: String,
    val password: String
) {
    val normalizedBaseUrl: String get() = baseUrl.trim().trimEnd('/')
}

sealed interface WebDavSyncResult {
    data class Success(val merged: SyncSnapshot, val etag: String?, val syncedAtRes: Int = R.string.just_now) : WebDavSyncResult
    data object AuthExpired : WebDavSyncResult
    data object Offline : WebDavSyncResult
    data object VersionTooOld : WebDavSyncResult
    data class Failure(val message: String) : WebDavSyncResult
}

/**
 * Full WebDAV sync engine over standard [HttpURLConnection].
 *
 * - Remote layout: `<baseUrl>/yuedu/sync_state.json` and `<baseUrl>/yuedu/books/<sha256>.epub`.
 * - Conditional uploads use HTTP `If-Match` ETag; on HTTP 412 conflict, automatically
 *   re-pulls and re-merges via [SyncMergeEngine].
 * - Removes deleted remote book files cleanly after tombstone merge.
 */
class WebDavSyncEngine {
    suspend fun testWebDav(url: String, user: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val cleanUrl = url.trim()
            if (!cleanUrl.startsWith("https://")) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_https_required))
            }
            if (user.isBlank() || password.isBlank()) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_credentials_required))
            }
            var connection: HttpURLConnection? = null
            try {
                connection = openAuthConnection(cleanUrl, "PROPFIND", user, password).apply {
                    setRequestProperty("Depth", "0")
                }
                val code = connection.responseCode
                when {
                    code in 200..299 || code == 207 -> Result.success(Unit)
                    code == 401 || code == 403 -> Result.failure(LocalizedEngineException(R.string.error_credentials_invalid))
                    else -> Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
                }
            } catch (_: Exception) {
                Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
            } finally {
                connection?.disconnect()
            }
        }

    suspend fun syncSnapshot(
        config: WebDavConfig,
        local: SyncSnapshot,
        knownEtag: String?,
        conflictTag: String
    ): WebDavSyncResult = withContext(Dispatchers.IO) {
        if (!config.normalizedBaseUrl.startsWith("https://") || config.user.isBlank() || config.password.isBlank()) {
            return@withContext WebDavSyncResult.AuthExpired
        }
        try {
            ensureRemoteDirs(config)
            var currentEtag = knownEtag
            var merged = local
            repeat(3) {
                val (remote, fetchedEtag) = fetchRemoteSnapshot(config)
                if (remote != null && remote.schemaVersion > SyncSnapshot.CURRENT_SCHEMA_VERSION) {
                    return@withContext WebDavSyncResult.VersionTooOld
                }
                merged = if (remote != null) {
                    SyncMergeEngine.mergeSnapshots(local, remote, conflictTag)
                } else {
                    local
                }
                val uploadRes = uploadRemoteSnapshot(config, merged, fetchedEtag ?: currentEtag)
                when (uploadRes) {
                    is UploadSnapshotResult.Ok -> {
                        currentEtag = uploadRes.etag
                        return@withContext WebDavSyncResult.Success(merged, currentEtag)
                    }
                    UploadSnapshotResult.Conflict -> {
                        // HTTP 412: another device uploaded first — loop to re-pull & re-merge
                        currentEtag = null
                    }
                }
            }
            WebDavSyncResult.Failure("同步冲突重试次数过多，请稍后重试")
        } catch (e: HttpStatusException) {
            when (e.code) {
                401, 403 -> WebDavSyncResult.AuthExpired
                else -> WebDavSyncResult.Failure("同步服务返回错误 (${e.code})")
            }
        } catch (_: IOException) {
            WebDavSyncResult.Offline
        } catch (e: Exception) {
            WebDavSyncResult.Failure(e.message ?: "同步失败")
        }
    }

    suspend fun uploadBook(config: WebDavConfig, localFile: File, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (!localFile.exists() || sha256.isBlank()) {
                return@withContext Result.failure(IOException("本地书籍文件不存在"))
            }
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            if (remoteExists(config, endpoint)) return@withContext Result.success(Unit)
            var conn: HttpURLConnection? = null
            try {
                ensureRemoteDirs(config)
                conn = openAuthConnection(endpoint, "PUT", config.user, config.password).apply {
                    doOutput = true
                    readTimeout = 60_000
                    setRequestProperty("Content-Type", "application/epub+zip")
                    setFixedLengthStreamingMode(localFile.length())
                }
                localFile.inputStream().use { input ->
                    conn.outputStream.use { output -> input.copyTo(output) }
                }
                val code = conn.responseCode
                if (code in 200..299) Result.success(Unit) else Result.failure(HttpStatusException(code))
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                conn?.disconnect()
            }
        }

    suspend fun deleteRemoteBook(config: WebDavConfig, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (sha256.isBlank()) return@withContext Result.success(Unit)
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            var conn: HttpURLConnection? = null
            try {
                conn = openAuthConnection(endpoint, "DELETE", config.user, config.password)
                val code = conn.responseCode
                if (code in 200..299 || code == 404) Result.success(Unit)
                else Result.failure(HttpStatusException(code))
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                conn?.disconnect()
            }
        }

    fun downloadBook(config: WebDavConfig, sha256: String, targetFile: File): Flow<Int> = flow {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
        val tempFile = File(targetFile.parentFile, "dl-${System.nanoTime()}.epub")
        var conn: HttpURLConnection? = null
        try {
            conn = openAuthConnection(endpoint, "GET", config.user, config.password).apply {
                readTimeout = 60_000
            }
            if (conn.responseCode !in 200..299) {
                throw HttpStatusException(conn.responseCode)
            }
            val total = conn.contentLengthLong.coerceAtLeast(1L)
            var downloaded = 0L
            var lastEmitted = -1
            conn.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    val buf = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        output.write(buf, 0, read)
                        downloaded += read
                        val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                        if (pct >= lastEmitted + 5) {
                            emit(pct)
                            lastEmitted = pct
                        }
                    }
                }
            }
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            emit(100)
        } catch (e: Exception) {
            tempFile.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }.flowOn(Dispatchers.IO)

    private fun ensureRemoteDirs(config: WebDavConfig) {
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_ROOT_DIR")
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR")
    }

    private fun mkcolIgnoreExists(config: WebDavConfig, url: String) {
        var conn: HttpURLConnection? = null
        try {
            conn = openAuthConnection(url, "MKCOL", config.user, config.password)
            conn.responseCode // 201 Created, 405 Already Exists, etc.
        } catch (_: Exception) {
            // Best-effort; subsequent GET/PUT will surface real errors.
        } finally {
            conn?.disconnect()
        }
    }

    private fun remoteExists(config: WebDavConfig, url: String): Boolean {
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(url, "HEAD", config.user, config.password)
            conn.responseCode in 200..299
        } catch (_: Exception) {
            false
        } finally {
            conn?.disconnect()
        }
    }

    private fun fetchRemoteSnapshot(config: WebDavConfig): Pair<SyncSnapshot?, String?> {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(endpoint, "GET", config.user, config.password)
            when (val code = conn.responseCode) {
                404 -> null to null
                in 200..299 -> {
                    val etag = conn.getHeaderField("ETag")
                    val text = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
                    deserializeSnapshot(text) to etag
                }
                else -> throw HttpStatusException(code)
            }
        } finally {
            conn?.disconnect()
        }
    }

    private sealed interface UploadSnapshotResult {
        data class Ok(val etag: String?) : UploadSnapshotResult
        data object Conflict : UploadSnapshotResult
    }

    private fun uploadRemoteSnapshot(
        config: WebDavConfig,
        snapshot: SyncSnapshot,
        ifMatchEtag: String?
    ): UploadSnapshotResult {
        val payload = serializeSnapshot(snapshot).toByteArray(Charsets.UTF_8)
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        var conn: HttpURLConnection? = null
        return try {
            conn = openAuthConnection(endpoint, "PUT", config.user, config.password).apply {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (!ifMatchEtag.isNullOrBlank()) {
                    setRequestProperty("If-Match", ifMatchEtag)
                }
                setFixedLengthStreamingMode(payload.size)
            }
            conn.outputStream.use { it.write(payload) }
            when (val code = conn.responseCode) {
                in 200..299 -> UploadSnapshotResult.Ok(conn.getHeaderField("ETag"))
                412 -> UploadSnapshotResult.Conflict
                else -> throw HttpStatusException(code)
            }
        } finally {
            conn?.disconnect()
        }
    }

    private fun openAuthConnection(
        endpoint: String,
        method: String,
        user: String,
        password: String
    ): HttpURLConnection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
        requestMethod = method
        connectTimeout = 10_000
        readTimeout = 20_000
        val rawAuth = "$user:$password".toByteArray(Charsets.UTF_8)
        val encoded = Base64.encodeToString(rawAuth, Base64.NO_WRAP)
        setRequestProperty("Authorization", "Basic $encoded")
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    companion object {
        private const val REMOTE_ROOT_DIR = "yuedu"
        private const val REMOTE_BOOKS_DIR = "yuedu/books"
        private const val REMOTE_STATE_PATH = "yuedu/sync_state.json"

        fun serializeSnapshot(snapshot: SyncSnapshot): String {
            val root = JSONObject()
            root.put("schemaVersion", snapshot.schemaVersion)
            root.put("updatedAt", snapshot.updatedAt)

            val booksArr = JSONArray()
            snapshot.books.forEach { b ->
                booksArr.put(
                    JSONObject().apply {
                        put("id", b.id)
                        put("sha256", b.sha256)
                        put("title", b.title)
                        put("author", b.author)
                        put("description", b.description)
                        put("sizeText", b.sizeText)
                        put("remoteFileName", b.remoteFileName)
                        put("progressPct", b.progressPct)
                        put("status", b.status.name)
                        put("locator", b.locator?.serialize().orEmpty())
                        put("updatedAt", b.updatedAt)
                    }
                )
            }
            root.put("books", booksArr)

            val notesArr = JSONArray()
            snapshot.notes.forEach { n ->
                notesArr.put(
                    JSONObject().apply {
                        put("id", n.id)
                        put("bookId", n.bookId)
                        put("time", n.time)
                        put("quoteText", n.quoteText)
                        put("noteText", n.noteText)
                        put("updatedAt", n.updatedAt)
                    }
                )
            }
            root.put("notes", notesArr)

            val delNotesArr = JSONArray()
            snapshot.deletedNoteIds.forEach(delNotesArr::put)
            root.put("deletedNoteIds", delNotesArr)

            val delBooksArr = JSONArray()
            snapshot.deletedBookHashes.forEach(delBooksArr::put)
            root.put("deletedBookHashes", delBooksArr)

            return root.toString()
        }

        fun deserializeSnapshot(json: String): SyncSnapshot {
            val root = JSONObject(json)
            val books = mutableListOf<SyncBookItem>()
            root.optJSONArray("books")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val status = runCatching { BookReadingStatus.valueOf(o.optString("status")) }
                        .getOrDefault(BookReadingStatus.UNREAD)
                    val sha256 = o.optString("sha256")
                    val id = o.optString("id").ifBlank { sha256 }
                    books += SyncBookItem(
                        id = id,
                        sha256 = sha256.ifBlank { id },
                        title = o.optString("title"),
                        author = o.optString("author"),
                        description = o.optString("description"),
                        sizeText = o.optString("sizeText"),
                        remoteFileName = o.optString("remoteFileName").ifBlank { "${sha256.ifBlank { id }}.epub" },
                        progressPct = o.optInt("progressPct", 0),
                        status = status,
                        locator = Locator.deserialize(o.optString("locator").takeIf(String::isNotBlank)),
                        updatedAt = o.optLong("updatedAt", 0L)
                    )
                }
            }
            val notes = mutableListOf<ThoughtNote>()
            root.optJSONArray("notes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isBlank()) continue
                    notes += ThoughtNote(
                        id = id,
                        bookId = o.optString("bookId"),
                        time = o.optString("time"),
                        quoteText = o.optString("quoteText"),
                        noteText = o.optString("noteText"),
                        updatedAt = o.optLong("updatedAt", 0L)
                    )
                }
            }
            val delNotes = mutableSetOf<String>()
            root.optJSONArray("deletedNoteIds")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf(String::isNotBlank)?.let(delNotes::add)
                }
            }
            val delBooks = mutableSetOf<String>()
            root.optJSONArray("deletedBookHashes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf(String::isNotBlank)?.let(delBooks::add)
                }
            }
            return SyncSnapshot(
                schemaVersion = root.optInt("schemaVersion", 1),
                updatedAt = root.optLong("updatedAt", 0L),
                books = books,
                notes = notes,
                deletedNoteIds = delNotes,
                deletedBookHashes = delBooks
            )
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/ReaderEngine.kt`

```kotlin
package com.yuedu.reader.engine

import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

/**
 * Screen- and font-size-independent reading position locator.
 *
 * [charOffset] is strictly a Unicode code-point offset within the chapter so
 * surrogate pairs (emoji, CJK Extension B) never drift across devices or font changes.
 */
data class Locator(
    val chapterId: String,
    val charOffset: Int,
    val progression: Float,
    val snippet: String = "",
    val formatVersion: Int = CURRENT_VERSION,
    val href: String = "",
    val before: String = "",
    val after: String = snippet,
    val fragment: String = ""
) {
    fun serialize(): String = JSONObject().apply {
        put("v", formatVersion)
        put("chapterId", chapterId)
        put("href", href)
        put("offset", charOffset.coerceAtLeast(0))
        put("before", before.take(32))
        put("after", (after.ifEmpty { snippet }).take(32))
        put("progress", progression.coerceIn(0f, 1f).toDouble())
        if (fragment.isNotBlank()) put("fragment", fragment)
    }.toString()

    companion object {
        const val CURRENT_VERSION = 1

        fun deserialize(raw: String?): Locator? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            if (trimmed.startsWith("{")) {
                return runCatching {
                    val obj = JSONObject(trimmed)
                    val version = obj.optInt("v", 1)
                    val href = obj.optString("href")
                    val chapterId = obj.optString("chapterId").ifBlank { href.ifBlank { "chapter-0" } }
                    val offset = obj.optInt("offset", 0).coerceAtLeast(0)
                    val before = obj.optString("before")
                    val after = obj.optString("after")
                    val progress = obj.optDouble("progress", 0.0).toFloat().coerceIn(0f, 1f)
                    val fragment = obj.optString("fragment")
                    Locator(
                        chapterId = chapterId,
                        charOffset = offset,
                        progression = progress,
                        snippet = after.ifEmpty { before },
                        formatVersion = version,
                        href = href,
                        before = before,
                        after = after,
                        fragment = fragment
                    )
                }.getOrNull()
            }
            val parts = raw.split('\t')
            if (parts.size < 4) return null
            val version = parts[0].toIntOrNull() ?: return null
            val chapterId = parts[1].ifBlank { return null }
            val offset = parts[2].toIntOrNull() ?: 0
            val progression = parts[3].toFloatOrNull() ?: 0f
            val snippet = parts.getOrNull(4).orEmpty()
            return Locator(
                chapterId = chapterId,
                charOffset = offset.coerceAtLeast(0),
                progression = progression.coerceIn(0f, 1f),
                snippet = snippet,
                formatVersion = version,
                after = snippet
            )
        }
    }
}

data class ReadingPosition(
    val locator: Locator,
    val progress: Float,
    val chapterIndex: Int,
    val chapterTitle: String,
    val currentPage: Int,
    val totalPages: Int,
    val isUserNavigation: Boolean = false
)

/**
 * Pure reader preferences passed to layout & rendering.
 * [fontKey] identifies the active typeface (e.g. "serif", "sans", or imported file path)
 * and is included in layout cache keys so font switches trigger re-measurement immediately.
 */
data class ReaderPreferences(
    val fontSizeSp: Float = 18f,
    val lineHeightMultiplier: Float = 1.8f,
    val horizontalMarginDp: Float = 28f,
    val verticalMarginDp: Float = 32f,
    val topMarginDp: Float = 40f,
    val bottomMarginDp: Float = 24f,
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val longPressSelect: Boolean = true,
    val fontKey: String = FONT_SERIF,
    val fontFilePath: String? = null,
    val themeIndex: Int = 0
) {
    companion object {
        const val FONT_SERIF = "serif"
        const val FONT_SANS = "sans"
    }
}

data class TextSelection(
    val text: String,
    val start: Locator,
    val end: Locator
)

data class Sentence(
    val text: String,
    val locator: Locator
)

data class TocItem(
    val id: String,
    val title: String,
    val index: Int,
    val fragment: String = ""
)

/** Immutable viewport layout output consumed by the UI renderer (no Composable in engine). */
data class ReaderRenderState(
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val chapterIndex: Int = 0,
    val currentPage: Int = 0,
    val visiblePages: List<PageFragmentResult> = emptyList(),
    val scrollChunks: List<ScrollChunkData> = emptyList(),
    val imageFile: File? = null
)

data class ScrollChunkData(
    val key: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val totalCodePoints: Int,
    val fragment: PageFragmentResult
)

interface ReaderEngine {
    suspend fun open(bookFile: File, canonicalBookId: String? = null): OpenResult
}

sealed interface OpenResult {
    data class Success(
        val session: BookSession,
        val metadata: BookMetadata? = null
    ) : OpenResult
    data class Corrupt(val reason: String) : OpenResult
    data class DrmProtected(val reason: String) : OpenResult
}

/**
 * Pure session interface: emits immutable [ReaderRenderState] display lists
 * without embedding any `@Composable` UI inside the engine contract.
 */
interface BookSession : AutoCloseable {
    val bookId: String
    val toc: List<TocItem>
    val position: StateFlow<ReadingPosition>
    val selection: StateFlow<TextSelection?>
    val renderState: StateFlow<ReaderRenderState>
    val preferences: StateFlow<ReaderPreferences>

    fun goTo(locator: Locator, userInitiated: Boolean = true)
    fun goToTocItem(tocItem: TocItem)
    fun nextPage()
    fun previousPage()
    fun apply(preferences: ReaderPreferences)
    fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean)
    fun onScrollChanged(chapterIndex: Int, scrollFraction: Float)
    fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float)
    fun clearSelection()
    fun sentences(from: Locator): Flow<Sentence>
}

fun interface BookSessionFactory {
    fun create(bookId: String): BookSession
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/RealReaderEngine.kt`

```kotlin
package com.yuedu.reader.engine

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

/**
 * Thread-safe Android [TextShaper] backed by native [TextPaint].
 * Supports built-in Serif, Sans-serif, and user-imported TTF/OTF fonts via [fontKey]/[fontFilePath].
 */
internal class AndroidTextShaper : TextShaper {
    private data class PaintKey(
        val fontKey: String,
        val sizePx: Float,
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val letterSpacing: Float
    )

    private val lock = Any()
    private val cache = LinkedHashMap<PaintKey, TextPaint>(24, 0.75f, true)
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()

    @Volatile
    private var activeFontKey: String = ReaderPreferences.FONT_SERIF

    @Volatile
    private var activeFontPath: String? = null

    override fun setFont(fontKey: String, fontFilePath: String?) {
        activeFontKey = fontKey
        activeFontPath = fontFilePath
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SANS -> Typeface.SANS_SERIF
            ReaderPreferences.FONT_SERIF -> Typeface.SERIF
            else -> {
                val path = fontFilePath
                if (!path.isNullOrBlank()) {
                    typefaceCache.getOrPut(path) {
                        runCatching { Typeface.createFromFile(File(path)) }.getOrDefault(Typeface.SERIF)
                    }
                } else Typeface.SERIF
            }
        }
    }

    private fun paintFor(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): TextPaint {
        val fKey = activeFontKey
        val fPath = activeFontPath
        val key = PaintKey(fKey, fontSizePx, bold, italic, monospace, letterSpacingPx)
        synchronized(lock) {
            cache[key]?.let { return it }
            val base = resolveBaseTypeface(monospace, fKey, fPath)
            val style = when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                textSize = fontSizePx
                typeface = Typeface.create(base, style)
                if (letterSpacingPx != 0f && fontSizePx > 0f) {
                    letterSpacing = letterSpacingPx / fontSizePx
                }
            }
            if (cache.size > 64) cache.keys.firstOrNull()?.let(cache::remove)
            cache[key] = paint
            return paint
        }
    }

    override fun measureText(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): Float = synchronized(lock) {
        paintFor(fontSizePx, bold, italic, monospace, letterSpacingPx).measureText(text)
    }

    override fun measureCharWidths(
        text: String,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        val widths = FloatArray(text.length)
        if (text.isNotEmpty()) {
            synchronized(lock) {
                paintFor(fontSizePx, bold, italic, monospace, letterSpacingPx).getTextWidths(text, widths)
            }
        }
        return widths
    }

    override fun fontMetrics(
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean
    ): FontMetricsPx {
        val fm = synchronized(lock) {
            paintFor(fontSizePx, bold, italic, monospace, 0f).fontMetrics
        }
        return FontMetricsPx(ascent = fm.ascent, descent = fm.descent)
    }
}

/**
 * Native EPUB reader engine.
 *
 * - Uses SHA-256 [canonicalBookId] when supplied by importer/repository.
 * - Paginates lazily (current chapter +/- 1) on a session-owned coroutine scope.
 * - Emits immutable [ReaderRenderState] display lists consumed by [ReaderPageView].
 */
class RealReaderEngine(
    private val textShaperFactory: () -> TextShaper = { AndroidTextShaper() }
) : ReaderEngine, BookSessionFactory {
    private val sessions = ConcurrentHashMap<String, RealBookSession>()

    override suspend fun open(bookFile: File, canonicalBookId: String?): OpenResult =
        kotlinx.coroutines.withContext(Dispatchers.IO) {
            when (val result = EpubPackageParser.parse(bookFile)) {
                is EpubPackageParser.ParseResult.Corrupt -> OpenResult.Corrupt(result.reason)
                is EpubPackageParser.ParseResult.DrmProtected -> OpenResult.DrmProtected(result.reason)
                is EpubPackageParser.ParseResult.Success -> {
                    val bookId = canonicalBookId?.takeIf(String::isNotBlank)
                        ?: ImportHashHelper.sha256(bookFile)
                    val session = RealBookSession(bookId, bookFile, result.book, textShaperFactory())
                    sessions[bookId] = session
                    OpenResult.Success(session, result.book.metadata)
                }
            }
        }

    override fun create(bookId: String): BookSession {
        sessions[bookId]?.let { return it }
        throw IllegalArgumentException("EPUB not opened: $bookId")
    }
}

private data class LayoutKey(
    val contentWidthPx: Float,
    val contentHeightPx: Float,
    val density: Float,
    val fontSizeSp: Float,
    val lineHeightMultiplier: Float,
    val themeIndex: Int,
    val isVerticalScroll: Boolean,
    val fontKey: String
)

private data class ViewportState(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val isDual: Boolean
)

/** Theme color lookup helper kept free of Composable dependencies. */
object ReaderThemePalette {
    data class ThemeArgb(val bgArgb: Long, val fgArgb: Long)

    val themes = listOf(
        ThemeArgb(0xFFFFFFFFL, 0xFF1F1F1FL), // Light
        ThemeArgb(0xFFFBF0D9L, 0xFF3C3022L), // Warm
        ThemeArgb(0xFFE3F0DFL, 0xFF1B2A18L), // Eye-care
        ThemeArgb(0xFF131314L, 0xFFC4C7C5L)  // Dark
    )

    fun argbFor(themeIndex: Int): ThemeArgb = themes.getOrElse(themeIndex) { themes.first() }
}

private class RealBookSession(
    override val bookId: String,
    private val bookFile: File,
    private val book: EpubBookData,
    private val shaper: TextShaper
) : BookSession {
    @Volatile
    private var closed = false

    private val sessionScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val layoutEngine = EpubLayoutEngine(shaper)

    override val toc: List<TocItem> = book.toc

    private val _preferences = MutableStateFlow(ReaderPreferences())
    override val preferences: StateFlow<ReaderPreferences> = _preferences.asStateFlow()

    private val _selection = MutableStateFlow<TextSelection?>(null)
    override val selection: StateFlow<TextSelection?> = _selection.asStateFlow()

    private val _renderState = MutableStateFlow(ReaderRenderState(imageFile = bookFile))
    override val renderState: StateFlow<ReaderRenderState> = _renderState.asStateFlow()

    private val _position = MutableStateFlow(initialPosition())
    override val position: StateFlow<ReadingPosition> = _position.asStateFlow()

    private var viewport = ViewportState(900f, 1600f, 2.75f, false)

    @Volatile
    private var appliedLayoutKey: LayoutKey? = null

    @Volatile
    private var layoutGeneration = 0
    private var layoutJob: Job? = null

    private val chapterTableCache = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollChunkCache = ConcurrentHashMap<Int, ScrollChunkData>()
    private val chapterJoinedText = HashMap<Int, String>()
    private val chapterBlocksById = HashMap<String, EpubBlock>()

    init {
        book.chapters.forEachIndexed { chIdx, ch ->
            chapterJoinedText[chIdx] = ch.blocks.joinToString("") { it.plainText }
            ch.blocks.forEach { block -> chapterBlocksById[block.id] = block }
        }
        // Fast initial layout for chapter 0 only so opening is near-instant
        val space = buildSpace(currentLayoutKey())
        val ch0 = book.chapters.firstOrNull()
        if (ch0 != null) {
            chapterTableCache[0] = layoutEngine.paginateChapter(0, ch0.blocks, space)
        }
        updatePosition(0, 0, isUserNavigation = false)
        publishRenderState()
    }

    private fun initialPosition() = ReadingPosition(
        locator = Locator("chapter-0", 0, 0f, href = book.chapters.firstOrNull()?.href.orEmpty()),
        progress = 0f,
        chapterIndex = 0,
        chapterTitle = book.chapters.firstOrNull()?.title.orEmpty(),
        currentPage = 0,
        totalPages = 1,
        isUserNavigation = false
    )

    private fun ensureOpen() {
        check(!closed) { "BookSession is already closed" }
    }

    private fun currentLayoutKey(): LayoutKey {
        val prefs = _preferences.value
        return LayoutKey(
            contentWidthPx = viewport.widthPx,
            contentHeightPx = viewport.heightPx,
            density = viewport.density,
            fontSizeSp = prefs.fontSizeSp,
            lineHeightMultiplier = prefs.lineHeightMultiplier,
            themeIndex = prefs.themeIndex,
            isVerticalScroll = prefs.isVerticalScroll,
            fontKey = prefs.fontKey
        )
    }

    private fun buildSpace(key: LayoutKey): ConstraintSpace {
        val theme = ReaderThemePalette.argbFor(key.themeIndex)
        return ConstraintSpace(
            widthPx = key.contentWidthPx,
            heightPx = key.contentHeightPx,
            density = key.density,
            fontSizePx = key.fontSizeSp * key.density,
            lineHeightMultiplier = key.lineHeightMultiplier,
            themeFgArgb = theme.fgArgb,
            themeBgArgb = theme.bgArgb
        )
    }

    private fun scheduleLayout(
        targetChapter: Int = _position.value.chapterIndex,
        targetOffsetCp: Int = _position.value.locator.charOffset,
        userInitiated: Boolean = false
    ) {
        if (closed) return
        val desiredKey = currentLayoutKey()
        val prefs = _preferences.value
        shaper.setFont(prefs.fontKey, prefs.fontFilePath)

        val needWindow = windowChapters(targetChapter)
        val hasAllWindow = needWindow.all { ch ->
            if (desiredKey.isVerticalScroll) scrollChunkCache.containsKey(ch)
            else chapterTableCache.containsKey(ch)
        }
        if (desiredKey == appliedLayoutKey && hasAllWindow) {
            updatePosition(targetChapter, findPageForOffset(targetChapter, targetOffsetCp), isUserNavigation = userInitiated)
            publishRenderState()
            return
        }

        val gen = ++layoutGeneration
        val keyChanged = desiredKey != appliedLayoutKey
        layoutJob?.cancel()
        layoutJob = sessionScope.launch {
            if (closed || gen != layoutGeneration) return@launch
            if (keyChanged) {
                chapterTableCache.clear()
                scrollChunkCache.clear()
            }
            val space = buildSpace(desiredKey)
            val infSpace = space.copy(heightPx = Float.POSITIVE_INFINITY)

            for (chIdx in needWindow) {
                if (closed || gen != layoutGeneration) return@launch
                val ch = book.chapters.getOrNull(chIdx) ?: continue
                if (!chapterTableCache.containsKey(chIdx)) {
                    chapterTableCache[chIdx] = layoutEngine.paginateChapter(chIdx, ch.blocks, space)
                }
                if (desiredKey.isVerticalScroll && !scrollChunkCache.containsKey(chIdx)) {
                    val frag = layoutEngine.layout(chIdx, ch.blocks, infSpace, BreakToken(0, 0))
                    scrollChunkCache[chIdx] = ScrollChunkData(
                        key = "scroll-ch-$chIdx-${desiredKey.hashCode()}",
                        chapterIndex = chIdx,
                        chapterTitle = ch.title,
                        totalCodePoints = ch.textLength.coerceAtLeast(1),
                        fragment = frag
                    )
                }
            }

            if (closed || gen != layoutGeneration) return@launch
            // Record appliedLayoutKey ONLY AFTER layout succeeds!
            appliedLayoutKey = desiredKey
            val safePage = findPageForOffset(targetChapter, targetOffsetCp)
            updatePosition(targetChapter, safePage, isUserNavigation = userInitiated)
            publishRenderState()
        }
    }

    private fun windowChapters(center: Int): List<Int> {
        if (book.chapters.isEmpty()) return emptyList()
        val start = (center - 1).coerceAtLeast(0)
        val end = (center + 1).coerceAtMost(book.chapters.lastIndex)
        return (start..end).toList()
    }

    private fun ensureChapterPaginatedSync(chapterIdx: Int): List<PageFragmentResult> {
        val safeIdx = chapterIdx.coerceIn(0, (book.chapters.size - 1).coerceAtLeast(0))
        chapterTableCache[safeIdx]?.let { return it.pages }
        val ch = book.chapters.getOrNull(safeIdx) ?: return listOf(PageFragmentResult(emptyList(), 0, 0, 0f, null))
        val space = buildSpace(currentLayoutKey())
        val table = layoutEngine.paginateChapter(safeIdx, ch.blocks, space)
        chapterTableCache[safeIdx] = table
        return table.pages.ifEmpty { listOf(PageFragmentResult(emptyList(), 0, 0, 0f, null)) }
    }

    private fun computeProgress(chapterIdx: Int, charOffsetCp: Int): Float {
        val base = book.chapterStartOffsets.getOrElse(chapterIdx) { 0 }
        return ((base + charOffsetCp).toFloat() / book.totalChars).coerceIn(0f, 1f)
    }

    /** Extracts surrounding snippet strictly using Unicode code-point offsets. */
    private fun extractBeforeAfterCp(chapterIdx: Int, codePointOffset: Int): Pair<String, String> {
        val joined = chapterJoinedText[chapterIdx].orEmpty()
        if (joined.isEmpty()) return "" to ""
        val utf16Idx = ChineseTextLayout.codePointToUtf16Index(joined, codePointOffset)
        val beforeStartCp = (codePointOffset - 32).coerceAtLeast(0)
        val beforeStartUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, beforeStartCp)
        val afterEndCp = codePointOffset + 32
        val afterEndUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, afterEndCp)
        return joined.substring(beforeStartUtf16, utf16Idx) to joined.substring(utf16Idx, afterEndUtf16)
    }

    private fun findPageForOffset(chapterIdx: Int, codePointOffset: Int): Int {
        val pages = ensureChapterPaginatedSync(chapterIdx)
        val target = codePointOffset.coerceAtLeast(0)
        for (i in pages.indices) {
            if (target < pages[i].endCharOffset || i == pages.lastIndex) return i
        }
        return 0
    }

    private fun updatePosition(
        chapterIdx: Int,
        pageIdx: Int,
        isUserNavigation: Boolean,
        overrideOffsetCp: Int? = null,
        fragment: String = ""
    ) {
        if (book.chapters.isEmpty()) return
        val safeChapter = chapterIdx.coerceIn(0, book.chapters.lastIndex)
        val pages = ensureChapterPaginatedSync(safeChapter)
        val safePage = pageIdx.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        val page = pages[safePage]
        val offsetCp = overrideOffsetCp ?: page.startCharOffset
        val (before, after) = extractBeforeAfterCp(safeChapter, offsetCp)
        val progress = computeProgress(safeChapter, offsetCp)
        val ch = book.chapters[safeChapter]

        // Match last TOC entry whose chapterIndex <= safeChapter (or exact fragment match)
        val tocTitle = book.tocEntries
            .lastOrNull { it.chapterIndex == safeChapter && (fragment.isBlank() || it.fragment == fragment) }
            ?.title
            ?: book.tocEntries.lastOrNull { it.chapterIndex <= safeChapter }?.title
            ?: ch.title

        val totalCachedPages = chapterTableCache.values.sumOf { it.pages.size }.coerceAtLeast(pages.size)

        _position.value = ReadingPosition(
            locator = Locator(
                chapterId = "chapter-$safeChapter",
                charOffset = offsetCp,
                progression = progress,
                snippet = after,
                href = ch.href,
                before = before,
                after = after,
                fragment = fragment
            ),
            progress = progress,
            chapterIndex = safeChapter,
            chapterTitle = tocTitle,
            currentPage = safePage,
            totalPages = totalCachedPages,
            isUserNavigation = isUserNavigation
        )
    }

    private fun publishRenderState() {
        val current = _position.value
        val prefs = _preferences.value
        val isDual = viewport.isDual && !prefs.isVerticalScroll
        if (prefs.isVerticalScroll) {
            val chunks = book.chapters.indices.map { idx ->
                scrollChunkCache[idx] ?: ScrollChunkData(
                    key = "scroll-ch-$idx-pending",
                    chapterIndex = idx,
                    chapterTitle = book.chapters[idx].title,
                    totalCodePoints = book.chapters[idx].textLength.coerceAtLeast(1),
                    fragment = PageFragmentResult(emptyList(), 0, 0, 0f, null)
                )
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = true,
                isDualPage = false,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = emptyList(),
                scrollChunks = chunks,
                imageFile = bookFile
            )
        } else {
            val pages = ensureChapterPaginatedSync(current.chapterIndex)
            val visible = if (isDual) {
                listOfNotNull(pages.getOrNull(current.currentPage), pages.getOrNull(current.currentPage + 1))
            } else {
                listOfNotNull(pages.getOrNull(current.currentPage))
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = false,
                isDualPage = isDual,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = visible,
                scrollChunks = emptyList(),
                imageFile = bookFile
            )
        }
    }

    override fun goTo(locator: Locator, userInitiated: Boolean) {
        ensureOpen()
        if (locator.formatVersion > Locator.CURRENT_VERSION) {
            EpubDiagnostics.record(bookFile.name, locator.chapterId, "Locator 版本过旧")
            return
        }
        val byHref = if (locator.href.isNotBlank()) {
            book.chapters.indexOfFirst { it.href.equals(locator.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            locator.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, book.chapters.lastIndex) ?: 0
        }

        // Convert code-point offset to UTF-16 ONLY for string probe matching
        var targetCp = locator.charOffset.coerceAtLeast(0)
        val ch = book.chapters[chapter]
        if (locator.fragment.isNotBlank()) {
            ch.blocks.firstOrNull { locator.fragment in it.anchorIds }?.let {
                targetCp = it.charOffset
            }
        } else if (locator.after.isNotBlank()) {
            val joined = chapterJoinedText[chapter].orEmpty()
            val probe = locator.after.take(12)
            val probeUtf16 = ChineseTextLayout.codePointToUtf16Index(joined, targetCp)
            val atOffset = if (probeUtf16 in joined.indices) {
                joined.substring(probeUtf16, (probeUtf16 + probe.length).coerceAtMost(joined.length))
            } else ""
            if (atOffset != probe) {
                val foundUtf16 = joined.indexOf(probe)
                if (foundUtf16 >= 0) {
                    targetCp = ChineseTextLayout.utf16ToCodePointIndex(joined, foundUtf16)
                } else if (locator.progression > 0f && targetCp > ch.textLength) {
                    targetCp = (ch.textLength * locator.progression).toInt().coerceIn(0, ch.textLength)
                }
            }
        }

        updatePosition(chapter, findPageForOffset(chapter, targetCp), isUserNavigation = userInitiated, fragment = locator.fragment)
        publishRenderState()
        scheduleLayout(chapter, targetCp, userInitiated = userInitiated)
    }

    override fun goToTocItem(tocItem: TocItem) {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (book.chapters.size - 1).coerceAtLeast(0))
        val ch = book.chapters.getOrNull(chIdx) ?: return
        val anchorOffsetCp = if (tocItem.fragment.isNotBlank()) {
            ch.blocks.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = anchorOffsetCp,
                progression = computeProgress(chIdx, anchorOffsetCp),
                href = ch.href,
                fragment = tocItem.fragment
            ),
            userInitiated = true
        )
    }

    override fun nextPage() {
        ensureOpen()
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = ensureChapterPaginatedSync(current.chapterIndex)
        if (current.currentPage + step < pages.size) {
            updatePosition(current.chapterIndex, current.currentPage + step, isUserNavigation = true)
            publishRenderState()
        } else if (current.chapterIndex + 1 < book.chapters.size) {
            val nextCh = current.chapterIndex + 1
            updatePosition(nextCh, 0, isUserNavigation = true)
            publishRenderState()
            scheduleLayout(nextCh, 0, userInitiated = true)
        }
    }

    override fun previousPage() {
        ensureOpen()
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        if (current.currentPage - step >= 0) {
            updatePosition(current.chapterIndex, current.currentPage - step, isUserNavigation = true)
            publishRenderState()
        } else if (current.currentPage > 0 && step == 2) {
            updatePosition(current.chapterIndex, 0, isUserNavigation = true)
            publishRenderState()
        } else if (current.chapterIndex > 0) {
            val prevCh = current.chapterIndex - 1
            val prevPages = ensureChapterPaginatedSync(prevCh)
            val target = if (step == 2 && prevPages.size >= 2) {
                prevPages.lastIndex - (prevPages.lastIndex % 2)
            } else prevPages.lastIndex
            updatePosition(prevCh, target, isUserNavigation = true)
            publishRenderState()
            scheduleLayout(prevCh, prevPages.getOrNull(target)?.startCharOffset ?: 0, userInitiated = true)
        }
    }

    override fun apply(preferences: ReaderPreferences) {
        ensureOpen()
        if (_preferences.value == preferences) return
        _preferences.value = preferences
        shaper.setFont(preferences.fontKey, preferences.fontFilePath)
        scheduleLayout()
    }

    override fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean) {
        if (closed) return
        val newVp = ViewportState(
            widthPx = widthPx.coerceAtLeast(160f * density),
            heightPx = heightPx.coerceAtLeast(220f * density),
            density = density.coerceAtLeast(0.75f),
            isDual = isDual
        )
        if (newVp == viewport) return
        viewport = newVp
        scheduleLayout()
    }

    override fun onScrollChanged(chapterIndex: Int, scrollFraction: Float) {
        if (closed) return
        val ch = book.chapters.getOrNull(chapterIndex) ?: return
        val clamped = scrollFraction.coerceIn(0f, 1f)
        val offsetCp = (ch.textLength * clamped).toInt().coerceIn(0, ch.textLength)
        val current = _position.value
        if (current.chapterIndex == chapterIndex && current.locator.charOffset == offsetCp) return
        updatePosition(chapterIndex, 0, isUserNavigation = true, overrideOffsetCp = offsetCp)
        // Prefetch neighboring chapters lazily as the user scrolls
        scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
    }

    /**
     * Whole-paragraph cross-line sentence hit-test:
     * Maps tapX -> character inside the line -> full paragraph code-point offset ->
     * segments the ENTIRE paragraph with [ChineseTextLayout.sentenceAt].
     */
    override fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float) {
        if (closed || !_preferences.value.longPressSelect) return
        val textItem = fragment.items.filterIsInstance<DrawItem.TextItem>()
            .firstOrNull { it.rect.contains(tapX, tapY) } ?: return
        val lineText = textItem.text
        if (lineText.isBlank()) return

        var lineUtf16Idx = 0
        for (i in 0 until lineText.length) {
            if (i + 1 < textItem.charPositions.size &&
                tapX >= textItem.charPositions[i] && tapX < textItem.charPositions[i + 1]
            ) {
                lineUtf16Idx = i
                break
            }
            if (i < textItem.charPositions.size && tapX >= textItem.charPositions[i]) {
                lineUtf16Idx = i
            }
        }

        val block = chapterBlocksById[textItem.blockId]
        val chIdx = textItem.chapterIndex
        val chHref = book.chapters.getOrNull(chIdx)?.href.orEmpty()

        if (block != null && block.plainText.isNotBlank()) {
            val fullText = block.plainText
            val lineCpInBlock = (textItem.sourceStartOffset - block.charOffset).coerceAtLeast(0)
            val tappedCpInLine = ChineseTextLayout.utf16ToCodePointIndex(lineText, lineUtf16Idx)
            val tappedCpInBlock = lineCpInBlock + tappedCpInLine
            val tappedUtf16InBlock = ChineseTextLayout.codePointToUtf16Index(fullText, tappedCpInBlock)

            val sentence = ChineseTextLayout.sentenceAt(fullText, tappedUtf16InBlock) ?: return
            val startCp = block.charOffset + sentence.startCodePoint
            val endCp = block.charOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref)
            )
        } else {
            val sentence = ChineseTextLayout.sentenceAt(lineText, lineUtf16Idx) ?: return
            val startCp = textItem.sourceStartOffset + sentence.startCodePoint
            val endCp = textItem.sourceStartOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref)
            )
        }
    }

    override fun clearSelection() {
        if (!closed) _selection.value = null
    }

    override fun sentences(from: Locator): Flow<Sentence> = flow {
        ensureOpen()
        val startChapter = from.chapterId.removePrefix("chapter-").toIntOrNull()
            ?.coerceIn(0, book.chapters.lastIndex) ?: 0
        for (chIdx in startChapter until book.chapters.size) {
            val chapter = book.chapters[chIdx]
            val minOffset = if (chIdx == startChapter) from.charOffset else 0
            for (block in chapter.blocks) {
                val text = block.plainText
                if (text.isBlank()) continue
                for (sentence in ChineseTextLayout.splitSentences(text)) {
                    val startCp = block.charOffset + sentence.startCodePoint
                    if (startCp >= minOffset) {
                        val prog = computeProgress(chIdx, startCp)
                        emit(
                            Sentence(
                                text = sentence.text,
                                locator = Locator(
                                    chapterId = "chapter-$chIdx",
                                    charOffset = startCp,
                                    progression = prog,
                                    snippet = sentence.text.take(32),
                                    href = chapter.href
                                )
                            )
                        )
                    }
                }
            }
        }
    }

    override fun close() {
        closed = true
        layoutJob?.cancel()
        sessionScope.cancel()
        _selection.value = null
        chapterTableCache.clear()
        scrollChunkCache.clear()
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/engine/SyncMergeEngine.kt`

```kotlin
package com.yuedu.reader.engine

import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.util.UUID

/**
 * Pure domain sync models & conflict-free merge rules (zero Android dependencies).
 */
data class SyncBookItem(
    val id: String,
    val sha256: String,
    val title: String,
    val author: String,
    val description: String,
    val sizeText: String,
    val remoteFileName: String,
    val progressPct: Int,
    val status: BookReadingStatus,
    val locator: Locator?,
    val updatedAt: Long
)

data class SyncSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val updatedAt: Long = System.currentTimeMillis(),
    val books: List<SyncBookItem> = emptyList(),
    val notes: List<ThoughtNote> = emptyList(),
    val deletedNoteIds: Set<String> = emptySet(),
    val deletedBookHashes: Set<String> = emptySet()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 2
    }
}

object SyncMergeEngine {
    /**
     * Merges [local] and [remote] snapshots without losing data:
     * - Deletion tombstones (`deletedBookHashes`, `deletedNoteIds`) always win.
     * - Books merge by SHA-256; newer `updatedAt` wins.
     * - Notes merge by UUID:
     *   - If only one side has the UUID (and not deleted), keep it.
     *   - If both have the UUID with identical content, keep the newer `updatedAt`.
     *   - If both modified the same UUID concurrently to DIFFERENT content, KEEP BOTH
     *     (local keeps original UUID, remote becomes a conflict copy with a new UUID).
     */
    fun mergeSnapshots(
        local: SyncSnapshot,
        remote: SyncSnapshot,
        conflictTag: String = "【冲突保留】"
    ): SyncSnapshot {
        val deletedBookHashes = local.deletedBookHashes + remote.deletedBookHashes
        val deletedNoteIds = local.deletedNoteIds + remote.deletedNoteIds

        val mergedBooks = linkedMapOf<String, SyncBookItem>()
        (local.books + remote.books).forEach { item ->
            val key = item.sha256.ifBlank { item.id }
            if (key in deletedBookHashes) return@forEach
            val existing = mergedBooks[key]
            if (existing == null || item.updatedAt > existing.updatedAt) {
                mergedBooks[key] = item
            }
        }

        val mergedNotes = linkedMapOf<String, ThoughtNote>()
        val localById = local.notes.filter { it.id !in deletedNoteIds }.associateBy { it.id }
        val remoteById = remote.notes.filter { it.id !in deletedNoteIds }.associateBy { it.id }

        val allIds = localById.keys + remoteById.keys
        for (id in allIds) {
            val l = localById[id]
            val r = remoteById[id]
            when {
                l != null && r == null -> mergedNotes[id] = l
                l == null && r != null -> mergedNotes[id] = r
                l != null && r != null -> {
                    val sameContent = l.quoteText == r.quoteText && l.noteText == r.noteText
                    if (sameContent) {
                        mergedNotes[id] = if (r.updatedAt > l.updatedAt) r else l
                    } else {
                        // Concurrent edits on both devices: preserve BOTH copies!
                        val newer = if (r.updatedAt > l.updatedAt) r else l
                        val older = if (r.updatedAt > l.updatedAt) l else r
                        mergedNotes[newer.id] = newer
                        val conflictNote = older.copy(
                            id = UUID.nameUUIDFromBytes(
                                "${older.id}-conflict-${older.updatedAt}".toByteArray(Charsets.UTF_8)
                            ).toString(),
                            noteText = if (older.noteText.startsWith(conflictTag)) older.noteText
                            else "$conflictTag ${older.noteText}".trim(),
                            updatedAt = maxOf(older.updatedAt, newer.updatedAt)
                        )
                        mergedNotes[conflictNote.id] = conflictNote
                    }
                }
            }
        }

        return SyncSnapshot(
            schemaVersion = SyncSnapshot.CURRENT_SCHEMA_VERSION,
            updatedAt = maxOf(local.updatedAt, remote.updatedAt),
            books = mergedBooks.values.toList(),
            notes = mergedNotes.values.sortedByDescending { it.updatedAt },
            deletedNoteIds = deletedNoteIds,
            deletedBookHashes = deletedBookHashes
        )
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderActions.kt`

```kotlin
package com.yuedu.reader.ui

import android.net.Uri
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.ThoughtNote

fun interface ReaderActions {
    fun dispatch(action: ReaderAction)
}

enum class BookFilter {
    ALL,
    IN_PROGRESS,
    UNREAD,
    READ,
    NOT_DOWNLOADED
}

sealed interface ReaderAction {
    data object Back : ReaderAction
    data object ExitReading : ReaderAction
    data class PushScreen(val screen: Screen) : ReaderAction
    data class SelectTab(val screen: Screen) : ReaderAction
    data class OpenBook(val book: Book, val isWide: Boolean) : ReaderAction
    data class SetOverlay(val overlay: OverlayState?) : ReaderAction
    data class ShowSnackbar(
        val text: String? = null,
        val textRes: Int? = null,
        val actionLabel: String? = null,
        val actionKey: String? = null
    ) : ReaderAction
    data object HandleSnackbarAction : ReaderAction

    data class SearchBooks(val query: String) : ReaderAction
    data class SetBookFilter(val filter: BookFilter, val isWide: Boolean = false) : ReaderAction
    data class SelectBook(val bookId: String) : ReaderAction
    data object ClearBookSearch : ReaderAction
    data object RetryLibrary : ReaderAction
    data object RequestImport : ReaderAction
    data class SetImportUris(val uris: List<Uri>) : ReaderAction
    data class ToggleImportFile(val index: Int) : ReaderAction
    data object ImportSelectedFiles : ReaderAction
    data class StartDownload(val bookId: String) : ReaderAction
    data object CancelDownload : ReaderAction
    data object DeleteCurrentBook : ReaderAction
    data object StartReading : ReaderAction

    data object ToggleReaderControls : ReaderAction
    data object OpenContents : ReaderAction
    data object ClearSentenceSelection : ReaderAction
    data class SetDualPage(val enabled: Boolean) : ReaderAction
    data class SyncEffectiveTheme(val effectiveThemeIndex: Int) : ReaderAction
    data object CopySelection : ReaderAction
    data object AddSelectionToNotes : ReaderAction
    data object TranslateSelection : ReaderAction
    data object ShareSelection : ReaderAction
    data class SelectTocItem(val index: Int) : ReaderAction
    data class SetReaderTheme(val index: Int) : ReaderAction
    data class SetFont(val index: Int) : ReaderAction
    data class SetFontSize(val size: Int) : ReaderAction
    data class SetLineHeight(val ratio: Float) : ReaderAction
    data class SetVerticalScroll(val enabled: Boolean) : ReaderAction

    data object OpenNoteSearch : ReaderAction
    data object CloseNoteSearch : ReaderAction
    data object RetryNotes : ReaderAction
    data class SearchNotes(val query: String) : ReaderAction
    data class OpenNoteActions(val noteId: String) : ReaderAction
    data class EditNote(val note: ThoughtNote) : ReaderAction
    data class SaveThought(val quote: String, val note: String) : ReaderAction
    data class SetThoughtDraft(val draft: String) : ReaderAction
    data class SetEditedQuote(val quote: String) : ReaderAction
    data class SetEditedNote(val note: String) : ReaderAction
    data object SaveEditedNote : ReaderAction
    data class DeleteNote(val noteId: String) : ReaderAction
    data object DiscardThought : ReaderAction
    data object DiscardEdit : ReaderAction

    data object SyncNow : ReaderAction
    data object SaveWebDav : ReaderAction
    data object ConfirmLogout : ReaderAction
    data object OpenTranslateSettings : ReaderAction
    data class SetWebDavUrl(val value: String) : ReaderAction
    data class SetWebDavUser(val value: String) : ReaderAction
    data class SetWebDavPassword(val value: String) : ReaderAction
    data class SetSwitch(val key: SwitchSettingKey, val enabled: Boolean) : ReaderAction
    data class OpenRadioPicker(val key: String) : ReaderAction
    data class ApplyRadioChoice(val key: String, val index: Int) : ReaderAction
    data class RemoveImportedFont(val fontName: String) : ReaderAction
    data object RequestImportFont : ReaderAction
    data class ImportFontFromUri(val uri: Uri) : ReaderAction
}

enum class SwitchSettingKey {
    AUTO_SYNC,
    AUTO_DOWNLOAD,
    WIFI_ONLY,
    LONG_PRESS_SELECT,
    VOLUME_KEY_PAGE,
    KEEP_SCREEN_ON
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderUiState.kt`

```kotlin
package com.yuedu.reader.ui

import androidx.compose.runtime.Immutable
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.DownloadTask
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.ImportResultItem
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.ReaderOptions
import com.yuedu.reader.data.ReaderThemeSpec
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.SnackbarMessage
import com.yuedu.reader.data.SwitchSettings
import com.yuedu.reader.data.SyncProvider
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.data.ThoughtNote
import com.yuedu.reader.data.WebDavFormState
import com.yuedu.reader.engine.TocItem

sealed interface LibraryLoadState {
    data object Loading : LibraryLoadState
    data object Ready : LibraryLoadState
    data class Error(val message: String) : LibraryLoadState
}

@Immutable
sealed interface UiContentState<out T> {
    data object Loading : UiContentState<Nothing>
    data object Empty : UiContentState<Nothing>
    data class Error(val message: String) : UiContentState<Nothing>
    data class Content<T>(val value: T) : UiContentState<T>
}

@Immutable
data class ReaderUiState(
    val screen: Screen = Screen.LIBRARY,
    val backStack: List<Screen> = emptyList(),
    val overlay: OverlayState? = null,
    val snackbar: SnackbarMessage? = null,
    val isReadOnlyMode: Boolean = false,
    val books: List<Book> = emptyList(),
    val library: UiContentState<List<Book>> = UiContentState.Empty,
    val notesContent: UiContentState<List<ThoughtNote>> = UiContentState.Empty,
    val filter: BookFilter = BookFilter.ALL,
    val searchQuery: String = "",
    val selectedBookId: String = "",
    val downloadTask: DownloadTask? = null,
    val notes: List<ThoughtNote> = emptyList(),
    val noteSearchOpen: Boolean = false,
    val noteQuery: String = "",
    val editingNoteId: String = "",
    val editQuote: String = "",
    val editNote: String = "",
    val chapterIndex: Int = 0,
    val currentTocFragment: String = "",
    val pageIndex: Int = 0,
    val controlsVisible: Boolean = false,
    val selectedSentence: String? = null,
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = 18,
    val lineHeightRatio: Float = 1.9f,
    val isVerticalScroll: Boolean = false,
    val hasAccount: Boolean = false,
    val provider: SyncProvider = SyncProvider.WEBDAV,
    val syncStatus: SyncStatus = SyncStatus.UNSET,
    val syncAtTextRes: Int = R.string.empty_value,
    val fromReadingToSettings: Boolean = false,
    val webDavForm: WebDavFormState = WebDavFormState(),
    val switches: SwitchSettings = SwitchSettings(),
    val translateToolIndex: Int = 0,
    val darkModeIndex: Int = 0,
    val importedFontPresent: Boolean = false,
    val importedFonts: List<String> = emptyList(),
    val importedFontFiles: Map<String, String> = emptyMap(),
    val pickedFiles: Set<Int> = emptySet(),
    val currentChapterTitle: String = "",
    val tocItems: List<TocItem> = emptyList(),
    val readerThemes: List<ReaderThemeSpec> = ReaderOptions.readerThemes,
    val importCandidates: List<ImportFileCandidate> = emptyList(),
    val importResults: List<ImportResultItem> = emptyList(),
    val translateTools: List<Int> = ReaderOptions.translateTools,
    val darkModes: List<Int> = ReaderOptions.darkModes,
    val filteredBooks: List<Book> = emptyList(),
    val filteredNotes: List<ThoughtNote> = emptyList(),
    val hasAnyNotes: Boolean = false,
    val bookTitles: Map<String, String> = emptyMap()
) {
    val currentBook: Book? get() = books.find { it.id == selectedBookId } ?: books.firstOrNull()
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/ReaderViewModel.kt`

```kotlin
package com.yuedu.reader.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.DownloadTask
import com.yuedu.reader.data.ImportFileCandidate
import com.yuedu.reader.data.ImportResultItem
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.PersistedAppState
import com.yuedu.reader.data.PersistedBookRecord
import com.yuedu.reader.data.PersistedFontRecord
import com.yuedu.reader.data.ReaderOptions
import com.yuedu.reader.data.ReaderRepository
import com.yuedu.reader.data.Screen
import com.yuedu.reader.data.SnackbarMessage
import com.yuedu.reader.data.StoreLoadResult
import com.yuedu.reader.data.SwitchSettings
import com.yuedu.reader.data.SyncProvider
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.data.ThoughtNote
import com.yuedu.reader.data.WebDavFormState
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.EpubPackageParser
import com.yuedu.reader.engine.ImportService
import com.yuedu.reader.engine.LocalizedEngineException
import com.yuedu.reader.engine.Locator
import com.yuedu.reader.engine.OpenResult
import com.yuedu.reader.engine.ReaderPreferences
import com.yuedu.reader.engine.RealImportService
import com.yuedu.reader.engine.RealReaderEngine
import com.yuedu.reader.engine.SyncBookItem
import com.yuedu.reader.engine.SyncSnapshot
import com.yuedu.reader.engine.WebDavConfig
import com.yuedu.reader.engine.WebDavSyncEngine
import com.yuedu.reader.engine.WebDavSyncResult
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ReaderViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ReaderRepository = ReaderRepository(application),
    private val webDavEngine: WebDavSyncEngine = WebDavSyncEngine(),
    private val importService: ImportService = RealImportService(application),
    private val realReaderEngine: RealReaderEngine = RealReaderEngine()
) : AndroidViewModel(application) {

    private var screen = Screen.LIBRARY
    private val backStack = mutableListOf<Screen>()
    private var overlay: OverlayState? = null
    private var snackbar: SnackbarMessage? = null
    private var isReadOnlyMode = false

    private val books = mutableListOf<Book>()
    private val bookFiles = mutableMapOf<String, String>()
    private val bookHashes = mutableMapOf<String, String>()
    private val bookLocators = mutableMapOf<String, Locator>()
    private val bookUpdatedAt = mutableMapOf<String, Long>()
    private val deletedNoteIds = mutableSetOf<String>()
    private val deletedBookHashes = mutableSetOf<String>()

    private var libLoadState: LibraryLoadState = LibraryLoadState.Ready
    private var filter = BookFilter.ALL
    private var searchQuery = ""
    private var selectedBookId = ""
    private var downloadTask: DownloadTask? = null
    private var dlJob: Job? = null

    private val notes = mutableListOf<ThoughtNote>()
    private var noteSearchOpen = false
    private var noteQuery = ""
    private var editingNoteId = ""
    private var editQuote = ""
    private var editNote = ""
    private var deletedNoteCache: ThoughtNote? = null

    private var chapterIndex = 0
    private var currentTocFragment = ""
    private var pageIndex = 0
    private var controlsVisible = false
    private var selectedSentence: String? = null
    private var readerThemeIndex = 0
    private var effectiveThemeIndex = 0
    private var fontIndex = 0
    private var fontSizeSp = 18
    private var lineHeightRatio = 1.9f
    private var isVerticalScroll = false
    private var isDualPage = false

    private var hasAccount = false
    private var syncStatus = SyncStatus.UNSET
    private var syncAtTextRes = R.string.empty_value
    private var webDavEtag: String? = null
    private var fromReadingToSettings = false
    private var webDavForm = WebDavFormState()
    private var switches = SwitchSettings()
    private var translateToolIndex = 0
    private var darkModeIndex = 0
    private val importedFonts = mutableListOf<String>()
    private val importedFontFiles = mutableMapOf<String, String>()
    private var pickedFiles = emptySet<Int>()
    private var importCandidates = emptyList<ImportFileCandidate>()
    private var importResults = emptyList<ImportResultItem>()

    private var snackJob: Job? = null
    private var persistJob: Job? = null
    private var autoSyncJob: Job? = null
    private val currentBook: Book? get() = books.find { it.id == selectedBookId } ?: books.firstOrNull()
    internal var readerSession: BookSession? = null
        private set
    private var sessionPositionJob: Job? = null
    private var sessionSelectionJob: Job? = null

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        restorePersistedState()
        publishUiState()
        if (hasAccount && switches.autoSync && !isReadOnlyMode) {
            scheduleAutoSync()
        }
    }

    private fun restorePersistedState() {
        when (val loadResult = repository.loadState()) {
            StoreLoadResult.NoFile -> {
                isReadOnlyMode = false
            }
            is StoreLoadResult.Corrupt -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Error(loadResult.reason)
                showSnackRes(R.string.snackbar_state_corrupted)
            }
            is StoreLoadResult.VersionTooNew -> {
                isReadOnlyMode = true
                showSnackRes(R.string.snackbar_state_version_newer)
            }
            is StoreLoadResult.Success -> {
                val persisted = loadResult.state
                persisted.books.forEach { rec ->
                    val hasLocalFile = !rec.filePath.isNullOrBlank() && File(rec.filePath).exists()
                    val hydratedBook = if (!hasLocalFile && rec.book.isDownloaded) {
                        rec.book.copy(isDownloaded = false)
                    } else rec.book
                    books += hydratedBook
                    if (!rec.filePath.isNullOrBlank() && hasLocalFile) {
                        bookFiles[hydratedBook.id] = rec.filePath
                    }
                    if (rec.sha256.isNotBlank()) bookHashes[hydratedBook.id] = rec.sha256
                    else bookHashes[hydratedBook.id] = hydratedBook.id
                    rec.locator?.let { bookLocators[hydratedBook.id] = it }
                    bookUpdatedAt[hydratedBook.id] = rec.updatedAt
                }
                notes.addAll(persisted.notes)
                deletedNoteIds.addAll(persisted.deletedNoteIds)
                deletedBookHashes.addAll(persisted.deletedBookHashes)
                persisted.fonts.forEach { font ->
                    if (File(font.filePath).exists()) {
                        importedFonts += font.name
                        importedFontFiles[font.name] = font.filePath
                    }
                }
                readerThemeIndex = persisted.readerThemeIndex
                effectiveThemeIndex = persisted.readerThemeIndex
                fontIndex = persisted.fontIndex.coerceIn(0, importedFonts.size + 1)
                fontSizeSp = persisted.fontSizeSp.coerceIn(14, 26)
                lineHeightRatio = persisted.lineHeightRatio.coerceIn(1.4f, 2.4f)
                isVerticalScroll = persisted.isVerticalScroll
                translateToolIndex = persisted.translateToolIndex
                darkModeIndex = persisted.darkModeIndex
                switches = persisted.switches
                hasAccount = persisted.hasAccount
                webDavEtag = persisted.webDavEtag
                val savedPassword = repository.loadWebDavPassword()
                if (persisted.webDavUrl.isNotBlank() || persisted.webDavUser.isNotBlank()) {
                    webDavForm = webDavForm.copy(
                        url = persisted.webDavUrl,
                        user = persisted.webDavUser,
                        password = savedPassword
                    )
                }
                if (hasAccount) {
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = R.string.just_now
                }
            }
        }
        selectedBookId = books.firstOrNull()?.id.orEmpty()
    }

    private fun schedulePersist() {
        if (repository.isWriteBlocked) return
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(400)
            persistNow()
        }
    }

    private fun scheduleAutoSync() {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            delay(5000)
            if (canRunNetworkTransfer()) {
                syncNow()
            }
        }
    }

    private fun canRunNetworkTransfer(): Boolean {
        if (!repository.isNetworkAvailable()) return false
        if (switches.wifiOnly && !repository.isWifiConnected()) return false
        return true
    }

    /**
     * Persists ALL books (including cloud-only undownloaded books with nullable filePath),
     * deletion tombstones, note & book timestamps, and WebDAV ETag.
     */
    fun persistNow() {
        if (repository.isWriteBlocked) return
        val persistedBooks = books.map { book ->
            PersistedBookRecord(
                book = book,
                filePath = bookFiles[book.id],
                sha256 = bookHashes[book.id].orEmpty().ifBlank { book.sha256 },
                locator = bookLocators[book.id],
                updatedAt = bookUpdatedAt[book.id] ?: book.updatedAt
            )
        }
        val persistedFonts = importedFonts.mapNotNull { name ->
            val path = importedFontFiles[name] ?: return@mapNotNull null
            PersistedFontRecord(name, path)
        }
        repository.saveState(
            PersistedAppState(
                books = persistedBooks,
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toSet(),
                fonts = persistedFonts,
                readerThemeIndex = readerThemeIndex,
                fontIndex = fontIndex,
                fontSizeSp = fontSizeSp,
                lineHeightRatio = lineHeightRatio,
                isVerticalScroll = isVerticalScroll,
                translateToolIndex = translateToolIndex,
                darkModeIndex = darkModeIndex,
                switches = switches,
                hasAccount = hasAccount,
                provider = SyncProvider.WEBDAV,
                webDavUrl = webDavForm.url,
                webDavUser = webDavForm.user,
                webDavEtag = webDavEtag
            )
        )
    }

    fun dispatch(action: ReaderAction) {
        when (action) {
            ReaderAction.Back -> navigateBack()
            ReaderAction.ExitReading -> navigateBack(forceNavigation = true)
            is ReaderAction.PushScreen -> push(action.screen)
            is ReaderAction.SelectTab -> selectTab(action.screen)
            is ReaderAction.OpenBook -> openBook(action.book, action.isWide)
            is ReaderAction.SetOverlay -> overlay = action.overlay
            is ReaderAction.ShowSnackbar -> {
                if (action.textRes != null) {
                    showSnackRes(action.textRes, actionLabel = action.actionLabel, actionKey = action.actionKey)
                } else {
                    action.text?.let { showSnack(it, action.actionLabel, action.actionKey) }
                }
            }
            ReaderAction.HandleSnackbarAction -> handleSnackAction()
            is ReaderAction.SearchBooks -> searchQuery = action.query
            is ReaderAction.SetBookFilter -> setBookFilter(action.filter, action.isWide)
            is ReaderAction.SelectBook -> books.firstOrNull { it.id == action.bookId }?.let { selectedBookId = it.id }
            ReaderAction.ClearBookSearch -> { searchQuery = ""; filter = BookFilter.ALL }
            ReaderAction.RetryLibrary -> libLoadState = LibraryLoadState.Ready
            ReaderAction.RequestImport -> overlay = null
            is ReaderAction.SetImportUris -> setImportUris(action.uris)
            is ReaderAction.ToggleImportFile -> {
                pickedFiles = if (action.index in pickedFiles) pickedFiles - action.index else pickedFiles + action.index
            }
            ReaderAction.ImportSelectedFiles -> performImport()
            is ReaderAction.StartDownload -> startDownload(action.bookId)
            ReaderAction.CancelDownload -> cancelDownload()
            ReaderAction.DeleteCurrentBook -> deleteCurrentBook()
            ReaderAction.StartReading -> startReading()
            ReaderAction.ToggleReaderControls -> {
                if (selectedSentence != null) clearSelection() else controlsVisible = !controlsVisible
            }
            ReaderAction.OpenContents -> { controlsVisible = false; push(Screen.CONTENTS) }
            ReaderAction.ClearSentenceSelection -> clearSelection()
            is ReaderAction.SetDualPage -> applyReaderPreferences(isDualPage = action.enabled)
            is ReaderAction.SyncEffectiveTheme -> {
                if (effectiveThemeIndex != action.effectiveThemeIndex) {
                    effectiveThemeIndex = action.effectiveThemeIndex
                    applyReaderPreferences()
                }
            }
            ReaderAction.CopySelection -> {
                clearSelection()
                showSnackRes(R.string.snackbar_copied)
            }
            ReaderAction.AddSelectionToNotes -> selectedSentence?.let { saveThought(it, "") }
            ReaderAction.TranslateSelection -> Unit // Handled by YueduApp launcher
            ReaderAction.ShareSelection -> Unit // Handled by YueduApp system share Intent
            is ReaderAction.SelectTocItem -> {
                readerSession?.toc?.getOrNull(action.index)?.let { item ->
                    readerSession?.goToTocItem(item)
                }
                controlsVisible = false
                if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex)
                screen = Screen.READING
            }
            is ReaderAction.SetReaderTheme -> {
                readerThemeIndex = action.index
                effectiveThemeIndex = action.index
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetFont -> {
                fontIndex = action.index.coerceIn(0, importedFonts.size + 1)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetFontSize -> {
                fontSizeSp = action.size.coerceIn(14, 26)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetLineHeight -> {
                lineHeightRatio = action.ratio.coerceIn(1.4f, 2.4f)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetVerticalScroll -> {
                isVerticalScroll = action.enabled
                applyReaderPreferences()
                schedulePersist()
            }
            ReaderAction.OpenNoteSearch -> noteSearchOpen = true
            ReaderAction.CloseNoteSearch -> { noteSearchOpen = false; noteQuery = "" }
            ReaderAction.RetryNotes -> Unit
            is ReaderAction.SearchNotes -> noteQuery = action.query
            is ReaderAction.OpenNoteActions -> overlay = OverlayState.NoteActions(action.noteId)
            is ReaderAction.EditNote -> startEditNote(action.note)
            is ReaderAction.SaveThought -> saveThought(action.quote, action.note)
            is ReaderAction.SetThoughtDraft -> {
                val thought = overlay as? OverlayState.ThoughtInput
                if (thought != null) overlay = thought.copy(draft = action.draft)
            }
            is ReaderAction.SetEditedQuote -> editQuote = action.quote
            is ReaderAction.SetEditedNote -> editNote = action.note
            ReaderAction.SaveEditedNote -> saveEditedNote()
            is ReaderAction.DeleteNote -> deleteNote(action.noteId)
            ReaderAction.DiscardThought -> { overlay = null; clearSelection() }
            ReaderAction.DiscardEdit -> {
                overlay = null
                screen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Screen.NOTES
            }
            ReaderAction.SyncNow -> syncNow()
            ReaderAction.ConfirmLogout -> {
                overlay = null
                hasAccount = false
                webDavEtag = null
                syncStatus = SyncStatus.UNSET
                repository.clearWebDavPassword()
                webDavForm = webDavForm.copy(password = "")
                schedulePersist()
            }
            ReaderAction.OpenTranslateSettings -> {
                fromReadingToSettings = true
                push(Screen.SETTINGS)
                openRadioPicker("tr")
            }
            ReaderAction.SaveWebDav -> saveWebDav()
            is ReaderAction.SetWebDavUrl -> webDavForm = webDavForm.copy(url = action.value, errorRes = null)
            is ReaderAction.SetWebDavUser -> webDavForm = webDavForm.copy(user = action.value, errorRes = null)
            is ReaderAction.SetWebDavPassword -> webDavForm = webDavForm.copy(password = action.value, errorRes = null)
            is ReaderAction.SetSwitch -> updateSwitch(action.key, action.enabled)
            is ReaderAction.OpenRadioPicker -> openRadioPicker(action.key)
            is ReaderAction.ApplyRadioChoice -> applyRadioChoice(action.key, action.index)
            is ReaderAction.RemoveImportedFont -> removeImportedFont(action.fontName)
            ReaderAction.RequestImportFont -> Unit // Handled by YueduApp SAF font picker
            is ReaderAction.ImportFontFromUri -> importFontFromUri(action.uri)
        }
        publishUiState()
    }

    fun handleVolumeKeyPage(isNext: Boolean): Boolean {
        if (screen != Screen.READING || !switches.volumeKeyPage) return false
        val session = readerSession ?: return false
        if (isNext) session.nextPage() else session.previousPage()
        return true
    }

    fun onAppBackgrounded() {
        persistJob?.cancel()
        persistNow()
        if (hasAccount && switches.autoSync && !isReadOnlyMode && canRunNetworkTransfer()) {
            syncNow()
        }
    }

    private fun startReading() {
        val targetBookId = selectedBookId
        if (targetBookId.isBlank()) {
            showSnackRes(R.string.snackbar_please_import_epub)
            return
        }
        val filePath = bookFiles[targetBookId]
        if (filePath.isNullOrBlank() || !File(filePath).exists()) {
            showSnackRes(R.string.not_downloaded_cloud)
            return
        }
        closeCurrentSession()
        viewModelScope.launch {
            val sha = bookHashes[targetBookId] ?: targetBookId
            when (val result = realReaderEngine.open(File(filePath), canonicalBookId = sha)) {
                is OpenResult.Success -> {
                    attachSessionAndOpen(targetBookId, result.session)
                    publishUiState()
                }
                is OpenResult.DrmProtected -> {
                    showSnackRes(R.string.import_drm_reason)
                    publishUiState()
                }
                is OpenResult.Corrupt -> {
                    showSnack(result.reason)
                    publishUiState()
                }
            }
        }
    }

    private fun closeCurrentSession() {
        sessionPositionJob?.cancel()
        sessionSelectionJob?.cancel()
        readerSession?.close()
        readerSession = null
    }

    private fun attachSessionAndOpen(bookId: String, session: BookSession) {
        readerSession = session
        session.apply(readerPreferences())
        // Restore locator with userInitiated = false so opening never overwrites newer remote progress!
        bookLocators[bookId]?.let { savedLocator ->
            runCatching { session.goTo(savedLocator, userInitiated = false) }
        }
        sessionPositionJob = viewModelScope.launch {
            session.position.collect { position ->
                chapterIndex = position.chapterIndex
                currentTocFragment = position.locator.fragment
                pageIndex = position.currentPage
                if (position.isUserNavigation) {
                    bookLocators[bookId] = position.locator
                    val now = System.currentTimeMillis()
                    bookUpdatedAt[bookId] = now
                    val pct = (position.progress * 100f).toInt().coerceIn(0, 100)
                    val idx = books.indexOfFirst { it.id == bookId }
                    if (idx >= 0) {
                        val existing = books[idx]
                        val newStatus = when {
                            pct >= 99 -> BookReadingStatus.READ
                            pct > 0 -> BookReadingStatus.IN_PROGRESS
                            else -> existing.status
                        }
                        books[idx] = existing.copy(progressPct = pct, status = newStatus, updatedAt = now)
                    }
                    schedulePersist()
                    scheduleAutoSync()
                }
                publishUiState()
            }
        }
        sessionSelectionJob = viewModelScope.launch {
            session.selection.collect { selection ->
                selectedSentence = selection?.text
                if (selection != null) controlsVisible = false
                publishUiState()
            }
        }
        controlsVisible = false
        push(Screen.READING)
    }

    private fun clearSelection() {
        selectedSentence = null
        readerSession?.clearSelection()
    }

    private fun resolveFontChoice(): Pair<String, String?> = when (fontIndex) {
        1 -> ReaderPreferences.FONT_SANS to null
        in 2..Int.MAX_VALUE -> {
            val fontName = importedFonts.getOrNull(fontIndex - 2)
            val filePath = fontName?.let { importedFontFiles[it] }
            if (fontName != null && !filePath.isNullOrBlank() && File(filePath).exists()) {
                filePath to filePath
            } else {
                ReaderPreferences.FONT_SERIF to null
            }
        }
        else -> ReaderPreferences.FONT_SERIF to null
    }

    private fun readerPreferences(isDualPage: Boolean? = null): ReaderPreferences {
        val (fontKey, fontPath) = resolveFontChoice()
        return ReaderPreferences(
            fontSizeSp = fontSizeSp.toFloat(),
            lineHeightMultiplier = lineHeightRatio,
            isVerticalScroll = isVerticalScroll,
            isDualPage = isDualPage ?: this.isDualPage,
            longPressSelect = switches.longPressSelect,
            fontKey = fontKey,
            fontFilePath = fontPath,
            themeIndex = effectiveThemeIndex
        )
    }

    private fun applyReaderPreferences(isDualPage: Boolean? = null) {
        if (isDualPage != null) this.isDualPage = isDualPage
        readerSession?.apply(readerPreferences(isDualPage))
    }

    private fun createUiState(): ReaderUiState {
        val validBookIds = books.map { it.id }.toSet()
        val filteredBooks = books.filter { book ->
            val matchesSearch = searchQuery.isBlank() || book.title.contains(searchQuery, true) ||
                book.author.contains(searchQuery, true)
            matchesBookFilter(book, filter) && matchesSearch
        }
        val filteredNotes = notes.filter { note ->
            if (note.bookId !in validBookIds) return@filter false
            val title = books.find { it.id == note.bookId }?.title.orEmpty()
            noteQuery.isBlank() || note.quoteText.contains(noteQuery, true) ||
                note.noteText.contains(noteQuery, true) || title.contains(noteQuery, true)
        }
        val libraryState = when (val loadState = libLoadState) {
            LibraryLoadState.Loading -> UiContentState.Loading
            LibraryLoadState.Ready -> if (books.isEmpty()) UiContentState.Empty else UiContentState.Content(books.toList())
            is LibraryLoadState.Error -> UiContentState.Error(loadState.message)
        }
        val notesState = if (filteredNotes.isEmpty()) UiContentState.Empty else UiContentState.Content(filteredNotes)
        val currentPosition = readerSession?.position?.value
        return ReaderUiState(
            screen = screen,
            backStack = backStack.toList(),
            overlay = overlay,
            snackbar = snackbar,
            isReadOnlyMode = isReadOnlyMode,
            books = books.toList(),
            library = libraryState,
            notesContent = notesState,
            filter = filter,
            searchQuery = searchQuery,
            selectedBookId = selectedBookId,
            downloadTask = downloadTask,
            notes = notes.toList(),
            noteSearchOpen = noteSearchOpen,
            noteQuery = noteQuery,
            editingNoteId = editingNoteId,
            editQuote = editQuote,
            editNote = editNote,
            chapterIndex = chapterIndex,
            currentTocFragment = currentTocFragment,
            pageIndex = pageIndex,
            controlsVisible = controlsVisible,
            selectedSentence = selectedSentence,
            readerThemeIndex = readerThemeIndex,
            fontIndex = fontIndex,
            fontSizeSp = fontSizeSp,
            lineHeightRatio = lineHeightRatio,
            isVerticalScroll = isVerticalScroll,
            hasAccount = hasAccount,
            provider = SyncProvider.WEBDAV,
            syncStatus = syncStatus,
            syncAtTextRes = syncAtTextRes,
            fromReadingToSettings = fromReadingToSettings,
            webDavForm = webDavForm,
            switches = switches,
            translateToolIndex = translateToolIndex,
            darkModeIndex = darkModeIndex,
            importedFontPresent = importedFonts.isNotEmpty(),
            importedFonts = importedFonts.toList(),
            importedFontFiles = importedFontFiles.toMap(),
            pickedFiles = pickedFiles.toSet(),
            currentChapterTitle = currentPosition?.chapterTitle.orEmpty(),
            tocItems = readerSession?.toc.orEmpty(),
            readerThemes = ReaderOptions.readerThemes,
            importCandidates = importCandidates,
            importResults = importResults,
            translateTools = ReaderOptions.translateTools,
            darkModes = ReaderOptions.darkModes,
            filteredBooks = filteredBooks,
            filteredNotes = filteredNotes,
            hasAnyNotes = notes.any { it.bookId in validBookIds },
            bookTitles = books.associate { it.id to it.title }
        )
    }

    private fun publishUiState() {
        _uiState.value = createUiState()
    }

    private fun setBookFilter(value: BookFilter, isWide: Boolean) {
        filter = value
        if (isWide) {
            books.firstOrNull { matchesBookFilter(it, value) }?.let { selectedBookId = it.id }
        }
    }

    private fun matchesBookFilter(book: Book, filter: BookFilter): Boolean =
        when (filter) {
            BookFilter.ALL -> book.isDownloaded
            BookFilter.IN_PROGRESS -> book.isDownloaded && book.status == BookReadingStatus.IN_PROGRESS
            BookFilter.UNREAD -> book.isDownloaded && book.status == BookReadingStatus.UNREAD
            BookFilter.READ -> book.isDownloaded && book.status == BookReadingStatus.READ
            BookFilter.NOT_DOWNLOADED -> !book.isDownloaded
        }

    private fun updateSwitch(key: SwitchSettingKey, enabled: Boolean) {
        switches = when (key) {
            SwitchSettingKey.AUTO_SYNC -> switches.copy(autoSync = enabled)
            SwitchSettingKey.AUTO_DOWNLOAD -> switches.copy(autoDownload = enabled)
            SwitchSettingKey.WIFI_ONLY -> switches.copy(wifiOnly = enabled)
            SwitchSettingKey.LONG_PRESS_SELECT -> switches.copy(longPressSelect = enabled)
            SwitchSettingKey.VOLUME_KEY_PAGE -> switches.copy(volumeKeyPage = enabled)
            SwitchSettingKey.KEEP_SCREEN_ON -> switches.copy(keepScreenOn = enabled)
        }
        if (key == SwitchSettingKey.AUTO_DOWNLOAD && enabled && canRunNetworkTransfer()) {
            books.firstOrNull { !it.isDownloaded }?.let { startDownload(it.id) }
        }
        if (key == SwitchSettingKey.LONG_PRESS_SELECT) applyReaderPreferences()
        schedulePersist()
    }

    private fun removeImportedFont(fontName: String) {
        val removedIdx = importedFonts.indexOf(fontName)
        if (removedIdx < 0) return
        importedFonts.removeAt(removedIdx)
        importedFontFiles.remove(fontName)?.let { runCatching { File(it).delete() } }
        val removedFontOptionIdx = removedIdx + 2
        fontIndex = when {
            fontIndex == removedFontOptionIdx -> 0
            fontIndex > removedFontOptionIdx -> fontIndex - 1
            else -> fontIndex
        }
        applyReaderPreferences()
        schedulePersist()
        showSnackRes(R.string.snackbar_font_deleted)
    }

    private fun importFontFromUri(uri: Uri) {
        viewModelScope.launch {
            importService.importFontFromUri(uri)
                .onSuccess { record ->
                    if (importedFonts.any { it.equals(record.name, ignoreCase = true) }) {
                        runCatching { File(record.filePath).delete() }
                        showSnackRes(R.string.snackbar_font_already_imported)
                    } else {
                        importedFonts += record.name
                        importedFontFiles[record.name] = record.filePath
                        schedulePersist()
                        showSnackRes(R.string.snackbar_font_imported, args = listOf(record.name))
                    }
                }
                .onFailure {
                    showSnackRes(R.string.snackbar_font_import_failed)
                }
            publishUiState()
        }
    }

    fun showSnack(text: String, actionLabel: String? = null, actionKey: String? = null) {
        showSnackbarMessage(SnackbarMessage(text = text, actionLabel = actionLabel, actionKey = actionKey))
    }

    private fun showSnackRes(
        textRes: Int,
        args: List<Any> = emptyList(),
        actionLabel: String? = null,
        actionLabelRes: Int? = null,
        actionKey: String? = null
    ) {
        showSnackbarMessage(
            SnackbarMessage(
                textRes = textRes,
                formatArgs = args,
                actionLabel = actionLabel,
                actionLabelRes = actionLabelRes,
                actionKey = actionKey
            )
        )
    }

    private fun showSnackbarMessage(message: SnackbarMessage) {
        snackJob?.cancel()
        snackbar = message
        snackJob = viewModelScope.launch {
            delay(4000)
            snackbar = null
            publishUiState()
        }
    }

    fun handleSnackAction() {
        val action = snackbar?.actionKey ?: return
        snackbar = null
        when (action) {
            "notes" -> selectTab(Screen.NOTES)
            "restore_note" -> deletedNoteCache?.let { n ->
                deletedNoteIds.remove(n.id)
                notes.add(0, n)
                deletedNoteCache = null
                schedulePersist()
            }
            "retry_sync" -> syncNow()
        }
    }

    fun push(target: Screen) {
        backStack.add(screen); screen = target; overlay = null; clearSelection(); snackbar = null
    }

    fun selectTab(target: Screen) {
        fromReadingToSettings = false; backStack.clear(); screen = target; overlay = null
        clearSelection(); controlsVisible = false; snackbar = null
    }

    fun navigateBack(forceNavigation: Boolean = false) {
        when (val ov = overlay) {
            is OverlayState.ThoughtInput -> {
                if (ov.draft.isNotBlank()) overlay = OverlayState.DiscardThoughtConfirm
                else { overlay = null; clearSelection() }
                return
            }
            is OverlayState.DiscardThoughtConfirm, is OverlayState.DiscardEditConfirm -> { overlay = null; return }
            null -> Unit
            else -> { overlay = null; clearSelection(); return }
        }
        if (selectedSentence != null) { clearSelection(); return }
        if (screen == Screen.NOTE_EDIT) {
            val orig = notes.find { it.id == editingNoteId }
            if (orig != null && (editQuote != orig.quoteText || editNote != orig.noteText)) {
                overlay = OverlayState.DiscardEditConfirm; return
            }
        }
        if (screen == Screen.READING && controlsVisible && !forceNavigation) { controlsVisible = false; return }
        if (backStack.isNotEmpty()) {
            screen = backStack.removeAt(backStack.lastIndex)
            controlsVisible = false
            fromReadingToSettings = false
            snackbar = null
        } else if (screen != Screen.LIBRARY) {
            selectTab(Screen.LIBRARY)
        }
    }

    fun openBook(book: Book, isWide: Boolean) {
        selectedBookId = book.id
        if (!isWide) push(Screen.DETAIL)
    }

    fun startDownload(bookId: String) {
        val book = books.find { it.id == bookId } ?: return
        if (!hasAccount) { showSnackRes(R.string.snackbar_enable_sync_first); return }
        if (!repository.isNetworkAvailable()) { showSnackRes(R.string.snackbar_download_no_network); return }
        if (switches.wifiOnly && !repository.isWifiConnected()) { showSnackRes(R.string.snackbar_wifi_required); return }
        if (downloadTask != null) return
        val sha = bookHashes[bookId].orEmpty().ifBlank { book.sha256 }
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val targetFile = File(repository.booksDir, "$sha.epub")

        dlJob = viewModelScope.launch {
            try {
                webDavEngine.downloadBook(config, sha, targetFile).collect { pct ->
                    if (pct < 100) {
                        downloadTask = DownloadTask(bookId, pct)
                    } else {
                        downloadTask = null
                        bookFiles[bookId] = targetFile.absolutePath
                        val idx = books.indexOfFirst { it.id == bookId }
                        if (idx >= 0) books[idx] = books[idx].copy(isDownloaded = true)
                        schedulePersist()
                        showSnackRes(R.string.snackbar_book_downloaded, listOf(book.title))
                    }
                    publishUiState()
                }
            } catch (e: Exception) {
                downloadTask = null
                showSnackRes(R.string.snackbar_download_failed, listOf(e.message ?: ""))
                publishUiState()
            }
        }
    }

    fun cancelDownload() { dlJob?.cancel(); downloadTask = null; showSnackRes(R.string.snackbar_download_cancelled) }

    fun deleteCurrentBook() {
        val b = currentBook ?: return
        overlay = null
        if (readerSession?.bookId == b.id) closeCurrentSession()
        bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
        val hash = bookHashes.remove(b.id) ?: b.sha256
        if (hash.isNotBlank()) deletedBookHashes += hash
        bookLocators.remove(b.id)
        bookUpdatedAt.remove(b.id)
        books.removeAll { it.id == b.id }
        notes.filter { it.bookId == b.id }.forEach { deletedNoteIds += it.id }
        notes.removeAll { it.bookId == b.id }
        selectedBookId = books.firstOrNull()?.id.orEmpty()
        backStack.clear()
        screen = Screen.LIBRARY
        schedulePersist()
        showSnackRes(R.string.snackbar_book_deleted, listOf(b.title))
        if (hasAccount && switches.autoSync && canRunNetworkTransfer()) scheduleAutoSync()
    }

    fun saveThought(quote: String, draft: String) {
        val createdAt = LocalDateTime.now()
            .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(Locale.getDefault()))
        val newNote = ThoughtNote(
            id = UUID.randomUUID().toString(),
            bookId = selectedBookId,
            time = createdAt,
            quoteText = quote.take(5000),
            noteText = draft.trim(),
            updatedAt = System.currentTimeMillis()
        )
        notes.add(0, newNote)
        overlay = null; clearSelection()
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_thought_saved, actionLabelRes = R.string.view, actionKey = "notes")
    }

    fun startEditNote(note: ThoughtNote) {
        editingNoteId = note.id; editQuote = note.quoteText; editNote = note.noteText; push(Screen.NOTE_EDIT)
    }

    fun saveEditedNote() {
        if (editQuote.isBlank()) { showSnackRes(R.string.snackbar_quote_required); return }
        val idx = notes.indexOfFirst { it.id == editingNoteId }
        if (idx >= 0) {
            notes[idx] = notes[idx].copy(
                quoteText = editQuote,
                noteText = editNote,
                updatedAt = System.currentTimeMillis()
            )
        }
        screen = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Screen.NOTES
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_saved)
    }

    fun deleteNote(noteId: String) {
        val target = notes.find { it.id == noteId } ?: return
        deletedNoteCache = target
        deletedNoteIds += noteId
        notes.removeAll { it.id == noteId }
        overlay = null
        schedulePersist()
        scheduleAutoSync()
        showSnackRes(R.string.snackbar_thought_deleted, actionLabelRes = R.string.undo, actionKey = "restore_note")
    }

    fun syncNow() {
        if (!hasAccount) { push(Screen.WEBDAV_FORM); return }
        if (!repository.isNetworkAvailable()) {
            syncStatus = SyncStatus.OFFLINE
            showSnackRes(R.string.snackbar_no_network)
            return
        }
        if (switches.wifiOnly && !repository.isWifiConnected()) {
            showSnackRes(R.string.snackbar_wifi_required)
            return
        }
        syncStatus = SyncStatus.SYNCING
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val conflictTag = getApplication<Application>().getString(R.string.sync_conflict_note_tag)

        viewModelScope.launch {
            val snapshot = SyncSnapshot(
                books = books.map { b ->
                    val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                    SyncBookItem(
                        id = b.id,
                        sha256 = hash,
                        title = b.title,
                        author = b.author,
                        description = b.description,
                        sizeText = b.sizeText,
                        remoteFileName = "$hash.epub",
                        progressPct = b.progressPct,
                        status = b.status,
                        locator = bookLocators[b.id],
                        updatedAt = bookUpdatedAt[b.id] ?: b.updatedAt
                    )
                },
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toSet()
            )
            when (val result = webDavEngine.syncSnapshot(config, snapshot, webDavEtag, conflictTag)) {
                is WebDavSyncResult.Success -> {
                    webDavEtag = result.etag
                    applyMergedSnapshot(result.merged)
                    // Upload any local books that don't yet exist on WebDAV
                    books.forEach { b ->
                        val localPath = bookFiles[b.id]
                        val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                        if (!localPath.isNullOrBlank() && File(localPath).exists() && hash !in deletedBookHashes) {
                            webDavEngine.uploadBook(config, File(localPath), hash)
                        }
                    }
                    // Clean up remote files for deleted books
                    deletedBookHashes.forEach { hash ->
                        webDavEngine.deleteRemoteBook(config, hash)
                    }
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = result.syncedAtRes
                    schedulePersist()
                }
                WebDavSyncResult.AuthExpired -> syncStatus = SyncStatus.AUTH_EXPIRED
                WebDavSyncResult.Offline -> syncStatus = SyncStatus.OFFLINE
                WebDavSyncResult.VersionTooOld -> {
                    syncStatus = SyncStatus.VERSION_OLD
                    isReadOnlyMode = true
                }
                is WebDavSyncResult.Failure -> {
                    syncStatus = SyncStatus.OFFLINE
                    showSnack(result.message)
                }
            }
            publishUiState()
        }
    }

    private fun applyMergedSnapshot(merged: SyncSnapshot) {
        deletedNoteIds.addAll(merged.deletedNoteIds)
        deletedBookHashes.addAll(merged.deletedBookHashes)

        // Remove local books & files that were deleted remotely
        val toRemove = books.filter { (bookHashes[it.id] ?: it.sha256) in deletedBookHashes }
        toRemove.forEach { b ->
            if (readerSession?.bookId == b.id) closeCurrentSession()
            bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
            bookHashes.remove(b.id)
            bookLocators.remove(b.id)
            bookUpdatedAt.remove(b.id)
            books.remove(b)
        }

        // Merge remote book progress and cloud-only entries
        merged.books.forEach { remoteBook ->
            val keyHash = remoteBook.sha256.ifBlank { remoteBook.id }
            if (keyHash in deletedBookHashes) return@forEach
            val existingIdx = books.indexOfFirst {
                (bookHashes[it.id] == keyHash) || it.id == remoteBook.id
            }
            if (existingIdx >= 0) {
                val localId = books[existingIdx].id
                val localTime = bookUpdatedAt[localId] ?: books[existingIdx].updatedAt
                if (remoteBook.updatedAt > localTime) {
                    books[existingIdx] = books[existingIdx].copy(
                        progressPct = remoteBook.progressPct,
                        status = remoteBook.status,
                        updatedAt = remoteBook.updatedAt
                    )
                    remoteBook.locator?.let { bookLocators[localId] = it }
                    bookUpdatedAt[localId] = remoteBook.updatedAt
                }
            } else {
                books += Book(
                    id = keyHash,
                    title = remoteBook.title,
                    author = remoteBook.author,
                    status = remoteBook.status,
                    progressPct = remoteBook.progressPct,
                    sizeText = remoteBook.sizeText,
                    description = remoteBook.description,
                    isDownloaded = false,
                    sha256 = keyHash,
                    updatedAt = remoteBook.updatedAt
                )
                bookHashes[keyHash] = keyHash
                remoteBook.locator?.let { bookLocators[keyHash] = it }
                bookUpdatedAt[keyHash] = remoteBook.updatedAt
            }
        }

        // Replace notes with merged set (already includes conflict copies & excludes tombstones)
        notes.clear()
        notes.addAll(merged.notes.filter { it.id !in deletedNoteIds })
    }

    fun saveWebDav() {
        val f = webDavForm
        webDavForm = f.copy(busy = true, errorRes = null)
        viewModelScope.launch {
            webDavEngine.testWebDav(f.url, f.user, f.password).onSuccess {
                repository.saveWebDavPassword(f.password)
                webDavForm = f.copy(busy = false, errorRes = null)
                hasAccount = true
                syncStatus = SyncStatus.OK
                syncAtTextRes = R.string.just_now
                backStack.clear()
                screen = Screen.SETTINGS
                schedulePersist()
                showSnackRes(R.string.snackbar_sync_enabled)
                if (switches.autoSync && canRunNetworkTransfer()) syncNow()
            }.onFailure {
                val messageRes = (it as? LocalizedEngineException)?.messageRes ?: R.string.sync_connection_failed
                webDavForm = f.copy(busy = false, errorRes = messageRes)
            }
            publishUiState()
        }
    }

    /** Batch import reads metadata only (never allocates heavy BookSession instances). */
    fun performImport() {
        if (pickedFiles.isEmpty()) return
        overlay = OverlayState.Importing
        importService.registerExistingHashes(bookHashes.values.toSet())
        val app = getApplication<Application>()
        viewModelScope.launch {
            val outcome = importService.importFiles(pickedFiles)
            val results = mutableListOf<ImportResultItem>()
            outcome.importedIndices.forEach { index ->
                val file = outcome.importedFiles[index] ?: return@forEach
                val hash = outcome.importedHashes[index] ?: return@forEach
                val openResult = EpubPackageParser.parseMetadataOnly(file)
                if (openResult is EpubPackageParser.ParseResult.Success) {
                    val meta = openResult.book.metadata
                    val title = meta.title.takeIf(String::isNotBlank)
                        ?: file.nameWithoutExtension.ifBlank { app.getString(R.string.import_untitled) }
                    val author = meta.author.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_unknown_author)
                    val description = meta.description.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_local_desc)
                    if (books.none { it.id == hash }) {
                        val now = System.currentTimeMillis()
                        books.add(
                            0,
                            Book(
                                id = hash,
                                title = title,
                                author = author,
                                status = BookReadingStatus.UNREAD,
                                progressPct = 0,
                                sizeText = formatImportedSize(file.length()),
                                description = description,
                                isDownloaded = true,
                                sha256 = hash,
                                updatedAt = now
                            )
                        )
                        bookUpdatedAt[hash] = now
                    }
                    bookFiles[hash] = file.absolutePath
                    bookHashes[hash] = hash
                    selectedBookId = hash
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    results += ImportResultItem(name, app.getString(R.string.import_success_reason), isSuccess = true, isError = false)
                } else {
                    runCatching { file.delete() }
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    val reason = when (openResult) {
                        is EpubPackageParser.ParseResult.DrmProtected -> app.getString(R.string.import_drm_reason)
                        is EpubPackageParser.ParseResult.Corrupt -> openResult.reason
                        is EpubPackageParser.ParseResult.Success -> app.getString(R.string.snackbar_import_failed)
                    }
                    results += ImportResultItem(name, reason, isSuccess = false, isError = true)
                }
            }
            outcome.failures.forEach { (index, reason) ->
                val name = importCandidates.getOrNull(index)?.name ?: "EPUB"
                results += ImportResultItem(name, reason, isSuccess = false, isError = true)
            }
            importResults = results
            schedulePersist()
            if (pickedFiles.size > 1 || outcome.failures.isNotEmpty()) {
                overlay = OverlayState.ImportResult
            } else {
                overlay = null
                showSnackRes(if (outcome.importedIndices.isNotEmpty()) R.string.snackbar_book_imported else R.string.snackbar_import_failed)
            }
            publishUiState()
        }
    }

    fun setImportUris(uris: List<Uri>) {
        viewModelScope.launch {
            importCandidates = importService.candidatesFromUris(uris)
            pickedFiles = emptySet()
            importResults = emptyList()
            overlay = if (importCandidates.isEmpty()) null else OverlayState.FilePicker
            if (importCandidates.isEmpty()) showSnackRes(R.string.snackbar_no_epub_selected)
            publishUiState()
        }
    }

    private fun formatImportedSize(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) "%.1f MB".format(mb) else "${bytes / 1024L} KB"
    }

    fun openRadioPicker(key: String) {
        val (title, opts, cur) = when (key) {
            "tr" -> Triple(R.string.setting_translate_tool, ReaderOptions.translateTools, translateToolIndex)
            "dark" -> Triple(R.string.setting_dark_mode, ReaderOptions.darkModes, darkModeIndex)
            else -> return
        }
        overlay = OverlayState.RadioPicker(key, title, opts, cur)
    }

    fun applyRadioChoice(key: String, index: Int) {
        when (key) {
            "tr" -> {
                translateToolIndex = index
                schedulePersist()
                if (fromReadingToSettings && backStack.isNotEmpty()) {
                    overlay = null; fromReadingToSettings = false
                    screen = backStack.removeAt(backStack.lastIndex)
                    if (index > 0) showSnackRes(R.string.snackbar_translate_tool_updated)
                    return
                }
            }
            "dark" -> {
                darkModeIndex = index
                schedulePersist()
            }
        }
        overlay = null
    }

    override fun onCleared() {
        persistJob?.cancel()
        autoSyncJob?.cancel()
        persistNow()
        closeCurrentSession()
        super.onCleared()
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/YueduApp.kt`

```kotlin
package com.yuedu.reader.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.layout.ThreePaneScaffoldValue
import androidx.compose.material3.adaptive.layout.calculatePaneScaffoldDirective
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.yuedu.reader.R
import com.yuedu.reader.data.Screen
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.ui.components.OverlayHost
import com.yuedu.reader.ui.screens.BookDetailScreen
import com.yuedu.reader.ui.screens.ContentsScreen
import com.yuedu.reader.ui.screens.FontsScreen
import com.yuedu.reader.ui.screens.LibraryScreen
import com.yuedu.reader.ui.screens.NoteEditScreen
import com.yuedu.reader.ui.screens.NotesScreen
import com.yuedu.reader.ui.screens.ReaderScreen
import com.yuedu.reader.ui.screens.SettingsScreen
import com.yuedu.reader.ui.screens.WebDavFormScreen
import com.yuedu.reader.ui.theme.YueduTheme
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.inv
import com.yuedu.reader.ui.theme.invPri
import com.yuedu.reader.ui.theme.mid
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onInv
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun YueduApp(vm: ReaderViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val shareQuoteLabel = stringResource(R.string.share_quote)
    val translateLabel = stringResource(R.string.translate)

    // System SAF file picker — zero broad storage permissions required
    val epubPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            vm.dispatch(ReaderAction.SetImportUris(uris))
        }
    }

    // System SAF font picker for real TTF/OTF imports
    val fontPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.dispatch(ReaderAction.ImportFontFromUri(uri))
        }
    }

    val actions = remember(vm, context, epubPickerLauncher, fontPickerLauncher, shareQuoteLabel, translateLabel) {
        ReaderActions { action ->
            when (action) {
                ReaderAction.RequestImport -> {
                    epubPickerLauncher.launch(arrayOf("application/epub+zip", "application/octet-stream"))
                }
                ReaderAction.RequestImportFont -> {
                    fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/x-font-ttf", "application/x-font-opentype", "application/octet-stream"))
                }
                ReaderAction.ShareSelection -> {
                    val quote = vm.uiState.value.selectedSentence
                    if (!quote.isNullOrBlank()) {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, quote)
                        }
                        val chooser = Intent.createChooser(sendIntent, shareQuoteLabel)
                        runCatching { context.startActivity(chooser) }
                            .onFailure { vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_share_unavailable)) }
                        vm.dispatch(ReaderAction.ClearSentenceSelection)
                    }
                }
                ReaderAction.TranslateSelection -> {
                    val quote = vm.uiState.value.selectedSentence
                    if (!quote.isNullOrBlank()) {
                        if (vm.uiState.value.translateToolIndex <= 0) {
                            vm.dispatch(ReaderAction.SetOverlay(com.yuedu.reader.data.OverlayState.NoTranslateTool))
                        } else {
                            val processIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
                                putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
                            }
                            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, quote)
                            }
                            val launched = runCatching {
                                if (processIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(Intent.createChooser(processIntent, translateLabel))
                                } else {
                                    context.startActivity(Intent.createChooser(fallbackIntent, translateLabel))
                                }
                            }.isSuccess
                            if (launched) {
                                vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_requested))
                            } else {
                                vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_unavailable))
                            }
                            vm.dispatch(ReaderAction.ClearSentenceSelection)
                        }
                    }
                }
                else -> vm.dispatch(action)
            }
        }
    }
    YueduAppScreen(state, actions, readerSession = vm.readerSession)
}

@Composable
fun YueduAppScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    modifier: Modifier = Modifier,
    readerSession: BookSession? = null
) {
    val state = uiState
    YueduTheme(darkModeSetting = state.darkModeIndex) {
        val c = MaterialTheme.colorScheme
        val canPop = state.overlay != null || state.selectedSentence != null ||
            state.controlsVisible || state.backStack.isNotEmpty() || state.screen != Screen.LIBRARY
        BackHandler(enabled = canPop) { actions.dispatch(ReaderAction.Back) }

        BoxWithConstraints(modifier = modifier.fillMaxSize().background(c.bg)) {
            val isPhone = maxWidth < 600.dp
            val isRail = maxWidth >= 600.dp
            val isWide = maxWidth >= 840.dp
            val isTop = state.screen in listOf(Screen.LIBRARY, Screen.NOTES, Screen.SETTINGS)
            val showBottomBar = isPhone && isTop
            val showRail = isRail && state.screen !in listOf(Screen.READING, Screen.NOTE_EDIT)

            Row(Modifier.fillMaxSize()) {
                if (showRail) YueduNavigationRail(state, actions)

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                        .then(if (state.screen != Screen.READING) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                ) {
                    Column(Modifier.fillMaxSize()) {
                        NavDisplay(
                            backStack = state.backStack + state.screen,
                            onBack = { actions.dispatch(ReaderAction.Back) },
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            entryProvider = entryProvider {
                                Screen.entries.forEach { destination ->
                                    addEntryProvider(destination) {
                                        ReaderDestination(destination, state, actions, isPhone, isWide, readerSession)
                                    }
                                }
                            }
                        )
                        if (showBottomBar) YueduBottomNavigationBar(state, actions)
                    }

                    OverlayHost(state, actions)

                    val snack = state.snackbar
                    if (snack != null) {
                        val snackText = snack.textRes?.let { stringResource(it, *snack.formatArgs.toTypedArray()) }
                            ?: snack.text.orEmpty()
                        val snackActionLabel = snack.actionLabelRes?.let { stringResource(it) } ?: snack.actionLabel
                        val bottomPad = when {
                            showBottomBar && state.screen == Screen.LIBRARY && state.books.isNotEmpty() -> 152.dp
                            showBottomBar -> 88.dp
                            state.screen == Screen.DETAIL -> 104.dp
                            else -> 32.dp
                        }
                        Snackbar(
                            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp, 0.dp, 16.dp, bottomPad)
                                .fillMaxWidth().widthIn(max = 560.dp),
                            action = snackActionLabel?.let { label ->
                                {
                                    TextButton(onClick = { actions.dispatch(ReaderAction.HandleSnackbarAction) }) {
                                        Text(label, color = c.invPri, fontWeight = FontWeight.Medium)
                                    }
                                }
                            },
                            containerColor = c.inv,
                            contentColor = c.onInv,
                            actionContentColor = c.invPri,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(snackText, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderDestination(
    destination: Screen,
    state: ReaderUiState,
    actions: ReaderActions,
    isPhone: Boolean,
    isWide: Boolean,
    readerSession: BookSession?
) {
    when (destination) {
        Screen.LIBRARY -> if (isWide && state.books.isNotEmpty()) {
            LibraryDetailScaffold(state, actions)
        } else {
            LibraryScreen(state, actions, isPhone, isWide = false, columns = if (isPhone) 3 else 4)
        }

        Screen.DETAIL -> if (isWide) {
            LibraryDetailScaffold(state, actions)
        } else {
            BookDetailScreen(state, actions, showBack = true, isWideCard = false)
        }

        Screen.READING -> ReaderScreen(state, actions, readerSession, isWide)
        Screen.CONTENTS -> ContentsScreen(state, actions)
        Screen.NOTES -> NotesScreen(state, actions, isWide)
        Screen.NOTE_EDIT -> NoteEditScreen(state, actions)
        Screen.SETTINGS -> SettingsScreen(state, actions)
        Screen.SYNC_SETUP, Screen.WEBDAV_FORM -> WebDavFormScreen(state, actions)
        Screen.FONTS -> FontsScreen(state, actions)
    }
}

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun LibraryDetailScaffold(state: ReaderUiState, actions: ReaderActions) {
    val directive = calculatePaneScaffoldDirective(currentWindowAdaptiveInfo())
    ListDetailPaneScaffold(
        directive = directive,
        value = ThreePaneScaffoldValue(
            primary = PaneAdaptedValue.Expanded,
            secondary = PaneAdaptedValue.Expanded,
            tertiary = PaneAdaptedValue.Hidden
        ),
        listPane = { LibraryScreen(state, actions, isPhone = false, isWide = true, columns = 4) },
        detailPane = { BookDetailScreen(state, actions, showBack = false, isWideCard = true) }
    )
}

private data class NavItem(val screen: Screen, val labelRes: Int, val icon: ImageVector)
private val navItems = listOf(
    NavItem(Screen.NOTES, R.string.nav_notes, Icons.AutoMirrored.Filled.Notes),
    NavItem(Screen.LIBRARY, R.string.nav_library, Icons.AutoMirrored.Filled.LibraryBooks),
    NavItem(Screen.SETTINGS, R.string.nav_settings, Icons.Default.Settings)
)

@Composable
private fun YueduBottomNavigationBar(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = c.mid,
        tonalElevation = 0.dp
    ) {
        navItems.forEach { item ->
            val label = stringResource(item.labelRes)
            NavigationBarItem(
                selected = state.isNavigationItemSelected(item.screen),
                onClick = { actions.dispatch(ReaderAction.SelectTab(item.screen)) },
                icon = { Icon(item.icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.onSc,
                    selectedTextColor = c.on,
                    indicatorColor = c.sc,
                    unselectedIconColor = c.variant,
                    unselectedTextColor = c.variant
                )
            )
        }
    }
}

@Composable
private fun YueduNavigationRail(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationRail(
        modifier = Modifier.width(96.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.statusBars),
        containerColor = c.mid,
        header = {
            FloatingActionButton(
                onClick = { actions.dispatch(ReaderAction.RequestImport) },
                shape = RoundedCornerShape(16.dp),
                containerColor = c.sc,
                contentColor = c.onSc,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, stringResource(R.string.import_books))
            }
        }
    ) {
        navItems.forEach { item ->
            val label = stringResource(item.labelRes)
            NavigationRailItem(
                selected = state.isNavigationItemSelected(item.screen),
                onClick = { actions.dispatch(ReaderAction.SelectTab(item.screen)) },
                icon = { Icon(item.icon, contentDescription = label) },
                label = { Text(label) },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = c.onSc,
                    selectedTextColor = c.on,
                    indicatorColor = c.sc,
                    unselectedIconColor = c.variant,
                    unselectedTextColor = c.variant
                )
            )
        }
    }
}

private fun ReaderUiState.isNavigationItemSelected(itemScreen: Screen): Boolean =
    screen == itemScreen ||
        (itemScreen == Screen.LIBRARY && screen == Screen.DETAIL) ||
        (itemScreen == Screen.SETTINGS && screen in listOf(Screen.FONTS, Screen.SYNC_SETUP, Screen.WEBDAV_FORM))
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/components/CommonComponents.kt`

```kotlin
package com.yuedu.reader.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.variant

private data class CoverColor(
    val lightBase: Color,
    val lightRegion: Color,
    val lightText: Color,
    val darkBase: Color,
    val darkRegion: Color,
    val darkText: Color
)

private val coverPalettes = listOf(
    CoverColor(Color(0xFFCFE9D9), Color(0xFF8FCBAA), Color(0xFF0A3622), Color(0xFF202923), Color(0xFF527A63), Color(0xFFE0F2E6)),
    CoverColor(Color(0xFFD3E3FD), Color(0xFF9BBDF9), Color(0xFF062E6F), Color(0xFF202630), Color(0xFF5475A0), Color(0xFFE1ECFA)),
    CoverColor(Color(0xFFFCEBB0), Color(0xFFF2CB57), Color(0xFF3D2E00), Color(0xFF2C2A20), Color(0xFF8A7942), Color(0xFFF4EBC9)),
    CoverColor(Color(0xFFFFDBD1), Color(0xFFFFAD97), Color(0xFF5C1A0A), Color(0xFF2C2522), Color(0xFF966346), Color(0xFFF6E6DB)),
    CoverColor(Color(0xFFECDCFF), Color(0xFFCCAEF5), Color(0xFF2F1058), Color(0xFF282431), Color(0xFF756590), Color(0xFFECE5F8)),
    CoverColor(Color(0xFFC6ECEF), Color(0xFF85CFD6), Color(0xFF00363B), Color(0xFF202A2C), Color(0xFF4F777C), Color(0xFFE0F0F1))
)

private val coverShapes by lazy {
    listOf(
        "M90 50A17 17 0 0 1 78.3 78.3A17 17 0 0 1 50 90A17 17 0 0 1 21.7 78.3A17 17 0 0 1 10 50A17 17 0 0 1 21.7 21.7A17 17 0 0 1 50 10A17 17 0 0 1 78.3 21.7A17 17 0 0 1 90 50Z",
        "M50 20A30 30 0 1 1 80 50A30 30 0 1 1 50 80A30 30 0 1 1 20 50A30 30 0 1 1 50 20Z",
        "M0 100V50a50 50 0 0 1 100 0v50Z",
        "M50 2Q56 2 62 8L92 38Q104 50 92 62L62 92Q50 104 38 92L8 62Q-4 50 8 38L38 8Q44 2 50 2Z",
        "M50 0a50 50 0 1 1 0 100a50 50 0 1 1 0-100Z",
        "M12 57a32 32 0 0 1 0-45a32 32 0 0 1 45 0l31 31a32 32 0 0 1 0 45a32 32 0 0 1-45 0Z"
    ).map { PathParser().parsePathString(it).toPath() }
}

@Composable
fun BookCoverBox(
    bookId: String,
    title: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    contentPadding: Dp = 12.dp,
    alpha: Float = 1f
) {
    val palette = coverPalettes[bookId.hashCode().mod(coverPalettes.size)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    ) {
        Box {
            BookCoverArtwork(bookId, Modifier.matchParentSize(), alpha)
            Text(
                text = title,
                modifier = Modifier.padding(contentPadding),
                color = (if (isDark) palette.darkText else palette.lightText).copy(alpha = alpha),
                fontSize = fontSize,
                lineHeight = fontSize * 1.4f,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun BookCoverArtwork(bookId: String, modifier: Modifier = Modifier, alpha: Float = 1f) {
    val hash = bookId.hashCode()
    val palette = coverPalettes[hash.mod(coverPalettes.size)]
    val shape = coverShapes[Math.floorDiv(hash, coverPalettes.size).mod(coverShapes.size)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    val baseColor = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    val regionColor = (if (isDark) palette.darkRegion else palette.lightRegion).copy(alpha = alpha)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(baseColor, size = Size(w, h))
        val side = 112.dp.toPx()
        val bleed = 22.dp.toPx()
        withTransform({
            translate(w - side + bleed, h - side + bleed)
            scale(side / 100f, side / 100f, pivot = Offset.Zero)
        }) {
            drawPath(shape, regionColor)
        }
    }
}

@Composable
fun EmptyOrErrorState(
    icon: ImageVector,
    title: String,
    message: String,
    buttonLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = c.pri, modifier = Modifier.size(48.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.on, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.variant, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 16.dp))
        Button(
            onClick = onAction,
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
            modifier = Modifier.height(56.dp)
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/components/Overlays.kt`

```kotlin
package com.yuedu.reader.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.err
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.low
import com.yuedu.reader.ui.theme.ok
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant
import com.yuedu.reader.ui.theme.ReaderFontSerif

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConnectedChoiceButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimumItemWidth: Dp? = null,
    equalWidthItems: Boolean = false
) {
    SingleChoiceSegmentedButtonRow(modifier) {
        options.forEachIndexed { index, label ->
            SegmentedButton(
                selected = selectedIndex == index,
                onClick = { onSelected(index) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                modifier = when {
                    minimumItemWidth != null -> Modifier.widthIn(min = minimumItemWidth)
                    equalWidthItems -> Modifier.weight(1f)
                    else -> Modifier
                },
                label = { Text(label, maxLines = 1) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OverlayHost(uiState: ReaderUiState, actions: ReaderActions) {
    val ov = uiState.overlay ?: return
    val c = MaterialTheme.colorScheme

    when (ov) {
        is OverlayState.ReadSettings -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).verticalScroll(rememberScrollState())) {
                    Text(stringResource(R.string.reader_settings), fontSize = 22.sp, color = c.on, modifier = Modifier.padding(bottom = 16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        uiState.readerThemes.forEachIndexed { idx, theme ->
                            val on = uiState.readerThemeIndex == idx
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.width(72.dp).clickable { actions.dispatch(ReaderAction.SetReaderTheme(idx)) }) {
                                Box(Modifier.size(56.dp).clip(CircleShape).background(theme.bg).border(if (on) 3.dp else 1.dp, if (on) c.pri else c.out, CircleShape), contentAlignment = Alignment.Center) {
                                    Text(stringResource(R.string.reader_theme_sample), fontSize = 18.sp, color = theme.fg)
                                }
                                Text(stringResource(theme.labelRes), fontSize = 12.sp, color = c.on)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val fontOptions = listOf(
                        stringResource(R.string.font_source_han_serif),
                        stringResource(R.string.font_source_han_sans)
                    ) + uiState.importedFonts
                    ConnectedChoiceButtonGroup(
                        options = fontOptions,
                        selectedIndex = uiState.fontIndex,
                        onSelected = { actions.dispatch(ReaderAction.SetFont(it)) },
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        minimumItemWidth = 112.dp
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.reader_font_size, uiState.fontSizeSp), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(uiState.fontSizeSp.toFloat(), { actions.dispatch(ReaderAction.SetFontSize(it.toInt())) }, valueRange = 14f..26f, colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri))
                    Text(stringResource(R.string.reader_line_height, uiState.lineHeightRatio), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(uiState.lineHeightRatio, { actions.dispatch(ReaderAction.SetLineHeight(Math.round(it * 10f) / 10f)) }, valueRange = 1.4f..2.4f, colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri))
                    Spacer(Modifier.height(8.dp))
                    val pageModes = listOf(
                        R.string.reader_horizontal_pages to false,
                        R.string.reader_vertical_scroll to true
                    )
                    ConnectedChoiceButtonGroup(
                        options = pageModes.map { (labelRes, _) -> stringResource(labelRes) },
                        selectedIndex = pageModes.indexOfFirst { it.second == uiState.isVerticalScroll },
                        modifier = Modifier.fillMaxWidth(),
                        equalWidthItems = true,
                        onSelected = { index ->
                            pageModes.getOrNull(index)?.let { (_, isVerticalScroll) ->
                                actions.dispatch(ReaderAction.SetVerticalScroll(isVerticalScroll))
                            }
                        }
                    )
                }
            }
        }
        is OverlayState.ThoughtInput -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.Back) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Box(Modifier.width(4.dp).height(48.dp).background(c.pri))
                        Spacer(Modifier.width(12.dp))
                        Text(ov.quote, fontFamily = ReaderFontSerif, fontSize = 17.sp, lineHeight = 28.sp, color = c.on)
                    }
                    OutlinedTextField(ov.draft, { actions.dispatch(ReaderAction.SetThoughtDraft(it)) }, label = { Text(stringResource(R.string.thought_optional)) }, placeholder = { Text(stringResource(R.string.write_thought)) }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { actions.dispatch(ReaderAction.Back) }) { Text(stringResource(R.string.cancel), color = c.pri) }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { actions.dispatch(ReaderAction.SaveThought(ov.quote, ov.draft)) }, shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri)) { Text(stringResource(R.string.save)) }
                    }
                }
            }
        }
        is OverlayState.NoteActions -> {
            val target = uiState.notes.find { it.id == ov.noteId } ?: return
            BottomSheetWrap(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                SheetActionRow(Icons.Default.Edit, stringResource(R.string.edit_again), c.on) { actions.dispatch(ReaderAction.EditNote(target)) }
                SheetActionRow(Icons.Default.Delete, stringResource(R.string.delete), c.err) { actions.dispatch(ReaderAction.DeleteNote(target.id)) }
            }
        }
        is OverlayState.FilePicker -> Column(Modifier.fillMaxSize().background(c.bg)) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Icon(Icons.Default.Close, stringResource(R.string.cancel), tint = c.on) }
                Text(stringResource(R.string.import_books), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
                TextButton(onClick = { actions.dispatch(ReaderAction.ImportSelectedFiles) }) {
                    Text(if (uiState.pickedFiles.isNotEmpty()) stringResource(R.string.import_count, uiState.pickedFiles.size) else stringResource(R.string.import_action), color = c.pri)
                }
            }
            Text(stringResource(R.string.system_file_picker_multi), fontSize = 12.sp, color = c.variant, modifier = Modifier.padding(24.dp, 4.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                uiState.importCandidates.forEachIndexed { idx, file ->
                    val on = idx in uiState.pickedFiles
                    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).background(if (on) c.sc else c.bg).clickable {
                        actions.dispatch(ReaderAction.ToggleImportFile(idx))
                    }.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Icon(if (on) Icons.Default.Check else Icons.Default.Description, null, tint = c.on)
                        Column(Modifier.weight(1f)) { Text(file.name, fontSize = 16.sp, lineHeight = 22.sp, color = c.on); Text(file.size, fontSize = 12.sp, lineHeight = 18.sp, color = c.variant) }
                    }
                }
            }
        }
        is OverlayState.Importing -> CenteredDialog(stringResource(R.string.importing)) { LinearProgressIndicator(Modifier.fillMaxWidth(), color = c.pri, trackColor = c.sc) }
        is OverlayState.ImportResult -> CenteredDialog(stringResource(R.string.import_complete), okLabel = stringResource(R.string.got_it), onOk = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
            uiState.importResults.forEach { res ->
                val tint = when { res.isSuccess -> c.ok; res.isError -> c.err; else -> c.variant }
                val ic = when { res.isSuccess -> Icons.Default.Check; res.isError -> Icons.Default.Warning; else -> Icons.Default.Description }
                Row(Modifier.padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(ic, null, tint = tint); Column(Modifier.weight(1f)) { Text(res.name, fontSize = 14.sp, lineHeight = 20.sp, color = c.on); Text(res.reason, fontSize = 12.sp, lineHeight = 18.sp, color = tint) }
                }
            }
        }
        is OverlayState.DeleteBookConfirm -> CenteredDialog(stringResource(R.string.delete_book_title), stringResource(R.string.delete), stringResource(R.string.cancel), { actions.dispatch(ReaderAction.DeleteCurrentBook) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.delete_book_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.DiscardThoughtConfirm -> CenteredDialog(stringResource(R.string.discard_thought_title), stringResource(R.string.discard), stringResource(R.string.continue_editing), { actions.dispatch(ReaderAction.DiscardThought) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.discard_thought_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.DiscardEditConfirm -> CenteredDialog(stringResource(R.string.discard_edit_title), stringResource(R.string.discard), stringResource(R.string.continue_editing), { actions.dispatch(ReaderAction.DiscardEdit) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.discard_edit_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.LogoutConfirm -> CenteredDialog(stringResource(R.string.logout_sync_title), stringResource(R.string.exit), stringResource(R.string.cancel), { actions.dispatch(ReaderAction.ConfirmLogout) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) { Text(stringResource(R.string.logout_sync_message), fontSize = 14.sp, color = c.variant) }
        is OverlayState.NoTranslateTool -> CenteredDialog(stringResource(R.string.translate_tool_unset_title), stringResource(R.string.go_to_settings), stringResource(R.string.cancel), { actions.dispatch(ReaderAction.OpenTranslateSettings) }, { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
            Text(stringResource(R.string.translate_tool_unset_message), fontSize = 14.sp, color = c.variant)
        }
        is OverlayState.RadioPicker -> CenteredDialog(stringResource(ov.titleRes), cancelLabel = stringResource(R.string.cancel), onCancel = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
            ov.options.forEachIndexed { idx, labelRes ->
                val on = idx == ov.selectedIndex
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(
                        selected = on,
                        role = Role.RadioButton,
                        onClick = { actions.dispatch(ReaderAction.ApplyRadioChoice(ov.key, idx)) }
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    RadioButton(selected = on, onClick = null)
                    Text(stringResource(labelRes), modifier = Modifier.weight(1f), fontSize = 16.sp, lineHeight = 22.sp, color = c.on)
                }
            }
        }

    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AppModalBottomSheet(
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 640.dp,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        content = content
    )
}

@Composable private fun BottomSheetWrap(onDismiss: () -> Unit, title: String? = null, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    AppModalBottomSheet(onDismiss = onDismiss) {
        Column(Modifier.padding(bottom = 32.dp)) {
            if (title != null) Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = c.on, modifier = Modifier.padding(24.dp, 8.dp))
            content()
        }
    }
}
@Composable private fun SheetActionRow(icon: ImageVector, label: String, color: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(icon, null, tint = color); Text(label, fontSize = 16.sp, color = color)
    }
}
@Composable private fun CenteredDialog(title: String, okLabel: String? = null, cancelLabel: String? = null, onOk: (() -> Unit)? = null, onCancel: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val c = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = { onCancel?.invoke() },
        title = { Text(title) },
        text = { Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) { content() } },
        confirmButton = {
            if (okLabel != null && onOk != null) {
                TextButton(onClick = onOk) { Text(okLabel, color = c.pri) }
            }
        },
        dismissButton = {
            if (cancelLabel != null && onCancel != null) {
                TextButton(onClick = onCancel) { Text(cancelLabel, color = c.pri) }
            }
        },
        containerColor = c.high
    )
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/reading/PageRenderer.kt`

```kotlin
package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.EpubPackageParser
import com.yuedu.reader.engine.InlineSpan
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.ReaderPreferences
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext

/**
 * Dedicated UI renderer for immutable [PageFragmentResult] display lists.
 *
 * Key guarantees:
 * - Draws each character at its exact [DrawItem.TextItem.charPositions] so justified
 *   alignment and CLREQ punctuation compression render identically to hit-testing.
 * - Fully renders [InlineSpan] styling (bold, italic, underline, strikethrough,
 *   monospace, superscript, subscript, links, and theme-adapted inline colors).
 * - Resolves and applies the selected Typeface (Serif, Sans, or imported TTF/OTF).
 * - Ensures wide-screen content width matches the exact inner Canvas width (no clipping).
 */
@Composable
fun ReaderPageView(
    session: BookSession,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onCenterTap: () -> Unit
) {
    val renderState by session.renderState.collectAsState()
    val prefs by session.preferences.collectAsState()
    val density = LocalDensity.current
    val painter = remember { DisplayListPainter() }
    val bitmapCache = remember(session.bookId) { ConcurrentHashMap<String, Bitmap>() }

    suspend fun loadBitmap(bookFile: File?, entryPath: String): Bitmap? {
        if (bookFile == null) return null
        bitmapCache[entryPath]?.let { return it }
        return withContext(Dispatchers.IO) {
            val bytes = EpubPackageParser.readEntryBytes(bookFile, entryPath) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )?.also { bmp ->
                if (bitmapCache.size > 16) bitmapCache.keys.firstOrNull()?.let(bitmapCache::remove)
                bitmapCache[entryPath] = bmp
            }
        }
    }

    BoxWithConstraints(modifier = modifier) {
        val isDual = isWide && !prefs.isVerticalScroll && maxWidth >= 720.dp
        val hMarginDp = if (isDual) 36f else prefs.horizontalMarginDp
        val columnWidthDp = if (isDual) (maxWidth / 2f) else maxWidth
        // Clamp outer column width to 640dp max, then subtract margins ONCE so Canvas & layout agree.
        val outerColumnWidthDp = columnWidthDp.value.coerceAtMost(640f)
        val innerContentWidthPx = ((outerColumnWidthDp - hMarginDp * 2f) * density.density)
            .coerceAtLeast(160f * density.density)
        val innerContentHeightPx = ((maxHeight.value - prefs.topMarginDp - prefs.bottomMarginDp) * density.density)
            .coerceAtLeast(220f * density.density)

        LaunchedEffect(innerContentWidthPx, innerContentHeightPx, density.density, isDual) {
            session.updateViewport(innerContentWidthPx, innerContentHeightPx, density.density, isDual)
        }

        if (renderState.isVerticalScroll) {
            val listState = rememberLazyListState(
                initialFirstVisibleItemIndex = renderState.chapterIndex.coerceIn(
                    0,
                    (renderState.scrollChunks.size - 1).coerceAtLeast(0)
                )
            )
            LaunchedEffect(listState, renderState.scrollChunks.size) {
                if (renderState.scrollChunks.isEmpty()) return@LaunchedEffect
                snapshotFlow {
                    val idx = listState.firstVisibleItemIndex
                    val firstVisible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == idx }
                    val itemHeight = firstVisible?.size?.takeIf { it > 0 } ?: 1
                    val fraction = (listState.firstVisibleItemScrollOffset.toFloat() / itemHeight).coerceIn(0f, 1f)
                    idx to fraction
                }
                    .distinctUntilChanged()
                    .collect { (idx, fraction) ->
                        val chunk = renderState.scrollChunks.getOrNull(idx) ?: return@collect
                        session.onScrollChanged(chunk.chapterIndex, fraction)
                    }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onCenterTap() })
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = outerColumnWidthDp.dp)
                        .fillMaxWidth()
                        .padding(horizontal = hMarginDp.dp)
                ) {
                    itemsIndexed(renderState.scrollChunks, key = { _, c -> c.key }) { _, chunk ->
                        val loadedImages = remember(chunk.key) { mutableStateMapOf<String, Bitmap>() }
                        LaunchedEffect(chunk.key) {
                            chunk.fragment.items.filterIsInstance<DrawItem.ImageItem>().forEach { img ->
                                loadBitmap(renderState.imageFile, img.entryPath)?.let { loadedImages[img.entryPath] = it }
                            }
                        }
                        val hDp = with(density) { chunk.fragment.usedHeightPx.toDp() }.coerceAtLeast(64.dp)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(hDp)
                                .pointerInput(chunk.key) {
                                    detectTapGestures(
                                        onTap = { onCenterTap() },
                                        onLongPress = { offset ->
                                            session.onLongPress(chunk.fragment, offset.x, offset.y)
                                        }
                                    )
                                }
                        ) {
                            drawIntoCanvas { canvas ->
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = chunk.fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath
                                )
                            }
                        }
                        Spacer(Modifier.height(32.dp))
                    }
                }
            }
        } else {
            val dragAccum = remember { mutableFloatStateOf(0f) }
            val edgeReservePx = with(density) { 16.dp.toPx() }
            val visiblePages = renderState.visiblePages

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(renderState.chapterIndex, isDual) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccum.floatValue = 0f },
                            onDragEnd = {
                                when {
                                    dragAccum.floatValue < -40f -> session.nextPage()
                                    dragAccum.floatValue > 40f -> session.previousPage()
                                }
                            },
                            onDragCancel = { dragAccum.floatValue = 0f },
                            onHorizontalDrag = { _, amount -> dragAccum.floatValue += amount }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                visiblePages.forEachIndexed { idx, fragment ->
                    val pageKey = "${renderState.chapterIndex}-${renderState.currentPage + idx}-${prefs.fontKey}"
                    val loadedImages = remember(pageKey) { mutableStateMapOf<String, Bitmap>() }
                    LaunchedEffect(pageKey) {
                        fragment.items.filterIsInstance<DrawItem.ImageItem>().forEach { img ->
                            loadBitmap(renderState.imageFile, img.entryPath)?.let { loadedImages[img.entryPath] = it }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = outerColumnWidthDp.dp)
                                .fillMaxWidth()
                                .padding(horizontal = hMarginDp.dp)
                                .pointerInput(pageKey, isDual) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            if (offset.x < edgeReservePx) return@detectTapGestures
                                            val ratio = if (size.width > 0) offset.x / size.width.toFloat() else 0.5f
                                            when {
                                                ratio < 0.30f -> session.previousPage()
                                                ratio > 0.70f -> session.nextPage()
                                                else -> onCenterTap()
                                            }
                                        },
                                        onLongPress = { offset ->
                                            session.onLongPress(fragment, offset.x, offset.y)
                                        }
                                    )
                                }
                        ) {
                            drawIntoCanvas { canvas ->
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private class DisplayListPainter {
    private val paintCache = HashMap<Int, TextPaint>()
    private val typefaceCache = HashMap<String, Typeface>()
    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tempRect = RectF()
    private val LINK_BLUE = 0xFF0B57D0.toInt()
    private val LINK_BLUE_DARK = 0xFFA8C7FA.toInt()

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SANS -> Typeface.SANS_SERIF
            ReaderPreferences.FONT_SERIF -> Typeface.SERIF
            else -> {
                if (!fontFilePath.isNullOrBlank()) {
                    typefaceCache.getOrPut(fontFilePath) {
                        runCatching { Typeface.createFromFile(File(fontFilePath)) }.getOrDefault(Typeface.SERIF)
                    }
                } else Typeface.SERIF
            }
        }
    }

    private fun paintFor(
        fontKey: String,
        fontFilePath: String?,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        colorInt: Int,
        underline: Boolean,
        strikethrough: Boolean
    ): TextPaint {
        val styleBits = (if (bold) 1 else 0) or
            (if (italic) 2 else 0) or
            (if (monospace) 4 else 0)
        val key = (fontKey.hashCode() * 31 + fontSizePx.toInt()) * 16 + styleBits
        val paint = paintCache.getOrPut(key) {
            val base = resolveBaseTypeface(monospace, fontKey, fontFilePath)
            val tfStyle = when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
                textSize = fontSizePx
                typeface = Typeface.create(base, tfStyle)
            }
        }
        paint.textSize = fontSizePx
        paint.color = colorInt
        paint.isUnderlineText = underline
        paint.isStrikeThruText = strikethrough
        return paint
    }

    fun drawFragment(
        canvas: android.graphics.Canvas,
        fragment: PageFragmentResult,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?
    ) {
        for (item in fragment.items) {
            when (item) {
                is DrawItem.Background -> {
                    shapePaint.color = item.colorArgb.toInt()
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    if (item.cornerRadiusPx > 0f) {
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                    } else {
                        canvas.drawRect(tempRect, shapePaint)
                    }
                }
                is DrawItem.Border -> {
                    shapePaint.color = item.colorArgb.toInt()
                    shapePaint.style = Paint.Style.FILL
                    canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                }
                is DrawItem.Decoration -> {
                    shapePaint.color = item.colorArgb.toInt()
                    shapePaint.strokeWidth = item.strokeWidthPx
                    canvas.drawLine(item.rect.left, item.rect.top, item.rect.right, item.rect.top, shapePaint)
                }
                is DrawItem.ImageItem -> {
                    val bmp = images[item.entryPath]
                    if (bmp != null) {
                        val scale = minOf(item.rect.width / bmp.width, item.rect.height / bmp.height)
                        val drawW = bmp.width * scale
                        val drawH = bmp.height * scale
                        val left = item.rect.left + (item.rect.width - drawW) / 2f
                        val top = item.rect.top + (item.rect.height - drawH) / 2f
                        tempRect.set(left, top, left + drawW, top + drawH)
                        canvas.drawBitmap(bmp, null, tempRect, null)
                    }
                }
                is DrawItem.TextItem -> drawTextItem(canvas, item, fontKey, fontFilePath)
            }
        }
    }

    private fun drawTextItem(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        fontKey: String,
        fontFilePath: String?
    ) {
        val text = item.text
        if (text.isEmpty()) return
        val hasSpans = item.spans.isNotEmpty()
        val hasPositions = item.charPositions.size >= text.length
        val isDarkText = isLightColor(item.colorArgb.toInt())

        if (!hasSpans && !hasPositions) {
            val paint = paintFor(
                fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                item.monospace, item.colorArgb.toInt(), item.underline, item.strikethrough
            )
            canvas.drawText(text, item.x, item.baseline, paint)
            return
        }

        // Draw character-by-character using precomputed charPositions so justified spacing
        // and compressed punctuation match layout bounds and hit-testing exactly.
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val end = (i + charCount).coerceAtMost(text.length)

            val active = if (hasSpans) item.spans.filter { i in it.start until it.end } else emptyList()
            val bold = item.bold || active.any(InlineSpan::bold)
            val italic = item.italic || active.any(InlineSpan::italic)
            val mono = item.monospace || active.any(InlineSpan::monospace)
            val isLink = active.any { !it.href.isNullOrBlank() }
            val underline = item.underline || isLink || active.any(InlineSpan::underline)
            val strikethrough = item.strikethrough || active.any(InlineSpan::strikethrough)
            val isSup = active.any(InlineSpan::superscript)
            val isSub = active.any(InlineSpan::subscript)
            val spanColor = active.lastOrNull { it.colorArgb != null }?.colorArgb?.toInt()
                ?: if (isLink) (if (isDarkText) LINK_BLUE_DARK else LINK_BLUE) else item.colorArgb.toInt()

            val sizePx = if (isSup || isSub) item.fontSizePx * 0.72f else item.fontSizePx
            val baseline = when {
                isSup -> item.baseline - item.fontSizePx * 0.34f
                isSub -> item.baseline + item.fontSizePx * 0.16f
                else -> item.baseline
            }
            val x = if (hasPositions) item.charPositions[i] else item.x

            val paint = paintFor(fontKey, fontFilePath, sizePx, bold, italic, mono, spanColor, underline, strikethrough)
            canvas.drawText(text, i, end, x, baseline, paint)
            i = end
        }
    }

    private fun isLightColor(argb: Int): Boolean {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return (0.299 * r + 0.587 * g + 0.114 * b) > 150
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/LibraryAndDetailScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.yuedu.reader.R
import com.yuedu.reader.data.Book
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.SyncStatus
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.BookFilter
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.UiContentState
import com.yuedu.reader.ui.components.BookCoverArtwork
import com.yuedu.reader.ui.components.BookCoverBox
import com.yuedu.reader.ui.components.EmptyOrErrorState
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.err
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.line
import com.yuedu.reader.ui.theme.low
import com.yuedu.reader.ui.theme.ok
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPri
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.out
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun syncIndicatorVisual(status: SyncStatus): Triple<ImageVector, Color, Int> {
    val c = MaterialTheme.colorScheme
    return when (status) {
        SyncStatus.OK -> Triple(Icons.Default.CloudDone, c.ok, R.string.sync_status_synced)
        SyncStatus.SYNCING -> Triple(Icons.Default.Sync, c.pri, R.string.sync_status_syncing)
        SyncStatus.OFFLINE -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_failed)
        SyncStatus.AUTH_EXPIRED -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_login_expired)
        SyncStatus.VERSION_OLD -> Triple(Icons.Default.CloudOff, c.err, R.string.sync_status_version_old)
        SyncStatus.UNSET -> Triple(Icons.Default.CloudOff, c.variant, R.string.sync_status_not_synced)
    }
}

@Composable
fun LibraryScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    isPhone: Boolean,
    isWide: Boolean,
    columns: Int,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val (syncIcon, syncColor, syncLabelRes) = syncIndicatorVisual(uiState.syncStatus)
    val shown = uiState.filteredBooks
    val chips = listOf(
        BookFilter.ALL to R.string.filter_all,
        BookFilter.IN_PROGRESS to R.string.filter_in_progress,
        BookFilter.UNREAD to R.string.filter_unread,
        BookFilter.READ to R.string.filter_read,
        BookFilter.NOT_DOWNLOADED to R.string.filter_not_downloaded
    )
    Box(modifier = modifier.fillMaxSize().background(c.bg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(c.high)
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = c.on)
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.searchQuery.isEmpty()) Text(stringResource(R.string.search_books), color = c.variant, fontSize = 16.sp)
                    BasicTextField(
                        value = uiState.searchQuery,
                        onValueChange = { actions.dispatch(ReaderAction.SearchBooks(it)) },
                        singleLine = true,
                        textStyle = TextStyle(color = c.on, fontSize = 16.sp),
                        cursorBrush = SolidColor(c.pri),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { actions.dispatch(ReaderAction.SearchBooks("")) }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear), tint = c.on)
                    }
                }
                IconButton(onClick = { actions.dispatch(ReaderAction.SelectTab(com.yuedu.reader.data.Screen.SETTINGS)) }) {
                    Icon(syncIcon, contentDescription = stringResource(syncLabelRes), tint = syncColor)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chips.forEach { (filter, labelRes) ->
                    val label = stringResource(labelRes)
                    FilterChip(
                        selected = uiState.filter == filter,
                        onClick = { actions.dispatch(ReaderAction.SetBookFilter(filter, isWide)) },
                        label = { Text(label) },
                        leadingIcon = if (uiState.filter == filter) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.sc,
                            selectedLabelColor = c.onSc,
                            selectedLeadingIconColor = c.onSc,
                            labelColor = c.variant,
                            iconColor = c.variant
                        )
                    )
                }
            }

            when (val library = uiState.library) {
                UiContentState.Loading -> LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(6) {
                        Column(Modifier.padding(4.dp)) {
                            Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp)).background(c.high))
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.fillMaxWidth().height(16.dp).clip(RoundedCornerShape(8.dp)).background(c.high))
                        }
                    }
                }
                is UiContentState.Error -> EmptyOrErrorState(Icons.Default.Warning, stringResource(R.string.library_error_title), library.message, stringResource(R.string.retry), { actions.dispatch(ReaderAction.RetryLibrary) })
                UiContentState.Empty -> EmptyOrErrorState(Icons.AutoMirrored.Filled.LibraryBooks, stringResource(R.string.library_empty_title), stringResource(R.string.library_empty_message), stringResource(R.string.import_books), {
                    actions.dispatch(ReaderAction.RequestImport)
                })
                is UiContentState.Content -> when {
                    shown.isEmpty() && uiState.filter == BookFilter.NOT_DOWNLOADED && uiState.searchQuery.isEmpty() ->
                    EmptyOrErrorState(Icons.Default.Check, stringResource(R.string.library_no_cloud_books), stringResource(R.string.library_all_books_downloaded), stringResource(R.string.view_all), { actions.dispatch(ReaderAction.SetBookFilter(BookFilter.ALL)) })
                    shown.isEmpty() ->
                    EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.library_no_results), stringResource(R.string.library_search_hint), stringResource(R.string.clear_filters), { actions.dispatch(ReaderAction.ClearBookSearch) })
                    else -> LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(shown, key = { it.id }) { book ->
                            val isBusy = uiState.downloadTask?.bookId == book.id
                            BookGridCard(book, isWide && uiState.selectedBookId == book.id, if (isBusy) uiState.downloadTask?.progressPct else null) {
                                actions.dispatch(ReaderAction.OpenBook(book, isWide))
                            }
                        }
                    }
                }
            }
        }

        if (isPhone && uiState.books.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = { actions.dispatch(ReaderAction.RequestImport) },
                shape = RoundedCornerShape(16.dp),
                containerColor = c.sc,
                contentColor = c.onSc,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text(stringResource(R.string.import_books), fontSize = 16.sp, fontWeight = FontWeight.Medium) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            )
        }
    }
}

@Composable
private fun BookGridCard(book: Book, isSelected: Boolean, busyPct: Int?, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = if (isSelected) c.sc else c.bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BookCoverBox(book.id, book.title, alpha = if (book.isDownloaded) 1f else 0.55f, modifier = Modifier.fillMaxWidth().height(160.dp))
            if (busyPct != null) {
                LinearProgressIndicator(
                    progress = { busyPct / 100f },
                    color = c.pri,
                    trackColor = c.sc,
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                )
            }
            Text(book.title, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium, color = c.on, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                when {
                    busyPct != null -> stringResource(R.string.downloading_progress, busyPct)
                    book.isDownloaded -> book.author
                    else -> stringResource(R.string.filter_not_downloaded)
                },
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = c.variant,
                maxLines = 1
            )
        }
    }
}

@Composable
fun BookDetailScreen(uiState: ReaderUiState, actions: ReaderActions, showBack: Boolean, isWideCard: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val book = uiState.currentBook ?: return
    val (syncIcon, syncColor, syncShort) = syncIndicatorVisual(uiState.syncStatus)
    val isDownloading = uiState.downloadTask?.bookId == book.id
    val pct = uiState.downloadTask?.progressPct ?: 0
    val containerModifier = if (isWideCard) {
        modifier.fillMaxHeight().fillMaxWidth().widthIn(min = 280.dp, max = 480.dp).padding(top = 16.dp, end = 16.dp, bottom = 16.dp).clip(RoundedCornerShape(28.dp)).background(c.low)
    } else {
        modifier.fillMaxSize().background(c.bg)
    }

    Column(modifier = containerModifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        ) {
            BookCoverArtwork(book.id, Modifier.matchParentSize(), alpha = 0.55f)
            Column(modifier = Modifier.fillMaxWidth().background(c.bg.copy(alpha = 0.72f))) {
                Row(modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (showBack) {
                        IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = c.on)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier.height(48.dp).clip(RoundedCornerShape(24.dp)).clickable { actions.dispatch(ReaderAction.SelectTab(com.yuedu.reader.data.Screen.SETTINGS)) }.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(syncIcon, null, tint = syncColor, modifier = Modifier.size(20.dp))
                        Text(if (uiState.syncStatus == SyncStatus.OK) stringResource(uiState.syncAtTextRes) else stringResource(syncShort), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = c.variant)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BookCoverBox(book.id, book.title, fontSize = 26.sp, contentPadding = 24.dp, modifier = Modifier.size(160.dp, 240.dp).shadow(6.dp, RoundedCornerShape(8.dp)))
                    Spacer(Modifier.height(12.dp))
                    Text(book.title, fontSize = 28.sp, lineHeight = 36.sp, color = c.on)
                    Text(book.author, fontSize = 14.sp, color = c.variant)
                    Text(stringResource(R.string.book_progress_meta, book.sizeText, book.progressPct), fontSize = 12.sp, color = c.variant)
                    if (isDownloading) {
                        Text(stringResource(R.string.downloading_progress, pct), fontSize = 12.sp, color = c.variant)
                    }
                }
            }
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp, 20.dp)) {
            if (book.description.isNotBlank()) {
                Text(stringResource(R.string.book_description), fontSize = 16.sp, fontWeight = FontWeight.Medium, color = c.on)
                Spacer(Modifier.height(8.dp))
                Text(book.description, fontSize = 14.sp, lineHeight = 22.sp, color = c.variant)
            }
        }

        if (isDownloading) {
            LinearProgressIndicator(progress = { pct / 100f }, color = c.pri, trackColor = c.sc, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(4.dp).clip(RoundedCornerShape(2.dp)))
            Spacer(Modifier.height(8.dp))
        }

        Row(modifier = Modifier.fillMaxWidth().padding(24.dp, 8.dp, 24.dp, 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { actions.dispatch(ReaderAction.SetOverlay(OverlayState.DeleteBookConfirm)) },
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, c.out),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.err),
                modifier = Modifier.height(56.dp)
            ) { Text(stringResource(R.string.delete), fontSize = 16.sp, fontWeight = FontWeight.Medium) }

            when {
                book.isDownloaded -> Button(
                    onClick = { actions.dispatch(ReaderAction.StartReading) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text(stringResource(if (book.progressPct > 0) R.string.continue_reading else R.string.start_reading), fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                isDownloading -> FilledTonalButton(
                    onClick = { actions.dispatch(ReaderAction.CancelDownload) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = c.sc, contentColor = c.onSc),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) { Text(stringResource(R.string.cancel_download), fontSize = 16.sp, fontWeight = FontWeight.Medium) }
                else -> Button(
                    onClick = { actions.dispatch(ReaderAction.StartDownload(book.id)) },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.pri, contentColor = c.onPri),
                    modifier = Modifier.weight(1f).height(56.dp)
                ) {
                    Icon(Icons.Default.Download, null); Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.download), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/ReadingAndNotesScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.Screen
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.ui.ReaderAction
import com.yuedu.reader.ui.ReaderActions
import com.yuedu.reader.ui.ReaderUiState
import com.yuedu.reader.ui.UiContentState
import com.yuedu.reader.ui.components.EmptyOrErrorState
import com.yuedu.reader.ui.reading.ReaderPageView
import com.yuedu.reader.ui.theme.ReaderFontSerif
import com.yuedu.reader.ui.theme.bg
import com.yuedu.reader.ui.theme.high
import com.yuedu.reader.ui.theme.mid
import com.yuedu.reader.ui.theme.on
import com.yuedu.reader.ui.theme.onPc
import com.yuedu.reader.ui.theme.onSc
import com.yuedu.reader.ui.theme.pc
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.sc
import com.yuedu.reader.ui.theme.variant

@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    session: BookSession?,
    isWide: Boolean,
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current

    // Compute effective theme index ONCE and pass it to BOTH background and reader engine!
    val dark = uiState.darkModeIndex == 2
    val effectiveThemeIndex = if (dark && uiState.readerThemeIndex == 0) 3 else uiState.readerThemeIndex
    val rt = uiState.readerThemes.getOrElse(effectiveThemeIndex) { uiState.readerThemes.first() }

    LaunchedEffect(effectiveThemeIndex) {
        actions.dispatch(ReaderAction.SyncEffectiveTheme(effectiveThemeIndex))
    }

    val view = LocalView.current
    DisposableEffect(view, uiState.switches.keepScreenOn) {
        val prev = view.keepScreenOn
        view.keepScreenOn = uiState.switches.keepScreenOn
        onDispose { view.keepScreenOn = prev }
    }

    Box(modifier.fillMaxSize().background(rt.bg)) {
        CompositionLocalProvider(LocalContentColor provides rt.fg) {
            if (session != null) {
                // Menu floats OVER content — do NOT alter padding when controlsVisible toggles!
                ReaderPageView(
                    session = session,
                    isWide = isWide,
                    modifier = Modifier.fillMaxSize(),
                    onCenterTap = { actions.dispatch(ReaderAction.ToggleReaderControls) }
                )
            } else {
                Text(stringResource(R.string.reader_unavailable), modifier = Modifier.align(Alignment.Center))
            }
        }

        if (!uiState.controlsVisible && session != null) {
            Text(
                text = "${uiState.currentBook?.title.orEmpty()} · ${uiState.currentChapterTitle}",
                fontSize = 12.sp,
                color = rt.fg.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(start = 28.dp, end = 28.dp, top = 12.dp)
            )
        }

        if (uiState.controlsVisible && uiState.selectedSentence == null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.mid)
                    .padding(top = 32.dp, start = 4.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { actions.dispatch(ReaderAction.ExitReading) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
                }
                Column(Modifier.weight(1f)) {
                    Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(uiState.currentChapterTitle, fontSize = 12.sp, color = c.variant)
                }
            }
            Row(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .height(64.dp)
                        .shadow(4.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(c.pc)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { actions.dispatch(ReaderAction.SetOverlay(OverlayState.ReadSettings)) }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.Default.TextFields, stringResource(R.string.reader_settings), tint = c.onPc)
                    }
                    IconButton(onClick = { actions.dispatch(ReaderAction.OpenContents) }, modifier = Modifier.size(64.dp)) {
                        Icon(Icons.AutoMirrored.Filled.FormatListBulleted, stringResource(R.string.table_of_contents), tint = c.onPc)
                    }
                }
            }
        }

        if (uiState.selectedSentence != null && uiState.overlay == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                DropdownMenu(expanded = true, onDismissRequest = { actions.dispatch(ReaderAction.ClearSentenceSelection) }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.copy)) },
                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                        onClick = {
                            uiState.selectedSentence?.let { clipboard.setText(AnnotatedString(it)) }
                            actions.dispatch(ReaderAction.CopySelection)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.nav_notes)) },
                        leadingIcon = { Icon(Icons.Default.BookmarkAdd, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.AddSelectionToNotes) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.share)) },
                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.ShareSelection) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.translate)) },
                        leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                        onClick = { actions.dispatch(ReaderAction.TranslateSelection) }
                    )
                }
            }
        }
    }
}

@Composable
fun ContentsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on)
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(12.dp, 8.dp)
        ) {
            itemsIndexed(uiState.tocItems) { idx, item ->
                // Match by real spine chapterIndex (and fragment when present), NOT list index
                val active = item.index == uiState.chapterIndex &&
                    (uiState.currentTocFragment.isBlank() || item.fragment == uiState.currentTocFragment)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (active) c.sc else c.bg)
                        .clickable { actions.dispatch(ReaderAction.SelectTocItem(idx)) }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.title,
                        fontSize = 16.sp,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = if (active) c.onSc else c.on
                    )
                }
            }
        }
    }
}

@Composable
fun NotesScreen(uiState: ReaderUiState, actions: ReaderActions, isWide: Boolean, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val hasAny = uiState.hasAnyNotes

    Column(modifier.fillMaxSize().background(c.bg)) {
        if (uiState.noteSearchOpen) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp, 8.dp).height(56.dp).clip(RoundedCornerShape(28.dp)).background(c.high).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { actions.dispatch(ReaderAction.CloseNoteSearch) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.close_search), tint = c.on) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (uiState.noteQuery.isEmpty()) Text(stringResource(R.string.search_notes), color = c.variant, fontSize = 16.sp)
                    BasicTextField(uiState.noteQuery, { actions.dispatch(ReaderAction.SearchNotes(it)) }, singleLine = true, textStyle = TextStyle(color = c.on, fontSize = 16.sp), cursorBrush = SolidColor(c.pri), modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(64.dp).padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.nav_notes), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
            IconButton(onClick = { actions.dispatch(ReaderAction.OpenNoteSearch) }) { Icon(Icons.Default.Search, stringResource(R.string.search_notes), tint = c.on) }
        }
        when (val noteState = uiState.notesContent) {
            UiContentState.Loading -> Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.CircularProgressIndicator()
            }
            is UiContentState.Error -> EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.notes_unavailable), noteState.message, stringResource(R.string.retry), { actions.dispatch(ReaderAction.RetryNotes) })
            UiContentState.Empty -> if (!hasAny) {
                EmptyOrErrorState(Icons.AutoMirrored.Filled.Notes, stringResource(R.string.notes_empty_title), stringResource(R.string.notes_empty_message), stringResource(R.string.go_reading), { actions.dispatch(ReaderAction.SelectTab(Screen.LIBRARY)) })
            } else {
                EmptyOrErrorState(Icons.Default.Search, stringResource(R.string.notes_no_matches), stringResource(R.string.notes_search_hint), stringResource(R.string.clear_search), { actions.dispatch(ReaderAction.SearchNotes("")) })
            }
            is UiContentState.Content -> LazyVerticalGrid(
                columns = GridCells.Fixed(if (isWide) 2 else 1),
                contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(noteState.value, key = { it.id }) { note ->
                    val bookTitle = uiState.bookTitles[note.bookId].orEmpty()
                    Card(
                        onClick = { actions.dispatch(ReaderAction.OpenNoteActions(note.id)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = c.mid),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth()) {
                                Box(Modifier.width(4.dp).height(48.dp).background(c.pri))
                                Spacer(Modifier.width(12.dp))
                                Text(note.quoteText, fontFamily = ReaderFontSerif, fontSize = 17.sp, lineHeight = 28.sp, color = c.on)
                            }
                            if (note.noteText.isNotBlank()) { Spacer(Modifier.height(12.dp)); Text(note.noteText, fontSize = 14.sp, lineHeight = 20.sp, color = c.variant) }
                            Spacer(Modifier.height(12.dp))
                            Text("《$bookTitle》 · ${note.time}", fontSize = 12.sp, color = c.variant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEditScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) { Icon(Icons.Default.Close, stringResource(R.string.close), tint = c.on) }
            Text(stringResource(R.string.edit_thought), fontSize = 22.sp, color = c.on, modifier = Modifier.weight(1f))
            TextButton(onClick = { actions.dispatch(ReaderAction.SaveEditedNote) }) { Text(stringResource(R.string.save), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.pri) }
        }
        Column(modifier = Modifier.fillMaxSize().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).padding(24.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedTextField(uiState.editQuote, { actions.dispatch(ReaderAction.SetEditedQuote(it)) }, label = { Text(stringResource(R.string.original_quote)) }, minLines = 6, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(uiState.editNote, { actions.dispatch(ReaderAction.SetEditedNote(it)) }, label = { Text(stringResource(R.string.thought_optional)) }, minLines = 4, modifier = Modifier.fillMaxWidth())
        }
    }
}
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/screens/SettingsAndSyncScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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

    Column(modifier.fillMaxSize().background(c.bg)) {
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

@Composable
fun WebDavFormScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme; val f = uiState.webDavForm
    Column(modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(stringResource(R.string.webdav_sync), fontSize = 22.sp, color = c.on)
        }
        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 640.dp).align(Alignment.CenterHorizontally).padding(24.dp, 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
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

@Composable
fun FontsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val builtIn = listOf(
        Triple(stringResource(R.string.font_source_han_serif), ReaderFontSerif, false),
        Triple(stringResource(R.string.font_source_han_sans), ReaderFontSans, false)
    )
    Box(modifier.fillMaxSize().background(c.bg)) {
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
```

### `yuedu_reader/app/src/main/java/com/yuedu/reader/ui/theme/Theme.kt`

```kotlin
package com.yuedu.reader.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF0842A0),
    secondary = Color(0xFF004A77),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC2E7FF),
    onSecondaryContainer = Color(0xFF004A77),
    tertiary = Color(0xFF146C2E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE4EFE8),
    onTertiaryContainer = Color(0xFF173B22),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1F1F1F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1F1F),
    surfaceVariant = Color(0xFFE9EEF6),
    onSurfaceVariant = Color(0xFF444746),
    surfaceContainerLow = Color(0xFFF8FAFD),
    surfaceContainer = Color(0xFFF0F4F9),
    surfaceContainerHigh = Color(0xFFE9EEF6),
    outline = Color(0xFF747775),
    outlineVariant = Color(0xFFC4C7C5),
    error = Color(0xFFB3261E),
    inverseSurface = Color(0xFF303030),
    inverseOnSurface = Color(0xFFF2F2F2),
    inversePrimary = Color(0xFFA8C7FA)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFFC2E7FF),
    onSecondary = Color(0xFF004A77),
    secondaryContainer = Color(0xFF004A77),
    onSecondaryContainer = Color(0xFFC2E7FF),
    tertiary = Color(0xFF6DD58C),
    onTertiary = Color(0xFF003919),
    tertiaryContainer = Color(0xFF1B2A22),
    onTertiaryContainer = Color(0xFFC2E7CA),
    background = Color(0xFF131314),
    onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF131314),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF282A2C),
    onSurfaceVariant = Color(0xFFC4C7C5),
    surfaceContainerLow = Color(0xFF1B1B1B),
    surfaceContainer = Color(0xFF1E1F20),
    surfaceContainerHigh = Color(0xFF282A2C),
    outline = Color(0xFF8E918F),
    outlineVariant = Color(0xFF444746),
    error = Color(0xFFF2B8B5),
    inverseSurface = Color(0xFFE3E3E3),
    inverseOnSurface = Color(0xFF303030),
    inversePrimary = Color(0xFF0B57D0)
)

val YueduTypography = Typography(
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Normal),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium)
)

val YueduShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

val ColorScheme.bg: Color get() = background
val ColorScheme.on: Color get() = onSurface
val ColorScheme.variant: Color get() = onSurfaceVariant
val ColorScheme.out: Color get() = outline
val ColorScheme.line: Color get() = outlineVariant
val ColorScheme.low: Color get() = surfaceContainerLow
val ColorScheme.mid: Color get() = surfaceContainer
val ColorScheme.high: Color get() = surfaceContainerHigh
val ColorScheme.pri: Color get() = primary
val ColorScheme.onPri: Color get() = onPrimary
val ColorScheme.pc: Color get() = primaryContainer
val ColorScheme.onPc: Color get() = onPrimaryContainer
val ColorScheme.sc: Color get() = secondaryContainer
val ColorScheme.onSc: Color get() = onSecondaryContainer
val ColorScheme.err: Color get() = error
val ColorScheme.ok: Color get() = tertiary
val ColorScheme.tint: Color get() = tertiaryContainer
val ColorScheme.inv: Color get() = inverseSurface
val ColorScheme.onInv: Color get() = inverseOnSurface
val ColorScheme.invPri: Color get() = inversePrimary

@Composable
fun YueduTheme(
    darkModeSetting: Int = 0,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (darkModeSetting) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val context = LocalContext.current
    val colorScheme = if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        if (isDark) DarkColorScheme else LightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = YueduTypography,
        shapes = YueduShapes,
        content = content
    )
}

val ReaderFontSerif: FontFamily = FontFamily.Serif
val ReaderFontSans: FontFamily = FontFamily.SansSerif
val ReaderFontCursive: FontFamily = FontFamily.Serif
```

### `yuedu_reader/app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">阅度阅读</string>
    <string name="nav_library">书库</string>
    <string name="nav_notes">摘录</string>
    <string name="nav_settings">设置</string>
    <string name="import_books">导入图书</string>
    <string name="filter_all">全部</string>
    <string name="filter_in_progress">在读</string>
    <string name="filter_unread">未读</string>
    <string name="filter_read">已读</string>
    <string name="filter_not_downloaded">未下载</string>
    <string name="theme_light">浅色</string>
    <string name="theme_warm">暖色</string>
    <string name="theme_eye_care">护眼</string>
    <string name="theme_dark">深色</string>
    <string name="translate_unset">未设置</string>
    <string name="translate_google">Google 翻译</string>
    <string name="translate_device">系统翻译 / 共享</string>
    <string name="dark_mode_system">跟随系统</string>
    <string name="setting_dark_mode">深色模式</string>
    <string name="setting_translate_tool">翻译工具</string>
    <string name="empty_value"></string>
    <string name="snackbar_copied">已复制</string>
    <string name="snackbar_translation_requested">已打开翻译</string>
    <string name="snackbar_translation_unavailable">未找到可用的翻译应用</string>
    <string name="snackbar_share_unavailable">未找到可用的分享应用</string>
    <string name="snackbar_no_network">当前没有网络</string>
    <string name="snackbar_wifi_required">当前非 WLAN 网络，已按设置跳过同步</string>
    <string name="snackbar_font_deleted">字体已删除</string>
    <string name="snackbar_font_already_imported">无法导入：该字体已存在</string>
    <string name="snackbar_font_imported">字体已导入：%1$s</string>
    <string name="snackbar_font_import_failed">无法导入字体：文件无效或超过 50 MB</string>
    <string name="snackbar_download_no_network">无法下载：当前没有网络</string>
    <string name="snackbar_enable_sync_first">请先开启同步</string>
    <string name="snackbar_book_downloaded">《%1$s》已下载</string>
    <string name="snackbar_download_failed">下载失败：%1$s</string>
    <string name="snackbar_download_cancelled">已取消下载</string>
    <string name="snackbar_book_deleted">已删除《%1$s》</string>
    <string name="snackbar_thought_saved">已保存到摘录</string>
    <string name="snackbar_quote_required">原文摘录不能为空</string>
    <string name="snackbar_saved">已保存</string>
    <string name="snackbar_thought_deleted">摘录已删除</string>
    <string name="snackbar_sync_enabled">WebDAV 同步已开启</string>
    <string name="snackbar_book_imported">EPUB 已导入书库</string>
    <string name="snackbar_import_failed">EPUB 导入失败</string>
    <string name="snackbar_no_epub_selected">未选择有效的 EPUB 文件</string>
    <string name="snackbar_please_import_epub">请先导入并打开真实 EPUB</string>
    <string name="snackbar_state_corrupted">检测到本地状态文件损坏，已备份并暂停写入以防覆盖数据</string>
    <string name="snackbar_state_version_newer">本地数据版本高于当前应用，已切换为只读模式，请升级应用</string>
    <string name="snackbar_translate_tool_updated">翻译工具已更新</string>
    <string name="snackbar_conflict_suffix">（冲突副本）</string>
    <string name="sync_status_synced">已同步</string>
    <string name="sync_status_syncing">同步中</string>
    <string name="sync_status_failed">同步失败</string>
    <string name="sync_status_login_expired">认证失败</string>
    <string name="sync_status_version_old">版本过旧</string>
    <string name="sync_status_not_synced">未同步</string>
    <string name="sync_status_success">同步成功 · %1$s</string>
    <string name="sync_error_offline">同步失败：无网络，联网后可重试</string>
    <string name="sync_error_webdav_auth">同步失败：账号或应用密码错误</string>
    <string name="sync_error_version_old">其它设备版本较新，已停止写入，请先升级应用</string>
    <string name="sync_not_enabled">未开启同步</string>
    <string name="sync_action_change_password">修改密码</string>
    <string name="sync_action_check_updates">检查更新</string>
    <string name="retry">重试</string>
    <string name="search_books">搜索图书</string>
    <string name="clear">清除</string>
    <string name="library_error_title">书库打不开</string>
    <string name="library_empty_title">书库还是空的</string>
    <string name="library_empty_message">导入 EPUB 文件开始阅读。</string>
    <string name="library_no_cloud_books">没有未下载的图书</string>
    <string name="library_all_books_downloaded">云端的书都已经在本机了。</string>
    <string name="library_no_results">没有找到图书</string>
    <string name="library_search_hint">换个书名或作者试试。</string>
    <string name="view_all">查看全部</string>
    <string name="clear_filters">清除条件</string>
    <string name="provider_webdav">WebDAV</string>
    <string name="back">返回</string>
    <string name="back_to_reading">返回阅读</string>
    <string name="sync_now">立即同步</string>
    <string name="logout_sync">退出同步</string>
    <string name="sync_share_devices">在多台设备间共用进度和摘录</string>
    <string name="sync_setup">设置同步</string>
    <string name="settings_sync">同步</string>
    <string name="setting_auto_sync">自动同步</string>
    <string name="setting_auto_sync_description">进度、摘录在各设备间自动合并</string>
    <string name="setting_auto_download">自动下载图书</string>
    <string name="setting_auto_download_description">其它设备添加的书自动下载到本机</string>
    <string name="setting_wifi_only">仅通过 WLAN 传输图书与同步</string>
    <string name="setting_save_mobile_data">节省移动数据</string>
    <string name="settings_appearance">外观</string>
    <string name="settings_reading">阅读</string>
    <string name="setting_long_press_select">长按选取文字</string>
    <string name="setting_long_press_select_description">关闭后阅读时不弹出选取菜单</string>
    <string name="setting_volume_page">音量键翻页</string>
    <string name="setting_volume_page_description">用音量键前后翻页</string>
    <string name="setting_keep_screen_on">保持屏幕常亮</string>
    <string name="setting_keep_screen_on_description">仅在阅读时生效</string>
    <string name="settings_translation">翻译</string>
    <string name="settings_fonts">字体</string>
    <string name="font_management_import">字体管理与导入</string>
    <string name="font_imported_count">已导入 %1$d 个字体</string>
    <string name="font_not_imported">未导入字体</string>
    <string name="webdav_sync">WebDAV 同步</string>
    <string name="sync_webdav_description">使用支持 WebDAV 的网盘（如坚果云、Nextcloud）保存书籍文件、进度和摘录。</string>
    <string name="server_address">服务器地址（https://）</string>
    <string name="account">账号</string>
    <string name="app_password">应用密码</string>
    <string name="sync_testing">正在测试…</string>
    <string name="test_and_save">测试并保存</string>
    <string name="font_source_han_serif">思源宋体 · 内置</string>
    <string name="font_source_han_sans">思源黑体 · 内置</string>
    <string name="font_management">字体管理</string>
    <string name="font_preview_text">冬日之窗，半卷旧书</string>
    <string name="delete_font">删除字体</string>
    <string name="font_import_help">支持导入 TTF、OTF 字体文件，单个不超过 50 MB。</string>
    <string name="import_font">导入字体</string>
    <string name="reader_settings">阅读设置</string>
    <string name="reader_unavailable">阅读会话不可用</string>
    <string name="reader_theme_sample">文</string>
    <string name="reader_font_size">字号 %1$d</string>
    <string name="reader_line_height">行距 %1$.1f</string>
    <string name="reader_horizontal_pages">水平翻页</string>
    <string name="reader_vertical_scroll">竖直滚动</string>
    <string name="thought_optional">补充说明（可不填）</string>
    <string name="write_thought">写下补充说明</string>
    <string name="cancel">取消</string>
    <string name="save">保存</string>
    <string name="edit_again">重新编辑</string>
    <string name="delete">删除</string>
    <string name="share_quote">分享摘录</string>
    <string name="copy_to_clipboard">复制到剪贴板</string>
    <string name="download">下载</string>
    <string name="import_count">导入（%1$d）</string>
    <string name="import_action">导入</string>
    <string name="system_file_picker_multi">已选择文件 · 可多选</string>
    <string name="importing">正在导入…</string>
    <string name="import_complete">导入完成</string>
    <string name="got_it">知道了</string>
    <string name="delete_book_title">删除这本书？</string>
    <string name="delete_book_message">这本书和它的摘录会从本机删除，并在同步时清理云端。</string>
    <string name="discard_thought_title">放弃这条摘录？</string>
    <string name="discard_thought_message">已输入的内容不会保存。</string>
    <string name="discard_edit_title">放弃修改？</string>
    <string name="discard_edit_message">未保存的修改会丢失。</string>
    <string name="logout_sync_title">退出同步？</string>
    <string name="exit">退出</string>
    <string name="logout_sync_message">本机的图书和摘录会保留。</string>
    <string name="discard">放弃</string>
    <string name="continue_editing">继续编辑</string>
    <string name="translate_tool_unset_title">还没有设置翻译工具</string>
    <string name="go_to_settings">去设置</string>
    <string name="translate_tool_unset_message">请在“设置 › 翻译 › 翻译工具”中选择。设置后点“翻译”会直接使用它。</string>
    <string name="clear_search">清除搜索</string>
    <string name="close">关闭</string>
    <string name="close_search">关闭搜索</string>
    <string name="edit_thought">编辑摘录</string>
    <string name="go_reading">去阅读</string>
    <string name="notes_empty_message">阅读时长按文字，点“摘录”即可收藏。</string>
    <string name="notes_empty_title">还没有摘录</string>
    <string name="notes_no_matches">没有匹配的摘录</string>
    <string name="notes_search_hint">试试其它关键词。</string>
    <string name="notes_unavailable">摘录暂不可用</string>
    <string name="original_quote">原文摘录</string>
    <string name="search_notes">搜索摘录</string>
    <string name="table_of_contents">目录</string>
    <string name="copy">复制</string>
    <string name="share">分享</string>
    <string name="translate">翻译</string>
    <string name="open_app_store">请前往应用发布页检查更新</string>
    <string name="downloading_progress">正在下载 %1$d%%</string>
    <string name="downloaded_to_device">已下载到本机</string>
    <string name="not_downloaded_cloud">未下载 · 在云端</string>
    <string name="book_description">内容简介</string>
    <string name="continue_reading">继续阅读</string>
    <string name="start_reading">开始阅读</string>
    <string name="cancel_download">取消下载</string>
    <string name="undo">撤销</string>
    <string name="view">查看</string>
    <string name="just_now">刚刚</string>
    <string name="error_https_required">仅支持 https:// 开头的地址</string>
    <string name="error_credentials_required">请填写账号和应用密码</string>
    <string name="error_credentials_invalid">账号或应用密码错误</string>
    <string name="sync_connection_failed">连接失败</string>
    <string name="book_progress_meta">EPUB · %1$s · 已读 %2$d%%</string>
    <string name="import_success_reason">导入成功</string>
    <string name="import_drm_reason">受 DRM 保护</string>
    <string name="import_unknown_author">未知作者</string>
    <string name="import_local_desc">本地 EPUB 图书</string>
    <string name="import_untitled">未命名图书</string>
    <string name="sync_conflict_note_tag">【冲突保留】</string>
</resources>
```

### `yuedu_reader/app/src/main/res/values/themes.xml`

```xml
<resources>
    <style name="Theme.YueduReader" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

### `yuedu_reader/app/src/main/res/xml/backup_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="file" path="books/" />
    <exclude domain="file" path="fonts/" />
    <exclude domain="sharedpref" path="yuedu_credentials.xml" />
</full-backup-content>
```

### `yuedu_reader/app/src/main/res/xml/data_extraction_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="file" path="books/" />
        <exclude domain="file" path="fonts/" />
        <exclude domain="sharedpref" path="yuedu_credentials.xml" />
    </cloud-backup>
    <device-transfer>
        <exclude domain="file" path="books/" />
        <exclude domain="file" path="fonts/" />
        <exclude domain="sharedpref" path="yuedu_credentials.xml" />
    </device-transfer>
</data-extraction-rules>
```

### `yuedu_reader/app/src/test/java/com/yuedu/reader/engine/RealReaderEngineTest.kt`

```kotlin
package com.yuedu.reader.engine

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RealReaderEngineTest {
    @Test
    fun opensSpineTextAndSentencesFromARealEpub() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val success = result as OpenResult.Success
            val session = success.session
            assertEquals("测试书", success.metadata?.title)
            assertEquals(listOf("第一章", "第二章"), session.toc.map { it.title })
            assertEquals("第一章", session.position.value.chapterTitle)

            val sentences = session.sentences(Locator("chapter-0", 4, 0f)).toList()
            assertTrue(sentences.any { it.text == "丙。" })

            session.goTo(Locator("chapter-1", 0, 0f))
            assertEquals("chapter-1", session.position.value.locator.chapterId)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun parseMetadataOnlyReadsTitleWithoutParsingChapters() {
        val file = createEpub()
        try {
            val result = EpubPackageParser.parseMetadataOnly(file)
            assertTrue(result is EpubPackageParser.ParseResult.Success)
            val data = (result as EpubPackageParser.ParseResult.Success).book
            assertEquals("测试书", data.metadata.title)
            assertTrue(data.chapters.isEmpty())
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesXhtmlWithDoctypeAndNbspWithoutLosingImagesOrStyles() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.1//EN" "http://www.w3.org/TR/xhtml11/DTD/xhtml11.dtd">
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p id="sec1">甲&nbsp;<b>粗体</b>&mdash;<i>斜体</i>。</p><p id="sec2">第二段正文。</p></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first { "sec1" in it.anchorIds }
            assertTrue(para.spans.any { it.bold })
            assertTrue(para.spans.any { it.italic })
            assertTrue(para.text.contains("粗体"))
            assertTrue(para.text.contains("—"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun codePointHelpersHandleEmojiAndSurrogatePairs() {
        val text = "甲😀乙𠀀丙"
        assertEquals(5, ChineseTextLayout.utf16ToCodePointIndex(text, text.length))
        val afterEmoji = ChineseTextLayout.codePointToUtf16Index(text, 2)
        assertEquals('乙', text[afterEmoji])
        val afterExtB = ChineseTextLayout.codePointToUtf16Index(text, 4)
        assertEquals('丙', text[afterExtB])
    }

    @Test
    fun rejectsDrmProtectedEpub() = runBlocking {
        val encXml = """<encryption><EncryptedData>
<EncryptionMethod Algorithm="http://www.w3.org/2001/04/xmlenc#aes128-cbc"/>
<CipherData><CipherReference URI="OEBPS/chapter1.xhtml"/></CipherData>
</EncryptedData></encryption>"""
        val file = createEpub(mapOf("META-INF/encryption.xml" to encXml))
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.DrmProtected)
        } finally {
            file.delete()
        }
    }

    @Test
    fun allowsFontObfuscationWithoutFalseDrmRejection() = runBlocking {
        val encXml = """<encryption><EncryptedData>
<EncryptionMethod Algorithm="http://www.idpf.org/2008/embedding"/>
<CipherData><CipherReference URI="OEBPS/fonts/book.ttf"/></CipherData>
</EncryptedData></encryption>"""
        val file = createEpub(mapOf("META-INF/encryption.xml" to encXml))
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            (result as OpenResult.Success).session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun locatorJsonSerializationRoundTripsWithFragment() {
        val original = Locator(
            chapterId = "chapter-3",
            charOffset = 128,
            progression = 0.42f,
            snippet = "冬日之窗，半卷旧书。",
            href = "Text/ch04.xhtml",
            before = "屋外的雪下得很轻，",
            after = "冬日之窗，半卷旧书。",
            fragment = "sec2"
        )
        val json = original.serialize()
        assertTrue(json.trim().startsWith("{"))
        val restored = Locator.deserialize(json)
        assertNotNull(restored)
        assertEquals(original.formatVersion, restored!!.formatVersion)
        assertEquals(original.chapterId, restored.chapterId)
        assertEquals(original.href, restored.href)
        assertEquals(original.charOffset, restored.charOffset)
        assertEquals(original.fragment, restored.fragment)
        assertEquals(original.progression, restored.progression, 0.0001f)
    }

    @Test
    fun layoutPreservesInlineSpansAndClreqKinsoku() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val blocks = listOf(
            EpubBlock.Paragraph(
                id = "p1",
                text = "这是一段用来验证避头避尾规则的中文正文，包含「引号」、句号。以及逗号，确保标点不会出现在错误行首或行尾。",
                spans = listOf(InlineSpan(start = 2, end = 6, bold = true)),
                charOffset = 0
            )
        )
        val space = ConstraintSpace(
            widthPx = 160f,
            heightPx = 600f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.6f,
            themeFgArgb = 0xFF1A1A1AL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val result = engine.layout(0, blocks, space)
        val textItems = result.items.filterIsInstance<DrawItem.TextItem>()
        assertTrue(textItems.size >= 2)
        assertTrue(textItems.first().spans.any { it.bold })
        val forbiddenStart = setOf('，', '。', '、', '」', '』', '）', '》', '！', '？', '：', '；')
        val forbiddenEnd = setOf('「', '『', '（', '《', '【')
        for (item in textItems.drop(1)) {
            assertTrue("Line starts with forbidden punctuation: ${item.text}", item.text.first() !in forbiddenStart)
        }
        for (item in textItems.dropLast(1)) {
            assertTrue("Line ends with forbidden punctuation: ${item.text}", item.text.last() !in forbiddenEnd)
        }
    }

    private fun createEpub(
        extraEntries: Map<String, String> = emptyMap(),
        chapter1Override: String? = null
    ): File {
        val file = Files.createTempFile("real-engine", ".epub").toFile()
        ZipOutputStream(file.outputStream()).use { zip ->
            fun put(name: String, content: String) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            put("mimetype", "application/epub+zip")
            put(
                "META-INF/container.xml",
                """<?xml version="1.0"?>
<container><rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles></container>"""
            )
            put(
                "OEBPS/content.opf",
                """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">测试书</dc:title></metadata>
<manifest>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml" properties="nav"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
            )
            put(
                "OEBPS/chapter1.xhtml",
                chapter1Override ?: """<?xml version="1.0" encoding="utf-8"?><html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p>甲😀。乙!丙。</p></body></html>"""
            )
            put(
                "OEBPS/chapter2.xhtml",
                """<?xml version="1.0" encoding="utf-8"?><html xmlns="http://www.w3.org/1999/xhtml"><head><title>第二章</title></head>
<body><h1>第二章</h1><p>第二章正文。</p></body></html>"""
            )
            extraEntries.forEach(::put)
        }
        return file
    }
}
```

### `yuedu_reader/app/src/test/java/com/yuedu/reader/engine/SyncMergeAndStoreTest.kt`

```kotlin
package com.yuedu.reader.engine

import com.yuedu.reader.data.Book
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.LocalStore
import com.yuedu.reader.data.PersistedAppState
import com.yuedu.reader.data.PersistedBookRecord
import com.yuedu.reader.data.StoreLoadResult
import com.yuedu.reader.data.ThoughtNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncMergeAndStoreTest {

    @Test
    fun corruptStateJsonReturnsCorruptResult() {
        val result = LocalStore.parseStateJson("{invalid-json")
        assertTrue(result is StoreLoadResult.Corrupt)
    }

    @Test
    fun newerSchemaVersionReturnsVersionTooNew() {
        val result = LocalStore.parseStateJson("""{"schemaVersion": 99}""")
        assertTrue(result is StoreLoadResult.VersionTooNew)
    }

    @Test
    fun stateRoundTripPreservesCloudOnlyBooksAndTombstones() {
        val cloudBook = Book(
            id = "sha-cloud-1",
            title = "云端书",
            author = "作者",
            status = BookReadingStatus.UNREAD,
            progressPct = 12,
            sizeText = "2.1 MB",
            description = "未下载到本机",
            isDownloaded = false,
            sha256 = "sha-cloud-1",
            updatedAt = 1000L
        )
        val note = ThoughtNote(
            id = "550e8400-e29b-41d4-a716-446655440000",
            bookId = "sha-cloud-1",
            time = "2026-12-30",
            quoteText = "一句摘录",
            noteText = "一条笔记",
            updatedAt = 2000L
        )
        val original = PersistedAppState(
            books = listOf(PersistedBookRecord(cloudBook, filePath = null, sha256 = "sha-cloud-1", updatedAt = 1000L)),
            notes = listOf(note),
            deletedNoteIds = setOf("del-note-1"),
            deletedBookHashes = setOf("del-book-1"),
            webDavEtag = "\"etag-123\""
        )
        val json = LocalStore.serializeStateJson(original)
        val restored = LocalStore.parseStateJson(json)
        assertTrue(restored is StoreLoadResult.Success)
        val state = (restored as StoreLoadResult.Success).state
        assertEquals(1, state.books.size)
        assertNull(state.books.first().filePath)
        assertEquals(setOf("del-note-1"), state.deletedNoteIds)
        assertEquals(setOf("del-book-1"), state.deletedBookHashes)
        assertEquals("\"etag-123\"", state.webDavEtag)
        assertEquals(note.id, state.notes.first().id)
        assertEquals(note.updatedAt, state.notes.first().updatedAt)
    }

    @Test
    fun mergeSnapshotsDeletionTombstonesAlwaysWin() {
        val local = SyncSnapshot(
            books = emptyList(),
            notes = emptyList(),
            deletedNoteIds = setOf("n-del"),
            deletedBookHashes = setOf("sha-del")
        )
        val remote = SyncSnapshot(
            books = listOf(
                SyncBookItem("sha-del", "sha-del", "已删书", "", "", "", "sha-del.epub", 50, BookReadingStatus.IN_PROGRESS, null, 9999L)
            ),
            notes = listOf(
                ThoughtNote("n-del", "sha-del", "t", "quote", "note", 9999L)
            )
        )
        val merged = SyncMergeEngine.mergeSnapshots(local, remote)
        assertTrue(merged.books.isEmpty())
        assertTrue(merged.notes.isEmpty())
    }

    @Test
    fun mergeSnapshotsPreservesBothCopiesOnConcurrentNoteEdits() {
        val localNote = ThoughtNote("uuid-1", "sha-1", "t1", "原文", "设备A的笔记", updatedAt = 200L)
        val remoteNote = ThoughtNote("uuid-1", "sha-1", "t1", "原文", "设备B的笔记", updatedAt = 300L)
        val merged = SyncMergeEngine.mergeSnapshots(
            local = SyncSnapshot(notes = listOf(localNote)),
            remote = SyncSnapshot(notes = listOf(remoteNote)),
            conflictTag = "【冲突保留】"
        )
        assertEquals(2, merged.notes.size)
        assertTrue(merged.notes.any { it.noteText == "设备B的笔记" })
        assertTrue(merged.notes.any { it.noteText.contains("设备A的笔记") && it.noteText.contains("【冲突保留】") })
    }

    @Test
    fun mergeSnapshotsKeepsNewerBookProgress() {
        val older = SyncBookItem("sha-1", "sha-1", "书", "", "", "", "sha-1.epub", 15, BookReadingStatus.IN_PROGRESS, null, 100L)
        val newer = SyncBookItem("sha-1", "sha-1", "书", "", "", "", "sha-1.epub", 60, BookReadingStatus.IN_PROGRESS, null, 500L)
        val merged = SyncMergeEngine.mergeSnapshots(
            local = SyncSnapshot(books = listOf(newer)),
            remote = SyncSnapshot(books = listOf(older))
        )
        assertEquals(1, merged.books.size)
        assertEquals(60, merged.books.first().progressPct)
    }
}
```

### `yuedu_reader/build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
```

### `yuedu_reader/gradle/libs.versions.toml`

```toml
[versions]
agp = "9.5.3"
kotlin = "2.4.21"
gradle = "9.9.4"
ksp = "2.3.16"
compileSdk = "36"
minSdk = "26"
targetSdk = "36"
compose-bom = "2025.12.00"
material3 = "1.4.0"
material3-adaptive = "1.2.0"
navigation3 = "1.2.2"
activity = "1.13.1"
lifecycle = "2.10.0"
core-ktx = "1.18.0"
hilt = "2.61"
androidx-hilt = "1.4.0"
room = "3.0.3"
sqlite = "2.7.1"
datastore = "1.3.0"
work = "2.12.0"
media3 = "1.11.2"
coroutines = "1.11.0"
serialization = "1.13.0"
okhttp = "5.5.1"
coil = "3.6.3"
msal = "8.7.1"
junit = "4.13.2"
org-json = "20261213"

[libraries]
androidx-core-ktx = { module = "androidx.core:core-ktx", version.ref = "core-ktx" }
androidx-activity-compose = { module = "androidx.activity:activity-compose", version.ref = "activity" }
androidx-lifecycle-runtime-ktx = { module = "androidx.lifecycle:lifecycle-runtime-ktx", version.ref = "lifecycle" }
androidx-lifecycle-runtime-compose = { module = "androidx.lifecycle:lifecycle-runtime-compose", version.ref = "lifecycle" }
androidx-lifecycle-viewmodel-compose = { module = "androidx.lifecycle:lifecycle-viewmodel-compose", version.ref = "lifecycle" }
androidx-compose-bom = { module = "androidx.compose:compose-bom", version.ref = "compose-bom" }
androidx-compose-ui = { module = "androidx.compose.ui:ui" }
androidx-compose-ui-graphics = { module = "androidx.compose.ui:ui-graphics" }
androidx-compose-ui-tooling-preview = { module = "androidx.compose.ui:ui-tooling-preview" }
androidx-compose-material3 = { module = "androidx.compose.material3:material3", version.ref = "material3" }
androidx-compose-material-icons-extended = { module = "androidx.compose.material:material-icons-extended" }
androidx-compose-ui-tooling = { module = "androidx.compose.ui:ui-tooling" }
kotlinx-coroutines-android = { module = "org.jetbrains.kotlinx:kotlinx-coroutines-android", version.ref = "coroutines" }

androidx-compose-material3-adaptive = { module = "androidx.compose.material3.adaptive:adaptive", version.ref = "material3-adaptive" }
androidx-compose-material3-adaptive-layout = { module = "androidx.compose.material3.adaptive:adaptive-layout", version.ref = "material3-adaptive" }
androidx-navigation3-runtime = { module = "androidx.navigation3:navigation3-runtime", version.ref = "navigation3" }
androidx-navigation3-ui = { module = "androidx.navigation3:navigation3-ui", version.ref = "navigation3" }
hilt-android = { module = "com.google.dagger:hilt-android", version.ref = "hilt" }
hilt-navigation-compose = { module = "androidx.hilt:hilt-navigation-compose", version.ref = "androidx-hilt" }
androidx-room-runtime = { module = "androidx.room:room-runtime", version.ref = "room" }
androidx-sqlite-bundled = { module = "androidx.sqlite:sqlite-bundled", version.ref = "sqlite" }
androidx-datastore-preferences = { module = "androidx.datastore:datastore-preferences", version.ref = "datastore" }
androidx-work-runtime-ktx = { module = "androidx.work:work-runtime-ktx", version.ref = "work" }
androidx-media3-session = { module = "androidx.media3:media3-session", version.ref = "media3" }
kotlinx-serialization-json = { module = "org.jetbrains.kotlinx:kotlinx-serialization-json", version.ref = "serialization" }
okhttp = { module = "com.squareup.okhttp3:okhttp", version.ref = "okhttp" }
coil = { module = "io.coil-kt.coil3:coil", version.ref = "coil" }
msal = { module = "com.microsoft.identity.client:msal", version.ref = "msal" }
junit = { module = "junit:junit", version.ref = "junit" }
org-json = { module = "org.json:json", version.ref = "org-json" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

### `yuedu_reader/gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

### `yuedu_reader/settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "YueduReader"
include(":app")
```
