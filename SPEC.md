# Project Specification: Android Video Stream Player

## Instruction for the LLM

Generate a complete, compilable Android project called **Video Stream Player**.

The project must implement a simple application for playing a video stream from a URL. The URL can be selected from a local text file, entered manually, pasted from the clipboard, or chosen from a history of recent URLs.

Return every required file with its exact path and complete contents. Do not provide incomplete snippets or comments such as “add the rest here.”

---

## 1. Objective

Create a native Android application that:

- Plays video streams from a URL.
- Allows the user to select a `.txt` file containing the URL.
- Allows the user to type or paste a URL manually.
- Remembers the last played URL.
- Keeps a history of the 10 most recent URLs.
- Displays video in immersive fullscreen mode.
- Hides its buttons while video is playing.

The application should be small, functional, and easy to maintain. Do not include features that are not requested.

---

## 2. Platform and required technologies

- Language: **Kotlin**
- UI: **Android Views with XML**
- Do not use Jetpack Compose
- Player: **AndroidX Media3 ExoPlayer**
- Media3 version: **1.4.1**
- `compileSdk`: **35**
- `targetSdk`: **35**
- `minSdk`: **24**
- JDK: **17**
- Android Gradle Plugin: **8.7.3**
- Kotlin: **2.0.21**
- Gradle: **8.9**
- Base package: `com.example.videoplayer`
- Visible app name: `Video Stream Player`

### Required dependencies

```kotlin
implementation("androidx.core:core-ktx:1.15.0")
implementation("androidx.appcompat:appcompat:1.7.0")
implementation("androidx.activity:activity-ktx:1.9.3")
implementation("androidx.media3:media3-exoplayer:1.4.1")
implementation("androidx.media3:media3-ui:1.4.1")
implementation("androidx.media3:media3-exoplayer-hls:1.4.1")
```

The `media3-exoplayer-hls` module is required for playing `.m3u8` HLS streams.

---

## 3. Architecture

The application must contain a single Activity:

```text
MainActivity
```

There is no need to use MVVM, Room, Retrofit, dependency injection, or multiple modules.

The logic may reside in `MainActivity`, organized into clear private methods.

### Minimum expected structure

```text
VideoStreamPlayer/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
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

---

## 4. User interface

The screen must contain:

1. A `PlayerView` that fills the entire screen.
2. A button container in the top-right corner.
3. Three buttons inside the container:
   - **Enter URL**
   - **Select URL file**
   - **Recent**

The container must be vertical so that all three buttons fit on small screens.

### Required layout

The root layout must be a `FrameLayout` with a black background.

The `PlayerView` must use `match_parent` for both width and height.

The button container must use:

```xml
android:layout_gravity="top|end"
android:layout_margin="16dp"
android:orientation="vertical"
```

Each button must have a top margin of `8dp`, except the first one.

### Required IDs

```text
playerView
buttonContainer
manualUrlButton
selectFileButton
recentButton
```

### Required strings

```xml
<string name="app_name">Video Stream Player</string>
<string name="select_url_file">Select URL file</string>
<string name="enter_url">Enter URL</string>
<string name="recent_urls">Recent</string>
```

---

## 5. Video playback

Use Media3 `ExoPlayer`.

The player must:

- Be created in `onCreate`.
- Be attached to the `PlayerView`.
- Play a URL through `MediaItem.fromUri(url)`.
- Call `prepare()` and set `playWhenReady = true`.
- Pause in `onStop`.
- Resume in `onStart` if the player has already been initialized.
- Be released in `onDestroy`.
- Set `playerView.player = null` before calling `release()`.

### Expected formats

- HLS: `.m3u8`
- DASH: `.mpd`, if the DASH module is added
- MP4 and other progressive formats supported by ExoPlayer

The delivered app must include HLS support.

---

## 6. File selection with the Storage Access Framework

Use:

```kotlin
ActivityResultContracts.OpenDocument()
```

Open the picker with:

```kotlin
openDocumentLauncher.launch(arrayOf("text/plain"))
```

When a file is selected:

1. Read its contents with `contentResolver.openInputStream(uri)`.
2. Use `bufferedReader().use { it.readText() }`.
3. Apply `.trim()` to the content.
4. Verify that it is not empty.
5. Verify that it starts with `http://` or `https://`.
6. Save the URL in `SharedPreferences`.
7. Play the URL.

### Rules

