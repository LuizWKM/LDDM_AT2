package com.fatec.at2_base

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(baseUrl = ANDROID_SERVER_BASE_URL)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(baseUrl = ANDROID_SERVER_BASE_URL)
}