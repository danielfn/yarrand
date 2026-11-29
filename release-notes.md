# Yarrand v0.5.0 — Navigation, OPML and Refresh Overhaul

This release makes Yarrand work reliably on current Yarr versions and turns it into a fully functional mobile client: back navigation, OPML import/export, a robust feed refresh, and security fixes.

## ✨ What's New

- **Back navigation works on modern Yarr**: the back gesture now navigates inside Yarr's interface (article → article list → feed list) on both older Yarr versions and Yarr 2.7+ (localized UIs included). At the top level, back sends the app to the background instead of killing it, preserving your place.
- **First launch fixed**: after saving your server URL, Yarr loads immediately — no more blank screen until pressing Home.
- **OPML import and export**: Yarr's "Import" now opens the Android file picker, and "Export" downloads your subscriptions as a properly named `subscriptions_<date>.opml` file (authenticated downloads included).
- **Safer feed refresh**: tapping Refresh can no longer start multiple refreshes, polling is bounded (gives up after ~60 s with a clear "Refresh failed" message), and the refresh uses Yarr's own API endpoints from the page origin.

## 🔧 Fixes & Security

- **Smarter URL matching**: the app now compares scheme, host and port, so `http://yourserver:7070.evil.com` can no longer load inside the app.
- **Real URL validation in Settings**: entries like `http://` are rejected.
- **Backups disabled** (`allowBackup=false`): session cookies are no longer copied into Android cloud backups.
- **Third-party cookies** are no longer accepted.
- **"Block external links" is disabled by default** (external links open in your browser/app, as before); the settings UI and docs now agree with the actual behaviour.

## 🏗️ Under the Hood

- WebView components extracted from `MainActivity` into dedicated classes (`YarrWebViewClient`, `YarrWebChromeClient`, `FeedRefresher`, `YarrDownloadListener`, `ServerUrlMatcher`), with the injected JavaScript moved to `assets/js/`.
- First unit test suite (`ServerUrlMatcher`) — 17 tests.
- `docs/architecture.md` rewritten to match the code.

## 📚 Notes

- Verified end-to-end against Yarr v2.9 (login persistence, back navigation, external links, refresh with server up/down, OPML import/export).
