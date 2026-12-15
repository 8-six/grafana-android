package io.github.eightsix.graft.core.network

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Request
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HttpClientFactoryTest {
    @Test
    fun `every request carries the app user agent`() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse(code = 200))
            server.start()

            val client = HttpClientFactory.create(userAgent = "Graft/1.0.0")
            client.newCall(Request.Builder().url(server.url("/api/health")).build()).execute().close()

            assertEquals("Graft/1.0.0", server.takeRequest().headers["User-Agent"])
        }
    }
}
