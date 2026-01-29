package com.jeremy.flauncher2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings // Resolved Reference
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.tv.material3.*
import com.jeremy.flauncher2.ui.HomeScreen
import com.jeremy.flauncher2.ui.SettingsScreen
import com.jeremy.flauncher2.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: LauncherViewModel = viewModel()
            var currentScreen by remember { mutableStateOf("home") }

            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        "settings" -> {
                            SettingsScreen(
                                vm = vm, 
                                onBack = { currentScreen = "home" } // Fix: Resolved missing onBack parameter
                            )
                        }
                        else -> {
                            HomeScreen(
                                vm = vm, 
                                onOpenSettings = { currentScreen = "settings" }
                            )
                        }
                    }
                }
            }
        }
    }
}
