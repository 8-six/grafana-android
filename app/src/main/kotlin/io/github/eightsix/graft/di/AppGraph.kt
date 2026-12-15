package io.github.eightsix.graft.di

import android.app.Application
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import io.github.eightsix.graft.ui.start.StartViewModel
import okhttp3.OkHttpClient

@DependencyGraph(AppScope::class)
interface AppGraph {
    val startViewModel: StartViewModel

    val httpClient: OkHttpClient

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(
            @Provides application: Application,
        ): AppGraph
    }
}
