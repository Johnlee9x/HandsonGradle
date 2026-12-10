package com.duylee.handsongradle

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.web.assertion.WebViewAssertions.webMatches
import androidx.test.espresso.web.sugar.Web.onWebView
import androidx.test.espresso.web.webdriver.DriverAtoms.findElement
import androidx.test.espresso.web.webdriver.DriverAtoms.getText
import androidx.test.espresso.web.webdriver.DriverAtoms.webClick
import androidx.test.espresso.web.webdriver.Locator
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.equalTo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WebViewScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun openingAndClosingDocumentationReturnsToHome() {
        val title = compose.activity.getString(R.string.web_view_title)
        val back = compose.activity.getString(R.string.web_view_back)

        compose.onNodeWithText(title).performClick()
        compose.onNodeWithText(back).assertIsDisplayed().performClick()
        compose.onNodeWithText(title).assertIsDisplayed()
    }

    @Test
    fun demoRunsJavaScriptAndClosesFromThePage() {
        val title = compose.activity.getString(R.string.web_view_demo_title)
        val documentation = compose.activity.getString(R.string.web_view_title)

        compose.onNodeWithText(title).performClick()

        onWebView().withElement(findElement(Locator.ID, "increment")).perform(webClick())
        onWebView().withElement(findElement(Locator.ID, "counter")).check(webMatches(getText(), equalTo("1")))
        onWebView().withElement(findElement(Locator.ID, "close")).perform(webClick())

        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText(documentation).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(documentation).assertIsDisplayed()
    }
}
