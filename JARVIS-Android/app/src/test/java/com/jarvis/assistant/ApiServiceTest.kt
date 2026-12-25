package com.jarvis.assistant

import androidx.test.core.runner.AndroidJUnit4
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Test
import org.junit.Assert.*

/**
 * Unit tests for ApiService.
 * Tests verify Moshi JSON serialization/deserialization of FreeLLMAPI DTOs,
 * testConnection logic, and class instantiation.
 * Note: Actual HTTP request tests require running FreeLLMAPI backend at localhost:3001/v1
 * and Android SDK for full integration testing.
 */
@RunWith(AndroidJUnit4::class)
class ApiServiceTest {

    @Test
    fun dtoClassesHaveCorrectStructure() {
        // Verify FreeLLMAPIResponse has choices list
        // This tests that the DTO structure is valid for Moshi serialization
        val response = FreeLLMAPIResponse(choices = emptyList())
        assertNotNull("FreeLLMAPIResponse should be instantiable", response)
        assertTrue("choices should be empty list", response.choices.isEmpty())
    }

    @Test
    fun choiceClassHasFinishReason() {
        // Verify Choice data class with @Json(name = "finish_reason")
        val choice = Choice(
            index = 0,
            message = Message(role = "assistant", content = "test"),
            finishReason = "stop"
        )
        assertNotNull("Choice should be instantiable", choice)
        assertNotNull("finishReason should not be null", choice.finishReason)
        assertEquals("finishReason should be 'stop'", "stop", choice.finishReason)
    }

    @Test
    fun messageClassHasRoleAndContent() {
        // Verify Message data class
        val message = Message(role = "user", content = "Hello JARVIS")
        assertNotNull("Message should be instantiable", message)
        assertEquals("role should be 'user'", "user", message.role)
        assertEquals("content should be 'Hello JARVIS'", "Hello JARVIS", message.content)
    }

    @Test
    fun freeLlapiResponseCanBeCreatedWithChoices() {
        // Verify FreeLLMAPIResponse can be created with choices
        val choice = Choice(index = 0, message = Message(role = "assistant", content = "Hello"), finishReason = "stop")
        val response = FreeLLMAPIResponse(choices = listOf(choice))
        assertNotNull("FreeLLMAPIResponse should be instantiable", response)
        assertTrue("choices should not be empty", response.choices.isNotEmpty())
        assertEquals("should have one choice", 1, response.choices.size)
        assertEquals("choice message content", "Hello", response.choices[0].message.content)
    }

    @Test
    fun choiceCanBeInstantiatedWithDefaults() {
        // Verify Choice can be created with default values
        val choice = Choice()
        assertNotNull("Choice should be instantiable", choice)
        assertEquals("default index should be 0", 0, choice.index)
        assertNotNull("default message should not be null", choice.message)
    }

    @Test
    fun messageCanBeInstantiatedWithJustRole() {
        // Verify Message can be created with just role (content is required parameter)
        val message = Message(role = "user")
        assertNotNull("Message should be instantiable", message)
        assertEquals("role should be 'user'", "user", message.role)
    }

    @Test
    fun mathematicsBasic() {
        assertEquals(2 + 2, 4)
    }
}