package com.dhrutuu.chapter2

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var unlocked by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        unlocked = savedInstanceState?.getBoolean("unlocked") ?: false

        setContent {
            Crossfade(unlocked, animationSpec = tween(700), label = "screen") { open ->
                if (open) {
                    Box(
                        Modifier.fillMaxSize().background(AppGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Happy Birthday, Dhrutuu 🎂", color = Color.White, fontSize = 24.sp)
                    }
                } else {
                    LockScreen(onUnlocked = {
                        unlocked = true
                        startSong()
                    })
                }
            }
        }
    }

    private fun startSong() {
        runCatching {
            if (player == null) {
                player = assets.openFd("song1.mp3").use { file ->
                    MediaPlayer().apply {
                        setDataSource(file.fileDescriptor, file.startOffset, file.length)
                        isLooping = true
                        prepare()
                    }
                }
            }
            player?.start()
        }
    }

    override fun onStart() {
        super.onStart()
        if (unlocked) startSong()
    }

    override fun onStop() {
        player?.pause()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("unlocked", unlocked)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
