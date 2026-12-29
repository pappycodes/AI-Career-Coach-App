package com.aicareercoach.android

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.core.content.IntentCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.aicareercoach.android.ui.feature.home.CareerCoachApp
import com.aicareercoach.android.ui.feature.home.CareerSection
import com.aicareercoach.android.ui.theme.CareerCoachTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var sharedText by mutableStateOf<String?>(null)
    private var sharedUri by mutableStateOf<Uri?>(null)
    private var initialSection by mutableStateOf(CareerSection.HOME)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeIntent(intent)
        setContent {
            val viewModel: com.aicareercoach.android.ui.feature.home.OfflineCareerViewModel = hiltViewModel()
            val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
            CareerCoachTheme(darkTheme = darkTheme) {
                CareerCoachApp(sharedText, sharedUri, initialSection, viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeIntent(intent)
    }

    private fun consumeIntent(intent: Intent?) {
        if (intent == null) return
        sharedText = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        sharedUri = when (intent.action) {
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            Intent.ACTION_SEND_MULTIPLE -> IntentCompat
                .getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                ?.firstOrNull()
            Intent.ACTION_VIEW -> intent.data
            else -> null
        }
        initialSection = when (intent.action) {
            "com.aicareercoach.android.action.SCAN_JOB" -> CareerSection.VERIFY
            "com.aicareercoach.android.action.MOCK_INTERVIEW" -> CareerSection.INTERVIEW
            Intent.ACTION_SEND, Intent.ACTION_SEND_MULTIPLE, Intent.ACTION_VIEW -> CareerSection.VERIFY
            else -> CareerSection.HOME
        }
    }
}
