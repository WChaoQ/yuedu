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
