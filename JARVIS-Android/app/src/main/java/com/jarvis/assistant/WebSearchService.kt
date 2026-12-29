package com.jarvis.assistant

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.Response

/**
 * Web search service for research capabilities.
 * Searches the web via the backend (FreeLLMAPI) or directly via HTTP requests.
 */
class WebSearchService(private val context: Context) {

    private val client = okhttp3.OkHttpClient()

    suspend fun search(query: String): List<WebSearchResult> {
        return try {
            val url = "https://api.duckduckgo.com/?q=$query&format=json"
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                emptyList()
            } else {
                val json = response.body?.string() ?: return emptyList()
                return parseResults(json)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun parseResults(json: String): List<WebSearchResult> {
        return try {
            val root = JSONObject(json)
            val results = root.optJSONArray("AbstractResults")
            if (results == null) {
                val resultsArray = root.optJSONArray("Results")
                if (resultsArray == null) {
                    return emptyList()
                }
                return (0 until resultsArray.length()).map {
                    val obj = resultsArray.getJSONObject(it)
                    WebSearchResult(
                        title = obj.optString("Title", ""),
                        url = obj.optString("FirstURL", ""),
                        snippet = obj.optString("Abstract", obj.optString("Description", "")),
                    )
                }
            }
            return (0 until results.length()).map {
                val obj = results.getJSONObject(it)
                WebSearchResult(
                    title = obj.optString("Title", ""),
                    url = obj.optString("FirstURL", ""),
                    snippet = obj.optString("Abstract", obj.optString("Description", "")),
                )
            }
        } catch (e: JSONException) {
            emptyList()
        }
    }
}

data class WebSearchResult(
    val title: String,
    val url: String,
    val snippet: String,
)
