# Qrio — Hamster

**Qrio** is an offline-first QR code, barcode and matrix-code scanner by **Blast Labs**.
No ads. No analytics. No account. No tracking.

**Hamster** is the first named cut of Qrio. Releases use animal names instead of
numeric version names. Hamster introduces the liquid-glass design, a new
launch experience, and a calmer, richer scanner.

Built with Kotlin + Jetpack Compose, CameraX and ML Kit Barcode Scanning.

## Features

### Scan
- QR, Aztec, Data Matrix, PDF417, Code 39/93/128, Codabar, EAN-8/13, ITF, UPC-A/E
  and every other format supported by ML Kit Barcode Scanning
- Sharp high-resolution analysis feed and a TextureView preview for less pixelation
- Photo decoding from the top bar — no storage permission needed
- Torch with a long-press glass brightness control
- Smooth pinch-to-zoom and zoom buttons
- Tap a code to focus: Qrio eases in and the world around the code falls away
- Frosted glass viewfinder with a soft blur, curved neon frame and travelling light
- Decoded page with copy, share and open (for links)
- Short confirmation tone + haptic pulse, both configurable

### Onboarding
A three-page glass onboarding flow appears on first launch. A custom Compose splash
introduces the Hamster mark before the app opens.

### Settings
Settings are grouped into pages instead of one long list:
- **Camera & scan** — front/back camera, frosted blur, high scan quality, tap-to-focus
- **Sound & feedback** — scan sound, haptics and a preview button
- **Privacy** — stop saving scans, choose retention, delete all history
- **Updates** — Wi-Fi-only GitHub Releases checks with API/feed fallback
- **About Qrio** — the Hamster story and the development team flow

Tapping **Version** ten times opens a Hamster Easter egg. Developer mode comes only
from **About Qrio → Join the development team → I accept**. There are no Android
dialogs: clear-history, quit and acceptance flows are full Compose pages.

### Navigation
Back always returns to the previous page. Back from the scanner opens the Quit Qrio
page. Pages use directional slide, fade and scale transitions.

The visual direction is liquid glass: deep plum, neon violet, warm ember, frosted
panels, glossy highlights, curved edges and quiet motion.

## Build

Open the project folder in Android Studio, or from a terminal:

```powershell
.\gradlew assembleDebug
```

Gradle 8.13 needs a JDK between 8 and 23. Use Java 21 or 22 for `JAVA_HOME` and set
Android Studio's Gradle JDK to a compatible registered JDK (for example `ms-21`) under
`File > Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK`.
Android Studio's embedded JBR is Java 25 and cannot run Gradle 8.13.

The APK is written to `app\build\outputs\apk\debug\app-debug.apk`.

Minimum SDK: 24. Compile/target SDK: 36.

## Updates setup

The updater is preconfigured for [`Jarradreg/Qrio`](https://github.com/Jarradreg/Qrio)
releases. Publish a release tagged `hamster` with an `.apk` asset to enable the
in-app download button. Animal names are ranked in release order
(`hamster → otter → fox → lynx → falcon → orca → comet`), so Qrio never offers an
older animal as an update.

Checks happen only over Wi-Fi at
`https://api.github.com/repos/<owner>/<repo>/releases/latest`. If GitHub's
unauthenticated API quota is exhausted, the app falls back to the public releases
feed (`releases.atom`) so checks still work; that path opens the release page for
downloads. The **Releases** button always opens the repository release page.

## Privacy

The `INTERNET` permission is used only by the updater, and only on Wi-Fi.
Scan data stays on the device. You can disable saving scans, set automatic retention
(7, 30 or 90 days), or delete all history from the Privacy page.
