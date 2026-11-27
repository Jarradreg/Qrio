# Qrio

**Qrio** is an offline-first QR code, barcode and matrix-code scanner by **Blast Labs**.
No ads. No analytics. No account. No tracking.

Built with Kotlin + Jetpack Compose, CameraX and ML Kit Barcode Scanning.

## Features

### Scan
- QR code, Aztec, Data Matrix, PDF417, Code 39/93/128, Codabar, EAN-8/13, ITF, UPC-A/E
- Torch (shown only when the device supports it)
- Smooth pinch-to-zoom and zoom +/- controls
- Scan from a photo via the Android photo picker (no storage permission needed)
- Clear message and retry options when a photo contains no code
- Front/back camera, with a quick flip button on the scanner
- Tap-to-focus rings when Focus Mode (Beta) is on
- Cinematic viewfinder: film perforations, corner brackets, travelling scan line and compact progress
- Result sheet with copy, share and open (for links)
- Short confirmation tone + haptic pulse, both configurable

### Offline
Everything except update checks works with no connection: scanning, photo decoding,
history and all settings. History is stored locally on the device.

### Settings
- **Updates** — checks GitHub Releases for a newer version over Wi-Fi only; shows
  version, release notes and a download/open link. Shows an "update available" badge
  in Settings when a newer release is found.
- **Developer mode** — tap the *version* row five times. Unlocks editable GitHub
  owner/repo fields and a force-check button.
- **Sound & image** — scan sound, haptics, cinematic dim, Focus Mode (Beta), scan quality
- **Camera** — front or back

### Navigation
Back always returns to the previous page. Back from the main scanner asks for
confirmation before closing the app.

The visual direction is cinematic and analog: black film-stock base, amber/gold glow,
editorial uppercase headings and sentence-case body copy.

## Build

Open the project folder in Android Studio, or from a terminal:

```powershell
.\gradlew assembleDebug
```

Gradle 8.13 needs a JDK between 8 and 23. Use Java 21 or 22 for `JAVA_HOME` and set
Android Studio's Gradle JDK to a compatible registered JDK (for example `ms-21`) under
`File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK`.
Android Studio's embedded JBR is Java 25 and cannot run Gradle 8.13, so do not select
the embedded JDK.

The APK is written to `app\build\outputs\apk\debug\app-debug.apk`.

Minimum SDK: 24. Compile/target SDK: 36.

## Updates setup

The updater is preconfigured for [`Jarradreg/Qrio`](https://github.com/Jarradreg/Qrio)
releases. Change the owner and repo in **Settings → Developer** (tap Version five times)
to point at your own repository. Publish a release with an `.apk` asset to enable the
in-app download button; without one, the app opens the release page instead.

Releases are checked only on Wi-Fi, at
`https://api.github.com/repos/<owner>/<repo>/releases/latest`. If GitHub's unauthenticated
API quota is exhausted, the app falls back to the public releases feed
(`releases.atom`) so checks still work; that path opens the release page for downloads.
If you are offline or the check fails, the Updates page says so and scanning stays fully usable.

## Privacy

The `INTERNET` permission is used only by the updater, and only on Wi-Fi.
No scan data ever leaves the device.
