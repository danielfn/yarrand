# Project Status

## Current Version: 0.3.2

**Status**: ✅ Authentication Persistence Implemented

## Implemented Features

### Core Functionality

- ✅ WebView-based wrapper for Yarr
- ✅ Proper back button navigation within the SPA
- ✅ Smart back navigation (Article → Articles List → Feeds → Exit)
- ✅ API-based feed refresh with status polling
- ✅ Settings screen for server URL configuration
- ✅ Session persistence via cookies
- ✅ Authentication cookie persistence across app restarts
- ✅ Pull-to-refresh functionality with API integration
- ✅ Progress indicator during page load

### Build & Release

- ✅ APK signing with keystore support
- ✅ Automated build process via Makefile
- ✅ Release and debug APK generation
- ✅ Direct installation to connected device (`make install-release`)
- ✅ Environment-based keystore credentials
- ✅ Build script with password prompts (`build-release.sh`)
- ✅ Reproducible builds and releases

### UI/UX

- ✅ Material Design 3 theming
- ✅ Toolbar with home, refresh, and settings actions
- ✅ Fullscreen experience without browser chrome
- ✅ Responsive layouts

### Security

- ✅ HTTPS/HTTP support with cleartext traffic for local dev
- ✅ External link blocking
- ✅ Navigation restricted to configured server
- ✅ Secure cookie handling
- ✅ Cryptographic signing of release APKs
- ✅ Keystore protection (not committed to version control)

### Configuration

- ✅ SharedPreferences-based settings storage
- ✅ Server URL validation
- ✅ Authentication cookie persistence (keep me logged in)
- ✅ Settings persistence across app restarts
- ✅ Allow self-signed certificates (for localhost / trusted dev servers)

## Project Structure

The project follows standard Android app architecture:

- **MainActivity**: Main screen with WebView and navigation handling
- **SettingsActivity**: Configuration screen for server URL and preferences
- **YarrandPreferences**: Helper class for managing app settings
- **Resources**: Layouts, strings, themes, and colors

## Build Configuration

- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 34 (Android 14)
- **Compile SDK**: 34
- **Build Tools**: Gradle 8.5.2
- **Language**: Kotlin 1.9.24

## Dependencies

- AndroidX Core KTX
- AppCompat
- Material Components
- ConstraintLayout
- Preference KTX
- WebKit
- SwipeRefreshLayout

## Recent Changes (v0.2.0)

### Navigation Improvements

- Implemented SPA-aware back button handling
- JavaScript injection to detect current view (Article/Articles List/Feeds)
- Visibility checks to prevent false positives with hidden UI elements
- Proper app exit when at home/feeds view

### Feed Refresh

- Direct API call to `/api/feeds/refresh`
- Status polling via `/api/status` endpoint
- Automatic page reload when `running == 0`
- Works with both pull-to-refresh gesture and menu button

## Known Limitations

1. **Test Connection**: Currently just displays info, doesn't actually ping the server
2. **No Offline Support**: Requires network connectivity
3. **Basic Error Handling**: Could be more sophisticated
4. **No Custom Icons**: Using default Android launcher icons
5. **Refresh UI**: Doesn't show Yarr's native "Refreshing..." message (reloads page instead)

## Roadmap

### v0.3 (Planned)

- [ ] Custom app icon with Yarrand branding
- [ ] Actual connection testing in settings
- [ ] Better error messages with retry options
- [ ] Fix deprecation warnings (setForceDark)

### v0.4 (Future)

- [ ] App shortcuts for quick actions
- [ ] Notification support for new articles
- [ ] Multiple server profiles

### v1.0 (Stable)

- [ ] Offline reading with caching
- [ ] Biometric authentication option
- [ ] Widget for feed preview
- [ ] Share target support
- [ ] Background sync

## Testing Status

- ✅ Manual testing on Android 8.0+
- ⏳ Unit tests pending
- ⏳ Instrumented tests pending
- ⏳ UI tests pending

## Documentation

- ✅ README with usage instructions
- ✅ Code comments in key areas
- ✅ This status document
- ⏳ Architecture documentation pending
- ⏳ API documentation pending

## Last Updated

November 1, 2025
