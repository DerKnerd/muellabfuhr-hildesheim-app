package dev.imanuel.abfuhr

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityE2eTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun locationsScreenCanBeOpened() {
        composeRule.onNodeWithText("Standorte").performClick()
        composeRule.onNodeWithText("Standorte").assertIsSelected()
    }

    @Test
    fun topLevelNavigationReturnsToPickupScreen() {
        composeRule.onNodeWithText("Sortierhilfe").performClick()
        composeRule.onNodeWithContentDescription("Abfallart suchen").assertIsDisplayed()

        composeRule.onNodeWithText("Abfuhrtermine").performClick()
        composeRule.onNodeWithContentDescription("Adresse suchen").assertIsDisplayed()
    }
}