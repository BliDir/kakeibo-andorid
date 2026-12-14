package com.kakeibo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.kakeibo.app.theme.DesignTokensScreen
import com.kakeibo.app.theme.KakeiboColorTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KakeiboColorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.surface
                ) {
                    KakeiboAppContent()
                }
            }
        }
    }
}

@Composable
fun KakeiboAppContent() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = "Kakeibo v1.0", style = androidx.compose.material3.MaterialTheme.typography.displayLarge)
        Text(text = "Design tokens active", style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
fun PreviewLight() {
    KakeiboColorTheme(darkTheme = false) {
        DesignTokensScreen()
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
fun PreviewDark() {
    KakeiboColorTheme(darkTheme = true) {
        DesignTokensScreen()
    }
}
