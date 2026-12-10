package com.duylee.handsongradle.core.designsystem.ui

import java.net.URI
import java.net.URISyntaxException

class WebViewNavigationPolicy(allowedHosts: Set<String>) {
    private val hosts = allowedHosts.map { it.lowercase() }.toSet()

    fun allows(url: String): Boolean = httpsHost(url) in hosts

    internal fun isExternalHttps(url: String): Boolean = httpsHost(url)?.let { it !in hosts } == true

    private fun httpsHost(url: String): String? {
        val uri = try {
            URI(url)
        } catch (_: URISyntaxException) {
            return null
        }
        return uri.host?.lowercase()?.takeIf {
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.rawUserInfo == null &&
                (uri.port == -1 || uri.port == 443)
        }
    }

    override fun equals(other: Any?): Boolean = other is WebViewNavigationPolicy && hosts == other.hosts

    override fun hashCode(): Int = hosts.hashCode()
}
