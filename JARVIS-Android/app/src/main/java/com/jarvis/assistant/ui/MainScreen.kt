package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.jarvis.assistant.ui.theme.JarvisTheme
import com.jarvis.assistant.ui.components.JarvisOrb

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        JarvisOrb(
            state = com.jarvis.assistant.ui.theme.OrbState.IDLE,
            mode = com.jarvis.assistant.ui.theme.OrbMode.MODE_A,
            size = com.jarvis.assistant.ui.theme.OrbSize.MEDIUM
        )
    }
}