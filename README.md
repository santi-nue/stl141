# Video Stream Player

A simple Android video streaming app built with Kotlin and AndroidX Media3 ExoPlayer.

The app plays a video stream from a URL. The URL can be selected from a local text file, entered manually, pasted from the clipboard, or chosen from a list of recently played URLs.

## Features

- Play HLS (`.m3u8`), DASH (`.mpd`), and progressive video URLs supported by ExoPlayer
- Select a stream URL from a plain text file using Android's Storage Access Framework
- Enter or paste a stream URL manually
- Remember the last played URL across app restarts
- Keep a history of the 10 most recent URLs
- Hide the status bar and navigation bar for immersive fullscreen playback
- Hide the on-screen buttons automatically while video is playing
- Show the buttons again when playback is paused or fails
- No storage permission required
- No internet permission prompt; only the standard `INTERNET` permission is declared

## Requirements

- Android Studio
- Android SDK 35
- Minimum Android version: Android 7.0 (API 24)
- JDK 17
- Internet connection for streaming

## Dependencies

The app uses the following main dependencies:

```kotlin
implementation("androidx.core:core-ktx:1.15.0")
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("androidx.activity:activity-ktx:1.9.3")
implementation("androidx.media3:media3-exoplayer:1.4.1")
implementation("androidx.media3:media3-ui:1.4.1")
implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
```

The `media3-exoplayer-hls` module is required for `.m3u8` HLS streams. Without it, playback fails with:

```text
java.lang.ClassNotFoundException: androidx.media3.exoplayer.hls
```

For DASH (`.mpd`) streams, add:

```kotlin
implementation("androidx.media3:media3-exoplayer-dash:1.4.1")
```

## Project structure

```text
VideoStreamPlayer/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
├── gradlew
├── gradlew.bat
├── README.md
├── sample/
│   └── stream_url.txt
└── app/
    ├── build.gradle.kts
    └── src/
        └── main/
            ├── AndroidManifest.xml
            ├── java/
            │   └── com/
            │       └── example/
            │           └── videoplayer/
            │               └── MainActivity.kt
            └── res/
                ├── layout/
                │   └── activity_main.xml
                └── values/
                    ├── strings.xml
                    └── themes.xml
```

## URL file example

Create a plain text file named `stream_url.txt`.

The file must contain only the stream URL, with no labels, comments, or quotation marks:

```text
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
```

A copy is included in this repository:

```text
sample/stream_url.txt
```

The public test URL above is a sample HLS stream. Replace it with your own stream URL.

### Where to put the file on the device

The app uses Android's system file picker, so the file can be placed in any folder the picker can access, including:

- `Downloads`
- `Documents`
- The root of internal storage

On a physical device, copy `stream_url.txt` to the Downloads folder. On an emulator, drag the file onto the emulator window or use Android Studio's Device Explorer to place it in `/sdcard/Download/`.

### Supported file contents

Valid examples:

```text
https://example.com/live/stream.m3u8
```

```text
https://example.com/video/video.mp4
```

```text
https://example.com/stream/manifest.mpd
```

Invalid examples:

```text
My video: https://example.com/video.mp4
```

```text
"https://example.com/video.mp4"
```

```text
www.example.com/video.mp4
```

The URL must begin with `http://` or `https://`. HTTPS is strongly recommended.

## How to use the app

### Select a URL file

1. Launch the app.
2. Tap **Select URL file**.
3. Choose the `stream_url.txt` file from the system file picker.
4. Playback starts automatically.

The URL text is read from the file and saved in `SharedPreferences`. On later launches, the app plays the saved URL automatically. You do not need to reselect the file.

### Enter or paste a URL

1. Tap **Enter URL**.
2. Type a stream URL, long-press the text field and choose **Paste**, or tap **Paste from clipboard**.
3. Tap **Play**.

The URL is validated, saved, and played immediately.

### Use recent URLs

1. Tap **Recent**.
2. Select any URL from the list.

The app stores the 10 most recent URLs. Duplicate URLs are moved to the top instead of being added twice. The most recently played URL appears first.

## Playback controls

The app uses Media3's default `PlayerView` controller. Tap the video to show the playback controls, including:

- Play and pause
- Seek bar
- Current position and duration
- Fullscreen-style immersive playback

The app's own buttons are hidden while video is playing. They reappear when playback is paused or when an error occurs.

## Fullscreen behavior

The app hides the Android status bar and navigation bar using immersive mode.

The bars can be revealed temporarily by swiping from the edge of the screen. They hide again automatically.

The activity re-hides the system bars after:

- Returning from the file picker
- Closing the URL dialog
- Regaining window focus

## Data storage

The app stores two values in `SharedPreferences`:

| Key | Purpose |
|---|---|
| `stream_url` | The most recently played stream URL |
| `recent_urls` | A JSON array containing up to 10 recent URLs |

No video files or stream contents are downloaded or stored.

## Permissions

The app declares only:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

No storage permission is required. The user grants access to the selected text file through Android's Storage Access Framework.

## Build and run

1. Open the project in Android Studio.
2. Allow Gradle sync to complete.
3. Connect a device or start an emulator with internet access.
4. Click **Run**.

To build a debug APK from the command line:

```bash
./gradlew assembleDebug
```

The APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Troubleshooting

### `ClassNotFoundException: androidx.media3.exoplayer.hls`

Add the HLS dependency and sync Gradle:

```kotlin
implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
```

### `ClassNotFoundException: androidx.media3.exoplayer.dash`

Add the DASH dependency for `.mpd` streams:

```kotlin
implementation("androidx.media3:media3-exoplayer-dash:1.4.1")
```

### The app says the selected file is empty

Make sure the text file contains the URL and nothing else. Avoid saving it as a Word document or PDF.

### The app says the file does not contain a valid HTTP URL

The first characters must be `http://` or `https://`. Do not include a title, quotation marks, or extra text before the URL.

### Playback fails with a network error

- Confirm the phone or emulator has internet access.
- Open the stream URL in a browser to check that it is reachable.
- Confirm the stream is publicly accessible or that you have the required authentication token.
- Check Logcat using the `StreamUrl` tag for the detailed error.

### The stream works in a browser but not in the app

Some websites wrap the video in a webpage. The app needs the direct media stream URL, not the page URL.

For example, use:

```text
https://example.com/video/playlist.m3u8
```

Instead of:

```text
https://example.com/watch/my-video
```

### Buttons remain visible during playback

The buttons hide when the player reports that playback has started. During initial buffering, they may remain visible briefly. If playback never starts, check Logcat for a player error.

### System bars reappear

Swipe them away or switch away from the app and back. The activity hides them again when it regains focus.

## Security notes

- Only play streams you are authorized to access.
- Avoid using plain HTTP streams on untrusted networks.
- Do not hard-code private tokens or credentials in the source code or README.
- The sample URL in this repository is a public test stream and is not affiliated with this project.

## License

This project is provided for educational purposes. Add your preferred license file if you plan to distribute it publicly.
