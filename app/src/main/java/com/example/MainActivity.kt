package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import coil.Coil
import coil.ImageLoader
import com.example.ai.configureAppCheck
import com.example.data.remote.SportsMediaClient
import com.example.ui.OnlyCfcAppEntry

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .okHttpClient { SportsMediaClient.sharedHttpClient }
                .crossfade(true)
                .build()
        )
        enableEdgeToEdge()
        setContent {
            OnlyCfcAppEntry()
        }
    }
}