- Do not request storage permissions.
- Do not save the file URI.
- Save only the URL text.
- Show a clear message if the file is empty or does not contain a valid URL.

---

## 7. Manual URL entry and pasting

The **Enter URL** button must open an `AlertDialog` containing:

- A title: `Enter stream URL`
- An `EditText` for the URL
- A **Paste from clipboard** button
- A positive **Play** button
- A negative **Cancel** button

### Dialog behavior

- The `EditText` must use:

```kotlin
InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
```

- The field must allow multiple lines and text selection.
- If a saved URL exists, it must be shown as the initial text.
- The user must be able to paste by long-pressing or by using the paste button.

### Paste from clipboard button

It must:

1. Obtain `ClipboardManager` through `getSystemService`.
2. Read `primaryClip`.
3. Verify that `itemCount > 0`.
4. Convert the first item with `coerceToText`.
5. Insert the text into the `EditText`.
6. Show a message if the clipboard is empty.

### Validation when Play is pressed

- Apply `.trim()`.
- Reject URLs that do not start with `http://` or `https://`.
- Show the error on the `EditText` itself with `setError`.
- If valid:
  - Save it in `SharedPreferences`.
  - Close the dialog.
  - Play the URL.

The dialog must not close when Play is pressed if the URL is invalid.

---

## 8. Persistence with SharedPreferences

Use the file:

```text
video_stream_preferences
```

### Required keys

| Key | Type | Purpose |
|---|---|---|
| `stream_url` | String | Last played URL |
| `recent_urls` | JSON String | Array containing up to 10 recent URLs |

The application must remember the last URL and play it automatically when opened.

If no URL is saved, show:

```text
No saved URL. Select a file or enter a URL.
```

There is no need to save the selected file's URI or request persistent permissions.

---

## 9. Recent URL history

The history must:

- Store a maximum of **10 URLs**.
- Be stored as a `JSONArray` converted to a String.
- Contain no duplicates.
- Place the most recent URL first.
- Update every time a URL is played.

### Expected behavior

When adding a URL:

1. Read the current history.
2. Remove the URL if it already exists.
3. Insert it at the beginning.
4. Remove items until no more than 10 remain.
5. Save the new JSON in `SharedPreferences`.

### Recent URLs dialog

The **Recent** button must open an `AlertDialog` with:

- Title: `Recent URLs`
- A list of URLs.
- Negative button: `Close`.

When a URL is tapped:

1. Close the dialog.
2. Play the URL.
3. Move it to the top of the history.

If the history is empty, show:

```text
No recent URLs yet
```

---

## 10. Immersive fullscreen

Hide the status bar and navigation bar.

Use:

```kotlin
WindowCompat.setDecorFitsSystemWindows(window, false)

val controller = WindowCompat.getInsetsController(
    window,
    window.decorView
)

controller.systemBarsBehavior =
    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

controller.hide(WindowInsetsCompat.Type.systemBars())
```

The activity must hide the bars again in:

```kotlin
override fun onWindowFocusChanged(hasFocus: Boolean)
```

when `hasFocus` is `true`.

The user must be able to reveal the bars temporarily by swiping from the edge of the screen.

---

## 11. Button visibility

All three buttons must be hidden together using the `buttonContainer`.

### Rules

- Visible when the app opens if playback is not active.
- Hidden as soon as a URL is requested for playback.
- Hidden while video is playing.
- Visible when the user pauses the video.
- Visible if a playback error occurs.

Use a `Player.Listener` and `onIsPlayingChanged`.

---

## 12. Error handling

Add a `Player.Listener` with `onPlayerError`.

When an error occurs:

1. Log the error to Logcat with the tag `StreamUrl`.
2. Show a `Toast` containing `error.errorCodeName`.
3. Show the button container again.

Errors while reading the file must be caught with `try/catch`, logged to Logcat, and shown to the user without closing the app.

Errors while starting playback must also be caught.

Use the Logcat tag:

```text
StreamUrl
```

---

## 13. AndroidManifest.xml

It must include:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

The application must use:

```xml
android:theme="@style/Theme.VideoStreamPlayer"
```

The main activity must be exported and contain the launcher intent filter.

Do not include storage permissions.

---

## 14. Theme

Use a theme without an ActionBar:

```xml
<style name="Theme.VideoStreamPlayer"
    parent="Theme.AppCompat.DayNight.NoActionBar" />
```

Material Components are not required.

---

## 15. Sample URL file

Include this file in the repository:

```text
sample/stream_url.txt
```

