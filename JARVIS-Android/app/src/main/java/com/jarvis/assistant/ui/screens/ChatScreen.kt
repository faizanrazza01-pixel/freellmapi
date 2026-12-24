package com.jarvis.assistant.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jarvis.assistant.data.local.room.entities.ChatMessageEntity
import com.jarvis.assistant.ui.components.ChatBubble
import com.jarvis.assistant.ui.theme.JarvisTheme

/**
 * Full-screen chat UI showing messages and input field.
 */
@Composable
fun ChatScreen(
    modifier: Modifier = Modifier,
    title: String = "Chat",
    onSend: (String) -> Unit,
    messages: List<ChatMessageEntity>,
    inputText: MutableState<String>,
) {
    var localInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = JarvisTheme.TEXT_PRIMARY,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp),
            )
        }

        // Message list
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (messages.isEmpty()) {
                Text(
                    text = "No messages yet. Start a conversation with JARVIS.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = JarvisTheme.TEXT_SECONDARY,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 48.dp),
                )
            } else {
                messages.forEach { message ->
                    ChatBubble(
                        message = message.content,
                        role = message.role,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Input area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TextField(
                value = localInput,
                onValueChange = { localInput = it; inputText.value = it },
                label = { Text("Type a message...") },
                modifier = Modifier.weight(1f),
            )

            IconButton(
                onClick = { onSend(localInput); localInput = ""; inputText.value = "" },
                modifier = Modifier.padding(4.dp),
            ) {
                Text("Send", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
