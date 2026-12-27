package com.example.simplevideoplayer

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : AppCompatActivity() {

    private lateinit var playerView: PlayerView
    private lateinit var player: ExoPlayer
    private lateinit var buttonContainer: View

    private val preferences by lazy {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            loadUrlFileAndSave(uri)
        } else {
            Toast.makeText(
                this,
                "No file selected",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Let the video fill the whole screen.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemBars()

        playerView = findViewById(R.id.playerView)
        buttonContainer = findViewById(R.id.buttonContainer)

        player = ExoPlayer.Builder(this).build()
        playerView.player = player

        player.addListener(object : Player.Listener {

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // Hide both buttons while video is playing.
                buttonContainer.visibility =
                    if (isPlaying) View.GONE else View.VISIBLE
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("StreamUrl", "Playback failed", error)

                // Show the buttons again if playback fails.
                buttonContainer.visibility = View.VISIBLE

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

        findViewById<Button>(R.id.manualUrlButton).setOnClickListener {
            showManualUrlDialog()
        }

        playSavedUrl()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(
            window,
            window.decorView
        )

        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)

        // Re-hide the bars after returning from the file picker,
        // the URL dialog, or a temporary swipe.
        if (hasFocus) {
            hideSystemBars()
        }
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

            if (!url.startsWith("http://") &&
                !url.startsWith("https://")
            ) {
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

    private fun showManualUrlDialog() {
        val padding = (16 * resources.displayMetrics.density).toInt()

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, 0)
        }

        val urlInput = EditText(this).apply {
            hint = "https://example.com/video.m3u8"
            inputType =
                InputType.TYPE_CLASS_TEXT or
                    InputType.TYPE_TEXT_VARIATION_URI
            setSingleLine(false)
            setText(preferences.getString(KEY_STREAM_URL, ""))
            setSelection(text.length)
        }

        val pasteButton = Button(this).apply {
            text = "Paste from clipboard"
        }

        container.addView(urlInput)
        container.addView(pasteButton)

        pasteButton.setOnClickListener {
            val clipboard =
                getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

            val pastedText = clipboard.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(this@MainActivity)
                ?.toString()
                ?.trim()
                .orEmpty()

            if (pastedText.isNotEmpty()) {
                urlInput.setText(pastedText)
                urlInput.setSelection(pastedText.length)
            } else {
                Toast.makeText(
                    this@MainActivity,
                    "Clipboard does not contain text",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("Enter stream URL")
            .setView(container)
            .setPositiveButton("Play", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {
                    val url = urlInput.text.toString().trim()

                    if (!url.startsWith("http://") &&
                        !url.startsWith("https://")
                    ) {
                        urlInput.error =
                            "Enter a URL starting with http:// or https://"
                        return@setOnClickListener
                    }

                    preferences.edit()
                        .putString(KEY_STREAM_URL, url)
                        .apply()

                    dialog.dismiss()
                    playUrl(url)
                }
        }

        dialog.show()
    }

    private fun playSavedUrl() {
        val savedUrl = preferences.getString(KEY_STREAM_URL, null)

        if (savedUrl.isNullOrBlank()) {
            Toast.makeText(
                this,
                "No saved URL. Select a file or enter a URL.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        playUrl(savedUrl)
    }

    private fun playUrl(url: String) {
        try {
            // Hide the button container as soon as playback starts loading.
            buttonContainer.visibility = View.GONE

            val mediaItem = MediaItem.fromUri(url)

            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true

        } catch (e: Exception) {
            Log.e("StreamUrl", "Could not start playback", e)

            buttonContainer.visibility = View.VISIBLE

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
