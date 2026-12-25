package com.jarvis.assistant.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.theme.JarvisTheme

@Composable
fun NotificationScreen(context: Context) {
    Box(
        modifier = Modifier.fillMaxSize().background(JarvisTheme.BACKGROUND_DARK),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Notifications Screen (Coming Soon)",
            color = JarvisTheme.ACCENT_CYAN,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
        )
    }
}