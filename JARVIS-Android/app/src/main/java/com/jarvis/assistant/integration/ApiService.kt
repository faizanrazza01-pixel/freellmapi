package com.jarvis.assistant.integration

import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.jarvis.assistant.data.local.room.entities.ChatMessageEntity
import com.jarvis.assistant.domain.models.ChatMessage
import java.util.Map

class ApiService(
    private val client: OkHttpClient = OkHttpClient(),
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {

    private val unifiedUrl = "http://localhost:3001/v1"

    suspend fun streamChat(messages: List<ChatMessageEntity>, provider: String): String {
        val bodyJson = moshi.adapter(Map::class.java).toJson(
            mapOf("model" to provider, "messages" to messages.map {
                mapOf("role" to it.role, "content" to it.content)
            })
        )
        val requestBody = RequestBody.create(
            bodyJson,
            MediaType.get("application/json")!!
        )
        val request = Request.Builder()
            .url("$unifiedUrl/chat/completions")
            .post(requestBody)
            .build()
        try {
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful && response.body != null) {
                    return parseResponse(response.body.string())
                }
            }
        } catch (e: Exception) {
            // Return error message consistent with original behavior
        }
        return "Error: No response from AI"
    }

    suspend fun testConnection(provider: String): Boolean {
        val request = Request.Builder()
            .url("$unifiedUrl/models")
            .get()
            .build()
        return try {
            val response = client.newCall(request).execute()
            response.isSuccessful && response.body != null
        } catch (e: Exception) {
            false
        }
    }

    private fun parseResponse(json: String): String {
        return try {
            val response = moshi.adapter(FreeLLMAPIResponse::class.java).fromJson(json)
            val content = response?.choices?.firstOrNull()?.message?.content
            content ?: "Error: No response from AI"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    private fun requestBody(map: Map<String, Any>): RequestBody {
        return RequestBody.create(
            moshi.adapter(Map::class.java).toJson(map),
            MediaType.get("application/json")!!
        )
    }
}

// --- DTOs ---

data class FreeLLMAPIResponse(
    val choices: List<Choice> = emptyList()
)

data class Choice(
    val index: Int = 0,
    val message: Message = Message("", ""),
    @Json(name = "finish_reason")
    val finishReason: String? = null
)

data class Message(
    val role: String,
    val content: String
)