package io.github.eightsix.graft.ui.start

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import io.github.eightsix.graft.core.designsystem.theme.GraftTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StartContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun clickingASectionSendsAnEvent() {
        val events = mutableListOf<StartEvent>()

        composeRule.setContent {
            GraftTheme(dynamicColor = false) {
                StartContent(state = StartUiState(), onEvent = { events += it })
            }
        }

        composeRule.onNodeWithText("Dashboards").performClick()

        assertEquals(listOf(StartEvent.SectionClicked(StartSection.Dashboards)), events)
    }

    @Test
    fun theSelectedSectionIsMarkedSelected() {
        composeRule.setContent {
            GraftTheme(dynamicColor = false) {
                StartContent(state = StartUiState(selected = StartSection.Servers), onEvent = {})
            }
        }

        composeRule.onNodeWithText("Servers").assertIsSelected()
    }
}
