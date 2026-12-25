package com.jarvis.assistant.integration

import com.jarvis.assistant.data.local.room.entities.ChatMessageEntity
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.squareup.moshi.Types
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.MediaType.Companion.toMediaType

data class FreeLLMAPIResponse(
    @Json(name = "choices") val choices: List<Choice> = emptyList()
)

data class Choice(
    @Json(name = "index") val index: Int = 0,
    @Json(name = "message") val message: Message = Message("", ""),
    @Json(name = "finish_reason") val finishReason: String? = null
)

data class Message(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

class ApiService(
    private val client: OkHttpClient = OkHttpClient(),
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()
) {
    private val unifiedUrl = "http://localhost:3001/v1"

    suspend fun streamChat(
        messages: List<ChatMessageEntity>,
        provider: String
    ): String {
        val bodyJson = moshi.adapter(Map::class.java).toJson(
            mapOf(
                "model" to provider,
                "messages" to messages.map { entity ->
                    mapOf(
                        "role" to entity.role,
                        "content" to entity.content
                    )
                }
            )
        )

        val requestBody = bodyJson.toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("$unifiedUrl/chat/completions")
            .post(requestBody)
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val responseBody = response.body
                if (response.isSuccessful && responseBody != null) {
                    parseResponse(responseBody.string())
                } else {
                    "Error: No response from AI"
                }
            }
        } catch (e: Exception) {
            "Error: No response from AI"
        }
    }

    suspend fun testConnection(provider: String): Boolean {
        val request = Request.Builder()
            .url("$unifiedUrl/models")
            .get()
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                response.isSuccessful && response.body != null
            }
        } catch (e: Exception) {
            false
        }
    }

    private fun parseResponse(json: String): String {
        return try {
            val response = moshi.adapter(FreeLLMAPIResponse::class.java)
                .fromJson(json)
                ?: return "Error: Empty response from AI"

            response.choices.firstOrNull()?.message?.content
                ?: "Error: No response from AI"
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }
}
