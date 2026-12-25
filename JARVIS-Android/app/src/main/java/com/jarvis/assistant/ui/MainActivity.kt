package com.jarvis.assistant.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.JarvisApp
import com.jarvis.assistant.ui.components.JarvisOrb
import com.jarvis.assistant.ui.theme.OrbState

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startWakeWordService()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainScreen(
                onWakeWordEnabled = { checkAndRequestPermission() },
                isPermissionGranted = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            )
        }
    }

    private fun checkAndRequestPermission() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startWakeWordService()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun startWakeWordService() {
        val app = application as JarvisApp
        app.startWakeWordService(this)
    }
}

@Composable
fun MainScreen(
    onWakeWordEnabled: () -> Unit,
    isPermissionGranted: Boolean
) {
    val (showPermissionPrompt, setShowPermissionPrompt) = remember { mutableStateOf(!isPermissionGranted) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (showPermissionPrompt) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Microphone Permission Required",
                    fontSize = 24.sp,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(16.dp))
                Text(
                    text = "JARVIS needs microphone access for wake word detection",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(24.dp))
                Button(
                    onClick = { onWakeWordEnabled() },
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Text(text = "Grant Permission", fontSize = 18.sp)
                }
            }
        } else {
            JarvisOrb(
                state = OrbState.IDLE,
                mode = com.jarvis.assistant.ui.theme.OrbMode.MODE_A,
                size = com.jarvis.assistant.ui.theme.OrbSize.MEDIUM
            )
        }
    }
}