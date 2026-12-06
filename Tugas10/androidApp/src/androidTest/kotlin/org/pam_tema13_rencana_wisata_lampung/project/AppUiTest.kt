package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class AppUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun planListShowsAppTitle() {
        composeRule.onNodeWithText("Rencana Wisata Lampung").assertIsDisplayed()
    }

    @Test
    fun destinationTabOpensDestinationList() {
        composeRule.onNodeWithText("Destinasi").performClick()
        composeRule.onNodeWithText("Destinasi Lampung").assertIsDisplayed()
    }

    @Test
    fun addActionOpensPlanForm() {
        composeRule.onNodeWithText("+").performClick()
        composeRule.onNodeWithText("Tambah rencana wisata").assertIsDisplayed()
    }
}
