# VOXELWALL MOBILE

An independent Android live-wallpaper project. Kotlin, Android WallpaperService and GitHub Actions.

## Current prototype features
- Animated neon wallpaper with current track title, artist and timed LRC lyric line.
- Android Notification Listener / MediaSession integration for music apps that expose a media session.
- Local audio library scan using MediaStore (user permission required).
- Synced lyric lookup from LRCLIB; successful results are cached in app-private storage for offline use.
- Embedded player album artwork is cached locally; if missing, an online iTunes Search artwork lookup is attempted and cached.
- GitHub Actions debug APK build.

## Setup on Android
1. Install the debug APK.
2. Open VOXELWALL MOBILE.
3. Tap **ENABLE MUSIC ACCESS** and enable its notification access in Android Settings.
4. Tap **SCAN LOCAL MUSIC** and grant audio permission.
5. Play music in a supported player, then choose **SET LIVE WALLPAPER**.

## Compatibility notes
Audiomack, VLC, Spotify and Auris are targets, not guaranteed integrations. They must publish a readable Android MediaSession and metadata. Some apps, playback modes, or protected streams may expose only partial metadata or no artwork/position.
Lyrics depend on LRCLIB having a correct synced-LRC match. If none exists, no timed lyrics can be shown. Online artwork fallback depends on a matching public iTunes catalogue result. Cached lyrics/artwork remain available offline after a successful fetch.
The notification listener is user-enabled; the app does not read other apps' private databases or bypass DRM.

## Build
Push to `main` or run **Actions → VOXELWALL MOBILE APK Build → Run workflow**. Download the artifact `voxelwall-mobile-debug-apk`.

## Roadmap
- OpenGL ES 3D scenes and shader-based visualizer.
- Better playback-position interpolation and multi-line karaoke animation.
- User controls for theme, motion, refresh rate and battery saver.
- Explicit local-track artwork/lyrics matching and cache management.

## Auris reference
Auris is GPL-3.0 licensed. This project is an independent implementation inspired by publicly visible feature concepts; Auris source code has not been copied into this repository. If GPL-covered code is incorporated in a future version, its license and corresponding-source obligations must be followed.
