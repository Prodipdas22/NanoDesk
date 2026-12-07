# NanoDesk

NanoDesk is an Android browser foundation built with Kotlin, Jetpack Compose and Android WebView.

## Features in V1.0
- WebView browser with URL/search field
- Multiple tabs (each tab retains its WebView while open)
- Back, forward, reload and new tab
- Bookmarks and browsing history
- Dark theme and desktop user-agent toggle
- GitHub Actions debug APK build

## Requirements
- JDK 17
- Gradle 8.9
- Android SDK Platform 35
- Minimum Android API 26

## Build locally
From the repository root:

```bash
gradle --no-daemon :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Build on GitHub using an Android phone
1. Create a GitHub repository named `NanoDesk`.
2. Upload the contents of this project to the repository root.
3. Ensure the default branch is `main` or `master`.
4. Open the repository's **Actions** tab.
5. Select **Build NanoDesk APK** and choose **Run workflow**, or push a commit.
6. Open the completed workflow run.
7. Under **Artifacts**, download `NanoDesk-debug-apk`.
8. Extract the ZIP and install `app-debug.apk` on your Android device.

## Architecture extension points
- `BrowserController`: browser configuration and navigation.
- `BrowserTab`: per-tab state and WebView ownership.
- `BrowserRepository`: persistence for bookmarks, history and settings.
- Future `developer/` package: DOM inspector, console and network tools.
- Future `automation/` package: script runner, action runner, recorder and workflow player.
- Future `remote/` package: authenticated Playwright API client.

## Security notes
- WebView debugging is not enabled in release builds.
- No JavaScript-to-native bridge is exposed.
- File and content access are disabled.
- Mixed HTTP/HTTPS content is blocked.
- Only HTTP and HTTPS navigation is kept inside WebView.
- This is a V1.0 foundation, not a hardened privacy browser. Add download handling,
  permission prompts, Safe Browsing checks, and additional navigation policy before
  distributing a public release.

## Version
1.0.0 (debug foundation)
