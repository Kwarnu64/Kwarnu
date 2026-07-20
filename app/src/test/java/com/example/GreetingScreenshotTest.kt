package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.notes.components.ThemeOptionRow
import com.example.ui.theme.NoteAppTheme
import com.example.ui.theme.NoteAppTheme as ThemeEnum
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun theme_option_row_screenshot() {
        composeTestRule.setContent {
            NoteAppTheme(theme = ThemeEnum.WARM_PAPER) {
                ThemeOptionRow(
                    theme = ThemeEnum.WARM_PAPER,
                    title = "Warm Paper (iOS)",
                    description = "Light warm cream with classic yellow accents",
                    bgColor = androidx.compose.ui.graphics.Color(0xFFF9F7F2),
                    primaryColor = androidx.compose.ui.graphics.Color(0xFFD5A129),
                    textColor = androidx.compose.ui.graphics.Color(0xFF1C1C1E),
                    isSelected = true,
                    onSelect = {}
                )
            }
        }

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
    }
}
