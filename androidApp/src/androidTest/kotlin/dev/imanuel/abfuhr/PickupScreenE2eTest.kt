package dev.imanuel.abfuhr

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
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
class PickupScreenE2eTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun landingShowsAddressSearchAndSavedAddresses() {
        assertTrue(composeRule.onAllNodesWithText("Abfuhrtermine").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithText("Adresssuche").assertIsDisplayed()
        composeRule.onNodeWithText("Meine Adressen").assertIsDisplayed()
    }

    @Test
    fun addressSearchCanBeSubmittedAndClosed() {
        composeRule.onNodeWithContentDescription("Adresse suchen").performClick()
        composeRule.onNodeWithText("Finde eine Adresse").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("Hildesheim")
        composeRule.onNodeWithContentDescription("Suchen").performClick()

        composeRule.onNodeWithContentDescription("Adresse suchen").assertIsDisplayed()
    }

    @Test
    fun addressSearchKeepsOverlayOpenForBlankQuery() {
        composeRule.onNodeWithContentDescription("Adresse suchen").performClick()
        composeRule.onNodeWithContentDescription("Suchen").performClick()

        composeRule.onNodeWithText("Finde eine Adresse").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Suche schließen").performClick()
        composeRule.onNodeWithContentDescription("Adresse suchen").assertIsDisplayed()
    }

    @Test
    fun addressSearchShowsNoResultsForUnknownAddress() {
        composeRule.onNodeWithContentDescription("Adresse suchen").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("e2e-no-such-address-987654")
        composeRule.onNodeWithContentDescription("Suchen").performClick()

        composeRule.onNodeWithText("Nichts gefunden").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Adresse suchen").assertIsDisplayed()
    }

    @Test
    fun activeAddressesTabCanBeOpenedAndReturnsToSearch() {
        composeRule.onNodeWithText("Adresssuche").assertIsSelected()
        composeRule.onNodeWithText("Meine Adressen").performClick()

        composeRule.onNodeWithText("Meine Adressen").assertIsSelected()
        composeRule.onNodeWithText("Adresssuche").performClick()

        composeRule.onNodeWithText("Adresssuche").assertIsSelected()
        composeRule.onNodeWithContentDescription("Adresse suchen").assertIsDisplayed()
    }
}