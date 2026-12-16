# Release signing

No signing secrets are stored in this repository.

To create a release keystore locally (requires JDK `keytool`):

```bash
mkdir -p keystore
keytool -genkeypair \
  -v \
  -keystore keystore/glass-music-release.jks \
  -alias glass-music \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000 \
  -storepass "$GLASS_MUSIC_STORE_PASSWORD" \
  -keypass "$GLASS_MUSIC_KEY_PASSWORD" \
  -dname "CN=Alireza, OU=GLASS MUSIC, O=GLASS MUSIC, L=, ST=, C=IR"
```

Then build a signed release APK:

```bash
export GLASS_MUSIC_KEYSTORE=keystore/glass-music-release.jks
export GLASS_MUSIC_STORE_PASSWORD=...
export GLASS_MUSIC_KEY_ALIAS=glass-music
export GLASS_MUSIC_KEY_PASSWORD=...
./gradlew assembleRelease
```

Gradle reads these environment variables in `app/build.gradle.kts`. The `keystore/` directory and
`*.jks` / `*.keystore` files are ignored by Git.

The app version is `1.0.0` (`versionCode = 1`). Update both in `app/build.gradle.kts` before each
store release.
