# Changelog

## 2.2.1 (13)

- Removed Google Play Games sign-in, online leaderboards and achievements.
- High scores are saved on the device and carry over when updating.

## 2.2 (12) — 2026-09-22

### Store release notes

Quick Words has a fresh new look!

- Enjoy a cleaner game board, menus and score screens.
- Follow clearer instructions and see each completed word with score feedback.
- Unselected letters are blue; selected letters turn green or red to guide your word.
- Pause easily with the new Pause button.
- Get more room to play with smaller banner ads.
- Updated Google Play Games sign-in and Android 16 support.

Requires Android 7.0 or later.

### Developer release notes

- Migrated the Eclipse project to a standard Android Studio/Gradle layout.
- Build toolchain: Android Gradle Plugin 8.13.2, Gradle 8.14.3 and JDK 17.
- Set minimum SDK to 24 and compile/target SDK to 36.
- Updated Google Mobile Ads to 25.5.0 and Play Games Services v2 to 22.1.0.
- Fixed sign-in completion handling when Google's profile picker stops the activity.
- Added connection and retry states; local gameplay remains available without sign-in.
- Added system-bar/cutout inset handling and modern Back-to-pause navigation.
- Bundled AndEngine and Box2D dependencies, including 64-bit native libraries with 16 KB alignment.
- Configured release signing with the existing keystore and versioned APK export to `release/`.
- Preserved the production application ID `m6world.quick.words`, saved-score keys and Play Games resource IDs.
- Kept debug builds separate as `m6world.quick.words.debug`, using the Android debug certificate and test ad IDs.
- Replaced glossy letter textures with code-drawn flat tiles; reserved red/green for selected-letter feedback.
- Added completed-word feedback, a score animation and explicit instructions for undoing a selection.

Build and export the signed APK with JDK 17:

```sh
./gradlew :app:exportReleaseApk
```

Output: `release/QuickWords-2.2-12.apk`. Signing uses `../key_m6world` and
credentials from `../key_m6world.txt` or the `QUICKWORDS_STORE_PASSWORD`,
`QUICKWORDS_KEY_PASSWORD` and `QUICKWORDS_KEY_ALIAS` environment variables.
See [README.md](README.md#sign-the-app) for full signing instructions.

### Release validation

- Signed release build and APK signature verification passed.
- Verified gameplay, word/score feedback, pause/resume and test banner loading on Android 16.
- Verified automatic Play Games sign-in with the original package name and release signing key.
- Debug lint completed with 0 errors and 293 warnings during the visual refresh.

### Known limitations / release configuration

- Current release APK uses test ads until the production `ADMOB_APP_ID` is supplied.
- Play Games sign-in failed for the separate debug package; it needs a matching Play Games credential for its package and signing certificate. Signed release authentication was verified.
- API 24 device behavior and production ad serving have not been verified.

## 2.1 (11) — Previous version

Legacy version present before this migration. Earlier release notes are not recorded in this repository.
