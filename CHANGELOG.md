# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.2.0] - 2025-11-01

### Added

- Smart back button navigation within Yarr's SPA
  - Detects current view (Article/Articles List/Feeds) via JavaScript injection
  - Visibility checks to prevent false positives with hidden UI elements
  - Proper app exit when at home/feeds view
- API-based feed refresh functionality
  - Direct call to `/api/feeds/refresh` endpoint
  - Status polling via `/api/status` to detect completion
  - Automatic page reload when refresh finishes (`running == 0`)
  - Works with both pull-to-refresh gesture and menu button

### Changed

- Pull-to-refresh now triggers actual feed update via Yarr API instead of simple page reload
- Back button now navigates within Yarr's SPA views instead of always exiting the app

### Removed

- Removed unused `RefreshCompleteInterface` and JavaScript interface code from earlier approaches

## [0.1.0] - 2025-10-31

### Added

- Initial release
- WebView-based wrapper for Yarr
- Settings screen for server URL configuration
- Session persistence via cookies
- Pull-to-refresh functionality (basic page reload)
- Progress indicator during page load
- Material Design 3 theming
- Dark mode support (forced in WebView)
- Toolbar with home, refresh, and settings actions
- HTTPS/HTTP support with cleartext traffic for local development
- External link blocking
- Navigation restricted to configured server
- Secure cookie handling
- SharedPreferences-based settings storage
- Dark mode toggle

[0.2.0]: https://github.com/danielfn/yarrand/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/danielfn/yarrand/releases/tag/v0.1.0
