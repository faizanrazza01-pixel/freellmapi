package com.jarvis.assistant.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jarvis.assistant.StartupDiagnostics
import com.jarvis.assistant.ui.screens.ChatScreen
import com.jarvis.assistant.ui.theme.JarvisMaterialTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                val app = application as com.jarvis.assistant.JarvisApp
                app.startWakeWordService(this)
            }
        }

    private val isPermissionGranted = mutableStateOf<Boolean>(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        StartupDiagnostics.recordEvent(StartupDiagnostics.EventType.ACTIVITY_ON_CREATE)
        super.onCreate(savedInstanceState)
        StartupDiagnostics.recordEvent(StartupDiagnostics.EventType.SET_CONTENT)
        // Initialize permission after Activity.attach() so checkSelfPermission() works
        isPermissionGranted.value = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        setContent {
            JarvisMaterialTheme {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = "main") {
                    composable("main") {
                        MainScreen(
                            onWakeWordEnabled = { checkAndRequestPermission() },
                            isPermissionGranted = isPermissionGranted.value,
                            navigateToChat = { navController.navigate("chat") },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    composable("chat") {
                        ChatScreen(
                            modifier = Modifier,
                            title = "Chat",
                            onSend = { text -> },
                            messages = emptyList(),
                            inputText = mutableStateOf("")
                        )
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermission() {
        StartupDiagnostics.recordEvent(StartupDiagnostics.EventType.PERMISSION_CHECK)
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            isPermissionGranted.value = true
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startWakeWordService() {
        StartupDiagnostics.recordEvent(StartupDiagnostics.EventType.WAKE_WORD_SERVICE_START)
        val app = application as com.jarvis.assistant.JarvisApp
        app.startWakeWordService(this)
    }
}
