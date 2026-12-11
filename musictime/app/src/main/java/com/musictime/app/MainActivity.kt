package com.musictime.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.musictime.app.ui.MusicApp

class MainActivity : ComponentActivity() {

    private var openNowPlayingRequest by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        openNowPlayingRequest = intent?.action == ACTION_OPEN_NOW_PLAYING
        enableEdgeToEdge()
        setContent {
            MusicApp(
                openNowPlayingRequest = openNowPlayingRequest,
                onOpenNowPlayingConsumed = { openNowPlayingRequest = false }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == ACTION_OPEN_NOW_PLAYING) {
            openNowPlayingRequest = true
        }
    }

    companion object {
        const val ACTION_OPEN_NOW_PLAYING = "com.musictime.app.OPEN_NOW_PLAYING"
    }
}
