package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jarvis.assistant.ui.components.JarvisOrb
import com.jarvis.assistant.ui.theme.OrbMode
import com.jarvis.assistant.ui.theme.OrbSize
import com.jarvis.assistant.ui.theme.OrbState

/**
 * Main JARVIS screen: shows a microphone-permission prompt until the user
 * grants RECORD_AUDIO, then shows the animated orb and navigates to ChatScreen.
 */
@Composable
fun MainScreen(
    onWakeWordEnabled: () -> Unit,
    isPermissionGranted: Boolean,
    navigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Reactively observe permission state so the prompt disappears once granted,
    // then automatically load the main UI (ChatScreen).
    val showPermissionPrompt = !isPermissionGranted
    var hasNavigated by remember { mutableStateOf(false) }

    LaunchedEffect(isPermissionGranted) {
        if (isPermissionGranted && !hasNavigated) {
            hasNavigated = true
            navigateToChat()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (showPermissionPrompt) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Microphone Permission Required",
                    fontSize = 24.sp,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.padding(16.dp))
                Text(
                    text = "JARVIS needs microphone access for wake word detection",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
                Spacer(modifier = Modifier.padding(24.dp))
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
                mode = OrbMode.MODE_A,
                size = OrbSize.MEDIUM
            )
            Button(
                onClick = { navigateToChat() },
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Text(text = "Open Chat", fontSize = 18.sp)
            }
        }
    }
}
