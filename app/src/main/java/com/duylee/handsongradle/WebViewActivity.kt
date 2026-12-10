package com.duylee.handsongradle

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.duylee.handsongradle.core.designsystem.HandsonScaffold
import com.duylee.handsongradle.core.designsystem.theme.HandsonGradleTheme
import com.duylee.handsongradle.core.designsystem.ui.HandsonWebView
import com.duylee.handsongradle.core.designsystem.ui.HandsonWebViewConfiguration
import com.duylee.handsongradle.core.designsystem.ui.WebViewBridge
import com.duylee.handsongradle.core.designsystem.ui.WebViewNavigationPolicy
import com.duylee.handsongradle.core.designsystem.ui.WebViewStatus
import com.duylee.handsongradle.core.designsystem.ui.rememberHandsonWebViewState

private const val DOCUMENTATION_URL = "https://developer.android.com/"
private val documentationPolicy = WebViewNavigationPolicy(setOf("developer.android.com"))
private const val DEMO_HOST = "appassets.androidplatform.net"
private const val DEMO_ORIGIN = "https://$DEMO_HOST"
private const val DEMO_URL = "$DEMO_ORIGIN/assets/webview-demo/index.html"
private const val CLOSE_WEB_VIEW = "closeWebView"
private val demoPolicy = WebViewNavigationPolicy(setOf(DEMO_HOST))
private val demoConfiguration = HandsonWebViewConfiguration(
    javaScriptEnabled = true,
    loadBundledAssets = true,
    bridge = WebViewBridge(DEMO_ORIGIN, setOf(CLOSE_WEB_VIEW)),
)

class WebViewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val isDemo = intent.getBooleanExtra(EXTRA_INTERACTION_DEMO, false)
        setContent {
            HandsonGradleTheme {
                WebViewScreen(isDemo, onClose = ::finish, onExternalLink = ::openExternalLink)
            }
        }
    }

    companion object {
        internal const val EXTRA_INTERACTION_DEMO = "interaction_demo"
    }

    private fun openExternalLink(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addCategory(Intent.CATEGORY_BROWSABLE))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.web_view_no_browser, Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
private fun WebViewScreen(isDemo: Boolean, onClose: () -> Unit, onExternalLink: (String) -> Unit) {
    val url = if (isDemo) DEMO_URL else DOCUMENTATION_URL
    val policy = if (isDemo) demoPolicy else documentationPolicy
    val state = rememberHandsonWebViewState(url, policy)
    val goBack: () -> Unit = { if (state.canGoBack) state.goBack() else onClose() }
    BackHandler(enabled = state.canGoBack, onBack = goBack)

    HandsonScaffold { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = goBack) { Text(stringResource(R.string.web_view_back)) }
                Text(
                    text = stringResource(if (isDemo) R.string.web_view_demo_title else R.string.web_view_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                HandsonWebView(
                    url = url,
                    policy = policy,
                    state = state,
                    modifier = Modifier.fillMaxSize(),
                    onExternalLink = onExternalLink,
                    configuration = if (isDemo) demoConfiguration else HandsonWebViewConfiguration(),
                    onWebAction = { action ->
                        if (isDemo && action == CLOSE_WEB_VIEW) onClose()
                    },
                )
                when (state.status) {
                    WebViewStatus.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    WebViewStatus.Failed, WebViewStatus.Blocked -> {
                        Surface(Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                            ) {
                                if (state.status == WebViewStatus.Failed) {
                                    Text(stringResource(R.string.web_view_error))
                                    Button(onClick = state::retry) {
                                        Text(stringResource(R.string.web_view_retry))
                                    }
                                } else {
                                    Text(stringResource(R.string.web_view_blocked))
                                }
                            }
                        }
                    }
                    WebViewStatus.Loaded -> Unit
                }
            }
        }
    }
}
