# Quick Words

See [CHANGELOG.md](CHANGELOG.md) for version history and store release notes.

Open this directory in Android Studio and select the `app` run configuration.
Use **JDK 17** as the Gradle JDK (Settings > Build Tools > Gradle).
Install Android SDK Platform 36 through SDK Manager; Android Studio creates
`local.properties` with your SDK location.

- Minimum Android: API 24 (Android 7.0)
- Compile/target Android: API 36 (Android 16)
- Android Gradle Plugin 8.13.2; Gradle wrapper 8.14.3
- Google Mobile Ads 25.5.0; Play Games Services v2 22.1.0
- Application ID, version, existing ad-unit IDs, game IDs and saved-score keys preserved

```sh
./gradlew :app:assembleDebug :app:lintDebug
./gradlew :app:assembleRelease
```

The debug APK is `app/build/outputs/apk/debug/app-debug.apk`.

## Sign the app

Current release: **2.2**, version code **12**.

Run these commands from the project root. Release signing is already configured
in `app/build.gradle`; no manual signing step is needed.

1. Keep the existing keystore at `../key_m6world` and its credentials at
   `../key_m6world.txt`, outside this repository. The credentials file uses these
   labels (replace the placeholders locally):

   ```text
   Key store pass: <keystore password>
   Key pass: <key password>
   Key alias: <existing key alias>
   ```

   For CI, supply `QUICKWORDS_STORE_PASSWORD`, `QUICKWORDS_KEY_PASSWORD` and
   `QUICKWORDS_KEY_ALIAS` as environment variables instead. These override the
   file values; the keystore still needs to be at `../key_m6world`.

2. Select JDK 17 and build the release APK. On macOS:

   ```sh
   export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
   ./gradlew :app:assembleRelease
   ```

   In Android Studio, select JDK 17 as the Gradle JDK and run the
   `:app:assembleRelease` Gradle task.

3. Find the signed APK at `app/build/outputs/apk/release/app-release.apk`.
   Verify it using `apksigner` from your Android SDK Build Tools:

   ```sh
   "$ANDROID_SDK_ROOT/build-tools/36.0.0/apksigner" verify --verbose --print-certs \
       app/build/outputs/apk/release/app-release.apk
   ```

   Set `ANDROID_SDK_ROOT` to your SDK directory first. The expected release
   certificate SHA-1 is `6D:E6:90:36:59:0D:15:0D:AB:EB:D1:4C:E6:6E:41:0C:AC:BA:91:27`.

   To build and copy a versioned signed APK into the root `release/` directory:

   ```sh
   ./gradlew :app:exportReleaseApk
   ```

   Current output: `release/QuickWords-2.2-12.apk`. The export task requires
   signing credentials; exported APKs are ignored by Git. You can also pass
   `-PADMOB_APP_ID=...` to this task to enable the configured production ad units.

4. To update the app on a connected device while preserving its data:

   ```sh
   "$ANDROID_SDK_ROOT/platform-tools/adb" install -r \
       app/build/outputs/apk/release/app-release.apk
   ```

Without the keystore and passwords, Gradle produces an unsigned release APK.
Never commit the keystore or passwords. Increment `versionCode` in
`app/build.gradle` before publishing a new store update.

**Play Games sign-in was verified with this signed release.** It uses the original
`m6world.quick.words` package and signing certificate. The separate `.debug`
package uses a debug certificate and needs its own Play Games credential.

## Ads and Play Games

Debug builds install separately as `m6world.quick.words.debug` and always use
Google's test app and ad-unit IDs. Release builds also
use test IDs until the real **AdMob application ID** is supplied:

```sh
./gradlew :app:assembleRelease -PADMOB_APP_ID=ca-app-pub-XXXXXXXXXXXXXXXX~XXXXXXXXXX
```

The application ID uses `~`; it is different from the banner/interstitial unit
IDs (which use `/`). Once supplied, release builds use the original production
ad-unit IDs. Banner ads use a compact 320 × 50 dp slot at the bottom; interstitial loading uses the current
asynchronous API, with activity lifecycle checks and banner cleanup.

Play Games uses v2 authentication, leaderboards and achievements. Existing IDs
remain in `app/src/main/res/values/ids.xml`. Online features require the package
name and signing certificate to be registered for this game in Play Console;
a debug certificate may need to be added as a test credential.

