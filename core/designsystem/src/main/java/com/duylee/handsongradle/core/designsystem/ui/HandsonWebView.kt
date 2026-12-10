package com.duylee.handsongradle.core.designsystem.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import java.io.ByteArrayInputStream

enum class WebViewStatus {
    Loading,
    Loaded,
    Failed,
    Blocked,
}

class HandsonWebViewState internal constructor(internal var restoredHistory: Bundle? = null) {
    internal var view: WebView? = null
    internal var generation by mutableIntStateOf(0)
    internal var rendererGone by mutableStateOf(false)

    var status by mutableStateOf(WebViewStatus.Loading)
        internal set

    var canGoBack by mutableStateOf(false)
        internal set

    fun goBack() {
        view?.takeIf { it.canGoBack() }?.goBack()
    }

    fun retry() {
        if (status == WebViewStatus.Blocked) return
        status = WebViewStatus.Loading
        val currentView = view
        if (currentView == null) {
            rendererGone = false
            generation++
        } else {
            currentView.reload()
        }
    }

    internal companion object {
        val saver = Saver<HandsonWebViewState, Bundle>(
            save = { state ->
                state.view?.let { view -> Bundle().takeIf { view.saveState(it) != null } }
                    ?: state.restoredHistory
            },
            restore = { HandsonWebViewState(it) },
        )
    }
}

@Composable
fun rememberHandsonWebViewState(url: String, policy: WebViewNavigationPolicy): HandsonWebViewState =
    key(url, policy) {
        rememberSaveable(saver = HandsonWebViewState.saver) {
            HandsonWebViewState().apply {
                if (!policy.allows(url)) status = WebViewStatus.Blocked
            }
        }
    }

@Composable
fun HandsonWebView(
    url: String,
    policy: WebViewNavigationPolicy,
    state: HandsonWebViewState,
    modifier: Modifier = Modifier,
    onExternalLink: (String) -> Unit = {},
) {
    HandsonWebView(url, policy, state, HandsonWebViewConfiguration(), modifier, onExternalLink)
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun HandsonWebView(
    url: String,
    policy: WebViewNavigationPolicy,
    state: HandsonWebViewState,
    configuration: HandsonWebViewConfiguration,
    modifier: Modifier = Modifier,
    onExternalLink: (String) -> Unit = {},
    onWebAction: (String) -> Unit = {},
) {
    val openExternalLink by rememberUpdatedState(onExternalLink)
    val handleWebAction by rememberUpdatedState(onWebAction)

    key(url, policy, state, configuration, state.generation) {
        if (policy.allows(url) && !state.rendererGone) {
            AndroidView(
                factory = { context ->
                    val assetLoader = if (configuration.loadBundledAssets) {
                        WebViewAssetLoader.Builder()
                            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                            .build()
                    } else {
                        null
                    }
                    WebView(context).apply {
                        settings.javaScriptEnabled = configuration.javaScriptEnabled
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        webViewClient = HandsonWebViewClient(policy, state, assetLoader) { openExternalLink(it) }
                        state.view = this
                        val bridge = configuration.bridge
                        if (configuration.javaScriptEnabled && bridge != null && policy.allows(bridge.origin)) {
                            installWebViewBridge(this, bridge) { action ->
                                if (state.view === this) handleWebAction(action)
                            }
                        }
                        val history = state.restoredHistory
                        state.restoredHistory = null
                        if (history == null || restoreState(history) == null) {
                            loadUrl(url)
                        }
                        state.canGoBack = canGoBack()
                    }
                },
                modifier = modifier,
                onRelease = { view ->
                    if (state.view === view) {
                        state.view = null
                    }
                    view.destroy()
                },
            )
        }
    }
}

private fun installWebViewBridge(view: WebView, bridge: WebViewBridge, onAction: (String) -> Unit) {
    if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) return
    WebViewCompat.addWebMessageListener(view, "HandsonAndroid", setOf(bridge.origin)) {
            _, message, sourceOrigin, isMainFrame, _ ->
        if (message.type == WebMessageCompat.TYPE_STRING) {
            bridge.acceptedAction(sourceOrigin.toString(), isMainFrame, message.data)?.let(onAction)
        }
    }
}

private class HandsonWebViewClient(
    private val policy: WebViewNavigationPolicy,
    private val state: HandsonWebViewState,
    private val assetLoader: WebViewAssetLoader?,
    private val openExternalLink: (String) -> Unit,
) : WebViewClient() {
    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        val loader = assetLoader ?: return null
        return loader.shouldInterceptRequest(request.url)
            ?: WebResourceResponse("text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(byteArrayOf()))
    }
    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        if (!request.isForMainFrame) return false
        val url = request.url.toString()
        if (policy.allows(url)) return false
        if (request.hasGesture()) {
            if (policy.isExternalHttps(url)) openExternalLink(url)
        } else if (request.isRedirect) {
            state.status = WebViewStatus.Failed
        }
        return true
    }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        if (!policy.allows(url)) {
            view.stopLoading()
            state.status = WebViewStatus.Blocked
        } else {
            state.status = WebViewStatus.Loading
        }
    }

    override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
        state.canGoBack = view.canGoBack()
    }

    override fun onPageFinished(view: WebView, url: String) {
        state.canGoBack = view.canGoBack()
        if (state.status == WebViewStatus.Loading) {
            state.status = WebViewStatus.Loaded
        }
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (request.isForMainFrame) state.status = WebViewStatus.Failed
    }

    override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
        if (request.isForMainFrame) state.status = WebViewStatus.Failed
    }

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        state.rendererGone = true
        state.view = null
        state.canGoBack = false
        state.status = WebViewStatus.Failed
        return true
    }
}