With this exact content:

```text
https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8
```

The README must explain that the file:

- Must be plain text.
- Must have a `.txt` extension.
- Must contain only the URL.
- Must not include titles, quotation marks, or comments.
- Can be saved in Downloads, Documents, or any location accessible through the system picker.

---

## 16. README.md

The project must include a README with:

- Project description.
- Main features.
- Requirements.
- Dependencies.
- Project structure.
- URL file example.
- Instructions for selecting the file.
- Instructions for entering or pasting a URL.
- How to use the history.
- Fullscreen behavior.
- Data persistence.
- Permissions.
- How to build and run.
- Troubleshooting.
- Security notes.
- License.

It must mention the common error:

```text
java.lang.ClassNotFoundException: androidx.media3.exoplayer.hls
```

And explain that it is fixed by adding `media3-exoplayer-hls`.

---

## 17. Restrictions

The LLM must not:

- Add authentication.
- Add advertisements.
- Add analytics.
- Add databases.
- Add video downloads.
- Add background playback.
- Add Picture-in-Picture.
- Add Jetpack Compose.
- Request storage permissions.
- Save the selected file's URI.
- Use external libraries other than AndroidX or Media3.
- Create multiple Activities.
- Create multiple Gradle modules.

---

## 18. Acceptance criteria

The project is correct if it meets all of the following:

- [ ] It compiles without errors in Android Studio.
- [ ] It runs on a device or emulator with API 24 or higher.
- [ ] It plays the HLS test stream.
- [ ] The **Select URL file** button opens the system picker.
- [ ] A `.txt` file can be selected.
- [ ] The URL read from the file is played.
- [ ] The URL is saved and played automatically when the app is reopened.
- [ ] The **Enter URL** button opens a working dialog.
- [ ] A URL can be entered manually.
- [ ] A URL can be pasted from the clipboard.
- [ ] Invalid URLs are rejected with a message.
- [ ] The **Recent** button shows up to 10 URLs.
- [ ] Duplicate URLs do not appear twice.
- [ ] The most recent URL appears first.
- [ ] Selecting a recent URL plays it.
- [ ] The status bar and navigation bar are hidden.
- [ ] The bars can be revealed temporarily with a swipe.
- [ ] The buttons hide during playback.
- [ ] The buttons reappear when playback is paused.
- [ ] The buttons reappear if an error occurs.
- [ ] No storage permissions are requested.
- [ ] The README explains installation and usage.

---

## 19. Deliverables

The LLM must return:

1. The complete file tree.
2. The complete contents of every text file.
3. The Gradle files.
4. `AndroidManifest.xml`.
5. `MainActivity.kt`.
6. `activity_main.xml`.
7. `strings.xml`.
8. `themes.xml`.
9. `README.md`.
10. `sample/stream_url.txt`.

It must not omit imports, dependencies, or files required for compilation.

---

## 20. Short prompt for the LLM

If you need a condensed version, use this text:

> Generate a complete Android project in Kotlin using Views and XML called Video Stream Player. Use Media3 ExoPlayer 1.4.1 with the `media3-exoplayer`, `media3-ui`, and `media3-exoplayer-hls` modules. The app must have a single Activity with a fullscreen `PlayerView` and three buttons in a vertical container: Enter URL, Select URL file, and Recent. It must play HLS, MP4, and other formats supported by ExoPlayer. The Select URL file button must use `ActivityResultContracts.OpenDocument` to choose a `text/plain` file, read its contents with `contentResolver.openInputStream`, validate that it starts with `http://` or `https://`, save the URL in `SharedPreferences`, and play it. The Enter URL button must open an `AlertDialog` with an `EditText`, a paste-from-clipboard button, and URL validation. The Recent button must show the 10 most recent URLs stored as a `JSONArray` in `SharedPreferences`, without duplicates and with the most recent first. The app must remember the last URL and play it when opened. It must hide the status and navigation bars with `WindowInsetsControllerCompat` and hide them again in `onWindowFocusChanged`. The button container must hide while video is playing and reappear when paused or when an error occurs. Include `INTERNET` in the manifest, with no storage permissions. Use `minSdk 24`, `compileSdk 35`, AGP 8.7.3, Kotlin 2.0.21, and Gradle 8.9. Return all complete files, including the README, layout, strings, themes, manifest, Gradle files, and a sample `sample/stream_url.txt` containing `https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8`. Do not use Compose, databases, multiple Activities, or external libraries.
