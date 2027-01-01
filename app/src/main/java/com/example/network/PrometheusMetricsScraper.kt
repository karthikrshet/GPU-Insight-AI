package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrometheusMetricsScraper @Inject constructor(
    private val httpClient: OkHttpClient
) {
    suspend fun scrapeMetric(prometheusUrl: String, query: String): String =
        get { api(prometheusUrl, "query").addQueryParameter("query", query).build() }

    suspend fun queryRange(
        prometheusUrl: String, metric: String,
        startUnix: Long, endUnix: Long, stepSecs: Int = 30
    ): String = get {
        api(prometheusUrl, "query_range")
            .addQueryParameter("query", metric)
            .addQueryParameter("start", "$startUnix")
            .addQueryParameter("end", "$endUnix")
            .addQueryParameter("step", "${stepSecs}s")
            .build()
    }

    private fun api(prometheusUrl: String, name: String) =
        prometheusUrl.toHttpUrl().newBuilder().addPathSegments("api/v1/$name")

    private suspend fun get(url: () -> HttpUrl): String = withContext(Dispatchers.IO) {
        runCatching {
            httpClient.newCall(Request.Builder().url(url()).build()).execute().use { rsp ->
                if (rsp.isSuccessful) rsp.body?.string() ?: "" else ""
            }
        }.getOrDefault("")
    }
}
