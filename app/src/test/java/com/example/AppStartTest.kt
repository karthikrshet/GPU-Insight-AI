package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Starts the real app, with its database and its made-up GPUs. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppStartTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun `the dashboard shows each GPU once`() {
        rule.waitUntil(10_000) {
            rule.onAllNodesWithText("Demo: these 8 GPUs and all their values are made up")
                .fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(1, rule.onAllNodesWithText("NVIDIA H100 SXM5 #0").fetchSemanticsNodes().size)
    }

    @Test fun `the other screens open`() {
        mapOf(
            "AI" to "Gemini AI Debug Advisor",
            "Alerts" to "Thermal & Performance Alerts",
            "Processes" to "GPU Process Monitor",
            "Security" to "Security & Audit Reports"
        ).forEach { (tab, title) ->
            rule.onNodeWithText(tab).performClick()
            rule.onNodeWithText(title).assertExists()
        }
    }
}
