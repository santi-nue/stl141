package com.example.simplevideoplayer

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)

        // Read the stream URL from assets/stream_url.txt
        val streamUrl = readStreamUrlFromAssets()

        if (streamUrl.isBlank()) {
            Toast.makeText(
                this,
                "Stream URL is missing or empty",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        initializePlayer(streamUrl)
    }

    private fun readStreamUrlFromAssets(): String {
        return try {
            assets.open("stream_url.txt")
                .bufferedReader()
                .use { reader -> reader.readText() }
                .trim()
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    private fun initializePlayer(url: String) {
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        val mediaItem = MediaItem.fromUri(url)

        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }

    override fun onStart() {
        super.onStart()
        if (::player.isInitialized) {
            player.play()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::player.isInitialized) {
            player.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::player.isInitialized) {
            playerView.player = null
            player.release()
        }
    }
}
