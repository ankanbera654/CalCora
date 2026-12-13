package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `app name matches CalCora`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("CalCora", context.getString(R.string.app_name))
  }

  @Test
  fun `dashboard search filters calculators and opens scientific calculator`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dashboard_search_input").performTextInput("Scientific")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("search_result_scientific_calc").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("angle_mode_button").assertIsDisplayed()
  }

  @Test
  fun `calculator evaluates expression and toggles scientific mode`() {
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_calc").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("calc_key_7").performClick()
    composeTestRule.onNodeWithTag("calc_key_+").performClick()
    composeTestRule.onNodeWithTag("calc_key_5").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("calculator_preview_display").assertTextContains("12", substring = true)

    composeTestRule.onNodeWithTag("calc_key_=").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("calculator_expression_display").assertTextContains("7+5")
    composeTestRule.onNodeWithTag("calculator_preview_display").assertTextContains("12")

    composeTestRule.onNodeWithTag("mode_scientific_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("sci_sin").assertIsDisplayed()
  }
}
