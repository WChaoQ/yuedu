package com.yuedu.reader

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
 * Local-only crash capture for diagnostic builds.
 *
 * The report is stored in app-private storage and is never uploaded automatically.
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

    fun showPreviousCrashIfPresent(activity: MainActivity) {
        val file = reportFile(activity.application)
        if (!file.isFile) return
        activity.window.decorView.post {
            if (activity.isFinishing || activity.isDestroyed) return@post
            AlertDialog.Builder(activity)
                .setTitle("检测到上次阅读器异常退出")
                .setMessage("已保存崩溃诊断日志。你可以分享给开发者协助定位问题。")
                .setPositiveButton("分享诊断日志") { _, _ -> share(activity, file) }
                .setNegativeButton("稍后") { _, _ -> }
                .setNeutralButton("删除日志") { _, _ -> file.delete() }
                .show()
        }
    }

    private fun share(activity: MainActivity, file: File) {
        val text = runCatching { file.readText() }.getOrElse {
            "无法读取崩溃日志：${it.javaClass.simpleName}: ${it.message}"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Yuedu Reader crash diagnostics")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        activity.startActivity(Intent.createChooser(intent, "分享崩溃诊断日志"))
    }
}
