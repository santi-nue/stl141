package com.example.simplevideoplayer

import android.os.Bundle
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

        // Replace this with your actual video stream URL.
        // Examples:
        // HLS:  https://example.com/stream.m3u8
        // DASH: https://example.com/stream.mpd
        // MP4:  https://example.com/video.mp4
        val streamUrl = "https://example.com/video.m3u8"

        initializePlayer(streamUrl)
    }

    private fun initializePlayer(url: String) {
        // Create the ExoPlayer instance.
        player = ExoPlayer.Builder(this).build()

        // Attach the player to the PlayerView.
        playerView.player = player

        // Create a media item from the stream URL.
        val mediaItem = MediaItem.fromUri(url)

        // Set the media item and prepare the player.
        player.setMediaItem(mediaItem)
        player.prepare()

        // Start playback automatically when ready.
        player.playWhenReady = true
    }

    override fun onStart() {
        super.onStart()
        // Resume playback when the activity becomes visible again.
        if (::player.isInitialized) {
            player.play()
        }
    }

    override fun onStop() {
        super.onStop()
        // Pause playback when the activity is no longer visible.
        if (::player.isInitialized) {
            player.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Release the player and its resources.
        if (::player.isInitialized) {
            playerView.player = null
            player.release()
        }
    }
}
