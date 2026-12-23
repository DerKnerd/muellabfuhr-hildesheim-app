package dev.imanuel.abfuhr

import android.location.LocationManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReportWasteScreenE2eTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun reportScreenIsAvailableOnlyWhenDeviceLocationIsEnabled() {
        val locationEnabled =
            composeRule.activity.getSystemService(LocationManager::class.java).isLocationEnabled
        val reportTabVisible = composeRule.onAllNodesWithText("Müll melden").fetchSemanticsNodes().isNotEmpty()

        assertEquals(locationEnabled, reportTabVisible)
        if (reportTabVisible) {
            composeRule.onNodeWithText("Müll melden").performClick()
            composeRule.onNodeWithText("Meine Position").assertIsDisplayed()
            composeRule.onNodeWithText("Kommentar").assertIsDisplayed()
            composeRule.onNode(hasSetTextAction()).performTextInput("E2E Testkommentar")
            composeRule.onNodeWithText("E2E Testkommentar").assertIsDisplayed()
        }
    }
}