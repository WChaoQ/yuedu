# Yuedu Reader — 完整工程源代码

- 工程目录：`source/yuedu_reader`
- Git commit：`fbc15a6ab779fd24a643b49949528058efa85e8f`
- 生成时间：2027-01-02 17:43:32 UTC
- 文件数量：68

> 本文由 GitHub Actions 根据 source/yuedu_reader 当前提交的源码生成。
> 已排除构建产物、缓存、二进制资源及本地密钥配置。

## 文件目录

- [`app/build.gradle.kts`](#appbuildgradlekts)
- [`app/proguard-rules.pro`](#appproguardrulespro)
- [`app/src/main/AndroidManifest.xml`](#appsrcmainandroidmanifestxml)
- [`app/src/main/assets/licenses/SourceHanSerif-OFL.txt`](#appsrcmainassetslicensessourcehanserifofltxt)
- [`app/src/main/baseline-prof.txt`](#appsrcmainbaselineproftxt)
- [`app/src/main/java/com/yuedu/reader/CrashDiagnostics.kt`](#appsrcmainjavacomyuedureadercrashdiagnosticskt)
- [`app/src/main/java/com/yuedu/reader/MainActivity.kt`](#appsrcmainjavacomyuedureadermainactivitykt)
- [`app/src/main/java/com/yuedu/reader/data/CredentialStore.kt`](#appsrcmainjavacomyuedureaderdatacredentialstorekt)
- [`app/src/main/java/com/yuedu/reader/data/LocalStore.kt`](#appsrcmainjavacomyuedureaderdatalocalstorekt)
- [`app/src/main/java/com/yuedu/reader/data/Models.kt`](#appsrcmainjavacomyuedureaderdatamodelskt)
- [`app/src/main/java/com/yuedu/reader/data/ReaderOptions.kt`](#appsrcmainjavacomyuedureaderdatareaderoptionskt)
- [`app/src/main/java/com/yuedu/reader/data/ReaderRepository.kt`](#appsrcmainjavacomyuedureaderdatareaderrepositorykt)
- [`app/src/main/java/com/yuedu/reader/engine/ChapterLayoutCache.kt`](#appsrcmainjavacomyuedureaderenginechapterlayoutcachekt)
- [`app/src/main/java/com/yuedu/reader/engine/ChineseTextLayout.kt`](#appsrcmainjavacomyuedureaderenginechinesetextlayoutkt)
- [`app/src/main/java/com/yuedu/reader/engine/CodePointIndex.kt`](#appsrcmainjavacomyuedureaderenginecodepointindexkt)
- [`app/src/main/java/com/yuedu/reader/engine/CssSubsetParser.kt`](#appsrcmainjavacomyuedureaderenginecsssubsetparserkt)
- [`app/src/main/java/com/yuedu/reader/engine/EpubDiagnostics.kt`](#appsrcmainjavacomyuedureaderengineepubdiagnosticskt)
- [`app/src/main/java/com/yuedu/reader/engine/EpubLayoutEngine.kt`](#appsrcmainjavacomyuedureaderengineepublayoutenginekt)
- [`app/src/main/java/com/yuedu/reader/engine/EpubModels.kt`](#appsrcmainjavacomyuedureaderengineepubmodelskt)
- [`app/src/main/java/com/yuedu/reader/engine/EpubPackageParser.kt`](#appsrcmainjavacomyuedureaderengineepubpackageparserkt)
- [`app/src/main/java/com/yuedu/reader/engine/ImportService.kt`](#appsrcmainjavacomyuedureaderengineimportservicekt)
- [`app/src/main/java/com/yuedu/reader/engine/NativeEngines.kt`](#appsrcmainjavacomyuedureaderenginenativeengineskt)
- [`app/src/main/java/com/yuedu/reader/engine/ReaderEngine.kt`](#appsrcmainjavacomyuedureaderenginereaderenginekt)
- [`app/src/main/java/com/yuedu/reader/engine/ReaderPalette.kt`](#appsrcmainjavacomyuedureaderenginereaderpalettekt)
- [`app/src/main/java/com/yuedu/reader/engine/ReadingLocatorResolver.kt`](#appsrcmainjavacomyuedureaderenginereadinglocatorresolverkt)
- [`app/src/main/java/com/yuedu/reader/engine/ReadingProgressIndex.kt`](#appsrcmainjavacomyuedureaderenginereadingprogressindexkt)
- [`app/src/main/java/com/yuedu/reader/engine/RealReaderEngine.kt`](#appsrcmainjavacomyuedureaderenginerealreaderenginekt)
- [`app/src/main/java/com/yuedu/reader/engine/StylePolicy.kt`](#appsrcmainjavacomyuedureaderenginestylepolicykt)
- [`app/src/main/java/com/yuedu/reader/engine/SyncMergeEngine.kt`](#appsrcmainjavacomyuedureaderenginesyncmergeenginekt)
- [`app/src/main/java/com/yuedu/reader/engine/TypefaceFactory.kt`](#appsrcmainjavacomyuedureaderenginetypefacefactorykt)
- [`app/src/main/java/com/yuedu/reader/ui/ReaderActions.kt`](#appsrcmainjavacomyuedureaderuireaderactionskt)
- [`app/src/main/java/com/yuedu/reader/ui/ReaderUiState.kt`](#appsrcmainjavacomyuedureaderuireaderuistatekt)
- [`app/src/main/java/com/yuedu/reader/ui/ReaderViewModel.kt`](#appsrcmainjavacomyuedureaderuireaderviewmodelkt)
- [`app/src/main/java/com/yuedu/reader/ui/YueduApp.kt`](#appsrcmainjavacomyuedureaderuiyueduappkt)
- [`app/src/main/java/com/yuedu/reader/ui/components/CommonComponents.kt`](#appsrcmainjavacomyuedureaderuicomponentscommoncomponentskt)
- [`app/src/main/java/com/yuedu/reader/ui/components/Overlays.kt`](#appsrcmainjavacomyuedureaderuicomponentsoverlayskt)
- [`app/src/main/java/com/yuedu/reader/ui/reading/DisplayListPainter.kt`](#appsrcmainjavacomyuedureaderuireadingdisplaylistpainterkt)
- [`app/src/main/java/com/yuedu/reader/ui/reading/HorizontalPagerBookView.kt`](#appsrcmainjavacomyuedureaderuireadinghorizontalpagerbookviewkt)
- [`app/src/main/java/com/yuedu/reader/ui/reading/PageRenderer.kt`](#appsrcmainjavacomyuedureaderuireadingpagerendererkt)
- [`app/src/main/java/com/yuedu/reader/ui/reading/ReaderInteractionPolicy.kt`](#appsrcmainjavacomyuedureaderuireadingreaderinteractionpolicykt)
- [`app/src/main/java/com/yuedu/reader/ui/reading/SelectionGeometry.kt`](#appsrcmainjavacomyuedureaderuireadingselectiongeometrykt)
- [`app/src/main/java/com/yuedu/reader/ui/screens/LibraryAndDetailScreens.kt`](#appsrcmainjavacomyuedureaderuiscreenslibraryanddetailscreenskt)
- [`app/src/main/java/com/yuedu/reader/ui/screens/ReadingAndNotesScreens.kt`](#appsrcmainjavacomyuedureaderuiscreensreadingandnotesscreenskt)
- [`app/src/main/java/com/yuedu/reader/ui/screens/SettingsAndSyncScreens.kt`](#appsrcmainjavacomyuedureaderuiscreenssettingsandsyncscreenskt)
- [`app/src/main/java/com/yuedu/reader/ui/theme/Motion.kt`](#appsrcmainjavacomyuedureaderuithememotionkt)
- [`app/src/main/java/com/yuedu/reader/ui/theme/Theme.kt`](#appsrcmainjavacomyuedureaderuithemethemekt)
- [`app/src/main/res/drawable/ic_app_icon.xml`](#appsrcmainresdrawableicappiconxml)
- [`app/src/main/res/drawable/ic_launcher_background.xml`](#appsrcmainresdrawableiclauncherbackgroundxml)
- [`app/src/main/res/drawable/ic_launcher_foreground.xml`](#appsrcmainresdrawableiclauncherforegroundxml)
- [`app/src/main/res/drawable/ic_launcher_monochrome.xml`](#appsrcmainresdrawableiclaunchermonochromexml)
- [`app/src/main/res/mipmap/ic_launcher.xml`](#appsrcmainresmipmapiclauncherxml)
- [`app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`](#appsrcmainresmipmapanydpiv26iclauncherxml)
- [`app/src/main/res/values/strings.xml`](#appsrcmainresvaluesstringsxml)
- [`app/src/main/res/values/themes.xml`](#appsrcmainresvaluesthemesxml)
- [`app/src/main/res/values-night/themes.xml`](#appsrcmainresvaluesnightthemesxml)
- [`app/src/main/res/xml/backup_rules.xml`](#appsrcmainresxmlbackuprulesxml)
- [`app/src/main/res/xml/data_extraction_rules.xml`](#appsrcmainresxmldataextractionrulesxml)
- [`app/src/main/res/xml/network_security_config.xml`](#appsrcmainresxmlnetworksecurityconfigxml)
- [`app/src/test/java/com/yuedu/reader/engine/ChapterLayoutCacheTest.kt`](#appsrctestjavacomyuedureaderenginechapterlayoutcachetestkt)
- [`app/src/test/java/com/yuedu/reader/engine/ReadingLocatorResolverTest.kt`](#appsrctestjavacomyuedureaderenginereadinglocatorresolvertestkt)
- [`app/src/test/java/com/yuedu/reader/engine/RealReaderEngineTest.kt`](#appsrctestjavacomyuedureaderenginerealreaderenginetestkt)
- [`app/src/test/java/com/yuedu/reader/engine/SyncMergeAndStoreTest.kt`](#appsrctestjavacomyuedureaderenginesyncmergeandstoretestkt)
- [`app/src/test/java/com/yuedu/reader/engine/WebDavSyncEngineTest.kt`](#appsrctestjavacomyuedureaderenginewebdavsyncenginetestkt)
- [`app/src/test/java/com/yuedu/reader/ui/reading/ReaderInteractionPolicyTest.kt`](#appsrctestjavacomyuedureaderuireadingreaderinteractionpolicytestkt)
- [`build.gradle.kts`](#buildgradlekts)
- [`gradle/libs.versions.toml`](#gradlelibsversionstoml)
- [`gradle.properties`](#gradleproperties)
- [`settings.gradle.kts`](#settingsgradlekts)

---

<a id="appbuildgradlekts"></a>
## 1. `app/build.gradle.kts`

```kotlin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.isFile) {
        keystorePropsFile.inputStream().use(::load)
    }
}

val storePath = keystoreProps.getProperty("storeFile")
    ?: System.getenv("YUEDU_KEYSTORE_FILE")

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
        if (!storePath.isNullOrBlank() && file(storePath).isFile) {
            create("release") {
                storeFile = file(storePath)
                storePassword = keystoreProps.getProperty("storePassword")
                    ?: System.getenv("YUEDU_KEYSTORE_PASSWORD")
                keyAlias = keystoreProps.getProperty("keyAlias")
                    ?: System.getenv("YUEDU_KEY_ALIAS")
                keyPassword = keystoreProps.getProperty("keyPassword")
                    ?: System.getenv("YUEDU_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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
    implementation(libs.okhttp)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    testImplementation(libs.okhttp.mockwebserver)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
```

<a id="appproguardrulespro"></a>
## 2. `app/proguard-rules.pro`

```text
-keep interface com.yuedu.reader.engine.** { *; }
```

<a id="appsrcmainandroidmanifestxml"></a>
## 3. `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <!-- Android 11+ (API 30+) package visibility for translation and text processing -->
    <queries>
        <package android:name="com.google.android.apps.translate" />
        <intent>
            <action android:name="android.intent.action.PROCESS_TEXT" />
            <data android:mimeType="text/plain" />
        </intent>
        <intent>
            <action android:name="android.intent.action.TRANSLATE" />
            <data android:mimeType="text/plain" />
        </intent>
        <intent>
            <action android:name="android.intent.action.SEND" />
            <data android:mimeType="text/plain" />
        </intent>
        <intent>
            <action android:name="android.intent.action.VIEW" />
            <data android:scheme="https" />
        </intent>
    </queries>

    <application
        android:networkSecurityConfig="@xml/network_security_config"
        android:allowBackup="true"
        android:fullBackupContent="@xml/backup_rules"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher"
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

<a id="appsrcmainassetslicensessourcehanserifofltxt"></a>
## 4. `app/src/main/assets/licenses/SourceHanSerif-OFL.txt`

```txt
Copyright 2017-2022 Adobe (http://www.adobe.com/), with Reserved Font
Name 'Source'. Source is a trademark of Adobe in the United States
and/or other countries.

This Font Software is licensed under the SIL Open Font License,
Version 1.1.

This license is copied below, and is also available with a FAQ at:
http://scripts.sil.org/OFL

-----------------------------------------------------------
SIL OPEN FONT LICENSE Version 1.1 - 26 February 2007
-----------------------------------------------------------

PREAMBLE
The goals of the Open Font License (OFL) are to stimulate worldwide
development of collaborative font projects, to support the font
creation efforts of academic and linguistic communities, and to
provide a free and open framework in which fonts may be shared and
improved in partnership with others.

The OFL allows the licensed fonts to be used, studied, modified and
redistributed freely as long as they are not sold by themselves. The
fonts, including any derivative works, can be bundled, embedded,
redistributed and/or sold with any software provided that any reserved
names are not used by derivative works. The fonts and derivatives,
however, cannot be released under any other type of license. The
requirement for fonts to remain under this license does not apply to
any document created using the fonts or their derivatives.

DEFINITIONS
"Font Software" refers to the set of files released by the Copyright
Holder(s) under this license and clearly marked as such. This may
include source files, build scripts and documentation.

"Reserved Font Name" refers to any names specified as such after the
copyright statement(s).

"Original Version" refers to the collection of Font Software
components as distributed by the Copyright Holder(s).

"Modified Version" refers to any derivative made by adding to,
deleting, or substituting -- in part or in whole -- any of the
components of the Original Version, by changing formats or by porting
the Font Software to a new environment.

"Author" refers to any designer, engineer, programmer, technical
writer or other person who contributed to the Font Software.

PERMISSION & CONDITIONS
Permission is hereby granted, free of charge, to any person obtaining
a copy of the Font Software, to use, study, copy, merge, embed,
modify, redistribute, and sell modified and unmodified copies of the
Font Software, subject to the following conditions:

1) Neither the Font Software nor any of its individual components, in
Original or Modified Versions, may be sold by itself.

2) Original or Modified Versions of the Font Software may be bundled,
redistributed and/or sold with any software, provided that each copy
contains the above copyright notice and this license. These can be
included either as stand-alone text files, human-readable headers or
in the appropriate machine-readable metadata fields within text or
binary files as long as those fields can be easily viewed by the user.

3) No Modified Version of the Font Software may use the Reserved Font
Name(s) unless explicit written permission is granted by the
corresponding Copyright Holder. This restriction only applies to the
primary font name as presented to the users.

4) The name(s) of the Copyright Holder(s) or the Author(s) of the Font
Software shall not be used to promote, endorse or advertise any
Modified Version, except to acknowledge the contribution(s) of the
Copyright Holder(s) and the Author(s) or with their explicit written
permission.

5) The Font Software, modified or unmodified, in part or in whole,
must be distributed entirely under this license, and must not be
distributed under any other license. The requirement for fonts to
remain under this license does not apply to any document created using
the Font Software.

TERMINATION
This license becomes null and void if any of the above conditions are
not met.

DISCLAIMER
THE FONT SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO ANY WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT
OF COPYRIGHT, PATENT, TRADEMARK, OR OTHER RIGHT. IN NO EVENT SHALL THE
COPYRIGHT HOLDER BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
INCLUDING ANY GENERAL, SPECIAL, INDIRECT, INCIDENTAL, OR CONSEQUENTIAL
DAMAGES, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING
FROM, OUT OF THE USE OR INABILITY TO USE THE FONT SOFTWARE OR FROM
OTHER DEALINGS IN THE FONT SOFTWARE.
```

<a id="appsrcmainbaselineproftxt"></a>
## 5. `app/src/main/baseline-prof.txt`

```txt
# Baseline Profile rules for Yuedu Reader hot paths:
# cold startup, EPUB open/parse, layout pagination, and Canvas drawing.
HSPLcom/yuedu/reader/MainActivity;->onCreate(Landroid/os/Bundle;)V
HSPLcom/yuedu/reader/engine/StylePolicy;->apply(Lcom/yuedu/reader/engine/BlockStyle;Lcom/yuedu/reader/engine/EpubBlock;Lcom/yuedu/reader/engine/BookContext;)Lcom/yuedu/reader/engine/BlockStyle;
HSPLcom/yuedu/reader/engine/EpubLayoutEngine;->layoutPage(ILjava/util/List;Lcom/yuedu/reader/engine/ConstraintSpace;Lcom/yuedu/reader/engine/BreakToken;Lkotlin/jvm/functions/Function0;)Lcom/yuedu/reader/engine/PageFragmentResult;
HSPLcom/yuedu/reader/ui/reading/DisplayListPainter;->drawFragment(Landroid/graphics/Canvas;Lcom/yuedu/reader/engine/PageFragmentResult;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;Lcom/yuedu/reader/engine/ReaderPalette;)V
HSPLcom/yuedu/reader/engine/ReaderPalette;->resolve(Lcom/yuedu/reader/engine/InkColor;Z)I
```

<a id="appsrcmainjavacomyuedureadercrashdiagnosticskt"></a>
## 6. `app/src/main/java/com/yuedu/reader/CrashDiagnostics.kt`

```kotlin
package com.yuedu.reader

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.AlertDialog
import android.app.Application
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local-only diagnostics. All files are stored in app-private storage.
 * No network requests or automatic uploads are performed.
 */
object CrashDiagnostics {
    private const val DIRECTORY = "crash-diagnostics"
    private const val CRASH_FILE = "latest-crash.txt"
    private const val EXIT_FILE = "latest-exit.txt"
    private const val EVENTS_FILE = "events.log"
    private const val MAX_EVENT_LOG_BYTES = 64 * 1024
    private const val SAMPLE_INTERVAL_MS = 30_000L

    @Volatile private var installed = false
    private val lock = Any()
    private val mainHandler = Handler(Looper.getMainLooper())

    private fun directory(application: Application): File =
        File(application.filesDir, DIRECTORY).apply { mkdirs() }

    private fun crashFile(application: Application) = File(directory(application), CRASH_FILE)
    private fun exitFile(application: Application) = File(directory(application), EXIT_FILE)
    private fun eventsFile(application: Application) = File(directory(application), EVENTS_FILE)

    private fun timestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US).format(Date())

    /** Record only an event label; do not pass book names, paths, or book content. */
    fun logEvent(application: Application, event: String) {
        runCatching {
            val safeEvent = event.replace(Regex("[^A-Za-z0-9_.:-]"), "_").take(100)
            synchronized(lock) {
                val file = eventsFile(application)
                file.appendText("${timestamp()} | ${safeEvent}\n")
                if (file.length() > MAX_EVENT_LOG_BYTES) {
                    val lines = file.readLines().takeLast(400)
                    file.writeText(lines.joinToString(separator = "\n", postfix = "\n"))
                }
            }
        }
    }

    @Synchronized
    fun install(application: Application) {
        if (installed) return
        installed = true

        capturePreviousProcessExit(application)
        logEvent(application, "process.started")

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val runtime = Runtime.getRuntime()
                val used = runtime.totalMemory() - runtime.freeMemory()
                val writer = StringWriter()
                PrintWriter(writer).use { throwable.printStackTrace(it) }
                val report = buildString {
                    appendLine("Yuedu Reader Java/Kotlin crash report")
                    appendLine("Time: ${timestamp()}")
                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                    appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                    appendLine("Process ID: ${Process.myPid()}")
                    appendLine("Thread: ${thread.name} (id=${thread.id})")
                    appendLine("Memory used: ${used / (1024 * 1024)} MiB")
                    appendLine("Heap allocated: ${runtime.totalMemory() / (1024 * 1024)} MiB")
                    appendLine("Heap max: ${runtime.maxMemory() / (1024 * 1024)} MiB")
                    appendLine()
                    appendLine("Stack trace:")
                    append(writer.toString())
                }
                crashFile(application).writeText(report)
                logEvent(application, "crash.uncaught_exception")
            }
            // Preserve Android's original crash handling after writing the local report.
            if (previous != null) previous.uncaughtException(thread, throwable)
            else {
                Process.killProcess(Process.myPid())
                kotlin.system.exitProcess(10)
            }
        }

        startMemorySampler(application)
    }

    private fun startMemorySampler(application: Application) {
        val sample = object : Runnable {
            override fun run() {
                runCatching {
                    val runtime = Runtime.getRuntime()
                    val used = runtime.totalMemory() - runtime.freeMemory()
                    logEvent(
                        application,
                        "memory.heap_used_${used / (1024 * 1024)}MiB_heap_max_${runtime.maxMemory() / (1024 * 1024)}MiB"
                    )
                }
                mainHandler.postDelayed(this, SAMPLE_INTERVAL_MS)
            }
        }
        mainHandler.postDelayed(sample, SAMPLE_INTERVAL_MS)
    }

    @Suppress("DEPRECATION")
    private fun capturePreviousProcessExit(application: Application) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        runCatching {
            val manager = application.getSystemService(ActivityManager::class.java) ?: return
            val exits = manager.getHistoricalProcessExitReasons(application.packageName, 0, 8)
            val relevant = exits.firstOrNull() ?: return
            if (relevant.reason == ApplicationExitInfo.REASON_EXIT_SELF ||
                relevant.reason == ApplicationExitInfo.REASON_USER_REQUESTED ||
                relevant.reason == ApplicationExitInfo.REASON_USER_STOPPED
            ) return

            val reasonName = when (relevant.reason) {
                ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY (system low-memory kill)"
                ApplicationExitInfo.REASON_CRASH -> "CRASH (Java crash)"
                ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE (native crash)"
                ApplicationExitInfo.REASON_ANR -> "ANR (application not responding)"
                ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE"
                ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INITIALIZATION_FAILURE"
                ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED"
                ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED"
                else -> "OTHER (reason code=${relevant.reason})"
            }
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US)
                .format(Date(relevant.timestamp))
            val runtime = Runtime.getRuntime()
            val report = buildString {
                appendLine("Yuedu Reader process exit report")
                appendLine("Previous process exit time: $time")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                appendLine("Exit type: $reasonName")
                appendLine("Reason code: ${relevant.reason}")
                appendLine("Status: ${relevant.status}")
                appendLine("Importance: ${relevant.importance}")
                appendLine("Description: ${relevant.description ?: "(none)"}")
                appendLine("Process: ${relevant.processName}")
                appendLine("PSS: ${relevant.pss} KiB")
                appendLine("RSS: ${relevant.rss} KiB")
                appendLine("Current heap max: ${runtime.maxMemory() / (1024 * 1024)} MiB")
                appendLine()
                appendLine("Android historical process-exit metadata; this does not necessarily contain a Java stack trace.")
            }
            exitFile(application).writeText(report)
            logEvent(application, "previous_process_exit.${relevant.reason}")
        }
    }

    fun showPreviousCrashIfPresent(activity: MainActivity) {
        val app = activity.application
        val crash = crashFile(app)
        val exit = exitFile(app)
        val events = eventsFile(app)
        if (!crash.isFile && !exit.isFile) return

        activity.window.decorView.post {
            if (activity.isFinishing || activity.isDestroyed) return@post
            AlertDialog.Builder(activity)
                .setTitle("检测到上次阅读器异常退出")
                .setMessage("本地已保存诊断报告和阅读前后的事件/内存记录。日志不会自动上传；你可以主动分享给开发者。")
                .setPositiveButton("分享诊断日志") { _, _ -> share(activity, crash, exit, events) }
                .setNegativeButton("稍后") { _, _ -> }
                .setNeutralButton("删除日志") { _, _ ->
                    crash.delete()
                    exit.delete()
                    events.delete()
                }
                .show()
        }
    }

    private fun share(activity: MainActivity, crash: File, exit: File, events: File) {
        val text = buildString {
            if (crash.isFile) {
                appendLine("========== JAVA/KOTLIN CRASH ==========")
                appendLine(runCatching { crash.readText() }.getOrElse { "Unable to read crash report: $it" })
            }
            if (exit.isFile) {
                appendLine("\n========== ANDROID PROCESS EXIT ==========")
                appendLine(runCatching { exit.readText() }.getOrElse { "Unable to read exit report: $it" })
            }
            if (events.isFile) {
                appendLine("\n========== RECENT LOCAL EVENTS ==========")
                appendLine(runCatching { events.readText() }.getOrElse { "Unable to read event log: $it" })
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Yuedu Reader local crash diagnostics")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        activity.startActivity(Intent.createChooser(intent, "分享本地诊断日志"))
    }
}
```

<a id="appsrcmainjavacomyuedureadermainactivitykt"></a>
## 7. `app/src/main/java/com/yuedu/reader/MainActivity.kt`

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
        CrashDiagnostics.install(application)
        CrashDiagnostics.logEvent(application, "activity.on_create")
        enableEdgeToEdge()
        setContent {
            YueduApp(vm = viewModel)
        }
        CrashDiagnostics.showPreviousCrashIfPresent(this)
    }

    override fun onResume() {
        super.onResume()
        CrashDiagnostics.logEvent(application, "activity.on_resume")
    }

    override fun onStop() {
        CrashDiagnostics.logEvent(application, "activity.on_stop")
        viewModel.onAppBackgrounded()
        super.onStop()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (viewModel.handleVolumeKeyPage(isNext = true)) {
                    CrashDiagnostics.logEvent(application, "reader.page_next_volume_key")
                    true
                } else super.onKeyDown(keyCode, event)
            }
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (viewModel.handleVolumeKeyPage(isNext = false)) {
                    CrashDiagnostics.logEvent(application, "reader.page_previous_volume_key")
                    true
                } else super.onKeyDown(keyCode, event)
            }
            else -> super.onKeyDown(keyCode, event)
        }
    }
}
```

<a id="appsrcmainjavacomyuedureaderdatacredentialstorekt"></a>
## 8. `app/src/main/java/com/yuedu/reader/data/CredentialStore.kt`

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

<a id="appsrcmainjavacomyuedureaderdatalocalstorekt"></a>
## 9. `app/src/main/java/com/yuedu/reader/data/LocalStore.kt`

```kotlin
package com.yuedu.reader.data

import android.content.Context
import android.util.AtomicFile
import com.yuedu.reader.engine.Locator
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import org.json.JSONArray
import org.json.JSONObject

data class PersistedBookRecord(
    val book: Book,
    val filePath: String? = null,
    val sha256: String = "",
    val locator: Locator? = null,
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val progressUpdatedAt: Long = book.progressUpdatedAt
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
    val deletedBookHashes: Map<String, Long> = emptyMap(),
    val uploadedBookHashes: Set<String> = emptySet(),
    val deletedRemoteBookHashes: Set<String> = emptySet(),
    val fonts: List<PersistedFontRecord> = emptyList(),
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = ReaderOptions.FONT_SIZE_DEFAULT_SP,
    val lineHeightRatio: Float = ReaderOptions.LINE_HEIGHT_DEFAULT,
    val isVerticalScroll: Boolean = true,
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
        const val CURRENT_SCHEMA_VERSION = 3
    }
}

sealed interface StoreLoadResult {
    data object NoFile : StoreLoadResult
    data class Success(
        val state: PersistedAppState,
        val migratedFromVersion: Int? = null,
        val recoveredFromBackup: Boolean = false
    ) : StoreLoadResult
    data class Corrupt(val reason: String, val backupPath: String?) : StoreLoadResult
    data class VersionTooNew(val foundVersion: Int, val supportedVersion: Int) : StoreLoadResult
}

/**
 * Crash-safe local persistence using [AtomicFile] with backup recovery & serialized writes.
 *
 * Guarantees:
 * - Distinguishes "no file" (first launch) from "corrupt file" (read failure).
 * - Attempts recovery from `yuedu_state.json.bak` before entering read-only mode.
 * - Serializes concurrent saves with [writeLock] and a monotonic sequence number so stale
 *   snapshots can never overwrite newer state.
 * - Persists `baseContentHash` (local 3-way merge baseline), `progressUpdatedAt`, and
 *   remote sync tracking sets (`uploadedBookHashes`, `deletedRemoteBookHashes`).
 */
class LocalStore(private val context: Context) {
    private val writeLock = Any()
    private val nextSeq = AtomicLong(0L)
    private var lastAppliedSeq = -1L

    private val storeFile: File
        get() = File(context.filesDir, "yuedu_state.json")

    private val backupFile: File
        get() = File(context.filesDir, "yuedu_state.json.bak")

    private val atomicFile: AtomicFile
        get() = AtomicFile(storeFile)

    @Volatile
    var writeBlocked: Boolean = false
        private set

    fun nextWriteSeq(): Long = nextSeq.incrementAndGet()

    fun load(): StoreLoadResult = synchronized(writeLock) {
        val file = storeFile
        if (!file.exists()) {
            val bak = backupFile
            if (bak.exists() && bak.length() > 0L) {
                val bakParsed = tryLoadBackup(bak)
                if (bakParsed != null) {
                    writeBlocked = false
                    return bakParsed
                }
            }
            writeBlocked = false
            return StoreLoadResult.NoFile
        }
        val raw = runCatching {
            String(atomicFile.readFully(), Charsets.UTF_8)
        }.getOrElse { err ->
            val backupPath = backupCorruptFile(file)
            tryLoadBackup(backupFile)?.let { recovered ->
                writeBlocked = false
                return recovered
            }
            writeBlocked = true
            return StoreLoadResult.Corrupt(err.message ?: "无法读取状态文件", backupPath)
        }
        val parsed = parseStateJson(raw)
        if (parsed is StoreLoadResult.Corrupt) {
            val backupPath = backupCorruptFile(file)
            tryLoadBackup(backupFile)?.let { recovered ->
                writeBlocked = false
                return recovered
            }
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

    private fun tryLoadBackup(bak: File): StoreLoadResult.Success? {
        if (!bak.exists() || bak.length() == 0L) return null
        val bakRaw = runCatching { bak.readText(Charsets.UTF_8) }.getOrNull() ?: return null
        val bakParsed = parseStateJson(bakRaw)
        return if (bakParsed is StoreLoadResult.Success) {
            bakParsed.copy(recoveredFromBackup = true)
        } else null
    }

    /**
     * Attempts to save [state] atomically under [writeLock].
     * Stale snapshots (with [seq] lower than the last applied sequence) are dropped cleanly.
     */
    fun save(state: PersistedAppState, seq: Long = nextWriteSeq()): Boolean = synchronized(writeLock) {
        if (writeBlocked) return false
        if (seq < lastAppliedSeq) return false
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
            lastAppliedSeq = seq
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
                        val progressPct = obj.optInt("progressPct", 0)
                        val updatedAt = obj.optLong("updatedAt", 0L)
                        val addedAt = if (obj.has("addedAt")) obj.optLong("addedAt", updatedAt) else updatedAt
                        val progressUpdatedAt = if (obj.has("progressUpdatedAt")) {
                            obj.optLong("progressUpdatedAt", 0L)
                        } else {
                            if (progressPct > 0) updatedAt else 0L
                        }
                        val book = Book(
                            id = canonicalId,
                            title = obj.optString("title"),
                            author = obj.optString("author"),
                            status = status,
                            progressPct = progressPct,
                            sizeText = obj.optString("sizeText"),
                            description = obj.optString("description"),
                            isDownloaded = obj.optBoolean("isDownloaded", nullablePath != null),
                            sha256 = sha256.ifBlank { canonicalId },
                            addedAt = addedAt,
                            updatedAt = updatedAt,
                            progressUpdatedAt = progressUpdatedAt
                        )
                        val locator = Locator.deserialize(obj.optString("locator").takeIf(String::isNotBlank))
                        books += PersistedBookRecord(
                            book = book,
                            filePath = nullablePath,
                            sha256 = sha256,
                            locator = locator,
                            addedAt = addedAt,
                            updatedAt = updatedAt,
                            progressUpdatedAt = progressUpdatedAt
                        )
                    }
                }

                val notes = mutableListOf<ThoughtNote>()
                root.optJSONArray("notes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val rawNoteId = obj.optString("id")
                        val noteId = if (rawNoteId.isBlank() || rawNoteId.all { it.isDigit() }) {
                            val seed = "yuedu-legacy-note-$rawNoteId".toByteArray(Charsets.UTF_8)
                            UUID.nameUUIDFromBytes(seed).toString()
                        } else rawNoteId
                        val rawBookId = obj.optString("bookId")
                        val mappedBookId = migratedBookIds[rawBookId] ?: rawBookId
                        val baseContentHash = obj.optString("baseContentHash").takeIf(String::isNotBlank)
                        notes += ThoughtNote(
                            id = noteId,
                            bookId = mappedBookId,
                            time = obj.optString("time"),
                            quoteText = obj.optString("quoteText"),
                            noteText = obj.optString("noteText"),
                            updatedAt = obj.optLong("updatedAt", 0L),
                            baseContentHash = baseContentHash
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

                val deletedBookHashes = mutableMapOf<String, Long>()
                val delBooksObj = root.optJSONObject("deletedBookHashes")
                if (delBooksObj != null) {
                    val keys = delBooksObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        if (key.isNotBlank()) {
                            deletedBookHashes[key] = delBooksObj.optLong(key, 0L)
                        }
                    }
                } else {
                    root.optJSONArray("deletedBookHashes")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            arr.optString(i).takeIf(String::isNotBlank)?.let { hash ->
                                deletedBookHashes[hash] = 0L
                            }
                        }
                    }
                }

                val uploadedBookHashes = mutableSetOf<String>()
                root.optJSONArray("uploadedBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let(uploadedBookHashes::add)
                    }
                }

                val deletedRemoteBookHashes = mutableSetOf<String>()
                root.optJSONArray("deletedRemoteBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let(deletedRemoteBookHashes::add)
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
                        uploadedBookHashes = uploadedBookHashes,
                        deletedRemoteBookHashes = deletedRemoteBookHashes,
                        fonts = fonts,
                        readerThemeIndex = root.optInt("readerThemeIndex", 0),
                        fontIndex = root.optInt("fontIndex", 0),
                        fontSizeSp = root.optInt("fontSizeSp", ReaderOptions.FONT_SIZE_DEFAULT_SP)
                            .coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP),
                        lineHeightRatio = root.optDouble("lineHeightRatio", ReaderOptions.LINE_HEIGHT_DEFAULT.toDouble()).toFloat()
                            .coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX),
                        isVerticalScroll = root.optBoolean("isVerticalScroll", true),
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
                        put("addedAt", rec.addedAt)
                        put("updatedAt", rec.updatedAt)
                        put("progressUpdatedAt", rec.progressUpdatedAt)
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
                        if (!note.baseContentHash.isNullOrBlank()) {
                            put("baseContentHash", note.baseContentHash)
                        }
                    }
                )
            }
            root.put("notes", notesArr)

            val delNotesArr = JSONArray()
            state.deletedNoteIds.forEach(delNotesArr::put)
            root.put("deletedNoteIds", delNotesArr)

            val delBooksObj = JSONObject()
            state.deletedBookHashes.forEach { (hash, deletedAt) ->
                if (hash.isNotBlank()) delBooksObj.put(hash, deletedAt)
            }
            root.put("deletedBookHashes", delBooksObj)

            val uploadedArr = JSONArray()
            state.uploadedBookHashes.forEach { if (it.isNotBlank()) uploadedArr.put(it) }
            root.put("uploadedBookHashes", uploadedArr)

            val delRemoteArr = JSONArray()
            state.deletedRemoteBookHashes.forEach { if (it.isNotBlank()) delRemoteArr.put(it) }
            root.put("deletedRemoteBookHashes", delRemoteArr)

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

<a id="appsrcmainjavacomyuedureaderdatamodelskt"></a>
## 10. `app/src/main/java/com/yuedu/reader/data/Models.kt`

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
    val addedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val progressUpdatedAt: Long = 0L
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
    val updatedAt: Long = System.currentTimeMillis(),
    val baseContentHash: String? = null,
    val startLocator: com.yuedu.reader.engine.Locator? = null,
    val endLocator: com.yuedu.reader.engine.Locator? = null
) {
    /** Stable SHA-256 content hash used for 3-way merge conflict detection. */
    fun contentHash(): String {
        val raw = "$quoteText\u0000$noteText"
        val md = java.security.MessageDigest.getInstance("SHA-256")
        return md.digest(raw.toByteArray(Charsets.UTF_8)).take(8).joinToString("") { "%02x".format(it) }
    }
}

enum class Screen : NavKey {
    LIBRARY, DETAIL, READING, NOTES, NOTE_EDIT, SETTINGS, SYNC_SETUP, WEBDAV_FORM, FONTS
}

/**
 * Parameterized navigation routes so exiting Detail retains its own bookId
 * instead of reading a mutated global selectedBookId.
 */
sealed interface NavRoute : NavKey {
    val screen: Screen

    data class Page(override val screen: Screen) : NavRoute
    data class Detail(val bookId: String) : NavRoute {
        override val screen: Screen get() = Screen.DETAIL
    }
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
    data object FilePicker : OverlayState
    data object Importing : OverlayState
    data object ImportResult : OverlayState
    data class Footnote(val title: String, val content: String) : OverlayState
    data class RemoteProgressConfirm(
        val bookId: String,
        val bookTitle: String,
        val localProgressPct: Int,
        val remoteProgressPct: Int
    ) : OverlayState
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

<a id="appsrcmainjavacomyuedureaderdatareaderoptionskt"></a>
## 11. `app/src/main/java/com/yuedu/reader/data/ReaderOptions.kt`

```kotlin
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
```

<a id="appsrcmainjavacomyuedureaderdatareaderrepositorykt"></a>
## 12. `app/src/main/java/com/yuedu/reader/data/ReaderRepository.kt`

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

    fun nextWriteSeq(): Long = localStore.nextWriteSeq()

    fun saveState(state: PersistedAppState, seq: Long = localStore.nextWriteSeq()): Boolean =
        localStore.save(state, seq)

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

<a id="appsrcmainjavacomyuedureaderenginechapterlayoutcachekt"></a>
## 13. `app/src/main/java/com/yuedu/reader/engine/ChapterLayoutCache.kt`

```kotlin
package com.yuedu.reader.engine

import java.util.concurrent.ConcurrentHashMap

internal class ChapterLayoutCache {
    private val chapters = ConcurrentHashMap<Int, EpubChapter>()
    private val pageTables = ConcurrentHashMap<Int, ChapterLayoutTable>()
    private val scrollSlices = ConcurrentHashMap<Int, List<ScrollChunkData>>()
    private val joinedTexts = ConcurrentHashMap<Int, String>()
    private val codePointIndices = ConcurrentHashMap<Int, CodePointIndex>()
    private val blocksById = ConcurrentHashMap<String, EpubBlock>()
    private val blockIdsByChapter = ConcurrentHashMap<Int, List<String>>()

    fun chapter(chapterIndex: Int): EpubChapter? = chapters[chapterIndex]

    fun cacheChapter(chapterIndex: Int, chapter: EpubChapter) {
        chapters[chapterIndex] = chapter
        val joinedText = chapter.offsetJoinedText
        joinedTexts[chapterIndex] = joinedText
        codePointIndices[chapterIndex] = CodePointIndex(joinedText)
        val ids = ArrayList<String>(chapter.blocks.size)
        chapter.blocks.forEach { block ->
            blocksById[block.id] = block
            ids += block.id
        }
        blockIdsByChapter[chapterIndex] = ids
    }

    fun joinedText(chapterIndex: Int): String? = joinedTexts[chapterIndex]

    fun codePointIndex(chapterIndex: Int): CodePointIndex? = codePointIndices[chapterIndex]

    fun block(blockId: String): EpubBlock? = blocksById[blockId]

    fun pageTable(chapterIndex: Int): ChapterLayoutTable? = pageTables[chapterIndex]

    fun cachePageTable(chapterIndex: Int, table: ChapterLayoutTable) {
        pageTables[chapterIndex] = table
    }

    fun scrollSlices(chapterIndex: Int): List<ScrollChunkData>? = scrollSlices[chapterIndex]

    fun cacheScrollSlices(chapterIndex: Int, slices: List<ScrollChunkData>) {
        scrollSlices[chapterIndex] = slices
    }

    fun hasLayout(chapterIndex: Int, isVerticalScroll: Boolean): Boolean =
        if (isVerticalScroll) scrollSlices.containsKey(chapterIndex)
        else pageTables.containsKey(chapterIndex)

    fun hasScrollSlices(chapterIndex: Int): Boolean = scrollSlices.containsKey(chapterIndex)

    fun clearLayouts() {
        pageTables.clear()
        scrollSlices.clear()
    }

    fun totalPageCount(): Int = pageTables.values.sumOf { it.pages.size }

    fun clear() {
        chapters.clear()
        clearLayouts()
        joinedTexts.clear()
        codePointIndices.clear()
        blocksById.clear()
        blockIdsByChapter.clear()
    }

    fun pruneAround(
        centerChapter: Int,
        windowRadius: Int,
        archive: EpubPackageParser.LazyEpubArchive
    ) {
        val keepRange = (centerChapter - windowRadius)..(centerChapter + windowRadius)
        chapters.pruneOutside(keepRange)
        pageTables.pruneOutside(keepRange)
        scrollSlices.pruneOutside(keepRange)
        joinedTexts.pruneOutside(keepRange)
        codePointIndices.pruneOutside(keepRange)
        blockIdsByChapter.keys.filter { it !in keepRange }.forEach { chapterIndex ->
            blockIdsByChapter.remove(chapterIndex)?.forEach { blocksById.remove(it) }
        }
        archive.pruneChaptersAround(centerChapter, windowRadius)
    }

    private fun <V> ConcurrentHashMap<Int, V>.pruneOutside(keepRange: IntRange) {
        keys.filter { it !in keepRange }.forEach { remove(it) }
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginechinesetextlayoutkt"></a>
## 14. `app/src/main/java/com/yuedu/reader/engine/ChineseTextLayout.kt`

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

<a id="appsrcmainjavacomyuedureaderenginecodepointindexkt"></a>
## 15. `app/src/main/java/com/yuedu/reader/engine/CodePointIndex.kt`

```kotlin
package com.yuedu.reader.engine

/**
 * Prefix index enabling O(log n) conversion between UTF-16 indices and Unicode code-point offsets
 * without repeatedly scanning the entire chapter text via `codePointCount`.
 */
class CodePointIndex(val text: String) {
    // surrogatePairUtf16[k] stores the UTF-16 index of the high surrogate of the k-th surrogate pair.
    private val surrogatePairUtf16: IntArray
    val totalCodePoints: Int

    init {
        val len = text.length
        var pairCount = 0
        var i = 0
        while (i < len) {
            if (i + 1 < len && Character.isHighSurrogate(text[i]) && Character.isLowSurrogate(text[i + 1])) {
                pairCount++
                i += 2
            } else {
                i++
            }
        }
        val pairs = IntArray(pairCount)
        var p = 0
        i = 0
        while (i < len) {
            if (i + 1 < len && Character.isHighSurrogate(text[i]) && Character.isLowSurrogate(text[i + 1])) {
                pairs[p++] = i
                i += 2
            } else {
                i++
            }
        }
        surrogatePairUtf16 = pairs
        totalCodePoints = len - pairCount
    }

    /** Converts a UTF-16 index to a Unicode code-point offset in O(log p). */
    fun utf16ToCodePoint(utf16Index: Int): Int {
        if (utf16Index <= 0) return 0
        val safe = utf16Index.coerceAtMost(text.length)
        if (surrogatePairUtf16.isEmpty()) return safe
        // Count pairs strictly before safe
        var lo = 0
        var hi = surrogatePairUtf16.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (surrogatePairUtf16[mid] < safe) lo = mid + 1 else hi = mid
        }
        return (safe - lo).coerceIn(0, totalCodePoints)
    }

    /** Converts a Unicode code-point offset to a UTF-16 index in O(log p). */
    fun codePointToUtf16(codePointOffset: Int): Int {
        if (codePointOffset <= 0) return 0
        if (codePointOffset >= totalCodePoints) return text.length
        if (surrogatePairUtf16.isEmpty()) return codePointOffset
        // Find smallest k such that surrogatePairUtf16[k] - k >= codePointOffset
        var lo = 0
        var hi = surrogatePairUtf16.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            val cpOfPair = surrogatePairUtf16[mid] - mid
            if (cpOfPair < codePointOffset) lo = mid + 1 else hi = mid
        }
        return (codePointOffset + lo).coerceIn(0, text.length)
    }

    /** Returns a substring given Unicode code-point bounds [startCp, endCp). */
    fun substringCp(startCp: Int, endCp: Int): String {
        val s = codePointToUtf16(startCp)
        val e = codePointToUtf16(endCp)
        return if (e > s) text.substring(s, e) else ""
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginecsssubsetparserkt"></a>
## 16. `app/src/main/java/com/yuedu/reader/engine/CssSubsetParser.kt`

```kotlin
package com.yuedu.reader.engine

import java.util.Locale
import kotlin.math.abs

/**
 * Lightweight, fault-tolerant CSS subset parser tailored for EPUB 2/3 reflowable books.
 *
 * Designed to preserve the original book's layout (margins including negative hanging
 * margins, paddings, indents, auto-centered blocks, widths, per-side borders & styles,
 * border-radius, alignment, line-height, letter-spacing, page breaks, list styles,
 * text-transform, small-caps, sibling/attribute/:first-child/:last-child/:nth-child/:not
 * selectors, specificity + `!important`, inheritance, `@charset`, `@import`,
 * `@media screen`/`@media print`, `@font-face`, colors) while letting the reader's chosen
 * typeface override body font-family unless explicitly monospace.
 */
class CssStylesheet(
    val rules: List<CssRule> = emptyList(),
    val fontFaces: List<FontFaceRule> = emptyList(),
    val imports: List<String> = emptyList()
) {
    private val rulesById: Map<String, List<CssRule>>
    private val rulesByClass: Map<String, List<CssRule>>
    private val rulesByTag: Map<String, List<CssRule>>
    private val universalRules: List<CssRule>

    init {
        val byId = HashMap<String, MutableList<CssRule>>()
        val byClass = HashMap<String, MutableList<CssRule>>()
        val byTag = HashMap<String, MutableList<CssRule>>()
        val universal = ArrayList<CssRule>()
        for (rule in rules) {
            val rightMost = rule.selector.segments.lastOrNull()?.second
            when {
                rightMost == null -> universal += rule
                rightMost.id != null -> byId.getOrPut(rightMost.id.lowercase(Locale.ROOT)) { mutableListOf() } += rule
                rightMost.classes.isNotEmpty() -> byClass.getOrPut(rightMost.classes.first().lowercase(Locale.ROOT)) { mutableListOf() } += rule
                rightMost.tag != null && rightMost.tag != "*" -> byTag.getOrPut(rightMost.tag.lowercase(Locale.ROOT)) { mutableListOf() } += rule
                else -> universal += rule
            }
        }
        rulesById = byId
        rulesByClass = byClass
        rulesByTag = byTag
        universalRules = universal
    }

    data class CssRule(
        val selector: CssSelector,
        val declarations: Map<String, String>,
        val order: Int,
        val importantProps: Set<String> = emptySet()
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
        enum class Combinator { NONE, DESCENDANT, CHILD, ADJACENT_SIBLING, GENERAL_SIBLING }
    }

    data class AttrMatcher(
        val name: String,
        val operator: String, // "", "=", "~=", "|=", "^=", "$=", "*="
        val value: String? = null
    ) {
        fun matches(element: ElementNode): Boolean {
            val actual = element.attributes[name.lowercase(Locale.ROOT)] ?: return false
            if (operator.isEmpty() || value == null) return true
            return when (operator) {
                "=" -> actual.equals(value, ignoreCase = true)
                "~=" -> actual.split(Regex("\\s+")).any { it.equals(value, ignoreCase = true) }
                "|=" -> actual.equals(value, ignoreCase = true) || actual.startsWith("$value-", ignoreCase = true)
                "^=" -> value.isNotEmpty() && actual.startsWith(value, ignoreCase = true)
                "$=" -> value.isNotEmpty() && actual.endsWith(value, ignoreCase = true)
                "*=" -> value.isNotEmpty() && actual.contains(value, ignoreCase = true)
                else -> false
            }
        }
    }

    data class NthPattern(val step: Int, val offset: Int) {
        fun matches(oneBasedIndex: Int): Boolean {
            if (oneBasedIndex <= 0) return false
            if (step == 0) return oneBasedIndex == offset
            val diff = oneBasedIndex - offset
            return diff % step == 0 && (diff / step) >= 0
        }

        companion object {
            fun parse(raw: String): NthPattern? {
                val s = raw.trim().lowercase(Locale.ROOT).replace(" ", "")
                return when (s) {
                    "odd" -> NthPattern(2, 1)
                    "even" -> NthPattern(2, 0)
                    else -> {
                        val nIdx = s.indexOf('n')
                        if (nIdx < 0) {
                            val b = s.toIntOrNull() ?: return null
                            NthPattern(0, b)
                        } else {
                            val aPart = s.substring(0, nIdx)
                            val bPart = s.substring(nIdx + 1)
                            val a = when (aPart) {
                                "", "+" -> 1
                                "-" -> -1
                                else -> aPart.toIntOrNull() ?: return null
                            }
                            val b = if (bPart.isEmpty()) 0 else bPart.toIntOrNull() ?: return null
                            NthPattern(a, b)
                        }
                    }
                }
            }
        }
    }

    data class SimpleSelector(
        val tag: String? = null,
        val id: String? = null,
        val classes: List<String> = emptyList(),
        val attrs: List<AttrMatcher> = emptyList(),
        val firstChild: Boolean = false,
        val lastChild: Boolean = false,
        val firstOfType: Boolean = false,
        val lastOfType: Boolean = false,
        val onlyChild: Boolean = false,
        val onlyOfType: Boolean = false,
        val nthChild: List<NthPattern> = emptyList(),
        val notSelectors: List<SimpleSelector> = emptyList()
    ) {
        fun matches(element: ElementNode): Boolean {
            if (tag != null && tag != "*" && !tag.equals(element.tag, ignoreCase = true)) return false
            if (id != null && !id.equals(element.id, ignoreCase = true)) return false
            if (classes.isNotEmpty() && !classes.all { cls -> element.classes.any { it.equals(cls, ignoreCase = true) } }) {
                return false
            }
            if (attrs.isNotEmpty() && !attrs.all { it.matches(element) }) return false
            if (onlyChild && !(element.isFirstChild && element.isLastChild)) return false
            if (firstChild && !element.isFirstChild) return false
            if (lastChild && !element.isLastChild) return false
            if (onlyOfType && !(element.isFirstOfType && element.isLastOfType)) return false
            if (firstOfType && !element.isFirstOfType) return false
            if (lastOfType && !element.isLastOfType) return false
            if (nthChild.isNotEmpty() && !nthChild.all { it.matches(element.childIndex1Based) }) return false
            if (notSelectors.isNotEmpty() && notSelectors.any { it.matches(element) }) return false
            return true
        }
    }

    /**
     * DOM node used during CSS selector matching.
     * Supports a shared parent-owned [siblingsList] + [siblingIndex] so the XHTML parser
     * never has to copy `siblings.toList()` (O(n²)) for each element.
     */
    class ElementNode(
        val tag: String,
        val id: String? = null,
        val classes: Set<String> = emptySet(),
        val inlineStyle: String? = null,
        val attributes: Map<String, String> = emptyMap(),
        val isFirstChild: Boolean = false,
        val isFirstOfType: Boolean = false,
        val prevSibling: ElementNode? = null,
        prevSiblings: List<ElementNode> = emptyList(),
        internal val siblingsList: List<ElementNode>? = null,
        internal val siblingIndex: Int = -1
    ) {
        private val legacyPrevSiblings: List<ElementNode> = prevSiblings

        /** Cached own + inherited declarations resolved during tree walk. */
        internal var cachedOwnDeclarations: Map<String, String>? = null
        internal var cachedInheritedDeclarations: Map<String, String>? = null
        internal var cachedFontScale: Float = 1f

        val childIndex1Based: Int
            get() = when {
                siblingIndex >= 0 -> siblingIndex + 1
                legacyPrevSiblings.isNotEmpty() -> legacyPrevSiblings.size + 1
                prevSibling != null -> 2
                else -> 1
            }

        val isLastChild: Boolean
            get() = siblingsList?.let { siblingIndex == it.lastIndex } ?: false

        val isLastOfType: Boolean
            get() {
                val list = siblingsList ?: return false
                if (siblingIndex < 0) return false
                for (i in (siblingIndex + 1) until list.size) {
                    if (list[i].tag.equals(tag, ignoreCase = true)) return false
                }
                return true
            }

        fun previousSiblingAtOrBefore(): List<ElementNode> {
            val list = siblingsList
            if (list != null && siblingIndex > 0) {
                return list.subList(0, siblingIndex)
            }
            return legacyPrevSiblings
        }
    }

    /**
     * Resolves cascaded declarations for the element stack (root -> leaf),
     * caching resolved style on each node so ancestor styles are not recomputed repeatedly.
     */
    fun resolveDeclarations(stack: List<ElementNode>): Map<String, String> {
        if (stack.isEmpty()) return emptyMap()
        var inherited = emptyMap<String, String>()
        var currentFontScale = 1f
        for (i in stack.indices) {
            val node = stack[i]
            val own = node.cachedOwnDeclarations ?: resolveOwnDeclarations(stack.subList(0, i + 1)).also {
                node.cachedOwnDeclarations = it
            }
            val merged = LinkedHashMap<String, String>()
            inherited.forEach { (k, v) -> if (k in INHERITED_PROPS) merged[k] = v }
            merged.putAll(own)
            own["font-size"]?.let { rawFs ->
                parseScale(rawFs, currentFontScale)?.let { computed ->
                    currentFontScale = computed.coerceIn(0.2f, 6.0f)
                    merged["font-size"] = "${currentFontScale}rem"
                }
            }
            node.cachedFontScale = currentFontScale
            node.cachedInheritedDeclarations = merged.filterKeys { it in INHERITED_PROPS }
            if (i == stack.lastIndex) return merged
            inherited = node.cachedInheritedDeclarations ?: emptyMap()
        }
        return inherited
    }

    /**
     * Resolves ONLY the author declarations that directly match the leaf element in [stack],
     * without copying inherited `body` declarations (so `body { font-size: 1em }` never
     * overrides `h1`–`h6` default heading scales during cascade).
     */
    fun resolveAuthorOwnDeclarations(stack: List<ElementNode>): Map<String, String> {
        if (stack.isEmpty()) return emptyMap()
        val leaf = stack.last()
        return leaf.cachedOwnDeclarations ?: resolveOwnDeclarations(stack).also {
            leaf.cachedOwnDeclarations = it
        }
    }

    /** Resolves declarations matching ONLY the leaf element in [stack], honoring `!important` across rules. */
    private fun resolveOwnDeclarations(stack: List<ElementNode>): Map<String, String> {
        val target = stack.lastOrNull() ?: return emptyMap()
        val candidates = ArrayList<CssRule>(16)
        target.id?.let { id -> rulesById[id.lowercase(Locale.ROOT)]?.let(candidates::addAll) }
        for (cls in target.classes) {
            rulesByClass[cls.lowercase(Locale.ROOT)]?.let(candidates::addAll)
        }
        rulesByTag[target.tag.lowercase(Locale.ROOT)]?.let(candidates::addAll)
        candidates.addAll(universalRules)

        val matched = candidates.filter { matchesSelector(it.selector, stack) }
            .sortedWith(compareBy<CssRule> { it.selector.specificity }.thenBy { it.order })

        val result = linkedMapOf<String, String>()
        val lockedImportant = HashSet<String>()
        // Pass 1: normal declarations in specificity+order sequence
        for (rule in matched) {
            for ((prop, value) in rule.declarations) {
                if (prop !in rule.importantProps && prop !in lockedImportant) {
                    result[prop] = value
                }
            }
        }
        // Pass 2: !important declarations in specificity+order sequence (beat normal rules)
        for (rule in matched) {
            for (prop in rule.importantProps) {
                rule.declarations[prop]?.let { value ->
                    result[prop] = value
                    lockedImportant += prop
                }
            }
        }
        target.inlineStyle?.let { inline ->
            val (inlineDecls, inlineImportant) = parseDeclarationsWithImportance(inline)
            for ((prop, value) in inlineDecls) {
                if (prop in inlineImportant || prop !in lockedImportant) {
                    result[prop] = value
                    if (prop in inlineImportant) lockedImportant += prop
                }
            }
        }
        return result
    }

    /** Applies resolved CSS declarations onto a base [BlockStyle]. */
    fun applyToBlockStyle(
        base: BlockStyle,
        declarations: Map<String, String>,
        bookTitle: String = "",
        chapterName: String = ""
    ): BlockStyle {
        if (declarations.isEmpty()) return base
        var style = base

        for (prop in declarations.keys) {
            if (prop !in SUPPORTED_PROPS && prop !in IGNORED_QUIET_PROPS && bookTitle.isNotEmpty()) {
                if (reportedUnsupportedProps.add(prop)) {
                    EpubDiagnostics.record(bookTitle, chapterName, "Unsupported CSS property: $prop")
                }
            }
        }

        declarations["font-size"]?.let { value ->
            parseScale(value, base.fontSizeScale)?.let { scale ->
                style = style.copy(fontSizeScale = scale.coerceIn(0.2f, 6.0f))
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
        declarations["font-variant"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("small-caps")) style = style.copy(smallCaps = true)
            else if (v == "normal") style = style.copy(smallCaps = false)
        }
        // Intentionally preserve user's chosen typeface for body text; only honor monospace semantics.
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
            parseEm(value)?.let { style = style.copy(textIndentEm = it.coerceIn(-4f, 6f)) }
        }
        declarations["text-decoration"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            if (v.contains("none")) {
                style = style.copy(underline = false, strikethrough = false)
            } else {
                if (v.contains("underline")) style = style.copy(underline = true)
                if (v.contains("line-through")) style = style.copy(strikethrough = true)
            }
        }
        (declarations["text-emphasis"]
            ?: declarations["text-emphasis-style"]
            ?: declarations["-webkit-text-emphasis"]
            ?: declarations["-webkit-text-emphasis-style"])?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            style = when {
                v.contains("none") -> style.copy(emphasisDot = false)
                v.contains("dot") || v.contains("circle") || v.contains("sesame") ||
                    v.contains("triangle") || v.contains("filled") || v.contains("open") ->
                    style.copy(emphasisDot = true)
                else -> style
            }
        }
        declarations["float"]?.let { value ->
            val v = value.trim().lowercase(Locale.ROOT)
            style = when (v) {
                "left", "right" -> style.copy(floatMode = v)
                "none" -> style.copy(floatMode = null)
                else -> style
            }
        }
        declarations["text-transform"]?.let { value ->
            val v = value.lowercase(Locale.ROOT)
            style = when (v) {
                "uppercase", "lowercase", "capitalize" -> style.copy(textTransform = v)
                "none" -> style.copy(textTransform = null)
                else -> style
            }
        }
        declarations["line-height"]?.let { value ->
            parseLineHeight(value)?.let { style = style.copy(lineHeightRatio = it.coerceIn(1.1f, 3.0f)) }
        }
        declarations["letter-spacing"]?.let { value ->
            parseEm(value)?.let { style = style.copy(letterSpacingEm = it.coerceIn(-0.05f, 0.6f)) }
        }
        declarations["opacity"]?.let { value ->
            value.trim().toFloatOrNull()?.let { style = style.copy(opacity = it.coerceIn(0.05f, 1f)) }
        }
        declarations["width"]?.let { value ->
            parseWidthRatio(value)?.let { style = style.copy(maxWidthRatio = it) }
        }
        declarations["max-width"]?.let { value ->
            parseWidthRatio(value)?.let { style = style.copy(maxWidthRatio = it) }
        }
        declarations["margin"]?.let { value ->
            val parts = value.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (parts.isNotEmpty() && parts.size <= 4) {
                val topRaw = parts[0]
                val rightRaw = if (parts.size >= 2) parts[1] else parts[0]
                val bottomRaw = if (parts.size >= 3) parts[2] else parts[0]
                val leftRaw = if (parts.size >= 4) parts[3] else rightRaw
                style = style.copy(
                    marginTopEm = parseEm(topRaw)?.coerceIn(-2f, 5f) ?: style.marginTopEm,
                    marginRightEm = parseEm(rightRaw)?.coerceIn(-3f, 6f) ?: style.marginRightEm,
                    marginBottomEm = parseEm(bottomRaw)?.coerceIn(-2f, 5f) ?: style.marginBottomEm,
                    marginLeftEm = parseEm(leftRaw)?.coerceIn(-3f, 6f) ?: style.marginLeftEm,
                    marginRightAuto = rightRaw.equals("auto", ignoreCase = true),
                    marginLeftAuto = leftRaw.equals("auto", ignoreCase = true)
                )
            }
        }
        declarations["margin-top"]?.let { parseEm(it)?.let { v -> style = style.copy(marginTopEm = v.coerceIn(-2f, 5f)) } }
        declarations["margin-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(marginBottomEm = v.coerceIn(-2f, 5f)) } }
        declarations["margin-left"]?.let { value ->
            if (value.trim().equals("auto", ignoreCase = true)) {
                style = style.copy(marginLeftAuto = true, marginLeftEm = 0f)
            } else {
                parseEm(value)?.let { v -> style = style.copy(marginLeftEm = v.coerceIn(-3f, 6f), marginLeftAuto = false) }
            }
        }
        declarations["margin-right"]?.let { value ->
            if (value.trim().equals("auto", ignoreCase = true)) {
                style = style.copy(marginRightAuto = true, marginRightEm = 0f)
            } else {
                parseEm(value)?.let { v -> style = style.copy(marginRightEm = v.coerceIn(-3f, 6f), marginRightAuto = false) }
            }
        }
        declarations["padding"]?.let { value ->
            val sides = parseBoxShorthand(value)
            if (sides != null) {
                style = style.copy(
                    paddingTopEm = sides[0].coerceIn(0f, 4f),
                    paddingRightEm = sides[1].coerceIn(0f, 4f),
                    paddingBottomEm = sides[2].coerceIn(0f, 4f),
                    paddingLeftEm = sides[3].coerceIn(0f, 4f)
                )
            }
        }
        declarations["padding-top"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingTopEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-right"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingRightEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-bottom"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingBottomEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-left"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingLeftEm = v.coerceIn(0f, 4f)) } }
        declarations["margin-inline"]?.let { value ->
            val parts = value.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
            if (parts.size in 1..2) {
                val startRaw = parts[0]
                val endRaw = if (parts.size == 2) parts[1] else parts[0]
                style = style.copy(
                    marginLeftEm = if (startRaw.equals("auto", true)) 0f else (parseEm(startRaw)?.coerceIn(-3f, 6f) ?: style.marginLeftEm),
                    marginRightEm = if (endRaw.equals("auto", true)) 0f else (parseEm(endRaw)?.coerceIn(-3f, 6f) ?: style.marginRightEm),
                    marginLeftAuto = startRaw.equals("auto", true),
                    marginRightAuto = endRaw.equals("auto", true)
                )
            }
        }
        declarations["margin-inline-start"]?.let { value ->
            if (value.trim().equals("auto", true)) style = style.copy(marginLeftAuto = true, marginLeftEm = 0f)
            else parseEm(value)?.let { v -> style = style.copy(marginLeftEm = v.coerceIn(-3f, 6f), marginLeftAuto = false) }
        }
        declarations["margin-inline-end"]?.let { value ->
            if (value.trim().equals("auto", true)) style = style.copy(marginRightAuto = true, marginRightEm = 0f)
            else parseEm(value)?.let { v -> style = style.copy(marginRightEm = v.coerceIn(-3f, 6f), marginRightAuto = false) }
        }
        declarations["padding-inline"]?.let { value ->
            val parts = value.trim().split(Regex("""\s+""")).filter { it.isNotEmpty() }
            if (parts.size in 1..2) {
                val startVal = parseEm(parts[0])?.coerceIn(0f, 4f)
                val endVal = parseEm(if (parts.size == 2) parts[1] else parts[0])?.coerceIn(0f, 4f)
                style = style.copy(
                    paddingLeftEm = startVal ?: style.paddingLeftEm,
                    paddingRightEm = endVal ?: style.paddingRightEm
                )
            }
        }
        declarations["padding-inline-start"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingLeftEm = v.coerceIn(0f, 4f)) } }
        declarations["padding-inline-end"]?.let { parseEm(it)?.let { v -> style = style.copy(paddingRightEm = v.coerceIn(0f, 4f)) } }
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
        declarations["border"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderWidthEm = parsed.widthEm,
                borderColorArgb = parsed.colorArgb ?: style.borderColorArgb,
                borderTopWidthEm = parsed.widthEm,
                borderRightWidthEm = parsed.widthEm,
                borderBottomWidthEm = parsed.widthEm,
                borderLeftWidthEm = parsed.widthEm,
                borderTopColorArgb = parsed.colorArgb ?: style.borderTopColorArgb,
                borderRightColorArgb = parsed.colorArgb ?: style.borderRightColorArgb,
                borderBottomColorArgb = parsed.colorArgb ?: style.borderBottomColorArgb,
                borderLeftColorArgb = parsed.colorArgb ?: style.borderLeftColorArgb,
                borderStyle = parsed.style
            )
        }
        declarations["border-top"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderTopWidthEm = parsed.widthEm,
                borderTopColorArgb = parsed.colorArgb ?: style.borderTopColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-right"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderRightWidthEm = parsed.widthEm,
                borderRightColorArgb = parsed.colorArgb ?: style.borderRightColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-bottom"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderBottomWidthEm = parsed.widthEm,
                borderBottomColorArgb = parsed.colorArgb ?: style.borderBottomColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-left"]?.let { value ->
            val parsed = parseBorderShorthand(value)
            style = style.copy(
                borderLeftWidthEm = parsed.widthEm,
                borderLeftColorArgb = parsed.colorArgb ?: style.borderLeftColorArgb ?: style.borderColorArgb,
                borderStyle = if (parsed.style != BorderStyle.NONE) parsed.style else style.borderStyle
            )
        }
        declarations["border-width"]?.let { value ->
            parseBoxShorthand(value)?.let { sides ->
                style = style.copy(
                    borderWidthEm = sides.maxOrNull()?.coerceIn(0f, 0.6f) ?: 0f,
                    borderTopWidthEm = sides[0].coerceIn(0f, 0.6f),
                    borderRightWidthEm = sides[1].coerceIn(0f, 0.6f),
                    borderBottomWidthEm = sides[2].coerceIn(0f, 0.6f),
                    borderLeftWidthEm = sides[3].coerceIn(0f, 0.6f)
                )
            }
        }
        declarations["border-top-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderTopWidthEm = w) } }
        declarations["border-right-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderRightWidthEm = w) } }
        declarations["border-bottom-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderBottomWidthEm = w) } }
        declarations["border-left-width"]?.let { parseBorderWidth(it)?.let { w -> style = style.copy(borderLeftWidthEm = w) } }
        declarations["border-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderColorArgb = c) } }
        declarations["border-top-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderTopColorArgb = c) } }
        declarations["border-right-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderRightColorArgb = c) } }
        declarations["border-bottom-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderBottomColorArgb = c) } }
        declarations["border-left-color"]?.let { parseColorArgb(it)?.let { c -> style = style.copy(borderLeftColorArgb = c) } }
        declarations["border-style"]?.let { parseBorderStyle(it)?.let { bs -> style = style.copy(borderStyle = bs) } }
        declarations["border-radius"]?.let { parseEm(it)?.let { r -> style = style.copy(borderRadiusEm = r.coerceIn(0f, 2f)) } }

        declarations["list-style-type"]?.let { value ->
            style = style.copy(listStyleType = value.trim().lowercase(Locale.ROOT))
        }
        declarations["list-style"]?.let { value ->
            val token = value.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).firstOrNull()
            if (token in LIST_STYLE_TYPES) {
                style = style.copy(listStyleType = token)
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

    fun mergedWith(extra: CssStylesheet): CssStylesheet {
        if (extra.rules.isEmpty() && extra.fontFaces.isEmpty() && extra.imports.isEmpty()) return this
        val offset = rules.size
        val shifted = extra.rules.map { it.copy(order = it.order + offset) }
        return CssStylesheet(rules + shifted, fontFaces + extra.fontFaces, imports + extra.imports)
    }

    private fun matchesSelector(selector: CssSelector, stack: List<ElementNode>): Boolean {
        val segs = selector.segments
        if (segs.isEmpty() || stack.isEmpty()) return false
        var stackIdx = stack.lastIndex
        var segIdx = segs.lastIndex
        var currentNode = stack[stackIdx]

        if (!segs[segIdx].second.matches(currentNode)) return false
        var lastCombinator = segs[segIdx].first
        segIdx--

        while (segIdx >= 0) {
            val (comb, simple) = segs[segIdx]
            when (lastCombinator) {
                CssSelector.Combinator.ADJACENT_SIBLING -> {
                    val prev = currentNode.prevSibling ?: return false
                    if (!simple.matches(prev)) return false
                    currentNode = prev
                }
                CssSelector.Combinator.GENERAL_SIBLING -> {
                    val match = currentNode.previousSiblingAtOrBefore().asReversed().firstOrNull { simple.matches(it) }
                        ?: return false
                    currentNode = match
                }
                CssSelector.Combinator.CHILD -> {
                    stackIdx--
                    if (stackIdx < 0 || !simple.matches(stack[stackIdx])) return false
                    currentNode = stack[stackIdx]
                }
                else -> {
                    stackIdx--
                    var found = false
                    while (stackIdx >= 0) {
                        if (simple.matches(stack[stackIdx])) {
                            found = true
                            currentNode = stack[stackIdx]
                            break
                        }
                        stackIdx--
                    }
                    if (!found) return false
                }
            }
            lastCombinator = comb
            segIdx--
        }
        return true
    }

    private data class ParsedBorder(
        val widthEm: Float,
        val style: BorderStyle,
        val colorArgb: Long?
    )

    companion object {
        private val URL_REGEX = Regex("url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)", RegexOption.IGNORE_CASE)
        private val IMPORT_URL_REGEX = Regex("^(?:url\\(\\s*['\"]?([^'\")]+)['\"]?\\s*\\)|['\"]([^'\"]+)['\"])", RegexOption.IGNORE_CASE)
        private val ATTR_REGEX = Regex("\\[\\s*([^\\]=~|^$*\\s]+)\\s*(?:(=|~=|\\|=|\\^=|\\$=|\\*=)\\s*['\"]?([^\\]'\"]*)['\"]?)?\\s*]")
        private val LIST_STYLE_TYPES = setOf(
            "none", "disc", "circle", "square", "decimal", "decimal-leading-zero",
            "lower-alpha", "upper-alpha", "lower-latin", "upper-latin", "lower-roman", "upper-roman"
        )
        private val reportedUnsupportedProps = HashSet<String>()

        private val SUPPORTED_PROPS: Set<String> = setOf(
            "font-size", "font-weight", "font-style", "font-variant", "font-family",
            "text-align", "text-indent", "text-decoration", "text-transform",
            "line-height", "letter-spacing", "opacity", "width", "max-width",
            "margin", "margin-top", "margin-right", "margin-bottom", "margin-left",
            "margin-inline", "margin-inline-start", "margin-inline-end",
            "padding", "padding-top", "padding-right", "padding-bottom", "padding-left",
            "padding-inline", "padding-inline-start", "padding-inline-end",
            "color", "background-color", "background",
            "border", "border-top", "border-right", "border-bottom", "border-left",
            "border-width", "border-top-width", "border-right-width", "border-bottom-width", "border-left-width",
            "border-color", "border-top-color", "border-right-color", "border-bottom-color", "border-left-color",
            "border-style", "border-radius", "list-style-type", "list-style",
            "page-break-before", "break-before", "page-break-after", "break-after",
            "display", "visibility", "vertical-align", "white-space", "font",
            "text-emphasis", "text-emphasis-style", "-webkit-text-emphasis", "-webkit-text-emphasis-style",
            "float"
        )

        private val IGNORED_QUIET_PROPS: Set<String> = setOf(
            "orphans", "widows", "page-break-inside", "break-inside",
            "box-sizing", "word-wrap", "overflow-wrap", "hyphens", "-webkit-hyphens"
        )

        val INHERITED_PROPS: Set<String> = setOf(
            "color", "font-family", "font-size", "font-style", "font-weight",
            "font-variant", "line-height", "letter-spacing", "text-align",
            "text-indent", "text-transform", "direction", "list-style-type", "visibility",
            "text-emphasis", "text-emphasis-style", "-webkit-text-emphasis", "-webkit-text-emphasis-style"
        )

        private fun parseBorderStyle(raw: String): BorderStyle? = when (raw.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).firstOrNull()) {
            "none", "hidden" -> BorderStyle.NONE
            "solid" -> BorderStyle.SOLID
            "dashed" -> BorderStyle.DASHED
            "dotted" -> BorderStyle.DOTTED
            "double" -> BorderStyle.DOUBLE
            else -> null
        }

        private fun parseBorderWidth(raw: String): Float? {
            val lower = raw.trim().lowercase(Locale.ROOT)
            return when (lower) {
                "none", "0" -> 0f
                "thin" -> 0.06f
                "medium" -> 0.12f
                "thick" -> 0.2f
                else -> parseEm(lower)?.coerceIn(0f, 0.6f)
            }
        }

        private fun parseBorderShorthand(value: String): ParsedBorder {
            val parts = value.trim().split(Regex("\\s+"))
            var bw = 0.06f
            var bs = BorderStyle.SOLID
            var bc: Long? = null
            var sawWidth = false
            for (part in parts) {
                val lower = part.lowercase(Locale.ROOT)
                if (lower == "none" || lower == "hidden") {
                    return ParsedBorder(0f, BorderStyle.NONE, null)
                }
                val parsedStyle = parseBorderStyle(lower)
                if (parsedStyle != null) {
                    bs = parsedStyle
                    continue
                }
                val parsedW = when (lower) {
                    "thin" -> 0.06f
                    "medium" -> 0.12f
                    "thick" -> 0.2f
                    else -> if (lower.any { it.isDigit() } && !lower.startsWith("#") && !lower.startsWith("rgb") && !lower.startsWith("hsl")) parseEm(lower) else null
                }
                if (parsedW != null) {
                    bw = parsedW.coerceIn(0f, 0.6f)
                    sawWidth = true
                } else {
                    parseColorArgb(part)?.let { bc = it }
                }
            }
            if (!sawWidth && bs == BorderStyle.NONE) bw = 0f
            return ParsedBorder(bw, bs, bc)
        }

        private fun parseWidthRatio(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "auto" || v == "none" -> null
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f).coerceIn(0.15f, 1.0f) }
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()?.let { (it / 22f).coerceIn(0.15f, 1.0f) }
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()?.let { (it / 22f).coerceIn(0.15f, 1.0f) }
                v.endsWith("px") -> v.removeSuffix("px").toFloatOrNull()?.let { (it / 420f).coerceIn(0.15f, 1.0f) }
                else -> null
            }
        }

        /**
         * Strips CSS comments while preserving quoted string contents verbatim.
         */
        private fun stripCommentsPreservingStrings(css: String): String {
            val out = StringBuilder(css.length)
            var i = 0
            val len = css.length
            var quote = '\u0000'
            while (i < len) {
                val ch = css[i]
                if (quote != '\u0000') {
                    out.append(ch)
                    if (ch == '\\' && i + 1 < len) {
                        out.append(css[++i])
                    } else if (ch == quote) {
                        quote = '\u0000'
                    }
                    i++
                    continue
                }
                if (ch == '\'' || ch == '"') {
                    quote = ch
                    out.append(ch)
                    i++
                    continue
                }
                if (ch == '/' && i + 1 < len && css[i + 1] == '*') {
                    i += 2
                    while (i + 1 < len && !(css[i] == '*' && css[i + 1] == '/')) i++
                    i = if (i + 1 < len) i + 2 else len
                    out.append(' ')
                    continue
                }
                out.append(ch)
                i++
            }
            return out.toString()
        }

        /**
         * Recursive state-machine stylesheet parser handling:
         * - `@charset`, `@namespace`, `@import` (terminated by `;`, never glued to the next rule)
         * - `@media` (dropping print-only, recursing into screen/all)
         * - `@font-face`
         * - Regular selector blocks with balanced braces and quoted strings
         */
        private fun parseStylesheetText(
            css: String,
            rules: MutableList<CssRule>,
            fontFaces: MutableList<FontFaceRule>,
            imports: MutableList<String>,
            orderRef: IntArray
        ) {
            var i = 0
            val len = css.length
            while (i < len) {
                while (i < len && css[i].isWhitespace()) i++
                if (i >= len) break

                if (css[i] == ';') {
                    i++
                    continue
                }

                // Scan prelude up to '{' or ';' (respecting strings)
                val preludeStart = i
                var quote = '\u0000'
                var terminator = '\u0000'
                while (i < len) {
                    val ch = css[i]
                    if (quote != '\u0000') {
                        if (ch == '\\' && i + 1 < len) { i += 2; continue }
                        if (ch == quote) quote = '\u0000'
                        i++
                        continue
                    }
                    if (ch == '\'' || ch == '"') {
                        quote = ch
                        i++
                        continue
                    }
                    if (ch == '{' || ch == ';') {
                        terminator = ch
                        break
                    }
                    i++
                }
                val prelude = css.substring(preludeStart, i).trim()
                if (terminator == ';') {
                    i++
                    if (prelude.startsWith("@import", ignoreCase = true)) {
                        val rest = prelude.substring(7).trim()
                        val m = IMPORT_URL_REGEX.find(rest)
                        val href = (m?.groupValues?.getOrNull(1)?.takeIf { it.isNotEmpty() }
                            ?: m?.groupValues?.getOrNull(2).orEmpty()).trim()
                        if (href.isNotEmpty()) {
                            imports += href
                        }
                    }
                    // @charset, @namespace, etc. are cleanly consumed up to ';'
                    continue
                }
                if (terminator != '{') break

                // Scan balanced block body
                val bodyStart = i + 1
                var depth = 1
                i = bodyStart
                quote = '\u0000'
                while (i < len && depth > 0) {
                    val ch = css[i]
                    if (quote != '\u0000') {
                        if (ch == '\\' && i + 1 < len) { i += 2; continue }
                        if (ch == quote) quote = '\u0000'
                        i++
                        continue
                    }
                    if (ch == '\'' || ch == '"') {
                        quote = ch
                        i++
                        continue
                    }
                    if (ch == '{') depth++
                    else if (ch == '}') depth--
                    i++
                }
                val bodyEnd = (i - 1).coerceAtLeast(bodyStart)
                val body = css.substring(bodyStart, bodyEnd).trim()
                if (prelude.isEmpty() || body.isEmpty()) continue

                when {
                    prelude.startsWith("@media", ignoreCase = true) -> {
                        val query = prelude.substring(6).trim().lowercase(Locale.ROOT)
                        val isPrintOnly = query.contains("print") && !query.contains("screen") && !query.contains("all")
                        if (!isPrintOnly) {
                            parseStylesheetText(body, rules, fontFaces, imports, orderRef)
                        }
                    }
                    prelude.startsWith("@supports", ignoreCase = true) -> {
                        parseStylesheetText(body, rules, fontFaces, imports, orderRef)
                    }
                    prelude.equals("@font-face", ignoreCase = true) -> {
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
                    }
                    prelude.startsWith("@") -> {
                        // Skip unknown at-rules cleanly (@page, @keyframes, etc.)
                    }
                    else -> {
                        val (declarations, importantProps) = parseDeclarationsWithImportance(body)
                        if (declarations.isEmpty()) continue
                        splitTopLevel(prelude, ',').forEach { part ->
                            parseSelector(part.trim())?.let { selector ->
                                rules += CssRule(selector, declarations, orderRef[0]++, importantProps)
                            }
                        }
                    }
                }
            }
        }

        private fun splitTopLevel(input: String, delimiter: Char): List<String> {
            val out = mutableListOf<String>()
            val buf = StringBuilder()
            var paren = 0
            var bracket = 0
            var quote = '\u0000'
            var i = 0
            while (i < input.length) {
                val ch = input[i]
                if (quote != '\u0000') {
                    buf.append(ch)
                    if (ch == '\\' && i + 1 < input.length) {
                        buf.append(input[++i])
                    } else if (ch == quote) {
                        quote = '\u0000'
                    }
                    i++
                    continue
                }
                when (ch) {
                    '\'', '"' -> { quote = ch; buf.append(ch) }
                    '(' -> { paren++; buf.append(ch) }
                    ')' -> { if (paren > 0) paren--; buf.append(ch) }
                    '[' -> { bracket++; buf.append(ch) }
                    ']' -> { if (bracket > 0) bracket--; buf.append(ch) }
                    delimiter -> {
                        if (paren == 0 && bracket == 0) {
                            out += buf.toString()
                            buf.clear()
                        } else {
                            buf.append(ch)
                        }
                    }
                    else -> buf.append(ch)
                }
                i++
            }
            if (buf.isNotEmpty()) out += buf.toString()
            return out
        }

        fun parse(cssSources: List<String>): CssStylesheet {
            val rules = mutableListOf<CssRule>()
            val fontFaces = mutableListOf<FontFaceRule>()
            val imports = mutableListOf<String>()
            val orderRef = intArrayOf(0)

            for (raw in cssSources) {
                val clean = stripCommentsPreservingStrings(raw)
                parseStylesheetText(clean, rules, fontFaces, imports, orderRef)
            }
            return CssStylesheet(rules, fontFaces, imports)
        }

        fun parseDeclarationsWithImportance(body: String): Pair<Map<String, String>, Set<String>> {
            val map = linkedMapOf<String, String>()
            val importantProps = HashSet<String>()
            splitTopLevel(body, ';').forEach { entry ->
                val colon = entry.indexOf(':')
                if (colon <= 0) return@forEach
                val prop = entry.substring(0, colon).trim().lowercase(Locale.ROOT)
                var value = entry.substring(colon + 1).trim()
                val isImportant = value.endsWith("!important", ignoreCase = true)
                if (isImportant) {
                    value = value.dropLast("!important".length).trim()
                }
                if (prop.isNotEmpty() && value.isNotEmpty()) {
                    if (isImportant || !importantProps.contains(prop)) {
                        map[prop] = value
                    }
                    if (isImportant) importantProps.add(prop)
                }
            }
            return map to importantProps
        }

        fun parseDeclarations(body: String): Map<String, String> =
            parseDeclarationsWithImportance(body).first

        private fun parseSelector(raw: String): CssSelector? {
            if (raw.isEmpty()) return null
            val normalized = raw
                .replace(">", " > ")
                .replace("+", " + ")
                .replace("~", " ~ ")
                .trim()
            val tokens = tokenizeSelector(normalized)
            if (tokens.isEmpty()) return null

            val segments = mutableListOf<Pair<CssSelector.Combinator, SimpleSelector>>()
            var pendingCombinator = CssSelector.Combinator.NONE
            var specificity = 0

            for (token in tokens) {
                when (token) {
                    ">" -> { pendingCombinator = CssSelector.Combinator.CHILD; continue }
                    "+" -> { pendingCombinator = CssSelector.Combinator.ADJACENT_SIBLING; continue }
                    "~" -> { pendingCombinator = CssSelector.Combinator.GENERAL_SIBLING; continue }
                }
                val simple = parseSimpleSelector(token) ?: return null
                val comb = if (segments.isEmpty()) CssSelector.Combinator.NONE
                else if (pendingCombinator != CssSelector.Combinator.NONE) pendingCombinator
                else CssSelector.Combinator.DESCENDANT
                segments += comb to simple
                pendingCombinator = CssSelector.Combinator.NONE

                specificity += computeSpecificity(simple)
            }
            return if (segments.isNotEmpty()) CssSelector(raw, segments, specificity) else null
        }

        private fun computeSpecificity(simple: SimpleSelector): Int {
            var s = 0
            if (simple.id != null) s += 100
            s += (simple.classes.size + simple.attrs.size) * 10
            if (simple.firstChild || simple.lastChild || simple.firstOfType || simple.lastOfType || simple.onlyChild || simple.onlyOfType) {
                s += 10
            }
            s += simple.nthChild.size * 10
            for (notSel in simple.notSelectors) {
                s += computeSpecificity(notSel)
            }
            if (simple.tag != null && simple.tag != "*") s += 1
            return s
        }

        /** Splits a selector string on whitespace outside `[...]` and `(...)`. */
        private fun tokenizeSelector(s: String): List<String> {
            val out = mutableListOf<String>()
            val buf = StringBuilder()
            var bracketDepth = 0
            var parenDepth = 0
            for (ch in s) {
                when {
                    ch == '[' -> { bracketDepth++; buf.append(ch) }
                    ch == ']' -> { if (bracketDepth > 0) bracketDepth--; buf.append(ch) }
                    ch == '(' -> { parenDepth++; buf.append(ch) }
                    ch == ')' -> { if (parenDepth > 0) parenDepth--; buf.append(ch) }
                    ch.isWhitespace() && bracketDepth == 0 && parenDepth == 0 -> {
                        if (buf.isNotEmpty()) { out += buf.toString(); buf.clear() }
                    }
                    else -> buf.append(ch)
                }
            }
            if (buf.isNotEmpty()) out += buf.toString()
            return out
        }

        private fun parseSimpleSelector(rawToken: String): SimpleSelector? {
            var token = rawToken
            var firstChild = false
            var lastChild = false
            var firstOfType = false
            var lastOfType = false
            var onlyChild = false
            var onlyOfType = false
            val nthChild = mutableListOf<NthPattern>()
            val notSelectors = mutableListOf<SimpleSelector>()
            val attrs = mutableListOf<AttrMatcher>()

            // Extract attribute selectors before parsing tag/class/id
            token = ATTR_REGEX.replace(token) { m ->
                val attrName = m.groupValues[1].trim().replace("\\:", ":").substringAfterLast(':')
                val op = m.groupValues[2]
                val valStr = m.groupValues[3].takeIf { op.isNotEmpty() }
                if (attrName.isNotEmpty()) {
                    attrs += AttrMatcher(attrName, op, valStr)
                }
                ""
            }

            // Parse pseudo-classes and pseudo-elements.
            // Any unsupported pseudo-class or pseudo-element (e.g. ::first-letter, :hover, ::before)
            // drops the entire selector instead of silently matching the base element.
            val pseudoRegex = Regex("(::?)([a-zA-Z-]+)(?:\\(([^)]*)\\))?")
            var hasUnsupportedPseudo = false
            token = pseudoRegex.replace(token) { m ->
                val colons = m.groupValues[1]
                val name = m.groupValues[2].lowercase(Locale.ROOT)
                val arg = m.groupValues[3].trim()
                if (colons == "::") {
                    hasUnsupportedPseudo = true
                } else {
                    when (name) {
                        "first-child" -> firstChild = true
                        "last-child" -> lastChild = true
                        "only-child" -> onlyChild = true
                        "first-of-type" -> firstOfType = true
                        "last-of-type" -> lastOfType = true
                        "only-of-type" -> onlyOfType = true
                        "nth-child" -> {
                            val pat = NthPattern.parse(arg)
                            if (pat != null) nthChild += pat else hasUnsupportedPseudo = true
                        }
                        "not" -> {
                            val inner = parseSimpleSelector(arg)
                            if (inner != null) notSelectors += inner else hasUnsupportedPseudo = true
                        }
                        else -> hasUnsupportedPseudo = true
                    }
                }
                ""
            }
            if (hasUnsupportedPseudo) return null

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
            val hasAnyConstraint = tag != null || id != null || classes.isNotEmpty() || attrs.isNotEmpty() ||
                firstChild || lastChild || firstOfType || lastOfType || onlyChild || onlyOfType ||
                nthChild.isNotEmpty() || notSelectors.isNotEmpty()
            return if (hasAnyConstraint) {
                SimpleSelector(
                    tag = tag,
                    id = id,
                    classes = classes,
                    attrs = attrs,
                    firstChild = firstChild,
                    lastChild = lastChild,
                    firstOfType = firstOfType,
                    lastOfType = lastOfType,
                    onlyChild = onlyChild,
                    onlyOfType = onlyOfType,
                    nthChild = nthChild,
                    notSelectors = notSelectors
                )
            } else null
        }

        internal fun parseScale(value: String, currentScale: Float): Float? {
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

        internal fun parseEm(value: String): Float? {
            val v = value.trim().lowercase(Locale.ROOT)
            return when {
                v == "0" || v == "none" || v == "auto" -> 0f
                v.endsWith("rem") -> v.removeSuffix("rem").toFloatOrNull()
                v.endsWith("em") -> v.removeSuffix("em").toFloatOrNull()
                v.endsWith("%") -> v.removeSuffix("%").toFloatOrNull()?.let { (it / 100f) * 20f }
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
                val b = clean.substring(minusIdx + 3).let(::parseEm) ?: return null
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
                    4 -> {
                        val r = hex[0].toString().repeat(2)
                        val g = hex[1].toString().repeat(2)
                        val b = hex[2].toString().repeat(2)
                        val a = hex[3].toString().repeat(2)
                        ("$a$r$g$b").toLongOrNull(16)
                    }
                    6 -> ("FF$hex").toLongOrNull(16)
                    8 -> hex.toLongOrNull(16)
                    else -> null
                }
            }
            if ((v.startsWith("rgb(") || v.startsWith("rgba(")) && v.endsWith(")")) {
                val inner = v.substring(v.indexOf('(') + 1, v.length - 1)
                val parts = inner.split(',', '/').map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size == 3 || parts.size == 4) {
                    val r = parts[0].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val g = parts[1].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val b = parts[2].toFloatOrNull()?.toInt()?.coerceIn(0, 255)?.toLong() ?: return null
                    val a = if (parts.size == 4) {
                        val rawA = parts[3].removeSuffix("%").toFloatOrNull() ?: return null
                        val alphaF = if (parts[3].endsWith("%")) rawA / 100f else rawA
                        (alphaF.coerceIn(0f, 1f) * 255f).toInt().toLong()
                    } else 0xFFL
                    return (a shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            if ((v.startsWith("hsl(") || v.startsWith("hsla(")) && v.endsWith(")")) {
                val inner = v.substring(v.indexOf('(') + 1, v.length - 1)
                val parts = inner.split(',', '/').map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size == 3 || parts.size == 4) {
                    val h = (parts[0].removeSuffix("deg").toFloatOrNull() ?: return null).mod(360f)
                    val s = (parts[1].removeSuffix("%").toFloatOrNull() ?: return null).coerceIn(0f, 100f) / 100f
                    val l = (parts[2].removeSuffix("%").toFloatOrNull() ?: return null).coerceIn(0f, 100f) / 100f
                    val a = if (parts.size == 4) {
                        val rawA = parts[3].removeSuffix("%").toFloatOrNull() ?: return null
                        val alphaF = if (parts[3].endsWith("%")) rawA / 100f else rawA
                        (alphaF.coerceIn(0f, 1f) * 255f).toInt().toLong()
                    } else 0xFFL
                    val c = (1f - abs(2f * l - 1f)) * s
                    val x = c * (1f - abs((h / 60f).mod(2f) - 1f))
                    val m = l - c / 2f
                    val (r1, g1, b1) = when {
                        h < 60f -> Triple(c, x, 0f)
                        h < 120f -> Triple(x, c, 0f)
                        h < 180f -> Triple(0f, c, x)
                        h < 240f -> Triple(0f, x, c)
                        h < 300f -> Triple(x, 0f, c)
                        else -> Triple(c, 0f, x)
                    }
                    val r = ((r1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    val g = ((g1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    val b = ((b1 + m) * 255f).toInt().coerceIn(0, 255).toLong()
                    return (a shl 24) or (r shl 16) or (g shl 8) or b
                }
            }
            return NAMED_COLORS[v]
        }

        /**
         * Delegates contrast adjustment to [ReaderPalette.adaptForContrast] so all color
         * adaptation shares a single implementation and contrast threshold (4.5:1).
         */
        fun adaptColorForTheme(bookColorArgb: Long?, themeFgArgb: Long, themeBgArgb: Long): Long? {
            if (bookColorArgb == null) return null
            return ReaderPalette.adaptForContrast(bookColorArgb, themeFgArgb, themeBgArgb)
        }

        private val NAMED_COLORS = mapOf(
            "aliceblue" to 0xFFF0F8FFL, "antiquewhite" to 0xFFFAEBD7L, "aqua" to 0xFF00FFFFL,
            "aquamarine" to 0xFF7FFFD4L, "azure" to 0xFFF0FFFFL, "beige" to 0xFFF5F5DCL,
            "bisque" to 0xFFFFE4C4L, "black" to 0xFF000000L, "blanchedalmond" to 0xFFFFEBCDL,
            "blue" to 0xFF0000FFL, "blueviolet" to 0xFF8A2BE2L, "brown" to 0xFFA52A2AL,
            "burlywood" to 0xFFDEB887L, "cadetblue" to 0xFF5F9EA0L, "chartreuse" to 0xFF7FFF00L,
            "chocolate" to 0xFFD2691EL, "coral" to 0xFFFF7F50L, "cornflowerblue" to 0xFF6495EDL,
            "cornsilk" to 0xFFFFF8DCL, "crimson" to 0xFFDC143CL, "cyan" to 0xFF00FFFFL,
            "darkblue" to 0xFF00008BL, "darkcyan" to 0xFF008B8BL, "darkgoldenrod" to 0xFFB8860BL,
            "darkgray" to 0xFFA9A9A9L, "darkgreen" to 0xFF006400L, "darkgrey" to 0xFFA9A9A9L,
            "darkkhaki" to 0xFFBDB76BL, "darkmagenta" to 0xFF8B008BL, "darkolivegreen" to 0xFF556B2FL,
            "darkorange" to 0xFFFF8C00L, "darkorchid" to 0xFF9932CCL, "darkred" to 0xFF8B0000L,
            "darksalmon" to 0xFFE9967AL, "darkseagreen" to 0xFF8FBC8FL, "darkslateblue" to 0xFF483D8BL,
            "darkslategray" to 0xFF2F4F4FL, "darkslategrey" to 0xFF2F4F4FL, "darkturquoise" to 0xFF00CED1L,
            "darkviolet" to 0xFF9400D3L, "deeppink" to 0xFFFF1493L, "deepskyblue" to 0xFF00BFFFL,
            "dimgray" to 0xFF696969L, "dimgrey" to 0xFF696969L, "dodgerblue" to 0xFF1E90FFL,
            "firebrick" to 0xFFB22222L, "floralwhite" to 0xFFFFFAF0L, "forestgreen" to 0xFF228B22L,
            "fuchsia" to 0xFFFF00FFL, "gainsboro" to 0xFFDCDCDCL, "ghostwhite" to 0xFFF8F8FFL,
            "gold" to 0xFFFFD700L, "goldenrod" to 0xFFDAA520L, "gray" to 0xFF808080L,
            "green" to 0xFF008000L, "greenyellow" to 0xFFADFF2FL, "grey" to 0xFF808080L,
            "honeydew" to 0xFFF0FFF0L, "hotpink" to 0xFFFF69B4L, "indianred" to 0xFFCD5C5CL,
            "indigo" to 0xFF4B0082L, "ivory" to 0xFFFFFFF0L, "khaki" to 0xFFF0E68CL,
            "lavender" to 0xFFE6E6FAL, "lavenderblush" to 0xFFFFF0F5L, "lawngreen" to 0xFF7CFC00L,
            "lemonchiffon" to 0xFFFFFACDL, "lightblue" to 0xFFADD8E6L, "lightcoral" to 0xFFF08080L,
            "lightcyan" to 0xFFE0FFFFL, "lightgoldenrodyellow" to 0xFFFAFAD2L, "lightgray" to 0xFFD3D3D3L,
            "lightgreen" to 0xFF90EE90L, "lightgrey" to 0xFFD3D3D3L, "lightpink" to 0xFFFFB6C1L,
            "lightsalmon" to 0xFFFFA07AL, "lightseagreen" to 0xFF20B2AAL, "lightskyblue" to 0xFF87CEFAL,
            "lightslategray" to 0xFF778899L, "lightslategrey" to 0xFF778899L, "lightsteelblue" to 0xFFB0C4DEL,
            "lightyellow" to 0xFFFFFFE0L, "lime" to 0xFF00FF00L, "limegreen" to 0xFF32CD32L,
            "linen" to 0xFFFAF0E6L, "magenta" to 0xFFFF00FFL, "maroon" to 0xFF800000L,
            "mediumaquamarine" to 0xFF66CDAAL, "mediumblue" to 0xFF0000CDL, "mediumorchid" to 0xFFBA55D3L,
            "mediumpurple" to 0xFF9370DBL, "mediumseagreen" to 0xFF3CB371L, "mediumslateblue" to 0xFF7B68EEL,
            "mediumspringgreen" to 0xFF00FA9AL, "mediumturquoise" to 0xFF48D1CCL, "mediumvioletred" to 0xFFC71585L,
            "midnightblue" to 0xFF191970L, "mintcream" to 0xFFF5FFFAL, "mistyrose" to 0xFFFFE4E1L,
            "moccasin" to 0xFFFFE4B5L, "navajowhite" to 0xFFFFDEADL, "navy" to 0xFF000080L,
            "oldlace" to 0xFFFDF5E6L, "olive" to 0xFF808000L, "olivedrab" to 0xFF6B8E23L,
            "orange" to 0xFFFFA500L, "orangered" to 0xFFFF4500L, "orchid" to 0xFFDA70D6L,
            "palegoldenrod" to 0xFFEEE8AAL, "palegreen" to 0xFF98FB98L, "paleturquoise" to 0xFFAFEEEEL,
            "palevioletred" to 0xFFDB7093L, "papayawhip" to 0xFFFFEFD5L, "peachpuff" to 0xFFFFDAB9L,
            "peru" to 0xFFCD853FL, "pink" to 0xFFFFC0CBL, "plum" to 0xFFDDA0DDL,
            "powderblue" to 0xFFB0E0E6L, "purple" to 0xFF800080L, "rebeccapurple" to 0xFF663399L,
            "red" to 0xFFFF0000L, "rosybrown" to 0xFFBC8F8FL, "royalblue" to 0xFF4169E1L,
            "saddlebrown" to 0xFF8B4513L, "salmon" to 0xFFFA8072L, "sandybrown" to 0xFFF4A460L,
            "seagreen" to 0xFF2E8B57L, "seashell" to 0xFFFFF5EEL, "sienna" to 0xFFA0522DL,
            "silver" to 0xFFC0C0C0L, "skyblue" to 0xFF87CEEBL, "slateblue" to 0xFF6A5ACDL,
            "slategray" to 0xFF708090L, "slategrey" to 0xFF708090L, "snow" to 0xFFFFFAFAL,
            "springgreen" to 0xFF00FF7FL, "steelblue" to 0xFF4682B4L, "tan" to 0xFFD2B48CL,
            "teal" to 0xFF008080L, "thistle" to 0xFFD8BFD8L, "tomato" to 0xFFFF6347L,
            "turquoise" to 0xFF40E0D0L, "violet" to 0xFFEE82EEL, "wheat" to 0xFFF5DEB3L,
            "white" to 0xFFFFFFFFL, "whitesmoke" to 0xFFF5F5F5L, "yellow" to 0xFFFFFF00L,
            "yellowgreen" to 0xFF9ACD32L
        )
    }
}
```

<a id="appsrcmainjavacomyuedureaderengineepubdiagnosticskt"></a>
## 17. `app/src/main/java/com/yuedu/reader/engine/EpubDiagnostics.kt`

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

<a id="appsrcmainjavacomyuedureaderengineepublayoutenginekt"></a>
## 18. `app/src/main/java/com/yuedu/reader/engine/EpubLayoutEngine.kt`

```kotlin
package com.yuedu.reader.engine

import java.text.BreakIterator
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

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
    val themeFgArgb: Long = 0xFF1F1F1FL,
    val themeBgArgb: Long = 0xFFFFFFFFL,
    val orphans: Int = 2,
    val widows: Int = 2,
    val ignoreBreaksAndOrphans: Boolean = false,
    val bookContext: BookContext = BookContext()
) {
    val isInfiniteHeight: Boolean get() = heightPx.isInfinite()
}

/** Immutable continuation marker pointing to the exact next block + UTF-16 char index. */
data class BreakToken(
    val blockIndex: Int,
    val charIndex: Int,
    val childToken: BreakToken? = null
)

/** Immutable display-list item produced by [EpubLayoutEngine]. */
sealed interface DrawItem {
    val rect: FloatRect

    data class Background(
        override val rect: FloatRect,
        val colorArgb: Long,
        val cornerRadiusPx: Float = 0f,
        val ink: InkColor = InkColor.Book(colorArgb)
    ) : DrawItem

    data class Border(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float,
        val borderStyle: BorderStyle = BorderStyle.SOLID,
        val cornerRadiusPx: Float = 0f,
        val ink: InkColor = InkColor.Role(ColorRole.RULE)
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
        val isCompressedEndPunct: Boolean = false,
        val isJustified: Boolean = false,
        val smallCaps: Boolean = false,
        val textTransform: String? = null,
        val ink: InkColor = InkColor.Role(ColorRole.TEXT),
        val alpha: Float = 1f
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

    data class ScrollTable(
        override val rect: FloatRect,
        val contentWidth: Float,
        val items: List<DrawItem>,
        val tableBlockId: String,
        val startRow: Int
    ) : DrawItem

    data class Decoration(
        override val rect: FloatRect,
        val colorArgb: Long,
        val strokeWidthPx: Float,
        val ink: InkColor = InkColor.Role(ColorRole.RULE)
    ) : DrawItem
}

data class PageFragmentResult(
    val items: List<DrawItem>,
    val startCharOffset: Int,
    val endCharOffset: Int,
    val usedHeightPx: Float,
    val nextBreakToken: BreakToken?
) {
    /** Finds the code-point offset of the first visible item at or below [scrollOffsetPx]. */
    fun findCharOffsetAtY(scrollOffsetPx: Float): Int {
        if (items.isEmpty()) return startCharOffset
        val y = scrollOffsetPx.coerceAtLeast(0f)
        for (item in items) {
            if (item is DrawItem.TextItem && item.rect.bottom > y) {
                return item.sourceStartOffset
            }
        }
        val lastText = items.lastOrNull { it is DrawItem.TextItem } as? DrawItem.TextItem
        return lastText?.sourceStartOffset ?: startCharOffset
    }

    /** Finds the top Y pixel offset matching [targetCharOffsetCp] for scrollToItem restoration. */
    fun findYForCharOffset(targetCharOffsetCp: Int): Int {
        if (items.isEmpty() || targetCharOffsetCp <= 0) return 0
        for (item in items) {
            if (item is DrawItem.TextItem) {
                val endCp = item.sourceStartOffset + item.text.codePointCount(0, item.text.length)
                if (targetCharOffsetCp < endCp) {
                    return item.rect.top.toInt().coerceAtLeast(0)
                }
            }
        }
        return 0
    }
}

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
class EpubLayoutEngine(
    private val shaper: TextShaper,
    private val imageSizeProvider: ((String) -> Pair<Int, Int>?)? = null
) {

    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     */
    /**
     * Lays out a single page (or entire chapter when [ConstraintSpace.isInfiniteHeight]).
     * Deterministic: identical inputs always produce identical [PageFragmentResult].
     * When [lineCache] is provided, each block is line-broken only once across all pages.
     */
    fun layout(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken? = null,
        shouldCancel: () -> Boolean = { false }
    ): PageFragmentResult = layoutInternal(chapterIndex, blocks, space, resume, lineCache = null, startLineIdx = 0, shouldCancel = shouldCancel)

    private fun layoutInternal(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        resume: BreakToken?,
        lineCache: HashMap<Int, List<MeasuredLine>>?,
        startLineIdx: Int,
        shouldCancel: () -> Boolean = { false }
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
            if (shouldCancel()) break
            val block = blocks[bIdx]
            val style = StylePolicy.apply(block.style, block, space.bookContext)
            val isResumedBlock = (bIdx == startBlock && startChar > 0)

            // 1. Forced page break before block (ignored in vertical slice mode)
            if (!space.ignoreBreaksAndOrphans && !isResumedBlock && style.pageBreakBefore && items.isNotEmpty() && !space.isInfiniteHeight) {
                nextToken = BreakToken(bIdx, 0)
                break
            }

            val fontPx = (space.fontSizePx * style.fontSizeScale).coerceIn(10f * space.density, 44f * space.density)
            val lineHeightRatio = when (block) {
                is EpubBlock.Heading -> max(1.2f, space.lineHeightMultiplier * 0.75f)
                is EpubBlock.Preformatted -> StylePolicy.PRE_LINE_HEIGHT
                else -> space.lineHeightMultiplier // Body text & tables ALWAYS follow reader's setting
            }
            val lineHeightPx = fontPx * lineHeightRatio
            val rawMarginTop = if (isResumedBlock) 0f else StylePolicy.clampVerticalMargin(style.marginTopEm * fontPx, fontPx, space.heightPx)
            // Discard top margin at start of page unless forced break
            val collapsedTop = if (items.isEmpty() && !style.pageBreakBefore) 0f
            else max(rawMarginTop, prevMarginBottom)
            val marginBottom = StylePolicy.clampVerticalMargin(style.marginBottomEm * fontPx, fontPx, space.heightPx)
            val (leftMargin, rightMargin) = StylePolicy.clampHorizontalMargins(
                style.marginLeftEm * fontPx,
                style.marginRightEm * fontPx,
                space.widthPx
            )

            // Blank spacer paragraphs (1em tall, discarded at top of page — Section 3.7)
            if (block is EpubBlock.Paragraph && block.isBlankSpacer) {
                if (items.isNotEmpty() || space.isInfiniteHeight) {
                    val spacerH = space.fontSizePx
                    if (space.isInfiniteHeight || y + spacerH <= space.heightPx) {
                        y += spacerH
                    }
                }
                prevMarginBottom = 0f
                continue
            }

            when (block) {
                is EpubBlock.MediaPlaceholder -> {
                    val h = fontPx * 2.4f
                    val totalH = collapsedTop + h
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val boxTop = y + collapsedTop
                    val boxRect = FloatRect(leftMargin, boxTop, space.widthPx - rightMargin, boxTop + h)
                    items += DrawItem.Background(
                        rect = boxRect,
                        colorArgb = applyAlpha(space.themeFgArgb, 0.06f),
                        cornerRadiusPx = 6f * space.density,
                        ink = InkColor.Role(ColorRole.CODE_BACKGROUND)
                    )
                    items += DrawItem.Border(
                        rect = boxRect,
                        colorArgb = applyAlpha(space.themeFgArgb, 0.2f),
                        strokeWidthPx = max(1f, 0.8f * space.density),
                        cornerRadiusPx = 6f * space.density,
                        ink = InkColor.Role(ColorRole.RULE)
                    )
                    val labelW = shaper.measureText(block.label, fontPx * 0.88f, false, false, false, 0f)
                    val lx = leftMargin + ((space.widthPx - leftMargin - rightMargin) - labelW).coerceAtLeast(0f) / 2f
                    val metrics = shaper.fontMetrics(fontPx * 0.88f, false, false, false)
                    val base = boxTop + (h - metrics.lineHeight) / 2f - metrics.ascent
                    items += DrawItem.TextItem(
                        rect = boxRect,
                        text = block.label,
                        x = lx,
                        baseline = base,
                        fontSizePx = fontPx * 0.88f,
                        colorArgb = space.themeFgArgb,
                        bold = false,
                        italic = false,
                        monospace = false,
                        letterSpacingPx = 0f,
                        chapterIndex = chapterIndex,
                        blockId = block.id,
                        sourceStartOffset = block.charOffset,
                        charPositions = computeNaturalPositions(block.label, lx, fontPx * 0.88f, false, false, false, 0f),
                        ink = InkColor.Role(ColorRole.TEXT_SECONDARY)
                    )
                    y = boxTop + h
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ContainerBox -> {
                    val childResume = if (bIdx == startBlock) resume?.childToken else null
                    val padL = style.paddingLeftEm * fontPx
                    val padR = style.paddingRightEm * fontPx
                    val padT = if (childResume != null) 0f else style.paddingTopEm * fontPx
                    val padB = style.paddingBottomEm * fontPx
                    val innerW = (space.widthPx - leftMargin - rightMargin - padL - padR).coerceAtLeast(fontPx * 4f)
                    val boxStartY = y + collapsedTop
                    val availH = if (space.isInfiniteHeight) Float.POSITIVE_INFINITY
                    else (space.heightPx - boxStartY - padT - padB).coerceAtLeast(fontPx * 2f)
                    val subSpace = space.copy(
                        widthPx = innerW,
                        heightPx = availH,
                        ignoreBreaksAndOrphans = space.ignoreBreaksAndOrphans
                    )
                    val subFrag = layoutInternal(chapterIndex, block.children, subSpace, childResume, null, 0, shouldCancel)
                    val boxH = padT + subFrag.usedHeightPx + if (subFrag.nextBreakToken == null) padB else 0f
                    if (!space.isInfiniteHeight && items.isNotEmpty() && boxStartY + boxH > space.heightPx && subFrag.items.isEmpty()) {
                        nextToken = BreakToken(bIdx, 0, childToken = childResume)
                        break
                    }
                    val boxRect = FloatRect(leftMargin, boxStartY, space.widthPx - rightMargin, boxStartY + boxH)
                    val radiusPx = style.borderRadiusEm * fontPx
                    val rawBg = style.backgroundColorArgb
                    if (rawBg != null && ((rawBg ushr 24) and 0xFFL) >= 0x10L) {
                        items += DrawItem.Background(
                            rect = boxRect,
                            colorArgb = rawBg,
                            cornerRadiusPx = radiusPx,
                            ink = InkColor.Book(rawBg)
                        )
                    }
                    if (style.borderStyle != BorderStyle.NONE) {
                        val bw = max(style.borderWidthEm, maxOf(style.borderTopWidthEm, style.borderRightWidthEm, style.borderBottomWidthEm, style.borderLeftWidthEm)) * fontPx
                        val effectiveBw = if (bw > 0f) bw.coerceAtLeast(1f) else 0f
                        if (effectiveBw > 0f) {
                            val bColor = style.borderColorArgb ?: applyAlpha(space.themeFgArgb, 0.25f)
                            val bInk = if (style.borderColorArgb != null) InkColor.Book(style.borderColorArgb) else InkColor.Role(ColorRole.RULE)
                            items += DrawItem.Border(
                                rect = boxRect,
                                colorArgb = bColor,
                                strokeWidthPx = effectiveBw,
                                borderStyle = style.borderStyle,
                                cornerRadiusPx = radiusPx,
                                ink = bInk
                            )
                        }
                    }
                    val dx = leftMargin + padL
                    val dy = boxStartY + padT
                    for (subItem in subFrag.items) {
                        val sr = subItem.rect
                        val shifted = FloatRect(sr.left + dx, sr.top + dy, sr.right + dx, sr.bottom + dy)
                        items += when (subItem) {
                            is DrawItem.Background -> subItem.copy(rect = shifted)
                            is DrawItem.Border -> subItem.copy(rect = shifted)
                            is DrawItem.Decoration -> subItem.copy(rect = shifted)
                            is DrawItem.ImageItem -> subItem.copy(rect = shifted)
                            is DrawItem.ScrollTable -> subItem.copy(rect = shifted)
                            is DrawItem.TextItem -> subItem.copy(
                                rect = shifted,
                                x = subItem.x + dx,
                                baseline = subItem.baseline + dy,
                                charPositions = FloatArray(subItem.charPositions.size) { k -> subItem.charPositions[k] + dx }
                            )
                        }
                    }
                    if (firstOffset < 0 && subFrag.items.isNotEmpty()) firstOffset = subFrag.startCharOffset
                    if (subFrag.items.isNotEmpty()) lastOffset = max(lastOffset, subFrag.endCharOffset)
                    y = boxStartY + boxH
                    prevMarginBottom = if (subFrag.nextBreakToken == null) marginBottom else 0f
                    if (subFrag.nextBreakToken != null) {
                        nextToken = BreakToken(bIdx, 0, childToken = subFrag.nextBreakToken)
                        break
                    }
                }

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
                        strokeWidthPx = ruleH,
                        ink = InkColor.Role(ColorRole.RULE)
                    )
                    y += totalH
                    prevMarginBottom = marginBottom
                }

                is EpubBlock.ImageBlock -> {
                    val availW = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(1f)
                    val intrinsic = imageSizeProvider?.invoke(block.entryPath)
                    val aspect = when {
                        intrinsic != null && intrinsic.first > 0 && intrinsic.second > 0 ->
                            intrinsic.first.toFloat() / intrinsic.second.toFloat()
                        block.aspectHint != null && block.aspectHint > 0f -> block.aspectHint
                        else -> null
                    }
                    // No artificial 48dp/64dp minimum floor: preserve small ornaments/icons, scale down only to fit viewport.
                    val effectiveWidthRatio = block.widthRatio ?: style.maxWidthRatio
                    var targetW = if (effectiveWidthRatio != null) {
                        (availW * effectiveWidthRatio).coerceIn(1f, availW)
                    } else if (intrinsic != null && intrinsic.first > 0) {
                        (intrinsic.first * space.density).coerceIn(1f, availW)
                    } else {
                        availW
                    }
                    val maxImgH = (space.heightPx.takeIf { it.isFinite() } ?: (480f * space.density)) * 0.85f
                    val imgH = if (aspect != null) {
                        val naturalH = targetW / aspect
                        if (naturalH > maxImgH && maxImgH > 0f) {
                            targetW = (maxImgH * aspect).coerceIn(1f, availW)
                            maxImgH
                        } else {
                            naturalH.coerceAtLeast(1f)
                        }
                    } else {
                        (space.heightPx.takeIf { it.isFinite() } ?: (360f * space.density))
                            .let { (it * 0.45f).coerceIn(1f, 360f * space.density) }
                    }
                    val totalH = collapsedTop + imgH
                    if (!space.isInfiniteHeight && items.isNotEmpty() && y + totalH > space.heightPx) {
                        nextToken = BreakToken(bIdx, 0)
                        break
                    }
                    val imgLeft = when {
                        style.marginLeftAuto && style.marginRightAuto && targetW < space.widthPx ->
                            ((space.widthPx - targetW) / 2f).coerceAtLeast(0f)
                        style.marginLeftAuto && targetW < space.widthPx ->
                            (space.widthPx - targetW - rightMargin).coerceAtLeast(0f)
                        style.textAlign == TextAlignMode.CENTER -> leftMargin + (availW - targetW) / 2f
                        style.textAlign == TextAlignMode.END -> space.widthPx - rightMargin - targetW
                        else -> leftMargin
                    }
                    val imgRight = (imgLeft + targetW).coerceAtLeast(imgLeft + 1f)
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

                is EpubBlock.Table -> {
                    val rows = block.rows
                    if (rows.isEmpty()) {
                        startChar = 0
                        continue
                    }
                    val rowStartChars = IntArray(rows.size)
                    var accChars = 0
                    for (rIdx in rows.indices) {
                        rowStartChars[rIdx] = accChars
                        val rowTextLen = rows[rIdx].cells.joinToString("\t") { it.text }.length
                        accChars += rowTextLen + if (rIdx < rows.lastIndex) 1 else 0
                    }
                    val startRow = if (isResumedBlock) {
                        val idx = rowStartChars.indexOfFirst { it >= startChar }
                        if (idx >= 0) idx else rows.size
                    } else 0
                    if (startRow >= rows.size) {
                        startChar = 0
                        continue
                    }

                    val tableWidth = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(fontPx * 6f)
                    // Build grid placement honoring both colspan and rowspan
                    data class PlacedCell(
                        val cell: EpubTableCell,
                        val rowIdx: Int,
                        val col: Int,
                        val colspan: Int,
                        val rowspan: Int,
                        val cIdx: Int
                    )
                    val occupiedGrid = HashSet<Pair<Int, Int>>()
                    val placedByRow = Array(rows.size) { mutableListOf<PlacedCell>() }
                    var maxColCount = 1
                    for (rIdx in rows.indices) {
                        var col = 0
                        rows[rIdx].cells.forEachIndexed { cIdx, cell ->
                            while ((rIdx to col) in occupiedGrid) col++
                            val cSpan = cell.colspan.coerceAtLeast(1)
                            val rSpan = cell.rowspan.coerceAtLeast(1).coerceAtMost(rows.size - rIdx)
                            for (dr in 0 until rSpan) {
                                for (dc in 0 until cSpan) {
                                    occupiedGrid += (rIdx + dr) to (col + dc)
                                }
                            }
                            placedByRow[rIdx] += PlacedCell(cell, rIdx, col, cSpan, rSpan, cIdx)
                            if (col + cSpan > maxColCount) maxColCount = col + cSpan
                            col += cSpan
                        }
                    }
                    val colCount = maxColCount.coerceAtLeast(1)
                    val maxContentW = FloatArray(colCount) { fontPx * 2.5f }
                    for (rIdx in rows.indices) {
                        for (pc in placedByRow[rIdx]) {
                            val cell = pc.cell
                            val w = shaper.measureText(cell.text, fontPx * 0.92f, cell.isHeader || cell.style.bold, cell.style.italic, false, 0f)
                            val perCol = ((w + fontPx * 1.1f) / pc.colspan).coerceAtLeast(fontPx * 2.5f)
                            for (k in pc.col until (pc.col + pc.colspan).coerceAtMost(colCount)) {
                                if (perCol > maxContentW[k]) maxContentW[k] = perCol
                            }
                        }
                    }
                    // Section 3.1: minReadableW = min(maxContentW, 6em); cap single col at 16em when scrolling
                    val minReadableW = FloatArray(colCount) { i -> min(maxContentW[i], fontPx * 6f) }
                    val sumMax = maxContentW.sum()
                    val sumMin = minReadableW.sum()
                    val needsScroll = sumMin > tableWidth
                    val colWidths = when {
                        sumMax <= tableWidth && sumMax > 0f -> {
                            val scale = tableWidth / sumMax
                            FloatArray(colCount) { i -> maxContentW[i] * scale }
                        }
                        !needsScroll && sumMin > 0f -> {
                            val extra = (tableWidth - sumMin).coerceAtLeast(0f)
                            val diffs = FloatArray(colCount) { i -> (maxContentW[i] - minReadableW[i]).coerceAtLeast(0f) }
                            val diffSum = diffs.sum().coerceAtLeast(1f)
                            FloatArray(colCount) { i -> minReadableW[i] + extra * (diffs[i] / diffSum) }
                        }
                        else -> {
                            FloatArray(colCount) { i -> maxContentW[i].coerceIn(fontPx * 3f, fontPx * 16f) }
                        }
                    }
                    val renderedTableW = if (needsScroll) colWidths.sum() else tableWidth
                    val tableItems = if (needsScroll) mutableListOf<DrawItem>() else items
                    val tableOriginX = if (needsScroll) 0f else leftMargin

                    val cellFontPx = (fontPx * 0.92f).coerceAtLeast(10f * space.density)
                    val cellLineH = cellFontPx * space.lineHeightMultiplier
                    val cellPadH = cellFontPx * 0.45f
                    val cellPadV = cellFontPx * 0.35f
                    val borderColor = applyAlpha(space.themeFgArgb, 0.24f)
                    val headerBg = applyAlpha(space.themeFgArgb, 0.07f)
                    val stripeBg = applyAlpha(space.themeFgArgb, 0.03f)
                    val borderW = max(1f * space.density * 0.7f, 1f)
                    val metrics = shaper.fontMetrics(cellFontPx, false, false, false)
                    val baselineOffset = (cellLineH - metrics.lineHeight) / 2f - metrics.ascent

                    var curY = y + collapsedTop
                    val tableStartY = curY
                    var emittedAnyRow = false

                    // Optional caption before first row
                    if (!isResumedBlock && !block.caption.isNullOrBlank()) {
                        val capLines = breakLinesCLREQ(
                            text = block.caption,
                            maxLineWidthPx = tableWidth,
                            firstLineIndentPx = 0f,
                            fontSizePx = cellFontPx,
                            bold = true,
                            italic = false,
                            monospace = false,
                            letterSpacingPx = 0f
                        )
                        val capH = capLines.size * cellLineH + cellPadV
                        if (!space.isInfiniteHeight && items.isNotEmpty() && curY + capH > space.heightPx) {
                            nextToken = BreakToken(bIdx, 0)
                            break
                        }
                        for (cl in capLines) {
                            val cp = computeNaturalPositions(cl.text, leftMargin, cellFontPx, true, false, false, 0f)
                            items += DrawItem.TextItem(
                                rect = FloatRect(leftMargin, curY, leftMargin + tableWidth, curY + cellLineH),
                                text = cl.text,
                                x = leftMargin,
                                baseline = curY + baselineOffset,
                                fontSizePx = cellFontPx,
                                colorArgb = space.themeFgArgb,
                                bold = true,
                                italic = false,
                                monospace = false,
                                letterSpacingPx = 0f,
                                chapterIndex = chapterIndex,
                                blockId = block.id,
                                sourceStartOffset = block.charOffset,
                                charPositions = cp,
                                ink = InkColor.Role(ColorRole.TEXT)
                            )
                            curY += cellLineH
                        }
                        curY += cellPadV
                    }

                    var pausedAtRow = -1
                    for (rIdx in startRow until rows.size) {
                        val row = rows[rIdx]
                        val placedCells = placedByRow[rIdx]
                        val cellLinesList = ArrayList<List<MeasuredLine>>(placedCells.size)
                        val cellSubFragments = ArrayList<PageFragmentResult?>(placedCells.size)
                        val cellXList = FloatArray(placedCells.size)
                        val cellWList = FloatArray(placedCells.size)
                        var maxRowH = cellLineH + cellPadV * 2f

                        placedCells.forEachIndexed { listIdx, pc ->
                            val cell = pc.cell
                            var cellX = tableOriginX
                            for (k in 0 until pc.col.coerceAtMost(colCount)) cellX += colWidths[k]
                            var cellW = 0f
                            for (k in pc.col until (pc.col + pc.colspan).coerceAtMost(colCount)) cellW += colWidths[k]
                            cellW = cellW.coerceAtLeast(cellFontPx * 2f)
                            cellXList[listIdx] = cellX
                            cellWList[listIdx] = cellW
                            val innerW = (cellW - cellPadH * 2f).coerceAtLeast(cellFontPx)

                            if (cell.blocks.isNotEmpty() && cell.blocks.any { it !is EpubBlock.Paragraph }) {
                                // Recursive layout for cells containing images, nested tables, lists, headings
                                val subSpace = space.copy(
                                    widthPx = innerW,
                                    heightPx = Float.POSITIVE_INFINITY,
                                    fontSizePx = cellFontPx,
                                    lineHeightMultiplier = space.lineHeightMultiplier
                                )
                                val subFrag = layoutInternal(chapterIndex, cell.blocks, subSpace, null, null, 0, shouldCancel)
                                cellSubFragments += subFrag
                                cellLinesList.add(emptyList())
                                val subH = (subFrag.usedHeightPx + cellPadV * 2f).coerceAtLeast(cellLineH + cellPadV * 2f)
                                if (pc.rowspan == 1 && subH > maxRowH) maxRowH = subH
                            } else {
                                cellSubFragments += null
                                val cBold = cell.isHeader || cell.style.bold
                                val cLines = if (cell.text.isNotEmpty()) {
                                    breakLinesCLREQ(
                                        text = cell.text,
                                        maxLineWidthPx = innerW,
                                        firstLineIndentPx = 0f,
                                        fontSizePx = cellFontPx,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        spans = cell.spans,
                                        baseStyle = cell.style.copy(bold = cBold)
                                    )
                                } else emptyList()
                                cellLinesList.add(cLines)
                                val textH = cLines.size.coerceAtLeast(1) * cellLineH + cellPadV * 2f
                                if (pc.rowspan == 1 && textH > maxRowH) maxRowH = textH
                            }
                        }

                        val rowH = maxRowH
                        // Fix Bug #6: ensure forward progress even if caption + first row exceeds page height.
                        if (!space.isInfiniteHeight && emittedAnyRow && curY + rowH > space.heightPx) {
                            pausedAtRow = rIdx
                            break
                        } else if (!space.isInfiniteHeight && !emittedAnyRow && items.isNotEmpty() && curY + rowH > space.heightPx) {
                            if (startRow > 0 || (block.caption.isNullOrBlank())) {
                                pausedAtRow = rIdx
                                break
                            }
                            // Force at least the first row on this page when caption + first row > page height
                        }

                        // Row background (header or subtle zebra stripe)
                        val bg = when {
                            row.isHeader || row.cells.all { it.isHeader } -> headerBg
                            rIdx % 2 == 1 -> stripeBg
                            else -> null
                        }
                        if (bg != null) {
                            tableItems += DrawItem.Background(
                                rect = FloatRect(tableOriginX, curY, tableOriginX + renderedTableW, curY + rowH),
                                colorArgb = bg,
                                ink = InkColor.Role(ColorRole.TABLE_HEADER)
                            )
                        }

                        // Cell content & vertical borders
                        var cellTextOffset = rowStartChars[rIdx]
                        placedCells.forEachIndexed { listIdx, pc ->
                            val cell = pc.cell
                            val cx = cellXList[listIdx]
                            val cw = cellWList[listIdx]
                            val subFrag = cellSubFragments[listIdx]
                            if (subFrag != null) {
                                val dx = cx + cellPadH
                                val dy = curY + cellPadV
                                for (subItem in subFrag.items) {
                                    val sr = subItem.rect
                                    val shiftedRect = FloatRect(sr.left + dx, sr.top + dy, sr.right + dx, sr.bottom + dy)
                                    tableItems += when (subItem) {
                                        is DrawItem.Background -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.Border -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.Decoration -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.ImageItem -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.ScrollTable -> subItem.copy(rect = shiftedRect)
                                        is DrawItem.TextItem -> subItem.copy(
                                            rect = shiftedRect,
                                            x = subItem.x + dx,
                                            baseline = subItem.baseline + dy,
                                            charPositions = FloatArray(subItem.charPositions.size) { k -> subItem.charPositions[k] + dx }
                                        )
                                    }
                                }
                            } else {
                                val cLines = cellLinesList[listIdx]
                                val cBold = cell.isHeader || cell.style.bold
                                val cColor = CssStylesheet.adaptColorForTheme(cell.style.colorArgb, space.themeFgArgb, space.themeBgArgb) ?: space.themeFgArgb
                                var ly = curY + cellPadV
                                for (line in cLines) {
                                    val lSpans = sliceSpans(cell.spans, line.startChar, line.endChar, space.themeFgArgb, space.themeBgArgb)
                                    val lx = when (cell.style.textAlign) {
                                        TextAlignMode.CENTER -> cx + cellPadH + ((cw - cellPadH * 2f) - line.widthPx).coerceAtLeast(0f) / 2f
                                        TextAlignMode.END -> cx + cw - cellPadH - line.widthPx
                                        else -> cx + cellPadH
                                    }
                                    val cp = computeNaturalPositions(
                                        text = line.text,
                                        startX = lx,
                                        fontSizePx = cellFontPx,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        compressLastPunct = line.endsWithCompressedPunct,
                                        spans = lSpans,
                                        baseStyle = cell.style.copy(bold = cBold)
                                    )
                                    val cInk: InkColor = cell.style.colorArgb?.let {
                                        if (StylePolicy.isNearBlack(it)) InkColor.Role(ColorRole.TEXT)
                                        else InkColor.Book(it, cell.style.backgroundColorArgb)
                                    } ?: InkColor.Role(ColorRole.TEXT)
                                    tableItems += DrawItem.TextItem(
                                        rect = FloatRect(cx, ly, cx + cw, ly + cellLineH),
                                        text = line.text,
                                        x = lx,
                                        baseline = ly + baselineOffset,
                                        fontSizePx = cellFontPx,
                                        colorArgb = cColor,
                                        bold = cBold,
                                        italic = cell.style.italic,
                                        monospace = cell.style.monospace,
                                        letterSpacingPx = 0f,
                                        chapterIndex = chapterIndex,
                                        blockId = block.id,
                                        sourceStartOffset = block.charOffset + cellTextOffset + line.startChar,
                                        charPositions = cp,
                                        spans = lSpans,
                                        ink = cInk
                                    )
                                    ly += cellLineH
                                }
                            }
                            if (pc.col > 0) {
                                tableItems += DrawItem.Border(
                                    rect = FloatRect(cx, curY, cx + borderW, curY + rowH),
                                    colorArgb = borderColor,
                                    strokeWidthPx = borderW,
                                    ink = InkColor.Role(ColorRole.RULE)
                                )
                            }
                            cellTextOffset += cell.text.length + 1
                        }

                        // Horizontal row bottom border
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, curY + rowH - borderW, tableOriginX + renderedTableW, curY + rowH),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        if (firstOffset < 0) firstOffset = block.charOffset + rowStartChars[rIdx]
                        lastOffset = max(lastOffset, block.charOffset + rowStartChars[rIdx])
                        curY += rowH
                        emittedAnyRow = true
                    }

                    // Outer table border (top/left/right)
                    if (emittedAnyRow) {
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, tableStartY, tableOriginX + renderedTableW, tableStartY + borderW),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX, tableStartY, tableOriginX + borderW, curY),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        tableItems += DrawItem.Border(
                            rect = FloatRect(tableOriginX + renderedTableW - borderW, tableStartY, tableOriginX + renderedTableW, curY),
                            colorArgb = borderColor,
                            strokeWidthPx = borderW,
                            ink = InkColor.Role(ColorRole.RULE)
                        )
                        if (needsScroll) {
                            val localItems = tableItems.map { ti ->
                                val r = ti.rect
                                val lr = FloatRect(r.left, r.top - tableStartY, r.right, r.bottom - tableStartY)
                                when (ti) {
                                    is DrawItem.Background -> ti.copy(rect = lr)
                                    is DrawItem.Border -> ti.copy(rect = lr)
                                    is DrawItem.Decoration -> ti.copy(rect = lr)
                                    is DrawItem.ImageItem -> ti.copy(rect = lr)
                                    is DrawItem.ScrollTable -> ti.copy(rect = lr)
                                    is DrawItem.TextItem -> ti.copy(
                                        rect = lr,
                                        baseline = ti.baseline - tableStartY
                                    )
                                }
                            }
                            items += DrawItem.ScrollTable(
                                rect = FloatRect(leftMargin, tableStartY, leftMargin + tableWidth, curY),
                                contentWidth = renderedTableW,
                                items = localItems,
                                tableBlockId = block.id,
                                startRow = startRow
                            )
                        }
                    }

                    y = curY
                    prevMarginBottom = marginBottom
                    if (pausedAtRow >= 0) {
                        nextToken = BreakToken(bIdx, rowStartChars[pausedAtRow])
                        break
                    }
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

                    val rawBoxAvailW = (space.widthPx - leftMargin - rightMargin).coerceAtLeast(fontPx * 4f)
                    val boxWidth = style.maxWidthRatio?.let { (space.widthPx * it).coerceIn(fontPx * 4f, rawBoxAvailW) } ?: rawBoxAvailW
                    val boxLeft = when {
                        style.marginLeftAuto && style.marginRightAuto && boxWidth < space.widthPx ->
                            ((space.widthPx - boxWidth) / 2f).coerceAtLeast(0f)
                        style.marginLeftAuto && boxWidth < space.widthPx ->
                            (space.widthPx - boxWidth - rightMargin).coerceAtLeast(0f)
                        else -> leftMargin
                    }
                    val boxRight = (boxLeft + boxWidth).coerceAtMost(space.widthPx)

                    val quoteBarPad = if (block is EpubBlock.BlockQuote) 12f * space.density else 0f
                    val padLeft = if (style.paddingLeftEm > 0f) style.paddingLeftEm * fontPx
                        else if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val padRight = if (style.paddingRightEm > 0f) style.paddingRightEm * fontPx
                        else if (block is EpubBlock.Preformatted) 12f * space.density else 0f
                    val padTop = if (style.paddingTopEm > 0f) style.paddingTopEm * fontPx
                        else if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val padBottom = if (style.paddingBottomEm > 0f) style.paddingBottomEm * fontPx
                        else if (block is EpubBlock.Preformatted) 10f * space.density else 0f
                    val prePadV = padTop
                    val markerReserve = if (block is EpubBlock.ListItem && block.marker.isNotEmpty()) fontPx * 1.45f else 0f
                    val isHangingIndent = style.textIndentEm < 0f && block !is EpubBlock.ListItem
                    val hangingIndentPx = if (isHangingIndent) (-style.textIndentEm).coerceAtMost(4f) * fontPx else 0f
                    val contentLeft = boxLeft + quoteBarPad + padLeft + markerReserve
                    val contentWidth = (boxRight - contentLeft - padRight)
                        .coerceAtLeast(fontPx * 4f)
                    val firstIndentPx = if (!isResumedBlock && style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val letterSpacingPx = style.letterSpacingEm * fontPx
                    val isMono = style.monospace || block is EpubBlock.Preformatted
                    val metrics = shaper.fontMetrics(fontPx, style.bold, style.italic, isMono)

                    val fullFirstIndentPx = if (style.textIndentEm > 0f && block !is EpubBlock.ListItem) {
                        style.textIndentEm * fontPx
                    } else 0f
                    val allBlockSpans = blockSpans(block)
                    val allBlockLines = if (lineCache != null) {
                        lineCache.getOrPut(bIdx) {
                            breakLinesCLREQ(
                                text = fullText,
                                maxLineWidthPx = contentWidth,
                                firstLineIndentPx = fullFirstIndentPx,
                                fontSizePx = fontPx,
                                bold = style.bold,
                                italic = style.italic,
                                monospace = isMono,
                                letterSpacingPx = letterSpacingPx,
                                spans = allBlockSpans,
                                baseStyle = style
                            )
                        }
                    } else null
                    val cachedSliceStart = if (allBlockLines != null && bIdx == startBlock) {
                        if (startLineIdx > 0) startLineIdx
                        else allBlockLines.indexOfFirst { it.endChar > startChar }.let { if (it < 0) allBlockLines.size else it }
                    } else 0
                    val lines = if (allBlockLines != null) {
                        if (cachedSliceStart >= allBlockLines.size) emptyList()
                        else allBlockLines.subList(cachedSliceStart, allBlockLines.size)
                    } else {
                        val subSpans = sliceSpans(allBlockSpans, startChar, fullText.length, space.themeFgArgb, space.themeBgArgb)
                        breakLinesCLREQ(
                            text = fullText.substring(startChar),
                            maxLineWidthPx = contentWidth,
                            firstLineIndentPx = firstIndentPx,
                            fontSizePx = fontPx,
                            bold = style.bold,
                            italic = style.italic,
                            monospace = isMono,
                            letterSpacingPx = letterSpacingPx,
                            spans = subSpans,
                            baseStyle = style
                        )
                    }
                    val lineOffsetBase = if (allBlockLines != null) 0 else startChar
                    if (lines.isEmpty()) {
                        startChar = 0
                        continue
                    }

                    val availableH = space.heightPx - y - collapsedTop - padTop - padBottom
                    val maxLinesFit = if (space.isInfiniteHeight) {
                        lines.size
                    } else {
                        (availableH / lineHeightPx).toInt()
                    }

                    // Heading keep-with-next: avoid stranding heading at bottom of page without body lines
                    if (!space.ignoreBreaksAndOrphans && !space.isInfiniteHeight && block is EpubBlock.Heading && items.isNotEmpty() && lines.size <= 3) {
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
                    } else if (space.ignoreBreaksAndOrphans) {
                        linesToPlace = maxLinesFit.coerceAtLeast(1)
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
                    val blockBottom = blockTop + blockTextHeight + padTop + padBottom
                    val radiusPx = if (style.borderRadiusEm > 0f) {
                        (style.borderRadiusEm * fontPx).coerceIn(0f, 16f * space.density)
                    } else if (block is EpubBlock.Preformatted) {
                        6f * space.density
                    } else 0f

                    // Optional block background (preformatted or CSS background; transparentize light bg in dark theme)
                    val rawBg = style.backgroundColorArgb
                    val resolvedBg = when {
                        block is EpubBlock.Preformatted -> applyAlpha(space.themeFgArgb, 0.06f)
                        rawBg != null && isDarkBg && isLightColor(rawBg) -> null
                        else -> rawBg
                    }
                    if (resolvedBg != null) {
                        val bgInk = if (block is EpubBlock.Preformatted) {
                            InkColor.Role(ColorRole.CODE_BACKGROUND)
                        } else {
                            InkColor.Book(resolvedBg)
                        }
                        items += DrawItem.Background(
                            rect = FloatRect(boxLeft, blockTop, boxRight, blockBottom),
                            colorArgb = resolvedBg,
                            cornerRadiusPx = radiusPx,
                            ink = bgInk
                        )
                    }

                    // Blockquote left bar(s), supporting nested quote depth
                    if (block is EpubBlock.BlockQuote) {
                        val depth = style.quoteDepth.coerceIn(1, 4)
                        val barW = 3f * space.density
                        val barStep = 7f * space.density
                        for (d in 0 until depth) {
                            val bx = (boxLeft - d * barStep).coerceAtLeast(0f)
                            items += DrawItem.Border(
                                rect = FloatRect(bx, blockTop + 2f * space.density, bx + barW, blockBottom - 2f * space.density),
                                colorArgb = applyAlpha(space.themeFgArgb, 0.25f),
                                strokeWidthPx = barW
                            )
                        }
                    }

                    // Optional CSS block border (per-side widths, colors, style, and corner radius)
                    if (style.borderStyle != BorderStyle.NONE && block !is EpubBlock.BlockQuote) {
                        val fallbackColor = CssStylesheet.adaptColorForTheme(style.borderColorArgb, space.themeFgArgb, space.themeBgArgb)
                            ?: applyAlpha(space.themeFgArgb, 0.25f)
                        val topW = if (style.borderTopWidthEm > 0f) style.borderTopWidthEm else style.borderWidthEm
                        val rightW = if (style.borderRightWidthEm > 0f) style.borderRightWidthEm else style.borderWidthEm
                        val bottomW = if (style.borderBottomWidthEm > 0f) style.borderBottomWidthEm else style.borderWidthEm
                        val leftW = if (style.borderLeftWidthEm > 0f) style.borderLeftWidthEm else style.borderWidthEm
                        val topC = CssStylesheet.adaptColorForTheme(style.borderTopColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val rightC = CssStylesheet.adaptColorForTheme(style.borderRightColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val bottomC = CssStylesheet.adaptColorForTheme(style.borderBottomColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor
                        val leftC = CssStylesheet.adaptColorForTheme(style.borderLeftColorArgb, space.themeFgArgb, space.themeBgArgb) ?: fallbackColor

                        val allSidesSame = topW > 0f && topW == rightW && topW == bottomW && topW == leftW &&
                            topC == rightC && topC == bottomC && topC == leftC && radiusPx > 0f
                        if (allSidesSame) {
                            val bw = (topW * fontPx).coerceIn(1f, 6f * space.density)
                            items += DrawItem.Border(
                                rect = FloatRect(boxLeft, blockTop, boxRight, blockBottom),
                                colorArgb = topC,
                                strokeWidthPx = bw,
                                borderStyle = style.borderStyle,
                                cornerRadiusPx = radiusPx
                            )
                        } else {
                            if (topW > 0f) {
                                val bw = (topW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockTop, boxRight, blockTop + bw), topC, bw, style.borderStyle)
                            }
                            if (bottomW > 0f) {
                                val bw = (bottomW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockBottom - bw, boxRight, blockBottom), bottomC, bw, style.borderStyle)
                            }
                            if (leftW > 0f) {
                                val bw = (leftW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxLeft, blockTop, boxLeft + bw, blockBottom), leftC, bw, style.borderStyle)
                            }
                            if (rightW > 0f) {
                                val bw = (rightW * fontPx).coerceIn(1f, 6f * space.density)
                                items += DrawItem.Border(FloatRect(boxRight - bw, blockTop, boxRight, blockBottom), rightC, bw, style.borderStyle)
                            }
                        }
                    }

                    val blockInk: InkColor = when {
                        style.colorArgb != null -> InkColor.Book(style.colorArgb, on = style.backgroundColorArgb)
                        block is EpubBlock.BlockQuote -> InkColor.Role(ColorRole.TEXT_SECONDARY)
                        else -> InkColor.Role(ColorRole.TEXT)
                    }
                    val blockAlpha = (if (block is EpubBlock.BlockQuote) 0.88f else 1f) * style.opacity.coerceIn(0.05f, 1f)
                    val adaptedFg = CssStylesheet.adaptColorForTheme(
                        style.colorArgb,
                        space.themeFgArgb,
                        space.themeBgArgb
                    ) ?: space.themeFgArgb
                    val baseTextColor = if (block is EpubBlock.BlockQuote) applyAlpha(adaptedFg, 0.85f) else adaptedFg
                    val textColor = if (style.opacity < 0.999f) applyAlpha(baseTextColor, style.opacity) else baseTextColor

                    var curY = blockTop + prePadV
                    val baselineOffset = (lineHeightPx - metrics.lineHeight) / 2f - metrics.ascent
                    var cpCursorUtf16 = 0
                    var cpCursorOffset = 0

                    for (lIdx in 0 until linesToPlace) {
                        val line = lines[lIdx]
                        val isFirstLine = (lIdx == 0 && !isResumedBlock)
                        val lineIndent = when {
                            isHangingIndent -> if (isFirstLine) 0f else hangingIndentPx
                            isFirstLine -> firstIndentPx
                            else -> 0f
                        }
                        val availableLineW = (contentWidth - lineIndent).coerceAtLeast(fontPx * 2f)
                        val startX: Float
                        val charPositions: FloatArray

                        val absLineStartForPos = lineOffsetBase + line.startChar
                        val absLineEndForPos = lineOffsetBase + line.endChar
                        val posSpans = sliceSpans(allBlockSpans, absLineStartForPos, absLineEndForPos, space.themeFgArgb, space.themeBgArgb)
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
                                compressLastPunct = line.endsWithCompressedPunct,
                                spans = posSpans,
                                baseStyle = style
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
                                compressLastPunct = line.endsWithCompressedPunct,
                                spans = posSpans,
                                baseStyle = style
                            )
                        }

                        // List item marker drawn before first line
                        if (block is EpubBlock.ListItem && isFirstLine && block.marker.isNotEmpty()) {
                            val markerX = boxLeft + quoteBarPad + padLeft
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
                                charPositions = markerPositions,
                                ink = blockInk
                            )
                        }

                        val absLineStart = lineOffsetBase + line.startChar
                        val absLineEnd = lineOffsetBase + line.endChar
                        val clampedLineStart = absLineStart.coerceIn(0, fullText.length)
                        if (clampedLineStart > cpCursorUtf16) {
                            cpCursorOffset += fullText.codePointCount(cpCursorUtf16, clampedLineStart)
                            cpCursorUtf16 = clampedLineStart
                        } else if (clampedLineStart < cpCursorUtf16) {
                            cpCursorOffset = fullText.codePointCount(0, clampedLineStart)
                            cpCursorUtf16 = clampedLineStart
                        }
                        val sourceOffset = block.charOffset + cpCursorOffset
                        if (firstOffset < 0) firstOffset = sourceOffset
                        lastOffset = sourceOffset + line.text.codePointCount(0, line.text.length)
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
                            underline = style.underline,
                            strikethrough = style.strikethrough,
                            spans = lineSpans,
                            isCompressedEndPunct = line.endsWithCompressedPunct,
                            isJustified = shouldJustify,
                            smallCaps = style.smallCaps,
                            textTransform = style.textTransform,
                            ink = blockInk,
                            alpha = blockAlpha
                        )
                        curY += lineHeightPx
                    }

                    y = blockBottom
                    prevMarginBottom = marginBottom

                    if (linesToPlace < lines.size) {
                        val resumeChar = lineOffsetBase + lines[linesToPlace].startChar
                        nextToken = BreakToken(bIdx, resumeChar)
                        break
                    }

                    if (!space.ignoreBreaksAndOrphans && !space.isInfiniteHeight && style.pageBreakAfter && bIdx + 1 < blocks.size) {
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

    /**
     * Paginates an entire chapter into a deterministic page table.
     * - No hard 2000-page cap (only cycle / non-progress protection).
     * - Breaks each paragraph into lines once via [lineCache] (O(n) instead of O(n²)).
     * - Checks [shouldCancel] on every page boundary so stale jobs stop immediately.
     */
    /** Returns true iff break token [n] is strictly after [o], recursing into [BreakToken.childToken]. */
    private fun isAfter(n: BreakToken, o: BreakToken): Boolean {
        if (n.blockIndex != o.blockIndex) return n.blockIndex > o.blockIndex
        if (n.charIndex != o.charIndex) return n.charIndex > o.charIndex
        val nc = n.childToken ?: return false
        val oc = o.childToken ?: return true
        return isAfter(nc, oc)
    }

    fun paginateChapter(
        chapterIndex: Int,
        blocks: List<EpubBlock>,
        space: ConstraintSpace,
        shouldCancel: () -> Boolean = { false }
    ): ChapterLayoutTable {
        val pages = mutableListOf<PageFragmentResult>()
        val tokens = mutableListOf<BreakToken>()
        val lineCache = HashMap<Int, List<MeasuredLine>>(blocks.size)
        var token: BreakToken? = BreakToken(0, 0)
        while (token != null && !shouldCancel()) {
            tokens += token
            val startLine = if (lineCache.containsKey(token.blockIndex)) {
                val cached = lineCache[token.blockIndex].orEmpty()
                val idx = cached.indexOfFirst { it.startChar >= token.charIndex }
                if (idx >= 0) idx else cached.size
            } else 0
            val page = layoutInternal(chapterIndex, blocks, space, token, lineCache, startLine, shouldCancel)
            pages += page
            val next = page.nextBreakToken
            if (next == null || next == token) break
            // Strict recursive forward-progress guard (handles ContainerBox childToken)
            if (!isAfter(next, token)) break
            token = next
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
    private data class RunStyle(
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val fontScale: Float
    )

    private fun runStyleAt(spans: List<InlineSpan>, index: Int, bold: Boolean, italic: Boolean, mono: Boolean): RunStyle {
        var b = bold
        var it = italic
        var m = mono
        var scale = 1f
        for (s in spans) {
            if (index in s.start until s.end) {
                if (s.bold) b = true
                if (s.italic) it = true
                if (s.monospace) m = true
                if (s.superscript || s.subscript) scale = minOf(scale, 0.72f)
                else if (s.fontScale != 1f) scale = s.fontScale
            }
        }
        return RunStyle(b, it, m, scale)
    }

    private fun measureCharWidthsWithSpans(
        text: String,
        spans: List<InlineSpan>,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float
    ): FloatArray {
        if (spans.isEmpty() || text.isEmpty()) {
            return shaper.measureCharWidths(text, fontSizePx, bold, italic, monospace, letterSpacingPx)
        }
        val out = FloatArray(text.length)
        var i = 0
        while (i < text.length) {
            val st = runStyleAt(spans, i, bold, italic, monospace)
            var j = i + Character.charCount(text.codePointAt(i))
            while (j < text.length && runStyleAt(spans, j, bold, italic, monospace) == st) {
                j += Character.charCount(text.codePointAt(j))
            }
            val w = shaper.measureCharWidths(
                text.substring(i, j),
                fontSizePx * st.fontScale,
                st.bold,
                st.italic,
                st.mono,
                letterSpacingPx
            )
            // Fix Bug #2: replace U+FFFC glyph width with actual inline image width
            for (k in 0 until w.size) {
                val absIdx = i + k
                if (text[absIdx] == '\uFFFC') {
                    val imgSpan = spans.firstOrNull { absIdx in it.start until it.end && it.inlineImagePath != null }
                    if (imgSpan != null) {
                        val imgH = (imgSpan.imageHeightEm ?: 1f) * fontSizePx
                        val intrinsic = imgSpan.inlineImagePath?.let { path -> imageSizeProvider?.invoke(path) }
                        val intrinsicAspect = intrinsic?.takeIf { it.first > 0 && it.second > 0 }
                            ?.let { (it.first.toFloat() / it.second.toFloat()).coerceIn(0.25f, 4f) }
                        val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f }
                            ?: intrinsicAspect ?: 1f
                        val imgW = imgSpan.imageWidthEm?.let { it * fontSizePx } ?: (imgH * aspect)
                        w[k] = imgW.coerceAtLeast(fontSizePx * 0.5f)
                    }
                }
            }
            System.arraycopy(w, 0, out, i, w.size)
            i = j
        }
        return out
    }

    private fun breakLinesCLREQ(
        text: String,
        maxLineWidthPx: Float,
        firstLineIndentPx: Float,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        letterSpacingPx: Float,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): List<MeasuredLine> {
        val lines = mutableListOf<MeasuredLine>()
        // Character boundaries protect grapheme clusters; Latin word boundaries are selected
        // explicitly below so a locale iterator cannot pull a whole word back unnecessarily.
        val charBreakIterator = BreakIterator.getCharacterInstance(Locale.ROOT).apply { setText(text) }
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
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
                // Avoid splitting surrogate pairs or grapheme clusters (combining marks / emoji ZWJ sequences)
                if (Character.isLowSurrogate(text[end])) end--
                if (!charBreakIterator.isBoundary(end)) {
                    val prevGrapheme = charBreakIterator.preceding(end)
                    if (prevGrapheme > start) end = prevGrapheme
                }
                // Prefer the last actual word boundary on this line. If the first word itself
                // is wider than the viewport, fall back to a grapheme boundary rather than
                // producing an empty line or looping forever.
                if (end < len && end > start &&
                    isAsciiWordChar(text[end - 1]) && isAsciiWordChar(text[end])
                ) {
                    var lastWordBoundary = -1
                    var scan = start
                    while (scan < end) {
                        val cp = text.codePointAt(scan)
                        val next = scan + Character.charCount(cp)
                        if (Character.isWhitespace(cp) || cp == '-'.code || cp == '/'.code ||
                            cp == 0x2010 || cp == 0x2013 || cp == 0x00AD
                        ) {
                            lastWordBoundary = next
                        }
                        scan = next
                    }
                    if (lastWordBoundary > start) end = lastWordBoundary
                }
                // Do not carry a wrapped line's trailing spaces to the next line as leading
                // indentation; keep their source offsets attached to the preceding line.
                while (end < len) {
                    val cp = text.codePointAt(end)
                    if (!Character.isWhitespace(cp) || cp == '\n'.code || cp == '\r'.code) break
                    end += Character.charCount(cp)
                }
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
        compressLastPunct: Boolean = false,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): FloatArray {
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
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
        compressLastPunct: Boolean = false,
        spans: List<InlineSpan> = emptyList(),
        baseStyle: BlockStyle? = null
    ): FloatArray {
        val transformedText = applyTextTransformForLayout(text, baseStyle?.textTransform, baseStyle?.smallCaps == true)
        val widths = measureCharWidthsWithSpans(transformedText, spans, fontSizePx, bold, italic, monospace, letterSpacingPx)
        if (compressLastPunct && text.isNotEmpty() && text.last() in COMPRESSIBLE_END_PUNCT) {
            val lastIdx = text.lastIndex
            widths[lastIdx] = (widths[lastIdx] - fontSizePx * 0.5f).coerceAtLeast(fontSizePx * 0.25f)
        }
        var naturalW = 0f
        for (w in widths) naturalW += w
        val extra = (targetWidth - naturalW).coerceAtLeast(0f)

        // Only distribute extra justify space at word spaces and CJK boundaries —
        // NEVER stretch spacing inside Latin/ASCII words or inside grapheme clusters.
        val spaceIndices = mutableListOf<Int>()
        val cjkBoundaryIndices = HashSet<Int>()
        for (i in 0 until text.lastIndex) {
            val cur = text[i]
            val nxt = text[i + 1]
            if (cur == ' ') {
                spaceIndices += i
            } else if (!isAsciiWordChar(cur) || !isAsciiWordChar(nxt)) {
                val curCp = text.codePointAt(i)
                val isSurrogateMiddle = Character.isHighSurrogate(cur) && Character.isLowSurrogate(nxt)
                val isCombiningNext = Character.getType(text.codePointAt(i + 1)).let {
                    it == Character.NON_SPACING_MARK.toInt() || it == Character.COMBINING_SPACING_MARK.toInt()
                }
                if (!isSurrogateMiddle && !isCombiningNext && (curCp >= 0x2E80 || text.codePointAt(i + 1) >= 0x2E80)) {
                    cjkBoundaryIndices += i
                }
            }
        }

        val perSpaceExtra = if (spaceIndices.isNotEmpty()) {
            (extra * 0.65f / spaceIndices.size).coerceAtMost(fontSizePx * 0.45f)
        } else 0f
        val remainingExtra = (extra - perSpaceExtra * spaceIndices.size).coerceAtLeast(0f)
        val perCjkGapExtra = if (cjkBoundaryIndices.isNotEmpty()) {
            remainingExtra / cjkBoundaryIndices.size
        } else 0f

        val pos = FloatArray(text.length + 1)
        var x = startX
        for (i in text.indices) {
            pos[i] = x
            x += widths[i]
            if (i < text.lastIndex) {
                if (text[i] == ' ') x += perSpaceExtra
                if (i in cjkBoundaryIndices) x += perCjkGapExtra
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
        @Suppress("UNUSED_PARAMETER") themeFgArgb: Long,
        @Suppress("UNUSED_PARAMETER") themeBgArgb: Long
    ): List<InlineSpan> {
        if (spans.isEmpty() || lineEnd <= lineStart) return emptyList()
        return spans.mapNotNull { span ->
            val ovStart = maxOf(span.start, lineStart)
            val ovEnd = minOf(span.end, lineEnd)
            if (ovEnd <= ovStart) return@mapNotNull null
            // Keep raw book color in span so theme changes repaint via ReaderPalette without re-layout.
            span.copy(
                start = ovStart - lineStart,
                end = ovEnd - lineStart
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

    private fun isAsciiWordChar(ch: Char): Boolean =
        ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '\'' || ch == '-'

    companion object {
        private val COMPRESSIBLE_END_PUNCT = setOf('，', '。', '、', '；', '：', '）', '」', '』', '】', '》', '〉', '”', '’')

        /** Shared text-transform helper so layout measurement and Canvas drawing use identical characters. */
        internal fun applyTextTransformForLayout(text: String, textTransform: String?, smallCaps: Boolean): String {
            if (text.isEmpty()) return text
            val transformed = when (textTransform?.lowercase(Locale.ROOT)) {
                "uppercase" -> text.uppercase(Locale.ROOT)
                "lowercase" -> text.lowercase(Locale.ROOT)
                "capitalize" -> text.replace(Regex("""(?<=^|[\s\p{Punct}])(\p{Ll})""")) { it.value.uppercase(Locale.ROOT) }
                else -> text
            }
            return if (smallCaps) transformed.uppercase(Locale.ROOT) else transformed
        }
    }
}
```

<a id="appsrcmainjavacomyuedureaderengineepubmodelskt"></a>
## 19. `app/src/main/java/com/yuedu/reader/engine/EpubModels.kt`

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
    val chapterIndex: Int = 0,
    val level: Int = 0,
    val charOffset: Int = 0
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
    val backgroundArgb: Long? = null,
    val fontScale: Float = 1f,
    val href: String? = null,
    val inlineImagePath: String? = null,
    val inlineImageAspect: Float? = null,
    val letterSpacingEm: Float = 0f,
    val smallCaps: Boolean = false,
    val textTransform: String? = null,
    val imageWidthEm: Float? = null,
    val imageHeightEm: Float? = null,
    val verticalAlign: String? = null,
    val footnoteId: String? = null,
    val footnoteText: String? = null,
    val isFootnoteRef: Boolean = false,
    val rubyText: String? = null,
    val emphasisDot: Boolean = false
)

enum class TextAlignMode {
    START, CENTER, END, JUSTIFY
}

enum class BorderStyle {
    NONE, SOLID, DASHED, DOTTED, DOUBLE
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
    val marginLeftAuto: Boolean = false,
    val marginRightAuto: Boolean = false,
    val paddingLeftEm: Float = 0f,
    val paddingRightEm: Float = 0f,
    val paddingTopEm: Float = 0f,
    val paddingBottomEm: Float = 0f,
    val maxWidthRatio: Float? = null,
    val colorArgb: Long? = null,
    val backgroundColorArgb: Long? = null,
    val pageBreakBefore: Boolean = false,
    val pageBreakAfter: Boolean = false,
    val monospace: Boolean = false,
    val quoteDepth: Int = 0,
    val borderWidthEm: Float = 0f,
    val borderColorArgb: Long? = null,
    val borderTopWidthEm: Float = 0f,
    val borderRightWidthEm: Float = 0f,
    val borderBottomWidthEm: Float = 0f,
    val borderLeftWidthEm: Float = 0f,
    val borderTopColorArgb: Long? = null,
    val borderRightColorArgb: Long? = null,
    val borderBottomColorArgb: Long? = null,
    val borderLeftColorArgb: Long? = null,
    val borderStyle: BorderStyle = BorderStyle.SOLID,
    val borderRadiusEm: Float = 0f,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val textTransform: String? = null,
    val smallCaps: Boolean = false,
    val opacity: Float = 1f,
    val listStyleType: String? = null,
    val emphasisDot: Boolean = false,
    val floatMode: String? = null
)

data class EpubTableCell(
    val text: String,
    val spans: List<InlineSpan> = emptyList(),
    val style: BlockStyle = BlockStyle(),
    val colspan: Int = 1,
    val rowspan: Int = 1,
    val isHeader: Boolean = false,
    val blocks: List<EpubBlock> = emptyList(),
    val verticalAlign: String = "middle"
)

data class EpubTableRow(
    val cells: List<EpubTableCell>,
    val isHeader: Boolean = false
)

sealed interface EpubBlock {
    val id: String
    val anchorIds: Set<String>
    val charOffset: Int
    val codePointLength: Int
    val plainText: String
    /** Text that contributes to chapter charOffset calculations (excludes image alt text). */
    val offsetText: String get() = if (codePointLength > 0) plainText else ""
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
        override val charOffset: Int = 0,
        val isBlankSpacer: Boolean = false,
        val isCaption: Boolean = false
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
        val aspectHint: Float? = null,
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

    data class Table(
        override val id: String,
        val caption: String? = null,
        val rows: List<EpubTableRow>,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.6f,
            marginBottomEm = 0.6f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String
            get() = rows.joinToString("\n") { r -> r.cells.joinToString("\t") { it.text } }
        override val codePointLength: Int get() = plainText.codePointCount(0, plainText.length)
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

    data class ContainerBox(
        override val id: String,
        val children: List<EpubBlock>,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.START,
            marginTopEm = 0.5f,
            marginBottomEm = 0.65f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = children.joinToString("\n") { it.plainText }
        override val offsetText: String get() = children.joinToString("") { it.offsetText }
        override val codePointLength: Int get() = children.sumOf { it.codePointLength }
    }

    data class MediaPlaceholder(
        override val id: String,
        val mediaKind: String, // "audio" or "video"
        val label: String,
        override val style: BlockStyle = BlockStyle(
            textAlign = TextAlignMode.CENTER,
            marginTopEm = 0.5f,
            marginBottomEm = 0.5f
        ),
        override val anchorIds: Set<String> = emptySet(),
        override val charOffset: Int = 0
    ) : EpubBlock {
        override val plainText: String get() = label
        override val codePointLength: Int get() = 0
    }
}

data class EpubChapter(
    val id: String,
    val href: String,
    val title: String,
    val blocks: List<EpubBlock>,
    val textLength: Int = blocks.sumOf { it.codePointLength },
    val footnotes: Map<String, List<EpubBlock>> = emptyMap()
) {
    /** Plain paragraph texts for sentence iteration and search. */
    val paragraphs: List<String>
        get() = blocks.mapNotNull { it.plainText.takeIf(String::isNotBlank) }

    /** Joined chapter text strictly matching block.charOffset / codePointLength (no image alt). */
    val offsetJoinedText: String
        get() = blocks.joinToString("") { it.offsetText }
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

<a id="appsrcmainjavacomyuedureaderengineepubpackageparserkt"></a>
## 20. `app/src/main/java/com/yuedu/reader/engine/EpubPackageParser.kt`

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
                val opfBase = opfPath.substringBeforeLast('/', "")
                val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)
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

                val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)

                // Chapter-scoped CSS only: each chapter loads its own <link>, <style>, and @import sheets in order.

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

                // Parse spine chapters in reading order (caching shared CSS sheets!)
                val chapters = mutableListOf<EpubChapter>()
                val spinePathToChapterIndex = mutableMapOf<String, Int>()
                val pendingBlankSpinePaths = mutableListOf<String>()
                val cssTextCache = HashMap<String, String>()
                val cssSheetCache = HashMap<String, CssStylesheet>()
                val baseStylesheet = CssStylesheet()

                opf.spine.forEach { itemId ->
                    val item = opf.manifest[itemId] ?: return@forEach
                    val chapterPath = resolveEntryPath(opfBase, item.href)
                    val chapterBase = chapterPath.substringBeforeLast('/', "")
                    val chapterText = readTextEntry(archive, entryMap, chapterPath)
                        ?: readTextEntry(archive, entryMap, item.href)
                        ?: run {
                            pendingBlankSpinePaths += normalizeZipKey(chapterPath)
                            return@forEach
                        }

                    val parsed = ChapterXhtmlParser.parse(
                        xhtml = chapterText,
                        chapterBase = chapterBase,
                        chapterIndex = chapters.size,
                        stylesheet = baseStylesheet,
                        readCss = { href ->
                            val cssPath = resolveEntryPath(chapterBase, href)
                            cssTextCache.getOrPut(cssPath) {
                                readTextEntry(archive, entryMap, cssPath).orEmpty()
                            }.takeIf(String::isNotEmpty)
                        },
                        cssSheetCache = cssSheetCache,
                        resolveImagePath = { src ->
                            val resolved = resolveEntryPath(chapterBase, src)
                            if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                        }
                    )

                    if (parsed.blocks.isNotEmpty()) {
                        val idx = chapters.size
                        val key = normalizeZipKey(chapterPath)
                        spinePathToChapterIndex[key] = idx
                        // Any preceding blank spine pages point to this next non-empty chapter
                        for (blankKey in pendingBlankSpinePaths) {
                            spinePathToChapterIndex[blankKey] = idx
                        }
                        pendingBlankSpinePaths.clear()
                        chapters += EpubChapter(
                            id = "chapter-$idx",
                            href = chapterPath,
                            title = parsed.title ?: "第 ${idx + 1} 章",
                            blocks = parsed.blocks,
                            footnotes = parsed.footnotes
                        )
                    } else {
                        pendingBlankSpinePaths += normalizeZipKey(chapterPath)
                    }
                }
                // Trailing blank pages point to the last valid chapter
                if (chapters.isNotEmpty()) {
                    val lastIdx = chapters.lastIndex
                    for (blankKey in pendingBlankSpinePaths) {
                        spinePathToChapterIndex[blankKey] = lastIdx
                    }
                    pendingBlankSpinePaths.clear()
                }

                if (chapters.isEmpty()) {
                    return@use ParseResult.Corrupt("EPUB 没有可读正文")
                }

                // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine chapters)
                val rawToc = parseToc(archive, entryMap, opfBase, opf)
                var lastResolvedHref = ""
                val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                    val cleanHref = entry.href.substringBefore('#')
                    val fragment = entry.href.substringAfter('#', "")
                    val resolvedHref = when {
                        cleanHref.isNotEmpty() -> resolveEntryPath(entry.baseDir, cleanHref)
                        lastResolvedHref.isNotEmpty() -> lastResolvedHref
                        else -> entry.sourcePath
                    }
                    if (cleanHref.isNotEmpty()) lastResolvedHref = resolvedHref
                    val chapterIdx = resolveChapterIndex(
                        resolvedHref = resolvedHref,
                        rawHref = cleanHref.ifEmpty { resolvedHref },
                        spinePathToChapterIndex = spinePathToChapterIndex,
                        chapters = chapters,
                        fallbackIdx = idx.coerceIn(0, chapters.lastIndex)
                    )
                    val charOffset = if (fragment.isNotBlank()) {
                        chapters.getOrNull(chapterIdx)?.blocks
                            ?.firstOrNull { fragment in it.anchorIds }?.charOffset ?: 0
                    } else 0
                    EpubTocEntry(
                        id = "chapter-$chapterIdx",
                        title = entry.title,
                        href = resolvedHref,
                        fragment = fragment,
                        chapterIndex = chapterIdx,
                        level = entry.level,
                        charOffset = charOffset
                    )
                }

                val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                    resolvedTocEntries
                } else {
                    chapters.mapIndexed { idx, ch ->
                        EpubTocEntry(id = ch.id, title = ch.title, href = ch.href, chapterIndex = idx)
                    }
                }

                val tocItems = tocEntries.map { entry ->
                    TocItem(
                        id = entry.id,
                        title = entry.title,
                        index = entry.chapterIndex,
                        fragment = entry.fragment,
                        level = entry.level,
                        charOffset = entry.charOffset
                    )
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

    /**
     * Thread-safe lazy EPUB archive that keeps a single [ZipFile] handle open for the session.
     * - Reads metadata, spine index, TOC, and global CSS upfront without parsing all chapters
     *   or decompressing unused embedded fonts.
     * - Parses chapters on demand and caches shared CSS stylesheets.
     * - Reuses the open [ZipFile] handle for reading images.
     */
    class LazyEpubArchive internal constructor(
        private val archive: ZipFile,
        private val entryMap: Map<String, ZipEntry>,
        val metadata: BookMetadata,
        val spinePaths: List<String>,
        val spineEntrySizes: LongArray,
        val tocEntries: List<EpubTocEntry>,
        val toc: List<TocItem>,
        val imageEntries: Map<String, String>,
        private val baseStylesheet: CssStylesheet,
        val fontEntryPaths: Map<String, String> = emptyMap(),
        private val obfuscatedFonts: Map<String, String> = emptyMap(),
        private val bookIdentifier: String? = null
    ) : AutoCloseable {
        private val zipLock = Any()
        private val cssTextCache = HashMap<String, String>()
        private val cssSheetCache = HashMap<String, CssStylesheet>()
        private val parsedChapters = HashMap<Int, EpubChapter>()
        private val fontBytesCache = HashMap<String, ByteArray>()
        @Volatile
        private var closed = false

        val totalEstimatedBytes: Long = spineEntrySizes.sum().coerceAtLeast(1L)
        val chapterStartBytes: LongArray = LongArray(spineEntrySizes.size).also { starts ->
            var acc = 0L
            for (i in spineEntrySizes.indices) {
                starts[i] = acc
                acc += spineEntrySizes[i]
            }
        }

        fun getOrParseChapter(chapterIndex: Int): EpubChapter? {
            if (closed || chapterIndex !in spinePaths.indices) return null
            synchronized(zipLock) {
                parsedChapters[chapterIndex]?.let { return it }
                val chapterPath = spinePaths[chapterIndex]
                val chapterBase = chapterPath.substringBeforeLast('/', "")
                val chapterText = readTextEntry(archive, entryMap, chapterPath) ?: return null
                val parsed = ChapterXhtmlParser.parse(
                    xhtml = chapterText,
                    chapterBase = chapterBase,
                    chapterIndex = chapterIndex,
                    stylesheet = baseStylesheet,
                    readCss = { href ->
                        val cssPath = resolveEntryPath(chapterBase, href)
                        cssTextCache.getOrPut(cssPath) {
                            readTextEntry(archive, entryMap, cssPath).orEmpty()
                        }.takeIf(String::isNotEmpty)
                    },
                    cssSheetCache = cssSheetCache,
                    resolveImagePath = { src ->
                        val resolved = resolveEntryPath(chapterBase, src)
                        if (entryMap.containsKey(normalizeZipKey(resolved))) resolved else null
                    }
                )
                val tocTitle = tocEntries.firstOrNull { it.chapterIndex == chapterIndex }?.title
                val ch = EpubChapter(
                    id = "chapter-$chapterIndex",
                    href = chapterPath,
                    title = parsed.title ?: tocTitle ?: "第 ${chapterIndex + 1} 章",
                    blocks = if (chapterIndex == 0) ChapterXhtmlParser.stripLeadingToc(parsed.blocks) else parsed.blocks,
                    footnotes = parsed.footnotes
                )
                parsedChapters[chapterIndex] = ch
                return ch
            }
        }

        fun readImageBytes(entryPath: String, maxBytes: Int = 8 * 1024 * 1024): ByteArray? {
            if (closed) return null
            synchronized(zipLock) {
                if (closed) return null
                return readBytesEntry(archive, entryMap, entryPath, maxBytes)
            }
        }

        /** Loads and de-obfuscates an embedded @font-face font on demand (cached per session). */
        fun readFontBytes(pathOrName: String, maxBytes: Int = 20 * 1024 * 1024): ByteArray? {
            if (closed) return null
            val resolvedPath = fontEntryPaths[pathOrName]
                ?: fontEntryPaths[normalizeZipKey(pathOrName)]
                ?: fontEntryPaths[pathOrName.substringAfterLast('/')]
                ?: return null
            synchronized(zipLock) {
                if (closed) return null
                fontBytesCache[resolvedPath]?.let { return it }
                val rawBytes = readBytesEntry(archive, entryMap, resolvedPath, maxBytes) ?: return null
                val alg = obfuscatedFonts[normalizeZipKey(resolvedPath)]
                val finalBytes = when (alg) {
                    IDPF_OBFUSCATION -> deobfuscateIdpf(rawBytes, bookIdentifier)
                    ADOBE_OBFUSCATION -> deobfuscateAdobe(rawBytes, bookIdentifier)
                    else -> rawBytes
                }
                fontBytesCache[resolvedPath] = finalBytes
                return finalBytes
            }
        }

        /** Evicts parsed chapter ASTs outside `[centerChapter - windowRadius, centerChapter + windowRadius]`. */
        fun pruneChaptersAround(centerChapter: Int, windowRadius: Int = 2) {
            synchronized(zipLock) {
                if (closed) return
                val keepRange = (centerChapter - windowRadius)..(centerChapter + windowRadius)
                val toRemove = parsedChapters.keys.filter { it !in keepRange }
                toRemove.forEach { parsedChapters.remove(it) }
            }
        }

        override fun close() {
            synchronized(zipLock) {
                if (closed) return
                closed = true
                parsedChapters.clear()
                cssTextCache.clear()
                cssSheetCache.clear()
                fontBytesCache.clear()
                runCatching { archive.close() }
            }
        }
    }

    sealed interface LazyOpenResult {
        data class Success(val archive: LazyEpubArchive) : LazyOpenResult
        data class Corrupt(val reason: String) : LazyOpenResult
        data class DrmProtected(val reason: String) : LazyOpenResult
    }

    /**
     * Fast lazy open: validates ZIP & DRM, reads OPF/TOC/global CSS, and builds spine index
     * without parsing chapter bodies or loading embedded fonts.
     */
    fun openLazy(
        bookFile: File,
        onStage: ((String) -> Unit)? = null
    ): LazyOpenResult {
        if (!bookFile.exists() || !bookFile.isFile) return LazyOpenResult.Corrupt("找不到 EPUB 文件")
        if (!bookFile.extension.equals("epub", ignoreCase = true)) return LazyOpenResult.Corrupt("文件格式不是 EPUB")
        if (bookFile.length() == 0L) return LazyOpenResult.Corrupt("EPUB 文件为空")
        if (bookFile.length() > MAX_FILE_BYTES) return LazyOpenResult.Corrupt("EPUB 文件超过 200 MB")

        var archive: ZipFile? = null
        return try {
            onStage?.invoke("正在读取书籍目录…")
            archive = ZipFile(bookFile)
            val entries = Collections.list(archive.entries())
            if (entries.isEmpty()) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 文件为空")
            }
            if (entries.size > 10_000) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 条目数超过 10000")
            }
            var declaredSize = 0L
            val maxUncompressed = 1024L * 1024L * 1024L
            for (entry in entries) {
                val segs = entry.name.replace('\\', '/').split('/')
                if (segs.any { it == ".." }) {
                    archive.close()
                    return LazyOpenResult.Corrupt("EPUB 路径不安全")
                }
                if (entry.size > 0) declaredSize += entry.size
                if (declaredSize > maxUncompressed) {
                    archive.close()
                    return LazyOpenResult.Corrupt("EPUB 解压总量超过 1 GB")
                }
            }
            val entryMap = buildEntryMap(entries)
            val hasHardDrm = entries.any { entry ->
                val name = entry.name.lowercase(Locale.ROOT)
                name == "meta-inf/rights.xml" || name.endsWith(".lcpl")
            }
            if (hasHardDrm) {
                archive.close()
                return LazyOpenResult.DrmProtected("该 EPUB 受 DRM 保护")
            }
            val obfuscatedFonts = mutableMapOf<String, String>()
            readTextEntry(archive, entryMap, "META-INF/encryption.xml")?.let { encXml ->
                for (item in EncryptionParser.parse(encXml)) {
                    val isFontObf = item.algorithm == IDPF_OBFUSCATION || item.algorithm == ADOBE_OBFUSCATION
                    if (!isFontObf) {
                        archive.close()
                        return LazyOpenResult.DrmProtected("该 EPUB 内容已加密，受 DRM 保护")
                    }
                    obfuscatedFonts[normalizeZipKey(item.uri)] = item.algorithm
                }
            }
            val container = readTextEntry(archive, entryMap, "META-INF/container.xml") ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("缺少 META-INF/container.xml")
            }
            val opfPath = ContainerParser.parseRootfile(container) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("container.xml 未指定 OPF 文件")
            }
            val opfText = readTextEntry(archive, entryMap, opfPath) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("缺少 OPF 文件")
            }
            val opf = OpfParser.parse(opfText) ?: run {
                archive.close()
                return LazyOpenResult.Corrupt("OPF 文件格式无效")
            }
            if (opf.fixedLayout) {
                archive.close()
                return LazyOpenResult.Corrupt("暂不支持固定版式 EPUB")
            }
            val opfBase = opfPath.substringBeforeLast('/', "")

            val spinePaths = mutableListOf<String>()
            val spineSizes = mutableListOf<Long>()
            val spinePathToChapterIndex = mutableMapOf<String, Int>()
            opf.spine.forEach { itemId ->
                val item = opf.manifest[itemId] ?: return@forEach
                val chapterPath = resolveEntryPath(opfBase, item.href)
                val entry = entryMap[chapterPath] ?: entryMap[normalizeZipKey(chapterPath)] ?: return@forEach
                val idx = spinePaths.size
                spinePaths += chapterPath
                spineSizes += entry.size.coerceAtLeast(100L)
                spinePathToChapterIndex[normalizeZipKey(chapterPath)] = idx
            }
            if (spinePaths.isEmpty()) {
                archive.close()
                return LazyOpenResult.Corrupt("EPUB 没有可读正文")
            }

            // Chapter-scoped CSS only: do not merge all manifest CSS globally.
            val baseStylesheet = CssStylesheet()

            // Index embedded TTF/OTF fonts for lazy on-demand de-obfuscation
            val fontEntryPaths = mutableMapOf<String, String>()
            opf.manifest.values
                .filter { item ->
                    val lower = item.href.lowercase(Locale.ROOT)
                    lower.endsWith(".ttf") || lower.endsWith(".otf") ||
                        item.mediaType.contains("font-sfnt", ignoreCase = true) ||
                        item.mediaType.contains("truetype", ignoreCase = true) ||
                        item.mediaType.contains("opentype", ignoreCase = true)
                }
                .forEach { fontItem ->
                    val resolved = resolveEntryPath(opfBase, fontItem.href)
                    fontEntryPaths[resolved] = resolved
                    fontEntryPaths[normalizeZipKey(resolved)] = resolved
                    fontEntryPaths[fontItem.href.substringAfterLast('/')] = resolved
                }

            // Image entry lookup map
            val imageEntries = mutableMapOf<String, String>()
            opf.manifest.values
                .filter { it.mediaType.startsWith("image/", ignoreCase = true) }
                .forEach { item ->
                    val resolved = resolveEntryPath(opfBase, item.href)
                    imageEntries[normalizeZipKey(resolved)] = resolved
                }

            // Parse TOC (EPUB 3 NAV -> EPUB 2 NCX -> fallback to spine)
            val rawToc = parseToc(archive, entryMap, opfBase, opf)
            var lastResolvedHref = ""
            val resolvedTocEntries = rawToc.mapIndexed { idx, entry ->
                val cleanHref = entry.href.substringBefore('#')
                val fragment = entry.href.substringAfter('#', "")
                val resolvedHref = when {
                    cleanHref.isNotEmpty() -> resolveEntryPath(entry.baseDir, cleanHref)
                    lastResolvedHref.isNotEmpty() -> lastResolvedHref
                    else -> entry.sourcePath
                }
                if (cleanHref.isNotEmpty()) lastResolvedHref = resolvedHref
                val key = normalizeZipKey(resolvedHref)
                val chapterIdx = spinePathToChapterIndex[key]
                    ?: spinePaths.indexOfFirst {
                        it.substringAfterLast('/').equals(cleanHref.substringAfterLast('/'), ignoreCase = true)
                    }.takeIf { it >= 0 }
                    ?: idx.coerceIn(0, spinePaths.lastIndex)
                EpubTocEntry(
                    id = "chapter-$chapterIdx",
                    title = entry.title,
                    href = resolvedHref,
                    fragment = fragment,
                    chapterIndex = chapterIdx,
                    level = entry.level,
                    charOffset = 0
                )
            }
            val tocEntries = if (resolvedTocEntries.isNotEmpty()) {
                resolvedTocEntries
            } else {
                spinePaths.mapIndexed { idx, path ->
                    EpubTocEntry(id = "chapter-$idx", title = "第 ${idx + 1} 章", href = path, chapterIndex = idx)
                }
            }
            val tocItems = tocEntries.map { e ->
                TocItem(id = e.id, title = e.title, index = e.chapterIndex, fragment = e.fragment, level = e.level, charOffset = e.charOffset)
            }
            val (coverPath, coverBytes) = findCover(archive, entryMap, opf, opfBase)
            val metadata = BookMetadata(
                title = opf.title?.takeIf(String::isNotBlank) ?: bookFile.nameWithoutExtension,
                author = opf.author.orEmpty(),
                description = opf.description.orEmpty(),
                language = opf.language.orEmpty(),
                identifier = opf.identifier.orEmpty(),
                coverEntryPath = coverPath,
                coverBytes = coverBytes
            )
            LazyOpenResult.Success(
                LazyEpubArchive(
                    archive = archive,
                    entryMap = entryMap,
                    metadata = metadata,
                    spinePaths = spinePaths,
                    spineEntrySizes = spineSizes.toLongArray(),
                    tocEntries = tocEntries,
                    toc = tocItems,
                    imageEntries = imageEntries,
                    baseStylesheet = baseStylesheet,
                    fontEntryPaths = fontEntryPaths,
                    obfuscatedFonts = obfuscatedFonts,
                    bookIdentifier = opf.identifier
                )
            )
        } catch (_: Exception) {
            runCatching { archive?.close() }
            LazyOpenResult.Corrupt("EPUB 文件结构损坏")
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

    private fun findCover(
        archive: ZipFile,
        entryMap: Map<String, ZipEntry>,
        opf: ParsedOpf,
        opfBase: String
    ): Pair<String?, ByteArray?> {
        val coverItem = opf.manifest.values.firstOrNull {
            it.properties.split(Regex("\\s+")).contains("cover-image")
        } ?: opf.coverId?.let { opf.manifest[it] }
            ?: opf.manifest.values.firstOrNull {
                it.mediaType.startsWith("image/", ignoreCase = true) &&
                    it.href.substringAfterLast('/').contains("cover", ignoreCase = true)
            }
        val coverPath = coverItem?.let { resolveEntryPath(opfBase, it.href) }
        val coverBytes = coverPath?.let { readBytesEntry(archive, entryMap, it, 4 * 1024 * 1024) }
        return coverPath to coverBytes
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

    private data class RawTocItem(
        val href: String,
        val title: String,
        val baseDir: String,
        val level: Int = 0,
        val sourcePath: String = ""
    )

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
                val items = NavParser.parse(text).map {
                    RawTocItem(it.href, it.title, baseDir, it.level, sourcePath = path)
                }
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
                val items = NcxParser.parse(text).map {
                    RawTocItem(it.href, it.title, baseDir, it.level, sourcePath = path)
                }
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

private data class ParsedTocRow(val href: String, val title: String, val level: Int)

private object NavParser {
    fun parse(xml: String): List<ParsedTocRow> {
        val entries = mutableListOf<ParsedTocRow>()
        val handler = object : DefaultHandler() {
            private var inNav = false
            private var navDepth = 0
            private var olDepth = 0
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
                if (inNav && name == "ol") olDepth++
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
                    if (title.isNotEmpty()) entries += ParsedTocRow(href, title, (olDepth - 1).coerceAtLeast(0))
                    captureLink = false
                }
                if (inNav && name == "ol" && olDepth > 0) olDepth--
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
    private class Node(var title: String = "", var src: String = "", val level: Int = 0)

    fun parse(xml: String): List<ParsedTocRow> {
        // Append nodes on startElement (pre-order) so parent chapters always precede child chapters!
        val nodes = mutableListOf<Node>()
        val handler = object : DefaultHandler() {
            private val stack = ArrayDeque<Node>()
            private var inNavLabel = false
            private var inText = false
            private val textBuf = StringBuilder()

            override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
                val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
                when (name) {
                    "navpoint" -> {
                        val node = Node(level = stack.size)
                        nodes += node
                        stack.addLast(node)
                    }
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
                        stack.removeLast()
                    }
                }
            }
        }
        parseXmlSafe(xml, handler)
        return nodes.filter { it.title.isNotEmpty() }.map { ParsedTocRow(it.src, it.title, it.level) }
    }
}

internal data class ExtractedChapterContent(val title: String?, val blocks: List<EpubBlock>, val footnotes: Map<String, List<EpubBlock>> = emptyMap())

internal object ChapterXhtmlParser {
    private val SKIP_TAGS = setOf("script", "style", "head", "noscript", "title", "rp")
    private val BLOCK_TAGS = setOf(
        "p", "h1", "h2", "h3", "h4", "h5", "h6", "li", "blockquote", "pre", "dd", "dt", "div", "section", "article",
        "figure", "figcaption", "center", "aside", "header", "footer", "main", "nav", "summary", "details"
    )
    private val WRAPPER_TAGS = setOf(
        "blockquote", "div", "section", "article", "figure", "aside", "header", "footer", "main", "nav", "details", "center"
    )
    private val HEADING_TAGS = setOf("h1", "h2", "h3", "h4", "h5", "h6")
    private val INLINE_TAGS = setOf(
        "b", "strong", "i", "em", "u", "s", "del", "sup", "sub", "code", "a", "span",
        "mark", "small", "big", "ins", "abbr", "cite", "q", "kbd", "samp", "var", "font", "rt"
    )
    private const val DEFAULT_MARK_BG = 0x40FFD54FL

    /**
     * Removes a duplicated printed TOC only when the first chapter begins with an explicit
     * contents heading followed by a substantial consecutive run of linked entries.
     * Ordinary prose, a single link, and TOCs later in the book are left untouched.
     */
    internal fun stripLeadingToc(blocks: List<EpubBlock>): List<EpubBlock> {
        val titleIndex = blocks.indexOfFirst { it.plainText.isNotBlank() }
        if (titleIndex < 0) return blocks
        val title = blocks[titleIndex].plainText.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
        val isTocTitle = title in setOf("contents", "table of contents", "contents page", "toc", "目录", "目 录", "目次", "目錄")
        if (!isTocTitle) return blocks

        fun hasLinkedEntries(block: EpubBlock): Boolean = when (block) {
            is EpubBlock.Paragraph -> hasLinkedText(block.text, block.spans)
            is EpubBlock.Heading -> hasLinkedText(block.text, block.spans)
            is EpubBlock.ListItem -> hasLinkedText(block.text, block.spans)
            is EpubBlock.ContainerBox -> block.children.any(::hasLinkedEntries)
            else -> false
        }
        val rows = blocks.drop(titleIndex + 1).takeWhile { block ->
            block.plainText.isBlank() || hasLinkedEntries(block)
        }
        val linkedRows = rows.count { it.plainText.isNotBlank() && hasLinkedEntries(it) }
        return if (linkedRows >= 5) {
            val firstBodyIndex = titleIndex + 1 + rows.size
            val removedCodePoints = blocks.subList(titleIndex, firstBodyIndex).sumOf { it.codePointLength }
            blocks.take(titleIndex) + blocks.drop(firstBodyIndex).map { shiftBlockOffset(it, removedCodePoints) }
        } else {
            blocks
        }
    }

    private fun shiftBlockOffset(block: EpubBlock, delta: Int): EpubBlock = when (block) {
        is EpubBlock.Heading -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Paragraph -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.BlockQuote -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ListItem -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Preformatted -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ImageBlock -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.Table -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.HorizontalRule -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
        is EpubBlock.ContainerBox -> block.copy(
            children = block.children.map { shiftBlockOffset(it, delta) },
            charOffset = (block.charOffset - delta).coerceAtLeast(0)
        )
        is EpubBlock.MediaPlaceholder -> block.copy(charOffset = (block.charOffset - delta).coerceAtLeast(0))
    }

    private fun hasLinkedText(text: String, spans: List<InlineSpan>): Boolean {
        if (text.isBlank()) return false
        val linkedLength = spans.asSequence()
            .filter { !it.href.isNullOrBlank() }
            .sumOf { (it.end - it.start).coerceAtLeast(0) }
        return linkedLength >= (text.length * 0.3f).toInt().coerceAtLeast(1)
    }

    fun parse(
        xhtml: String,
        chapterBase: String,
        chapterIndex: Int,
        stylesheet: CssStylesheet,
        readCss: (String) -> String?,
        cssSheetCache: MutableMap<String, CssStylesheet> = HashMap(),
        resolveImagePath: (String) -> String?
    ): ExtractedChapterContent {
        // Collect per-chapter <link rel="stylesheet">, <style>, and @import sheets in document order
        var mergedCss = stylesheet
        val visitedCss = HashSet<String>()
        fun loadSheetWithImports(href: String, baseDir: String): CssStylesheet {
            val resolvedPath = EpubPackageParser.resolveEntryPath(baseDir, href)
            if (!visitedCss.add(resolvedPath)) return CssStylesheet()
            val sheet = cssSheetCache.getOrPut(resolvedPath) {
                val cssText = readCss(resolvedPath) ?: readCss(href)
                if (!cssText.isNullOrBlank()) CssStylesheet.parse(listOf(cssText))
                else CssStylesheet()
            }
            if (sheet.imports.isEmpty()) return sheet
            var combined = CssStylesheet()
            val sheetDir = resolvedPath.substringBeforeLast('/', "")
            for (imp in sheet.imports) {
                val imported = loadSheetWithImports(imp, sheetDir)
                if (imported.rules.isNotEmpty() || imported.fontFaces.isNotEmpty()) {
                    combined = combined.mergedWith(imported)
                }
            }
            return combined.mergedWith(sheet)
        }

        val headTagRegex = Regex("(?is)<link\\b[^>]+href\\s*=\\s*['\"]([^'\"]+\\.css)['\"][^>]*>|<style\\b[^>]*>(.*?)</style>")
        headTagRegex.findAll(xhtml).forEach { match ->
            val linkHref = match.groupValues[1]
            if (linkHref.isNotEmpty()) {
                val sheet = loadSheetWithImports(linkHref, chapterBase)
                if (sheet.rules.isNotEmpty() || sheet.fontFaces.isNotEmpty()) {
                    mergedCss = mergedCss.mergedWith(sheet)
                }
            } else {
                val styleBody = match.groupValues[2]
                if (styleBody.isNotBlank()) {
                    val inlineSheet = CssStylesheet.parse(listOf(styleBody))
                    for (imp in inlineSheet.imports) {
                        val imported = loadSheetWithImports(imp, chapterBase)
                        if (imported.rules.isNotEmpty() || imported.fontFaces.isNotEmpty()) {
                            mergedCss = mergedCss.mergedWith(imported)
                        }
                    }
                    if (inlineSheet.rules.isNotEmpty() || inlineSheet.fontFaces.isNotEmpty()) {
                        mergedCss = mergedCss.mergedWith(inlineSheet)
                    }
                }
            }
        }

        // Pre-extract <title> from <head> as fallback
        val headTitle = Regex("(?is)<title[^>]*>(.*?)</title>").find(xhtml)
            ?.groupValues?.getOrNull(1)
            ?.let(::decodeHtmlEntities)
            ?.let(::normalizeWhitespace)
            ?.takeIf(String::isNotBlank)

        val handler = ChapterHandler(chapterIndex, mergedCss, resolveImagePath)
        val ok = parseXmlSafe(xhtml, handler, htmlCompat = true)
        if (ok == null || handler.blocks.isEmpty()) {
            if (ok == null) {
                EpubDiagnostics.record("chapter-$chapterIndex", "xhtml", "SAX 解析失败，降级为纯文本解析")
            }
            return parseFallback(xhtml, headTitle, chapterIndex, resolveImagePath)
        }
        return ExtractedChapterContent(
            title = handler.firstHeading ?: headTitle,
            blocks = handler.blocks,
            footnotes = handler.footnotes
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
            .replace(Regex("(?is)<(script|style|noscript|rp)[^>]*>.*?</\\1>"), " ")
            .replace(Regex("(?is)<br\\s*/?>"), "\n")
            .replace(Regex("(?is)</(p|div|h[1-6]|li|blockquote|tr|section|article)>"), "\n")

        val blocks = mutableListOf<EpubBlock>()
        var charOffset = 0
        var blockIdx = 0

        val anchorRegex = Regex("(?is)<[^>]+?(?:\\bid|\\bname)\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>")
        cleaned.split(Regex("\\n+")).forEach { rawSegment ->
            val anchors = anchorRegex.findAll(rawSegment)
                .map { it.groupValues[1].trim() }
                .filter(String::isNotEmpty)
                .toSet()
            val text = normalizeWhitespace(decodeHtmlEntities(rawSegment.replace(Regex("(?is)<[^>]+>"), " ")))
            if (text.isNotEmpty()) {
                val block = EpubBlock.Paragraph(
                    id = "c$chapterIndex-b${blockIdx++}",
                    text = text,
                    anchorIds = anchors,
                    charOffset = charOffset
                )
                blocks += block
                charOffset += block.codePointLength
            }
        }
        return ExtractedChapterContent(headTitle, blocks)
    }

    private class CellBuilder(
        val tag: String,
        val colspan: Int,
        val rowspan: Int,
        val isHeader: Boolean,
        val style: BlockStyle,
        val verticalAlign: String = "middle"
    ) {
        val blocks = mutableListOf<EpubBlock>()
    }

    private class TableBuilder {
        val rows = mutableListOf<EpubTableRow>()
        var caption: String? = null
        var inHeaderSection = false
        var currentRow = mutableListOf<EpubTableCell>()
        var rowIsHeader = false
    }

    private class ChapterHandler(
        private val chapterIndex: Int,
        private val stylesheet: CssStylesheet,
        private val resolveImagePath: (String) -> String?
    ) : DefaultHandler() {
        val blocks = mutableListOf<EpubBlock>()
        val footnotes = LinkedHashMap<String, List<EpubBlock>>()
        private val footnoteTextSeen = HashSet<String>()
        var firstHeading: String? = null

        // Footnote collection state (collected BEFORE hidden-element skipping)
        private var footnoteCaptureDepth = 0
        private var footnoteCaptureId: String? = null
        private val footnoteCaptureBlocks = mutableListOf<EpubBlock>()
        private var inDuokanFootnoteListDepth = 0

        // Container box stack (div/section/article/aside/figure with visible bg/border)
        private class ContainerFrame(
            val tag: String,
            val depth: Int,
            val style: BlockStyle,
            val anchors: Set<String>,
            val startOffset: Int,
            val children: MutableList<EpubBlock> = mutableListOf()
        )
        private val containerStack = ArrayDeque<ContainerFrame>()

        // Blank spacer tracking (max 2 consecutive)
        private var consecutiveBlankSpacers = 0
        private var currentParagraphHadBreakOrNbsp = false
        private var currentBlockIsCaption = false

        // Ruby state (<ruby>base<rt>annotation</rt></ruby>)
        private var inRuby = false
        private var inRt = false
        private var rubyBaseStart = 0
        private val rtBuffer = StringBuilder()

        // MathML isolation state
        private var mathDepth = 0

        // Inline display:block span tracking
        private val displayBlockSpanStack = ArrayDeque<String>()

        private val elementStack = mutableListOf<CssStylesheet.ElementNode>()
        private val childrenByParentDepth = HashMap<Int, MutableList<CssStylesheet.ElementNode>>()
        private val wrapperIndentStack = ArrayDeque<Float>()
        private var blockquoteDepth = 0
        private var centerDepth = 0
        private var skipDepth = 0
        private var hiddenDepth = 0
        private val hiddenElementStack = ArrayDeque<String>()
        private var charOffset = 0
        private var blockCounter = 0

        private var activeBlockTag: String? = null
        private var activeBlockStyle: BlockStyle = BlockStyle()
        private var activeAnchors = mutableSetOf<String>()
        private val inlineText = StringBuilder()
        private val activeSpans = mutableListOf<InlineSpan>()
        private val openSpanStack = ArrayDeque<OpenSpan>()
        private val listCounters = ArrayDeque<Int?>() // null = ul, int = ol counter
        private var pendingListMarker: Pair<String, Int>? = null
        private var liDepth = 0

        // Table state machine (stacked so nested tables & cells never clobber each other)
        private val tableStack = ArrayDeque<TableBuilder>()
        private val cellStack = ArrayDeque<CellBuilder>()
        private val activeCell: CellBuilder? get() = cellStack.lastOrNull()
        private val cellTag: String? get() = activeCell?.tag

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
            val backgroundArgb: Long? = null,
            val fontScale: Float = 1f,
            val href: String? = null,
            val letterSpacingEm: Float = 0f,
            val smallCaps: Boolean = false,
            val textTransform: String? = null,
            val footnoteId: String? = null,
            val footnoteText: String? = null,
            val isFootnoteRef: Boolean = false,
            val rubyText: String? = null,
            val emphasisDot: Boolean = false
        ) {
            fun hasVisualEffect(): Boolean =
                bold || italic || underline || strikethrough || superscript || subscript ||
                    monospace || colorArgb != null || backgroundArgb != null ||
                    fontScale != 1f || href != null || letterSpacingEm != 0f ||
                    smallCaps || textTransform != null || isFootnoteRef ||
                    rubyText != null || emphasisDot
        }

        private fun currentWrapperIndent(): Float = wrapperIndentStack.sum()

        private fun appendBlock(block: EpubBlock) {
            val isBlank = block is EpubBlock.Paragraph && block.isBlankSpacer
            if (!isBlank) consecutiveBlankSpacers = 0

            val cell = activeCell
            if (cell != null) {
                cell.blocks += block
            } else if (footnoteCaptureDepth > 0) {
                footnoteCaptureBlocks += block
            } else if (containerStack.isNotEmpty()) {
                containerStack.last().children += block
            } else {
                blocks += block
                charOffset += block.codePointLength
            }
        }

        private fun hasVisibleBox(style: BlockStyle): Boolean {
            if (style.backgroundColorArgb != null && ((style.backgroundColorArgb ushr 24) and 0xFFL) >= 0x10L) {
                return true
            }
            return style.borderStyle != BorderStyle.NONE && (
                style.borderWidthEm > 0f ||
                    style.borderTopWidthEm > 0f ||
                    style.borderRightWidthEm > 0f ||
                    style.borderBottomWidthEm > 0f ||
                    style.borderLeftWidthEm > 0f
                )
        }

        private fun storeFootnote(id: String, content: List<EpubBlock>) {
            val cleanId = id.trim()
            if (cleanId.isEmpty() || content.isEmpty()) return
            if (footnotes.containsKey(cleanId)) return
            val normalizedText = content.joinToString(" ") { it.plainText }.trim().replace(Regex("\\s+"), " ")
            if (normalizedText.isNotEmpty() && !footnoteTextSeen.add(normalizedText)) return
            footnotes[cleanId] = content
        }

        override fun startElement(u: String?, localName: String?, qName: String?, attrs: Attributes?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                skipDepth++
                return
            }
            if (skipDepth > 0) return
            if (mathDepth > 0) {
                mathDepth++
                return
            }
            if (hiddenDepth > 0 && footnoteCaptureDepth == 0) {
                hiddenDepth++
                hiddenElementStack.addLast(name)
                return
            }

            val idAttr = attrs?.getValue("id")?.takeIf(String::isNotBlank)
            val nameAttr = if (name == "a") attrs?.getValue("name")?.takeIf(String::isNotBlank) else null
            val classAttr = attrs?.getValue("class").orEmpty()
                .split(Regex("\\s+")).filter(String::isNotBlank).toSet()
            val styleAttr = attrs?.getValue("style")
            val hasHiddenAttr = attrs?.getValue("hidden") != null
            val attrMap = if (attrs != null && attrs.length > 0) {
                LinkedHashMap<String, String>(attrs.length).also { map ->
                    for (idx in 0 until attrs.length) {
                        val key = (attrs.getLocalName(idx).takeUnless { it.isNullOrEmpty() } ?: attrs.getQName(idx))
                            .lowercase(Locale.ROOT)
                        map[key] = attrs.getValue(idx).orEmpty()
                    }
                }
            } else emptyMap()

            val parentDepth = elementStack.size
            val siblings = childrenByParentDepth.getOrPut(parentDepth) { mutableListOf() }
            val isFirstChild = siblings.isEmpty()
            val isFirstOfType = siblings.none { it.tag == name }
            val prevSibling = siblings.lastOrNull()
            val siblingIndex = siblings.size

            val node = CssStylesheet.ElementNode(
                tag = name,
                id = idAttr,
                classes = classAttr,
                inlineStyle = styleAttr,
                attributes = attrMap,
                isFirstChild = isFirstChild,
                isFirstOfType = isFirstOfType,
                prevSibling = prevSibling,
                siblingsList = siblings,
                siblingIndex = siblingIndex
            )
            siblings += node
            elementStack += node

            val resolvedDecls = stylesheet.resolveDeclarations(elementStack)
            val ownDecls = stylesheet.resolveAuthorOwnDeclarations(elementStack)

            // Collect explicit footnotes BEFORE hidden-element skipping (Section 3.3)
            val epubType = (attrMap["epub:type"] ?: attrMap["type"]).orEmpty().lowercase(Locale.ROOT)
            val roleAttr = attrMap["role"].orEmpty().lowercase(Locale.ROOT)
            val isDuokanFnList = name == "ol" && "duokan-footnote-content" in classAttr
            if (isDuokanFnList) {
                inDuokanFootnoteListDepth++
            }
            val isSemanticFootnote = epubType.split(Regex("\\s+")).any { it == "footnote" } ||
                roleAttr.split(Regex("\\s+")).any { it == "doc-footnote" } ||
                classAttr.any { it.lowercase(Locale.ROOT) in setOf("footnote", "footnotes", "footnote-content") }
            val isEpub3Footnote = name in setOf("aside", "div", "li") && isSemanticFootnote
            val isDuokanFootnoteItem = name == "li" && inDuokanFootnoteListDepth > 0
            if (footnoteCaptureDepth > 0) {
                footnoteCaptureDepth++
            } else if ((isEpub3Footnote || isDuokanFootnoteItem) && idAttr != null) {
                flushBlock()
                footnoteCaptureDepth = 1
                footnoteCaptureId = idAttr
                footnoteCaptureBlocks.clear()
            }

            // MathML isolation: prefer altimg, then alttext (Section 3.7)
            if (name == "math") {
                val altImg = attrs?.getValue("altimg")?.takeIf(String::isNotBlank)?.let(resolveImagePath)
                val altText = attrs?.getValue("alttext")?.takeIf(String::isNotBlank)
                if (altImg != null) {
                    flushBlock()
                    appendBlock(
                        EpubBlock.ImageBlock(
                            id = "c$chapterIndex-b${blockCounter++}",
                            entryPath = altImg,
                            alt = altText.orEmpty(),
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                    )
                    activeAnchors.clear()
                } else if (altText != null) {
                    if (activeBlockTag == null) activeBlockTag = "p"
                    inlineText.append(altText)
                }
                mathDepth = 1
                return
            }

            // Audio/Video placeholder (Section 2 / P2)
            if (name == "audio" || name == "video") {
                flushBlock()
                val label = if (name == "audio") "音频内容（暂不支持播放）" else "视频内容（暂不支持播放）"
                appendBlock(
                    EpubBlock.MediaPlaceholder(
                        id = "c$chapterIndex-b${blockCounter++}",
                        mediaKind = name,
                        label = label,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset
                    )
                )
                activeAnchors.clear()
                skipDepth++
                return
            }

            // Skip hidden elements ONLY when not collecting a footnote
            val isDisplayNone = resolvedDecls["display"]?.trim()?.equals("none", ignoreCase = true) == true
            val isVisibilityHidden = resolvedDecls["visibility"]?.trim()?.equals("hidden", ignoreCase = true) == true
            val tocSemantic = epubType.split(Regex("\\s+")).any { it == "toc" } ||
                roleAttr.split(Regex("\\s+")).any { it == "doc-toc" }
            val tocClass = classAttr.any {
                it.lowercase(Locale.ROOT) in setOf("toc", "table-of-contents", "tableofcontents", "toc-list", "toc-container", "contents-nav")
            }
            // The app already exposes a dedicated TOC screen. Suppress only explicitly marked
            // navigation containers, never ordinary chapter headings or prose mentioning contents.
            val isDedicatedTocNav = name in setOf("nav", "div", "section", "ol", "ul") &&
                (tocSemantic || tocClass)
            if (footnoteCaptureDepth == 0 &&
                (hasHiddenAttr || isDisplayNone || isVisibilityHidden || isDedicatedTocNav)
            ) {
                hiddenDepth = 1
                hiddenElementStack.addLast(name)
                return
            }

            if (idAttr != null) activeAnchors += idAttr
            if (nameAttr != null) activeAnchors += nameAttr

            when (name) {
                "table" -> {
                    flushBlock()
                    tableStack.addLast(TableBuilder())
                }
                "thead" -> tableStack.lastOrNull()?.inHeaderSection = true
                "tbody", "tfoot" -> tableStack.lastOrNull()?.inHeaderSection = false
                "caption" -> {
                    flushBlock()
                    activeBlockTag = "caption"
                }
                "tr" -> {
                    flushBlock()
                    val t = tableStack.lastOrNull()
                    if (t != null) {
                        t.currentRow = mutableListOf()
                        t.rowIsHeader = t.inHeaderSection
                    }
                }
                "td", "th" -> {
                    flushBlock()
                    val isHeader = name == "th" || tableStack.lastOrNull()?.rowIsHeader == true
                    val colspan = attrs?.getValue("colspan")?.toIntOrNull()?.coerceIn(1, 12) ?: 1
                    val rowspan = attrs?.getValue("rowspan")?.toIntOrNull()?.coerceIn(1, 12) ?: 1
                    val htmlAlign = parseHtmlAlign(attrs?.getValue("align"))
                    val valign = (resolvedDecls["vertical-align"] ?: attrs?.getValue("valign") ?: "middle")
                        .trim().lowercase(Locale.ROOT)
                    val base = BlockStyle(
                        bold = isHeader,
                        textAlign = htmlAlign ?: if (isHeader) TextAlignMode.CENTER else TextAlignMode.START,
                        marginBottomEm = 0f
                    )
                    val cellStyle = stylesheet.applyToBlockStyle(base, resolvedDecls)
                    cellStack.addLast(CellBuilder(name, colspan, rowspan, isHeader, cellStyle, valign))
                    activeBlockTag = name
                    activeBlockStyle = cellStyle
                }
                "ul" -> listCounters.addLast(null)
                "ol" -> listCounters.addLast(0)
                "br" -> {
                    currentParagraphHadBreakOrNbsp = true
                    if (activeBlockTag != null || cellTag != null) inlineText.append('\n')
                }
                "ruby" -> {
                    inRuby = true
                    rubyBaseStart = inlineText.length
                }
                "rt" -> {
                    if (inRuby) {
                        inRt = true
                        rtBuffer.clear()
                    }
                }
                "hr" -> {
                    flushBlock()
                    val style = stylesheet.applyToBlockStyle(
                        BlockStyle(marginTopEm = 0.8f, marginBottomEm = 0.8f),
                        resolvedDecls
                    )
                    appendBlock(
                        EpubBlock.HorizontalRule(
                            id = "c$chapterIndex-b${blockCounter++}",
                            style = style,
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                    )
                    activeAnchors.clear()
                }
                "img", "image" -> {
                    val src = attrs?.getValue("src")
                        ?: attrs?.getValue("http://www.w3.org/1999/xlink", "href")
                        ?: attrs?.getValue("xlink:href")
                        ?: attrs?.getValue("href")
                    if (!src.isNullOrBlank()) {
                        val resolved = resolveImagePath(src)
                        if (resolved != null) {
                            val alt = attrs?.getValue("alt").orEmpty()
                            val isZhangyueFootnote = "zhangyue-footnote" in classAttr && alt.isNotBlank()
                            val (widthRatio, aspectHint) = parseImageDimensions(attrs, resolvedDecls)
                            val (inlineWEm, inlineHEm) = parseInlineImageSizeEm(attrs, resolvedDecls, isZhangyueFootnote)
                            val vAlign = resolvedDecls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
                            val isSmallInline = isZhangyueFootnote || isInlineImage(attrs, resolvedDecls, classAttr)
                            val inInlineContext = activeBlockTag != null && (inlineText.isNotEmpty() || isSmallInline)
                            val isFloatedBlock = resolvedDecls["float"]?.trim()?.lowercase(Locale.ROOT) in setOf("left", "right") && !isSmallInline
                            if (isZhangyueFootnote) {
                                val fnId = idAttr ?: "zy-fn-${blockCounter++}"
                                storeFootnote(
                                    fnId,
                                    listOf(
                                        EpubBlock.Paragraph(
                                            id = "$fnId-p0",
                                            text = alt.trim(),
                                            style = BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.25f)
                                        )
                                    )
                                )
                                val startIdx = inlineText.length
                                inlineText.append('\uFFFC')
                                activeSpans += InlineSpan(
                                    start = startIdx,
                                    end = startIdx + 1,
                                    inlineImagePath = resolved,
                                    inlineImageAspect = aspectHint ?: 1f,
                                    imageWidthEm = inlineWEm ?: 1f,
                                    imageHeightEm = inlineHEm ?: 1f,
                                    verticalAlign = vAlign ?: "middle",
                                    footnoteId = fnId,
                                    footnoteText = alt.trim(),
                                    isFootnoteRef = true
                                )
                            } else if (inInlineContext && isSmallInline && !isFloatedBlock) {
                                val startIdx = inlineText.length
                                inlineText.append('\uFFFC')
                                activeSpans += InlineSpan(
                                    start = startIdx,
                                    end = startIdx + 1,
                                    inlineImagePath = resolved,
                                    inlineImageAspect = aspectHint,
                                    imageWidthEm = inlineWEm,
                                    imageHeightEm = inlineHEm ?: 1f,
                                    verticalAlign = vAlign ?: "baseline"
                                )
                            } else {
                                flushBlock()
                                val style = stylesheet.applyToBlockStyle(
                                    BlockStyle(textAlign = TextAlignMode.CENTER, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                                    resolvedDecls
                                )
                                appendBlock(
                                    EpubBlock.ImageBlock(
                                        id = "c$chapterIndex-b${blockCounter++}",
                                        entryPath = resolved,
                                        alt = alt,
                                        widthRatio = widthRatio,
                                        aspectHint = aspectHint,
                                        style = style,
                                        anchorIds = activeAnchors.toSet(),
                                        charOffset = charOffset
                                    )
                                )
                                activeAnchors.clear()
                            }
                        }
                    }
                }
                in BLOCK_TAGS -> {
                    if (inlineText.isNotEmpty()) flushBlock()
                    if (name == "blockquote") blockquoteDepth++
                    if (name == "center") centerDepth++
                    if (name in WRAPPER_TAGS) {
                        val ml = resolvedDecls["margin-left"]?.let(CssStylesheet::parseEm)?.coerceIn(0f, 3f) ?: 0f
                        val pl = resolvedDecls["padding-left"]?.let(CssStylesheet::parseEm)?.coerceIn(0f, 2f) ?: 0f
                        wrapperIndentStack.addLast(ml + pl)
                    }
                    if (name == "li") {
                        liDepth++
                        if (listCounters.isNotEmpty()) {
                            val top = listCounters.last()
                            if (top != null) {
                                listCounters.removeLast()
                                listCounters.addLast(top + 1)
                            }
                        }
                        val depth = (listCounters.size - 1).coerceAtLeast(0)
                        val counter = listCounters.lastOrNull()
                        val marker = formatListMarker(counter, resolvedDecls["list-style-type"], depth)
                        pendingListMarker = marker to depth
                    }
                    if (name == "figcaption" ||
                        "duokan-image-maintitle" in classAttr ||
                        "duokan-image-subtitle" in classAttr
                    ) {
                        currentBlockIsCaption = true
                    }
                    val classHeadingLevel = when {
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("chapter-title", "chaptertitle", "title", "heading") } -> 2
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("chapter-heading", "chapterhead") } -> 1
                        classAttr.any { it.lowercase(Locale.ROOT) in setOf("subtitle", "sub-title", "section-title") } -> 3
                        else -> null
                    }
                    val semanticHeadingLevel = when {
                        name in HEADING_TAGS -> name.substring(1).toIntOrNull()
                        roleAttr == "heading" -> (attrMap["aria-level"]?.toIntOrNull() ?: 2).coerceIn(1, 6)
                        else -> classHeadingLevel
                    }
                    val styleTag = semanticHeadingLevel?.let { "h$it" } ?: name
                    activeBlockTag = styleTag
                    val htmlAlign = parseHtmlAlign(attrs?.getValue("align"))
                    val base = defaultStyleForTag(styleTag).let { b ->
                        when {
                            htmlAlign != null -> b.copy(textAlign = htmlAlign)
                            centerDepth > 0 -> b.copy(textAlign = TextAlignMode.CENTER)
                            else -> b
                        }
                    }
                    val cascadeDecls = if (styleTag in HEADING_TAGS && "font-size" !in ownDecls) {
                        resolvedDecls.filterKeys { it != "font-size" }
                    } else {
                        resolvedDecls
                    }
                    val computedStyle = stylesheet.applyToBlockStyle(base, cascadeDecls)
                        .let { st ->
                            val extraIndent = if (name in WRAPPER_TAGS) 0f else currentWrapperIndent()
                            st.copy(
                                marginLeftEm = (st.marginLeftEm + extraIndent).coerceIn(-3f, 6f),
                                quoteDepth = if (name == "blockquote") blockquoteDepth else maxOf(st.quoteDepth, blockquoteDepth)
                            )
                        }
                    activeBlockStyle = computedStyle
                    // Wrap container elements with visible background or border into ContainerBox (Section 3.6)
                    if (name in setOf("div", "section", "article", "aside", "figure") &&
                        footnoteCaptureDepth == 0 && activeCell == null && hasVisibleBox(computedStyle)
                    ) {
                        containerStack.addLast(
                            ContainerFrame(
                                tag = name,
                                depth = elementStack.size,
                                style = computedStyle,
                                anchors = activeAnchors.toSet(),
                                startOffset = charOffset
                            )
                        )
                        activeAnchors.clear()
                    }
                }
                in INLINE_TAGS -> {
                    val color = resolvedDecls["color"]?.let(CssStylesheet::parseColorArgb)
                        ?: if (name == "font") attrs?.getValue("color")?.let(CssStylesheet::parseColorArgb) else null
                    val bgColor = resolvedDecls["background-color"]?.let(CssStylesheet::parseColorArgb)
                        ?: if (name == "mark") DEFAULT_MARK_BG else null
                    val isBold = name == "b" || name == "strong" ||
                        resolvedDecls["font-weight"]?.let { it == "bold" || it == "bolder" || (it.toIntOrNull() ?: 0) >= 600 } == true
                    val isItalic = name == "i" || name == "em" || name == "abbr" || name == "cite" || name == "q" ||
                        resolvedDecls["font-style"]?.let { it == "italic" || it == "oblique" } == true
                    val textDeco = resolvedDecls["text-decoration"].orEmpty()
                    val isUnderline = name == "u" || name == "ins" || textDeco.contains("underline", ignoreCase = true)
                    val isStrike = name == "s" || name == "del" || textDeco.contains("line-through", ignoreCase = true)
                    val isMono = name == "code" || name == "kbd" || name == "samp" || name == "var" ||
                        resolvedDecls["font-family"]?.lowercase(Locale.ROOT)?.let {
                            it.contains("monospace") || it.contains("courier") || it.contains("consolas")
                        } == true
                    val vAlign = resolvedDecls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
                    val isSup = name == "sup" || name == "rt" || vAlign == "super"
                    val isSub = name == "sub" || vAlign == "sub"
                    val isDisplayBlock = ownDecls["display"]?.trim()?.equals("block", ignoreCase = true) == true
                    if (isDisplayBlock) {
                        if (inlineText.isNotEmpty() && inlineText.last() != '\n') inlineText.append('\n')
                        displayBlockSpanStack.addLast(name)
                    }
                    // Fix Bug #1: read font-size ONLY from ownDecls so inherited parent font-size is NOT multiplied twice.
                    val fontScale = when (name) {
                        "rt" -> 0.5f
                        "small" -> 0.85f
                        "big" -> 1.15f
                        "sup", "sub" -> 0.72f
                        else -> {
                            val baseScale = ownDecls["font-size"]?.let { CssStylesheet.parseScale(it, 1f) }?.coerceIn(0.2f, 6.0f) ?: 1f
                            if (isSup || isSub) minOf(baseScale, 0.72f) else baseScale
                        }
                    }
                    val letterSpacing = resolvedDecls["letter-spacing"]?.let(CssStylesheet::parseEm)?.coerceIn(-0.1f, 0.5f) ?: 0f
                    val smallCaps = resolvedDecls["font-variant"]?.contains("small-caps", ignoreCase = true) == true
                    val textTransform = resolvedDecls["text-transform"]?.trim()?.lowercase(Locale.ROOT)
                        ?.takeIf { it in setOf("uppercase", "lowercase", "capitalize") }
                    val emphasisVal = (resolvedDecls["text-emphasis"]
                        ?: resolvedDecls["text-emphasis-style"]
                        ?: resolvedDecls["-webkit-text-emphasis"]
                        ?: resolvedDecls["-webkit-text-emphasis-style"])?.lowercase(Locale.ROOT)
                    val hasEmphasisDot = emphasisVal != null && !emphasisVal.contains("none") && (
                        emphasisVal.contains("dot") || emphasisVal.contains("circle") ||
                            emphasisVal.contains("sesame") || emphasisVal.contains("triangle") ||
                            emphasisVal.contains("filled") || emphasisVal.contains("open")
                        )
                    val href = if (name == "a") attrs?.getValue("href") else null
                    val isFnRef = name == "a" && (
                        epubType.contains("noteref") ||
                            roleAttr.contains("doc-noteref") ||
                            "duokan-footnote" in classAttr ||
                            "noteref" in classAttr
                        )
                    val fnId = if (isFnRef) href?.substringAfter('#', "")?.takeIf(String::isNotBlank) ?: idAttr else null
                    openSpanStack.addLast(
                        OpenSpan(
                            tag = name,
                            start = inlineText.length,
                            bold = isBold,
                            italic = isItalic,
                            underline = isUnderline,
                            strikethrough = isStrike,
                            superscript = isSup || isFnRef,
                            subscript = isSub,
                            monospace = isMono,
                            colorArgb = color,
                            backgroundArgb = bgColor,
                            fontScale = if (isFnRef) minOf(fontScale, 0.78f) else fontScale,
                            href = href,
                            letterSpacingEm = letterSpacing,
                            smallCaps = smallCaps,
                            textTransform = textTransform,
                            footnoteId = fnId,
                            isFootnoteRef = isFnRef,
                            emphasisDot = hasEmphasisDot
                        )
                    )
                }
            }
        }

        override fun characters(ch: CharArray?, start: Int, length: Int) {
            if (skipDepth > 0 || mathDepth > 0 || (hiddenDepth > 0 && footnoteCaptureDepth == 0) || ch == null) return
            if (inRt) {
                rtBuffer.appendRange(ch, start, start + length)
                return
            }
            for (i in start until start + length) {
                if (ch[i] == '\u00A0') {
                    currentParagraphHadBreakOrNbsp = true
                    break
                }
            }
            inlineText.appendRange(ch, start, start + length)
        }

        override fun endElement(u: String?, localName: String?, qName: String?) {
            val name = (localName.takeUnless { it.isNullOrEmpty() } ?: qName ?: "").lowercase(Locale.ROOT)
            if (name in SKIP_TAGS) {
                if (skipDepth > 0) skipDepth--
                return
            }
            if (skipDepth > 0) return
            if (mathDepth > 0) {
                mathDepth--
                if (mathDepth == 0 && elementStack.isNotEmpty()) {
                    childrenByParentDepth.remove(elementStack.size)
                    elementStack.removeAt(elementStack.lastIndex)
                }
                return
            }
            if (hiddenDepth > 0 && footnoteCaptureDepth == 0) {
                hiddenDepth--
                if (hiddenElementStack.isNotEmpty()) hiddenElementStack.removeLast()
                if (elementStack.isNotEmpty()) {
                    childrenByParentDepth.remove(elementStack.size)
                    elementStack.removeAt(elementStack.lastIndex)
                }
                return
            }
            if (name == "rt" && inRt) {
                val rtText = rtBuffer.toString().trim()
                rtBuffer.clear()
                inRt = false
                if (rtText.isNotEmpty() && inlineText.length > rubyBaseStart) {
                    activeSpans += InlineSpan(
                        start = rubyBaseStart,
                        end = inlineText.length,
                        rubyText = rtText
                    )
                }
            }
            if (name == "ruby" && inRuby) {
                inRuby = false
            }

            // Robust span closing: pop from top down to the first matching tag
            if (openSpanStack.isNotEmpty() && openSpanStack.any { it.tag == name }) {
                val end = inlineText.length
                while (openSpanStack.isNotEmpty()) {
                    val span = openSpanStack.removeLast()
                    if (end > span.start && span.hasVisualEffect()) {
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
                            backgroundArgb = span.backgroundArgb,
                            fontScale = span.fontScale,
                            href = span.href,
                            letterSpacingEm = span.letterSpacingEm,
                            smallCaps = span.smallCaps,
                            textTransform = span.textTransform,
                            footnoteId = span.footnoteId,
                            footnoteText = span.footnoteText,
                            isFootnoteRef = span.isFootnoteRef,
                            rubyText = span.rubyText,
                            emphasisDot = span.emphasisDot
                        )
                    }
                    if (span.tag == name) break
                }
                if (displayBlockSpanStack.isNotEmpty() && displayBlockSpanStack.last() == name) {
                    displayBlockSpanStack.removeLast()
                    if (inlineText.isNotEmpty() && inlineText.last() != '\n') inlineText.append('\n')
                }
            }

            when (name) {
                "td", "th" -> {
                    flushBlock()
                    val cell = cellStack.removeLastOrNull()
                    if (cell != null) {
                        val textBuilder = StringBuilder()
                        val mergedSpans = mutableListOf<InlineSpan>()
                        for (b in cell.blocks) {
                            val pt = b.plainText
                            if (pt.isBlank()) continue
                            if (textBuilder.isNotEmpty()) textBuilder.append('\n')
                            val baseOff = textBuilder.length
                            textBuilder.append(pt)
                            val bSpans = when (b) {
                                is EpubBlock.Paragraph -> b.spans
                                is EpubBlock.Heading -> b.spans
                                is EpubBlock.BlockQuote -> b.spans
                                is EpubBlock.ListItem -> b.spans
                                else -> emptyList()
                            }
                            for (sp in bSpans) {
                                mergedSpans += sp.copy(
                                    start = (sp.start + baseOff).coerceIn(0, textBuilder.length),
                                    end = (sp.end + baseOff).coerceIn(0, textBuilder.length)
                                )
                            }
                        }
                        val combinedText = textBuilder.toString()
                        tableStack.lastOrNull()?.currentRow?.add(
                            EpubTableCell(
                                text = combinedText,
                                spans = mergedSpans,
                                style = cell.style,
                                colspan = cell.colspan,
                                rowspan = cell.rowspan,
                                isHeader = cell.isHeader,
                                blocks = cell.blocks.toList(),
                                verticalAlign = cell.verticalAlign
                            )
                        )
                    }
                    activeBlockTag = cellStack.lastOrNull()?.tag
                    activeBlockStyle = cellStack.lastOrNull()?.style ?: BlockStyle()
                }
                "tr" -> {
                    tableStack.lastOrNull()?.let { t ->
                        if (t.currentRow.isNotEmpty()) {
                            t.rows += EpubTableRow(t.currentRow.toList(), t.rowIsHeader)
                            t.currentRow.clear()
                        }
                    }
                }
                "table" -> {
                    flushBlock()
                    val t = tableStack.removeLastOrNull()
                    if (t != null && t.rows.isNotEmpty()) {
                        val tableStyle = stylesheet.applyToBlockStyle(
                            BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.6f),
                            stylesheet.resolveDeclarations(elementStack)
                        )
                        val tableBlock = EpubBlock.Table(
                            id = "c$chapterIndex-b${blockCounter++}",
                            caption = t.caption,
                            rows = t.rows,
                            style = tableStyle,
                            anchorIds = activeAnchors.toSet(),
                            charOffset = charOffset
                        )
                        appendBlock(tableBlock)
                        activeAnchors.clear()
                    }
                }
                in BLOCK_TAGS -> {
                    flushBlock()
                    if (name == "li") {
                        if (liDepth > 0) liDepth--
                        pendingListMarker = null
                    }
                    if (name == "blockquote" && blockquoteDepth > 0) blockquoteDepth--
                    if (name == "center" && centerDepth > 0) centerDepth--
                    if (name in WRAPPER_TAGS && wrapperIndentStack.isNotEmpty()) wrapperIndentStack.removeLast()
                }
                "caption" -> flushBlock()
            }

            if (containerStack.isNotEmpty() && containerStack.last().depth == elementStack.size) {
                flushBlock()
                val frame = containerStack.removeLast()
                if (frame.children.isNotEmpty()) {
                    val box = EpubBlock.ContainerBox(
                        id = "c$chapterIndex-b${blockCounter++}",
                        children = frame.children.toList(),
                        style = frame.style,
                        anchorIds = frame.anchors,
                        charOffset = frame.startOffset
                    )
                    appendBlock(box)
                }
            }
            if (footnoteCaptureDepth > 0) {
                footnoteCaptureDepth--
                if (footnoteCaptureDepth == 0) {
                    flushBlock()
                    val fnId = footnoteCaptureId
                    if (fnId != null && footnoteCaptureBlocks.isNotEmpty()) {
                        storeFootnote(fnId, footnoteCaptureBlocks.toList())
                    }
                    footnoteCaptureId = null
                    footnoteCaptureBlocks.clear()
                }
            }
            if (name == "ol" && inDuokanFootnoteListDepth > 0) {
                inDuokanFootnoteListDepth--
            }
            if ((name == "ul" || name == "ol") && listCounters.isNotEmpty()) listCounters.removeLast()
            if (elementStack.isNotEmpty()) {
                childrenByParentDepth.remove(elementStack.size)
                elementStack.removeAt(elementStack.lastIndex)
            }
        }

        private fun settleAllOpenSpans() {
            val end = inlineText.length
            while (openSpanStack.isNotEmpty()) {
                val span = openSpanStack.removeLast()
                if (end > span.start && span.hasVisualEffect()) {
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
                        backgroundArgb = span.backgroundArgb,
                        fontScale = span.fontScale,
                        href = span.href,
                        letterSpacingEm = span.letterSpacingEm,
                        smallCaps = span.smallCaps,
                        textTransform = span.textTransform,
                        footnoteId = span.footnoteId,
                        footnoteText = span.footnoteText,
                        isFootnoteRef = span.isFootnoteRef,
                        rubyText = span.rubyText,
                        emphasisDot = span.emphasisDot
                    )
                }
            }
        }

        private fun flushBlock() {
            settleAllOpenSpans()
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

            if (tag == "caption") {
                if (text.isNotEmpty()) {
                    tableStack.lastOrNull()?.caption = text
                }
                activeBlockTag = null
                activeBlockStyle = BlockStyle()
                return
            }

            if (text.isNotEmpty()) {
                val blockId = "c$chapterIndex-b${blockCounter++}"
                val anchors = activeAnchors.toSet()
                activeAnchors.clear()
                val resolvedBlockStyle = if (footnoteCaptureDepth > 0) {
                    activeBlockStyle.copy(
                        fontSizeScale = activeBlockStyle.fontSizeScale.coerceAtMost(StylePolicy.FOOTNOTE_SCALE)
                    )
                } else activeBlockStyle

                val block: EpubBlock = when {
                    tag in HEADING_TAGS -> {
                        val level = tag.substring(1).toIntOrNull() ?: 1
                        if (firstHeading == null && activeCell == null) firstHeading = text
                        EpubBlock.Heading(blockId, level, text, spans, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "blockquote" || resolvedBlockStyle.quoteDepth > 0 -> {
                        EpubBlock.BlockQuote(blockId, text, spans, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "li" || pendingListMarker != null -> {
                        val markerPair = pendingListMarker
                        pendingListMarker = null
                        val depth = markerPair?.second ?: (listCounters.size - 1).coerceAtLeast(0)
                        val marker = markerPair?.first ?: formatListMarker(listCounters.lastOrNull(), resolvedBlockStyle.listStyleType, depth)
                        EpubBlock.ListItem(blockId, marker, text, spans, depth, resolvedBlockStyle, anchors, charOffset)
                    }
                    tag == "pre" -> {
                        EpubBlock.Preformatted(blockId, text, resolvedBlockStyle, anchors, charOffset)
                    }
                    else -> {
                        EpubBlock.Paragraph(
                            id = blockId,
                            text = text,
                            spans = spans,
                            style = resolvedBlockStyle,
                            anchorIds = anchors,
                            charOffset = charOffset,
                            isCaption = currentBlockIsCaption || tag == "figcaption"
                        )
                    }
                }
                appendBlock(block)
            } else if (tag == "p" && currentParagraphHadBreakOrNbsp && activeCell == null &&
                footnoteCaptureDepth == 0 && consecutiveBlankSpacers < 2
            ) {
                consecutiveBlankSpacers++
                val blockId = "c$chapterIndex-b${blockCounter++}"
                appendBlock(
                    EpubBlock.Paragraph(
                        id = blockId,
                        text = "",
                        spans = emptyList(),
                        style = activeBlockStyle,
                        anchorIds = activeAnchors.toSet(),
                        charOffset = charOffset,
                        isBlankSpacer = true
                    )
                )
                activeAnchors.clear()
            }
            currentParagraphHadBreakOrNbsp = false
            currentBlockIsCaption = false
            activeBlockTag = activeCell?.tag
            activeBlockStyle = activeCell?.style ?: BlockStyle()
        }

        private fun isInlineImage(
            attrs: Attributes?,
            decls: Map<String, String>,
            classes: Set<String>
        ): Boolean {
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            val wPx = rawW?.removeSuffix("px")?.toFloatOrNull()?.takeIf { rawW.endsWith("px") || rawW.all { c -> c.isDigit() || c == '.' } }
            val hPx = rawH?.removeSuffix("px")?.toFloatOrNull()?.takeIf { rawH.endsWith("px") || rawH.all { c -> c.isDigit() || c == '.' } }
            val wEm = rawW?.removeSuffix("em")?.toFloatOrNull()?.takeIf { rawW.endsWith("em") }
            val hEm = rawH?.removeSuffix("em")?.toFloatOrNull()?.takeIf { rawH.endsWith("em") }
            val display = decls["display"]?.trim()?.lowercase(Locale.ROOT)
            val verticalAlign = decls["vertical-align"]?.trim()?.lowercase(Locale.ROOT)
            val iconClass = classes.any { rawToken ->
                val token = rawToken.lowercase(Locale.ROOT)
                token in setOf("icon", "inline", "symbol", "emoji", "emoticon") ||
                    token.contains("icon") || token.contains("inline-image") || token.contains("symbol")
            }
            return iconClass || display == "inline" || verticalAlign in setOf("middle", "text-top", "text-bottom", "baseline") ||
                (wPx != null && wPx <= 96f) || (hPx != null && hPx <= 96f) ||
                (wEm != null && wEm <= 6f) || (hEm != null && hEm <= 3.5f)
        }

        private fun parseInlineImageSizeEm(
            attrs: Attributes?,
            decls: Map<String, String>,
            isFootnoteIcon: Boolean
        ): Pair<Float?, Float?> {
            if (isFootnoteIcon) return 0.95f to 0.95f
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            fun dimensionEm(raw: String?, maxEm: Float): Float? {
                if (raw.isNullOrBlank() || raw == "auto") return null
                val value = when {
                    raw.endsWith("px") -> raw.removeSuffix("px").toFloatOrNull()?.div(16f)
                    raw.endsWith("pt") -> raw.removeSuffix("pt").toFloatOrNull()?.div(12f)
                    raw.endsWith("em") || raw.endsWith("rem") -> CssStylesheet.parseEm(raw)
                    raw.endsWith("%") -> raw.removeSuffix("%").toFloatOrNull()?.div(100f)
                    // Unitless HTML width/height attributes are CSS pixels, not em values.
                    else -> raw.toFloatOrNull()?.div(16f)
                }
                return value?.takeIf { it > 0f }?.coerceIn(0.4f, maxEm)
            }
            val wEm = dimensionEm(rawW, 4.0f)
            val hEm = dimensionEm(rawH, 2.5f)
            return wEm to hEm
        }

        private fun parseImageDimensions(attrs: Attributes?, decls: Map<String, String>): Pair<Float?, Float?> {
            val rawW = (decls["width"] ?: attrs?.getValue("width"))?.trim()?.lowercase(Locale.ROOT)
            val rawH = (decls["height"] ?: attrs?.getValue("height"))?.trim()?.lowercase(Locale.ROOT)
            val widthRatio = when {
                rawW == null || rawW == "auto" -> null
                rawW.endsWith("%") -> rawW.removeSuffix("%").toFloatOrNull()?.let { (it / 100f).coerceIn(0.1f, 1.0f) }
                rawW.endsWith("px") -> rawW.removeSuffix("px").toFloatOrNull()?.let { (it / 360f).coerceIn(0.1f, 1.0f) }
                rawW.endsWith("em") -> rawW.removeSuffix("em").toFloatOrNull()?.let { (it / 20f).coerceIn(0.1f, 1.0f) }
                else -> rawW.toFloatOrNull()?.let { (it / 360f).coerceIn(0.1f, 1.0f) }
            }
            val numW = rawW?.removeSuffix("px")?.removeSuffix("%")?.removeSuffix("em")?.toFloatOrNull()
            val numH = rawH?.removeSuffix("px")?.removeSuffix("%")?.removeSuffix("em")?.toFloatOrNull()
            val aspectHint = if (numW != null && numH != null && numW > 0f && numH > 0f &&
                rawW?.endsWith("%") == rawH?.endsWith("%")
            ) {
                (numW / numH).coerceIn(0.2f, 5.0f)
            } else null
            return widthRatio to aspectHint
        }

        private fun defaultStyleForTag(tag: String): BlockStyle = when (tag) {
            "h1" -> BlockStyle(fontSizeScale = 1.45f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 1.0f, marginBottomEm = 0.6f)
            "h2" -> BlockStyle(fontSizeScale = 1.3f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.9f, marginBottomEm = 0.55f)
            "h3" -> BlockStyle(fontSizeScale = 1.18f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.7f, marginBottomEm = 0.45f)
            "h4" -> BlockStyle(fontSizeScale = 1.08f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.6f, marginBottomEm = 0.4f)
            "h5", "h6" -> BlockStyle(fontSizeScale = 1.0f, bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.35f)
            "blockquote" -> BlockStyle(textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, marginLeftEm = 0.9f, paddingLeftEm = 0.75f, quoteDepth = 1)
            "pre" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.65f, paddingTopEm = 0.5f, paddingBottomEm = 0.5f, paddingLeftEm = 0.7f, monospace = true)
            "li" -> BlockStyle(textAlign = TextAlignMode.START, marginBottomEm = 0.35f, marginLeftEm = 1.2f)
            "figcaption" -> BlockStyle(fontSizeScale = 0.88f, textAlign = TextAlignMode.CENTER, marginTopEm = 0.25f, marginBottomEm = 0.7f, textIndentEm = 0f)
            "center" -> BlockStyle(textAlign = TextAlignMode.CENTER, textIndentEm = 0f)
            "dt" -> BlockStyle(bold = true, textAlign = TextAlignMode.START, marginTopEm = 0.5f, marginBottomEm = 0.15f, textIndentEm = 0f)
            "dd" -> BlockStyle(textAlign = TextAlignMode.START, marginLeftEm = 1.5f, marginBottomEm = 0.35f, textIndentEm = 0f)
            else -> BlockStyle()
        }

        private fun parseHtmlAlign(raw: String?): TextAlignMode? = when (raw?.trim()?.lowercase(Locale.ROOT)) {
            "left", "start" -> TextAlignMode.START
            "center", "middle" -> TextAlignMode.CENTER
            "right", "end" -> TextAlignMode.END
            "justify" -> TextAlignMode.JUSTIFY
            else -> null
        }

        private fun formatListMarker(counter: Int?, listStyleType: String?, depth: Int): String {
            val type = listStyleType?.trim()?.lowercase(Locale.ROOT)
            if (type == "none") return ""
            return when (type) {
                "disc" -> "•"
                "circle" -> "◦"
                "square" -> "▪"
                "decimal" -> "${counter ?: 1}."
                "decimal-leading-zero" -> "%02d.".format(counter ?: 1)
                "lower-alpha", "lower-latin" -> "${toAlphaMarker(counter ?: 1, false)}."
                "upper-alpha", "upper-latin" -> "${toAlphaMarker(counter ?: 1, true)}."
                "lower-roman" -> "${toRoman(counter ?: 1).lowercase(Locale.ROOT)}."
                "upper-roman" -> "${toRoman(counter ?: 1)}."
                "cjk-ideographic", "simp-chinese-informal" -> "${toCjkNumeral(counter ?: 1)}、"
                else -> if (counter != null) "$counter." else when (depth % 3) {
                    1 -> "◦"
                    2 -> "▪"
                    else -> "•"
                }
            }
        }

        private fun toAlphaMarker(n: Int, upper: Boolean): String {
            val safe = n.coerceAtLeast(1)
            val base = if (upper) 'A' else 'a'
            val sb = StringBuilder()
            var v = safe
            while (v > 0) {
                v--
                sb.append((base.code + (v % 26)).toChar())
                v /= 26
            }
            return sb.reverse().toString()
        }

        private fun toRoman(n: Int): String {
            if (n !in 1..3999) return n.toString()
            val values = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
            val symbols = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
            var rem = n
            val sb = StringBuilder()
            for (i in values.indices) {
                while (rem >= values[i]) {
                    sb.append(symbols[i])
                    rem -= values[i]
                }
            }
            return sb.toString()
        }

        private fun toCjkNumeral(n: Int): String {
            val digits = charArrayOf('零', '一', '二', '三', '四', '五', '六', '七', '八', '九')
            return when {
                n in 1..9 -> digits[n].toString()
                n == 10 -> "十"
                n in 11..19 -> "十${digits[n % 10]}"
                n in 20..99 -> "${digits[n / 10]}十${if (n % 10 == 0) "" else digits[n % 10].toString()}"
                else -> n.toString()
            }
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
private val VOID_OPEN_REGEX = Regex(
    """(?i)<(area|base|br|col|embed|hr|img|input|link|meta|param|source|track|wbr)(\s[^>]*?)?>"""
)
private val VOID_CLOSE_REGEX = Regex(
    """(?i)</(area|base|br|col|embed|hr|img|input|link|meta|param|source|track|wbr)\s*>"""
)
private val BARE_AMP_REGEX = Regex("""&(?!(?:#[0-9]+|#[xX][0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);)""")
private val ILLEGAL_XML_CTRL_REGEX = Regex("""[\x00-\x08\x0B\x0C\x0E-\x1F]""")

private val HTML_ENTITY_NUMERIC_MAP = mapOf(
    // Spaces & typography
    "nbsp" to "&#160;", "ensp" to "&#8194;", "emsp" to "&#8195;", "thinsp" to "&#8201;",
    "mdash" to "&#8212;", "ndash" to "&#8211;", "hellip" to "&#8230;", "horbar" to "&#8213;",
    "ldquo" to "&#8220;", "rdquo" to "&#8221;", "lsquo" to "&#8216;", "rsquo" to "&#8217;",
    "sbquo" to "&#8218;", "bdquo" to "&#8222;", "laquo" to "&#171;", "raquo" to "&#187;",
    "lsaquo" to "&#8249;", "rsaquo" to "&#8250;", "middot" to "&#183;", "bull" to "&#8226;",
    "dagger" to "&#8224;", "Dagger" to "&#8225;", "permil" to "&#8240;", "prime" to "&#8242;",
    "Prime" to "&#8243;", "sect" to "&#167;", "para" to "&#182;", "copy" to "&#169;",
    "reg" to "&#174;", "trade" to "&#8482;", "shy" to "&#173;", "zwj" to "&#8205;",
    "zwnj" to "&#8204;", "lrm" to "&#8206;", "rlm" to "&#8207;",
    // Currency
    "cent" to "&#162;", "pound" to "&#163;", "curren" to "&#164;", "yen" to "&#165;",
    "euro" to "&#8364;",
    // Math & symbols
    "times" to "&#215;", "divide" to "&#247;", "plusmn" to "&#177;", "minus" to "&#8722;",
    "deg" to "&#176;", "micro" to "&#181;", "not" to "&#172;", "sup1" to "&#185;",
    "sup2" to "&#178;", "sup3" to "&#179;", "frac14" to "&#188;", "frac12" to "&#189;",
    "frac34" to "&#190;", "iexcl" to "&#161;", "iquest" to "&#191;", "brvbar" to "&#166;",
    "uml" to "&#168;", "macr" to "&#175;", "acute" to "&#180;", "cedil" to "&#184;",
    "ordf" to "&#170;", "ordm" to "&#186;", "fnof" to "&#402;",
    "forall" to "&#8704;", "part" to "&#8706;", "exist" to "&#8707;", "empty" to "&#8709;",
    "nabla" to "&#8711;", "isin" to "&#8712;", "notin" to "&#8713;", "ni" to "&#8715;",
    "prod" to "&#8719;", "sum" to "&#8721;", "lowast" to "&#8727;", "radic" to "&#8730;",
    "prop" to "&#8733;", "infin" to "&#8734;", "ang" to "&#8736;", "and" to "&#8743;",
    "or" to "&#8744;", "cap" to "&#8745;", "cup" to "&#8746;", "int" to "&#8747;",
    "there4" to "&#8756;", "sim" to "&#8764;", "cong" to "&#8773;", "asymp" to "&#8776;",
    "ne" to "&#8800;", "equiv" to "&#8801;", "le" to "&#8804;", "ge" to "&#8805;",
    "sub" to "&#8834;", "sup" to "&#8835;", "nsub" to "&#8836;", "sube" to "&#8838;",
    "supe" to "&#8839;", "oplus" to "&#8853;", "otimes" to "&#8855;", "perp" to "&#8869;",
    "sdot" to "&#8901;", "loz" to "&#9674;", "spades" to "&#9824;", "clubs" to "&#9827;",
    "hearts" to "&#9829;", "diams" to "&#9830;",
    // Arrows
    "larr" to "&#8592;", "uarr" to "&#8593;", "rarr" to "&#8594;", "darr" to "&#8595;",
    "harr" to "&#8596;", "crarr" to "&#8629;", "lArr" to "&#8656;", "uArr" to "&#8657;",
    "rArr" to "&#8658;", "dArr" to "&#8659;", "hArr" to "&#8660;",
    // Greek letters (upper & lower)
    "Alpha" to "&#913;", "Beta" to "&#914;", "Gamma" to "&#915;", "Delta" to "&#916;",
    "Epsilon" to "&#917;", "Zeta" to "&#918;", "Eta" to "&#919;", "Theta" to "&#920;",
    "Iota" to "&#921;", "Kappa" to "&#922;", "Lambda" to "&#923;", "Mu" to "&#924;",
    "Nu" to "&#925;", "Xi" to "&#926;", "Omicron" to "&#927;", "Pi" to "&#928;",
    "Rho" to "&#929;", "Sigma" to "&#931;", "Tau" to "&#932;", "Upsilon" to "&#933;",
    "Phi" to "&#934;", "Chi" to "&#935;", "Psi" to "&#936;", "Omega" to "&#937;",
    "alpha" to "&#945;", "beta" to "&#946;", "gamma" to "&#947;", "delta" to "&#948;",
    "epsilon" to "&#949;", "zeta" to "&#950;", "eta" to "&#951;", "theta" to "&#952;",
    "iota" to "&#953;", "kappa" to "&#954;", "lambda" to "&#955;", "mu" to "&#956;",
    "nu" to "&#957;", "xi" to "&#958;", "omicron" to "&#959;", "pi" to "&#960;",
    "rho" to "&#961;", "sigmaf" to "&#962;", "sigma" to "&#963;", "tau" to "&#964;",
    "upsilon" to "&#965;", "phi" to "&#966;", "chi" to "&#967;", "psi" to "&#968;",
    "omega" to "&#969;", "thetasym" to "&#977;", "upsih" to "&#978;", "piv" to "&#982;",
    // Common Latin-1 accented letters
    "Agrave" to "&#192;", "Aacute" to "&#193;", "Acirc" to "&#194;", "Atilde" to "&#195;",
    "Auml" to "&#196;", "Aring" to "&#197;", "AElig" to "&#198;", "Ccedil" to "&#199;",
    "Egrave" to "&#200;", "Eacute" to "&#201;", "Ecirc" to "&#202;", "Euml" to "&#203;",
    "Igrave" to "&#204;", "Iacute" to "&#205;", "Icirc" to "&#206;", "Iuml" to "&#207;",
    "Ntilde" to "&#209;", "Ograve" to "&#210;", "Oacute" to "&#211;", "Ocirc" to "&#212;",
    "Otilde" to "&#213;", "Ouml" to "&#214;", "Oslash" to "&#216;", "Ugrave" to "&#217;",
    "Uacute" to "&#218;", "Ucirc" to "&#219;", "Uuml" to "&#220;", "Yacute" to "&#221;",
    "szlig" to "&#223;", "agrave" to "&#224;", "aacute" to "&#225;", "acirc" to "&#226;",
    "atilde" to "&#227;", "auml" to "&#228;", "aring" to "&#229;", "aelig" to "&#230;",
    "ccedil" to "&#231;", "egrave" to "&#232;", "eacute" to "&#233;", "ecirc" to "&#234;",
    "euml" to "&#235;", "igrave" to "&#236;", "iacute" to "&#237;", "icirc" to "&#238;",
    "iuml" to "&#239;", "ntilde" to "&#241;", "ograve" to "&#242;", "oacute" to "&#243;",
    "ocirc" to "&#244;", "otilde" to "&#245;", "ouml" to "&#246;", "oslash" to "&#248;",
    "ugrave" to "&#249;", "uacute" to "&#250;", "ucirc" to "&#251;", "uuml" to "&#252;",
    "yacute" to "&#253;", "yuml" to "&#255;", "OElig" to "&#338;", "oelig" to "&#339;"
)
private val NAMED_ENTITY_REGEX = Regex("&([a-zA-Z]+);")

/**
 * Normalizes common HTML5/quirky XHTML constructs before strict SAX parsing:
 * - Removes illegal XML 1.0 control characters.
 * - Self-closes HTML void elements (`<br>`, `<img ...>`, `<hr>`, etc.).
 * - Escapes bare `&` that are not part of a numeric or named entity reference.
 */
internal fun sanitizeHtmlCompat(xml: String): String {
    var s = ILLEGAL_XML_CTRL_REGEX.replace(xml, "")
    // Strip stray closing tags for HTML void elements before self-closing open tags
    s = VOID_CLOSE_REGEX.replace(s, "")
    s = VOID_OPEN_REGEX.replace(s) { m ->
        if (m.value.trimEnd().endsWith("/>")) m.value
        else "<${m.groupValues[1]}${m.groupValues[2]}/>"
    }
    s = BARE_AMP_REGEX.replace(s, "&amp;")
    return s
}

/**
 * Strips DOCTYPE declarations safely (preventing XXE while avoiding SAX rejection of
 * standard XHTML 1.1 EPUBs), optionally sanitizes quirky HTML constructs (ONLY for
 * chapter XHTML, never for OPF/NCX/container where `<meta property="...">text</meta>` is valid XML),
 * and replaces HTML named entities with numeric references.
 */
internal fun preprocessXhtmlForSax(xml: String, htmlCompat: Boolean = false): String {
    val noDoctype = DOCTYPE_REGEX.replace(xml, "")
    val cleaned = if (htmlCompat) {
        sanitizeHtmlCompat(noDoctype)
    } else {
        BARE_AMP_REGEX.replace(ILLEGAL_XML_CTRL_REGEX.replace(noDoctype, ""), "&amp;")
    }
    return NAMED_ENTITY_REGEX.replace(cleaned) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp", "lt", "gt", "quot", "apos" -> m.value
            else -> HTML_ENTITY_NUMERIC_MAP[name]
                ?: HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)]
                ?: run {
                    EpubDiagnostics.record("xhtml", "entity", "未识别实体: &${name};")
                    "&amp;$name;"
                }
        }
    }
}

private fun parseXmlSafe(xml: String, handler: DefaultHandler, htmlCompat: Boolean = false): Boolean? {
    return try {
        val sanitized = preprocessXhtmlForSax(xml, htmlCompat = htmlCompat)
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
    } catch (e: Throwable) {
        EpubDiagnostics.record(
            if (htmlCompat) "xhtml" else "xml",
            "parseXmlSafe",
            "${e.javaClass.simpleName}: ${e.message ?: "unknown error"}"
        )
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
    var s = NAMED_ENTITY_REGEX.replace(text) { m ->
        val name = m.groupValues[1]
        when (name) {
            "amp" -> "&"
            "lt" -> "<"
            "gt" -> ">"
            "quot" -> "\""
            "apos" -> "'"
            else -> {
                val numRef = HTML_ENTITY_NUMERIC_MAP[name]
                    ?: HTML_ENTITY_NUMERIC_MAP[name.lowercase(Locale.ROOT)]
                if (numRef != null && numRef.startsWith("&#") && numRef.endsWith(";")) {
                    val cp = numRef.substring(2, numRef.length - 1).toIntOrNull()
                    if (cp != null) String(Character.toChars(cp)) else m.value
                } else m.value
            }
        }
    }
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

<a id="appsrcmainjavacomyuedureaderengineimportservicekt"></a>
## 21. `app/src/main/java/com/yuedu/reader/engine/ImportService.kt`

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

<a id="appsrcmainjavacomyuedureaderenginenativeengineskt"></a>
## 22. `app/src/main/java/com/yuedu/reader/engine/NativeEngines.kt`

```kotlin
package com.yuedu.reader.engine

import com.yuedu.reader.R
import com.yuedu.reader.data.BookReadingStatus
import com.yuedu.reader.data.ThoughtNote
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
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
 * Full WebDAV sync engine over OkHttp.
 *
 * Uses OkHttp instead of `HttpURLConnection` because JDK/Android `HttpURLConnection`
 * rejects WebDAV methods (`PROPFIND`, `MKCOL`) with `ProtocolException` before any
 * network request is sent. OkHttp also preserves `PROPFIND` across 301/302 redirects
 * (e.g. IIS `/webdav` -> `/webdav/`).
 *
 * - Remote layout: `<baseUrl>/yuedu/sync_state.json` and `<baseUrl>/yuedu/books/<sha256>.epub`.
 * - Conditional uploads use HTTP `If-Match` ETag; on HTTP 412 conflict, automatically
 *   re-pulls and re-merges via [SyncMergeEngine].
 * - Removes deleted remote book files cleanly after tombstone merge.
 */
class WebDavSyncEngine(
    private val client: OkHttpClient = defaultClient(),
    private val requireHttps: Boolean = true
) {
    private fun authHeader(user: String, password: String): String =
        Credentials.basic(user, password, Charsets.UTF_8)

    private fun isSchemeAllowed(url: String): Boolean =
        if (requireHttps) url.startsWith("https://", ignoreCase = true)
        else url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)

    suspend fun testWebDav(url: String, user: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val cleanUrl = url.trim().trimEnd('/')
            if (!isSchemeAllowed(cleanUrl)) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_https_required))
            }
            if (user.isBlank() || password.isBlank()) {
                return@withContext Result.failure(LocalizedEngineException(R.string.error_credentials_required))
            }
            try {
                val propfindXml = """<?xml version="1.0" encoding="utf-8"?>
                    <propfind xmlns="DAV:"><prop><resourcetype/></prop></propfind>""".trimIndent()
                val request = Request.Builder()
                    .url(cleanUrl)
                    .method("PROPFIND", propfindXml.toRequestBody(XML_MEDIA_TYPE))
                    .header("Depth", "0")
                    .header("Authorization", authHeader(user, password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    when (resp.code) {
                        in 200..299 -> Result.success(Unit) // includes 207 Multi-Status
                        401, 403 -> Result.failure(LocalizedEngineException(R.string.error_credentials_invalid))
                        404, 405, 409 -> Result.failure(LocalizedEngineException(R.string.error_webdav_path_invalid))
                        else -> Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
                    }
                }
            } catch (_: SSLException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_tls))
            } catch (_: UnknownHostException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_dns))
            } catch (_: SocketTimeoutException) {
                Result.failure(LocalizedEngineException(R.string.error_webdav_timeout))
            } catch (_: Exception) {
                Result.failure(LocalizedEngineException(R.string.sync_connection_failed))
            }
        }

    suspend fun syncSnapshot(
        config: WebDavConfig,
        local: SyncSnapshot,
        knownEtag: String?,
        conflictTag: String
    ): WebDavSyncResult = withContext(Dispatchers.IO) {
        if (!isSchemeAllowed(config.normalizedBaseUrl) || config.user.isBlank() || config.password.isBlank()) {
            return@withContext WebDavSyncResult.AuthExpired
        }
        try {
            ensureRemoteDirs(config)
            var lastConflictEtag: String? = null
            var skipIfMatch = false
            var merged = local
            for (attempt in 0 until MAX_SYNC_ATTEMPTS) {
                val (remotePair, remoteRawJson) = fetchRemoteSnapshotWithRaw(config)
                val (remote, fetchedEtag) = remotePair
                if (remote != null && remote.schemaVersion > SyncSnapshot.CURRENT_SCHEMA_VERSION) {
                    return@withContext WebDavSyncResult.VersionTooOld
                }
                merged = if (remote != null) {
                    SyncMergeEngine.mergeSnapshots(local, remote, conflictTag)
                } else {
                    local
                }
                val isCreate = remote == null
                // Never send a stale local ETag when the remote file is missing (404).
                // On initial create use If-None-Match: *.
                // Before falling back without If-Match after repeated HTTP 412 on the same strong ETag,
                // save a remote backup copy so another client's data is never silently lost.
                val strongFetched = fetchedEtag?.takeIf(::isStrongEtag)
                val sameRejectedEtag = strongFetched != null && strongFetched == lastConflictEtag
                val fallbackOverwrite = !isCreate && (skipIfMatch || sameRejectedEtag)
                if (fallbackOverwrite && !remoteRawJson.isNullOrBlank()) {
                    backupRemoteSnapshot(config, remoteRawJson)
                }
                val etagToMatch = when {
                    isCreate -> null
                    fallbackOverwrite -> null
                    else -> strongFetched
                }
                val uploadRes = uploadRemoteSnapshot(config, merged, etagToMatch, isCreate = isCreate)
                when (uploadRes) {
                    is UploadSnapshotResult.Ok -> {
                        val savedEtag = uploadRes.etag?.takeIf(::isStrongEtag)
                        return@withContext WebDavSyncResult.Success(merged, savedEtag)
                    }
                    UploadSnapshotResult.Conflict -> {
                        // If we already retried without If-Match, stop and report failure.
                        if (etagToMatch == null) {
                            skipIfMatch = false
                        } else {
                            // Remember the rejected ETag: if the next GET returns the exact same ETag,
                            // the server is rejecting If-Match itself (not a concurrent write).
                            lastConflictEtag = strongFetched
                        }
                        if (attempt + 1 < MAX_SYNC_ATTEMPTS) {
                            delay(150L * (attempt + 1))
                        }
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
            try {
                ensureRemoteDirs(config)
                val request = Request.Builder()
                    .url(endpoint)
                    .put(localFile.asRequestBody(EPUB_MEDIA_TYPE))
                    .header("Authorization", authHeader(config.user, config.password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.code in 200..299) Result.success(Unit)
                    else Result.failure(HttpStatusException(resp.code))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun deleteRemoteBook(config: WebDavConfig, sha256: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (sha256.isBlank()) return@withContext Result.success(Unit)
            val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
            try {
                val request = Request.Builder()
                    .url(endpoint)
                    .delete()
                    .header("Authorization", authHeader(config.user, config.password))
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (resp.code in 200..299 || resp.code == 404) Result.success(Unit)
                    else Result.failure(HttpStatusException(resp.code))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun downloadBook(config: WebDavConfig, sha256: String, targetFile: File): Flow<Int> = flow {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR/$sha256.epub"
        val tempFile = File(targetFile.parentFile, "dl-${System.nanoTime()}.epub")
        try {
            val request = Request.Builder()
                .url(endpoint)
                .get()
                .header("Authorization", authHeader(config.user, config.password))
                .build()
            client.newCall(request).execute().use { resp ->
                if (resp.code !in 200..299) {
                    throw HttpStatusException(resp.code)
                }
                val body = resp.body ?: throw IOException("Empty response body")
                val contentLength = body.contentLength()
                val hasKnownLength = contentLength > 0L
                var downloaded = 0L
                var lastEmitted = Int.MIN_VALUE
                if (!hasKnownLength) {
                    emit(-1)
                }
                body.byteStream().use { input ->
                    tempFile.outputStream().use { output ->
                        val buf = ByteArray(16 * 1024)
                        while (true) {
                            val read = input.read(buf)
                            if (read < 0) break
                            output.write(buf, 0, read)
                            downloaded += read
                            if (hasKnownLength) {
                                val pct = ((downloaded * 100L) / contentLength).toInt().coerceIn(0, 99)
                                if (lastEmitted == Int.MIN_VALUE || pct >= lastEmitted + 5) {
                                    emit(pct)
                                    lastEmitted = pct
                                }
                            }
                        }
                    }
                }
            }
            if (sha256.isNotBlank() && sha256.length == 64 && sha256.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                val actualHash = sha256Hex(tempFile)
                if (!actualHash.equals(sha256, ignoreCase = true)) {
                    throw IOException("下载文件校验失败（SHA-256 不匹配）")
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
        }
    }.flowOn(Dispatchers.IO)

    private fun ensureRemoteDirs(config: WebDavConfig) {
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_ROOT_DIR")
        mkcolIgnoreExists(config, "${config.normalizedBaseUrl}/$REMOTE_BOOKS_DIR")
    }

    private fun mkcolIgnoreExists(config: WebDavConfig, url: String) {
        val request = Request.Builder()
            .url(url)
            .method("MKCOL", null)
            .header("Authorization", authHeader(config.user, config.password))
            .build()
        runCatching {
            client.newCall(request).execute().use {
                // 201 Created, 405 Already Exists, etc.
            }
        }
    }

    private fun remoteExists(config: WebDavConfig, url: String): Boolean {
        val request = Request.Builder()
            .url(url)
            .head()
            .header("Authorization", authHeader(config.user, config.password))
            .build()
        return runCatching {
            client.newCall(request).execute().use { resp -> resp.code in 200..299 }
        }.getOrDefault(false)
    }

    private fun fetchRemoteSnapshotWithRaw(config: WebDavConfig): Pair<Pair<SyncSnapshot?, String?>, String?> {
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        val request = Request.Builder()
            .url(endpoint)
            .get()
            .header("Authorization", authHeader(config.user, config.password))
            .header("Cache-Control", "no-cache")
            .header("Accept-Encoding", "identity")
            .build()
        client.newCall(request).execute().use { resp ->
            return when (resp.code) {
                404 -> (null to null) to null
                in 200..299 -> {
                    val etag = resp.header("ETag")
                    val text = resp.body?.string().orEmpty()
                    (deserializeSnapshot(text) to etag) to text
                }
                else -> throw HttpStatusException(resp.code)
            }
        }
    }

    private fun backupRemoteSnapshot(config: WebDavConfig, rawJson: String) {
        val backupPath = "yuedu/sync_state.backup.${System.currentTimeMillis()}.json"
        val endpoint = "${config.normalizedBaseUrl}/$backupPath"
        runCatching {
            val request = Request.Builder()
                .url(endpoint)
                .put(rawJson.toByteArray(Charsets.UTF_8).toRequestBody(JSON_MEDIA_TYPE))
                .header("Authorization", authHeader(config.user, config.password))
                .build()
            client.newCall(request).execute().use { /* best-effort backup */ }
        }
    }

    private sealed interface UploadSnapshotResult {
        data class Ok(val etag: String?) : UploadSnapshotResult
        data object Conflict : UploadSnapshotResult
    }

    private fun uploadRemoteSnapshot(
        config: WebDavConfig,
        snapshot: SyncSnapshot,
        ifMatchEtag: String?,
        isCreate: Boolean = false
    ): UploadSnapshotResult {
        val payload = serializeSnapshot(snapshot).toByteArray(Charsets.UTF_8)
        val endpoint = "${config.normalizedBaseUrl}/$REMOTE_STATE_PATH"
        val builder = Request.Builder()
            .url(endpoint)
            .put(payload.toRequestBody(JSON_MEDIA_TYPE))
            .header("Authorization", authHeader(config.user, config.password))
        when {
            isCreate -> builder.header("If-None-Match", "*")
            isStrongEtag(ifMatchEtag) -> builder.header("If-Match", ifMatchEtag!!.trim())
        }
        client.newCall(builder.build()).execute().use { resp ->
            return when (resp.code) {
                in 200..299 -> UploadSnapshotResult.Ok(resp.header("ETag"))
                412 -> UploadSnapshotResult.Conflict
                else -> throw HttpStatusException(resp.code)
            }
        }
    }

    private class HttpStatusException(val code: Int) : IOException("HTTP $code")

    companion object {
        private const val MAX_SYNC_ATTEMPTS = 4
        private const val REMOTE_ROOT_DIR = "yuedu"

        internal fun isStrongEtag(etag: String?): Boolean {
            val trimmed = etag?.trim().orEmpty()
            if (trimmed.isEmpty() || trimmed == "*") return false
            if (trimmed.startsWith("W/", ignoreCase = true)) return false
            return true
        }
        private const val REMOTE_BOOKS_DIR = "yuedu/books"
        private const val REMOTE_STATE_PATH = "yuedu/sync_state.json"

        private val XML_MEDIA_TYPE = "application/xml; charset=utf-8".toMediaType()
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
        private val EPUB_MEDIA_TYPE = "application/epub+zip".toMediaType()

        /**
         * Uses standard platform TLS & hostname verification.
         * For self-signed WebDAV servers, users can install their CA certificate and rely on
         * `res/xml/network_security_config.xml` (trusts system + user CAs) rather than disabling TLS.
         */
        private fun defaultClient(): OkHttpClient {
            return OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .followRedirects(true)
                .build()
        }

        /** Computes lowercase SHA-256 hex digest of [file] for download integrity verification. */
        fun sha256Hex(file: java.io.File): String {
            val md = java.security.MessageDigest.getInstance("SHA-256")
            file.inputStream().use { input ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    md.update(buf, 0, n)
                }
            }
            return md.digest().joinToString("") { "%02x".format(it) }
        }

        /** Per-device sync file paths to avoid multi-device write conflicts. */
        fun deviceProgressPath(deviceId: String): String = "yuedu/progress/${deviceId}.json"
        fun deviceNotesPath(deviceId: String): String = "yuedu/notes/${deviceId}.json"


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
                        put("addedAt", b.addedAt)
                        put("updatedAt", b.updatedAt)
                        put("progressUpdatedAt", b.progressUpdatedAt)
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

            val delBooksObj = JSONObject()
            snapshot.deletedBookHashes.forEach { (hash, ts) ->
                if (hash.isNotBlank()) delBooksObj.put(hash, ts)
            }
            root.put("deletedBookHashes", delBooksObj)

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
                        updatedAt = o.optLong("updatedAt", 0L),
                        addedAt = if (o.has("addedAt")) o.optLong("addedAt", o.optLong("updatedAt", 0L)) else o.optLong("updatedAt", 0L),
                        progressUpdatedAt = if (o.has("progressUpdatedAt")) {
                            o.optLong("progressUpdatedAt", 0L)
                        } else {
                            if (o.optInt("progressPct", 0) > 0) o.optLong("updatedAt", 0L) else 0L
                        }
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
            val delBooks = mutableMapOf<String, Long>()
            val delBooksObj = root.optJSONObject("deletedBookHashes")
            if (delBooksObj != null) {
                val keys = delBooksObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key.isNotBlank()) delBooks[key] = delBooksObj.optLong(key, 0L)
                }
            } else {
                root.optJSONArray("deletedBookHashes")?.let { arr ->
                    for (i in 0 until arr.length()) {
                        arr.optString(i).takeIf(String::isNotBlank)?.let { delBooks[it] = 0L }
                    }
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

<a id="appsrcmainjavacomyuedureaderenginereaderenginekt"></a>
## 23. `app/src/main/java/com/yuedu/reader/engine/ReaderEngine.kt`

```kotlin
package com.yuedu.reader.engine

import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

/**
 * Stable identity key for a laid-out page across horizontal paging, vertical slicing,
 * and `Picture` / bitmap caches. Always includes [chapterIndex] so identically formatted
 * pages from different chapters never collide.
 */
data class PageKey(
    val chapterIndex: Int,
    val pageIndex: Int,
    val layoutRevision: Int
)

/** Explicit result returned by suspending navigation requests (replaces 500ms fallback timers). */
sealed interface NavResult {
    data class Arrived(val position: ReadingPosition) : NavResult
    data class Failed(val reason: String) : NavResult
}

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
 * Note: theme/colors are intentionally kept out of [LayoutKey] so switching themes
 * only repaints display lists without clearing pagination caches.
 */
data class ReaderPreferences(
    val fontSizeSp: Float = DEFAULT_FONT_SIZE_SP.toFloat(),
    val lineHeightMultiplier: Float = DEFAULT_LINE_HEIGHT_RATIO,
    val horizontalMarginDp: Float = 28f,
    val verticalMarginDp: Float = 32f,
    val topMarginDp: Float = 28f,
    val bottomMarginDp: Float = 24f,
    val isVerticalScroll: Boolean = true,
    val isDualPage: Boolean = false,
    val longPressSelect: Boolean = true,
    val fontKey: String = FONT_SYSTEM,
    val fontFilePath: String? = null,
    val themeIndex: Int = 0
) {
    companion object {
        const val DEFAULT_FONT_SIZE_SP = 18
        const val DEFAULT_LINE_HEIGHT_RATIO = 1.9f
        const val FONT_SYSTEM = "system"
        const val FONT_SOURCE_HAN_SERIF = "source-han-serif"
    }
}

data class TextSelection(
    val text: String,
    val start: Locator,
    val end: Locator,
    val chapterIndex: Int = start.chapterId.removePrefix("chapter-").toIntOrNull() ?: 0,
    val startOffsetCp: Int = start.charOffset,
    val endOffsetCp: Int = end.charOffset
)

data class Sentence(
    val text: String,
    val locator: Locator
)

data class TocItem(
    val id: String,
    val title: String,
    val index: Int,
    val fragment: String = "",
    val level: Int = 0,
    val charOffset: Int = 0
)

/** One-shot scroll command emitted by the engine for vertical scroll mode. */
data class ScrollCommand(
    val seq: Long,
    val chapterIndex: Int,
    val targetCharOffsetCp: Int = 0,
    val targetSliceIndex: Int = 0
)

/** Explicit lifecycle state of the reader engine for loading/progress feedback. */
sealed interface EngineState {
    data class Opening(val stage: String) : EngineState
    data object Ready : EngineState
    data object Paginating : EngineState
    data class Failed(val reason: String) : EngineState
}

/** A single page entry inside the horizontal pager window. */
data class PagerPageItem(
    val key: PageKey,
    val fragment: PageFragmentResult
)

/** Immutable viewport layout output consumed by the UI renderer (no Composable in engine). */
data class ReaderRenderState(
    val isVerticalScroll: Boolean = false,
    val isDualPage: Boolean = false,
    val chapterIndex: Int = 0,
    val currentPage: Int = 0,
    val visiblePages: List<PageFragmentResult> = emptyList(),
    val prevPages: List<PageFragmentResult> = emptyList(),
    val nextPages: List<PageFragmentResult> = emptyList(),
    val prevChapterIndex: Int = chapterIndex,
    val prevPageIndex: Int = 0,
    val nextChapterIndex: Int = chapterIndex,
    val nextPageIndex: Int = 0,
    val scrollChunks: List<ScrollChunkData> = emptyList(),
    val scrollCommand: ScrollCommand? = null,
    val layoutRevision: Int = 0,
    val isPaginating: Boolean = false,
    val imageFile: File? = null
)

data class ScrollChunkData(
    val key: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val totalCodePoints: Int,
    val fragment: PageFragmentResult,
    val sliceIndex: Int = 0,
    val pageKey: PageKey = PageKey(chapterIndex, sliceIndex, 0)
)

interface ReaderEngine {
    suspend fun open(
        bookFile: File,
        canonicalBookId: String? = null,
        onStage: ((String) -> Unit)? = null
    ): OpenResult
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
    val tocState: StateFlow<List<TocItem>>
        get() = kotlinx.coroutines.flow.MutableStateFlow(toc)
    val position: StateFlow<ReadingPosition>
    val selection: StateFlow<TextSelection?>
    val renderState: StateFlow<ReaderRenderState>
    val preferences: StateFlow<ReaderPreferences>
    val engineState: StateFlow<EngineState>
        get() = _defaultReadyState

    /**
     * Suspends until the target page/slice is laid out and ready to render.
     * A newer call cancels any in-flight previous navigation request.
     */
    suspend fun goTo(target: Locator): NavResult =
        runCatching {
            goTo(target, userInitiated = true)
            NavResult.Arrived(position.value)
        }.getOrElse { NavResult.Failed(it.message ?: "Navigation failed") }

    suspend fun goToTocItemSuspending(tocItem: TocItem): NavResult =
        runCatching {
            goToTocItem(tocItem)
            NavResult.Arrived(position.value)
        }.getOrElse { NavResult.Failed(it.message ?: "TOC navigation failed") }

    fun goTo(locator: Locator, userInitiated: Boolean = true)
    fun openLink(href: String, chapterIndex: Int) {}
    fun goToTocItem(tocItem: TocItem)
    fun nextPage()
    fun previousPage()
    fun apply(preferences: ReaderPreferences)
    fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean)
    fun onScrollChanged(chapterIndex: Int, scrollFraction: Float)
    fun onScrollOffsetChanged(chapterIndex: Int, scrollOffsetPx: Int) {
        onScrollChanged(chapterIndex, 0f)
    }
    fun onVisibleSlice(chapterIndex: Int, sliceIndex: Int, offsetPx: Int) {
        onScrollOffsetChanged(chapterIndex, offsetPx)
    }
    fun consumeScrollCommand(seq: Long) {}
    fun readImageBytes(entryPath: String): ByteArray? = null
    fun onLongPress(fragment: PageFragmentResult, tapX: Float, tapY: Float)
    fun updateSelection(chapterIndex: Int, startOffsetCp: Int, endOffsetCp: Int) {}
    fun clearSelection()
    fun sentences(from: Locator): Flow<Sentence>
    suspend fun resolveFootnote(href: String, currentChapterIndex: Int): List<EpubBlock>? = null
}

fun interface BookSessionFactory {
    fun create(bookId: String): BookSession
}

private val _defaultReadyState: StateFlow<EngineState> = kotlinx.coroutines.flow.MutableStateFlow(EngineState.Ready)
```

<a id="appsrcmainjavacomyuedureaderenginereaderpalettekt"></a>
## 24. `app/src/main/java/com/yuedu/reader/engine/ReaderPalette.kt`

```kotlin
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
```

<a id="appsrcmainjavacomyuedureaderenginereadinglocatorresolverkt"></a>
## 25. `app/src/main/java/com/yuedu/reader/engine/ReadingLocatorResolver.kt`

```kotlin
package com.yuedu.reader.engine

internal class ReadingLocatorResolver {
    fun resolveOffset(
        text: String,
        codePointIndex: CodePointIndex?,
        currentOffset: Int,
        textLength: Int,
        savedAfter: String,
        fragmentOffset: Int?
    ): Int {
        var offset = currentOffset
        val currentUtf16 = codePointIndex?.codePointToUtf16(offset)
            ?: ChineseTextLayout.codePointToUtf16Index(text, offset)
        var snippetMatched = savedAfter.isNotBlank() && text.startsWith(savedAfter, currentUtf16)

        if (savedAfter.isNotBlank() && !snippetMatched) {
            val matchedUtf16 = findClosestIndex(text, savedAfter, currentUtf16)
            if (matchedUtf16 >= 0) {
                offset = codePointIndex?.utf16ToCodePoint(matchedUtf16)
                    ?: ChineseTextLayout.utf16ToCodePointIndex(text, matchedUtf16)
                snippetMatched = true
            }
        }

        if (!snippetMatched && (offset <= 0 || savedAfter.isNotBlank()) && fragmentOffset != null) {
            offset = fragmentOffset
        }
        return offset.coerceIn(0, textLength.coerceAtLeast(0))
    }

    fun extractBeforeAfter(
        text: String,
        codePointIndex: CodePointIndex?,
        codePointOffset: Int
    ): Pair<String, String> {
        if (text.isEmpty()) return "" to ""
        val utf16Idx = codePointIndex?.codePointToUtf16(codePointOffset)
            ?: ChineseTextLayout.codePointToUtf16Index(text, codePointOffset)
        val beforeStartCp = (codePointOffset - 32).coerceAtLeast(0)
        val beforeStartUtf16 = codePointIndex?.codePointToUtf16(beforeStartCp)
            ?: ChineseTextLayout.codePointToUtf16Index(text, beforeStartCp)
        val afterEndCp = codePointOffset + 32
        val afterEndUtf16 = codePointIndex?.codePointToUtf16(afterEndCp)
            ?: ChineseTextLayout.codePointToUtf16Index(text, afterEndCp)
        return text.substring(beforeStartUtf16, utf16Idx) to text.substring(utf16Idx, afterEndUtf16)
    }

    private fun findClosestIndex(haystack: String, probe: String, targetOffset: Int): Int {
        if (probe.isEmpty() || haystack.isEmpty()) return -1
        var bestIdx = -1
        var bestDist = Int.MAX_VALUE
        var idx = haystack.indexOf(probe)
        while (idx >= 0) {
            val dist = kotlin.math.abs(idx - targetOffset)
            if (dist < bestDist) {
                bestDist = dist
                bestIdx = idx
            }
            idx = haystack.indexOf(probe, idx + 1)
        }
        return bestIdx
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginereadingprogressindexkt"></a>
## 26. `app/src/main/java/com/yuedu/reader/engine/ReadingProgressIndex.kt`

```kotlin
package com.yuedu.reader.engine

import java.util.concurrent.atomic.AtomicReferenceArray

/**
 * Weights chapters by extracted body text when available and uses EPUB entry sizes
 * as a calibrated estimate for chapters that have not been opened yet.
 */
internal class ReadingProgressIndex(private val entrySizes: LongArray) {
    private val textLengths = AtomicReferenceArray<Int>(entrySizes.size)

    fun recordTextLength(chapterIndex: Int, textLength: Int) {
        if (chapterIndex in entrySizes.indices) {
            textLengths.set(chapterIndex, textLength.coerceAtLeast(1))
        }
    }

    fun progress(chapterIndex: Int, charOffset: Int): Float {
        if (entrySizes.isEmpty()) return 0f
        val targetChapter = chapterIndex.coerceIn(entrySizes.indices)
        val bytesPerCodePoint = calibratedBytesPerCodePoint()
        var totalWeight = 0.0
        var precedingWeight = 0.0
        var chapterLength = 1.0
        for (index in entrySizes.indices) {
            val weight = textLengths.get(index)?.toDouble()
                ?: (entrySizes[index].coerceAtLeast(1L).toDouble() / bytesPerCodePoint).coerceAtLeast(1.0)
            totalWeight += weight
            if (index < targetChapter) precedingWeight += weight
            if (index == targetChapter) chapterLength = weight
        }
        val fraction = (charOffset.coerceAtLeast(0) / chapterLength).coerceIn(0.0, 1.0)
        return ((precedingWeight + chapterLength * fraction) / totalWeight.coerceAtLeast(1.0))
            .toFloat().coerceIn(0f, 1f)
    }

    private fun calibratedBytesPerCodePoint(): Double {
        var knownBytes = 0.0
        var knownCodePoints = 0.0
        entrySizes.indices.forEach { index ->
            val length = textLengths.get(index)
            if (length != null) {
                knownBytes += entrySizes[index].coerceAtLeast(1L).toDouble()
                knownCodePoints += length
            }
        }
        return if (knownCodePoints > 0.0) knownBytes / knownCodePoints else 1.0
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginerealreaderenginekt"></a>
## 27. `app/src/main/java/com/yuedu/reader/engine/RealReaderEngine.kt`

```kotlin
package com.yuedu.reader.engine

import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import java.io.File
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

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
    @Volatile
    private var activeFontKey: String = ReaderPreferences.FONT_SYSTEM

    @Volatile
    private var activeFontPath: String? = null

    override fun setFont(fontKey: String, fontFilePath: String?) {
        activeFontKey = fontKey
        activeFontPath = fontFilePath
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface =
        TypefaceFactory.resolve(monospace, fontKey, fontFilePath)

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
 * - Opens a lazy ZIP index (metadata, spine, TOC, global CSS only) without parsing
 *   every chapter or unused embedded fonts upfront.
 * - Keeps a single [EpubPackageParser.LazyEpubArchive] handle open for chapter and image reads.
 * - Paginates on a dedicated single-thread executor dispatcher,
 *   so caches are race-free and the main thread never blocks on pagination.
 * - Separates the true reading anchor (href + code-point offset + context) from derived page indices.
 */
class RealReaderEngine(
    private val textShaperFactory: () -> TextShaper = { AndroidTextShaper() }
) : ReaderEngine, BookSessionFactory {
    private val sessions = ConcurrentHashMap<String, RealBookSession>()

    override suspend fun open(
        bookFile: File,
        canonicalBookId: String?,
        onStage: ((String) -> Unit)?
    ): OpenResult = withContext(Dispatchers.IO) {
        when (val result = EpubPackageParser.openLazy(bookFile, onStage)) {
            is EpubPackageParser.LazyOpenResult.Corrupt -> OpenResult.Corrupt(result.reason)
            is EpubPackageParser.LazyOpenResult.DrmProtected -> OpenResult.DrmProtected(result.reason)
            is EpubPackageParser.LazyOpenResult.Success -> {
                val bookId = canonicalBookId?.takeIf(String::isNotBlank)
                    ?: ImportHashHelper.sha256(bookFile)
                onStage?.invoke("正在准备阅读环境…")
                val session = RealBookSession(
                    bookId = bookId,
                    bookFile = bookFile,
                    lazyArchive = result.archive,
                    shaper = textShaperFactory(),
                    onClosed = { id -> sessions.remove(id) }
                )
                sessions[bookId] = session
                OpenResult.Success(session, result.archive.metadata)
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
    val isVerticalScroll: Boolean,
    val fontKey: String
)

private data class ViewportState(
    val widthPx: Float,
    val heightPx: Float,
    val density: Float,
    val isDual: Boolean
)

/** Thin compatibility wrapper delegating to [ReaderPalette]. */
object ReaderThemePalette {
    data class ThemeArgb(val bgArgb: Long, val fgArgb: Long)

    val themes: List<ThemeArgb> = ReaderPalette.ALL.map { p ->
        ThemeArgb(
            bgArgb = p.background.toLong() and 0xFFFFFFFFL,
            fgArgb = p.text.toLong() and 0xFFFFFFFFL
        )
    }

    fun argbFor(themeIndex: Int): ThemeArgb = themes.getOrElse(themeIndex) { themes.first() }
}

private class RealBookSession(
    override val bookId: String,
    private val bookFile: File,
    private val lazyArchive: EpubPackageParser.LazyEpubArchive,
    private val shaper: TextShaper,
    private val onClosed: (String) -> Unit = {}
) : BookSession {
    @Volatile
    private var closed = false
    @Volatile private var currentBookContext: BookContext = BookContext()
    @Volatile private var baselineComputed = false
    @Volatile private var layoutThreadId: Long = -1L

    // A true dedicated thread is required because cache ownership is thread-confined.
    // limitedParallelism(1) serializes tasks but may resume them on different pool threads.
    private val layoutDispatcher = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "YueduLayout").apply { isDaemon = true }
    }.asCoroutineDispatcher()
    private val sessionScope = CoroutineScope(SupervisorJob() + layoutDispatcher)
    private val imageSizeCache = ConcurrentHashMap<String, Pair<Int, Int>>()
    private val missingImageSizes = ConcurrentHashMap.newKeySet<String>()
    private val layoutEngine = EpubLayoutEngine(shaper, imageSizeProvider = ::resolveImageSize)

    private fun resolveImageSize(entryPath: String): Pair<Int, Int>? {
        imageSizeCache[entryPath]?.let { return it }
        if (entryPath in missingImageSizes) return null
        val bytes = lazyArchive.readImageBytes(entryPath)
        if (bytes == null || bytes.isEmpty()) {
            missingImageSizes.add(entryPath)
            return null
        }
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) }
        val w = opts.outWidth
        val h = opts.outHeight
        return if (w > 0 && h > 0) {
            (w to h).also { imageSizeCache[entryPath] = it }
        } else {
            missingImageSizes.add(entryPath)
            null
        }
    }

    private val _tocState = MutableStateFlow(lazyArchive.toc)
    override val tocState: StateFlow<List<TocItem>> = _tocState.asStateFlow()
    override val toc: List<TocItem> get() = _tocState.value

    private val _preferences = MutableStateFlow(ReaderPreferences())
    override val preferences: StateFlow<ReaderPreferences> = _preferences.asStateFlow()

    private val _selection = MutableStateFlow<TextSelection?>(null)
    override val selection: StateFlow<TextSelection?> = _selection.asStateFlow()

    private val _engineState = MutableStateFlow<EngineState>(EngineState.Ready)
    override val engineState: StateFlow<EngineState> = _engineState.asStateFlow()

    private val _renderState = MutableStateFlow(ReaderRenderState(imageFile = bookFile))
    override val renderState: StateFlow<ReaderRenderState> = _renderState.asStateFlow()

    private val _position = MutableStateFlow(initialPosition())
    override val position: StateFlow<ReadingPosition> = _position.asStateFlow()

    // Anchor state: ONLY updated by explicit user navigation / scroll — NEVER overwritten by relayout!
    @Volatile
    private var anchorChapter: Int = 0
    @Volatile
    private var anchorOffsetCp: Int = 0
    @Volatile
    private var anchorFragment: String = ""
    @Volatile
    private var anchorBefore: String = ""
    @Volatile
    private var anchorAfter: String = ""
    @Volatile
    private var pendingLocatorAfter: String = ""
    @Volatile
    private var pendingGoToLastPage: Boolean = false

    // Real viewport flag: do NOT run pagination/jumping with a fabricated default size.
    @Volatile
    private var hasViewport: Boolean = false
    private var viewport = ViewportState(0f, 0f, 1f, false)

    @Volatile
    private var appliedLayoutKey: LayoutKey? = null
    @Volatile
    private var layoutGeneration = 0
    @Volatile
    private var layoutRevision = 0
    private val commandMutex = Mutex()
    private val chapterLayoutJobs = ConcurrentHashMap<Int, Job>()
    private var layoutJob: Job? = null
    @Volatile
    private var pendingVerticalChapter: Int? = null

    @Volatile
    private var scrollCommandSeq = 0L
    @Volatile
    private var pendingScrollCommand: ScrollCommand? = null

    // All mutable caches are touched strictly on layoutDispatcher (or read via ConcurrentHashMap).
    private val chapterLayoutCache = ChapterLayoutCache()
    private val progressIndex = ReadingProgressIndex(lazyArchive.spineEntrySizes)
    private val locatorResolver = ReadingLocatorResolver()

    private val chapterCount: Int get() = lazyArchive.spinePaths.size

    private fun initialPosition() = ReadingPosition(
        locator = Locator(
            chapterId = "chapter-0",
            charOffset = 0,
            progression = 0f,
            href = lazyArchive.spinePaths.firstOrNull().orEmpty()
        ),
        progress = 0f,
        chapterIndex = 0,
        chapterTitle = lazyArchive.tocEntries.firstOrNull { it.chapterIndex == 0 }?.title.orEmpty(),
        currentPage = 0,
        totalPages = 1,
        isUserNavigation = false
    )

    private fun ensureOpen() {
        check(!closed) { "BookSession is already closed" }
    }

    private fun markLayoutThread() {
        val current = Thread.currentThread().id
        if (layoutThreadId == -1L) {
            layoutThreadId = current
        } else {
            check(current == layoutThreadId) {
                "layoutDispatcher resumed on a different thread"
            }
        }
    }

    private fun checkLayoutThread() {
        check(layoutThreadId != -1L && Thread.currentThread().id == layoutThreadId) {
            "loadChapter/cache mutation must run on the dedicated layout thread"
        }
    }

    private fun loadChapter(chapterIndex: Int): EpubChapter? {
        checkLayoutThread()
        if (chapterIndex !in 0 until chapterCount) return null
        chapterLayoutCache.chapter(chapterIndex)?.let { return it }
        val ch = lazyArchive.getOrParseChapter(chapterIndex) ?: return null
        chapterLayoutCache.cacheChapter(chapterIndex, ch)
        progressIndex.recordTextLength(chapterIndex, ch.textLength)
        if (!baselineComputed && ch.textLength >= 500) {
            baselineComputed = true
            updateBookContextBaseline(listOf(ch))
        }
        resolveTocFragmentsForChapter(chapterIndex, ch)
        return ch
    }

    private fun currentLayoutKey(): LayoutKey {
        val prefs = _preferences.value
        return LayoutKey(
            contentWidthPx = viewport.widthPx,
            contentHeightPx = viewport.heightPx,
            density = viewport.density,
            fontSizeSp = prefs.fontSizeSp,
            lineHeightMultiplier = prefs.lineHeightMultiplier,
            isVerticalScroll = prefs.isVerticalScroll,
            fontKey = prefs.fontKey
        )
    }

    private fun buildSpace(key: LayoutKey): ConstraintSpace {
        val base = ReaderPalette.LIGHT
        return ConstraintSpace(
            widthPx = key.contentWidthPx,
            heightPx = key.contentHeightPx,
            density = key.density,
            fontSizePx = key.fontSizeSp * key.density,
            lineHeightMultiplier = key.lineHeightMultiplier,
            themeFgArgb = base.text.toLong() and 0xFFFFFFFFL,
            themeBgArgb = base.background.toLong() and 0xFFFFFFFFL,
            ignoreBreaksAndOrphans = key.isVerticalScroll,
            bookContext = currentBookContext
        )
    }

    private fun resolveTocFragmentsForChapter(chapterIndex: Int, ch: EpubChapter) {
        val currentToc = _tocState.value
        var changed = false
        val updated = currentToc.map { item ->
            if (item.index == chapterIndex && item.fragment.isNotBlank() && item.charOffset == 0) {
                val block = ch.blocks.firstOrNull { item.fragment in it.anchorIds }
                if (block != null && block.charOffset != 0) {
                    changed = true
                    item.copy(charOffset = block.charOffset)
                } else item
            } else item
        }
        if (changed) {
            _tocState.value = updated
        }
    }

    private fun windowChapters(center: Int): List<Int> {
        if (chapterCount <= 0) return emptyList()
        val start = (center - 1).coerceAtLeast(0)
        val end = (center + 1).coerceAtMost(chapterCount - 1)
        return (start..end).toList()
    }

    private fun scheduleLayout(
        targetChapter: Int = anchorChapter,
        targetOffsetCp: Int = anchorOffsetCp,
        userInitiated: Boolean = false,
        emitScrollCmd: Boolean = false
    ) {
        if (closed || !hasViewport || chapterCount <= 0) return
        val desiredKey = currentLayoutKey()
        val prefs = _preferences.value
        shaper.setFont(prefs.fontKey, prefs.fontFilePath)

        val safeTargetCh = targetChapter.coerceIn(0, chapterCount - 1)
        val needWindow = windowChapters(safeTargetCh)
        val hasAllWindow = needWindow.all { chapterIdx ->
            chapterLayoutCache.hasLayout(chapterIdx, desiredKey.isVerticalScroll)
        }
        val keyChanged = desiredKey != appliedLayoutKey
        if (!keyChanged && hasAllWindow) {
            resolvePendingAnchorIfNeeded(safeTargetCh)
            val resolvedPage = findPageForOffsetFromCache(safeTargetCh, anchorOffsetCp)
            if (emitScrollCmd && desiredKey.isVerticalScroll) {
                val sliceIdx = findSliceForOffset(safeTargetCh, anchorOffsetCp)
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, safeTargetCh, anchorOffsetCp, targetSliceIndex = sliceIdx)
            }
            publishPosition(safeTargetCh, resolvedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            return
        }

        // Only cancel & invalidate caches when LayoutKey actually changed.
        // Scrolling within the same LayoutKey never cancels ongoing prefetch jobs.
        val gen = if (keyChanged) ++layoutGeneration else layoutGeneration
        if (keyChanged) {
            layoutJob?.cancel()
            chapterLayoutJobs.values.forEach { it.cancel() }
            chapterLayoutJobs.clear()
        }
        val hasTargetCached = chapterLayoutCache.hasLayout(safeTargetCh, desiredKey.isVerticalScroll)
        if (keyChanged || !hasTargetCached) {
            _engineState.value = EngineState.Paginating
            publishRenderState(isPaginating = true)
        }

        val job = sessionScope.launch {
            markLayoutThread()
            if (closed || gen != layoutGeneration) return@launch
            val space = buildSpace(desiredKey)
            val ordered = listOf(safeTargetCh) + needWindow.filter { it != safeTargetCh }
            var swappedRevision = false

            for (chIdx in ordered) {
                if (closed || gen != layoutGeneration) return@launch
                if (!keyChanged && chapterLayoutJobs[chIdx]?.isActive == true && chIdx != safeTargetCh) {
                    continue
                }
                val ch = loadChapter(chIdx) ?: continue
                if (chIdx == safeTargetCh) {
                    resolvePendingAnchorIfNeeded(chIdx)
                }

                if (desiredKey.isVerticalScroll) {
                    if (keyChanged || !chapterLayoutCache.hasScrollSlices(chIdx)) {
                        val table = layoutEngine.paginateChapter(
                            chapterIndex = chIdx,
                            blocks = ch.blocks,
                            space = space,
                            shouldCancel = { closed || gen != layoutGeneration }
                        )
                        if (closed || gen != layoutGeneration) return@launch
                        val nextRev = if (keyChanged && !swappedRevision) layoutRevision + 1 else layoutRevision
                        val slices = table.pages.mapIndexed { sIdx, page ->
                            ScrollChunkData(
                                key = "scroll-ch-$chIdx-s-$sIdx",
                                chapterIndex = chIdx,
                                chapterTitle = ch.title,
                                totalCodePoints = ch.textLength.coerceAtLeast(1),
                                fragment = page,
                                sliceIndex = sIdx,
                                pageKey = PageKey(chIdx, sIdx, nextRev)
                            )
                        }
                        if (keyChanged && !swappedRevision) {
                            // Retain old pagination until the new target chapter finishes, then swap atomically.
                            chapterLayoutCache.clearLayouts()
                            layoutRevision = nextRev
                            swappedRevision = true
                        }
                        chapterLayoutCache.cacheScrollSlices(chIdx, slices)
                    }
                } else {
                    if (keyChanged || !chapterLayoutCache.hasLayout(chIdx, isVerticalScroll = false)) {
                        val table = layoutEngine.paginateChapter(
                            chapterIndex = chIdx,
                            blocks = ch.blocks,
                            space = space,
                            shouldCancel = { closed || gen != layoutGeneration }
                        )
                        if (closed || gen != layoutGeneration) return@launch
                        if (keyChanged && !swappedRevision) {
                            chapterLayoutCache.clearLayouts()
                            layoutRevision++
                            swappedRevision = true
                        }
                        chapterLayoutCache.cachePageTable(chIdx, table)
                    }
                }

                if (chIdx == safeTargetCh) {
                    appliedLayoutKey = desiredKey
                    if (emitScrollCmd && desiredKey.isVerticalScroll) {
                        val sliceIdx = findSliceForOffset(chIdx, anchorOffsetCp)
                        pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chIdx, anchorOffsetCp, targetSliceIndex = sliceIdx)
                    }
                    val pageIdx = if (pendingGoToLastPage && !desiredKey.isVerticalScroll) {
                        pendingGoToLastPage = false
                        val pages = chapterLayoutCache.pageTable(chIdx)?.pages.orEmpty()
                        val lastIdx = if (viewport.isDual && pages.size >= 2) {
                            pages.lastIndex - (pages.lastIndex % 2)
                        } else pages.lastIndex.coerceAtLeast(0)
                        if (pages.isNotEmpty()) anchorOffsetCp = pages[lastIdx].startCharOffset
                        lastIdx
                    } else {
                        findPageForOffsetFromCache(chIdx, anchorOffsetCp)
                    }
                    publishPosition(chIdx, pageIdx, isUserNavigation = userInitiated)
                    _engineState.value = EngineState.Ready
                    publishRenderState(isPaginating = false)
                }
            }

            if (closed || gen != layoutGeneration) return@launch
            pruneCachesAround(safeTargetCh)
            appliedLayoutKey = desiredKey
            _engineState.value = EngineState.Ready
            publishRenderState(isPaginating = false)
        }
        chapterLayoutJobs[safeTargetCh] = job
        if (keyChanged) layoutJob = job
        job.invokeOnCompletion {
            chapterLayoutJobs.remove(safeTargetCh, job)
            if (chapterLayoutJobs.values.none { it.isActive }) {
                val pendingChapter = pendingVerticalChapter
                pendingVerticalChapter = null
                if (pendingChapter != null && !closed && !chapterLayoutCache.hasScrollSlices(pendingChapter)) {
                    requestVerticalChapterLayout(pendingChapter)
                }
            }
        }
    }

    private fun resolvePendingAnchorIfNeeded(chapterIdx: Int) {
        val ch = chapterLayoutCache.chapter(chapterIdx) ?: return
        val joined = chapterLayoutCache.joinedText(chapterIdx).orEmpty()
        val codePointIndex = chapterLayoutCache.codePointIndex(chapterIdx)
        val fragmentOffset = if (anchorFragment.isNotBlank()) {
            ch.blocks.firstOrNull { anchorFragment in it.anchorIds }?.charOffset
        } else null
        anchorOffsetCp = locatorResolver.resolveOffset(
            text = joined,
            codePointIndex = codePointIndex,
            currentOffset = anchorOffsetCp,
            textLength = ch.textLength,
            savedAfter = pendingLocatorAfter,
            fragmentOffset = fragmentOffset
        )
        pendingLocatorAfter = ""
    }

    private fun computeProgress(chapterIdx: Int, charOffsetCp: Int): Float {
        return progressIndex.progress(chapterIdx, charOffsetCp)
    }

    /** Extracts surrounding snippet strictly using O(log p) [CodePointIndex]. */
    private fun extractBeforeAfterCp(chapterIdx: Int, codePointOffset: Int): Pair<String, String> {
        val joined = chapterLayoutCache.joinedText(chapterIdx).orEmpty()
        return locatorResolver.extractBeforeAfter(
            joined,
            chapterLayoutCache.codePointIndex(chapterIdx),
            codePointOffset
        )
    }

    private fun findSliceForOffset(chapterIdx: Int, codePointOffset: Int): Int {
        val slices = chapterLayoutCache.scrollSlices(chapterIdx) ?: return 0
        if (slices.isEmpty()) return 0
        val target = codePointOffset.coerceAtLeast(0)
        for (i in slices.indices) {
            if (target < slices[i].fragment.endCharOffset || i == slices.lastIndex) return i
        }
        return 0
    }

    private fun findPageForOffsetFromCache(chapterIdx: Int, codePointOffset: Int): Int {
        val pages = chapterLayoutCache.pageTable(chapterIdx)?.pages ?: return 0
        if (pages.isEmpty()) return 0
        val target = codePointOffset.coerceAtLeast(0)
        for (i in pages.indices) {
            if (target < pages[i].endCharOffset || i == pages.lastIndex) return i
        }
        return 0
    }

    private fun publishPosition(
        chapterIdx: Int,
        pageIdx: Int,
        isUserNavigation: Boolean
    ) {
        if (chapterCount <= 0) return
        val safeChapter = chapterIdx.coerceIn(0, chapterCount - 1)
        val pages = chapterLayoutCache.pageTable(safeChapter)?.pages.orEmpty()
        val safePage = if (pages.isNotEmpty()) pageIdx.coerceIn(0, pages.lastIndex) else 0
        val chHref = lazyArchive.spinePaths.getOrElse(safeChapter) { "" }
        val (before, after) = extractBeforeAfterCp(safeChapter, anchorOffsetCp)
        if (before.isNotEmpty() || after.isNotEmpty()) {
            anchorBefore = before
            anchorAfter = after
        }
        val progress = computeProgress(safeChapter, anchorOffsetCp)

        val tocTitle = _tocState.value
            .lastOrNull { it.index < safeChapter || (it.index == safeChapter && it.charOffset <= anchorOffsetCp) }
            ?.title
            ?: chapterLayoutCache.chapter(safeChapter)?.title
            ?: "第 ${safeChapter + 1} 章"

        val totalCachedPages = chapterLayoutCache.totalPageCount().coerceAtLeast(pages.size.coerceAtLeast(1))

        _position.value = ReadingPosition(
            locator = Locator(
                chapterId = "chapter-$safeChapter",
                charOffset = anchorOffsetCp,
                progression = progress,
                snippet = anchorAfter,
                href = chHref,
                before = anchorBefore,
                after = anchorAfter,
                fragment = anchorFragment
            ),
            progress = progress,
            chapterIndex = safeChapter,
            chapterTitle = tocTitle,
            currentPage = safePage,
            totalPages = totalCachedPages,
            isUserNavigation = isUserNavigation
        )
    }

    private fun publishRenderState(isPaginating: Boolean) {
        val current = _position.value
        val prefs = _preferences.value
        val isDual = viewport.isDual && !prefs.isVerticalScroll
        if (prefs.isVerticalScroll) {
            // Each laid-out chapter expands into ~1-screen-high slices; pending chapters keep a stable placeholder key.
            val chunks = ArrayList<ScrollChunkData>(chapterCount * 2)
            for (idx in 0 until chapterCount) {
                val slices = chapterLayoutCache.scrollSlices(idx)
                if (!slices.isNullOrEmpty()) {
                    chunks.addAll(slices)
                } else {
                    chunks += ScrollChunkData(
                        key = "scroll-ch-$idx-s-0",
                        chapterIndex = idx,
                        chapterTitle = chapterLayoutCache.chapter(idx)?.title
                            ?: _tocState.value.firstOrNull { it.index == idx }?.title
                            ?: "第 ${idx + 1} 章",
                        totalCodePoints = chapterLayoutCache.chapter(idx)?.textLength?.coerceAtLeast(1) ?: 1,
                        fragment = PageFragmentResult(emptyList(), 0, 0, 0f, null),
                        sliceIndex = 0,
                        pageKey = PageKey(idx, 0, layoutRevision)
                    )
                }
            }
            _renderState.value = ReaderRenderState(
                isVerticalScroll = true,
                isDualPage = false,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = emptyList(),
                prevPages = emptyList(),
                nextPages = emptyList(),
                scrollChunks = chunks,
                scrollCommand = pendingScrollCommand,
                layoutRevision = layoutRevision,
                isPaginating = isPaginating,
                imageFile = bookFile
            )
        } else {
            val step = if (isDual) 2 else 1
            val pages = chapterLayoutCache.pageTable(current.chapterIndex)?.pages.orEmpty()
            val visible = if (pages.isNotEmpty()) {
                if (isDual) listOfNotNull(pages.getOrNull(current.currentPage), pages.getOrNull(current.currentPage + 1))
                else listOfNotNull(pages.getOrNull(current.currentPage))
            } else emptyList()

            var prevChIdx = -1
            var prevPgIdx = -1
            val prevPages = when {
                pages.isNotEmpty() && current.currentPage - step >= 0 -> {
                    val p = current.currentPage - step
                    prevChIdx = current.chapterIndex
                    prevPgIdx = p
                    if (isDual) listOfNotNull(pages.getOrNull(p), pages.getOrNull(p + 1))
                    else listOfNotNull(pages.getOrNull(p))
                }
                current.chapterIndex > 0 -> {
                    val prevChPages = chapterLayoutCache.pageTable(current.chapterIndex - 1)?.pages.orEmpty()
                    if (prevChPages.isNotEmpty()) {
                        val p = if (isDual && prevChPages.size >= 2) prevChPages.lastIndex - (prevChPages.lastIndex % 2) else prevChPages.lastIndex
                        prevChIdx = current.chapterIndex - 1
                        prevPgIdx = p
                        if (isDual) listOfNotNull(prevChPages.getOrNull(p), prevChPages.getOrNull(p + 1))
                        else listOfNotNull(prevChPages.getOrNull(p))
                    } else emptyList()
                }
                else -> emptyList()
            }

            var nextChIdx = -1
            var nextPgIdx = -1
            val nextPages = when {
                pages.isNotEmpty() && current.currentPage + step < pages.size -> {
                    val n = current.currentPage + step
                    nextChIdx = current.chapterIndex
                    nextPgIdx = n
                    if (isDual) listOfNotNull(pages.getOrNull(n), pages.getOrNull(n + 1))
                    else listOfNotNull(pages.getOrNull(n))
                }
                current.chapterIndex + 1 < chapterCount -> {
                    val nextChPages = chapterLayoutCache.pageTable(current.chapterIndex + 1)?.pages.orEmpty()
                    if (nextChPages.isNotEmpty()) {
                        nextChIdx = current.chapterIndex + 1
                        nextPgIdx = 0
                        if (isDual) listOfNotNull(nextChPages.getOrNull(0), nextChPages.getOrNull(1))
                        else listOfNotNull(nextChPages.getOrNull(0))
                    } else emptyList()
                }
                else -> emptyList()
            }

            _renderState.value = ReaderRenderState(
                isVerticalScroll = false,
                isDualPage = isDual,
                chapterIndex = current.chapterIndex,
                currentPage = current.currentPage,
                visiblePages = visible,
                prevPages = prevPages,
                nextPages = nextPages,
                prevChapterIndex = prevChIdx,
                prevPageIndex = prevPgIdx,
                nextChapterIndex = nextChIdx,
                nextPageIndex = nextPgIdx,
                scrollChunks = emptyList(),
                scrollCommand = null,
                layoutRevision = layoutRevision,
                isPaginating = isPaginating,
                imageFile = bookFile
            )
        }
    }

    override fun consumeScrollCommand(seq: Long) {
        if (pendingScrollCommand?.seq == seq) {
            pendingScrollCommand = null
            _renderState.value = _renderState.value.copy(scrollCommand = null)
        }
    }

    override fun readImageBytes(entryPath: String): ByteArray? = lazyArchive.readImageBytes(entryPath)

    override fun openLink(href: String, chapterIndex: Int) {
        val raw = href.trim()
        if (raw.isEmpty()) return
        val basePath = lazyArchive.spinePaths.getOrNull(chapterIndex) ?: return
        runCatching {
            val targetUri = URI(basePath).resolve(URI(raw)).normalize()
            val targetPath = targetUri.path.orEmpty().removePrefix("/")
            val targetChapter = lazyArchive.spinePaths.indexOfFirst { candidate ->
                candidate.removePrefix("/") == targetPath ||
                    candidate.removePrefix("./") == targetPath ||
                    candidate.endsWith("/$targetPath")
            }
            if (targetChapter >= 0) {
                goTo(
                    Locator(
                        chapterId = "chapter-$targetChapter",
                        charOffset = 0,
                        progression = computeProgress(targetChapter, 0),
                        href = lazyArchive.spinePaths[targetChapter],
                        fragment = targetUri.fragment.orEmpty()
                    ),
                    userInitiated = true
                )
            }
        }
    }

    override fun goTo(locator: Locator, userInitiated: Boolean) {
        ensureOpen()
        if (locator.formatVersion > Locator.CURRENT_VERSION) {
            EpubDiagnostics.record(bookFile.name, locator.chapterId, "Locator 版本过旧")
            return
        }
        val byHref = if (locator.href.isNotBlank()) {
            lazyArchive.spinePaths.indexOfFirst { it.equals(locator.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            locator.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: 0
        }

        // Set the true anchor (never overwritten by page.startCharOffset on relayout)
        anchorChapter = chapter
        anchorOffsetCp = locator.charOffset.coerceAtLeast(0)
        anchorFragment = locator.fragment
        anchorBefore = locator.before
        anchorAfter = locator.after
        pendingLocatorAfter = locator.after

        if (!hasViewport) {
            publishPosition(chapter, 0, isUserNavigation = userInitiated)
            return
        }

        val isTargetCached = chapterLayoutCache.hasLayout(chapter, _preferences.value.isVerticalScroll)
        if (isTargetCached) {
            resolvePendingAnchorIfNeeded(chapter)
            val cachedPage = findPageForOffsetFromCache(chapter, anchorOffsetCp)
            if (_preferences.value.isVerticalScroll) {
                val sliceIdx = findSliceForOffset(chapter, anchorOffsetCp)
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chapter, anchorOffsetCp, targetSliceIndex = sliceIdx)
            }
            publishPosition(chapter, cachedPage, isUserNavigation = userInitiated)
            publishRenderState(isPaginating = false)
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = false)
        } else {
            scheduleLayout(chapter, anchorOffsetCp, userInitiated = userInitiated, emitScrollCmd = true)
        }
    }

    /** Serialized suspending navigation returning [NavResult] when the target chapter/page is ready. */
    override suspend fun goTo(target: Locator): NavResult = commandMutex.withLock {
        if (closed) return@withLock NavResult.Failed("会话已关闭")
        if (target.formatVersion > Locator.CURRENT_VERSION) {
            return@withLock NavResult.Failed("Locator 版本不支持")
        }
        val byHref = if (target.href.isNotBlank()) {
            lazyArchive.spinePaths.indexOfFirst { it.equals(target.href, ignoreCase = true) }
        } else -1
        val chapter = if (byHref >= 0) {
            byHref
        } else {
            target.chapterId.removePrefix("chapter-").toIntOrNull()
                ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: return@withLock NavResult.Failed("章节无效")
        }

        anchorChapter = chapter
        anchorOffsetCp = target.charOffset.coerceAtLeast(0)
        anchorFragment = target.fragment
        anchorBefore = target.before
        anchorAfter = target.after
        pendingLocatorAfter = target.after

        if (!hasViewport) {
            publishPosition(chapter, 0, isUserNavigation = true)
            return@withLock NavResult.Arrived(_position.value)
        }

        val result = withContext(layoutDispatcher) {
            markLayoutThread()
            if (closed) return@withContext NavResult.Failed("会话已关闭")
            val ch = loadChapter(chapter) ?: return@withContext NavResult.Failed("无法解析章节")
            resolvePendingAnchorIfNeeded(chapter)
            val key = currentLayoutKey()
            val space = buildSpace(key)
            if (key.isVerticalScroll) {
                val slices = chapterLayoutCache.scrollSlices(chapter) ?: run {
                    val table = layoutEngine.paginateChapter(chapter, ch.blocks, space, shouldCancel = { closed })
                    table.pages.mapIndexed { sIdx, page ->
                        ScrollChunkData(
                            key = "scroll-ch-$chapter-s-$sIdx",
                            chapterIndex = chapter,
                            chapterTitle = ch.title,
                            totalCodePoints = ch.textLength.coerceAtLeast(1),
                            fragment = page,
                            sliceIndex = sIdx,
                            pageKey = PageKey(chapter, sIdx, layoutRevision)
                        )
                    }.also { chapterLayoutCache.cacheScrollSlices(chapter, it) }
                }
                val sliceIdx = findSliceForOffset(chapter, anchorOffsetCp)
                appliedLayoutKey = key
                pendingScrollCommand = ScrollCommand(++scrollCommandSeq, chapter, anchorOffsetCp, targetSliceIndex = sliceIdx)
                publishPosition(chapter, sliceIdx, isUserNavigation = true)
                _engineState.value = EngineState.Ready
                publishRenderState(isPaginating = false)
                NavResult.Arrived(_position.value)
            } else {
                val table = chapterLayoutCache.pageTable(chapter) ?: layoutEngine.paginateChapter(
                    chapterIndex = chapter,
                    blocks = ch.blocks,
                    space = space,
                    shouldCancel = { closed }
                ).also { chapterLayoutCache.cachePageTable(chapter, it) }
                appliedLayoutKey = key
                val pageIdx = findPageForOffsetFromCache(chapter, anchorOffsetCp)
                publishPosition(chapter, pageIdx, isUserNavigation = true)
                _engineState.value = EngineState.Ready
                publishRenderState(isPaginating = false)
                NavResult.Arrived(_position.value)
            }
        }
        if (result is NavResult.Arrived) {
            scheduleLayout(chapter, target.charOffset.coerceAtLeast(0), userInitiated = false)
        }
        return@withLock result
    }

    override suspend fun goToTocItemSuspending(tocItem: TocItem): NavResult {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (chapterCount - 1).coerceAtLeast(0))
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }
        val offset = if (tocItem.charOffset > 0) {
            tocItem.charOffset
        } else if (tocItem.fragment.isNotBlank()) {
            chapterLayoutCache.chapter(chIdx)?.blocks?.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        return goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = offset,
                progression = computeProgress(chIdx, offset),
                href = chHref,
                fragment = tocItem.fragment
            )
        )
    }

    override fun goToTocItem(tocItem: TocItem) {
        ensureOpen()
        val chIdx = tocItem.index.coerceIn(0, (chapterCount - 1).coerceAtLeast(0))
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }
        val offset = if (tocItem.charOffset > 0) {
            tocItem.charOffset
        } else if (tocItem.fragment.isNotBlank()) {
            chapterLayoutCache.chapter(chIdx)?.blocks?.firstOrNull { tocItem.fragment in it.anchorIds }?.charOffset ?: 0
        } else 0
        goTo(
            Locator(
                chapterId = "chapter-$chIdx",
                charOffset = offset,
                progression = computeProgress(chIdx, offset),
                href = chHref,
                fragment = tocItem.fragment
            ),
            userInitiated = true
        )
    }

    override fun nextPage() {
        ensureOpen()
        if (!hasViewport) return
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = chapterLayoutCache.pageTable(current.chapterIndex)?.pages
        if (pages == null) {
            scheduleLayout(current.chapterIndex, anchorOffsetCp, userInitiated = false)
            return
        }
        if (current.currentPage + step < pages.size) {
            val nextPageIdx = current.currentPage + step
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[nextPageIdx].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, nextPageIdx, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.chapterIndex + 1 < chapterCount) {
            val nextCh = current.chapterIndex + 1
            anchorChapter = nextCh
            anchorOffsetCp = 0
            anchorFragment = ""
            publishPosition(nextCh, 0, isUserNavigation = true)
            publishRenderState(isPaginating = !chapterLayoutCache.hasLayout(nextCh, isVerticalScroll = false))
            scheduleLayout(nextCh, 0, userInitiated = true)
        }
    }

    override fun previousPage() {
        ensureOpen()
        if (!hasViewport) return
        val current = _position.value
        val step = if (viewport.isDual && !_preferences.value.isVerticalScroll) 2 else 1
        val pages = chapterLayoutCache.pageTable(current.chapterIndex)?.pages
        if (pages == null) {
            scheduleLayout(current.chapterIndex, anchorOffsetCp, userInitiated = false)
            return
        }
        if (current.currentPage - step >= 0) {
            val prevPageIdx = current.currentPage - step
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[prevPageIdx].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, prevPageIdx, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.currentPage > 0 && step == 2) {
            anchorChapter = current.chapterIndex
            anchorOffsetCp = pages[0].startCharOffset
            anchorFragment = ""
            publishPosition(anchorChapter, 0, isUserNavigation = true)
            publishRenderState(isPaginating = false)
        } else if (current.chapterIndex > 0) {
            val prevCh = current.chapterIndex - 1
            val prevPages = chapterLayoutCache.pageTable(prevCh)?.pages
            if (prevPages != null && prevPages.isNotEmpty()) {
                val target = if (step == 2 && prevPages.size >= 2) {
                    prevPages.lastIndex - (prevPages.lastIndex % 2)
                } else prevPages.lastIndex
                anchorChapter = prevCh
                anchorOffsetCp = prevPages[target].startCharOffset
                anchorFragment = ""
                publishPosition(prevCh, target, isUserNavigation = true)
                publishRenderState(isPaginating = false)
                scheduleLayout(prevCh, anchorOffsetCp, userInitiated = false)
            } else {
                // Paginate previous chapter on background worker and jump to its last page
                anchorChapter = prevCh
                anchorOffsetCp = 0
                anchorFragment = ""
                pendingGoToLastPage = true
                publishRenderState(isPaginating = true)
                scheduleLayout(prevCh, 0, userInitiated = true)
            }
        }
    }

    override fun apply(preferences: ReaderPreferences) {
        ensureOpen()
        if (_preferences.value == preferences) return
        val wasVertical = _preferences.value.isVerticalScroll
        _preferences.value = preferences
        shaper.setFont(preferences.fontKey, preferences.fontFilePath)
        // Never overwrite anchor when changing font/line-height/mode!
        scheduleLayout(
            anchorChapter,
            anchorOffsetCp,
            userInitiated = false,
            emitScrollCmd = (!wasVertical && preferences.isVerticalScroll)
        )
    }

    override fun updateViewport(widthPx: Float, heightPx: Float, density: Float, isDual: Boolean) {
        if (closed) return
        if (widthPx <= 0f || heightPx <= 0f || density <= 0f) return
        val newVp = ViewportState(
            widthPx = widthPx.coerceAtLeast(160f * density),
            heightPx = heightPx.coerceAtLeast(220f * density),
            density = density.coerceAtLeast(0.75f),
            isDual = isDual
        )
        if (hasViewport && newVp == viewport) return
        val isFirstViewport = !hasViewport
        hasViewport = true
        viewport = newVp
        scheduleLayout(
            anchorChapter,
            anchorOffsetCp,
            userInitiated = false,
            emitScrollCmd = isFirstViewport && _preferences.value.isVerticalScroll
        )
    }

    override fun onScrollChanged(chapterIndex: Int, scrollFraction: Float) {
        if (closed) return
        val ch = chapterLayoutCache.chapter(chapterIndex) ?: return
        val clamped = scrollFraction.coerceIn(0f, 1f)
        val offsetCp = (ch.textLength * clamped).toInt().coerceIn(0, ch.textLength)
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, 0, isUserNavigation = true)
        scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
    }

    /** Line-level vertical scroll tracking: converts exact Y offset to code-point offset without cancelling prefetch. */
    override fun onScrollOffsetChanged(chapterIndex: Int, scrollOffsetPx: Int) {
        if (closed) return
        val slices = chapterLayoutCache.scrollSlices(chapterIndex) ?: run {
            requestVerticalChapterLayout(chapterIndex)
            return
        }
        pendingVerticalChapter = null
        val firstSlice = slices.firstOrNull() ?: return
        val offsetCp = firstSlice.fragment.findCharOffsetAtY(scrollOffsetPx.toFloat())
        val chapterChanged = anchorChapter != chapterIndex
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, 0, isUserNavigation = true)
        if (chapterChanged) {
            scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
        }
    }

    /** Slice-level vertical scroll tracking: called on scroll stop or throttled (>=250ms). */
    override fun onVisibleSlice(chapterIndex: Int, sliceIndex: Int, offsetPx: Int) {
        if (closed) return
        val slice = chapterLayoutCache.scrollSlices(chapterIndex)?.getOrNull(sliceIndex) ?: run {
            requestVerticalChapterLayout(chapterIndex)
            return
        }
        pendingVerticalChapter = null
        val offsetCp = slice.fragment.findCharOffsetAtY(offsetPx.toFloat())
        val chapterChanged = anchorChapter != chapterIndex
        if (anchorChapter == chapterIndex && anchorOffsetCp == offsetCp) return
        anchorChapter = chapterIndex
        anchorOffsetCp = offsetCp
        anchorFragment = ""
        publishPosition(chapterIndex, sliceIndex, isUserNavigation = true)
        if (chapterChanged) {
            scheduleLayout(chapterIndex, offsetCp, userInitiated = false)
        }
    }

    private fun requestVerticalChapterLayout(chapterIndex: Int) {
        if (chapterIndex !in 0 until chapterCount || chapterLayoutCache.hasScrollSlices(chapterIndex)) return
        if (chapterLayoutJobs.values.any { it.isActive }) {
            pendingVerticalChapter = chapterIndex
            return
        }
        anchorChapter = chapterIndex
        anchorOffsetCp = 0
        anchorFragment = ""
        scheduleLayout(
            targetChapter = chapterIndex,
            targetOffsetCp = 0,
            userInitiated = true
        )
    }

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

        val block = chapterLayoutCache.block(textItem.blockId)
        val chIdx = textItem.chapterIndex
        val chHref = lazyArchive.spinePaths.getOrElse(chIdx) { "" }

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
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref),
                chapterIndex = chIdx,
                startOffsetCp = startCp,
                endOffsetCp = endCp
            )
        } else {
            val sentence = ChineseTextLayout.sentenceAt(lineText, lineUtf16Idx) ?: return
            val startCp = textItem.sourceStartOffset + sentence.startCodePoint
            val endCp = textItem.sourceStartOffset + sentence.endCodePoint
            _selection.value = TextSelection(
                text = sentence.text,
                start = Locator("chapter-$chIdx", startCp, computeProgress(chIdx, startCp), sentence.text.take(32), href = chHref),
                end = Locator("chapter-$chIdx", endCp, computeProgress(chIdx, endCp), sentence.text.take(32), href = chHref),
                chapterIndex = chIdx,
                startOffsetCp = startCp,
                endOffsetCp = endCp
            )
        }
    }

    override fun updateSelection(chapterIndex: Int, startOffsetCp: Int, endOffsetCp: Int) {
        if (closed || !_preferences.value.longPressSelect) return
        val joined = chapterLayoutCache.joinedText(chapterIndex) ?: return
        val totalCp = joined.codePointCount(0, joined.length)
        if (totalCp <= 0) return
        val rawStart = startOffsetCp.coerceIn(0, totalCp - 1)
        val rawEnd = endOffsetCp.coerceIn(0, totalCp)
        val safeStart = minOf(rawStart, rawEnd)
        val safeEnd = maxOf(rawStart, rawEnd).coerceAtLeast((safeStart + 1).coerceAtMost(totalCp))
        if (safeEnd <= safeStart) return
        val cpIdx = chapterLayoutCache.codePointIndex(chapterIndex)
        val uStart = cpIdx?.codePointToUtf16(safeStart) ?: ChineseTextLayout.codePointToUtf16Index(joined, safeStart)
        val uEnd = cpIdx?.codePointToUtf16(safeEnd) ?: ChineseTextLayout.codePointToUtf16Index(joined, safeEnd)
        if (uEnd <= uStart) return
        val selectedText = joined.substring(uStart, uEnd)
        if (selectedText.isBlank()) return
        val chHref = lazyArchive.spinePaths.getOrElse(chapterIndex) { "" }
        _selection.value = TextSelection(
            text = selectedText,
            start = Locator("chapter-$chapterIndex", safeStart, computeProgress(chapterIndex, safeStart), selectedText.take(32), href = chHref),
            end = Locator("chapter-$chapterIndex", safeEnd, computeProgress(chapterIndex, safeEnd), selectedText.take(32), href = chHref),
            chapterIndex = chapterIndex,
            startOffsetCp = safeStart,
            endOffsetCp = safeEnd
        )
    }

    override fun clearSelection() {
        if (!closed) _selection.value = null
    }

    override fun sentences(from: Locator): Flow<Sentence> = flow {
        markLayoutThread()
        ensureOpen()
        val startChapter = from.chapterId.removePrefix("chapter-").toIntOrNull()
            ?.coerceIn(0, (chapterCount - 1).coerceAtLeast(0)) ?: 0
        for (chIdx in startChapter until chapterCount) {
            val chapter = loadChapter(chIdx) ?: continue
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
    }.flowOn(layoutDispatcher)

    override fun close() {
        closed = true
        layoutJob?.cancel()
        chapterLayoutJobs.values.forEach { it.cancel() }
        chapterLayoutJobs.clear()
        sessionScope.cancel()
        layoutDispatcher.close()
        _selection.value = null
        chapterLayoutCache.clear()
        lazyArchive.close()
        onClosed(bookId)
    }

    /** Computes and caches the book's body baseline font-size scale from initial chapters (>= 2000 chars). */
    fun updateBookContextBaseline(chapters: List<EpubChapter>) {
        val baseline = StylePolicy.computeBaseline(chapters)
        currentBookContext = BookContext(baselineFontScale = baseline)
    }

    /** Resolves a footnote href (same-file `#id` or cross-file `notes.xhtml#n3`). */
    override suspend fun resolveFootnote(href: String, currentChapterIndex: Int): List<EpubBlock>? =
        withContext(layoutDispatcher) {
            if (closed) return@withContext null
            markLayoutThread()
            val frag = href.substringAfter('#', "").trim()
            val filePart = href.substringBefore('#', "").trim()
            val targetChapter = if (filePart.isEmpty()) {
                loadChapter(currentChapterIndex)
            } else {
                val normalized = filePart.trimStart('/')
                val resolvedIdx = lazyArchive.spinePaths.indexOfFirst {
                    it.equals(normalized, ignoreCase = true) ||
                        it.endsWith("/$normalized", ignoreCase = true) ||
                        it.substringAfterLast('/').equals(normalized.substringAfterLast('/'), ignoreCase = true)
                }.takeIf { it >= 0 } ?: currentChapterIndex
                loadChapter(resolvedIdx)
            } ?: return@withContext null
            if (frag.isNotEmpty()) {
                targetChapter.footnotes[frag]?.let { return@withContext it }
                targetChapter.blocks.firstOrNull { frag in it.anchorIds }?.let { return@withContext listOf(it) }
            }
            null
        }

    /** Retains only chapters within [windowRadius] of [centerChapter] to bound memory growth. */
    fun pruneCachesAround(centerChapter: Int, windowRadius: Int = 2) {
        chapterLayoutCache.pruneAround(centerChapter, windowRadius, lazyArchive)
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginestylepolicykt"></a>
## 28. `app/src/main/java/com/yuedu/reader/engine/StylePolicy.kt`

```kotlin
package com.yuedu.reader.engine

import kotlin.math.min

/**
 * Per-book context supplied to [StylePolicy] for font-size normalization and color decisions.
 */
data class BookContext(
    val baselineFontScale: Float = 1.0f,
    val bodyColorArgb: Long? = null
)

/**
 * Pure-Kotlin style reconciliation layer sitting between CSS cascade and layout.
 *
 * Implements the compromise typography rule:
 *   body text follows the reader's settings; structure & emphasis follow the book.
 */
object StylePolicy {
    const val MIN_SCALE = 0.75f
    const val SOFT_CAP_START = 1.4f
    const val COMPRESSION_FACTOR = 0.25f
    const val HARD_CAP = 1.6f
    const val MIN_HEADING_FALLBACK = 1.15f
    const val HEADING_SHRINK_STEP = 0.9f
    const val MAX_HEADING_LINES_BEFORE_SHRINK = 3

    // Ratios are relative to the reader-controlled body size (1.0 = body text).
    const val HEADING_1_SCALE = 1.60f
    const val HEADING_2_SCALE = 1.38f
    const val HEADING_3_SCALE = 1.22f
    const val HEADING_4_SCALE = 1.10f
    const val HEADING_5_6_SCALE = 1.02f
    const val CAPTION_SCALE = 0.82f
    const val FOOTNOTE_SCALE = 0.82f
    const val PRE_LINE_HEIGHT = 1.45f
    const val HEADING_LINE_HEIGHT = 1.35f

    const val MAX_HORIZONTAL_MARGIN_RATIO = 0.25f
    const val MAX_VERTICAL_MARGIN_EM = 2.0f
    const val MAX_VERTICAL_MARGIN_PAGE_RATIO = 0.15f
    const val MAX_LETTER_SPACING_EM = 0.2f

    const val BASELINE_SAMPLE_TARGET_CHARS = 2000

    /**
     * Normalizes an un-clamped book font scale relative to [baseline], preserving small/medium
     * hierarchy and softly compressing oversized headings toward [HARD_CAP].
     */
    fun displayScale(bookScale: Float, baseline: Float): Float {
        val safeBaseline = if (baseline > 0.01f && baseline.isFinite()) baseline else 1.0f
        val safeBook = if (bookScale > 0.01f && bookScale.isFinite()) bookScale else safeBaseline
        val r = safeBook / safeBaseline
        return when {
            r < MIN_SCALE -> MIN_SCALE
            r <= SOFT_CAP_START -> r
            else -> min(SOFT_CAP_START + (r - SOFT_CAP_START) * COMPRESSION_FACTOR, HARD_CAP)
        }
    }

    /**
     * Computes the relative scale to store on [InlineSpan.fontScale]:
     * `displayScale(inlineRawScale) / displayScale(blockRawScale)`.
     */
    fun relativeInlineScale(inlineRawScale: Float, blockRawScale: Float, baseline: Float): Float {
        val blockDisplay = displayScale(blockRawScale, baseline).coerceAtLeast(0.01f)
        val inlineDisplay = displayScale(inlineRawScale, baseline)
        return (inlineDisplay / blockDisplay).coerceIn(0.6f, 2.0f)
    }

    /**
     * Treats near-black author text colors (e.g. #000, #333) as "unspecified" so the active
     * reader theme foreground color applies cleanly.
     */
    fun isNearBlack(argb: Long): Boolean {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        return r <= 0x44 && g <= 0x44 && b <= 0x44
    }

    /**
     * Determines the dominant body paragraph font-size scale across the sampled chapters.
     * Accumulates character counts from body paragraphs until at least [BASELINE_SAMPLE_TARGET_CHARS]
     * characters have been observed. Falls back to 1.0f if insufficient body text exists.
     */
    fun computeBaseline(chapters: List<EpubChapter>): Float {
        val weights = HashMap<Int, Long>()
        var totalChars = 0L
        for (chapter in chapters) {
            for (block in chapter.blocks) {
                totalChars += accumulateBodyScale(block, weights)
            }
            if (totalChars >= BASELINE_SAMPLE_TARGET_CHARS) break
        }
        if (totalChars < BASELINE_SAMPLE_TARGET_CHARS || weights.isEmpty()) return 1.0f
        val bestKey = weights.maxByOrNull { it.value }?.key ?: return 1.0f
        return (bestKey / 100f).coerceIn(0.4f, 3.0f)
    }

    /**
     * Computes baseline from a flat list of blocks (e.g. incrementally across chapters).
     */
    fun accumulateBodyScale(block: EpubBlock, weights: MutableMap<Int, Long>): Long {
        return when (block) {
            is EpubBlock.Paragraph -> {
                if (block.isBlankSpacer || block.isCaption) return 0L
                val len = block.codePointLength.toLong()
                if (len <= 0L) return 0L
                val bucket = Math.round(block.style.fontSizeScale.coerceIn(0.3f, 4.0f) * 100f)
                weights[bucket] = (weights[bucket] ?: 0L) + len
                len
            }
            is EpubBlock.ContainerBox -> {
                var sum = 0L
                for (child in block.children) sum += accumulateBodyScale(child, weights)
                sum
            }
            else -> 0L
        }
    }

    /**
     * Applies the compromise typography policy to a block's raw cascaded [BlockStyle].
     * Replaces the old `if (space.useBookStyles) ... else ...` branching in layout.
     */
    fun apply(raw: BlockStyle, block: EpubBlock, ctx: BookContext): BlockStyle {
        val isHeading = block is EpubBlock.Heading
        val isPre = block is EpubBlock.Preformatted
        val isCaption = block is EpubBlock.Paragraph && block.isCaption

        val isBodyOrList = (block is EpubBlock.Paragraph && !isCaption) || block is EpubBlock.ListItem
        val normalizedScale = when {
            isHeading -> when ((block as EpubBlock.Heading).level) {
                1 -> HEADING_1_SCALE
                2 -> HEADING_2_SCALE
                3 -> HEADING_3_SCALE
                4 -> HEADING_4_SCALE
                else -> HEADING_5_6_SCALE
            }
            isBodyOrList -> 1.0f
            isCaption -> CAPTION_SCALE
            isPre -> min(displayScale(raw.fontSizeScale, ctx.baselineFontScale), 0.92f)
            else -> displayScale(raw.fontSizeScale, ctx.baselineFontScale)
        }

        val resolvedLineHeight: Float? = when {
            isHeading -> HEADING_LINE_HEIGHT
            isPre -> PRE_LINE_HEIGHT
            else -> null // Body text ALWAYS follows reader's lineHeightMultiplier
        }

        val resolvedLetterSpacing = when {
            isHeading -> raw.letterSpacingEm.coerceIn(0f, MAX_LETTER_SPACING_EM)
            else -> 0f // Body letter-spacing reset to 0
        }

        // Near-black body text color treated as unspecified (uses theme text color).
        val resolvedColor = raw.colorArgb?.takeUnless { isNearBlack(it) }

        // Avoid double-indenting paragraphs that already start with full-width ideographic space.
        val startsWithFullWidthSpace = block.plainText.startsWith('\u3000')
        val resolvedIndent = if (startsWithFullWidthSpace && raw.textIndentEm > 0f) {
            0f
        } else {
            raw.textIndentEm
        }

        // Cap vertical margins to 2em per side (viewport 15% cap applied during layout).
        val resolvedMarginTop = raw.marginTopEm.coerceIn(-MAX_VERTICAL_MARGIN_EM, MAX_VERTICAL_MARGIN_EM)
        val resolvedMarginBottom = raw.marginBottomEm.coerceIn(-MAX_VERTICAL_MARGIN_EM, MAX_VERTICAL_MARGIN_EM)

        return raw.copy(
            fontSizeScale = normalizedScale,
            lineHeightRatio = resolvedLineHeight,
            letterSpacingEm = resolvedLetterSpacing,
            colorArgb = resolvedColor,
            textIndentEm = resolvedIndent,
            marginTopEm = resolvedMarginTop,
            marginBottomEm = resolvedMarginBottom
        )
    }

    /**
     * Clamps combined left + right horizontal margin (in px) to at most 25% of [viewportWidthPx].
     */
    fun clampHorizontalMargins(
        leftPx: Float,
        rightPx: Float,
        viewportWidthPx: Float
    ): Pair<Float, Float> {
        val maxTotal = (viewportWidthPx * MAX_HORIZONTAL_MARGIN_RATIO).coerceAtLeast(0f)
        val posL = leftPx.coerceAtLeast(0f)
        val posR = rightPx.coerceAtLeast(0f)
        val sum = posL + posR
        if (sum <= maxTotal || sum <= 0f) return leftPx to rightPx
        val factor = maxTotal / sum
        return (if (leftPx > 0f) leftPx * factor else leftPx) to
            (if (rightPx > 0f) rightPx * factor else rightPx)
    }

    /**
     * Clamps a single vertical margin (in px) to `min(2em, 15% of page height)`.
     */
    fun clampVerticalMargin(marginPx: Float, fontPx: Float, pageHeightPx: Float): Float {
        val emCap = MAX_VERTICAL_MARGIN_EM * fontPx
        val pageCap = if (pageHeightPx.isFinite()) pageHeightPx * MAX_VERTICAL_MARGIN_PAGE_RATIO else emCap
        val cap = min(emCap, pageCap).coerceAtLeast(0f)
        return marginPx.coerceIn(-cap, cap)
    }
}
```

<a id="appsrcmainjavacomyuedureaderenginesyncmergeenginekt"></a>
## 29. `app/src/main/java/com/yuedu/reader/engine/SyncMergeEngine.kt`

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
    val updatedAt: Long,
    val addedAt: Long = updatedAt,
    val progressUpdatedAt: Long = if (progressPct > 0) updatedAt else 0L
)

data class SyncSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val updatedAt: Long = System.currentTimeMillis(),
    val books: List<SyncBookItem> = emptyList(),
    val notes: List<ThoughtNote> = emptyList(),
    val deletedNoteIds: Set<String> = emptySet(),
    val deletedBookHashes: Map<String, Long> = emptyMap()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 3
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
        val deletedBookHashes = linkedMapOf<String, Long>()
        local.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }
        remote.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }
        val deletedNoteIds = local.deletedNoteIds + remote.deletedNoteIds

        val mergedBooks = linkedMapOf<String, SyncBookItem>()
        (local.books + remote.books).forEach { item ->
            val key = item.sha256.ifBlank { item.id }
            val deletedAt = deletedBookHashes[key]
            val effectiveAddedAt = item.addedAt.takeIf { it > 0L } ?: item.updatedAt
            // Only remove a book if the deletion tombstone is strictly newer than its addedAt
            if (deletedAt != null && deletedAt > effectiveAddedAt) return@forEach
            val existing = mergedBooks[key]
            if (existing == null) {
                mergedBooks[key] = item
            } else {
                // Keep metadata from newer updatedAt, but merge reading progress independently
                // using progressUpdatedAt so a newly imported unread book (progressUpdatedAt=0)
                // NEVER wipes cloud reading progress!
                val metaWinner = if (item.updatedAt > existing.updatedAt ||
                    (item.updatedAt == existing.updatedAt && item.addedAt > existing.addedAt)
                ) item else existing
                val progWinner = if (item.progressUpdatedAt > existing.progressUpdatedAt) item else existing
                mergedBooks[key] = metaWinner.copy(
                    progressPct = progWinner.progressPct,
                    status = progWinner.status,
                    locator = progWinner.locator,
                    progressUpdatedAt = progWinner.progressUpdatedAt
                )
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
                    val lHash = l.contentHash()
                    val rHash = r.contentHash()
                    if (lHash == rHash) {
                        val winner = if (r.updatedAt > l.updatedAt) r else l
                        mergedNotes[id] = winner.copy(baseContentHash = lHash)
                    } else {
                        // 3-way merge: only emit a conflict copy when BOTH sides changed relative to base!
                        val baseHash = l.baseContentHash ?: r.baseContentHash
                        when {
                            baseHash != null && rHash == baseHash -> {
                                // Only local changed since last sync -> local wins cleanly
                                mergedNotes[id] = l.copy(baseContentHash = lHash)
                            }
                            baseHash != null && lHash == baseHash -> {
                                // Only remote changed since last sync -> remote wins cleanly
                                mergedNotes[id] = r.copy(baseContentHash = rHash)
                            }
                            else -> {
                                // Both sides modified concurrently -> preserve BOTH copies
                                val newer = if (r.updatedAt > l.updatedAt) r else l
                                val older = if (r.updatedAt > l.updatedAt) l else r
                                val newerHash = newer.contentHash()
                                mergedNotes[newer.id] = newer.copy(baseContentHash = newerHash)
                                val conflictNote = older.copy(
                                    id = UUID.nameUUIDFromBytes(
                                        "${older.id}-conflict-${older.updatedAt}".toByteArray(Charsets.UTF_8)
                                    ).toString(),
                                    noteText = if (older.noteText.startsWith(conflictTag)) older.noteText
                                    else "$conflictTag ${older.noteText}".trim(),
                                    updatedAt = maxOf(older.updatedAt, newer.updatedAt),
                                    baseContentHash = older.contentHash()
                                )
                                mergedNotes[conflictNote.id] = conflictNote
                            }
                        }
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

<a id="appsrcmainjavacomyuedureaderenginetypefacefactorykt"></a>
## 30. `app/src/main/java/com/yuedu/reader/engine/TypefaceFactory.kt`

```kotlin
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
    private val builtInFonts = ConcurrentHashMap<String, Pair<Context, Int>>()

    fun registerBuiltInFont(context: Context, fontKey: String, @FontRes fontRes: Int) {
        builtInFonts[fontKey] = context.applicationContext to fontRes
        cache.remove("builtin:$fontKey")
    }

    fun resolve(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface {
        if (monospace) return Typeface.MONOSPACE
        return when (fontKey) {
            ReaderPreferences.FONT_SYSTEM -> Typeface.DEFAULT
            ReaderPreferences.FONT_SOURCE_HAN_SERIF -> {
                val cacheKey = "builtin:$fontKey"
                cache.getOrPut(cacheKey) {
                    val (fontContext, fontRes) = builtInFonts[fontKey]
                        ?: error("Built-in typeface is not registered: $fontKey")
                    ResourcesCompat.getFont(fontContext, fontRes)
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
```

<a id="appsrcmainjavacomyuedureaderuireaderactionskt"></a>
## 31. `app/src/main/java/com/yuedu/reader/ui/ReaderActions.kt`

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
    data class ToggleTocRow(val index: Int) : ReaderAction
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
    data class OpenFootnote(val href: String, val chapterIndex: Int, val label: String) : ReaderAction
    data class ConfirmRemoteProgressJump(val bookId: String) : ReaderAction
    data class DismissRemoteProgressJump(val bookId: String) : ReaderAction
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

<a id="appsrcmainjavacomyuedureaderuireaderuistatekt"></a>
## 32. `app/src/main/java/com/yuedu/reader/ui/ReaderUiState.kt`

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

data class TocRow(
    val originalIndex: Int,
    val item: TocItem,
    val hasChildren: Boolean,
    val expanded: Boolean
)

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
    val currentCharOffset: Int = 0,
    val pageIndex: Int = 0,
    val controlsVisible: Boolean = false,
    val contentsVisible: Boolean = false,
    val isNavigatingToToc: Boolean = false,
    val isOpeningBook: Boolean = false,
    val showOpeningIndicator: Boolean = false,
    val openingStageText: String = "",
    val selectedSentence: String? = null,
    val readerThemeIndex: Int = 0,
    val fontIndex: Int = 0,
    val fontSizeSp: Int = ReaderOptions.FONT_SIZE_DEFAULT_SP,
    val lineHeightRatio: Float = ReaderOptions.LINE_HEIGHT_DEFAULT,
    val isVerticalScroll: Boolean = true,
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
    val tocRows: List<TocRow> = emptyList(),
    val readerThemes: List<ReaderThemeSpec> = ReaderOptions.readerThemes,
    val importCandidates: List<ImportFileCandidate> = emptyList(),
    val importResults: List<ImportResultItem> = emptyList(),
    val translateTools: List<Int> = ReaderOptions.translateTools,
    val darkModes: List<Int> = ReaderOptions.darkModes,
    val filteredBooks: List<Book> = emptyList(),
    val filteredNotes: List<ThoughtNote> = emptyList(),
    val hasAnyNotes: Boolean = false,
    val bookTitles: Map<String, String> = emptyMap(),
    val bookCovers: Map<String, String> = emptyMap()
) {
    val currentBook: Book? get() = books.find { it.id == selectedBookId }
}
```

<a id="appsrcmainjavacomyuedureaderuireaderviewmodelkt"></a>
## 33. `app/src/main/java/com/yuedu/reader/ui/ReaderViewModel.kt`

```kotlin
package com.yuedu.reader.ui
import kotlin.math.roundToInt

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
import com.yuedu.reader.engine.BookMetadata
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
import com.yuedu.reader.engine.TypefaceFactory
import com.yuedu.reader.engine.WebDavConfig
import com.yuedu.reader.engine.WebDavSyncEngine
import com.yuedu.reader.engine.WebDavSyncResult
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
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
    private val bookCovers = mutableMapOf<String, String>()
    private val collapsedTocRows = mutableSetOf<Int>()
    private val bookHashes = mutableMapOf<String, String>()
    private val bookLocators = mutableMapOf<String, Locator>()
    private val bookUpdatedAt = mutableMapOf<String, Long>()
    private val bookProgressUpdatedAt = mutableMapOf<String, Long>()
    private val deletedNoteIds = mutableSetOf<String>()
    private val deletedBookHashes = mutableMapOf<String, Long>()
    private val uploadedBookHashes = mutableSetOf<String>()
    private val deletedRemoteBookHashes = mutableSetOf<String>()
    private val pendingRemoteProgress = mutableMapOf<String, SyncBookItem>()

    private var libLoadState: LibraryLoadState = LibraryLoadState.Loading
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
    private var currentCharOffset = 0
    private var pageIndex = 0
    private var controlsVisible = false
    private var contentsVisible = false
    private var isNavigatingToToc = false
    private var tocNavigationJob: Job? = null
    private var lastIsWide = false
    private var isOpeningBook = false
    private var showOpeningIndicator = false
    private var openingStageText = ""
    private var openBookJob: Job? = null
    private var openIndicatorJob: Job? = null
    private var selectedSentence: String? = null
    private var readerThemeIndex = 0
    private var effectiveThemeIndex = 0
    private var fontIndex = 0
    private var fontSizeSp = ReaderOptions.FONT_SIZE_DEFAULT_SP
    private var lineHeightRatio = ReaderOptions.LINE_HEIGHT_DEFAULT
    private var isVerticalScroll = true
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
    private var syncJob: Job? = null
    private var pendingSyncAgain = false
    private var syncRetryCount = 0
    private val currentBook: Book? get() = books.find { it.id == selectedBookId }
    internal var readerSession: BookSession? = null
        private set
    private var sessionPositionJob: Job? = null
    private var sessionSelectionJob: Job? = null

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    init {
        TypefaceFactory.registerBuiltInFont(
            getApplication(),
            ReaderPreferences.FONT_SOURCE_HAN_SERIF,
            R.font.source_han_serif_cn_regular
        )
        publishUiState()
        viewModelScope.launch {
            val (loadResult, savedPassword) = withContext(Dispatchers.IO) {
                val res = repository.loadState()
                val pw = if (res is StoreLoadResult.Success && res.state.hasAccount) {
                    repository.loadWebDavPassword()
                } else ""
                res to pw
            }
            applyRestoredState(loadResult, savedPassword)
            publishUiState()
            if (hasAccount && switches.autoSync && !isReadOnlyMode) {
                scheduleAutoSync()
            }
        }
    }

    private fun applyRestoredState(loadResult: StoreLoadResult, savedPassword: String) {
        when (loadResult) {
            StoreLoadResult.NoFile -> {
                isReadOnlyMode = false
                libLoadState = LibraryLoadState.Ready
            }
            is StoreLoadResult.Corrupt -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Error(loadResult.reason)
                showSnackRes(R.string.snackbar_state_corrupted)
            }
            is StoreLoadResult.VersionTooNew -> {
                isReadOnlyMode = true
                libLoadState = LibraryLoadState.Ready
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
                    val hash = rec.sha256.ifBlank { hydratedBook.id }
                    val coverFile = coverFileFor(hash)
                    if (coverFile.exists()) {
                        bookCovers[hydratedBook.id] = coverFile.absolutePath
                    }
                    if (rec.sha256.isNotBlank()) bookHashes[hydratedBook.id] = rec.sha256
                    else bookHashes[hydratedBook.id] = hydratedBook.id
                    rec.locator?.let { bookLocators[hydratedBook.id] = it }
                    bookUpdatedAt[hydratedBook.id] = rec.updatedAt
                    bookProgressUpdatedAt[hydratedBook.id] = rec.progressUpdatedAt
                }
                notes.addAll(persisted.notes)
                deletedNoteIds.addAll(persisted.deletedNoteIds)
                deletedBookHashes.putAll(persisted.deletedBookHashes)
                uploadedBookHashes.addAll(persisted.uploadedBookHashes)
                deletedRemoteBookHashes.addAll(persisted.deletedRemoteBookHashes)
                persisted.fonts.forEach { font ->
                    if (File(font.filePath).exists()) {
                        importedFonts += font.name
                        importedFontFiles[font.name] = font.filePath
                    }
                }
                readerThemeIndex = persisted.readerThemeIndex
                effectiveThemeIndex = persisted.readerThemeIndex
                fontIndex = persisted.fontIndex.coerceIn(0, importedFonts.size + 1)
                fontSizeSp = persisted.fontSizeSp.coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP)
                lineHeightRatio = persisted.lineHeightRatio.coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX)
                isVerticalScroll = persisted.isVerticalScroll
                translateToolIndex = persisted.translateToolIndex
                darkModeIndex = persisted.darkModeIndex
                switches = persisted.switches
                hasAccount = persisted.hasAccount
                webDavEtag = persisted.webDavEtag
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
                isReadOnlyMode = false
                libLoadState = LibraryLoadState.Ready
                if (loadResult.recoveredFromBackup) {
                    showSnackRes(R.string.snackbar_recovered_from_backup)
                }
            }
        }
        selectedBookId = books.firstOrNull()?.id.orEmpty()
    }


    private fun coverFileFor(hash: String): File {
        val dir = File(getApplication<Application>().filesDir, "covers").apply { mkdirs() }
        return File(dir, "$hash.img")
    }

    private fun saveCoverIfPresent(bookId: String, hash: String, meta: BookMetadata) {
        val bytes = meta.coverBytes ?: return
        runCatching {
            val f = coverFileFor(hash)
            f.writeBytes(bytes)
            bookCovers[bookId] = f.absolutePath
        }
    }

    private fun deleteCoverIfPresent(bookId: String, hash: String) {
        bookCovers.remove(bookId)?.let { path -> runCatching { File(path).delete() } }
        if (hash.isNotBlank()) runCatching { coverFileFor(hash).delete() }
    }

    private fun ensureCover(bookId: String) {
        if (bookCovers.containsKey(bookId)) return
        val filePath = bookFiles[bookId] ?: return
        val hash = bookHashes[bookId].orEmpty().ifBlank { bookId }
        val existing = coverFileFor(hash)
        if (existing.exists()) {
            bookCovers[bookId] = existing.absolutePath
            publishUiState()
            return
        }
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                val file = File(filePath)
                if (!file.exists()) return@withContext null
                val parsed = EpubPackageParser.parseMetadataOnly(file)
                val bytes = (parsed as? EpubPackageParser.ParseResult.Success)?.book?.metadata?.coverBytes
                    ?: return@withContext null
                runCatching {
                    val f = coverFileFor(hash)
                    f.writeBytes(bytes)
                    f.absolutePath
                }.getOrNull()
            }
            if (saved != null) {
                bookCovers[bookId] = saved
                publishUiState()
            }
        }
    }

    private fun expandActiveTocAncestors() {
        val toc = readerSession?.tocState?.value ?: readerSession?.toc.orEmpty()
        if (toc.isEmpty()) return
        val activeIdx = toc.indexOfLast { item ->
            item.index < chapterIndex ||
                (item.index == chapterIndex && item.charOffset <= currentCharOffset)
        }.coerceAtLeast(0)
        var targetLevel = toc[activeIdx].level
        for (i in activeIdx - 1 downTo 0) {
            if (toc[i].level < targetLevel) {
                collapsedTocRows.remove(i)
                targetLevel = toc[i].level
                if (targetLevel == 0) break
            }
        }
    }

    private fun schedulePersist() {
        if (repository.isWriteBlocked) return
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            delay(400)
            val snapshot = buildPersistedSnapshot()
            val seq = repository.nextWriteSeq()
            withContext(Dispatchers.IO) {
                repository.saveState(snapshot, seq)
            }
        }
    }

    private fun scheduleAutoSync(delayMs: Long = AUTO_SYNC_THROTTLE_MS) {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        if (autoSyncJob?.isActive == true) return // Throttle: keep existing scheduled sync instead of resetting
        autoSyncJob = viewModelScope.launch {
            delay(delayMs)
            autoSyncJob = null
            if (canRunNetworkTransfer()) {
                syncNow()
            }
        }
    }

    private fun scheduleSyncRetryBackoff() {
        if (!hasAccount || !switches.autoSync || isReadOnlyMode) return
        val exp = syncRetryCount.coerceAtMost(4)
        val backoffMs = (30_000L shl exp).coerceAtMost(300_000L)
        syncRetryCount++
        scheduleAutoSync(backoffMs)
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
    private fun buildPersistedSnapshot(): PersistedAppState {
        val persistedBooks = books.map { book ->
            val progTs = bookProgressUpdatedAt[book.id] ?: book.progressUpdatedAt
            PersistedBookRecord(
                book = book.copy(progressUpdatedAt = progTs),
                filePath = bookFiles[book.id],
                sha256 = bookHashes[book.id].orEmpty().ifBlank { book.sha256 },
                locator = bookLocators[book.id],
                addedAt = book.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[book.id] ?: book.updatedAt),
                updatedAt = bookUpdatedAt[book.id] ?: book.updatedAt,
                progressUpdatedAt = progTs
            )
        }
        val persistedFonts = importedFonts.mapNotNull { name ->
            val path = importedFontFiles[name] ?: return@mapNotNull null
            PersistedFontRecord(name, path)
        }
        return PersistedAppState(
            books = persistedBooks,
            notes = notes.toList(),
            deletedNoteIds = deletedNoteIds.toSet(),
            deletedBookHashes = deletedBookHashes.toMap(),
            uploadedBookHashes = uploadedBookHashes.toSet(),
            deletedRemoteBookHashes = deletedRemoteBookHashes.toSet(),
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
    }

    fun persistNow() {
        if (repository.isWriteBlocked) return
        val snapshot = buildPersistedSnapshot()
        repository.saveState(snapshot, repository.nextWriteSeq())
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
            ReaderAction.OpenContents -> { expandActiveTocAncestors(); controlsVisible = false; contentsVisible = true }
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
            is ReaderAction.ToggleTocRow -> {
                if (action.index in collapsedTocRows) collapsedTocRows.remove(action.index)
                else collapsedTocRows.add(action.index)
            }
            is ReaderAction.SelectTocItem -> {
                val session = readerSession
                val tocList = session?.tocState?.value ?: session?.toc.orEmpty()
                val item = tocList.getOrNull(action.index)
                controlsVisible = false
                if (item != null && session != null) {
                    tocNavigationJob?.cancel()
                    isNavigatingToToc = true
                    tocNavigationJob = viewModelScope.launch {
                        val navResult = session.goToTocItemSuspending(item)
                        isNavigatingToToc = false
                        when (navResult) {
                            is com.yuedu.reader.engine.NavResult.Arrived -> {
                                contentsVisible = false
                            }
                            is com.yuedu.reader.engine.NavResult.Failed -> {
                                contentsVisible = false
                                showSnack(navResult.reason)
                            }
                        }
                        publishUiState()
                    }
                } else {
                    isNavigatingToToc = false
                    contentsVisible = false
                }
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
                fontSizeSp = action.size.coerceIn(ReaderOptions.FONT_SIZE_MIN_SP, ReaderOptions.FONT_SIZE_MAX_SP)
                applyReaderPreferences()
                schedulePersist()
            }
            is ReaderAction.SetLineHeight -> {
                lineHeightRatio = action.ratio.coerceIn(ReaderOptions.LINE_HEIGHT_MIN, ReaderOptions.LINE_HEIGHT_MAX)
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
            is ReaderAction.OpenFootnote -> openFootnote(action.href, action.chapterIndex, action.label)
            is ReaderAction.ConfirmRemoteProgressJump -> confirmRemoteProgressJump(action.bookId)
            is ReaderAction.DismissRemoteProgressJump -> dismissRemoteProgressJump(action.bookId)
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

    private fun cancelOpeningBook() {
        openIndicatorJob?.cancel()
        openIndicatorJob = null
        openBookJob?.cancel()
        openBookJob = null
        isOpeningBook = false
        showOpeningIndicator = false
        openingStageText = ""
    }

    private fun startReading() {
        if (isOpeningBook || openBookJob?.isActive == true) return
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
        controlsVisible = false
        contentsVisible = false
        isOpeningBook = true
        showOpeningIndicator = false
        openingStageText = "正在打开书籍…"
        push(Screen.READING)
        publishUiState()

        openIndicatorJob?.cancel()
        openIndicatorJob = viewModelScope.launch {
            delay(200)
            if (isOpeningBook) {
                showOpeningIndicator = true
                publishUiState()
            }
        }

        openBookJob = viewModelScope.launch {
            val sha = bookHashes[targetBookId] ?: targetBookId
            val result = realReaderEngine.open(
                bookFile = File(filePath),
                canonicalBookId = sha,
                onStage = { stage ->
                    if (isOpeningBook) {
                        openingStageText = stage
                        publishUiState()
                    }
                }
            )
            openIndicatorJob?.cancel()
            openIndicatorJob = null
            if (!isOpeningBook) {
                // User backed out while opening — discard session cleanly
                if (result is OpenResult.Success) result.session.close()
                return@launch
            }
            isOpeningBook = false
            showOpeningIndicator = false
            openingStageText = ""
            when (result) {
                is OpenResult.Success -> {
                    attachSessionAndOpen(targetBookId, result.session, pushReading = false)
                    publishUiState()
                }
                is OpenResult.DrmProtected -> {
                    if (screen == Screen.READING && backStack.isNotEmpty()) {
                        screen = backStack.removeAt(backStack.lastIndex)
                    }
                    showSnackRes(R.string.import_drm_reason)
                    publishUiState()
                }
                is OpenResult.Corrupt -> {
                    if (screen == Screen.READING && backStack.isNotEmpty()) {
                        screen = backStack.removeAt(backStack.lastIndex)
                    }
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

    private fun attachSessionAndOpen(bookId: String, session: BookSession, pushReading: Boolean = true) {
        collapsedTocRows.clear()
        readerSession = session
        session.apply(readerPreferences())
        // Restore locator with userInitiated = false so opening never overwrites newer remote progress!
        bookLocators[bookId]?.let { savedLocator ->
            runCatching { session.goTo(savedLocator, userInitiated = false) }
        }
        sessionPositionJob = viewModelScope.launch {
            session.position.collect { position ->
                val chapterChanged = chapterIndex != position.chapterIndex
                chapterIndex = position.chapterIndex
                currentTocFragment = position.locator.fragment
                currentCharOffset = position.locator.charOffset
                pageIndex = position.currentPage
                if (position.isUserNavigation) {
                    bookLocators[bookId] = position.locator
                    val now = System.currentTimeMillis()
                    bookUpdatedAt[bookId] = now
                    bookProgressUpdatedAt[bookId] = now
                    val pct = (position.progress * 100f).roundToInt().coerceIn(0, 100)
                    val idx = books.indexOfFirst { it.id == bookId }
                    if (idx >= 0) {
                        val existing = books[idx]
                        val newStatus = when {
                            pct >= 99 -> BookReadingStatus.READ
                            pct > 0 -> BookReadingStatus.IN_PROGRESS
                            else -> existing.status
                        }
                        if (existing.progressPct != pct || existing.status != newStatus) {
                            books[idx] = existing.copy(
                                progressPct = pct,
                                status = newStatus,
                                updatedAt = now,
                                progressUpdatedAt = now
                            )
                        } else {
                            books[idx] = existing.copy(progressUpdatedAt = now)
                        }
                    }
                    schedulePersist()
                    scheduleAutoSync()
                }
                // Only rebuild full ReaderUiState when chapter changes or TOC/controls are visible;
                // high-frequency vertical scroll offsets are read directly from session.position.
                if (chapterChanged || contentsVisible || controlsVisible) {
                    publishUiState()
                }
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
        contentsVisible = false
        if (pushReading) push(Screen.READING)
    }

    private fun clearSelection() {
        selectedSentence = null
        readerSession?.clearSelection()
    }

    private fun resolveFontChoice(): Pair<String, String?> = when (fontIndex) {
        1 -> ReaderPreferences.FONT_SOURCE_HAN_SERIF to null
        in 2..Int.MAX_VALUE -> {
            val fontName = importedFonts.getOrNull(fontIndex - 2)
            val filePath = fontName?.let { importedFontFiles[it] }
            if (fontName != null && !filePath.isNullOrBlank() && File(filePath).exists()) {
                filePath to filePath
            } else {
                ReaderPreferences.FONT_SYSTEM to null
            }
        }
        else -> ReaderPreferences.FONT_SYSTEM to null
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
        val toc = readerSession?.tocState?.value ?: readerSession?.toc.orEmpty()
        val tocRows = mutableListOf<TocRow>()
        var skipBelowLevel = -1
        toc.forEachIndexed { i, item ->
            if (skipBelowLevel >= 0) {
                if (item.level > skipBelowLevel) return@forEachIndexed
                skipBelowLevel = -1
            }
            val hasChildren = i + 1 < toc.size && toc[i + 1].level > item.level
            val expanded = i !in collapsedTocRows
            tocRows += TocRow(i, item, hasChildren, expanded)
            if (!expanded) skipBelowLevel = item.level
        }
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
            currentCharOffset = currentCharOffset,
            pageIndex = pageIndex,
            controlsVisible = controlsVisible,
            contentsVisible = contentsVisible,
            isNavigatingToToc = isNavigatingToToc,
            isOpeningBook = isOpeningBook,
            showOpeningIndicator = showOpeningIndicator,
            openingStageText = openingStageText,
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
            tocItems = toc,
            tocRows = tocRows,
            readerThemes = ReaderOptions.readerThemes,
            importCandidates = importCandidates,
            importResults = importResults,
            translateTools = ReaderOptions.translateTools,
            darkModes = ReaderOptions.darkModes,
            filteredBooks = filteredBooks,
            filteredNotes = filteredNotes,
            hasAnyNotes = notes.any { it.bookId in validBookIds },
            bookTitles = books.associate { it.id to it.title },
            bookCovers = bookCovers.toMap()
        )
    }

    private fun publishUiState() {
        _uiState.value = createUiState()
    }

    private fun setBookFilter(value: BookFilter, isWide: Boolean) {
        lastIsWide = isWide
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
        cancelOpeningBook(); clearSelection(); controlsVisible = false; contentsVisible = false; snackbar = null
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
        if (screen == Screen.READING && isOpeningBook) {
            cancelOpeningBook()
            if (backStack.isNotEmpty()) screen = backStack.removeAt(backStack.lastIndex)
            return
        }
        if (screen == Screen.READING && contentsVisible && !forceNavigation) { contentsVisible = false; return }
        if (screen == Screen.READING && controlsVisible && !forceNavigation) { controlsVisible = false; return }
        if (backStack.isNotEmpty()) {
            screen = backStack.removeAt(backStack.lastIndex)
            controlsVisible = false
            contentsVisible = false
            fromReadingToSettings = false
            snackbar = null
        } else if (screen != Screen.LIBRARY) {
            selectTab(Screen.LIBRARY)
        }
    }

    fun openBook(book: Book, isWide: Boolean) {
        lastIsWide = isWide
        selectedBookId = book.id
        ensureCover(book.id)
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
                        withContext(Dispatchers.IO) {
                            val parsed = EpubPackageParser.parseMetadataOnly(targetFile)
                            if (parsed is EpubPackageParser.ParseResult.Success) {
                                saveCoverIfPresent(bookId, sha, parsed.book.metadata)
                            }
                        }
                        schedulePersist()
                        showSnackRes(R.string.snackbar_book_downloaded, listOf(book.title))
                    }
                    publishUiState()
                }
            } catch (e: CancellationException) {
                throw e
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
        deleteCoverIfPresent(b.id, hash)
        if (hash.isNotBlank()) {
            deletedBookHashes[hash] = System.currentTimeMillis()
            uploadedBookHashes.remove(hash)
            deletedRemoteBookHashes.remove(hash)
        }
        bookLocators.remove(b.id)
        bookUpdatedAt.remove(b.id)
        bookProgressUpdatedAt.remove(b.id)
        pendingRemoteProgress.remove(b.id)
        books.removeAll { it.id == b.id }
        notes.filter { it.bookId == b.id }.forEach { deletedNoteIds += it.id }
        notes.removeAll { it.bookId == b.id }
        selectedBookId = if (lastIsWide) books.firstOrNull()?.id.orEmpty() else ""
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
        if (syncJob?.isActive == true) {
            pendingSyncAgain = true
            return
        }
        syncStatus = SyncStatus.SYNCING
        val config = WebDavConfig(webDavForm.url, webDavForm.user, webDavForm.password)
        val conflictTag = getApplication<Application>().getString(R.string.sync_conflict_note_tag)

        syncJob = viewModelScope.launch {
            val sentNoteHashes = notes.associate { it.id to it.contentHash() }
            val snapshot = SyncSnapshot(
                books = books.map { b ->
                    val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                    val progTs = bookProgressUpdatedAt[b.id] ?: b.progressUpdatedAt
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
                        updatedAt = bookUpdatedAt[b.id] ?: b.updatedAt,
                        addedAt = b.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[b.id] ?: b.updatedAt),
                        progressUpdatedAt = progTs
                    )
                },
                notes = notes.toList(),
                deletedNoteIds = deletedNoteIds.toSet(),
                deletedBookHashes = deletedBookHashes.toMap()
            )
            when (val result = webDavEngine.syncSnapshot(config, snapshot, webDavEtag, conflictTag)) {
                is WebDavSyncResult.Success -> {
                    syncRetryCount = 0
                    webDavEtag = result.etag
                    applyMergedSnapshot(result.merged, sentNoteHashes)
                    var failedBookOps = 0
                    // Upload only alive local books that have not already been uploaded
                    books.forEach { b ->
                        val localPath = bookFiles[b.id]
                        val hash = bookHashes[b.id].orEmpty().ifBlank { b.sha256 }
                        val delAt = deletedBookHashes[hash]
                        val alive = delAt == null || (b.addedAt.takeIf { it > 0L } ?: b.updatedAt) >= delAt
                        if (!localPath.isNullOrBlank() && File(localPath).exists() && alive && hash !in uploadedBookHashes) {
                            val uploadRes = webDavEngine.uploadBook(config, File(localPath), hash)
                            if (uploadRes.isSuccess) {
                                uploadedBookHashes.add(hash)
                                deletedRemoteBookHashes.remove(hash)
                            } else {
                                failedBookOps++
                            }
                        }
                    }
                    // Clean up remote files only for tombstones not yet deleted remotely
                    val aliveHashes = books.map { bookHashes[it.id].orEmpty().ifBlank { it.sha256 } }.toSet()
                    deletedBookHashes.forEach { (hash, _) ->
                        if (hash !in aliveHashes && hash !in deletedRemoteBookHashes) {
                            val delRes = webDavEngine.deleteRemoteBook(config, hash)
                            if (delRes.isSuccess) {
                                deletedRemoteBookHashes.add(hash)
                                uploadedBookHashes.remove(hash)
                            } else {
                                failedBookOps++
                            }
                        }
                    }
                    syncStatus = SyncStatus.OK
                    syncAtTextRes = result.syncedAtRes
                    if (failedBookOps > 0) {
                        showSnackRes(R.string.snackbar_sync_partial_failure, listOf(failedBookOps))
                    }
                    schedulePersist()
                }
                WebDavSyncResult.AuthExpired -> syncStatus = SyncStatus.AUTH_EXPIRED
                WebDavSyncResult.Offline -> {
                    syncStatus = SyncStatus.OFFLINE
                    scheduleSyncRetryBackoff()
                }
                WebDavSyncResult.VersionTooOld -> {
                    syncStatus = SyncStatus.VERSION_OLD
                    isReadOnlyMode = true
                }
                is WebDavSyncResult.Failure -> {
                    syncStatus = SyncStatus.OFFLINE
                    showSnack(result.message)
                    scheduleSyncRetryBackoff()
                }
            }
            publishUiState()
            if (pendingSyncAgain) {
                pendingSyncAgain = false
                if (hasAccount && canRunNetworkTransfer()) {
                    syncJob = null
                    syncNow()
                }
            }
        }
    }

    private fun applyMergedSnapshot(
        merged: SyncSnapshot,
        sentNoteHashes: Map<String, String> = emptyMap()
    ) {
        deletedNoteIds.addAll(merged.deletedNoteIds)
        merged.deletedBookHashes.forEach { (hash, ts) ->
            deletedBookHashes[hash] = maxOf(deletedBookHashes[hash] ?: Long.MIN_VALUE, ts)
        }

        // Remove local books & files only when deletion tombstone is strictly newer than addedAt
        val toRemove = books.filter { b ->
            val hash = bookHashes[b.id] ?: b.sha256
            val delAt = deletedBookHashes[hash]
            val addedAt = b.addedAt.takeIf { it > 0L } ?: (bookUpdatedAt[b.id] ?: b.updatedAt)
            delAt != null && delAt > addedAt
        }
        toRemove.forEach { b ->
            if (readerSession?.bookId == b.id) closeCurrentSession()
            bookFiles.remove(b.id)?.let { path -> runCatching { File(path).delete() } }
            val removedHash = bookHashes.remove(b.id) ?: b.sha256
            deleteCoverIfPresent(b.id, removedHash)
            bookLocators.remove(b.id)
            bookUpdatedAt.remove(b.id)
            bookProgressUpdatedAt.remove(b.id)
            pendingRemoteProgress.remove(b.id)
            books.remove(b)
        }

        // Merge remote book metadata & reading progress independently using progressUpdatedAt
        merged.books.forEach { remoteBook ->
            val keyHash = remoteBook.sha256.ifBlank { remoteBook.id }
            val delAt = deletedBookHashes[keyHash]
            val remoteAddedAt = remoteBook.addedAt.takeIf { it > 0L } ?: remoteBook.updatedAt
            if (delAt != null && delAt > remoteAddedAt) return@forEach
            val existingIdx = books.indexOfFirst {
                (bookHashes[it.id] == keyHash) || it.id == remoteBook.id
            }
            if (existingIdx >= 0) {
                val existing = books[existingIdx]
                val localId = existing.id
                val localMetaTime = bookUpdatedAt[localId] ?: existing.updatedAt
                val localProgTime = bookProgressUpdatedAt[localId] ?: existing.progressUpdatedAt
                val isActivelyReadingThisBook = screen == Screen.READING && selectedBookId == localId
                val progDiff = kotlin.math.abs(remoteBook.progressPct - existing.progressPct)

                if (remoteBook.progressUpdatedAt > localProgTime) {
                    if (isActivelyReadingThisBook && progDiff >= REMOTE_PROGRESS_PROMPT_THRESHOLD_PCT && remoteBook.locator != null) {
                        pendingRemoteProgress[localId] = remoteBook
                        if (overlay == null) {
                            overlay = OverlayState.RemoteProgressConfirm(
                                bookId = localId,
                                bookTitle = existing.title,
                                localProgressPct = existing.progressPct,
                                remoteProgressPct = remoteBook.progressPct
                            )
                        }
                    } else {
                        books[existingIdx] = books[existingIdx].copy(
                            progressPct = remoteBook.progressPct,
                            status = remoteBook.status,
                            progressUpdatedAt = remoteBook.progressUpdatedAt
                        )
                        remoteBook.locator?.let { bookLocators[localId] = it }
                        bookProgressUpdatedAt[localId] = remoteBook.progressUpdatedAt
                    }
                }
                if (remoteBook.updatedAt > localMetaTime) {
                    books[existingIdx] = books[existingIdx].copy(updatedAt = remoteBook.updatedAt)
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
                    addedAt = remoteAddedAt,
                    updatedAt = remoteBook.updatedAt,
                    progressUpdatedAt = remoteBook.progressUpdatedAt
                )
                bookHashes[keyHash] = keyHash
                remoteBook.locator?.let { bookLocators[keyHash] = it }
                bookUpdatedAt[keyHash] = remoteBook.updatedAt
                bookProgressUpdatedAt[keyHash] = remoteBook.progressUpdatedAt
            }
        }

        // P0 fix: re-merge against CURRENT live local notes so edits/additions made while
        // the network sync was in flight are never wiped.
        val liveLocalSnapshot = com.yuedu.reader.engine.SyncSnapshot(
            notes = notes.toList(),
            deletedNoteIds = deletedNoteIds.toSet()
        )
        val finalNotesMerged = com.yuedu.reader.engine.SyncMergeEngine.mergeSnapshots(
            local = liveLocalSnapshot,
            remote = merged
        )
        val uploadedIds = merged.notes.map { it.id }.toSet()
        notes.clear()
        notes.addAll(
            finalNotesMerged.notes
                .filter { it.id !in deletedNoteIds }
                .map { note ->
                    val currentHash = note.contentHash()
                    val sentHash = sentNoteHashes[note.id]
                    val editedWhileInFlight = sentHash != null && sentHash != currentHash
                    if (!editedWhileInFlight && note.id in uploadedIds) {
                        note.copy(baseContentHash = currentHash)
                    } else {
                        note
                    }
                }
        )
    }

    private fun openFootnote(href: String, chapterIdx: Int, label: String) {
        val session = readerSession ?: return
        viewModelScope.launch {
            val blocks = session.resolveFootnote(href, chapterIdx)
            if (readerSession !== session) return@launch
            val content = blocks
                ?.joinToString("\n\n") { it.plainText.trim() }
                ?.takeIf(String::isNotBlank)
                ?: return@launch
            overlay = OverlayState.Footnote(title = label, content = content)
            publishUiState()
        }
    }

    private fun confirmRemoteProgressJump(bookId: String) {
        overlay = null
        val remoteBook = pendingRemoteProgress.remove(bookId) ?: return
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(
                progressPct = remoteBook.progressPct,
                status = remoteBook.status,
                progressUpdatedAt = remoteBook.progressUpdatedAt
            )
            bookProgressUpdatedAt[bookId] = remoteBook.progressUpdatedAt
        }
        remoteBook.locator?.let { loc ->
            bookLocators[bookId] = loc
            if (selectedBookId == bookId) {
                readerSession?.goTo(loc, userInitiated = false)
            }
        }
        schedulePersist()
    }

    private fun dismissRemoteProgressJump(bookId: String) {
        overlay = null
        pendingRemoteProgress.remove(bookId)
        val now = System.currentTimeMillis()
        bookProgressUpdatedAt[bookId] = now
        val idx = books.indexOfFirst { it.id == bookId }
        if (idx >= 0) {
            books[idx] = books[idx].copy(progressUpdatedAt = now)
        }
        schedulePersist()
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
        // Only register currently downloaded books as existing so cloud-only or re-imported books succeed
        val downloadedHashes = books.filter { it.isDownloaded }
            .map { bookHashes[it.id].orEmpty().ifBlank { it.sha256 } }
            .toSet()
        importService.registerExistingHashes(downloadedHashes)
        val app = getApplication<Application>()
        viewModelScope.launch {
            val outcome = importService.importFiles(pickedFiles)
            val results = mutableListOf<ImportResultItem>()
            var importedAny = false
            outcome.importedIndices.forEach { index ->
                val file = outcome.importedFiles[index] ?: return@forEach
                val hash = outcome.importedHashes[index] ?: return@forEach
                val parsedPair = withContext(Dispatchers.IO) {
                    val res = EpubPackageParser.parseMetadataOnly(file)
                    if (res is EpubPackageParser.ParseResult.Success) {
                        val coverPath = res.book.metadata.coverBytes?.let { bytes ->
                            runCatching {
                                val f = coverFileFor(hash)
                                f.writeBytes(bytes)
                                f.absolutePath
                            }.getOrNull()
                        }
                        res to coverPath
                    } else {
                        runCatching { file.delete() }
                        res to null
                    }
                }
                val openResult = parsedPair.first
                val savedCoverPath = parsedPair.second
                if (openResult is EpubPackageParser.ParseResult.Success) {
                    val meta = openResult.book.metadata
                    val title = meta.title.takeIf(String::isNotBlank)
                        ?: file.nameWithoutExtension.ifBlank { app.getString(R.string.import_untitled) }
                    val author = meta.author.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_unknown_author)
                    val description = meta.description.takeIf(String::isNotBlank)
                        ?: app.getString(R.string.import_local_desc)
                    val now = System.currentTimeMillis()
                    val existingIdx = books.indexOfFirst {
                        it.id == hash || bookHashes[it.id] == hash
                    }
                    val targetBookId: String
                    if (existingIdx >= 0) {
                        val existing = books[existingIdx]
                        targetBookId = existing.id
                        books[existingIdx] = existing.copy(
                            title = title,
                            author = author,
                            description = description,
                            sizeText = formatImportedSize(file.length()),
                            isDownloaded = true,
                            addedAt = now,
                            updatedAt = now
                        )
                    } else {
                        targetBookId = hash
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
                                addedAt = now,
                                updatedAt = now
                            )
                        )
                    }
                    bookUpdatedAt[targetBookId] = now
                    if (savedCoverPath != null) bookCovers[targetBookId] = savedCoverPath
                    bookFiles[targetBookId] = file.absolutePath
                    bookHashes[targetBookId] = hash
                    selectedBookId = targetBookId
                    importedAny = true
                    val name = importCandidates.getOrNull(index)?.name ?: file.name
                    results += ImportResultItem(name, app.getString(R.string.import_success_reason), isSuccess = true, isError = false)
                } else {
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
            if (importedAny) {
                // Reset filter & search so newly imported books are always visible immediately
                filter = BookFilter.ALL
                searchQuery = ""
            }
            importResults = results
            schedulePersist()
            if (pickedFiles.size > 1 || outcome.failures.isNotEmpty()) {
                overlay = OverlayState.ImportResult
            } else {
                overlay = null
                showSnackRes(if (importedAny) R.string.snackbar_book_imported else R.string.snackbar_import_failed)
            }
            publishUiState()
        }
    }

    fun setImportUris(uris: List<Uri>) {
        viewModelScope.launch {
            importCandidates = importService.candidatesFromUris(uris)
            importResults = emptyList()
            if (importCandidates.isEmpty()) {
                pickedFiles = emptySet()
                overlay = null
                showSnackRes(R.string.snackbar_no_epub_selected)
            } else {
                pickedFiles = importCandidates.indices.toSet()
                performImport()
            }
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
        cancelOpeningBook()
        tocNavigationJob?.cancel()
        persistJob?.cancel()
        autoSyncJob?.cancel()
        syncJob?.cancel()
        persistNow()
        closeCurrentSession()
        super.onCleared()
    }

    companion object {
        private const val AUTO_SYNC_THROTTLE_MS = 180_000L
        private const val REMOTE_PROGRESS_PROMPT_THRESHOLD_PCT = 5
    }
}
```

<a id="appsrcmainjavacomyuedureaderuiyueduappkt"></a>
## 34. `app/src/main/java/com/yuedu/reader/ui/YueduApp.kt`

```kotlin
package com.yuedu.reader.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import com.yuedu.reader.ui.theme.LocalSharedTransitionScope
import com.yuedu.reader.ui.theme.YueduMotion
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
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
import com.yuedu.reader.data.NavRoute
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
                        val launched = launchTranslation(
                            context = context,
                            quote = quote,
                            toolIndex = vm.uiState.value.translateToolIndex,
                            chooserTitle = translateLabel
                        )
                        if (launched) {
                            vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_requested))
                        } else {
                            vm.dispatch(ReaderAction.ShowSnackbar(textRes = R.string.snackbar_translation_unavailable))
                        }
                        vm.dispatch(ReaderAction.ClearSentenceSelection)
                    }
                }
                else -> vm.dispatch(action)
            }
        }
    }
    YueduAppScreen(state, actions, readerSession = vm.readerSession)
}

private enum class NavigationDirection { FORWARD, BACK }

private val topLevelScreens = setOf(Screen.LIBRARY, Screen.NOTES, Screen.SETTINGS)

private fun navigationTransition(from: Screen?, to: Screen?, direction: NavigationDirection): ContentTransform {
    if (direction == NavigationDirection.FORWARD && from in topLevelScreens && to in topLevelScreens) {
        return fadeIn(YueduMotion.emphasizedEnter(YueduMotion.CrossfadeMs)) togetherWith
            fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs))
    }

    val sharedAxis = from == Screen.DETAIL || to == Screen.DETAIL ||
        from == Screen.READING || to == Screen.READING
    val enterDuration = if (sharedAxis) YueduMotion.SharedAxisEnterMs else YueduMotion.ScreenEnterMs
    val exitDuration = if (sharedAxis) YueduMotion.SharedAxisExitMs else YueduMotion.ScreenExitMs
    val enterOffset = when {
        sharedAxis && direction == NavigationDirection.FORWARD -> 1f / 12f
        sharedAxis -> -1f / 12f
        direction == NavigationDirection.FORWARD -> 1f / 6f
        else -> -1f / 12f
    }
    val exitOffset = when {
        sharedAxis && direction == NavigationDirection.FORWARD -> -1f / 16f
        sharedAxis -> 1f / 16f
        direction == NavigationDirection.FORWARD -> -1f / 12f
        else -> 1f / 6f
    }
    return (
        fadeIn(YueduMotion.emphasizedEnter(enterDuration)) +
            slideInHorizontally(YueduMotion.slideOffsetEnter(enterDuration)) { (it * enterOffset).toInt() }
        ) togetherWith (
        fadeOut(YueduMotion.emphasizedExit(exitDuration)) +
            slideOutHorizontally(YueduMotion.slideOffsetExit(exitDuration)) { (it * exitOffset).toInt() }
        )
}

@OptIn(ExperimentalSharedTransitionApi::class)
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
            state.contentsVisible || state.isOpeningBook ||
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

                val navBackStack = remember(state.backStack, state.screen, state.selectedBookId) {
                    (state.backStack + state.screen).map { scr ->
                        if (scr == Screen.DETAIL) NavRoute.Detail(state.selectedBookId)
                        else NavRoute.Page(scr)
                    }
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Column(Modifier.fillMaxSize()) {
                        SharedTransitionLayout(
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalSharedTransitionScope provides this) {
                                NavDisplay(
                                    backStack = navBackStack,
                                    onBack = { actions.dispatch(ReaderAction.Back) },
                                    modifier = Modifier.fillMaxSize(),
                                    transitionSpec = {
                                        navigationTransition(
                                            (initialState.key as? NavRoute)?.screen,
                                            (targetState.key as? NavRoute)?.screen,
                                            NavigationDirection.FORWARD
                                        )
                                    },
                                    popTransitionSpec = {
                                        navigationTransition(
                                            (initialState.key as? NavRoute)?.screen,
                                            (targetState.key as? NavRoute)?.screen,
                                            NavigationDirection.BACK
                                        )
                                    },
                                    predictivePopTransitionSpec = { _ ->
                                        navigationTransition(
                                            (initialState.key as? NavRoute)?.screen,
                                            (targetState.key as? NavRoute)?.screen,
                                            NavigationDirection.BACK
                                        )
                                    },
                                    entryProvider = entryProvider {
                                        entry<NavRoute.Page> { route ->
                                            ReaderDestination(route.screen, state, actions, isPhone, isWide, readerSession, detailBookId = null)
                                        }
                                        entry<NavRoute.Detail> { route ->
                                            ReaderDestination(Screen.DETAIL, state, actions, isPhone, isWide, readerSession, detailBookId = route.bookId)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    androidx.compose.animation.AnimatedVisibility(
                        visible = showBottomBar,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        enter = fadeIn(YueduMotion.emphasizedEnter(360)) +
                            slideInVertically(YueduMotion.slideOffsetEnter(360)) { it / 2 },
                        exit = fadeOut(YueduMotion.emphasizedExit(300)) +
                            slideOutVertically(YueduMotion.slideOffsetExit(300)) { it / 2 }
                    ) {
                        YueduBottomNavigationBar(state, actions)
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
    readerSession: BookSession?,
    detailBookId: String? = null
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
            BookDetailScreen(state, actions, showBack = true, isWideCard = false, bookId = detailBookId)
        }

        Screen.READING -> ReaderScreen(state, actions, readerSession)
        Screen.NOTES -> NotesScreen(state, actions)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun YueduNavigationRail(state: ReaderUiState, actions: ReaderActions) {
    val c = MaterialTheme.colorScheme
    NavigationRail(
        modifier = Modifier.width(96.dp).fillMaxHeight().windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility),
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


private const val GOOGLE_TRANSLATE_PACKAGE = "com.google.android.apps.translate"

/**
 * Auto-detects an installed translation app supporting ACTION_PROCESS_TEXT,
 * preferring Google Translate when available.
 */
fun findTranslator(context: Context): ComponentName? {
    val intent = Intent(Intent.ACTION_PROCESS_TEXT).setType("text/plain")
    val pm = context.packageManager
    return runCatching {
        pm.queryIntentActivities(intent, 0)
            .filter {
                val label = it.loadLabel(pm).toString()
                val pkg = it.activityInfo.packageName
                "translat" in pkg.lowercase() || "翻译" in label || "translat" in label.lowercase()
            }
            .minByOrNull { if (it.activityInfo.packageName == GOOGLE_TRANSLATE_PACKAGE) 0 else 1 }
            ?.let { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
    }.getOrNull()
}

/**
 * Multi-tier translation launcher:
 * - 0 (自动): tries findTranslator() component via PROCESS_TEXT, then ACTION_TRANSLATE, then web Translate.
 * - 1 (Google 翻译): tries Google Translate directly, then auto-detected translator, then web Translate.
 * - 2 (系统翻译 / 共享): tries ACTION_TRANSLATE -> ACTION_PROCESS_TEXT -> ACTION_SEND chooser.
 */
private fun launchTranslation(
    context: Context,
    quote: String,
    toolIndex: Int,
    chooserTitle: String
): Boolean {
    val pm = context.packageManager

    fun tryStart(intent: Intent): Boolean =
        runCatching {
            if (intent.component != null || intent.resolveActivity(pm) != null) {
                context.startActivity(intent)
                true
            } else false
        }.getOrDefault(false)

    fun tryChooser(intent: Intent): Boolean =
        runCatching {
            if (intent.resolveActivity(pm) != null) {
                context.startActivity(Intent.createChooser(intent, chooserTitle))
                true
            } else false
        }.getOrDefault(false)

    if (toolIndex == 1) {
        val gProcess = Intent(Intent.ACTION_PROCESS_TEXT).apply {
            type = "text/plain"
            `package` = GOOGLE_TRANSLATE_PACKAGE
            putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
            putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
        }
        if (tryStart(gProcess)) return true

        val gSend = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            `package` = GOOGLE_TRANSLATE_PACKAGE
            putExtra(Intent.EXTRA_TEXT, quote)
        }
        if (tryStart(gSend)) return true
    }

    if (toolIndex == 0 || toolIndex == 1) {
        findTranslator(context)?.let { comp ->
            val autoIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
                type = "text/plain"
                component = comp
                putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
                putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
            }
            if (tryStart(autoIntent)) return true
        }
    }

    val translateIntent = Intent(Intent.ACTION_TRANSLATE).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, quote)
    }
    if (tryChooser(translateIntent)) return true

    if (toolIndex != 2) {
        val encoded = Uri.encode(quote.take(2000))
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://translate.google.com/?sl=auto&tl=zh-CN&text=$encoded")
        )
        if (tryStart(webIntent)) return true
    }

    val processIntent = Intent(Intent.ACTION_PROCESS_TEXT).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_PROCESS_TEXT, quote)
        putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
    }
    if (tryChooser(processIntent)) return true

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, quote)
    }
    return tryChooser(sendIntent)
}
```

<a id="appsrcmainjavacomyuedureaderuicomponentscommoncomponentskt"></a>
## 35. `app/src/main/java/com/yuedu/reader/ui/components/CommonComponents.kt`

```kotlin
package com.yuedu.reader.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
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
import com.yuedu.reader.ui.theme.pri
import com.yuedu.reader.ui.theme.variant
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class CoverColor(
    val lightBase: Color,
    val lightRegion: Color,
    val lightText: Color,
    val darkBase: Color,
    val darkRegion: Color,
    val darkText: Color
)

/**
 * Pastel self-drawn cover palettes matching the reference design (light & dark adapted).
 */
private val coverPalettes = listOf(
    // Soft Lavender (夜航笔记)
    CoverColor(
        lightBase = Color(0xFFEEE0FF), lightRegion = Color(0xFFD0B1FA), lightText = Color(0xFF33145C),
        darkBase = Color(0xFF2B2238), darkRegion = Color(0xFF5D4680), darkText = Color(0xFFEDE0FF)
    ),
    // Soft Peach (小城气象)
    CoverColor(
        lightBase = Color(0xFFFFDFD6), lightRegion = Color(0xFFFFB099), lightText = Color(0xFF5E1D0C),
        darkBase = Color(0xFF332320), darkRegion = Color(0xFF8C5342), darkText = Color(0xFFFFE1D8)
    ),
    // Soft Cyan / Mint (林间算术)
    CoverColor(
        lightBase = Color(0xFFC8EFF2), lightRegion = Color(0xFF89CFD6), lightText = Color(0xFF003B40),
        darkBase = Color(0xFF1D2C2E), darkRegion = Color(0xFF3E7075), darkText = Color(0xFFCFF2F5)
    ),
    // Soft Sage Green
    CoverColor(
        lightBase = Color(0xFFCFE9D9), lightRegion = Color(0xFF8FCBAA), lightText = Color(0xFF0A3622),
        darkBase = Color(0xFF202923), darkRegion = Color(0xFF4F7A61), darkText = Color(0xFFE0F2E6)
    ),
    // Soft Sky Blue
    CoverColor(
        lightBase = Color(0xFFD3E3FD), lightRegion = Color(0xFF9BBDF9), lightText = Color(0xFF062E6F),
        darkBase = Color(0xFF202630), darkRegion = Color(0xFF4D6F9B), darkText = Color(0xFFE1ECFA)
    ),
    // Soft Butter Yellow
    CoverColor(
        lightBase = Color(0xFFFCEBB0), lightRegion = Color(0xFFF2CB57), lightText = Color(0xFF3D2E00),
        darkBase = Color(0xFF2C2A20), darkRegion = Color(0xFF84723D), darkText = Color(0xFFF4EBC9)
    )
)

/**
 * Pure SVG geometric paths for self-drawn book covers.
 * Includes circle, rounded rotated square, tilted capsule, dome arch, scallop, and ring.
 */
private val coverShapes by lazy {
    listOf(
        // Full soft circle
        "M50 0A50 50 0 1 1 50 100A50 50 0 1 1 50 0Z",
        // Rotated rounded diamond / squircle
        "M50 4Q58 4 65 11L89 35Q100 46 89 57L65 89Q50 102 35 89L11 57Q0 46 11 35L35 11Q42 4 50 4Z",
        // Tilted capsule / pill
        "M12 57a32 32 0 0 1 0-45a32 32 0 0 1 45 0l31 31a32 32 0 0 1 0 45a32 32 0 0 1-45 0Z",
        // Soft arch / dome
        "M0 100V50a50 50 0 0 1 100 0v50Z",
        // Four-petal rounded clover
        "M90 50A17 17 0 0 1 78.3 78.3A17 17 0 0 1 50 90A17 17 0 0 1 21.7 78.3A17 17 0 0 1 10 50A17 17 0 0 1 21.7 21.7A17 17 0 0 1 50 10A17 17 0 0 1 78.3 21.7A17 17 0 0 1 90 50Z",
        // Soft rounded triangle / wave peak
        "M50 8Q60 8 68 20L92 66Q100 84 82 88L18 88Q0 84 8 66L32 20Q40 8 50 8Z"
    ).map { PathParser().parsePathString(it).toPath() }
}

private fun coverPaletteFor(bookId: String): CoverColor {
    val hash = bookId.hashCode()
    return coverPalettes[hash.mod(coverPalettes.size)]
}

private fun coverShapeIndexFor(bookId: String): Int {
    val hash = bookId.hashCode()
    return Math.floorDiv(hash, coverPalettes.size).mod(coverShapes.size)
}

@Composable
fun rememberCoverBitmap(coverPath: String?, targetPx: Int = 512): Bitmap? {
    var bmp by remember(coverPath) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(coverPath) {
        bmp = coverPath?.let { path ->
            withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(path)
                    if (!file.exists()) return@runCatching null
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(path, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= targetPx && bounds.outHeight / (sample * 2) >= targetPx) {
                        sample *= 2
                    }
                    BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
                }.getOrNull()
            }
        }
    }
    return bmp
}

/**
 * Book cover container:
 * - Library grid uses [useRealCover] = false so every card displays the unified self-drawn SVG cover.
 * - Detail screen uses [useRealCover] = true to display the real EPUB cover (falling back to SVG if absent).
 */
@Composable
fun BookCoverBox(
    bookId: String,
    title: String,
    modifier: Modifier = Modifier,
    coverPath: String? = null,
    useRealCover: Boolean = false,
    fontSize: TextUnit = 16.sp,
    contentPadding: Dp = 14.dp,
    cornerRadius: Dp = 16.dp,
    alpha: Float = 1f
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bmp = if (useRealCover) rememberCoverBitmap(coverPath) else null
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            alpha = alpha,
            modifier = modifier.clip(shape)
        )
    } else {
        val palette = coverPaletteFor(bookId)
        val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
        Surface(
            modifier = modifier,
            shape = shape,
            color = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
        ) {
            Box {
                BookCoverArtwork(bookId = bookId, modifier = Modifier.matchParentSize(), alpha = alpha)
                Text(
                    text = title,
                    modifier = Modifier.padding(contentPadding),
                    color = (if (isDark) palette.darkText else palette.lightText).copy(alpha = alpha),
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.35f,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Pure SVG geometric cover artwork adapted for light & dark themes.
 * Never decodes or renders real cover bitmaps so the detail header background
 * is always an enlarged version of the book's self-drawn SVG cover.
 */
@Composable
fun BookCoverArtwork(
    bookId: String,
    modifier: Modifier = Modifier,
    enlarged: Boolean = false,
    alpha: Float = 1f
) {
    val palette = coverPaletteFor(bookId)
    val shape = coverShapes[coverShapeIndexFor(bookId)]
    val isDark = MaterialTheme.colorScheme.bg.luminance() < 0.5f
    val baseColor = (if (isDark) palette.darkBase else palette.lightBase).copy(alpha = alpha)
    val regionColor = (if (isDark) palette.darkRegion else palette.lightRegion).copy(alpha = alpha)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas
        drawRect(baseColor, size = Size(w, h))
        val side = if (enlarged) {
            maxOf(w, h) * 0.92f
        } else {
            minOf(w * 0.96f, h * 0.78f)
        }
        val tx = if (enlarged) w - side * 0.66f else w - side * 0.74f
        val ty = if (enlarged) h - side * 0.64f else h - side * 0.74f
        withTransform({
            translate(tx, ty)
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

<a id="appsrcmainjavacomyuedureaderuicomponentsoverlayskt"></a>
## 36. `app/src/main/java/com/yuedu/reader/ui/components/Overlays.kt`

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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yuedu.reader.R
import com.yuedu.reader.data.OverlayState
import com.yuedu.reader.data.ReaderOptions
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

/**
 * Material 3 Expressive connected button group (Compose Material 3 1.5.0).
 * Uses [ToggleButton] with [ButtonGroupDefaults] connected shapes and spacing.
 */
@Composable
private fun ConnectedChoiceButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimumItemWidth: Dp? = null,
    equalWidthItems: Boolean = false
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        options.forEachIndexed { index, label ->
            val shapes = when (index) {
                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            val itemModifier = when {
                minimumItemWidth != null -> Modifier.widthIn(min = minimumItemWidth)
                equalWidthItems -> Modifier.weight(1f)
                else -> Modifier
            }.semantics { role = Role.RadioButton }

            ToggleButton(
                checked = selectedIndex == index,
                onCheckedChange = { checked -> if (checked) onSelected(index) },
                shapes = shapes,
                modifier = itemModifier
            ) {
                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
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
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(theme.bg)
                                        .border(if (on) 3.dp else 1.dp, if (on) c.pri else c.out, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (idx == 0) {
                                        Row(Modifier.fillMaxSize()) {
                                            Box(Modifier.weight(1f).fillMaxSize().background(Color(com.yuedu.reader.engine.ReaderPalette.LIGHT.background)))
                                            Box(Modifier.weight(1f).fillMaxSize().background(Color(com.yuedu.reader.engine.ReaderPalette.DARK.background)))
                                        }
                                        Text(
                                            stringResource(R.string.reader_theme_sample),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = c.pri
                                        )
                                    } else {
                                        Text(stringResource(R.string.reader_theme_sample), fontSize = 18.sp, color = theme.fg)
                                    }
                                }
                                Text(stringResource(theme.labelRes), fontSize = 12.sp, color = c.on)
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    val fontOptions = listOf(
                        stringResource(R.string.font_system),
                        stringResource(R.string.font_source_han_serif)
                    ) + uiState.importedFonts
                    val fitWidth = fontOptions.size <= 3
                    ConnectedChoiceButtonGroup(
                        options = fontOptions,
                        selectedIndex = uiState.fontIndex,
                        onSelected = { actions.dispatch(ReaderAction.SetFont(it)) },
                        modifier = if (fitWidth) Modifier.fillMaxWidth() else Modifier.horizontalScroll(rememberScrollState()),
                        minimumItemWidth = if (fitWidth) null else 112.dp,
                        equalWidthItems = fitWidth
                    )
                    Spacer(Modifier.height(16.dp))
                    var draftFontSize by remember(uiState.fontSizeSp) { mutableIntStateOf(uiState.fontSizeSp) }
                    var draftLineHeight by remember(uiState.lineHeightRatio) { mutableFloatStateOf(uiState.lineHeightRatio) }
                    Text(stringResource(R.string.reader_font_size, draftFontSize), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(
                        value = draftFontSize.toFloat(),
                        onValueChange = { draftFontSize = it.toInt() },
                        onValueChangeFinished = { actions.dispatch(ReaderAction.SetFontSize(draftFontSize)) },
                        valueRange = ReaderOptions.FONT_SIZE_MIN_SP.toFloat()..ReaderOptions.FONT_SIZE_MAX_SP.toFloat(),
                        colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri)
                    )
                    Text(stringResource(R.string.reader_line_height, draftLineHeight), fontSize = 14.sp, fontWeight = FontWeight.Medium, color = c.on)
                    Slider(
                        value = draftLineHeight,
                        onValueChange = { draftLineHeight = Math.round(it * 10f) / 10f },
                        onValueChangeFinished = { actions.dispatch(ReaderAction.SetLineHeight(draftLineHeight)) },
                        valueRange = ReaderOptions.LINE_HEIGHT_MIN..ReaderOptions.LINE_HEIGHT_MAX,
                        colors = SliderDefaults.colors(thumbColor = c.pri, activeTrackColor = c.pri)
                    )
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
        is OverlayState.Footnote -> {
            AppModalBottomSheet(onDismiss = { actions.dispatch(ReaderAction.SetOverlay(null)) }) {
                Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp).verticalScroll(rememberScrollState())) {
                    Text(ov.title.ifBlank { stringResource(R.string.footnote_title) }, fontSize = (uiState.fontSizeSp * 0.98f).coerceIn(12f, 32f).sp, fontWeight = FontWeight.Medium, color = c.on, modifier = Modifier.padding(bottom = 12.dp))
                    val noteSize = (uiState.fontSizeSp * 0.82f).coerceIn(10f, 30f)
                    Text(
                        ov.content,
                        fontFamily = ReaderFontSerif,
                        fontSize = noteSize.sp,
                        lineHeight = (uiState.fontSizeSp * 1.28f).coerceIn(16f, 48f).sp,
                        color = c.on
                    )
                }
            }
        }
        is OverlayState.RemoteProgressConfirm -> CenteredDialog(
            title = stringResource(R.string.remote_progress_title),
            okLabel = stringResource(R.string.jump_to_remote),
            cancelLabel = stringResource(R.string.keep_local),
            onOk = { actions.dispatch(ReaderAction.ConfirmRemoteProgressJump(ov.bookId)) },
            onCancel = { actions.dispatch(ReaderAction.DismissRemoteProgressJump(ov.bookId)) }
        ) {
            Text(
                stringResource(R.string.remote_progress_message, ov.bookTitle, ov.remoteProgressPct, ov.localProgressPct),
                fontSize = 14.sp,
                color = c.variant
            )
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

<a id="appsrcmainjavacomyuedureaderuireadingdisplaylistpainterkt"></a>
## 37. `app/src/main/java/com/yuedu/reader/ui/reading/DisplayListPainter.kt`

```kotlin
package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import androidx.compose.ui.geometry.Offset
import com.yuedu.reader.engine.BorderStyle
import com.yuedu.reader.engine.ColorRole
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.EpubLayoutEngine
import com.yuedu.reader.engine.FloatRect
import com.yuedu.reader.engine.InkColor
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.engine.ReaderPreferences
import java.io.File

/**
 * Pure Android Canvas painter for immutable [PageFragmentResult] display lists.
 *
 * - Resolves all colors dynamically against [ReaderPalette] at draw time so switching
 *   themes only repaints without re-paginating or invalidating layout caches.
 * - Shares [EpubLayoutEngine.applyTextTransformForLayout] and a single 0.72x sup/sub
 *   scale with layout measurement (eliminates double 0.72×0.72 shrinking).
 */
internal class DisplayListPainter {
    private val paintCache = object : LinkedHashMap<Int, TextPaint>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, TextPaint>?): Boolean = size > 64
    }

    private val shapePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val handlePath = Path()
    private val tempRect = RectF()
    private val tableScrollOffsets = HashMap<String, Float>()

    fun scrollTableAt(fragment: PageFragmentResult, x: Float, y: Float, deltaX: Float): Boolean {
        val table = fragment.items.filterIsInstance<DrawItem.ScrollTable>()
            .lastOrNull { it.rect.contains(x, y) && it.contentWidth > it.rect.width + 1f }
            ?: return false
        val maxOffset = (table.contentWidth - table.rect.width).coerceAtLeast(0f)
        val old = tableScrollOffsets[table.tableBlockId] ?: 0f
        val next = (old - deltaX).coerceIn(0f, maxOffset)
        if (kotlin.math.abs(next - old) < 0.5f) return false
        tableScrollOffsets[table.tableBlockId] = next
        return true
    }


    fun drawSelectionHighlights(
        canvas: android.graphics.Canvas,
        rects: List<FloatRect>,
        palette: ReaderPalette
    ) {
        if (rects.isEmpty()) return
        shapePaint.color = palette.colorFor(ColorRole.SELECTION)
        shapePaint.style = Paint.Style.FILL
        for (r in rects) {
            tempRect.set(r.left, r.top + 1f, r.right, r.bottom - 1f)
            canvas.drawRoundRect(tempRect, 4f, 4f, shapePaint)
        }
    }

    fun drawSelectionHandles(
        canvas: android.graphics.Canvas,
        startHandle: Offset?,
        endHandle: Offset?,
        density: Float,
        palette: ReaderPalette
    ) {
        val color = palette.colorFor(ColorRole.HANDLE)
        val radius = 7.5f * density
        val strokeW = 2f * density
        shapePaint.color = color
        shapePaint.style = Paint.Style.FILL

        startHandle?.let { p ->
            shapePaint.strokeWidth = strokeW
            canvas.drawLine(p.x, p.y - 22f * density, p.x, p.y, shapePaint)
            handlePath.reset()
            handlePath.addCircle(p.x, p.y + radius, radius, Path.Direction.CW)
            handlePath.moveTo(p.x, p.y)
            handlePath.lineTo(p.x, p.y + radius * 0.1f)
            handlePath.lineTo(p.x, p.y + radius)
            handlePath.close()
            canvas.drawPath(handlePath, shapePaint)
        }
        endHandle?.let { p ->
            shapePaint.strokeWidth = strokeW
            canvas.drawLine(p.x, p.y - 22f * density, p.x, p.y, shapePaint)
            handlePath.reset()
            handlePath.addCircle(p.x, p.y + radius, radius, Path.Direction.CW)
            handlePath.moveTo(p.x, p.y)
            handlePath.lineTo(p.x, p.y + radius * 0.1f)
            handlePath.lineTo(p.x, p.y + radius)
            handlePath.close()
            canvas.drawPath(handlePath, shapePaint)
        }
    }

    private fun resolveBaseTypeface(monospace: Boolean, fontKey: String, fontFilePath: String?): Typeface =
        com.yuedu.reader.engine.TypefaceFactory.resolve(monospace, fontKey, fontFilePath)

    private fun paintFor(
        fontKey: String,
        fontFilePath: String?,
        fontSizePx: Float,
        bold: Boolean,
        italic: Boolean,
        monospace: Boolean,
        colorInt: Int,
        underline: Boolean,
        strikethrough: Boolean,
        letterSpacingPx: Float = 0f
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
        paint.letterSpacing = if (fontSizePx > 0f && letterSpacingPx != 0f) {
            (letterSpacingPx / fontSizePx).coerceIn(-0.1f, 0.5f)
        } else 0f
        return paint
    }

    private fun applyAlpha(colorInt: Int, alpha: Float): Int {
        if (alpha >= 0.999f) return colorInt
        val origA = (colorInt ushr 24) and 0xFF
        val nextA = (origA * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return (nextA shl 24) or (colorInt and 0x00FFFFFF)
    }

    fun drawFragment(
        canvas: android.graphics.Canvas,
        fragment: PageFragmentResult,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?,
        palette: ReaderPalette
    ) {
        for (item in fragment.items) {
            when (item) {
                is DrawItem.Background -> {
                    val color = palette.resolve(item.ink, isForeground = false)
                    if (((color ushr 24) and 0xFF) == 0) continue
                    shapePaint.color = color
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    if (item.cornerRadiusPx > 0f) {
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                    } else {
                        canvas.drawRect(tempRect, shapePaint)
                    }
                }
                is DrawItem.Border -> {
                    if (item.borderStyle == BorderStyle.NONE) continue
                    shapePaint.color = palette.resolve(item.ink, isForeground = true)
                    val sw = item.strokeWidthPx.coerceAtLeast(1f)
                    if (item.cornerRadiusPx > 0f) {
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = sw
                        shapePaint.pathEffect = when (item.borderStyle) {
                            BorderStyle.DASHED -> DashPathEffect(floatArrayOf(sw * 4f, sw * 2.5f), 0f)
                            BorderStyle.DOTTED -> DashPathEffect(floatArrayOf(sw * 1.2f, sw * 2f), 0f)
                            else -> null
                        }
                        tempRect.set(
                            item.rect.left + sw / 2f,
                            item.rect.top + sw / 2f,
                            item.rect.right - sw / 2f,
                            item.rect.bottom - sw / 2f
                        )
                        canvas.drawRoundRect(tempRect, item.cornerRadiusPx, item.cornerRadiusPx, shapePaint)
                        shapePaint.pathEffect = null
                        shapePaint.style = Paint.Style.FILL
                    } else if (item.borderStyle == BorderStyle.DASHED || item.borderStyle == BorderStyle.DOTTED) {
                        val isHorizontal = item.rect.width >= item.rect.height
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = sw
                        shapePaint.pathEffect = if (item.borderStyle == BorderStyle.DASHED) {
                            DashPathEffect(floatArrayOf(sw * 4f, sw * 2.5f), 0f)
                        } else {
                            DashPathEffect(floatArrayOf(sw * 1.2f, sw * 2f), 0f)
                        }
                        if (isHorizontal) {
                            val cy = (item.rect.top + item.rect.bottom) / 2f
                            canvas.drawLine(item.rect.left, cy, item.rect.right, cy, shapePaint)
                        } else {
                            val cx = (item.rect.left + item.rect.right) / 2f
                            canvas.drawLine(cx, item.rect.top, cx, item.rect.bottom, shapePaint)
                        }
                        shapePaint.pathEffect = null
                        shapePaint.style = Paint.Style.FILL
                    } else if (item.borderStyle == BorderStyle.DOUBLE) {
                        shapePaint.style = Paint.Style.FILL
                        val lineW = (sw * 0.35f).coerceAtLeast(1f)
                        val isHorizontal = item.rect.width >= item.rect.height
                        if (isHorizontal) {
                            canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.top + lineW, shapePaint)
                            canvas.drawRect(item.rect.left, item.rect.bottom - lineW, item.rect.right, item.rect.bottom, shapePaint)
                        } else {
                            canvas.drawRect(item.rect.left, item.rect.top, item.rect.left + lineW, item.rect.bottom, shapePaint)
                            canvas.drawRect(item.rect.right - lineW, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                        }
                    } else {
                        shapePaint.style = Paint.Style.FILL
                        canvas.drawRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom, shapePaint)
                    }
                }
                is DrawItem.Decoration -> {
                    shapePaint.color = palette.resolve(item.ink, isForeground = true)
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
                    } else if (item.rect.width > 12f && item.rect.height > 12f) {
                        val phColor = palette.colorFor(ColorRole.PLACEHOLDER)
                        tempRect.set(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                        shapePaint.color = applyAlpha(phColor, 0.12f)
                        shapePaint.style = Paint.Style.FILL
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.color = applyAlpha(phColor, 0.40f)
                        shapePaint.style = Paint.Style.STROKE
                        shapePaint.strokeWidth = 1.5f
                        canvas.drawRoundRect(tempRect, 8f, 8f, shapePaint)
                        shapePaint.style = Paint.Style.FILL
                        val label = item.alt.ifBlank { "图片" }
                        val phPaint = paintFor(
                            fontKey, fontFilePath,
                            fontSizePx = (item.rect.height * 0.16f).coerceIn(14f, 32f),
                            bold = false, italic = false, monospace = false,
                            colorInt = phColor,
                            underline = false, strikethrough = false
                        )
                        val maxTextW = (item.rect.width - 24f).coerceAtLeast(16f)
                        val measured = phPaint.measureText(label)
                        val drawLabel = if (measured > maxTextW && label.length > 4) {
                            val ratio = (maxTextW / measured).coerceIn(0.1f, 1f)
                            val count = (label.length * ratio).toInt().coerceAtLeast(1)
                            label.take(count) + "…"
                        } else label
                        val textW = phPaint.measureText(drawLabel)
                        val tx = item.rect.left + (item.rect.width - textW) / 2f
                        val fm = phPaint.fontMetrics
                        val ty = item.rect.top + (item.rect.height - (fm.ascent + fm.descent)) / 2f
                        canvas.drawText(drawLabel, tx, ty, phPaint)
                    }
                }
                is DrawItem.ScrollTable -> {
                    canvas.save()
                    canvas.clipRect(item.rect.left, item.rect.top, item.rect.right, item.rect.bottom)
                    canvas.translate(item.rect.left, item.rect.top)
                    val horizontalOffset = (tableScrollOffsets[item.tableBlockId] ?: 0f)
                        .coerceIn(0f, (item.contentWidth - item.rect.width).coerceAtLeast(0f))
                    canvas.translate(-horizontalOffset, 0f)
                    drawFragment(
                        canvas = canvas,
                        fragment = PageFragmentResult(item.items, 0, 0, item.rect.height, null),
                        images = images,
                        fontKey = fontKey,
                        fontFilePath = fontFilePath,
                        palette = palette
                    )
                    canvas.restore()
                }
                is DrawItem.TextItem -> {
                    val saveCount = canvas.save()
                    canvas.clipRect(item.rect.left, 0f, item.rect.right, canvas.height.toFloat())
                    drawTextItem(canvas, item, images, fontKey, fontFilePath, palette)
                    canvas.restoreToCount(saveCount)
                }
            }
        }
    }

    private data class ResolvedCharStyle(
        val bold: Boolean,
        val italic: Boolean,
        val mono: Boolean,
        val underline: Boolean,
        val strikethrough: Boolean,
        val isSup: Boolean,
        val isSub: Boolean,
        val colorInt: Int,
        val fontScale: Float = 1f,
        val backgroundArgb: Long? = null,
        val letterSpacingEm: Float = 0f,
        val smallCaps: Boolean = false,
        val textTransform: String? = null,
        val isLink: Boolean = false
    )

    private fun resolveStyleAt(
        item: DrawItem.TextItem,
        index: Int,
        baseTextColor: Int,
        palette: ReaderPalette
    ): ResolvedCharStyle {
        val active = item.spans
        var bold = item.bold
        var italic = item.italic
        var mono = item.monospace
        var isLink = false
        var underline = item.underline
        var strikethrough = item.strikethrough
        var isSup = false
        var isSub = false
        var overrideColor: Long? = null
        var bgArgb: Long? = null
        var fontScale = 1f
        var letterSpacingEm = 0f
        var smallCaps = item.smallCaps
        var textTransform = item.textTransform
        for (s in active) {
            if (index in s.start until s.end) {
                if (s.bold) bold = true
                if (s.italic) italic = true
                if (s.monospace) mono = true
                if (!s.href.isNullOrBlank()) isLink = true
                if (s.underline) underline = true
                if (s.strikethrough) strikethrough = true
                if (s.superscript) isSup = true
                if (s.subscript) isSub = true
                if (s.colorArgb != null) overrideColor = s.colorArgb
                if (s.backgroundArgb != null) bgArgb = s.backgroundArgb
                if (s.superscript || s.subscript) {
                    // Single 0.72 scale matching EpubLayoutEngine.runStyleAt (fixes 0.72 * 0.72 bug)
                    fontScale = minOf(fontScale, 0.72f)
                } else if (s.fontScale != 1f && s.fontScale > 0f) {
                    fontScale = s.fontScale
                }
                if (s.letterSpacingEm != 0f) letterSpacingEm = s.letterSpacingEm
                if (s.smallCaps) smallCaps = true
                if (s.textTransform != null) textTransform = s.textTransform
            }
        }
        val colorInt = when {
            overrideColor != null -> palette.resolve(InkColor.Book(overrideColor, on = bgArgb), isForeground = true)
            else -> baseTextColor
        }
        return ResolvedCharStyle(
            bold = bold,
            italic = italic,
            mono = mono,
            underline = underline && !isLink,
            strikethrough = strikethrough,
            isSup = isSup,
            isSub = isSub,
            colorInt = applyAlpha(colorInt, item.alpha),
            fontScale = fontScale.coerceIn(0.5f, 2.5f),
            backgroundArgb = bgArgb,
            letterSpacingEm = letterSpacingEm,
            smallCaps = smallCaps,
            textTransform = textTransform,
            isLink = isLink
        )
    }

    private fun drawTextItem(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        images: Map<String, Bitmap>,
        fontKey: String,
        fontFilePath: String?,
        palette: ReaderPalette
    ) {
        val text = item.text
        if (text.isEmpty()) return
        val hasSpans = item.spans.isNotEmpty()
        val hasPositions = item.charPositions.size >= text.length
        val baseTextColor = applyAlpha(palette.resolve(item.ink, isForeground = true), item.alpha)

        if (!hasSpans && !item.isJustified) {
            val effectiveSize = if (item.smallCaps) item.fontSizePx * 0.88f else item.fontSizePx
            val displayText = EpubLayoutEngine.applyTextTransformForLayout(text, item.textTransform, item.smallCaps)
            val paint = paintFor(
                fontKey, fontFilePath, effectiveSize, item.bold, item.italic,
                item.monospace, baseTextColor, item.underline, item.strikethrough,
                letterSpacingPx = item.letterSpacingPx
            )
            canvas.drawText(displayText, item.x, item.baseline, paint)
            return
        }

        if (!item.isJustified) {
            var runStart = 0
            while (runStart < text.length) {
                val style = resolveStyleAt(item, runStart, baseTextColor, palette)
                var runEnd = runStart + Character.charCount(text.codePointAt(runStart))
                while (runEnd < text.length) {
                    val nextStyle = resolveStyleAt(item, runEnd, baseTextColor, palette)
                    if (nextStyle != style) break
                    runEnd += Character.charCount(text.codePointAt(runEnd))
                }
                val sizePx = item.fontSizePx * style.fontScale
                val baseline = when {
                    style.isSup -> item.baseline - item.fontSizePx * 0.34f
                    style.isSub -> item.baseline + item.fontSizePx * 0.16f
                    else -> item.baseline
                }
                val x = if (hasPositions) item.charPositions[runStart] else item.x
                val effectiveSize = if (style.smallCaps) sizePx * 0.88f else sizePx
                val lsPx = if (style.letterSpacingEm != 0f) style.letterSpacingEm * effectiveSize else item.letterSpacingPx
                val paint = paintFor(
                    fontKey, fontFilePath, effectiveSize, style.bold, style.italic,
                    style.mono, style.colorInt, style.underline, style.strikethrough,
                    letterSpacingPx = lsPx
                )
                style.backgroundArgb?.let { bg ->
                    val resolvedBg = palette.resolve(InkColor.Book(bg), isForeground = false)
                    if (((resolvedBg ushr 24) and 0xFF) != 0) {
                        val runWidth = if (hasPositions && runEnd < text.length) {
                            (item.charPositions[runEnd] - x).coerceAtLeast(paint.measureText(text, runStart, runEnd))
                        } else {
                            paint.measureText(text, runStart, runEnd)
                        }
                        shapePaint.color = resolvedBg
                        shapePaint.style = Paint.Style.FILL
                        val top = baseline - sizePx * 0.92f
                        val bottom = baseline + sizePx * 0.24f
                        tempRect.set(x, top, x + runWidth, bottom)
                        canvas.drawRoundRect(tempRect, 4f, 4f, shapePaint)
                    }
                }
                val runText = text.substring(runStart, runEnd)
                if (runText.contains('\uFFFC')) {
                    var ci = runStart
                    while (ci < runEnd) {
                        val cp = text.codePointAt(ci)
                        val cc = Character.charCount(cp)
                        val cx = if (hasPositions && ci in item.charPositions.indices) item.charPositions[ci] else x
                        if (cp == 0xFFFC) {
                            val imgSpan = item.spans.firstOrNull { ci in it.start until it.end && it.inlineImagePath != null }
                            val bmp = imgSpan?.inlineImagePath?.let { images[it] }
                            if (bmp != null) {
                                drawInlineBitmap(canvas, bmp, imgSpan, cx, baseline, sizePx, baseTextColor, palette.isDark)
                            }
                        } else {
                            canvas.drawText(text, ci, ci + cc, cx, baseline, paint)
                        }
                        ci += cc
                    }
                } else {
                    val transformed = EpubLayoutEngine.applyTextTransformForLayout(runText, style.textTransform, style.smallCaps)
                    canvas.drawText(transformed, x, baseline, paint)
                }
                runStart = runEnd
            }
            drawRubyAndEmphasis(canvas, item, fontKey, fontFilePath, baseTextColor)
            return
        }

        // P1 perf: fast single drawText path for justified lines with no inline spans & uniform spacing.
        // Android's letter spacing can advance CJK glyphs differently than layout's measured origins.
        if (!hasSpans && hasPositions && text.length >= 2 && !text.contains('\uFFFC') &&
            text.all { it.code < 0x2E80 }
        ) {
            val step0 = item.charPositions[1] - item.charPositions[0]
            var uniform = step0 > 0f
            for (k in 2 until text.length) {
                if (kotlin.math.abs((item.charPositions[k] - item.charPositions[k - 1]) - step0) > 0.75f) {
                    uniform = false
                    break
                }
            }
            if (uniform) {
                val naturalW = paintFor(
                    fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                    item.monospace, baseTextColor, item.underline, item.strikethrough,
                    letterSpacingPx = item.letterSpacingPx
                ).measureText(text)
                val targetW = (item.charPositions.last() - item.charPositions.first()) + (naturalW / text.length)
                val extraPerChar = ((targetW - naturalW) / text.length).coerceAtLeast(0f)
                val fastPaint = paintFor(
                    fontKey, fontFilePath, item.fontSizePx, item.bold, item.italic,
                    item.monospace, baseTextColor, item.underline, item.strikethrough,
                    letterSpacingPx = item.letterSpacingPx + extraPerChar
                )
                val displayText = EpubLayoutEngine.applyTextTransformForLayout(text, item.textTransform, item.smallCaps)
                canvas.drawText(displayText, item.x - extraPerChar * 0.5f, item.baseline, fastPaint)
                return
            }
        }

        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val end = (i + charCount).coerceAtMost(text.length)

            val style = if (hasSpans) resolveStyleAt(item, i, baseTextColor, palette)
            else ResolvedCharStyle(item.bold, item.italic, item.monospace, item.underline, item.strikethrough, false, false, baseTextColor)

            val sizePx = item.fontSizePx * style.fontScale
            val baseline = when {
                style.isSup -> item.baseline - item.fontSizePx * 0.34f
                style.isSub -> item.baseline + item.fontSizePx * 0.16f
                else -> item.baseline
            }
            val x = if (hasPositions) item.charPositions[i] else item.x
            val effectiveSize = if (style.smallCaps) sizePx * 0.88f else sizePx
            val lsPx = if (style.letterSpacingEm != 0f) style.letterSpacingEm * effectiveSize else item.letterSpacingPx
            val paint = paintFor(
                fontKey, fontFilePath, effectiveSize, style.bold, style.italic,
                style.mono, style.colorInt, style.underline, style.strikethrough,
                letterSpacingPx = lsPx
            )
            style.backgroundArgb?.let { bg ->
                val resolvedBg = palette.resolve(InkColor.Book(bg), isForeground = false)
                if (((resolvedBg ushr 24) and 0xFF) != 0) {
                    val glyphW = paint.measureText(text, i, end)
                    shapePaint.color = resolvedBg
                    shapePaint.style = Paint.Style.FILL
                    tempRect.set(x, baseline - sizePx * 0.92f, x + glyphW, baseline + sizePx * 0.24f)
                    canvas.drawRect(tempRect, shapePaint)
                }
            }
            if (cp == 0xFFFC) {
                val imgSpan = item.spans.firstOrNull { i in it.start until it.end && it.inlineImagePath != null }
                val bmp = imgSpan?.inlineImagePath?.let { images[it] }
                if (bmp != null) {
                    drawInlineBitmap(canvas, bmp, imgSpan, x, baseline, sizePx, baseTextColor, palette.isDark)
                }
            } else {
                val glyph = EpubLayoutEngine.applyTextTransformForLayout(text.substring(i, end), style.textTransform, style.smallCaps)
                canvas.drawText(glyph, x, baseline, paint)
            }
            i = end
        }
        drawRubyAndEmphasis(canvas, item, fontKey, fontFilePath, baseTextColor)
    }

    private fun drawInlineBitmap(
        canvas: android.graphics.Canvas,
        bmp: Bitmap,
        imgSpan: com.yuedu.reader.engine.InlineSpan,
        x: Float,
        baseline: Float,
        sizePx: Float,
        tintColor: Int,
        isDark: Boolean
    ) {
        val drawH = (imgSpan.imageHeightEm ?: 1.0f) * sizePx
        val aspect = imgSpan.inlineImageAspect?.takeIf { it > 0f }
            ?: (bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
        val drawW = imgSpan.imageWidthEm?.let { it * sizePx } ?: (drawH * aspect.coerceIn(0.25f, 4f))
        val top = when (imgSpan.verticalAlign) {
            "middle" -> baseline - sizePx * 0.35f - drawH / 2f
            "super" -> baseline - sizePx * 0.34f - drawH * 0.85f
            "sub" -> baseline + sizePx * 0.16f - drawH * 0.85f
            else -> baseline - drawH * 0.88f
        }
        tempRect.set(x, top, x + drawW, top + drawH)
        if (isDark && bmp.width <= 128 && bmp.height <= 128 && bmp.hasAlpha()) {
            val prevFilter = shapePaint.colorFilter
            shapePaint.colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN)
            canvas.drawBitmap(bmp, null, tempRect, shapePaint)
            shapePaint.colorFilter = prevFilter
        } else {
            canvas.drawBitmap(bmp, null, tempRect, null)
        }
    }

    private fun drawRubyAndEmphasis(
        canvas: android.graphics.Canvas,
        item: DrawItem.TextItem,
        fontKey: String,
        fontFilePath: String?,
        baseTextColor: Int
    ) {
        val text = item.text
        if (item.spans.isEmpty() || item.charPositions.size < text.length) return
        for (sp in item.spans) {
            val s = sp.start.coerceIn(0, text.length - 1)
            val e = sp.end.coerceIn(s + 1, text.length)
            if (!sp.rubyText.isNullOrBlank()) {
                val x0 = item.charPositions[s]
                val x1 = if (e < item.charPositions.size) item.charPositions[e] else item.rect.right
                val rubySize = (item.fontSizePx * 0.5f).coerceAtLeast(8f)
                val rubyPaint = paintFor(
                    fontKey, fontFilePath, rubySize,
                    bold = false, italic = false, monospace = false,
                    colorInt = baseTextColor, underline = false, strikethrough = false
                )
                val rw = rubyPaint.measureText(sp.rubyText)
                val rx = x0 + ((x1 - x0) - rw) / 2f
                val ry = item.baseline - item.fontSizePx * 0.92f
                canvas.drawText(sp.rubyText, rx, ry, rubyPaint)
            }
            if (sp.emphasisDot) {
                shapePaint.color = baseTextColor
                shapePaint.style = Paint.Style.FILL
                val dotRadius = (item.fontSizePx * 0.085f).coerceAtLeast(1.8f)
                var ci = s
                while (ci < e) {
                    val cp = text.codePointAt(ci)
                    val cc = Character.charCount(cp)
                    if (!Character.isWhitespace(cp)) {
                        val cx0 = item.charPositions[ci]
                        val cx1 = if (ci + cc < item.charPositions.size) item.charPositions[ci + cc] else (cx0 + item.fontSizePx)
                        canvas.drawCircle((cx0 + cx1) / 2f, item.baseline + item.fontSizePx * 0.24f, dotRadius, shapePaint)
                    }
                    ci += cc
                }
            }
        }
    }
}
```

<a id="appsrcmainjavacomyuedureaderuireadinghorizontalpagerbookviewkt"></a>
## 38. `app/src/main/java/com/yuedu/reader/ui/reading/HorizontalPagerBookView.kt`

```kotlin
package com.yuedu.reader.ui.reading

import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Official Compose [HorizontalPager] host for horizontal page-turning reading mode.
 * Pre-composes 1 page before and after the current page for smooth, low-jank swiping.
 */
@Composable
fun HorizontalPagerBookView(
    pageCount: Int,
    currentPage: Int,
    onPageSettled: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pageContent: @Composable (pageIndex: Int) -> Unit
) {
    if (pageCount <= 0) return
    val safeInitial = currentPage.coerceIn(0, pageCount - 1)
    val pagerState = rememberPagerState(initialPage = safeInitial) { pageCount }

    LaunchedEffect(currentPage, pageCount) {
        val target = currentPage.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.scrollToPage(target)
        }
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }
            .distinctUntilChanged()
            .collect { settled -> onPageSettled(settled) }
    }

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = modifier
    ) { page ->
        pageContent(page)
    }
}
```

<a id="appsrcmainjavacomyuedureaderuireadingpagerendererkt"></a>
## 39. `app/src/main/java/com/yuedu/reader/ui/reading/PageRenderer.kt`

```kotlin
package com.yuedu.reader.ui.reading

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Picture
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.yuedu.reader.engine.BookSession
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.PageKey
import com.yuedu.reader.engine.ReaderPalette
import com.yuedu.reader.engine.ReaderPreferences
import com.yuedu.reader.engine.TextSelection
import kotlin.math.hypot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.withContext

private data class PagerSlot(
    val pageKey: PageKey,
    val pages: List<PageFragmentResult>,
    val isCurrent: Boolean,
    val isPrev: Boolean,
    val isNext: Boolean
)

/**
 * Dedicated UI renderer for immutable [PageFragmentResult] display lists.
 *
 * Key architecture guarantees:
 * - Horizontal paging uses [HorizontalPager] keyed by stable [PageKey] so drag offset stays
 *   inside the layout/draw phase without manual `snapTo(0f)` flicker.
 * - `Picture` page cache is keyed by `(PageKey, themeId, width, height, imgVersion)` — never by
 *   content-length string without chapter index.
 * - Vertical scroll renders ~1-screen-high slices inside [LazyColumn] and reports
 *   `(sliceIndex, offsetPx)` only on scroll stop or throttled at >=250ms.
 * - All colors resolve dynamically via [ReaderPalette]; changing theme clears only the
 *   `Picture` cache without re-paginating or clearing layout caches.
 */
@Composable
fun ReaderPageView(
    session: BookSession,
    palette: ReaderPalette = ReaderPalette.LIGHT,
    controlsVisible: Boolean = false,
    modifier: Modifier = Modifier,
    onSelectionAnchorChanged: (SelectionAnchor?) -> Unit = {},
    onFootnoteTap: (href: String, chapterIndex: Int, label: String) -> Unit = { _, _, _ -> },
    onCenterTap: () -> Unit
) {
    val renderState by session.renderState.collectAsState()
    val prefs by session.preferences.collectAsState()
    val selection by session.selection.collectAsState()
    val density = LocalDensity.current
    val painter = remember { DisplayListPainter() }
    var tableScrollRevision by remember { mutableIntStateOf(0) }
    val bitmapCache = remember(session.bookId) {
        val maxBytes = (24 * 1024 * 1024)
        object : LruCache<String, Bitmap>(maxBytes) {
            override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount.coerceAtLeast(1)
        }
    }
    val pictureCache = remember(session.bookId) { LinkedHashMap<String, Picture>(12, 0.75f, true) }
    val latestControlsVisible by rememberUpdatedState(controlsVisible)
    val latestOnCenterTap by rememberUpdatedState(onCenterTap)
    val latestOnFootnoteTap by rememberUpdatedState(onFootnoteTap)
    val latestSelection by rememberUpdatedState(selection)
    val latestAnchorCallback by rememberUpdatedState(onSelectionAnchorChanged)
    val latestPalette by rememberUpdatedState(palette)

    LaunchedEffect(selection) {
        if (selection == null) {
            latestAnchorCallback(null)
        }
    }

    suspend fun loadBitmap(entryPath: String, targetW: Int, targetH: Int): Bitmap? {
        bitmapCache.get(entryPath)?.let { return it }
        return withContext(Dispatchers.IO) {
            val bytes = session.readImageBytes(entryPath) ?: return@withContext null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            val reqW = targetW.coerceAtLeast(128)
            val reqH = targetH.coerceAtLeast(128)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= reqW && bounds.outHeight / (sample * 2) >= reqH) {
                sample *= 2
            }
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )?.also { bmp ->
                bitmapCache.put(entryPath, bmp)
            }
        }
    }

    fun collectImageRequests(fragment: PageFragmentResult): List<Triple<String, Int, Int>> {
        val reqs = mutableListOf<Triple<String, Int, Int>>()
        for (item in fragment.items) {
            when (item) {
                is DrawItem.ImageItem -> {
                    reqs += Triple(item.entryPath, item.rect.width.toInt(), item.rect.height.toInt())
                }
                is DrawItem.TextItem -> {
                    for (span in item.spans) {
                        val path = span.inlineImagePath ?: continue
                        val h = item.fontSizePx.toInt().coerceAtLeast(24)
                        val w = (h * (span.inlineImageAspect?.coerceIn(0.25f, 4f) ?: 1f)).toInt().coerceAtLeast(24)
                        reqs += Triple(path, w, h)
                    }
                }
                else -> Unit
            }
        }
        return reqs
    }

    // Theme changes only clear recorded Pictures; pagination/layoutRevision stays intact!
    LaunchedEffect(renderState.layoutRevision, prefs.fontKey, palette.id) {
        pictureCache.clear()
    }

    BoxWithConstraints(modifier = modifier.clipToBounds()) {
        val fullWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
        val fullHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val isDual = !prefs.isVerticalScroll && maxWidth >= 720.dp
        val hMarginDp = if (isDual) 36f else prefs.horizontalMarginDp
        val hMarginPx = hMarginDp * density.density
        val topMarginPx = prefs.topMarginDp * density.density
        val columnWidthDp = if (isDual) (maxWidth / 2f) else maxWidth
        val outerColumnWidthDp = columnWidthDp.value.coerceAtMost(640f)
        val innerContentWidthPx = ((outerColumnWidthDp - hMarginDp * 2f) * density.density)
            .coerceAtLeast(160f * density.density)
        val innerContentHeightPx = ((maxHeight.value - prefs.topMarginDp - prefs.bottomMarginDp) * density.density)
            .coerceAtLeast(220f * density.density)

        LaunchedEffect(innerContentWidthPx, innerContentHeightPx, density.density, isDual) {
            session.updateViewport(innerContentWidthPx, innerContentHeightPx, density.density, isDual)
        }

        if (renderState.isVerticalScroll) {
            val listState = rememberLazyListState()
            val chunkTopInViewport = remember { mutableStateMapOf<String, Float>() }
            val chunkLeftInViewport = remember { mutableStateMapOf<String, Float>() }

            val pendingCmd = renderState.scrollCommand
            LaunchedEffect(pendingCmd?.seq, renderState.scrollChunks, renderState.layoutRevision) {
                val cmd = pendingCmd ?: return@LaunchedEffect
                val targetIndex = renderState.scrollChunks.indexOfFirst {
                    it.chapterIndex == cmd.chapterIndex && it.sliceIndex == cmd.targetSliceIndex
                }.takeIf { it >= 0 }
                    ?: renderState.scrollChunks.indexOfFirst { it.chapterIndex == cmd.chapterIndex }
                if (targetIndex < 0) return@LaunchedEffect
                val chunk = renderState.scrollChunks[targetIndex]
                if (chunk.fragment.items.isNotEmpty() || cmd.targetCharOffsetCp == 0) {
                    val contentOffsetPx = if (cmd.targetCharOffsetCp > 0) {
                        chunk.fragment.findYForCharOffset(cmd.targetCharOffsetCp)
                    } else 0
                    val chapterGapPx = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) {
                        with(density) { 24.dp.roundToPx() }
                    } else 0
                    listState.scrollToItem(
                        targetIndex,
                        if (cmd.targetCharOffsetCp > 0) contentOffsetPx + chapterGapPx else 0
                    )
                    session.consumeScrollCommand(cmd.seq)
                }
            }

            // Record only (sliceIndex, offsetPx); report to session on scroll stop or throttled >=250ms
            LaunchedEffect(listState, renderState.scrollChunks) {
                if (renderState.scrollChunks.isEmpty()) return@LaunchedEffect
                var lastEmitMs = 0L
                snapshotFlow {
                    Triple(
                        listState.isScrollInProgress,
                        listState.firstVisibleItemIndex,
                        listState.firstVisibleItemScrollOffset
                    )
                }
                    .distinctUntilChanged()
                    .collect { (isScrolling, idx, offsetPx) ->
                        val now = System.currentTimeMillis()
                        if (!isScrolling || (now - lastEmitMs >= 250L)) {
                            val chunk = renderState.scrollChunks.getOrNull(idx) ?: return@collect
                            lastEmitMs = now
                            val chapterGapPx = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) {
                                with(density) { 24.dp.roundToPx() }
                            } else 0
                            session.onVisibleSlice(
                                chunk.chapterIndex,
                                chunk.sliceIndex,
                                (offsetPx - chapterGapPx).coerceAtLeast(0)
                            )
                        }
                    }
            }

            // Recompute selection anchor when selection or slices update
            LaunchedEffect(selection, renderState.scrollChunks, chunkTopInViewport.size) {
                val sel = selection ?: run {
                    latestAnchorCallback(null)
                    return@LaunchedEffect
                }
                val chunk = renderState.scrollChunks.firstOrNull {
                    it.chapterIndex == sel.chapterIndex &&
                        sel.startOffsetCp < it.fragment.endCharOffset &&
                        sel.endOffsetCp >= it.fragment.startCharOffset
                } ?: return@LaunchedEffect
                val geom = computePageSelectionGeometry(chunk.fragment, sel)
                if (geom.rects.isNotEmpty()) {
                    val offsetX = chunkLeftInViewport[chunk.key] ?: ((fullWidthPx - innerContentWidthPx) / 2f)
                    val offsetY = (chunkTopInViewport[chunk.key] ?: 0f) + topMarginPx
                    val left = geom.rects.minOf { it.left } + offsetX
                    val right = geom.rects.maxOf { it.right } + offsetX
                    val top = geom.rects.minOf { it.top } + offsetY
                    val bottom = geom.rects.maxOf { it.bottom } + offsetY
                    latestAnchorCallback(SelectionAnchor(left, top, right, bottom, fullWidthPx, fullHeightPx))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                if (latestSelection != null) session.clearSelection()
                                else latestOnCenterTap()
                            }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    state = listState,
                    userScrollEnabled = isReaderUserScrollEnabled(
                        hasSelection = selection != null,
                        controlsVisible = controlsVisible
                    ),
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = outerColumnWidthDp.dp)
                        .fillMaxWidth()
                        .padding(horizontal = hMarginDp.dp)
                ) {
                    itemsIndexed(renderState.scrollChunks, key = { _, c -> c.key }) { _, chunk ->
                        val latestChunk by rememberUpdatedState(chunk)
                        val loadedImages = remember(chunk.key) {
                            mutableStateMapOf<String, Bitmap>().also { map ->
                                collectImageRequests(chunk.fragment).forEach { (path, _, _) ->
                                    bitmapCache.get(path)?.let { map[path] = it }
                                }
                            }
                        }
                        val selGeom = remember(chunk.fragment, selection) {
                            computePageSelectionGeometry(chunk.fragment, selection)
                        }
                        LaunchedEffect(chunk.key, renderState.layoutRevision, chunk.fragment.items.size) {
                            collectImageRequests(chunk.fragment).forEach { (path, w, h) ->
                                loadBitmap(path, w, h)?.let { loadedImages[path] = it }
                            }
                        }
                        val hDp = with(density) { chunk.fragment.usedHeightPx.toDp() }.coerceAtLeast(16.dp)
                        val chapterGap = if (chunk.sliceIndex == 0 && chunk.chapterIndex > 0) 24.dp else 0.dp
                        val handleHitPx = with(density) { 28.dp.toPx() }
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer()
                                .padding(top = chapterGap)
                                .height(hDp)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInParent()
                                    chunkTopInViewport[chunk.key] = pos.y
                                    chunkLeftInViewport[chunk.key] = (fullWidthPx - coords.size.width) / 2f
                                }
                                .pointerInput(chunk.key, renderState.layoutRevision) {
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { change, dragAmount ->
                                            if (painter.scrollTableAt(latestChunk.fragment, change.position.x, change.position.y, dragAmount)) {
                                                tableScrollRevision++
                                                change.consume()
                                            }
                                        }
                                    )
                                }
                                .pointerInput(chunk.key, renderState.layoutRevision) {
                                    detectTapGestures(
                                        onTap = { offset ->
                                            if (latestSelection != null) {
                                                session.clearSelection()
                                            } else {
                                                val link = findLinkAt(latestChunk.fragment, offset.x, offset.y)
                                                if (link != null) session.openLink(link.first, link.second)
                                                else latestOnCenterTap()
                                            }
                                        },
                                        onLongPress = { offset ->
                                            if (!latestControlsVisible) {
                                                session.onLongPress(latestChunk.fragment, offset.x, offset.y)
                                            }
                                        }
                                    )
                                }
                                .pointerInput(chunk.key, selection?.chapterIndex) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val curSel = latestSelection ?: return@awaitEachGesture
                                        if (curSel.chapterIndex != latestChunk.chapterIndex) return@awaitEachGesture
                                        val geom = computePageSelectionGeometry(latestChunk.fragment, curSel)
                                        val dStart = geom.startHandle?.let { hypot(down.position.x - it.x, down.position.y - it.y) } ?: Float.MAX_VALUE
                                        val dEnd = geom.endHandle?.let { hypot(down.position.x - it.x, down.position.y - it.y) } ?: Float.MAX_VALUE
                                        val handle = when {
                                            dStart <= handleHitPx && dStart <= dEnd -> DraggingHandle.START
                                            dEnd <= handleHitPx -> DraggingHandle.END
                                            else -> DraggingHandle.NONE
                                        }
                                        if (handle == DraggingHandle.NONE) return@awaitEachGesture
                                        down.consume()
                                        drag(down.id) { change ->
                                            change.consume()
                                            val hit = hitTestCodePoint(latestChunk.fragment, change.position.x, change.position.y)
                                            if (hit != null) {
                                                val s = latestSelection ?: return@drag
                                                if (handle == DraggingHandle.START) {
                                                    session.updateSelection(s.chapterIndex, hit.second, s.endOffsetCp)
                                                } else {
                                                    session.updateSelection(s.chapterIndex, s.startOffsetCp, hit.second)
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            val observedTableScrollRevision = tableScrollRevision
                            drawIntoCanvas { canvas ->
                                if (observedTableScrollRevision < 0) return@drawIntoCanvas
                                painter.drawSelectionHighlights(
                                    canvas = canvas.nativeCanvas,
                                    rects = selGeom.rects,
                                    palette = latestPalette
                                )
                                painter.drawFragment(
                                    canvas = canvas.nativeCanvas,
                                    fragment = latestChunk.fragment,
                                    images = loadedImages,
                                    fontKey = prefs.fontKey,
                                    fontFilePath = prefs.fontFilePath,
                                    palette = latestPalette
                                )
                                painter.drawSelectionHandles(
                                    canvas = canvas.nativeCanvas,
                                    startHandle = selGeom.startHandle,
                                    endHandle = selGeom.endHandle,
                                    density = density.density,
                                    palette = latestPalette
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val edgeReservePx = with(density) { 16.dp.toPx() }
            val handleHitPx = with(density) { 30.dp.toPx() }
            val visiblePages = renderState.visiblePages
            val prevPages = renderState.prevPages
            val nextPages = renderState.nextPages
            val latestVisiblePages by rememberUpdatedState(visiblePages)

            // Build pager slots keyed by stable PageKey (chapterIndex, pageIndex, layoutRevision).
            val slots = remember(
                renderState.chapterIndex,
                renderState.currentPage,
                renderState.layoutRevision,
                prevPages,
                visiblePages,
                nextPages
            ) {
                buildList {
                    if (prevPages.isNotEmpty()) {
                        add(
                            PagerSlot(
                                pageKey = PageKey(renderState.prevChapterIndex, renderState.prevPageIndex, renderState.layoutRevision),
                                pages = prevPages,
                                isCurrent = false,
                                isPrev = true,
                                isNext = false
                            )
                        )
                    }
                    add(
                        PagerSlot(
                            pageKey = PageKey(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision),
                            pages = visiblePages,
                            isCurrent = true,
                            isPrev = false,
                            isNext = false
                        )
                    )
                    if (nextPages.isNotEmpty()) {
                        add(
                            PagerSlot(
                                pageKey = PageKey(renderState.nextChapterIndex, renderState.nextPageIndex, renderState.layoutRevision),
                                pages = nextPages,
                                isCurrent = false,
                                isPrev = false,
                                isNext = true
                            )
                        )
                    }
                }
            }
            val currentSlotIdx = slots.indexOfFirst { it.isCurrent }.coerceAtLeast(0)
            val pagerState = rememberPagerState(
                initialPage = currentSlotIdx,
                pageCount = { slots.size.coerceAtLeast(1) }
            )

            // Re-center pager atomically whenever the session updates the active page.
            LaunchedEffect(currentSlotIdx, slots.size, renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision) {
                if (pagerState.currentPage != currentSlotIdx) {
                    pagerState.scrollToPage(currentSlotIdx)
                }
            }

            // Trigger session page turn once pager settles on a neighbor slot.
            // Keyed only on pagerState with rememberUpdatedState(slots) + drop(1) so slot
            // updates never re-emit the previous settledPage and trigger a double page turn.
            val latestSlots by rememberUpdatedState(slots)
            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .drop(1)
                    .collect { settled ->
                        val slot = latestSlots.getOrNull(settled) ?: return@collect
                        when {
                            slot.isPrev -> session.previousPage()
                            slot.isNext -> session.nextPage()
                        }
                    }
            }

            val pageOrigins = remember { mutableStateMapOf<Int, Offset>() }
            val visibleGeoms = remember(visiblePages, selection) {
                visiblePages.map { computePageSelectionGeometry(it, selection) }
            }
            val latestVisibleGeoms by rememberUpdatedState(visibleGeoms)

            LaunchedEffect(visibleGeoms, pageOrigins.size, selection) {
                val sel = selection ?: run {
                    latestAnchorCallback(null)
                    return@LaunchedEffect
                }
                var minL = Float.MAX_VALUE
                var minT = Float.MAX_VALUE
                var maxR = Float.MIN_VALUE
                var maxB = Float.MIN_VALUE
                var found = false
                visibleGeoms.forEachIndexed { idx, geom ->
                    if (geom.rects.isNotEmpty()) {
                        val origin = pageOrigins[idx] ?: Offset(
                            x = if (isDual) {
                                val slotW = fullWidthPx / 2f
                                val colW = outerColumnWidthDp * density.density
                                idx * slotW + (slotW - colW) / 2f + hMarginPx
                            } else {
                                val colW = outerColumnWidthDp * density.density
                                (fullWidthPx - colW) / 2f + hMarginPx
                            },
                            y = topMarginPx
                        )
                        geom.rects.forEach { r ->
                            minL = minOf(minL, r.left + origin.x)
                            minT = minOf(minT, r.top + origin.y)
                            maxR = maxOf(maxR, r.right + origin.x)
                            maxB = maxOf(maxB, r.bottom + origin.y)
                            found = true
                        }
                    }
                }
                if (found) {
                    latestAnchorCallback(SelectionAnchor(minL, minT, maxR, maxB, fullWidthPx, fullHeightPx))
                } else if (sel.text.isBlank()) {
                    latestAnchorCallback(null)
                }
            }

            // Preload adjacent pages' images into LRU cache.
            LaunchedEffect(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, prevPages.size, nextPages.size) {
                (prevPages + nextPages).forEach { frag ->
                    collectImageRequests(frag).forEach { (path, w, h) ->
                        loadBitmap(path, w, h)
                    }
                }
            }

            fun mapOffsetToPage(offset: Offset): Triple<Int, PageFragmentResult, Offset>? {
                val pages = latestVisiblePages
                if (pages.isEmpty()) return null
                val slotW = fullWidthPx / pages.size
                val idx = (offset.x / slotW).toInt().coerceIn(0, pages.lastIndex)
                val origin = pageOrigins[idx] ?: Offset(
                    x = idx * slotW + (slotW - outerColumnWidthDp * density.density) / 2f + hMarginPx,
                    y = topMarginPx
                )
                return Triple(idx, pages[idx], Offset(offset.x - origin.x, offset.y - origin.y))
            }

            var isDraggingHandle by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, isDual) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val curSel = latestSelection ?: return@awaitEachGesture
                            val mapped = mapOffsetToPage(down.position) ?: return@awaitEachGesture
                            val (pageIdx, _, localDown) = mapped
                            val geom = latestVisibleGeoms.getOrNull(pageIdx) ?: return@awaitEachGesture
                            val dStart = geom.startHandle?.let { hypot(localDown.x - it.x, localDown.y - it.y) } ?: Float.MAX_VALUE
                            val dEnd = geom.endHandle?.let { hypot(localDown.x - it.x, localDown.y - it.y) } ?: Float.MAX_VALUE
                            val handle = when {
                                dStart <= handleHitPx && dStart <= dEnd -> DraggingHandle.START
                                dEnd <= handleHitPx -> DraggingHandle.END
                                else -> DraggingHandle.NONE
                            }
                            if (handle == DraggingHandle.NONE) return@awaitEachGesture
                            isDraggingHandle = true
                            down.consume()
                            try {
                                drag(down.id) { change ->
                                    change.consume()
                                    val curMapped = mapOffsetToPage(change.position) ?: return@drag
                                    val hit = hitTestCodePoint(curMapped.second, curMapped.third.x, curMapped.third.y)
                                    if (hit != null) {
                                        val s = latestSelection ?: return@drag
                                        if (handle == DraggingHandle.START) {
                                            session.updateSelection(curSel.chapterIndex, hit.second, s.endOffsetCp)
                                        } else {
                                            session.updateSelection(curSel.chapterIndex, s.startOffsetCp, hit.second)
                                        }
                                    }
                                }
                            } finally {
                                isDraggingHandle = false
                            }
                        }
                    }
                    .pointerInput(renderState.chapterIndex, renderState.currentPage, renderState.layoutRevision, isDual) {
                        detectTapGestures(
                            onTap = { offset ->
                                if (latestSelection != null) {
                                    session.clearSelection()
                                    return@detectTapGestures
                                }
                                if (latestControlsVisible) {
                                    latestOnCenterTap()
                                    return@detectTapGestures
                                }
                                val tappedFootnote = mapOffsetToPage(offset)?.let { (_, frag, localPos) ->
                                    findFootnoteAt(frag, localPos.x, localPos.y)
                                }
                                if (tappedFootnote != null) {
                                    latestOnFootnoteTap(tappedFootnote.first, tappedFootnote.second, tappedFootnote.third)
                                    return@detectTapGestures
                                }
                                val tappedLink = mapOffsetToPage(offset)?.let { (_, frag, localPos) ->
                                    findLinkAt(frag, localPos.x, localPos.y)
                                }
                                if (tappedLink != null) {
                                    session.openLink(tappedLink.first, tappedLink.second)
                                    return@detectTapGestures
                                }
                                if (offset.x < edgeReservePx) return@detectTapGestures
                                val ratio = if (size.width > 0) offset.x / size.width.toFloat() else 0.5f
                                when {
                                    ratio < 0.30f -> session.previousPage()
                                    ratio > 0.70f -> session.nextPage()
                                    else -> latestOnCenterTap()
                                }
                            },
                            onLongPress = { offset ->
                                if (latestControlsVisible) return@detectTapGestures
                                val mapped = mapOffsetToPage(offset) ?: return@detectTapGestures
                                session.onLongPress(mapped.second, mapped.third.x, mapped.third.y)
                            }
                        )
                    }
                    .padding(top = prefs.topMarginDp.dp, bottom = prefs.bottomMarginDp.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    key = { idx ->
                        val slot = slots.getOrNull(idx)
                        if (slot != null) "${slot.pageKey.chapterIndex}-${slot.pageKey.pageIndex}-${slot.pageKey.layoutRevision}"
                        else "empty-$idx"
                    },
                    userScrollEnabled = isReaderUserScrollEnabled(
                        hasSelection = selection != null,
                        controlsVisible = controlsVisible,
                        isDraggingSelectionHandle = isDraggingHandle
                    ),
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { slotIdx ->
                    val slot = slots.getOrNull(slotIdx) ?: return@HorizontalPager
                    PageSpreadRow(
                        pages = slot.pages,
                        pageKey = slot.pageKey,
                        outerColumnWidthDp = outerColumnWidthDp,
                        hMarginDp = hMarginDp,
                        topMarginPx = topMarginPx,
                        prefs = prefs,
                        palette = palette,
                        selection = if (slot.isCurrent) selection else null,
                        painter = painter,
                        pictureCache = pictureCache,
                        bitmapCache = bitmapCache,
                        collectImageRequests = ::collectImageRequests,
                        loadBitmap = ::loadBitmap,
                        onCanvasPositioned = if (slot.isCurrent) {
                            { idx, origin -> pageOrigins[idx] = origin }
                        } else null,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun PageSpreadRow(
    pages: List<PageFragmentResult>,
    pageKey: PageKey,
    outerColumnWidthDp: Float,
    hMarginDp: Float,
    topMarginPx: Float,
    prefs: ReaderPreferences,
    palette: ReaderPalette,
    selection: TextSelection?,
    painter: DisplayListPainter,
    pictureCache: LinkedHashMap<String, Picture>,
    bitmapCache: LruCache<String, Bitmap>,
    collectImageRequests: (PageFragmentResult) -> List<Triple<String, Int, Int>>,
    loadBitmap: suspend (String, Int, Int) -> Bitmap?,
    onCanvasPositioned: ((Int, Offset) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        pages.forEachIndexed { idx, fragment ->
            val stablePageKey = PageKey(pageKey.chapterIndex, pageKey.pageIndex + idx, pageKey.layoutRevision)
            val cacheKey = "ch${stablePageKey.chapterIndex}-p${stablePageKey.pageIndex}-r${stablePageKey.layoutRevision}-${palette.id}"
            val latestFragment by rememberUpdatedState(fragment)
            val loadedImages = remember(cacheKey) {
                mutableStateMapOf<String, Bitmap>().also { map ->
                    collectImageRequests(fragment).forEach { (path, _, _) ->
                        bitmapCache.get(path)?.let { map[path] = it }
                    }
                }
            }
            val imagesVersion = remember(cacheKey) { mutableIntStateOf(0) }
            val selGeom = remember(fragment, selection) {
                computePageSelectionGeometry(fragment, selection)
            }

            LaunchedEffect(cacheKey) {
                collectImageRequests(fragment).forEach { (path, w, h) ->
                    if (!loadedImages.containsKey(path)) {
                        loadBitmap(path, w, h)?.let {
                            loadedImages[path] = it
                            imagesVersion.intValue++
                        }
                    }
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
                        .onGloballyPositioned { coords ->
                            if (onCanvasPositioned != null) {
                                val pos = coords.positionInParent()
                                val slotX = idx * (coords.parentCoordinates?.size?.width ?: coords.size.width)
                                val canvasX = slotX + pos.x
                                onCanvasPositioned(idx, Offset(canvasX, topMarginPx + pos.y))
                            }
                        }
                ) {
                    val picKey = "$cacheKey-img${loadedImages.size}-v${imagesVersion.intValue}-${size.width.toInt()}x${size.height.toInt()}"
                    val picture = pictureCache[picKey] ?: run {
                        val p = Picture()
                        val recCanvas = p.beginRecording(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                        painter.drawFragment(
                            canvas = recCanvas,
                            fragment = latestFragment,
                            images = loadedImages,
                            fontKey = prefs.fontKey,
                            fontFilePath = prefs.fontFilePath,
                            palette = palette
                        )
                        p.endRecording()
                        if (pictureCache.size > 16) pictureCache.keys.firstOrNull()?.let(pictureCache::remove)
                        pictureCache[picKey] = p
                        p
                    }
                    drawIntoCanvas { canvas ->
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHighlights(
                                canvas = canvas.nativeCanvas,
                                rects = selGeom.rects,
                                palette = palette
                            )
                        }
                        canvas.nativeCanvas.drawPicture(picture)
                        if (selGeom.rects.isNotEmpty()) {
                            painter.drawSelectionHandles(
                                canvas = canvas.nativeCanvas,
                                startHandle = selGeom.startHandle,
                                endHandle = selGeom.endHandle,
                                density = density.density,
                                palette = palette
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun findLinkAt(
    fragment: PageFragmentResult,
    tapX: Float,
    tapY: Float
): Pair<String, Int>? {
    for (item in fragment.items) {
        if (item !is DrawItem.TextItem || !item.rect.contains(tapX, tapY)) continue
        val text = item.text
        if (text.isEmpty()) continue
        val positions = item.charPositions
        var charIndex = 0
        if (positions.size >= text.length) {
            var best = Float.MAX_VALUE
            for (i in 0 until text.length) {
                val left = positions[i]
                val right = positions.getOrElse(i + 1) { left + item.fontSizePx * 0.5f }
                val distance = when {
                    tapX < left -> left - tapX
                    tapX > right -> tapX - right
                    else -> 0f
                }
                if (distance < best) {
                    best = distance
                    charIndex = i
                }
            }
        }
        val href = item.spans.firstOrNull { charIndex in it.start until it.end }
            ?.href?.takeIf { it.isNotBlank() } ?: continue
        return href to item.chapterIndex
    }
    return null
}

private fun findFootnoteAt(
    fragment: PageFragmentResult,
    tapX: Float,
    tapY: Float
): Triple<String, Int, String>? {
    for (item in fragment.items) {
        if (item !is DrawItem.TextItem || !item.rect.contains(tapX, tapY)) continue
        val spans = item.spans
        if (spans.isEmpty()) continue
        var charIdx = 0
        for (i in item.text.indices) {
            if (i + 1 < item.charPositions.size && tapX >= item.charPositions[i] && tapX < item.charPositions[i + 1]) {
                charIdx = i
                break
            }
            if (i < item.charPositions.size && tapX >= item.charPositions[i]) charIdx = i
        }
        val span = spans.firstOrNull { charIdx in it.start until it.end } ?: continue
        val targetHref = span.href?.takeIf { it.contains('#') }
            ?: span.footnoteId?.let { "#$it" }
            ?: continue
        val label = item.text.substring(
            span.start.coerceIn(0, item.text.length),
            span.end.coerceIn(0, item.text.length)
        ).ifBlank { "脚注" }
        return Triple(targetHref, item.chapterIndex, label)
    }
    return null
}
```

<a id="appsrcmainjavacomyuedureaderuireadingreaderinteractionpolicykt"></a>
## 40. `app/src/main/java/com/yuedu/reader/ui/reading/ReaderInteractionPolicy.kt`

```kotlin
package com.yuedu.reader.ui.reading

internal fun isReaderUserScrollEnabled(
    hasSelection: Boolean,
    controlsVisible: Boolean,
    isDraggingSelectionHandle: Boolean = false
): Boolean = !hasSelection && !controlsVisible && !isDraggingSelectionHandle
```

<a id="appsrcmainjavacomyuedureaderuireadingselectiongeometrykt"></a>
## 41. `app/src/main/java/com/yuedu/reader/ui/reading/SelectionGeometry.kt`

```kotlin
package com.yuedu.reader.ui.reading

import androidx.compose.ui.geometry.Offset
import com.yuedu.reader.engine.ChineseTextLayout
import com.yuedu.reader.engine.DrawItem
import com.yuedu.reader.engine.FloatRect
import com.yuedu.reader.engine.PageFragmentResult
import com.yuedu.reader.engine.TextSelection
import kotlin.math.abs

/**
 * Screen-relative bounding box of the currently selected text range,
 * used to anchor the floating selection action bar right above/below the selection.
 */
data class SelectionAnchor(
    val leftPx: Float,
    val topPx: Float,
    val rightPx: Float,
    val bottomPx: Float,
    val containerWidthPx: Float,
    val containerHeightPx: Float
)

internal enum class DraggingHandle { NONE, START, END }

internal data class PageSelectionGeometry(
    val rects: List<FloatRect>,
    val startHandle: Offset?,
    val endHandle: Offset?
)

internal fun computePageSelectionGeometry(
    fragment: PageFragmentResult,
    selection: TextSelection?
): PageSelectionGeometry {
    if (selection == null) return PageSelectionGeometry(emptyList(), null, null)
    val selStart = minOf(selection.startOffsetCp, selection.endOffsetCp)
    val selEnd = maxOf(selection.startOffsetCp, selection.endOffsetCp)
    if (selEnd <= selStart) return PageSelectionGeometry(emptyList(), null, null)

    val rects = mutableListOf<FloatRect>()
    var startHandle: Offset? = null
    var endHandle: Offset? = null

    for (item in fragment.items) {
        if (item !is DrawItem.TextItem) continue
        if (item.chapterIndex != selection.chapterIndex) continue
        val text = item.text
        if (text.isEmpty()) continue
        val itemLenCp = text.codePointCount(0, text.length)
        val itemStartCp = item.sourceStartOffset
        val itemEndCp = itemStartCp + itemLenCp
        val ovStart = maxOf(selStart, itemStartCp)
        val ovEnd = minOf(selEnd, itemEndCp)
        if (ovEnd <= ovStart) continue

        val startUtf16 = ChineseTextLayout.codePointToUtf16Index(text, ovStart - itemStartCp)
        val endUtf16 = ChineseTextLayout.codePointToUtf16Index(text, ovEnd - itemStartCp)
        val positions = item.charPositions
        val left = if (startUtf16 in positions.indices) positions[startUtf16] else item.x
        val right = when {
            endUtf16 in positions.indices -> positions[endUtf16]
            positions.isNotEmpty() -> item.rect.right
            else -> item.rect.right
        }.coerceIn(left + 2f, item.rect.right.coerceAtLeast(left + 2f))

        val rect = FloatRect(left, item.rect.top, right, item.rect.bottom)
        rects += rect
        if (ovStart == selStart && startHandle == null) {
            startHandle = Offset(left, item.rect.bottom)
        }
        if (ovEnd == selEnd) {
            endHandle = Offset(right, item.rect.bottom)
        }
    }

    if (startHandle == null && rects.isNotEmpty()) {
        val first = rects.first()
        startHandle = Offset(first.left, first.bottom)
    }
    if (endHandle == null && rects.isNotEmpty()) {
        val last = rects.last()
        endHandle = Offset(last.right, last.bottom)
    }
    return PageSelectionGeometry(rects, startHandle, endHandle)
}

internal fun hitTestCodePoint(
    fragment: PageFragmentResult,
    x: Float,
    y: Float
): Pair<Int, Int>? {
    val textItems = fragment.items.filterIsInstance<DrawItem.TextItem>()
    if (textItems.isEmpty()) return null
    val item = textItems.firstOrNull { y >= it.rect.top && y <= it.rect.bottom }
        ?: textItems.minByOrNull { line ->
            val cy = (line.rect.top + line.rect.bottom) / 2f
            abs(y - cy)
        } ?: return null

    val text = item.text
    if (text.isEmpty()) return item.chapterIndex to item.sourceStartOffset
    val positions = item.charPositions
    var bestUtf16 = 0
    if (positions.size >= text.length) {
        var bestDist = Float.MAX_VALUE
        for (i in 0..text.length) {
            val px = positions.getOrElse(i) { positions.last() }
            val d = abs(x - px)
            if (d < bestDist) {
                bestDist = d
                bestUtf16 = i
            }
        }
    }
    val cpInLine = ChineseTextLayout.utf16ToCodePointIndex(text, bestUtf16.coerceIn(0, text.length))
    return item.chapterIndex to (item.sourceStartOffset + cpInLine)
}
```

<a id="appsrcmainjavacomyuedureaderuiscreenslibraryanddetailscreenskt"></a>
## 42. `app/src/main/java/com/yuedu/reader/ui/screens/LibraryAndDetailScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import com.yuedu.reader.ui.theme.LocalSharedTransitionScope
import com.yuedu.reader.ui.theme.YueduMotion
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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

@OptIn(ExperimentalLayoutApi::class)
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
    BoxWithConstraints(modifier = modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
        val bookGridCells = if (maxWidth >= 480.dp) {
            GridCells.Adaptive(minSize = 148.dp)
        } else {
            GridCells.Fixed(columns)
        }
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
                    columns = bookGridCells,
                    contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(6) {
                        Column(Modifier.padding(4.dp)) {
                            Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(8.dp)).background(c.high))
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
                        columns = bookGridCells,
                        contentPadding = PaddingValues(12.dp, 8.dp, 12.dp, 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(shown, key = { it.id }) { book ->
                            val isBusy = uiState.downloadTask?.bookId == book.id
                            BookGridCard(book, uiState.bookCovers[book.id], isWide && uiState.selectedBookId == book.id, if (isBusy) uiState.downloadTask?.progressPct else null) {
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
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 96.dp)
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun BookGridCard(book: Book, coverPath: String?, isSelected: Boolean, busyPct: Int?, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val sharedScope = LocalSharedTransitionScope.current
    val navScope = LocalNavAnimatedContentScope.current
    val coverTransitionMod = if (sharedScope != null && navScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "book-cover-${book.id}"),
                animatedVisibilityScope = navScope,
                boundsTransform = { _, _ -> YueduMotion.emphasized(YueduMotion.ContainerTransformMs) },
                enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ContainerTransformMs)),
                exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)),
                resizeMode = androidx.compose.animation.SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else Modifier
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = book.title },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) c.sc else c.bg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(160.dp).then(coverTransitionMod)) {
                // Library always displays self-drawn SVG cover
                BookCoverBox(
                    bookId = book.id,
                    title = book.title,
                    coverPath = null,
                    useRealCover = false,
                    fontSize = 16.sp,
                    contentPadding = 14.dp,
                    cornerRadius = 16.dp,
                    alpha = if (book.isDownloaded) 1f else 0.55f,
                    modifier = Modifier.fillMaxSize()
                )
                if (!book.isDownloaded && busyPct == null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .size(24.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.bg.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CloudOff,
                            contentDescription = stringResource(R.string.filter_not_downloaded),
                            tint = c.variant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            if (busyPct != null) {
                LinearProgressIndicator(
                    progress = { busyPct / 100f },
                    color = c.pri,
                    trackColor = c.sc,
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalLayoutApi::class)
@Composable
fun BookDetailScreen(
    uiState: ReaderUiState,
    actions: ReaderActions,
    showBack: Boolean,
    isWideCard: Boolean,
    modifier: Modifier = Modifier,
    bookId: String? = null
) {
    val c = MaterialTheme.colorScheme
    val resolvedBook = if (bookId != null) uiState.books.find { it.id == bookId } else uiState.currentBook
    var lastBook by remember { mutableStateOf<Book?>(null) }
    SideEffect { resolvedBook?.let { lastBook = it } }
    val book = resolvedBook ?: lastBook ?: return
    val sharedScope = LocalSharedTransitionScope.current
    val navScope = LocalNavAnimatedContentScope.current
    val coverTransitionMod = if (!isWideCard && sharedScope != null && navScope != null) {
        with(sharedScope) {
            Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState(key = "book-cover-${book.id}"),
                animatedVisibilityScope = navScope,
                boundsTransform = { _, _ -> YueduMotion.emphasized(YueduMotion.ContainerTransformMs) },
                enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ContainerTransformMs)),
                exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ScreenExitMs)),
                resizeMode = androidx.compose.animation.SharedTransitionScope.ResizeMode.scaleToBounds()
            )
        }
    } else Modifier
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
            // Top background ALWAYS uses enlarged self-drawn SVG cover artwork
            BookCoverArtwork(
                bookId = book.id,
                modifier = Modifier.matchParentSize(),
                enlarged = true,
                alpha = 1f
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (!isWideCard) Modifier.windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility) else Modifier)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                c.bg.copy(alpha = 0.25f),
                                c.bg.copy(alpha = 0.12f),
                                c.bg.copy(alpha = 0.45f)
                            )
                        )
                    )
            ) {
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
                    // Foreground cover uses REAL EPUB cover (falls back to self-drawn SVG if none)
                    BookCoverBox(
                        bookId = book.id,
                        title = book.title,
                        coverPath = uiState.bookCovers[book.id],
                        useRealCover = true,
                        fontSize = 24.sp,
                        contentPadding = 20.dp,
                        cornerRadius = 12.dp,
                        modifier = Modifier
                            .size(160.dp, 240.dp)
                            .then(coverTransitionMod)
                            .shadow(8.dp, RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(book.title, fontSize = 28.sp, lineHeight = 36.sp, color = c.on)
                    Text(book.author, fontSize = 14.sp, color = c.variant)
                    Text(stringResource(R.string.book_progress_meta, book.sizeText, book.progressPct), fontSize = 12.sp, color = c.variant)
                    if (isDownloading) {
                        Text(
                            if (pct < 0) stringResource(R.string.downloading_indeterminate)
                            else stringResource(R.string.downloading_progress, pct),
                            fontSize = 12.sp,
                            color = c.variant
                        )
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

<a id="appsrcmainjavacomyuedureaderuiscreensreadingandnotesscreenskt"></a>
## 43. `app/src/main/java/com/yuedu/reader/ui/screens/ReadingAndNotesScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.BackEventCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LinearProgressIndicator
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.launch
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Surface
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import com.yuedu.reader.ui.reading.SelectionAnchor
import com.yuedu.reader.ui.theme.YueduMotion
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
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
import com.yuedu.reader.engine.ReaderPalette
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
    modifier: Modifier = Modifier
) {
    val c = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val density = LocalDensity.current
    var selectionAnchor by remember { mutableStateOf<SelectionAnchor?>(null) }
    var lastAnchor by remember { mutableStateOf<SelectionAnchor?>(null) }
    SideEffect { selectionAnchor?.let { lastAnchor = it } }
    var toolbarSize by remember { mutableStateOf(IntSize.Zero) }

    // Intercept back inside ReaderScreen (deeper than NavDisplay) so predictive back
    // from TOC/controls/selection previews the reading screen instead of BookDetailScreen.
    val contentsBackProgress = remember { Animatable(0f) }
    val contentsBackResetScope = rememberCoroutineScope()
    var contentsBackSwipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    // contentsBackProgress resets inside ContentsScreen's DisposableEffect.onDispose
    // so the exit animation never snaps back to scale 1f before leaving composition.

    PredictiveBackHandler(enabled = uiState.contentsVisible && uiState.overlay == null) { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                contentsBackSwipeEdge = backEvent.swipeEdge
                contentsBackProgress.snapTo(backEvent.progress.coerceIn(0f, 1f))
            }
            actions.dispatch(ReaderAction.Back)
        } catch (_: CancellationException) {
            contentsBackProgress.animateTo(0f, YueduMotion.emphasized(180))
        }
    }

    BackHandler(
        enabled = !uiState.contentsVisible && uiState.overlay == null &&
            (uiState.selectedSentence != null || uiState.controlsVisible || uiState.isOpeningBook)
    ) {
        actions.dispatch(ReaderAction.Back)
    }

    // Single authoritative source for effective theme (handles follow-system dark mode too).
    val systemDark = isSystemInDarkTheme()
    val effectiveThemeIndex = ReaderPalette.resolveEffectiveThemeIndex(
        readerThemeIndex = uiState.readerThemeIndex,
        darkModeSetting = uiState.darkModeIndex,
        isSystemDark = systemDark
    )
    val palette = ReaderPalette.forIndex(effectiveThemeIndex)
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

    // Keep the status bar visible for camera cutouts; only hide navigation while reading.
    val showNavigationBars = uiState.controlsVisible || uiState.contentsVisible || uiState.isOpeningBook
    LaunchedEffect(view, showNavigationBars, uiState.overlay) {
        val window = view.context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.show(WindowInsetsCompat.Type.statusBars())
        if (showNavigationBars) controller.show(WindowInsetsCompat.Type.navigationBars())
        else controller.hide(WindowInsetsCompat.Type.navigationBars())
    }
    DisposableEffect(view) {
        onDispose {
            val window = view.context.findActivity()?.window ?: return@onDispose
            WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.systemBars())
        }
    }

    Box(modifier.fillMaxSize().background(rt.bg)) {
        CompositionLocalProvider(LocalContentColor provides rt.fg) {
            when {
                uiState.isOpeningBook -> {
                    if (uiState.showOpeningIndicator) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .widthIn(max = 280.dp)
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = c.pri,
                                trackColor = c.sc
                            )
                            Text(
                                text = uiState.openingStageText.ifBlank { "正在打开书籍…" },
                                fontSize = 14.sp,
                                color = rt.fg.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                session != null -> {
                    // Menu floats OVER content — do NOT alter padding when controlsVisible toggles!
                    ReaderPageView(
                        session = session,
                        controlsVisible = uiState.controlsVisible,
                        palette = palette,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout)),
                        onSelectionAnchorChanged = { selectionAnchor = it },
                        onFootnoteTap = { href, chIdx, label ->
                            actions.dispatch(ReaderAction.OpenFootnote(href, chIdx, label))
                        },
                        onCenterTap = { actions.dispatch(ReaderAction.ToggleReaderControls) }
                    )
                }
                else -> {
                    Text(stringResource(R.string.reader_unavailable), modifier = Modifier.align(Alignment.Center))
                }
            }
        }

        val showControls = uiState.controlsVisible && !uiState.contentsVisible && uiState.selectedSentence == null && !uiState.isOpeningBook
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ControlEnterMs)) +
                slideInVertically(YueduMotion.slideOffsetEnter(YueduMotion.ControlEnterMs)) { -it },
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ControlExitMs)) +
                slideOutVertically(YueduMotion.slideOffsetExit(YueduMotion.ControlExitMs)) { -it },
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(c.mid)
                    .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                    .padding(top = 8.dp, start = 4.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { actions.dispatch(ReaderAction.ExitReading) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        uiState.currentChapterTitle.ifBlank { uiState.currentBook?.title.orEmpty() },
                        fontSize = 18.sp,
                        color = c.on,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.ControlEnterMs)) +
                slideInVertically(YueduMotion.slideOffsetEnter(YueduMotion.ControlEnterMs)) { it },
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.ControlExitMs)) +
                slideOutVertically(YueduMotion.slideOffsetExit(YueduMotion.ControlExitMs)) { it },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 40.dp)
        ) {
            Row(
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

        // Full-screen TOC overlay using MD3 Shared Axis X transition so returning to ReaderScreen
        // follows directional spatial hierarchy while keeping ReaderPageView & caches alive.
        AnimatedVisibility(
            visible = uiState.contentsVisible,
            enter = fadeIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs)) +
                slideInHorizontally(YueduMotion.slideOffsetEnter(YueduMotion.SharedAxisEnterMs)) { fullWidth ->
                    (fullWidth * 0.14f).roundToInt()
                } +
                scaleIn(YueduMotion.emphasizedEnter(YueduMotion.SharedAxisEnterMs), initialScale = 0.97f),
            exit = fadeOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs)) +
                slideOutHorizontally(YueduMotion.slideOffsetExit(YueduMotion.SharedAxisExitMs)) { fullWidth ->
                    val dir = if (contentsBackSwipeEdge == BackEventCompat.EDGE_RIGHT) -1 else 1
                    (fullWidth * 0.22f * dir).roundToInt()
                } +
                scaleOut(YueduMotion.emphasizedExit(YueduMotion.SharedAxisExitMs), targetScale = 0.95f),
            modifier = Modifier.fillMaxSize()
        ) {
            DisposableEffect(Unit) {
                onDispose {
                    contentsBackResetScope.launch { contentsBackProgress.snapTo(0f) }
                }
            }
            ContentsScreen(
                uiState = uiState,
                actions = actions,
                modifier = Modifier.graphicsLayer {
                    val p = contentsBackProgress.value
                    if (p > 0f) {
                        val s = 1f - 0.08f * p
                        scaleX = s
                        scaleY = s
                        alpha = (1f - 0.35f * p).coerceIn(0f, 1f)
                        val dir = if (contentsBackSwipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                        translationX = dir * size.width * 0.08f * p
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = uiState.selectedSentence != null && selectionAnchor != null && uiState.overlay == null,
            enter = fadeIn(YueduMotion.emphasizedEnter(180)) +
                scaleIn(YueduMotion.emphasizedEnter(180), initialScale = 0.90f),
            exit = fadeOut(YueduMotion.emphasizedExit(130)) +
                scaleOut(YueduMotion.emphasizedExit(130), targetScale = 0.90f)
        ) {
            val anchor = selectionAnchor ?: lastAnchor ?: return@AnimatedVisibility
            val gapPx = with(density) { 12.dp.toPx() }
            val handleClearancePx = with(density) { 26.dp.toPx() }
            val sideMarginPx = with(density) { 16.dp.toPx() }
            val topSafePx = with(density) { 48.dp.toPx() }
            val menuW = toolbarSize.width.toFloat().coerceAtLeast(with(density) { 240.dp.toPx() })
            val menuH = toolbarSize.height.toFloat().coerceAtLeast(with(density) { 56.dp.toPx() })

            val centerX = (anchor.leftPx + anchor.rightPx) / 2f
            val offsetX = (centerX - menuW / 2f)
                .coerceIn(sideMarginPx, (anchor.containerWidthPx - menuW - sideMarginPx).coerceAtLeast(sideMarginPx))

            val aboveY = anchor.topPx - menuH - gapPx
            val belowY = anchor.bottomPx + handleClearancePx
            val offsetY = if (aboveY >= topSafePx) aboveY
                else belowY.coerceAtMost((anchor.containerHeightPx - menuH - sideMarginPx).coerceAtLeast(topSafePx))

            Box(Modifier.fillMaxSize()) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = c.high,
                    tonalElevation = 6.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .onSizeChanged { toolbarSize = it }
                        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SelectionActionChip(
                            icon = Icons.Default.ContentCopy,
                            label = stringResource(R.string.copy),
                            onClick = {
                                uiState.selectedSentence?.let { clipboard.setText(AnnotatedString(it)) }
                                actions.dispatch(ReaderAction.CopySelection)
                            }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.BookmarkAdd,
                            label = stringResource(R.string.nav_notes),
                            onClick = { actions.dispatch(ReaderAction.AddSelectionToNotes) }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.Share,
                            label = stringResource(R.string.share),
                            onClick = { actions.dispatch(ReaderAction.ShareSelection) }
                        )
                        SelectionActionChip(
                            icon = Icons.Default.Translate,
                            label = stringResource(R.string.translate),
                            onClick = { actions.dispatch(ReaderAction.TranslateSelection) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = c.on, modifier = Modifier.size(20.dp))
        Text(label, fontSize = 11.sp, color = c.on, maxLines = 1)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun ContentsScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val activeOriginalIdx = uiState.tocItems.indexOfLast { item ->
        item.index < uiState.chapterIndex ||
            (item.index == uiState.chapterIndex && item.charOffset <= uiState.currentCharOffset)
    }.coerceAtLeast(0)
    val rows = uiState.tocRows
    val activeRowIdx = rows.indexOfFirst { it.originalIndex == activeOriginalIdx }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        if (rows.isNotEmpty() && activeRowIdx in rows.indices) {
            listState.scrollToItem((activeRowIdx - 2).coerceAtLeast(0))
        }
    }

    Column(
        modifier
            .fillMaxSize()
            .background(c.bg)
            // Consume all pointer events on blank areas so taps never turn the page underneath.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars.union(WindowInsets.displayCutout))
                .height(64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { actions.dispatch(ReaderAction.Back) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.on)
            }
            Text(uiState.currentBook?.title.orEmpty(), fontSize = 22.sp, color = c.on, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (uiState.isNavigatingToToc) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = c.pri,
                trackColor = c.sc
            )
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(12.dp, 8.dp)
        ) {
            itemsIndexed(rows, key = { _, r -> r.originalIndex }) { _, row ->
                val active = row.originalIndex == activeOriginalIdx
                val indentDp = (row.item.level.coerceIn(0, 4) * 16).dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(if (active) c.sc else c.bg)
                        .clickable { actions.dispatch(ReaderAction.SelectTocItem(row.originalIndex)) }
                        .padding(start = 8.dp + indentDp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (row.hasChildren) {
                        IconButton(
                            onClick = { actions.dispatch(ReaderAction.ToggleTocRow(row.originalIndex)) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                if (row.expanded) Icons.Default.ExpandMore else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(if (row.expanded) R.string.toc_collapse else R.string.toc_expand),
                                tint = c.variant
                            )
                        }
                    } else {
                        Spacer(Modifier.width(32.dp))
                    }
                    Text(
                        row.item.title,
                        fontSize = 16.sp,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = if (active) c.onSc else c.on,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotesScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    val hasAny = uiState.hasAnyNotes

    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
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
                columns = GridCells.Adaptive(minSize = 360.dp),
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
                            Row(
                                Modifier.fillMaxWidth().drawBehind {
                                    drawRect(c.pri, size = Size(4.dp.toPx(), size.height))
                                }
                            ) {
                                Spacer(Modifier.width(16.dp))
                                Text(
                                    note.quoteText,
                                    fontFamily = ReaderFontSerif,
                                    fontSize = 17.sp,
                                    lineHeight = 28.sp,
                                    color = c.on,
                                    modifier = Modifier.weight(1f)
                                )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditScreen(uiState: ReaderUiState, actions: ReaderActions, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Column(modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.statusBarsIgnoringVisibility)) {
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

<a id="appsrcmainjavacomyuedureaderuiscreenssettingsandsyncscreenskt"></a>
## 44. `app/src/main/java/com/yuedu/reader/ui/screens/SettingsAndSyncScreens.kt`

```kotlin
package com.yuedu.reader.ui.screens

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
```

<a id="appsrcmainjavacomyuedureaderuithememotionkt"></a>
## 45. `app/src/main/java/com/yuedu/reader/ui/theme/Motion.kt`

```kotlin
package com.yuedu.reader.ui.theme

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset

/**
 * Material 3 Emphasized motion tokens (fast out, slow stop).
 * Provides unified, reversible, and interruptible transitions across the app.
 */
object YueduMotion {
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    const val ContainerTransformMs = 420
    const val ScreenEnterMs = 360
    const val ScreenExitMs = 220
    const val SharedAxisEnterMs = 300
    const val SharedAxisExitMs = 210
    const val CrossfadeMs = 240
    const val ControlEnterMs = 240
    const val ControlExitMs = 180
    const val ContentStaggerDelayMs = 60

    fun <T> emphasized(durationMs: Int = ContainerTransformMs): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, easing = Emphasized)

    fun <T> emphasizedEnter(
        durationMs: Int = ScreenEnterMs,
        delayMs: Int = 0
    ): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, delayMillis = delayMs, easing = EmphasizedDecelerate)

    fun <T> emphasizedExit(durationMs: Int = ScreenExitMs): FiniteAnimationSpec<T> =
        tween(durationMillis = durationMs, easing = EmphasizedAccelerate)

    fun slideOffsetEnter(durationMs: Int = ScreenEnterMs): FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = durationMs, easing = EmphasizedDecelerate)

    fun slideOffsetExit(durationMs: Int = ScreenExitMs): FiniteAnimationSpec<IntOffset> =
        tween(durationMillis = durationMs, easing = EmphasizedAccelerate)
}

@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }
```

<a id="appsrcmainjavacomyuedureaderuithemethemekt"></a>
## 46. `app/src/main/java/com/yuedu/reader/ui/theme/Theme.kt`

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
import androidx.compose.ui.text.font.Font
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

val ReaderFontSerif: FontFamily = FontFamily(Font(com.yuedu.reader.R.font.source_han_serif_cn_regular))
val ReaderFontSans: FontFamily = FontFamily.SansSerif
val ReaderFontCursive: FontFamily = FontFamily.Serif
```

<a id="appsrcmainresdrawableicappiconxml"></a>
## 47. `app/src/main/res/drawable/ic_app_icon.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#F3EDF7"
        android:pathData="M32,4H76C91.46,4 104,16.54 104,32V76C104,91.46 91.46,104 76,104H32C16.54,104 4,91.46 4,76V32C4,16.54 16.54,4 32,4Z" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#49454F"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="4.6"
        android:pathData="M54,34C46.5,27.8 36.5,25.8 27.2,27.5C24.4,28 23,30.2 23,33.2V70.8C23,73.8 24.8,75.8 27.8,75.2C36.8,73.4 45.8,75 52.2,80.4C53.3,81.3 54.7,81.3 55.8,80.4C62.2,75 71.2,73.4 80.2,75.2C83.2,75.8 85,73.8 85,70.8V33.2C85,30.2 83.6,28 80.8,27.5C71.5,25.8 61.5,27.8 54,34Z" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#49454F"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="4"
        android:pathData="M54,34.5V80.2" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#49454F"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="4"
        android:pathData="M58.5,78C65.8,63.8 73,53.8 84.5,49.8" />
</vector>
```

<a id="appsrcmainresdrawableiclauncherbackgroundxml"></a>
## 48. `app/src/main/res/drawable/ic_launcher_background.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#F3EDF7"
        android:pathData="M0,0H108V108H0Z" />
</vector>
```

<a id="appsrcmainresdrawableiclauncherforegroundxml"></a>
## 49. `app/src/main/res/drawable/ic_launcher_foreground.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">

    <!-- Artwork is drawn directly in the adaptive-icon viewport, within its safe area. -->
    <path
        android:fillColor="#49454F"
        android:pathData="M54,34C46.5,27.8 36.5,25.8 27.2,27.5C24.4,28 23,30.2 23,33.2V70.8C23,73.8 24.8,75.8 27.8,75.2C36.8,73.4 45.8,75 52.2,80.4C53.3,81.3 54.7,81.3 55.8,80.4C62.2,75 71.2,73.4 80.2,75.2C83.2,75.8 85,73.8 85,70.8V33.2C85,30.2 83.6,28 80.8,27.5C71.5,25.8 61.5,27.8 54,34Z" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#F3EDF7"
        android:strokeLineCap="round"
        android:strokeWidth="3.6"
        android:pathData="M54,36V77.5" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#F3EDF7"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="3.6"
        android:pathData="M59,76C65.8,63.8 73,53.8 82,50" />
</vector>
```

<a id="appsrcmainresdrawableiclaunchermonochromexml"></a>
## 50. `app/src/main/res/drawable/ic_launcher_monochrome.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#000000"
        android:pathData="M54,34C46.5,27.8 36.5,25.8 27.2,27.5C24.4,28 23,30.2 23,33.2V70.8C23,73.8 24.8,75.8 27.8,75.2C36.8,73.4 45.8,75 52.2,80.4C53.3,81.3 54.7,81.3 55.8,80.4C62.2,75 71.2,73.4 80.2,75.2C83.2,75.8 85,73.8 85,70.8V33.2C85,30.2 83.6,28 80.8,27.5C71.5,25.8 61.5,27.8 54,34Z" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#000000"
        android:strokeLineCap="round"
        android:strokeWidth="3.6"
        android:pathData="M54,36V77.5" />
    <path
        android:fillColor="#00000000"
        android:strokeColor="#000000"
        android:strokeLineCap="round"
        android:strokeLineJoin="round"
        android:strokeWidth="3.6"
        android:pathData="M59,76C65.8,63.8 73,53.8 82,50" />
</vector>
```

<a id="appsrcmainresmipmapiclauncherxml"></a>
## 51. `app/src/main/res/mipmap/ic_launcher.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<bitmap xmlns:android="http://schemas.android.com/apk/res/android"
    android:src="@drawable/ic_app_icon" />
```

<a id="appsrcmainresmipmapanydpiv26iclauncherxml"></a>
## 52. `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`

```xml
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />
</adaptive-icon>
```

<a id="appsrcmainresvaluesstringsxml"></a>
## 53. `app/src/main/res/values/strings.xml`

```xml
<resources>
    <string name="app_name">阅读</string>
    <string name="nav_library">书库</string>
    <string name="nav_notes">摘录</string>
    <string name="nav_settings">设置</string>
    <string name="import_books">导入图书</string>
    <string name="filter_all">全部</string>
    <string name="filter_in_progress">在读</string>
    <string name="filter_unread">未读</string>
    <string name="filter_read">已读</string>
    <string name="filter_not_downloaded">未下载</string>
    <string name="theme_system">系统</string>
    <string name="theme_light">浅色</string>
    <string name="theme_warm">暖色</string>
    <string name="theme_dark">深色</string>
    <string name="translate_auto">自动</string>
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
    <string name="font_system">系统字体</string>
    <string name="font_source_han_serif">思源宋体</string>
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
    <string name="error_webdav_path_invalid">地址不是有效的 WebDAV 目录，请检查路径</string>
    <string name="error_webdav_tls">TLS 证书校验失败，请检查服务器证书</string>
    <string name="error_webdav_dns">无法解析服务器地址</string>
    <string name="error_webdav_timeout">连接超时，请检查网络或服务器</string>
    <string name="toc_expand">展开</string>
    <string name="toc_collapse">收起</string>
    <string name="snackbar_recovered_from_backup">主存档损坏，已从备份恢复</string>
    <string name="snackbar_sync_partial_failure">同步完成，但有 %1$d 项书籍文件上传/删除失败</string>
    <string name="downloading_indeterminate">正在下载…</string>
    <string name="footnote_title">脚注</string>
    <string name="remote_progress_title">发现云端阅读进度</string>
    <string name="remote_progress_message">《%1$s》云端进度为 %2$d%%，本地为 %3$d%%。是否跳转到云端进度？</string>
    <string name="jump_to_remote">跳转</string>
    <string name="keep_local">保留本地</string>
</resources>
```

<a id="appsrcmainresvaluesthemesxml"></a>
## 54. `app/src/main/res/values/themes.xml`

```xml
<resources>
    <style name="Theme.YueduReader" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

<a id="appsrcmainresvaluesnightthemesxml"></a>
## 55. `app/src/main/res/values-night/themes.xml`

```xml
<resources>
    <style name="Theme.YueduReader" parent="android:Theme.Material.NoActionBar">
        <item name="android:windowBackground">@android:color/black</item>
        <item name="android:colorBackground">@android:color/black</item>
    </style>
</resources>
```

<a id="appsrcmainresxmlbackuprulesxml"></a>
## 56. `app/src/main/res/xml/backup_rules.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="file" path="books/" />
    <exclude domain="file" path="fonts/" />
    <exclude domain="sharedpref" path="yuedu_credentials.xml" />
</full-backup-content>
```

<a id="appsrcmainresxmldataextractionrulesxml"></a>
## 57. `app/src/main/res/xml/data_extraction_rules.xml`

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

<a id="appsrcmainresxmlnetworksecurityconfigxml"></a>
## 58. `app/src/main/res/xml/network_security_config.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

<a id="appsrctestjavacomyuedureaderenginechapterlayoutcachetestkt"></a>
## 59. `app/src/test/java/com/yuedu/reader/engine/ChapterLayoutCacheTest.kt`

```kotlin
package com.yuedu.reader.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class ChapterLayoutCacheTest {
    @Test
    fun cachingChapterKeepsTextIndexAndBlockLookupTogether() {
        val block = EpubBlock.Paragraph(id = "paragraph-1", text = "甲😀乙")
        val chapter = EpubChapter(
            id = "chapter-1",
            href = "chapter1.xhtml",
            title = "第一章",
            blocks = listOf(block)
        )
        val cache = ChapterLayoutCache()

        cache.cacheChapter(0, chapter)

        assertSame(chapter, cache.chapter(0))
        assertEquals("甲😀乙", cache.joinedText(0))
        assertEquals(3, cache.codePointIndex(0)?.totalCodePoints)
        assertSame(block, cache.block("paragraph-1"))
    }

    @Test
    fun clearingCacheRemovesChapterAndDerivedIndexes() {
        val chapter = EpubChapter(
            id = "chapter-1",
            href = "chapter1.xhtml",
            title = "第一章",
            blocks = listOf(EpubBlock.Paragraph(id = "paragraph-1", text = "正文"))
        )
        val cache = ChapterLayoutCache()
        cache.cacheChapter(0, chapter)

        cache.clear()

        assertNull(cache.chapter(0))
        assertNull(cache.joinedText(0))
        assertNull(cache.codePointIndex(0))
        assertNull(cache.block("paragraph-1"))
    }
}
```

<a id="appsrctestjavacomyuedureaderenginereadinglocatorresolvertestkt"></a>
## 60. `app/src/test/java/com/yuedu/reader/engine/ReadingLocatorResolverTest.kt`

```kotlin
package com.yuedu.reader.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingLocatorResolverTest {
    private val resolver = ReadingLocatorResolver()

    @Test
    fun keepsSavedOffsetWhenFollowingTextStillMatchesAfterSupplementaryCharacter() {
        val text = "甲😀乙丙丁"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 2,
            textLength = 5,
            savedAfter = "乙丙",
            fragmentOffset = 0
        )

        assertEquals(2, offset)
    }

    @Test
    fun findsMovedTextAnchorUsingCodePointOffsetAfterSupplementaryCharacter() {
        val text = "a😀x b😀target"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 0,
            textLength = text.codePointCount(0, text.length),
            savedAfter = "target",
            fragmentOffset = null
        )

        assertEquals(6, offset)
    }

    @Test
    fun fallsBackToFragmentWhenSavedTextWasRemoved() {
        val text = "alpha beta"
        val offset = resolver.resolveOffset(
            text = text,
            codePointIndex = CodePointIndex(text),
            currentOffset = 0,
            textLength = text.length,
            savedAfter = "missing",
            fragmentOffset = 6
        )

        assertEquals(6, offset)
    }

    @Test
    fun extractsContextUsingCodePointBoundaries() {
        val text = "a😀bc"
        val context = resolver.extractBeforeAfter(text, CodePointIndex(text), 2)

        assertEquals("a😀" to "bc", context)
    }
}
```

<a id="appsrctestjavacomyuedureaderenginerealreaderenginetestkt"></a>
## 61. `app/src/test/java/com/yuedu/reader/engine/RealReaderEngineTest.kt`

```kotlin
package com.yuedu.reader.engine

import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertTrue(textItems.all { it.charPositions.last() <= space.widthPx + 0.01f })
    }

    @Test
    fun imageAltTextDoesNotShiftJoinedOffsetText() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>图注章</title></head>
<body><p>前文。</p><img src="img.png" alt="这是一段很长的图片说明文字"/><p id="after">后文。</p></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/img.png" to "PNG"),
            chapter1Override = chapter1
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val afterBlock = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first { "after" in it.anchorIds }
            val joined = ch.offsetJoinedText
            val utf16Idx = ChineseTextLayout.codePointToUtf16Index(joined, afterBlock.charOffset)
            assertEquals("后文。", joined.substring(utf16Idx, utf16Idx + 3))
        } finally {
            file.delete()
        }
    }

    @Test
    fun nestedNcxPreservesPreOrderAndLevel() {
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">嵌套目录书</dc:title></metadata>
<manifest>
<item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine toc="ncx"><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
        val ncx = """<?xml version="1.0" encoding="UTF-8"?>
<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
<navMap>
  <navPoint id="p1" playOrder="1">
    <navLabel><text>第一部</text></navLabel>
    <content src="chapter1.xhtml"/>
    <navPoint id="p1-1" playOrder="2">
      <navLabel><text>第一章</text></navLabel>
      <content src="chapter1.xhtml#s1"/>
    </navPoint>
    <navPoint id="p1-2" playOrder="3">
      <navLabel><text>第二章</text></navLabel>
      <content src="chapter2.xhtml"/>
    </navPoint>
  </navPoint>
</navMap></ncx>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/toc.ncx" to ncx),
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val toc = (parsed as EpubPackageParser.ParseResult.Success).book.toc
            assertEquals(listOf("第一部", "第一章", "第二章"), toc.map { it.title })
            assertEquals(listOf(0, 1, 1), toc.map { it.level })
        } finally {
            file.delete()
        }
    }

    @Test
    fun sameFileMultipleAnchorsAndFallbackANamePreserved() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>多锚点</title></head>
<body>
<p id="a1">第一节开头。</p>
<p>中间段落。</p>
<p><a name="a2"></a>第二节开头。</p>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val a1 = ch.blocks.firstOrNull { "a1" in it.anchorIds }
            val a2 = ch.blocks.firstOrNull { "a2" in it.anchorIds }
            assertNotNull(a1)
            assertNotNull(a2)
            assertTrue("a2 offset should follow a1", a2!!.charOffset > a1!!.charOffset)
        } finally {
            file.delete()
        }
    }

    @Test
    fun paginationDoesNotTruncateVeryLongChapter() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val longText = "这是一句用于超长章节分页测试的正文。".repeat(20)
        val blocks = (0 until 210).map { i ->
            EpubBlock.Paragraph(id = "p$i", text = longText, charOffset = i * longText.codePointCount(0, longText.length))
        }
        val space = ConstraintSpace(
            widthPx = 120f,
            heightPx = 120f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val table = engine.paginateChapter(0, blocks, space)
        assertTrue("Expected > 2000 pages without truncation, got ${table.pages.size}", table.pages.size > 2000)
    }

    @Test
    fun englishWordBoundaryIsPreservedWhenWrapping() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val blocks = listOf(
            EpubBlock.Paragraph(
                id = "en1",
                text = "Reading typography internationalization improves readability significantly.",
                charOffset = 0
            )
        )
        val space = ConstraintSpace(
            widthPx = 190f,
            heightPx = 600f,
            density = 1f,
            fontSizePx = 16f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val result = engine.layout(0, blocks, space)
        val lines = result.items.filterIsInstance<DrawItem.TextItem>().map { it.text.trimEnd() }
        assertTrue(lines.size >= 2)
        // Words like "typography" and "readability" should not be split mid-word
        assertTrue(lines.none { it.endsWith("typo") || it.endsWith("reada") })
    }

    @Test
    fun anchorOffsetDoesNotDriftAcrossViewportAndFontRelayout() = runBlocking {
        val file = createEpub(
            chapter1Override = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body><h1>第一章</h1><p>${"这是一段用来验证反复重排时锚点不往前漂移的测试文字😀。".repeat(30)}</p></body></html>"""
        )
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val targetOffset = 123
            session.goTo(Locator("chapter-0", targetOffset, 0.2f), userInitiated = false)
            assertEquals(targetOffset, session.position.value.locator.charOffset)

            // Simulate repeated viewport & font changes (20 cycles)
            for (i in 0 until 20) {
                session.updateViewport(
                    widthPx = if (i % 2 == 0) 600f else 900f,
                    heightPx = if (i % 2 == 0) 1000f else 1200f,
                    density = 2f,
                    isDual = false
                )
                session.apply(ReaderPreferences(fontSizeSp = (16 + (i % 5) * 2).toFloat()))
            }
            assertEquals(targetOffset, session.position.value.locator.charOffset)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesTableWithHeaderAndColspan() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>表格</title></head>
<body>
<table>
  <caption>数据表</caption>
  <thead><tr><th colspan="2">标题栏</th></tr></thead>
  <tbody><tr><td>甲</td><td>乙</td></tr></tbody>
</table>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val table = ch.blocks.filterIsInstance<EpubBlock.Table>().firstOrNull()
            assertNotNull(table)
            assertEquals("数据表", table!!.caption)
            assertEquals(2, table.rows.size)
            assertTrue(table.rows[0].cells[0].isHeader)
            assertEquals(2, table.rows[0].cells[0].colspan)
            assertEquals("甲", table.rows[1].cells[0].text)
            assertEquals("乙", table.rows[1].cells[1].text)
        } finally {
            file.delete()
        }
    }

    @Test
    fun malformedBrInsideBoldPreservesBoldSpanAfterBreak() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>容错</title></head>
<body><p><b>前半段<br>后半段</b>普通文本</p></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
            assertTrue(para.text.contains("前半段"))
            assertTrue(para.text.contains("后半段"))
            val afterIdx = para.text.indexOf("后半段")
            assertTrue(para.spans.any { it.bold && afterIdx in it.start until it.end })
        } finally {
            file.delete()
        }
    }

    @Test
    fun cssInheritanceAndInlineClassApplyFromWrapperDiv() {
        val css = """
            div.wrapper { color: #ff0000; font-size: 1.25em; }
            span.hi { background-color: rgba(255, 235, 59, 0.8); font-weight: bold; }
        """
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">样式书</dc:title></metadata>
<manifest>
<item id="css" href="style.css" media-type="text/css"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/></spine></package>"""
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>样式</title><link rel="stylesheet" href="style.css"/></head>
<body><div class="wrapper"><p>普通<span class="hi">重点</span>文字</p></div></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/style.css" to css),
            chapter1Override = chapter1,
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val para = ch.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
            assertEquals(0xFFFF0000L, para.style.colorArgb)
            assertEquals(1.25f, para.style.fontSizeScale, 0.01f)
            assertTrue(para.spans.any { it.bold && it.backgroundArgb != null })
        } finally {
            file.delete()
        }
    }

    @Test
    fun tablePaginationMakesForwardProgressOnTallTable() {
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val rows = (1..30).map { i ->
            EpubTableRow(
                cells = listOf(
                    EpubTableCell(text = "第 $i 行左列较长文本内容", isHeader = i == 1),
                    EpubTableCell(text = "第 $i 行右列说明", isHeader = i == 1)
                )
            )
        }
        val blocks = listOf(
            EpubBlock.Table(id = "t1", caption = "长表格测试", rows = rows, charOffset = 0)
        )
        val space = ConstraintSpace(
            widthPx = 280f,
            heightPx = 180f,
            density = 1f,
            fontSizePx = 16f,
            lineHeightMultiplier = 1.5f,
            themeFgArgb = 0xFF1F1F1FL,
            themeBgArgb = 0xFFFFFFFFL
        )
        val table = engine.paginateChapter(0, blocks, space)
        assertTrue("Expected tall table to span multiple pages, got ${table.pages.size}", table.pages.size >= 3)
        assertTrue(table.pages.all { it.items.isNotEmpty() })
    }


    @Test
    fun parsesEpub3OpfWithMetaModifiedWithoutError() {
        val opf = """<?xml version="1.0" encoding="utf-8"?>
<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="uid">
  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
    <dc:identifier id="uid">urn:uuid:12345678-1234-1234-1234-123456789012</dc:identifier>
    <dc:title>EPUB3 元数据测试</dc:title>
    <dc:language>zh</dc:language>
    <meta property="dcterms:modified">2024-01-01T00:00:00Z</meta>
  </metadata>
  <manifest>
    <item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml" properties="nav"/>
  </manifest>
  <spine><itemref idref="c1"/></spine>
</package>"""
        val file = createEpub(opfOverride = opf)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue("Expected EPUB3 OPF with <meta property=dcterms:modified> to parse cleanly", parsed is EpubPackageParser.ParseResult.Success)
            val book = (parsed as EpubPackageParser.ParseResult.Success).book
            assertEquals("EPUB3 元数据测试", book.metadata.title)
        } finally {
            file.delete()
        }
    }

    @Test
    fun parsesTableCellContainingParagraphWithoutLosingText() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>单元格段落</title></head>
<body>
<table>
  <tr><td><p>第一段文字</p><p>第二段文字</p></td><td rowspan="2">合并行</td></tr>
  <tr><td>普通单元格</td></tr>
</table>
</body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val table = ch.blocks.filterIsInstance<EpubBlock.Table>().firstOrNull()
            assertNotNull(table)
            val cell = table!!.rows[0].cells[0]
            assertTrue("Expected cell text to contain 第一段文字, got: ${cell.text}", cell.text.contains("第一段文字"))
            assertTrue("Expected cell text to contain 第二段文字, got: ${cell.text}", cell.text.contains("第二段文字"))
            assertEquals(2, table.rows[0].cells[1].rowspan)
        } finally {
            file.delete()
        }
    }

    @Test
    fun codePointIndexRoundTripsSurrogatePairsInLogTime() {
        val text = "甲😀乙𠀀丙🚀丁"
        val index = CodePointIndex(text)
        assertEquals(7, index.totalCodePoints)
        assertEquals('甲', text[index.codePointToUtf16(0)])
        assertEquals('乙', text[index.codePointToUtf16(2)])
        assertEquals('丙', text[index.codePointToUtf16(4)])
        assertEquals('丁', text[index.codePointToUtf16(6)])
        assertEquals(4, index.utf16ToCodePoint(index.codePointToUtf16(4)))
        assertEquals(7, index.utf16ToCodePoint(text.length))
    }

    @Test
    fun readerPaletteResolvesSystemDarkAndPreservesReadableColors() {
        assertEquals(3, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 0, isSystemDark = true))
        assertEquals(1, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 0, isSystemDark = false))
        assertEquals(1, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 1, isSystemDark = true))
        assertEquals(3, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 0, darkModeSetting = 2, isSystemDark = false))
        assertEquals(2, ReaderPalette.resolveEffectiveThemeIndex(readerThemeIndex = 2, darkModeSetting = 2, isSystemDark = true))

        // White text on dark background already passes 4.5:1 and must be preserved verbatim
        val white = 0xFFFFFFFFL
        val darkBg = 0xFF121212L
        assertEquals(white, ReaderPalette.adaptForContrast(white, 0xFFE3E3E3L, darkBg))

        // Dark gray text on dark background is adjusted until contrast >= 4.5:1
        val adjusted = ReaderPalette.adaptForContrast(0xFF222222L, 0xFFE3E3E3L, darkBg)
        val ratio = ReaderPalette.contrastRatio(
            ReaderPalette.relativeLuminance(adjusted),
            ReaderPalette.relativeLuminance(darkBg)
        )
        assertTrue("Expected adjusted contrast >= 4.5, got $ratio", ratio >= 4.5)
    }

    @Test
    fun cssLexerHandlesCharsetImportsMediaAndDropsUnsupportedPseudoClasses() {
        val css = """
            @charset "utf-8";
            @import url("sub.css");
            @media print { p { color: #00ff00; } }
            p:hover { color: #ff0000; }
            p.lead::first-line { font-weight: bold; }
            p.ok { color: #123456; }
        """
        val sheet = CssStylesheet.parse(listOf(css))
        assertEquals(listOf("sub.css"), sheet.imports)
        assertTrue("Print-only rule should be skipped", sheet.rules.none { r -> r.declarations.any { it.value.equals("#00ff00", true) } })
        assertTrue("Unsupported :hover selector should be dropped", sheet.rules.none { r -> r.declarations.any { it.value.equals("#ff0000", true) } })
        assertTrue("Unsupported ::first-line selector should be dropped", sheet.rules.none { r -> r.declarations.any { it.key == "font-weight" } })
        assertTrue("Valid rule should be preserved", sheet.rules.any { r -> r.declarations.any { it.value == "#123456" } })
    }

    @Test
    fun listItemContainingParagraphPreservesListMarker() {
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>列表</title></head>
<body><ul><li><p>第一项内容</p><p>第一项续段</p></li></ul></body></html>"""
        val file = createEpub(chapter1Override = chapter1)
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val listItem = ch.blocks.filterIsInstance<EpubBlock.ListItem>().firstOrNull()
            assertNotNull("Expected first li>p to emit EpubBlock.ListItem", listItem)
            assertTrue(listItem!!.marker.isNotBlank())
            assertTrue(listItem.text.contains("第一项内容"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun headingKeepsDefaultScaleWhenBodySetsFontSize() {
        val css = "body { font-size: 16px; }"
        val opf = """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">标题层级</dc:title></metadata>
<manifest>
<item id="css" href="style.css" media-type="text/css"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/></spine></package>"""
        val chapter1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>标题</title><link rel="stylesheet" href="style.css"/></head>
<body><h1>大标题</h1><p>正文内容</p></body></html>"""
        val file = createEpub(
            extraEntries = mapOf("OEBPS/style.css" to css),
            chapter1Override = chapter1,
            opfOverride = opf
        )
        try {
            val parsed = EpubPackageParser.parse(file)
            assertTrue(parsed is EpubPackageParser.ParseResult.Success)
            val ch = (parsed as EpubPackageParser.ParseResult.Success).book.chapters.first()
            val heading = ch.blocks.filterIsInstance<EpubBlock.Heading>().first()
            assertTrue("Expected h1 to stay larger than body text, got scale=${heading.style.fontSizeScale}",
                heading.style.fontSizeScale > 1.2f)
        } finally {
            file.delete()
        }
    }

    @Test
    fun suspendingGoToReturnsNavResultArrived() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val nav = session.goTo(Locator("chapter-1", 0, 0f))
            assertTrue(nav is NavResult.Arrived)
            assertEquals("chapter-1", (nav as NavResult.Arrived).position.locator.chapterId)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun progressHasAStableEstimateBeforeChapterTextIsLoaded() = runBlocking {
        val file = createEpub()
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file)
            assertTrue(result is OpenResult.Success)
            val session = (result as OpenResult.Success).session
            val nav = session.goTo(Locator("chapter-1", 0, 0f))
            assertTrue(nav is NavResult.Arrived)
            val progress = (nav as NavResult.Arrived).position.progress
            assertTrue(progress > 0f)
            assertTrue(progress < 1f)
            session.close()
        } finally {
            file.delete()
        }
    }

    @Test
    fun progressUsesBodyTextLengthsWhenChapterLengthsAreKnown() {
        val index = ReadingProgressIndex(longArrayOf(1_000L, 1_000L))
        index.recordTextLength(0, 100)

        assertEquals(0.5f, index.progress(1, 0), 0.0001f)

        index.recordTextLength(1, 900)

        assertEquals(0.1f, index.progress(1, 0), 0.0001f)
        assertEquals(0.55f, index.progress(1, 450), 0.0001f)
    }

    private fun createEpub(
        extraEntries: Map<String, String> = emptyMap(),
        chapter1Override: String? = null,
        opfOverride: String? = null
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
                opfOverride ?: """<?xml version="1.0"?>
<package><metadata><dc:title xmlns:dc="http://purl.org/dc/elements/1.1/">测试书</dc:title></metadata>
<manifest>
<item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
<item id="c1" href="chapter1.xhtml" media-type="application/xhtml+xml"/>
<item id="c2" href="chapter2.xhtml" media-type="application/xhtml+xml"/>
</manifest>
<spine><itemref idref="c1"/><itemref idref="c2"/></spine></package>"""
            )
            put(
                "OEBPS/nav.xhtml",
                """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><nav epub:type="toc"><ol><li><a href="chapter1.xhtml">第一章</a></li><li><a href="chapter2.xhtml">第二章</a></li></ol></nav></body>
</html>"""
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

    @Test
    fun stylePolicyNormalizesAndCompressesFontScales() {
        assertEquals(0.75f, StylePolicy.displayScale(0.5f, 1.0f), 0.001f)
        assertEquals(1.2f, StylePolicy.displayScale(1.2f, 1.0f), 0.001f)
        assertEquals(1.4125f, StylePolicy.displayScale(1.45f, 1.0f), 0.001f)
        assertEquals(1.55f, StylePolicy.displayScale(2.0f, 1.0f), 0.001f)
        assertEquals(1.6f, StylePolicy.displayScale(2.8f, 1.0f), 0.001f)
        assertEquals(1.0f, StylePolicy.displayScale(0.8f, 0.8f), 0.001f)
    }

    @Test
    fun stylePolicyNearBlackAndMarginClamps() {
        assertTrue(StylePolicy.isNearBlack(0xFF000000L))
        assertTrue(StylePolicy.isNearBlack(0xFF333333L))
        assertFalse(StylePolicy.isNearBlack(0xFF0B57D0L))
        val (l, r) = StylePolicy.clampHorizontalMargins(120f, 120f, 400f)
        assertEquals(100f, l + r, 0.01f)
        val v = StylePolicy.clampVerticalMargin(200f, 16f, 600f)
        assertEquals(32f, v, 0.01f)
    }

    @Test
    fun darkThemeAdaptsLightBackgroundInsteadOfDroppingIt() {
        val adaptedBg = ReaderPalette.DARK.adaptBackgroundForTheme(0xFFF5F5F5L)
        val bgAlpha = (adaptedBg ushr 24) and 0xFFL
        assertTrue("Adapted background must remain visible in dark theme", bgAlpha >= 0xE0L)
        val fg = ReaderPalette.DARK.resolve(InkColor.Book(0xFF111111L, on = 0xFFF5F5F5L), isForeground = true)
        val contrast = ReaderPalette.contrastRatio(
            ReaderPalette.relativeLuminance(fg.toLong() and 0xFFFFFFFFL),
            ReaderPalette.relativeLuminance(adaptedBg)
        )
        assertTrue("Dark theme fg/bg contrast should be >= 4.5, got $contrast", contrast >= 4.5)
    }

    @Test
    fun duplicatedLeadingLinkedTocIsRemovedButBodyIsKept() {
        val heading = EpubBlock.Heading(id = "toc-title", level = 1, text = "Contents", charOffset = 0)
        var offset = heading.codePointLength
        val rows = (1..5).map { index ->
            val text = "Chapter $index"
            EpubBlock.Paragraph(
                id = "toc-$index",
                text = text,
                spans = listOf(InlineSpan(start = 0, end = text.length, href = "chapter$index.xhtml")),
                charOffset = offset
            ).also { offset += it.codePointLength }
        }
        val blocks = listOf(heading) + rows + EpubBlock.Paragraph(id = "body", text = "Actual body", charOffset = offset)
        val stripped = ChapterXhtmlParser.stripLeadingToc(blocks)
        assertEquals(listOf("Actual body"), stripped.map { it.plainText })
        assertEquals(0, stripped.first().charOffset)
    }

    @Test
    fun semanticTocNavigationIsNotRenderedInsideChapterBody() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><nav epub:type="toc"><ol><li><a href="chapter1.xhtml">Contents entry</a></li></ol></nav>
<p>Actual chapter text</p></body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        assertTrue(parsed.blocks.any { it.plainText == "Actual chapter text" })
        assertTrue(parsed.blocks.none { it.plainText.contains("Contents entry") })
    }

    @Test
    fun inlineIconImageIsKeptInsideParagraphText() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p>Before <img class="icon" src="icon.png" width="20" height="20" alt="icon"/> after</p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { "OEBPS/icon.png" }
        )
        val paragraph = parsed.blocks.filterIsInstance<EpubBlock.Paragraph>().first()
        assertTrue(paragraph.text.contains('\uFFFC'))
        val iconSpan = paragraph.spans.firstOrNull { it.inlineImagePath == "OEBPS/icon.png" }
        assertNotNull(iconSpan)
        assertEquals(1.25f, iconSpan!!.imageWidthEm ?: 0f, 0.01f)
        assertEquals(1.25f, iconSpan.imageHeightEm ?: 0f, 0.01f)
    }

    @Test
    fun footnoteTextUsesRelativeBodyTypographyScale() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<body><aside id="fn1" epub:type="footnote"><p>Footnote content</p></aside><p>Body content</p></body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        val footnote = parsed.footnotes["fn1"]?.firstOrNull() as? EpubBlock.Paragraph
        assertNotNull(footnote)
        assertEquals(StylePolicy.FOOTNOTE_SCALE, footnote!!.style.fontSizeScale, 0.01f)
    }

    @Test
    fun titleClassIsRecognizedAsSemanticHeading() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p class="chapter-title">A chapter title</p><p>Body text</p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(
            xhtml = xhtml,
            chapterBase = "OEBPS",
            chapterIndex = 0,
            stylesheet = CssStylesheet(),
            readCss = { null },
            resolveImagePath = { null }
        )
        val heading = parsed.blocks.firstOrNull() as? EpubBlock.Heading
        assertNotNull(heading)
        assertEquals(2, heading!!.level)
    }

    @Test
    fun semanticHeadingUsesStandardBodyRelativeScale() {
        val heading = EpubBlock.Heading(id = "h1", level = 1, text = "Chapter")
        val resolved = StylePolicy.apply(heading.style, heading, BookContext())
        assertEquals(StylePolicy.HEADING_1_SCALE, resolved.fontSizeScale, 0.01f)
        val body = EpubBlock.Paragraph(id = "p1", text = "Body")
        assertEquals(1f, StylePolicy.apply(body.style, body, BookContext()).fontSizeScale, 0.01f)
    }

    @Test
    fun inlineFontSizeIsNotDoubleMultiplied() {
        val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><body>
<p style="font-size:1.25em"><b>粗体字</b></p>
</body></html>"""
        val parsed = ChapterXhtmlParser.parse(xhtml = xhtml, chapterBase = "OEBPS", chapterIndex = 0, stylesheet = CssStylesheet(), readCss = { null }, resolveImagePath = { null })
        val p = parsed.blocks.first() as EpubBlock.Paragraph
        assertEquals(1.25f, p.style.fontSizeScale, 0.01f)
        val boldSpan = p.spans.firstOrNull { it.bold }
        assertNotNull(boldSpan)
        assertEquals(1.0f, boldSpan!!.fontScale, 0.01f)
    }

    @Test
    fun longContainerBoxPaginatesPastThreePagesWithoutTruncation() {
        val children = (1..200).map { i ->
            EpubBlock.Paragraph(
                id = "c-p-$i",
                text = "第${i}段：这是一段用于测试长容器跨页分页不会被截断的正文内容。",
                charOffset = i * 30,
                style = BlockStyle()
            )
        }
        val container = EpubBlock.ContainerBox(
            id = "long-box",
            children = children,
            charOffset = 0,
            style = BlockStyle(backgroundColorArgb = 0xFFF2F2F2L, paddingTopEm = 0.5f, paddingBottomEm = 0.5f)
        )
        val engine = EpubLayoutEngine(JvmFallbackTextShaper())
        val space = ConstraintSpace(
            widthPx = 360f,
            heightPx = 560f,
            density = 1f,
            fontSizePx = 18f,
            lineHeightMultiplier = 1.6f
        )
        val table = engine.paginateChapter(0, listOf(container), space)
        assertTrue("Expected > 3 pages for 200-paragraph ContainerBox, got ${table.pages.size}", table.pages.size > 3)
        val lastPageText = table.pages.last().items
            .filterIsInstance<DrawItem.TextItem>()
            .joinToString("") { it.text }
        assertTrue("Last page should contain paragraph 200, got: $lastPageText", lastPageText.contains("第200段"))
    }

    @Test
    fun locatorFallbackPrefersTextSnippetThenFragmentThenProgression() = runBlocking {
        val ch1 = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>第一章</title></head>
<body>
<h1>第一章</h1>
<p id="sec-a">前面新增了若干文字用于模拟新版书籍偏移漂移。</p>
<p id="sec-b">这里是目标定位句子的核心内容。</p>
<p id="sec-c">结尾段落。</p>
</body></html>"""
        val file = createEpub(chapter1Override = ch1)
        try {
            val result = RealReaderEngine { JvmFallbackTextShaper() }.open(file) as OpenResult.Success
            val session = result.session
            session.updateViewport(widthPx = 360f, heightPx = 640f, density = 1f, isDual = false)

            // 1) Text snippet matches even when charOffset shifted and fragment points elsewhere
            val textTarget = Locator(
                chapterId = "chapter-0",
                charOffset = 0,
                progression = 0.1f,
                href = "OEBPS/chapter1.xhtml",
                after = "这里是目标定位句子",
                fragment = "sec-c"
            )
            val nav1 = session.goTo(textTarget)
            assertTrue(nav1 is NavResult.Arrived)
            assertTrue((nav1 as NavResult.Arrived).position.locator.after.contains("这里是目标定位句子"))

            // 2) Missing snippet falls back to HTML ID fragment
            val fragTarget = Locator(
                chapterId = "chapter-0",
                charOffset = 0,
                progression = 0.9f,
                href = "OEBPS/chapter1.xhtml",
                after = "不存在的片段文本",
                fragment = "sec-c"
            )
            val nav2 = session.goTo(fragTarget)
            assertTrue(nav2 is NavResult.Arrived)
            assertTrue((nav2 as NavResult.Arrived).position.locator.after.contains("结尾段落"))

            session.close()
        } finally {
            file.delete()
        }
    }
}
```

<a id="appsrctestjavacomyuedureaderenginesyncmergeandstoretestkt"></a>
## 62. `app/src/test/java/com/yuedu/reader/engine/SyncMergeAndStoreTest.kt`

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
            deletedBookHashes = mapOf("del-book-1" to 5000L),
            webDavEtag = "\"etag-123\""
        )
        val json = LocalStore.serializeStateJson(original)
        val restored = LocalStore.parseStateJson(json)
        assertTrue(restored is StoreLoadResult.Success)
        val state = (restored as StoreLoadResult.Success).state
        assertEquals(1, state.books.size)
        assertNull(state.books.first().filePath)
        assertEquals(setOf("del-note-1"), state.deletedNoteIds)
        assertEquals(mapOf("del-book-1" to 5000L), state.deletedBookHashes)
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
            deletedBookHashes = mapOf("sha-del" to 10000L)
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

    @Test
    fun mergeSnapshotsAllowsReimportAfterDeletion() {
        val local = SyncSnapshot(
            books = listOf(
                SyncBookItem("sha-reimport", "sha-reimport", "重导书", "", "", "", "sha-reimport.epub", 0, BookReadingStatus.UNREAD, null, updatedAt = 5000L, addedAt = 5000L)
            ),
            deletedBookHashes = mapOf("sha-reimport" to 2000L)
        )
        val remote = SyncSnapshot(
            books = emptyList(),
            deletedBookHashes = mapOf("sha-reimport" to 2000L)
        )
        val merged = SyncMergeEngine.mergeSnapshots(local, remote)
        assertEquals(1, merged.books.size)
        assertEquals("sha-reimport", merged.books.first().sha256)
    }

    @Test
    fun parseStateJsonMigratesLegacyDeletedBookHashesArray() {
        val legacyJson = """{"schemaVersion":2,"books":[],"notes":[],"deletedNoteIds":[],"deletedBookHashes":["old-hash"]}"""
        val result = LocalStore.parseStateJson(legacyJson)
        assertTrue(result is StoreLoadResult.Success)
        val state = (result as StoreLoadResult.Success).state
        assertEquals(mapOf("old-hash" to 0L), state.deletedBookHashes)
    }

    @Test
    fun threeWayMergeDoesNotDuplicateSingleSideEdit() {
        val original = com.yuedu.reader.data.ThoughtNote(
            id = "n1",
            bookId = "b1",
            time = "2027-01-01",
            quoteText = "原文",
            noteText = "初版",
            updatedAt = 100L
        )
        val baseHash = original.contentHash()
        val localEdited = original.copy(
            noteText = "修改后",
            updatedAt = 200L,
            baseContentHash = baseHash
        )
        val remoteOld = original.copy(baseContentHash = baseHash)
        val merged = SyncMergeEngine.mergeSnapshots(
            SyncSnapshot(notes = listOf(localEdited)),
            SyncSnapshot(notes = listOf(remoteOld))
        )
        assertEquals(1, merged.notes.size)
        assertEquals("修改后", merged.notes.first().noteText)
    }

    @Test
    fun newlyImportedUnreadBookDoesNotOverwriteCloudProgress() {
        val cloudBook = SyncBookItem(
            id = "sha-1", sha256 = "sha-1", title = "书", author = "作者",
            description = "", sizeText = "1MB", remoteFileName = "sha-1.epub",
            progressPct = 65, status = com.yuedu.reader.data.BookReadingStatus.IN_PROGRESS,
            locator = null, updatedAt = 1000L, addedAt = 1000L, progressUpdatedAt = 1000L
        )
        val freshImport = cloudBook.copy(
            progressPct = 0, status = com.yuedu.reader.data.BookReadingStatus.UNREAD,
            updatedAt = 5000L, addedAt = 5000L, progressUpdatedAt = 0L
        )
        val merged = SyncMergeEngine.mergeSnapshots(
            SyncSnapshot(books = listOf(freshImport)),
            SyncSnapshot(books = listOf(cloudBook))
        )
        assertEquals(1, merged.books.size)
        assertEquals(65, merged.books.first().progressPct)
    }

    @Test
    fun stateRoundTripPreservesBaseContentHashProgressTimestampAndSyncHashes() {
        val book = Book(
            id = "sha-sync-1",
            title = "同步测试书",
            author = "作者",
            status = BookReadingStatus.IN_PROGRESS,
            progressPct = 42,
            sizeText = "1.5 MB",
            description = "",
            isDownloaded = true,
            sha256 = "sha-sync-1",
            addedAt = 1000L,
            updatedAt = 2000L,
            progressUpdatedAt = 1800L
        )
        val note = ThoughtNote(
            id = "note-base-1",
            bookId = "sha-sync-1",
            time = "2027-01-01",
            quoteText = "引文",
            noteText = "批注",
            updatedAt = 2500L,
            baseContentHash = "0123456789abcdef"
        )
        val original = PersistedAppState(
            books = listOf(
                PersistedBookRecord(
                    book = book,
                    filePath = "/tmp/book.epub",
                    sha256 = "sha-sync-1",
                    addedAt = 1000L,
                    updatedAt = 2000L,
                    progressUpdatedAt = 1800L
                )
            ),
            notes = listOf(note),
            uploadedBookHashes = setOf("sha-sync-1"),
            deletedRemoteBookHashes = setOf("sha-old-del")
        )
        val json = LocalStore.serializeStateJson(original)
        val restored = LocalStore.parseStateJson(json) as StoreLoadResult.Success
        assertEquals("0123456789abcdef", restored.state.notes.first().baseContentHash)
        assertEquals(1800L, restored.state.books.first().progressUpdatedAt)
        assertEquals(1800L, restored.state.books.first().book.progressUpdatedAt)
        assertEquals(setOf("sha-sync-1"), restored.state.uploadedBookHashes)
        assertEquals(setOf("sha-old-del"), restored.state.deletedRemoteBookHashes)
    }
}
```

<a id="appsrctestjavacomyuedureaderenginewebdavsyncenginetestkt"></a>
## 63. `app/src/test/java/com/yuedu/reader/engine/WebDavSyncEngineTest.kt`

```kotlin
package com.yuedu.reader.engine

import com.yuedu.reader.R
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WebDavSyncEngineTest {
    private lateinit var server: MockWebServer
    private lateinit var engine: WebDavSyncEngine

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        engine = WebDavSyncEngine(requireHttps = false)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun testWebDavAccepts207MultiStatus() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(207)
                .setBody("<multistatus xmlns=\"DAV:\"/>")
        )
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isSuccess)
    }

    @Test
    fun testWebDavMaps401ToInvalidCredentials() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "wrong")
        assertTrue(result.isFailure)
        val err = result.exceptionOrNull() as? LocalizedEngineException
        assertEquals(R.string.error_credentials_invalid, err?.messageRes)
    }

    @Test
    fun testWebDavMaps404ToInvalidPath() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(404))
        val url = server.url("/missing").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isFailure)
        val err = result.exceptionOrNull() as? LocalizedEngineException
        assertEquals(R.string.error_webdav_path_invalid, err?.messageRes)
    }

    @Test
    fun testWebDavFollows301RedirectTo207() = runBlocking {
        val targetUrl = server.url("/dav/").toString()
        server.enqueue(
            MockResponse()
                .setResponseCode(301)
                .setHeader("Location", targetUrl)
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(207)
                .setBody("<multistatus xmlns=\"DAV:\"/>")
        )
        val url = server.url("/dav").toString()
        val result = engine.testWebDav(url, "alice", "secret")
        assertTrue(result.isSuccess)
        assertEquals(2, server.requestCount)
    }

    @Test
    fun syncSnapshotOmitsWeakEtagFromIfMatch() = runBlocking {
        // MKCOL yuedu, MKCOL yuedu/books
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        // GET returns weak ETag W/"weak-1"
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("ETag", "W/\"weak-1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        // PUT succeeds
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("ETag", "W/\"weak-2\"")
        )
        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "W/\"old\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
        // Drain MKCOL + GET + PUT and inspect PUT headers
        repeat(3) { server.takeRequest() }
        val putReq = server.takeRequest()
        assertEquals("PUT", putReq.method)
        assertEquals(null, putReq.getHeader("If-Match"))
    }

    @Test
    fun syncSnapshotDoesNotSendStaleEtagWhenRemoteIs404() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(404))
        server.enqueue(MockResponse().setResponseCode(201).setHeader("ETag", "\"new-1\""))

        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "\"stale-etag\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
        repeat(3) { server.takeRequest() }
        val putReq = server.takeRequest()
        assertEquals("PUT", putReq.method)
        assertEquals(null, putReq.getHeader("If-Match"))
        assertEquals("*", putReq.getHeader("If-None-Match"))
    }

    @Test
    fun syncSnapshotFallsBackWithoutIfMatchWhenSameEtagReturns412() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(201))
        server.enqueue(MockResponse().setResponseCode(201))
        // Attempt 1: GET returns "v1", PUT with If-Match: "v1" returns 412
        server.enqueue(
            MockResponse().setResponseCode(200).setHeader("ETag", "\"v1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        server.enqueue(MockResponse().setResponseCode(412))
        // Attempt 2: GET still returns exact same "v1" -> backup PUT + fallback PUT without If-Match -> 200
        server.enqueue(
            MockResponse().setResponseCode(200).setHeader("ETag", "\"v1\"")
                .setBody("{\"schemaVersion\":3,\"updatedAt\":100,\"books\":[],\"notes\":[]}")
        )
        server.enqueue(MockResponse().setResponseCode(201)) // remote backup snapshot before fallback
        server.enqueue(MockResponse().setResponseCode(200).setHeader("ETag", "\"v2\""))

        val cfg = WebDavConfig(server.url("/dav").toString(), "alice", "secret")
        val res = engine.syncSnapshot(cfg, SyncSnapshot(), knownEtag = "\"v1\"", conflictTag = "【冲突保留】")
        assertTrue(res is WebDavSyncResult.Success)
    }

    @Test
    fun snapshotJsonRoundTripsProgressUpdatedAt() {
        val snap = SyncSnapshot(
            books = listOf(
                SyncBookItem(
                    id = "sha-p1",
                    sha256 = "sha-p1",
                    title = "进度测试书",
                    author = "作者",
                    description = "",
                    sizeText = "1MB",
                    remoteFileName = "sha-p1.epub",
                    progressPct = 37,
                    status = com.yuedu.reader.data.BookReadingStatus.IN_PROGRESS,
                    locator = null,
                    updatedAt = 5000L,
                    addedAt = 1000L,
                    progressUpdatedAt = 3200L
                )
            )
        )
        val json = WebDavSyncEngine.serializeSnapshot(snap)
        val parsed = WebDavSyncEngine.deserializeSnapshot(json)
        assertEquals(3200L, parsed.books.first().progressUpdatedAt)
    }
}
```

<a id="appsrctestjavacomyuedureaderuireadingreaderinteractionpolicytestkt"></a>
## 64. `app/src/test/java/com/yuedu/reader/ui/reading/ReaderInteractionPolicyTest.kt`

```kotlin
package com.yuedu.reader.ui.reading

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderInteractionPolicyTest {
    @Test
    fun userCanScrollWhenReaderIsIdle() {
        assertTrue(isReaderUserScrollEnabled(hasSelection = false, controlsVisible = false))
    }

    @Test
    fun selectionPreventsUserScrolling() {
        assertFalse(isReaderUserScrollEnabled(hasSelection = true, controlsVisible = false))
    }

    @Test
    fun visibleControlsPreventUserScrolling() {
        assertFalse(isReaderUserScrollEnabled(hasSelection = false, controlsVisible = true))
    }

    @Test
    fun draggingSelectionHandlePreventsPagerScrolling() {
        assertFalse(
            isReaderUserScrollEnabled(
                hasSelection = false,
                controlsVisible = false,
                isDraggingSelectionHandle = true
            )
        )
    }
}
```

<a id="buildgradlekts"></a>
## 65. `build.gradle.kts`

```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
```

<a id="gradlelibsversionstoml"></a>
## 66. `gradle/libs.versions.toml`

```toml
[versions]
agp = "9.5.3"
kotlin = "2.4.21"
gradle = "9.9.4"
compileSdk = "37"
minSdk = "26"
targetSdk = "36"
compose-bom = "2025.12.00"
material3 = "1.5.0"
material3-adaptive = "1.2.0"
navigation3 = "1.2.2"
activity = "1.13.1"
lifecycle = "2.10.0"
core-ktx = "1.18.0"
coroutines = "1.11.0"
okhttp = "5.5.1"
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
okhttp = { module = "com.squareup.okhttp3:okhttp", version.ref = "okhttp" }
okhttp-mockwebserver = { module = "com.squareup.okhttp3:mockwebserver", version.ref = "okhttp" }
junit = { module = "junit:junit", version.ref = "junit" }
org-json = { module = "org.json:json", version.ref = "org-json" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

<a id="gradleproperties"></a>
## 67. `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx3g -Dfile.encoding=UTF-8
org.gradle.caching=true
org.gradle.parallel=true
kotlin.code.style=official
kotlin.incremental=true
android.useAndroidX=true
android.nonTransitiveRClass=true
```

<a id="settingsgradlekts"></a>
## 68. `settings.gradle.kts`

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
