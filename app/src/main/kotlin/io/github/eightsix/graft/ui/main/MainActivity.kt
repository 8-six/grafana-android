package io.github.eightsix.graft.ui.main

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.eightsix.graft.App
import io.github.eightsix.graft.core.designsystem.theme.GraftTheme
import io.github.eightsix.graft.ui.navigation.GraftNavDisplay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as App).graph

        setContent {
            GraftTheme {
                GraftNavDisplay(graph = graph)
            }
        }
    }
}
