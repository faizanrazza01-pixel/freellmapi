package com.jarvis.assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.local.room.entities.ChatMessageEntity
import com.jarvis.assistant.data.local.room.entities.ConversationEntity
import com.jarvis.assistant.data.repository.JarvisRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val repository: JarvisRepository) : ViewModel() {

    private val _selectedConversation = MutableStateFlow<ConversationEntity?>(null)
    val selectedConversation: StateFlow<ConversationEntity?> = _selectedConversation.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessageEntity>>(emptyList())
    val messages: StateFlow<List<ChatMessageEntity>> = _messages.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    fun selectConversation(conversation: ConversationEntity) {
        _selectedConversation.value = conversation
    }

    fun addMessage(message: ChatMessageEntity) {
        val updated = _messages.value.toMutableList()
        updated.add(message)
        _messages.value = updated
    }

    fun addInputText(text: String) {
        _inputText.value = text
    }

    fun clearInputText() {
        _inputText.value = ""
    }

    fun sendMessage(provider: String) {
        val text = _inputText.value.trim()
        if (text.isNotEmpty() && _selectedConversation.value != null) {
            // Add user message
            val userMessage = ChatMessageEntity(
                conversationId = _selectedConversation.value!!.id,
                role = "user",
                content = text,
            )
            addMessage(userMessage)
            clearInputText()

            // Send to backend and get response
            viewModelScope.launch {
                val response = repository.streamChat(_messages.value, provider)
                val assistantMessage = ChatMessageEntity(
                    conversationId = _selectedConversation.value!!.id,
                    role = "assistant",
                    content = response,
                )
                addMessage(assistantMessage)
            }
        }
    }
}
