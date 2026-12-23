package dev.imanuel.abfuhr

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WasteAbcScreenE2eTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchCanBeSubmittedAndClosed() {
        composeRule.onNodeWithText("Sortierhilfe").performClick()
        composeRule.onNodeWithContentDescription("Abfallart suchen").performClick()
        composeRule.onNodeWithText("Finde eine Abfallart").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("Bioabfall")
        composeRule.onNodeWithContentDescription("Suchen").performClick()

        composeRule.onNodeWithContentDescription("Abfallart suchen").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Sortierhilfe").fetchSemanticsNodes().isNotEmpty())
    }

    @Test
    fun searchShowsNoResultsForUnknownWaste() {
        composeRule.onNodeWithText("Sortierhilfe").performClick()
        composeRule.onNodeWithContentDescription("Abfallart suchen").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("e2e-no-such-waste-987654")
        composeRule.onNodeWithContentDescription("Suchen").performClick()

        composeRule.onNodeWithText("Nichts gefunden").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Abfallart suchen").assertIsDisplayed()
    }
}