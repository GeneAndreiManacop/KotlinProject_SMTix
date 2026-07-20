package com.ticketeasy.app.data.remote

import android.content.Context
import android.net.Uri
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.ticketeasy.app.BuildConfig
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import kotlin.coroutines.resume

sealed interface OmdbResult {
    data class Success(val metadata: OmdbMetadata) : OmdbResult
    data class NotFound(val message: String) : OmdbResult
    data class Failure(val message: String) : OmdbResult
    object MissingApiKey : OmdbResult
}

data class OmdbMetadata(
    val title: String,
    val year: String,
    val rated: String,
    val runtime: String,
    val genres: List<String>,
    val plot: String,
    val posterUrl: String?,
    val imdbId: String
)

interface OmdbService {
    suspend fun fetchMovieMetadata(title: String, year: String? = null): OmdbResult
    fun cancelAllRequests()
    fun isApiKeyConfigured(): Boolean
}

class VolleyOmdbService(private val context: Context) : OmdbService {

    private val requestQueue = VolleyRequestQueue.getInstance(context)

    override fun isApiKeyConfigured(): Boolean {
        val apiKey = BuildConfig.OMDB_API_KEY
        return apiKey.isNotEmpty() && apiKey != "YOUR_8_CHARACTER_KEY"
    }

    override suspend fun fetchMovieMetadata(title: String, year: String?): OmdbResult {
        if (!isApiKeyConfigured()) {
            return OmdbResult.MissingApiKey
        }
        
        val apiKey = BuildConfig.OMDB_API_KEY
        val url = buildUrl(title, year, apiKey)

        return suspendCancellableCoroutine { continuation ->
            val request = JsonObjectRequest(
                Request.Method.GET, url, null,
                { response ->
                    val result = parseResponse(response)
                    continuation.resume(result)
                },
                { error ->
                    continuation.resume(OmdbResult.Failure(error.message ?: "Network failure"))
                }
            )
            request.tag = "OMDB_REQUEST"
            requestQueue.addToRequestQueue(request)

            continuation.invokeOnCancellation {
                request.cancel()
            }
        }
    }

    private fun buildUrl(title: String, year: String?, apiKey: String): String {
        val builder = Uri.parse("https://www.omdbapi.com/").buildUpon()
            .appendQueryParameter("apikey", apiKey)
            .appendQueryParameter("t", title)
            .appendQueryParameter("plot", "full")
            .appendQueryParameter("r", "json")
        
        if (year != null) {
            builder.appendQueryParameter("y", year)
        }
        
        return builder.build().toString()
    }

    fun parseResponse(json: JSONObject): OmdbResult {
        val responseStatus = json.optString("Response", "False")
        if (responseStatus == "False") {
            val error = json.optString("Error", "Movie not found!")
            return OmdbResult.NotFound(error)
        }

        return try {
            val metadata = OmdbMetadata(
                title = json.optString("Title", "N/A"),
                year = json.optString("Year", "N/A"),
                rated = json.optString("Rated", "Not Rated").let { if (it == "N/A") "Not Rated" else it },
                runtime = json.optString("Runtime", "Runtime unavailable").let { if (it == "N/A") "Runtime unavailable" else it },
                genres = json.optString("Genre", "").split(",").map { it.trim() }.filter { it.isNotEmpty() && it != "N/A" },
                plot = json.optString("Plot", "Movie description unavailable").let { if (it == "N/A") "Movie description unavailable" else it },
                posterUrl = json.optString("Poster", null).let { if (it == "N/A") null else it },
                imdbId = json.optString("imdbID", "")
            )
            OmdbResult.Success(metadata)
        } catch (e: Exception) {
            OmdbResult.Failure("Malformed response: ${e.message}")
        }
    }

    override fun cancelAllRequests() {
        requestQueue.requestQueue.cancelAll("OMDB_REQUEST")
    }
}
