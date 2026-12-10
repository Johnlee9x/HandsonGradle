package com.duylee.handsongradle

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.duylee.handsongradle.core.designsystem.HandsonScaffold
import com.duylee.handsongradle.core.designsystem.theme.HandsonGradleTheme
import com.duylee.handsongradle.greeting.Greeting

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HandsonGradleTheme {
                HandsonScaffold { innerPadding ->
                    Column(Modifier.padding(innerPadding)) {
                        Greeting(name = "Android")
                        Button(onClick = {
                            startActivity(Intent(this@MainActivity, WebViewActivity::class.java))
                        }) {
                            Text(stringResource(R.string.web_view_title))
                        }
                        Button(onClick = {
                            val demo = Intent(this@MainActivity, WebViewActivity::class.java)
                                .putExtra(WebViewActivity.EXTRA_INTERACTION_DEMO, true)
                            startActivity(demo)
                        }) {
                            Text(stringResource(R.string.web_view_demo_title))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    HandsonGradleTheme {
        Greeting("Android")
    }
}
