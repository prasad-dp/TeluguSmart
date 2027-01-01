package com.example.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.data.KeyboardPreferences
import com.example.ui.theme.TeluguSmartTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HomeSandboxTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clickingSandbox_opensVirtualKeyboard_andTypesTeluguWithoutCrashing() {
        composeTestRule.setContent {
            TeluguSmartTheme {
                HomeScreen(
                    preferences = KeyboardPreferences(),
                    onUpdatePreferences = {},
                    isDarkMode = false
                )
            }
        }

        // Scroll the LazyVerticalGrid down to the Typing Sandbox card
        composeTestRule.onNodeWithTag("home_layouts_grid")
            .performScrollToNode(hasTestTag("typing_sandbox_card"))
        composeTestRule.waitForIdle()

        // Click the sandbox text field
        composeTestRule.onNodeWithTag("home_sandbox_textfield").performClick()
        composeTestRule.waitForIdle()

        // Virtual keyboard popup should be displayed cleanly without crashing
        composeTestRule.onNodeWithTag("popup_keyboard_container").assertIsDisplayed()

        // Tap 'n', 'a', 'm', 'a', 's', 't', 'e' -> tap suggestion "నమస్తే"
        listOf("n", "a", "m", "a", "s", "t", "e").forEach { ch ->
            composeTestRule.onNodeWithTag("key_$ch").performClick()
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("suggestion_నమస్తే").assertIsDisplayed()
        composeTestRule.onNodeWithTag("suggestion_నమస్తే").performClick()
        composeTestRule.waitForIdle()

        // Committed Telugu text should now appear inside the Sandbox TextField
        composeTestRule.onNodeWithTag("home_sandbox_textfield")
            .assertTextContains("నమస్తే", substring = true)
    }

    @Test
    fun teluguSmartImeService_createsInputViewWithoutCrashing() {
        val controller = org.robolectric.Robolectric.buildService(com.example.ime.TeluguSmartImeService::class.java)
        val service = controller.create().get()
        val view = service.onCreateInputView()
        org.junit.Assert.assertNotNull(view)
    }
}
