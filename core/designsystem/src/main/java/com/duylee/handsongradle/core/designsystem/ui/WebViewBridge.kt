package com.duylee.handsongradle.core.designsystem.ui

data class WebViewBridge(
    val origin: String,
    val allowedActions: Set<String>,
) {
    init {
        require(Regex("https://[a-z0-9]+(?:[.-][a-z0-9]+)*").matches(origin))
    }

    fun acceptedAction(sourceOrigin: String, isMainFrame: Boolean, data: String?): String? {
        if (!isMainFrame || sourceOrigin.removeSuffix("/") != origin || data == null || data.length > MAX_MESSAGE_LENGTH) {
            return null
        }

        val action = ACTION_MESSAGE.matchEntire(data)?.groupValues?.get(1)
        return action?.takeIf { it in allowedActions }
    }

    private companion object {
        const val MAX_MESSAGE_LENGTH = 1024
        // The wire format is a single JSON action with an ASCII identifier.
        private const val SPACE = """[ \t\r\n]*"""
        val ACTION_MESSAGE = Regex("""$SPACE\{$SPACE"action"$SPACE:$SPACE"([a-zA-Z][a-zA-Z0-9]*)"$SPACE\}$SPACE""")
    }
}

data class HandsonWebViewConfiguration(
    val javaScriptEnabled: Boolean = false,
    val loadBundledAssets: Boolean = false,
    val bridge: WebViewBridge? = null,
)
