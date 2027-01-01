package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

data class TritonStatus(
    val isLive: Boolean, val isReady: Boolean,
    val version: String, val extensions: List<String>
)

/**
 * NVIDIA Triton Inference Server health checker using KFServing v2 HTTP API.
 */
@Singleton
class TritonHealthChecker @Inject constructor(
    private val httpClient: OkHttpClient
) {
    /** A healthy server answers with the status 200 and an empty page, so only the status counts. */
    suspend fun check(tritonUrl: String): TritonStatus = withContext(Dispatchers.IO) {
        val live  = get("$tritonUrl/v2/health/live") != null
        val ready = get("$tritonUrl/v2/health/ready") != null
        val meta  = runCatching { JSONObject(get("$tritonUrl/v2") ?: "{}") }.getOrDefault(JSONObject())
        val extensions = meta.optJSONArray("extensions")
        TritonStatus(live, ready, meta.optString("version", "unknown"),
            List(extensions?.length() ?: 0) { extensions!!.getString(it) })
    }

    /** The page, or null when the server cannot be reached or answers with an error. */
    private fun get(url: String): String? = runCatching {
        httpClient.newCall(Request.Builder().url(url).build()).execute().use { rsp ->
            if (rsp.isSuccessful) rsp.body?.string() ?: "" else null
        }
    }.getOrNull()
}
