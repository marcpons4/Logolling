package com.marponlac.logolling

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.marponlac.logolling.ui.navigation.NavegacionLogolling
import com.marponlac.logolling.ui.theme.LogollingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LogollingTheme {
                NavegacionLogolling()
            }
        }
    }
}
