<p align="center"><img src="docs/banner.en.png" width="100%" alt="Madoe: a window into your stories"></p>

# Madoe - Comic and Manga Reader

<p align="center"><a href="README.md">Português</a> · <b>English</b></p>

[![Build and test](https://github.com/theux-dev/madoe/actions/workflows/build.yml/badge.svg)](https://github.com/theux-dev/madoe/actions/workflows/build.yml)

Android · Kotlin · Jetpack Compose · Material 3 · 100% offline

## About

**Madoe** is a comic reader for Android that reads comics, graphic novels, manga and other comic
files stored on the device itself, with no account, no internet and no ads. The name combines 窓
(*mado*, "window") and 絵 (*e*, "picture"): the window through which you see the stories.

The project started as a personal reader, for reading comics and manga on the bus and in the car, and
grew into a complete app, with a library, collections, a reader with several modes and file
management. It is published here as a portfolio project.

## Download

The latest APK is on the [Releases](https://github.com/theux-dev/madoe/releases) page. It requires
Android 8.0 or newer.

1. Download the `.apk` file of the latest version.
2. Open the file on your phone. The first time, Android asks you to allow installing apps from the
   browser or the file manager (the "unknown sources" warning).
3. If Google Play Protect shows a warning, it is because the app is new and does not come from the
   Play Store: choose to install anyway if you trust the source.

The APK is offered for personal use and testing, free of charge. It may not be modified or
redistributed (see [Copyright and Usage](#copyright-and-usage)). The SHA-256 hash of each APK is in
the Release notes, so you can check that the downloaded file is the original one.

Found a problem? Use **Settings > About > Send feedback** in the app (through GitHub or by email, no
account needed) or open an [issue](https://github.com/theux-dev/madoe/issues).

## Features

**Library**

- Importing files through Android's document picker and adding folders, which are scanned when the
  app opens (the scan can be turned off in Settings) or on demand.
- Formats: CBZ, CBR (RAR), CB7 (7z), CBT (TAR), ZIP, PDF and loose images (JPG, PNG and WebP). The file
  type is detected from its **content**, not its extension: a `.cbr` that is actually a ZIP opens
  normally.
- Covers generated from the first page; format, size, page count and progress information.
- Title, series and number read from the `ComicInfo.xml` that many comics carry inside the file (CBZ,
  CBR, CB7 and CBT), so the library shows the right name, such as "Berserk #5".
- Search by title and sorting by name, recently added or last read.
- Favorites, collections (create, rename, delete and organize titles), renaming titles and
  **removing from the library without deleting the original file**.
- Screens for Recent ("Continue reading" and "Recently added"), Files, Favorites, Collections and
  title Details.

**Reader**

- Page-by-page and continuous vertical scroll modes.
- Reading direction from left to right (comics) or right to left (manga).
- Page fit to the screen width or height; pinch zoom (up to 5x) and double-tap zoom, both in
  page-by-page mode and in continuous scroll.
- Navigation by gestures, by tapping the sides of the screen and by buttons; page slider, "go to
  page" and page bookmarks.
- Night mode, reader orientation (automatic, portrait or landscape), full screen and screen kept on
  while reading.
- Progress is saved on every page, and reading resumes exactly where you stopped.
- **Save the page as an image** (⋮ menu in the reader): writes the page's original image to the
  gallery, in the Madoe folder, without recompression and without asking for any permission
  (Android 10 or newer). For PDFs, the page is rendered in high resolution and saved as a PNG.
- Adjustable reader background: from the theme, black, dark gray, paper or white.
- Unreadable or corrupted pages show a notice with a retry option, without crashing the app.

**Settings**

- Light, dark or system theme; reading preferences saved between sessions.
- Color palettes: Madoe, Paper, Ocean, Forest and Sakura, in light and dark modes, plus "System
  colors" (Material You) on Android 12 or newer. The contrast of each palette is checked by automated
  tests.
- Choice of app icon (Madoe, Paper, Ocean or Sakura), with a one-color version for the themed icons of
  Android 13 or newer. Switching uses `activity-alias`, needs no permissions and does not restart the
  app.
- Interface in Portuguese and English, following the device language. On Android 13 or newer you can
  also pick the language for the app alone, in the system settings.
- Management of watched folders and storage (generated covers and temporary cache).
- Introduction on first launch.
- Feedback from inside the app (Settings > About > Send feedback): opens a new GitHub issue or your email
  app, already filled in with your description and, if you choose, the device information and the log of
  the last unexpected close. You see everything before sending, and nothing leaves the app on its own.
- Third-party licenses screen (in Settings > About).

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/recentes.png" width="200" alt="Recent screen, showing the comics in progress"><br><sub>Recent</sub></td>
    <td align="center"><img src="docs/screenshots/arquivos.png" width="200" alt="Files screen, showing the library list"><br><sub>Files</sub></td>
    <td align="center"><img src="docs/screenshots/colecoes.png" width="200" alt="Collections screen, showing a collection"><br><sub>Collections</sub></td>
    <td align="center"><img src="docs/screenshots/leitor.jpg" width="200" alt="Reader opened on a comic cover, with the controls visible"><br><sub>Reader</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/configuracoes-1.png" width="200" alt="Settings: appearance, library and storage"><br><sub>Settings</sub></td>
    <td align="center"><img src="docs/screenshots/configuracoes-2.png" width="200" alt="Settings: reading options and the About section"><br><sub>Reading and About</sub></td>
    <td align="center"><img src="docs/screenshots/abertura.png" width="200" alt="Launch screen with the Madoe icon"><br><sub>Launch</sub></td>
  </tr>
</table>

Screenshots were taken with the system dark theme and with the app in Portuguese. Only covers of the
sample comics appear on the screens (see the next section).

### Palettes and icons

Illustrations built from the app's real colors and drawings (they are not screenshots).

<p align="center"><img src="docs/screenshots/paletas.png" width="720" alt="The five Madoe color palettes, in light and dark modes, applied to the Recent screen"></p>
<p align="center"><sub>The five palettes, in light and dark modes. On Android 12 or newer there is also "System colors", which is not shown here.</sub></p>

<p align="center"><img src="docs/screenshots/icones.png" width="540" alt="The four Madoe icons: default, Paper, Ocean and Sakura, and the one-color version"></p>
<p align="center"><sub>The four icons to choose from in Settings &gt; Appearance.</sub></p>

## Sample comics

Madoe **does not include any comics**. The examples used in tests and demonstrations are old works,
in the public domain or stated to be:

| Work | Author / publisher | Year | Status |
|---|---|---|---|
| *As Aventuras de Nhô-Quim* (chapter I) | Angelo Agostini, *Vida Fluminense* | 1869 | Public domain (the author died in 1910) |
| *Little Nemo in Slumberland* | Winsor McCay, Sunday strips in US newspapers | 1905 to 1914 | Public domain (the author died in 1934) |
| *Funny Pages* #10 | Centaur Publications | April 1937 | Listed as public domain by the Digital Comic Museum and Comic Book Plus. Only the cover appears in the screenshots |
| *The Flame* #1 | Fox Feature Syndicate | Summer 1940 | Listed as public domain by the Digital Comic Museum and Comic Book Plus. Only the cover appears in the screenshots |

Sources of the scans:

- *Little Nemo in Slumberland*: [Internet Archive](https://archive.org/details/LittleNemo1905-14FromWinsorMccayAsCbz) (item `LittleNemo1905-14FromWinsorMccayAsCbz`).
- *As Aventuras de Nhô-Quim*: [Internet Archive](https://archive.org/details/nho-quim) (item `nho-quim`). The page used in the demonstrations was assembled from the panels of chapter I.
- *Funny Pages* #10 and *The Flame* #1: Digital Comic Museum and Comic Book Plus.

If you hold the rights to any of these works and want an image removed, open an issue.

## Technologies

| Area | Technology |
|---|---|
| Language | Kotlin 2.0.21 (JVM 17) |
| UI | Jetpack Compose (BOM 2024.12.01), Material 3, Navigation Compose 2.8.5 |
| Architecture | MVVM with repositories and dependency injection with Hilt 2.52 |
| Local data | Room 2.6.1 (library, collections, bookmarks) and DataStore 1.1.1 (preferences) |
| Files | Storage Access Framework; Apache Commons Compress 1.28.0 (ZIP, TAR, 7z), XZ for Java 1.10, junrar 8.1.1 (RAR) and Android's `PdfRenderer` (PDF) |
| Images | Coil 2.7.0 (covers) and `BitmapFactory` with sampling (pages) |
| Build | Android Gradle Plugin 8.7.3, Gradle 8.9 (wrapper), KSP |
| Tests | JUnit 4, AndroidX Test, kotlinx-coroutines-test |

SDK: `minSdk` 26 (Android 8.0), `compileSdk` and `targetSdk` 35. Versions are in
[`gradle/libs.versions.toml`](gradle/libs.versions.toml).

## Architecture

```
app/src/main/java/com/mangareader/app/
├── MadoeApp.kt, MainActivity.kt, MainViewModel.kt
├── data/
│   ├── db/        Room: entities, DAOs and database
│   ├── icon/      app icon switching (activity-alias)
│   ├── library/   importing, folder scanning and library tasks
│   ├── model/     models and enums (formats, settings, progress)
│   ├── prefs/     preferences (DataStore)
│   ├── repo/      repositories
│   ├── source/    format reading: one PageSource implementation per type
│   └── storage/   cache and storage
├── di/            Hilt modules
└── ui/
    ├── components/  cards, bars, dialogs and shared actions
    ├── navigation/  routes and bottom bar
    ├── onboarding/  introduction
    ├── reader/      reader, page loader with cache and dialogs
    ├── screens/     Recent, Files, Favorites, Collections and Details
    ├── settings/    settings
    └── theme/       colors, typography and shapes
```

Design decisions:

- **Offline, with no broad permissions.** Files are accessed only through Android's document picker
  (SAF), and the app stores only the URI and the permission the user granted. The app does not change
  the original files and does not keep copies of them; only in rare cases, when the file provider does
  not allow direct reading, it creates a temporary copy in the cache, deleted right afterwards.
- **One interface for every format.** `PageSource` delivers one page at a time, whether from a CBZ,
  CBR, CB7, CBT, PDF or loose images, so the reader does not need to know the format.
- **Low memory use.** Each page is decoded downscaled and only when requested, and `PageLoader` keeps
  a few pages in an LRU cache limited by bytes. Large files are never loaded whole.
- **Content-based detection.** The file type comes from the signature of the first bytes, not from the
  extension.
- **Tasks outside the screens.** Imports and scans run in their own coroutine, one at a time, and keep
  going if the user switches tabs.
- **Switchable icon with no permissions.** Each icon is an `<activity-alias>` in the manifest, and only
  one is enabled. `AppIconManager` enables the new one before disabling the others; the state is kept
  by Android itself, and automated tests check that the manifest, the enum and the resources stay
  consistent.
- **Versioned database.** The Room schema is exported (`room.schemaLocation`) to track its evolution.

## Technical characteristics

- Works 100% offline. The app's `AndroidManifest.xml` declares no permissions (neither internet nor
  broad storage access).
- The package ID is still `com.mangareader.app` and the database is still `mangareader.db`, for
  compatibility with existing installs, even after the rename to Madoe.

## Building and testing

Requirements: JDK 17 and the Android SDK with platform 35 (Android Studio installs and configures
both). The project ships the Gradle Wrapper, so you do not need to install Gradle.

```bash
git clone https://github.com/theux-dev/madoe.git
cd madoe

./gradlew assembleDebug            # builds app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease          # release build (R8 and resource shrinking), unsigned
./gradlew testDebugUnitTest        # unit tests (JVM)
./gradlew connectedDebugAndroidTest  # instrumented tests (need a device or emulator)
```

To build the signed APK of a Release, create `keystore.properties` from `keystore.properties.example`
(it and the `.jks` stay out of Git) and run `./gradlew assembleRelease`. The APK is written to
`app/build/outputs/apk/release/app-release.apk`.

On Windows, use `gradlew.bat`. If Gradle cannot find the SDK, create `local.properties` with
`sdk.dir=/path/to/Android/Sdk` or set `ANDROID_HOME`.

A GitHub Actions workflow (`.github/workflows/build.yml`) runs the unit tests, Android Lint and the
debug and release builds on every push and pull request. Dependabot opens weekly pull requests when a
library or an action has a new version. The release build exercises R8 and resource shrinking, and is
unsigned (no APK is published by the workflow). Instrumented tests do not run there, because they need
an emulator.

To test the release build on a phone, sign it with the debug key, for testing only:

```bash
./gradlew assembleRelease -PdebugSignedRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Known limitations

- Password-protected files are not supported.
- Very large "solid" RAR and 7z archives can be slow when jumping to distant pages, because the
  format requires decompressing everything that comes before.
- With double-tap enabled, a single tap (showing or hiding the controls, turning the page from the
  sides) responds after a short wait, because the app has to know whether a second tap is coming.
- `ComicInfo.xml` is only read when importing: comics already in the library must be removed and
  imported again. In CBR and CB7 it is only read if it comes before the pages inside the file (solid
  archives would be slow to open), and PDFs and loose images do not have this file.
- Saving the page as an image requires Android 10 or newer; sharing it directly with other apps is
  not possible yet.
- If a file is moved or deleted, the reader warns when you try to open it and offers to remove the
  title, but library cards are not yet automatically marked as unavailable.
- Manual testing so far has been done mainly on a single Android device.
- The project is not published on any app store.

## Copyright and Usage

© 2026 Matheus Barbosa (theux-dev). All rights reserved.

This repository is public for presentation and reference purposes (portfolio). The source code and
the other materials, including the app icon and graphic assets, are not offered under a general-use
license: **I do not grant general permission** to copy, modify, redistribute or commercially exploit
the code or any part of the project without my prior permission.

What still applies:

- **How GitHub works.** Because the repository is public, GitHub's Terms of Service apply. They allow
  users of the platform to view the repository and use its content within GitHub itself, including
  creating forks through GitHub's features. That permission is limited to how the platform works and
  does not authorize using, modifying, redistributing or commercially exploiting the code outside
  of it. GitHub's Terms of Service in force at any time always apply.
- **Rights granted by law.** Uses that the applicable law allows regardless of authorization
  (copyright limitations and exceptions) remain unaffected.
- **Third-party components.** Libraries and the font have their own licenses, which apply to them and
  are not changed by this notice. See [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

This notice **does not technically prevent** anyone from cloning, downloading or forking the
repository, and it **is not an absolute guarantee of legal protection**: it states my position on
the project's rights. To ask for permission, open an issue or contact me through my GitHub profile.

## Contributing

Suggestions, ideas and issues reporting problems are welcome. **For now, I am not accepting code
contributions** (pull requests).

## Credits

- Developed by Matheus Barbosa.
- The interface was inspired by existing comic reader references, without using any third-party art,
  name or brand. The Madoe icon and logo are original to this project.
- Bowlby One font, by Vernon Adams (SIL Open Font License 1.1).
- Open-source libraries listed in [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md).

Profile: [github.com/theux-dev](https://github.com/theux-dev)
