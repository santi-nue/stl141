package com.example.simplevideoplayer

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer

    private val preferences by lazy {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            loadUrlFileAndSave(uri)
        } else {
            Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                Log.e("StreamUrl", "Playback failed", error)
                Toast.makeText(
                    this@MainActivity,
                    "Playback failed: ${error.errorCodeName}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })

        findViewById<Button>(R.id.selectFileButton).setOnClickListener {
            openDocumentLauncher.launch(arrayOf("text/plain"))
        }

        playSavedUrl()
    }

    private fun loadUrlFileAndSave(uri: Uri) {
        try {
            val url = contentResolver
                .openInputStream(uri)
                ?.bufferedReader()
                ?.use { reader -> reader.readText() }
                ?.trim()
                .orEmpty()

            if (url.isBlank()) {
                Toast.makeText(
                    this,
                    "The selected file is empty",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                Toast.makeText(
                    this,
                    "The file does not contain a valid HTTP URL",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            preferences.edit()
                .putString(KEY_STREAM_URL, url)
                .apply()

            playUrl(url)

        } catch (e: Exception) {
            Log.e("StreamUrl", "Could not read selected file", e)
            Toast.makeText(
                this,
                "Could not read the selected file: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun playSavedUrl() {
        val savedUrl = preferences.getString(KEY_STREAM_URL, null)

        if (savedUrl.isNullOrBlank()) {
            Toast.makeText(
                this,
                "No saved URL. Select a URL file.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        playUrl(savedUrl)
    }

    private fun playUrl(url: String) {
        try {
            val mediaItem = MediaItem.fromUri(url)

            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true

        } catch (e: Exception) {
            Log.e("StreamUrl", "Could not start playback", e)
            Toast.makeText(
                this,
                "Could not start playback: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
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

    companion object {
        private const val PREFS_NAME = "video_stream_preferences"
        private const val KEY_STREAM_URL = "stream_url"
    }
}
