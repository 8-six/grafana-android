package io.github.eightsix.graft.di

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.github.eightsix.graft.core.network.HttpClientFactory
import okhttp3.OkHttpClient

@BindingContainer
@ContributesTo(AppScope::class)
object NetworkBindings {
    @Provides
    @SingleIn(AppScope::class)
    fun provideHttpClient(application: Application): OkHttpClient {
        val version = application.packageManager.getPackageInfo(application.packageName, 0).versionName

        return HttpClientFactory.create(userAgent = "Graft/${version ?: "unknown"}")
    }
}
