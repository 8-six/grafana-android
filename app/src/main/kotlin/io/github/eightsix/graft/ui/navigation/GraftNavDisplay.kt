package io.github.eightsix.graft.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.eightsix.graft.di.AppGraph
import io.github.eightsix.graft.ui.start.StartScreen

@Composable
fun GraftNavDisplay(
    graph: AppGraph,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(StartRoute)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<StartRoute> {
                    StartScreen(viewModel = viewModel { graph.startViewModel })
                }
            },
    )
}
