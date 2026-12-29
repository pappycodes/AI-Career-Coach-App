package com.aicareercoach.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.aicareercoach.android.ui.feature.home.HomeScreen
import com.aicareercoach.android.ui.theme.CareerCoachTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CareerCoachTheme {
                HomeScreen()
            }
        }
    }
}
