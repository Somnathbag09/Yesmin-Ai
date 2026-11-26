# YESMIN AI

Android app built with Kotlin, Jetpack Compose, Material 3, Hilt, Room and DataStore. Gemini is the configured AI provider.

## Build status

This source has not yet been verified by a successful Android build. The GitHub Actions workflow builds the debug APK and runs unit tests; inspect the workflow result before installing the APK.

## Build APK with GitHub

1. Create a GitHub repository.
2. Upload the **contents of this project folder** to the repository root (the `.github`, `app`, `gradle` folders and the root Gradle files must be visible at the top level).
3. Push to `main`/`master`, or open **Actions → Build YESMIN AI APK → Run workflow**.
4. When the workflow succeeds, open its run and download the `yesmin-ai-debug-apk` artifact.
5. Extract the artifact ZIP to get the APK. Install the debug APK on an Android device (Android 8.0 / API 26 or newer).

The workflow installs JDK 17 and Android SDK 34 and runs unit tests before creating the debug APK.

## Implemented in this build

- Chat: Gemini streaming, Markdown/code display, copy, regenerate, edit prompt, stop, history, delete, voice input
- Voice screen: speech-to-text, Gemini response, text-to-speech, continuous mode and interrupt
- Phone control through supported Android intents: open apps, camera, settings and app info
- YouTube search/open and YouTube Music launcher
- User-controlled local memory functions
- Settings: assistant name, language, personality, encrypted Gemini key, connection test and model settings
- Gaming launcher for Free Fire, Free Fire MAX, PUBG Mobile and BGMI, plus AI tips
- Home dashboard with device information and recent chats

## Not implemented yet

Accessibility-based screen control, wake word, Gemini Live, ElevenLabs, image/file analysis, Gmail/Calendar, reminders/alarms, coding workspace/editor, autonomous agent, light theme/accent colors, app lock and database migrations beyond v1 remain planned/not implemented.

## Gemini setup

Open Settings in the app and add your own Gemini API key. Do not commit API keys to GitHub. The default model configured in source is `gemini-2.5-flash`; verify available models using the in-app model loading/connection settings.

## More build information

See `TERMUX_BUILD.md` for the Termux route.
