# Building Yarrand

## Prerequisites

To build Yarrand, you need:

1. **Java Development Kit (JDK) 17 or higher**
   - Can be installed via mise: `mise install`
   - Or download from [Adoptium](https://adoptium.net/)

2. **Android SDK**
   - Easiest way: Install [Android Studio](https://developer.android.com/studio)
   - Or use command-line tools: [SDK Command-Line Tools](https://developer.android.com/studio#command-tools)

3. **Set ANDROID_HOME environment variable** (if not using Android Studio)

   ```bash
   export ANDROID_HOME=$HOME/Android/Sdk
   export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
   ```

## Building from Command Line

### Recommended: use the project's `Makefile`

The repository includes a `Makefile` which wraps common Gradle tasks, renames APK artifacts using the version from `app/build.gradle.kts`, and provides convenient install targets. This is the recommended workflow for local development and releases.

```bash
# Debug build and copy to named artifact
make debug-rename

# Install debug APK on a connected device
make install-debug

# Release build (signed) and copy to named artifact
make release-rename
make install-release
```

The `Makefile` honors two environment variables for release signing:

```bash
export KEYSTORE_PASSWORD="your_keystore_password"
export KEY_PASSWORD="your_key_password"
```

If you prefer to call Gradle directly, the following commands still work:

```bash
./gradlew assembleDebug
./gradlew assembleRelease
```

### Run Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires connected device or emulator)
./gradlew connectedAndroidTest

# All tests
./gradlew check
```

### Install on Device

```bash
# Install debug build
./gradlew installDebug

# Install release build
./gradlew installRelease
```

## Building with Android Studio

1. Open Android Studio
2. Select "Open an Existing Project"
3. Navigate to the yarrand directory
4. Click "OK"
5. Wait for Gradle sync to complete
6. Build → Make Project (or Ctrl+F9)
7. Run → Run 'app' (or Shift+F10)

## Signing Release Builds

For production releases, you need to sign the APK:

### Create Keystore

```bash
keytool -genkey -v -keystore yarrand-release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias yarrand
```

### Configure Signing

Create `app/keystore.properties`:

```properties
storeFile=/path/to/yarrand-release-key.jks
storePassword=your-store-password
keyAlias=yarrand
keyPassword=your-key-password
```

Add to `app/build.gradle.kts`:

```kotlin
val keystorePropertiesFile = rootProject.file("app/keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    signingConfigs {
        create("release") {
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            // ... rest of release config
        }
    }
}
```

### Build Signed Release

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk` (signed)

## Troubleshooting

### SDK Not Found

**Error**: `SDK location not found`

**Solution**:

- Install Android Studio or Android SDK command-line tools
- Set `ANDROID_HOME` environment variable
- Or create `local.properties`:

  ```properties
  sdk.dir=/path/to/android-sdk
  ```

### Java Version Issues

**Error**: `Unsupported Java version`

**Solution**:

- Ensure Java 17 is installed
- Set `JAVA_HOME` to Java 17
- Use mise: `mise install && mise exec -- ./gradlew build`

### Gradle Daemon Issues

If builds hang or fail mysteriously:

```bash
./gradlew --stop
./gradlew clean build
```

### Build Cache Issues

```bash
./gradlew clean
rm -rf .gradle
./gradlew build
```

## Build Variants

Yarrand has two build variants:

- **debug**: Development builds with debugging enabled, no minification
- **release**: Production builds with ProGuard optimization

## Gradle Tasks

Common tasks:

```bash
# List all tasks
./gradlew tasks

# Clean build artifacts
./gradlew clean

# Build everything
./gradlew build

# Assemble APK (no tests)
./gradlew assemble

# Run lint checks
./gradlew lint

# Generate dependency report
./gradlew dependencies
```

## Continuous Integration

For CI/CD pipelines:

```bash
# Non-interactive build with all checks
./gradlew clean build --no-daemon --stacktrace
```

## Performance Tips

1. **Enable Gradle Daemon** (for local development):
   - Remove `--no-daemon` flag
   - Daemon reuses JVM for faster builds

2. **Use Build Cache**:
   - Add to `gradle.properties`:

     ```properties
     org.gradle.caching=true
     ```

3. **Parallel Execution**:
   - Add to `gradle.properties`:

     ```properties
     org.gradle.parallel=true
     ```

4. **Increase Heap Size** (if needed):
   - Modify in `gradle.properties`:

     ```properties
     org.gradle.jvmargs=-Xmx4096m
     ```

## Questions?

See [CONTRIBUTING.md](CONTRIBUTING.md) for more information or open an issue.
