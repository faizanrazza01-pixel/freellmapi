package com.jarvis.assistant.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.theme.JarvisTheme

@Composable
fun IntegrationsScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(JarvisTheme.BACKGROUND_DARK),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Integrations Screen (Coming Soon)",
            color = JarvisTheme.ACCENT_CYAN,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {
                // TODO: Implement app launching
                val context = LocalContext.current
                Toast.makeText(context, "Open App: Not implemented yet", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.padding(16.dp)
        )
    }
}