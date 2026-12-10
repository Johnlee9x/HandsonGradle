package com.duylee.handsongradle.core.designsystem.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WebViewNavigationPolicyTest {
    private val policy = WebViewNavigationPolicy(setOf("docs.example.com"))

    @Test
    fun allowsHttpsOnExactHost() {
        assertTrue(policy.allows("https://DOCS.example.com:443/help"))
    }

    @Test
    fun rejectsUnsupportedSchemesAndOrigins() {
        listOf(
            "http://docs.example.com/",
            "https://docs.example.com.other.example/",
            "https://other.example/",
            "https://docs.example.com@other.example/",
            "https://other.example@docs.example.com/",
            "https://docs.example.com:8443/",
            "https://docs.example.com/invalid path",
        ).forEach { url ->
            assertFalse(url, policy.allows(url))
        }
    }
}
