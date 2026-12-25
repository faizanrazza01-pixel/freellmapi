package com.jarvis.assistant.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.ui.theme.JarvisTheme

/**
 * Chat message bubble — shows user or assistant messages with proper styling.
 */
@Composable
fun ChatBubble(
    message: String,
    role: String, // "user" or "assistant"
    modifier: Modifier = Modifier,
) {
    val isUserMessage = role == "user"
    val bubbleColor = if (isUserMessage) JarvisTheme.ACCENT_CYAN else JarvisTheme.BACKGROUND_CARD

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = if (isUserMessage) Alignment.End else Alignment.Start,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (isUserMessage) androidx.compose.foundation.layout.Arrangement.End else androidx.compose.foundation.layout.Arrangement.Start,
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(
                        if (isUserMessage) JarvisTheme.ACCENT_CYAN else JarvisTheme.ACCENT_BLUE,
                        CircleShape,
                    ),
                content = {
                    Text(
                        text = if (isUserMessage) "U" else "J",
                        color = Color.White,
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    )
                },
            )

            // Bubble with text
            Column(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .padding(top = 4.dp, bottom = 4.dp)
                    .background(bubbleColor, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .width(250.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = message,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = if (isUserMessage) Color.Black else JarvisTheme.TEXT_PRIMARY,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Simple chat message with role-specific styling.
 */
@Composable
fun MessageText(
    text: String,
    role: String,
    modifier: Modifier = Modifier,
) {
    val bubbleColor = if (role == "user") JarvisTheme.ACCENT_CYAN else JarvisTheme.BACKGROUND_CARD

    Text(
        text = text,
        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
        color = if (role == "user") Color.Black else JarvisTheme.TEXT_PRIMARY,
        modifier = modifier
            .background(bubbleColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .fillMaxWidth(),
    )
}
