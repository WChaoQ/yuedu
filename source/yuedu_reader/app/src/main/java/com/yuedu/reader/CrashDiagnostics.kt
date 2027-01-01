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
