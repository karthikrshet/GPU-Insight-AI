package com.example

import com.example.network.GeminiApiService
import com.example.network.PrometheusMetricsScraper
import com.example.network.TritonHealthChecker
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The answers come from here and not from the network. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NetworkTest {
    private val requests = mutableListOf<Request>()

    private fun client(answer: (Request) -> Pair<Int, String>) = OkHttpClient.Builder().addInterceptor { chain ->
        val request = chain.request().also { requests += it }
        val (code, body) = answer(request)
        Response.Builder().request(request).protocol(Protocol.HTTP_1_1).code(code).message("status $code")
            .body(body.toResponseBody()).build()
    }.build()

    private fun sentText() = Buffer().also { requests.single().body!!.writeTo(it) }.readUtf8()

    @Test fun `the Gemini key is not part of the address`() = runTest {
        val service = GeminiApiService(client { 200 to
            """{"candidates":[{"content":{"parts":[{"text":"Use a smaller batch."}]}}]}""" }, "secret-key")

        assertEquals("Use a smaller batch.", service.analyzeGpuError("CUDA out of memory").getOrThrow())
        assertFalse(requests.single().url.toString().contains("secret-key"))
        assertEquals("secret-key", requests.single().header("x-goog-api-key"))
    }

    @Test fun `keys, tokens and local addresses are not sent to Gemini`() = runTest {
        val service = GeminiApiService(client { 200 to "{}" }, "secret-key")
        service.analyzeGpuError("AKIA" + "A".repeat(16) + " Bearer abc-123.x_y at 192.168.1.20 and 10.0.0.7")

        val sent = sentText()
        listOf("AKIAAAAA", "abc-123", "192.168.1.20", "10.0.0.7").forEach { assertFalse(it, sent.contains(it)) }
    }

    @Test fun `an answer without a text is an error and not a result`() = runTest {
        assertTrue(GeminiApiService(client { 200 to "{}" }, "k").analyzeGpuError("x").isFailure)
        assertTrue(GeminiApiService(client { 403 to "" }, "k").analyzeGpuError("x").isFailure)
        assertTrue(GeminiApiService(client { 200 to "{}" }, "").analyzeGpuError("x").isFailure)
    }

    @Test fun `a Prometheus query arrives as it was written`() = runTest {
        val query = """sum(rate(gpu_util{gpu="0"}[5m])) + 1 & 2"""
        assertEquals("ok", PrometheusMetricsScraper(client { 200 to "ok" }).scrapeMetric("http://host:9090", query))
        assertEquals(query, requests.single().url.queryParameter("query"))
        assertEquals("/api/v1/query", requests.single().url.encodedPath)
    }

    @Test fun `Triton is live when it answers with an empty page`() = runTest {
        val status = TritonHealthChecker(client { r ->
            when {
                r.url.encodedPath.endsWith("live")  -> 200 to ""
                r.url.encodedPath.endsWith("ready") -> 503 to ""
                else -> 200 to """{"version":"2.50.0","extensions":["a","b"]}"""
            }
        }).check("http://host:8000")

        assertTrue(status.isLive)
        assertFalse(status.isReady)
        assertEquals("2.50.0", status.version)
        assertEquals(listOf("a", "b"), status.extensions)
    }
}
