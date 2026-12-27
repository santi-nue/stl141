package com.example.simplevideoplayer

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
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
            rememberUri(uri)
            loadStreamUrlFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerView = findViewById(R.id.playerView)
        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        findViewById<Button>(R.id.selectFileButton).setOnClickListener {
            openDocumentLauncher.launch(arrayOf("text/plain"))
        }

        restoreSavedFile()
    }

    private fun rememberUri(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Could not keep permanent access to this file",
                Toast.LENGTH_LONG
            ).show()
        }

        preferences.edit()
            .putString(KEY_STREAM_FILE_URI, uri.toString())
            .apply()
    }

    private fun restoreSavedFile() {
        val savedUri = preferences.getString(KEY_STREAM_FILE_URI, null)
            ?: return

        try {
            loadStreamUrlFromUri(Uri.parse(savedUri))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "The saved file is no longer available. Select it again.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun loadStreamUrlFromUri(uri: Uri) {
        try {
            val streamUrl = contentResolver
                .openInputStream(uri)
                ?.bufferedReader()
                ?.use { reader -> reader.readText() }
                ?.trim()
                .orEmpty()

            if (streamUrl.isBlank()) {
                Toast.makeText(
                    this,
                    "The selected file is empty",
                    Toast.LENGTH_LONG
                ).show()
                return
            }

            val mediaItem = MediaItem.fromUri(streamUrl)

            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Could not read the saved stream URL file",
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
        private const val KEY_STREAM_FILE_URI = "stream_file_uri"
    }
}