## Layout and engine

Application Java, resources, assets and manifest are in `app/src/main`.
AndEngine and its Box2D extension are self-contained Android library modules in
`third_party/`; no sibling Eclipse projects are needed. These sources and native
binaries were copied from the locally migrated `_BounceThatBall` project, based
on Nicolas Gramlich's AndEngine and AndEnginePhysicsBox2DExtension. Original
license notices are retained. The build excludes unused engine classes that
reference removed Android APIs.

Native libraries include ARMv7, ARM64, x86 and x86_64. To rebuild them from the
included JNI sources, install NDK 28.2.13676358 and run from this directory:

```sh
ANDROID_SDK_ROOT=/path/to/Android/sdk ./scripts/rebuild-native.sh
```

The application handles system-bar/cutout insets and registers the modern back
callback for the game's pause screen on Android 13+. Retired Samsung GroupPlay
metadata and the unused external-storage permission were removed.

Old Eclipse configuration, generated classes, APK and crash logs are preserved
in `legacy/`, outside the Gradle build and ignored by Git.

## Migration verification

Verified on 2026-09-21:
- `:app:assembleDebug`, `:app:lintDebug` and `:app:assembleRelease` succeed.
- Lint: 0 errors, 293 warnings (mostly unused legacy resources and UI/style warnings).
- Debug APK metadata reports min SDK 24 and target SDK 36.
- Installed and launched the separate debug app on a connected API 36 device;
  game rendering, adaptive test banner and Back-to-pause screen verified.
- No AndroidRuntime errors found for the debug app process during the smoke test.
- APK passes `zipalign -c -P 16 4`; ARM64/x86_64 native LOAD segments use 16 KB alignment.

API 24 device behavior and production ads have not been verified.
Signed release installation and Play Games authentication were subsequently verified
on 2026-09-22 (see below).

## Visual refresh and Play Games follow-up

The menu, game, pause dialog and results screen now share a dark navy/mint theme,
system typography and flat, code-drawn letter tiles. The game displays the word
length, instructions, undo guidance, completed word, +1-word animation and a
visible Pause button. The original scoring and timer rules remain unchanged.

Verified on API 36: compact test banner, new screens, pause/resume, and solving
ENJOY (score changes from 0 to 1 and displays “ENJOY · +1 word!”). Debug and
unsigned release builds and debug lint pass.

Play Games uses the current v2 SDK, not Google+ sign-in. Its completion listeners
now survive the app stopping while Google's profile picker is visible. Requests
are serialized, connection/retry status is visible, and failure leaves local
play available. Profile creation is not automatically prompted on launch.

Device testing reached Google's profile picker, but confirming the selected
profile returned `isAuthenticated() == false`. This applied to the debug build; the signed release subsequently authenticated
successfully. To enable authentication for the separate debug build, check the
Play Console game's credentials/tester access using:

- Game project ID: `528308145576`
- Debug package: `m6world.quick.words.debug`
- This machine's debug signing SHA-1: `A3:7A:36:9C:E7:39:CD:DA:7B:54:41:0E:13:D2:D8:C2:68:2C:09:3D`

The debug package and certificate differ from the production app; they require a
matching Android credential in Play Games configuration. Also check the testing
account is authorized if the game configuration is unpublished. The rejection
alone does not establish which configuration/account setting is responsible.
Logs use the `QuickWordsGames` tag. See Google's troubleshooting guide:
https://developer.android.com/games/pgs/android/troubleshooting

## Release signing verified — 2026-09-22

Configured release signing with `../key_m6world` and the existing credentials
from `../key_m6world.txt` (no passwords copied into the project).

- `:app:assembleRelease` passed, including release vital lint.
- `apksigner verify` passed with APK Signature Scheme v2.
- Release package: `m6world.quick.words`.
- Release certificate SHA-1: `6D:E6:90:36:59:0D:15:0D:AB:EB:D1:4C:E6:6E:41:0C:AC:BA:91:27`.
- Installed over the existing production-package app using `adb install -r`.
- Play Games authenticated automatically; the menu displayed “Connected to Play Games”.

The separate `.debug` build still uses the Android debug certificate. Use the
signed release to test the existing production Play Games configuration.
Ads still use test IDs until `ADMOB_APP_ID` is supplied.
