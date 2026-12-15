package io.github.eightsix.graft.core.network

import okhttp3.OkHttpClient
import java.time.Duration

object HttpClientFactory {
    private val CONNECT_TIMEOUT: Duration = Duration.ofSeconds(15)
    private val READ_TIMEOUT: Duration = Duration.ofSeconds(30)

    fun create(userAgent: String): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(CONNECT_TIMEOUT)
            .readTimeout(READ_TIMEOUT)
            .addInterceptor(UserAgentInterceptor(userAgent))
            .build()
}
