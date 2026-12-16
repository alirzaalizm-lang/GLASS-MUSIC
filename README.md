# GLASS MUSIC

> Created & Designed by Alireza

A premium, offline-first Android music player with realistic frosted-glass UI, album-art reactive ambient lighting, a cinematic landscape mode, Theme Studio, a device-backed equalizer, and full English/Persian support with RTL.

## Highlights

- **Offline only**: no INTERNET permission, no accounts, no tracking, no ads, no network code.
- **Local library**: MediaStore scanning for all songs, artists, albums, recently played/added, favorites, and playlists. Playlist/favorite removal never touches original audio files.
- **Playback**: Media3 ExoPlayer + MediaSessionService with media notification, lock-screen and Bluetooth controls, audio focus, noisy-headset handling, non-autoplaying playback/queue restore, 15-second progress persistence, queue management.
- **Album-art lighting**: dominant-color extraction from artwork drives animated ambient lights behind the glass panels, with intensity/speed/visibility/color/effect controls and an on/off switch.
- **Real glass system**: layered glass cards, frosted-speckle texture, edge highlights, reflections, press-animated controls, configurable transparency, frost, blur, corner roundness, animation speed/intensity, glow, lighting movement, and typography scale.
- **Theme Studio**: Dark Glass, Crystal Glass, Liquid Glass quick themes; live preview; full advanced controls; save/apply/delete custom themes.
- **Four control styles**: Minimal Rounded, Cinematic Center Play, Futuristic Illuminated, Combined.
- **Equalizer**: exposes only device-supported bands and effects (Equalizer, BassBoost, Virtualizer), built-in Flat/Bass/Vocal presets, saved custom profiles.
- **Landscape cinematic mode**: dedicated landscape layout with large artwork, clock, progress, controls, visualizer, queue; preserves song/position/queue across rotation; automatic rotation or always-on landscape mode in Settings.
- **Settings**: visual glass cards for Appearance, Theme Studio, Equalizer, Dynamic Lighting, Glass Effects, Display & Landscape, Language, Playback, Music Library, Privacy & About.
- **Home screen choice**: Now Playing, Library, Dashboard, or Custom Home; preference restored on launch.
- **Languages**: complete English and Persian (فارسی) strings, RTL/LTR layout switching.
- **Error handling**: permission denial, empty library, missing files, unsupported formats, corrupted metadata, playback interruptions.

## Project layout

```
app/src/main/java/com/glassmusic/app/
  audio/        EqualizerManager, presets, profiles
  data/media/   MediaStoreScanner, MetadataSanitizer, UserLibraryRepository
  data/settings/SettingsRepository (DataStore), settings models
  model/        Song, Playlist, enums
  playback/     GlassMusicService (MediaSessionService), PlayerController,
                PlaybackStateHolder, SongStore
  ui/           Compose screens, components, theme, localization, artwork analysis
app/src/main/res/values/     English strings
app/src/main/res/values-fa/  Persian strings
app/src/test/                JVM unit tests
```

## Build

Requirements: JDK 17, Android SDK (compileSdk 35). Gradle wrapper 8.9 is included.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

If your environment blocks Google Maven / Maven Central, run the build in Android Studio or a network-enabled Gradle environment.

### Installable APK via GitHub Actions

Every push runs [`.github/workflows/android.yml`](.github/workflows/android.yml), which builds the
debug APK, runs the unit tests, and publishes the APK to the rolling `ci-debug` prerelease:

1. Open the **Actions** tab and wait for the latest **Android CI** run to finish.
2. Download the APK from either the run's artifacts (`glass-music-debug-apk`) or the
   [`ci-debug` release](../../releases/tag/ci-debug) → `glass-music-debug.apk`.
3. Transfer the APK to the phone and allow "Install unknown apps" for your file manager, then open it.
   The debug build is signed with the standard Android debug key, so it installs without extra setup.

## Signature

**Created & Designed by Alireza**

<p align="center">
  <img src="docs/assets/glass-music-app-icon.png" width="220" alt="GLASS MUSIC app icon" />
  <img src="docs/assets/glass-music-signature.png" width="420" alt="GLASS MUSIC signature" />
</p>

The signature artwork, vector source and in-app About plate are documented in
[`docs/SIGNATURE.md`](docs/SIGNATURE.md). Release signing setup is documented in
[`docs/SIGNING.md`](docs/SIGNING.md) — no keys or secrets are committed.

## Privacy & security notes

- `AndroidManifest.xml` declares only media/foreground-service permissions; no INTERNET permission.
- `SettingRepository` and library/equalizer data are stored locally with DataStore; cloud backup is disabled.
- Metadata is sanitized before display and corrupted entries are skipped safely.
- Release builds enable R8 minification/shrinking.

## Controls

- Tap a song in Library to play it; use row actions to favorite, add to queue, or add to a playlist.
- Queue can be opened from the player and landscape mode; items can be selected or removed.
- Theme Studio sliders and quick themes preview immediately and persist automatically.
