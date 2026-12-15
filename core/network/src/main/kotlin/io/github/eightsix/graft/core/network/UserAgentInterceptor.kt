@file:Suppress("MissingUseCall") // OkHttp owns the response an interceptor returns.

package io.github.eightsix.graft.core.network

import okhttp3.Interceptor
import okhttp3.Response

// Grafana logs the user agent of every API call; a stable one lets server admins find the app in their logs.
internal class UserAgentInterceptor(
    private val userAgent: String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request =
            chain
                .request()
                .newBuilder()
                .header(name = "User-Agent", value = userAgent)
                .build()

        return chain.proceed(request)
    }
}
