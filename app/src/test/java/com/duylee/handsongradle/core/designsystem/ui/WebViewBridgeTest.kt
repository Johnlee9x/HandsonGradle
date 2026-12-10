package com.duylee.handsongradle.core.designsystem.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WebViewBridgeTest {
    private val origin = "https://appassets.androidplatform.net"
    private val bridge = WebViewBridge(origin, setOf("closeWebView"))
    private val closeMessage = """{"action":"closeWebView"}"""

    @Test
    fun acceptsAllowedActionFromMainFrame() {
        assertEquals("closeWebView", bridge.acceptedAction(origin, true, closeMessage))
        assertEquals("closeWebView", bridge.acceptedAction("$origin/", true, closeMessage))
    }

    @Test
    fun rejectsMalformedMessagesAndUnknownActions() {
        listOf(
            null,
            "{",
            """{action:"closeWebView"}""",
            """{"action":"unknown"}""",
            """{"action":"closeWebView","other":true}""",
            "$closeMessage{}",
            " ".repeat(1024) + closeMessage,
        ).forEach { message ->
            assertNull(bridge.acceptedAction(origin, true, message))
        }
    }

    @Test
    fun rejectsOtherOriginsAndSubframes() {
        assertNull(bridge.acceptedAction("https://other.example", true, closeMessage))
        assertNull(bridge.acceptedAction("$origin.other.example", true, closeMessage))
        assertNull(bridge.acceptedAction(origin, false, closeMessage))
    }
}
