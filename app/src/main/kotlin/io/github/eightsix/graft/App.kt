package io.github.eightsix.graft

import android.app.Application
import dev.zacsweers.metro.createGraphFactory
import io.github.eightsix.graft.di.AppGraph

class App : Application() {
    val graph: AppGraph by lazy { createGraphFactory<AppGraph.Factory>().create(this) }
}
