package com.yuedu.reader

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.AlertDialog
import android.app.Application
import android.content.Intent
import android.os.Build
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local-only diagnostics. Reports stay in app-private storage and are never uploaded.
 */
object CrashDiagnostics {
    private const val DIRECTORY = "crash-diagnostics"
    private const val FILE_NAME = "latest-crash.txt"
    @Volatile private var installed = false

    private fun reportFile(application: Application): File =
        File(File(application.filesDir, DIRECTORY).apply { mkdirs() }, FILE_NAME)

    @Synchronized
    fun install(application: Application) {
        if (installed) return
        installed = true

        // Android may kill the process without invoking an uncaught-exception handler.
        // On the next launch, ask ActivityManager why the previous process exited.
        capturePreviousProcessExit(application)

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val runtime = Runtime.getRuntime()
                val used = runtime.totalMemory() - runtime.freeMemory()
                val writer = StringWriter()
                PrintWriter(writer).use { throwable.printStackTrace(it) }
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.US)
                    .format(Date())
                val report = buildString {
                    appendLine("Yuedu Reader crash report")
                    appendLine("Time: $timestamp")
                    appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
                    appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                    appendLine("Exit type: Uncaught Java/Kotlin exception")
                    appendLine("Thread: ${thread.name} (id=${thread.id})")
                    appendLine("Memory used: ${used / (1024 * 1024)} MiB")
                    appendLine("Heap allocated: ${runtime.totalMemory() / (1024 * 1024)} MiB")
                    appendLine("Heap max: ${runtime.maxMemory() / (1024 * 1024)} MiB")
                    appendLine()
                    appendLine("Stack trace:")
                    append(writer.toString())
                }
                reportFile(application).writeText(report)
            }
            previous?.uncaughtException(thread, throwable)
        }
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
                ApplicationExitInfo.REASON_LOW_MEMORY -> "LOW_MEMORY（系统因内存不足终止）"
                ApplicationExitInfo.REASON_CRASH -> "CRASH（Java 崩溃）"
                ApplicationExitInfo.REASON_CRASH_NATIVE -> "CRASH_NATIVE（Native 崩溃）"
                ApplicationExitInfo.REASON_ANR -> "ANR（应用无响应）"
                ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "EXCESSIVE_RESOURCE_USAGE（资源使用过量）"
                ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "INITIALIZATION_FAILURE（初始化失败）"
                ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "DEPENDENCY_DIED（依赖进程退出）"
                ApplicationExitInfo.REASON_SIGNALED -> "SIGNALED（进程收到终止信号）"
                else -> "OTHER（其他原因，code=${relevant.reason}）"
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
                appendLine("This report is based on Android's historical process-exit record. It may identify system kills that do not produce a Java stack trace.")
            }
            reportFile(application).writeText(report)
        }
    }

    fun showPreviousCrashIfPresent(activity: MainActivity) {
        val file = reportFile(activity.application)
        if (!file.isFile) return
        activity.window.decorView.post {
            if (activity.isFinishing || activity.isDestroyed) return@post
            AlertDialog.Builder(activity)
                .setTitle("检测到上次阅读器异常退出")
                .setMessage("已保存上次进程退出诊断报告（包含 Android 记录的退出原因）。分享给开发者可帮助定位闪退。")
                .setPositiveButton("分享诊断日志") { _, _ -> share(activity, file) }
                .setNegativeButton("稍后") { _, _ -> }
                .setNeutralButton("删除日志") { _, _ -> file.delete() }
                .show()
        }
    }

    private fun share(activity: MainActivity, file: File) {
        val text = runCatching { file.readText() }.getOrElse {
            "无法读取诊断日志：${it.javaClass.simpleName}: ${it.message}"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Yuedu Reader crash diagnostics")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        activity.startActivity(Intent.createChooser(intent, "分享崩溃诊断日志"))
    }
}
