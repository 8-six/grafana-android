package io.github.eightsix.graft.ui.start

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import io.github.eightsix.graft.core.designsystem.theme.GraftTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
class StartContentScreenshotTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun startLight() {
        capture(darkTheme = false)
    }

    @Test
    @Config(qualifiers = "+night")
    fun startDark() {
        capture(darkTheme = true)
    }

    private fun capture(darkTheme: Boolean) {
        composeRule.setContent {
            GraftTheme(darkTheme = darkTheme, dynamicColor = false) {
                StartContent(state = StartUiState(selected = StartSection.Explore), onEvent = {})
            }
        }

        composeRule.onRoot().captureRoboImage()
    }
}
