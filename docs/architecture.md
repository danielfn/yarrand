# Architecture

## Overview

Yarrand is a simple Android wrapper application that provides a native mobile experience for the Yarr RSS reader web application. The architecture is intentionally minimal, focusing on a single WebView with essential native features.

## Architecture Pattern

The app follows a **simplified MVC pattern**:

- **Model**: `YarrandPreferences` - manages app settings and preferences
- **View**: XML layouts and Android UI components
- **Controller**: `MainActivity` and `SettingsActivity` - handle user interactions and coordinate between model and view

## Components

### MainActivity

**Purpose**: Main screen that displays the Yarr web interface

**Responsibilities**:

- Initialize and configure WebView
- Handle navigation (back button, SPA-aware)
- Manage toolbar and menu actions
- Implement feed refresh via the Yarr API with bounded status polling
- Monitor page loading progress
- Enforce security constraints (URL filtering)
- Host the OPML import file chooser and the download listener

**Key Features**:

- `YarrWebViewClient`: custom WebViewClient handling page loading, navigation and error toasts
- `YarrWebChromeClient`: custom WebChromeClient showing progress and page titles, and bridging the OPML import file chooser
- `YarrDownloadListener`: handles attachment downloads (OPML export) via the system DownloadManager
- Back button override that navigates within the Yarr SPA instead of closing the app
- `FeedRefresher`: drives feed refresh from the toolbar menu

### SettingsActivity

**Purpose**: Configuration screen for app settings

**Responsibilities**:

- Display and edit the server URL
- Toggle persistent authentication (Keep me logged in)
- Toggle blocking of external links (default: blocked)
- Allow self-signed certificates (for localhost / trusted dev servers)
- Validate user input
- Persist settings
- Provide connection testing

**Validation**:

- URL must start with http:// or https://
- URL cannot be empty
- Trailing slashes are automatically removed

### YarrandPreferences

**Purpose**: Centralized preferences management

**Responsibilities**:

- Read/write app settings using SharedPreferences
- Provide type-safe access to configuration values
- Handle default values

**Stored Settings**:

- `server_url`: The Yarr server URL (normalized origin)
- `keep_logged_in`: persist authentication cookies across restarts
- `block_external_links`: refuse navigation outside the configured server (default on)
- `allow_self_signed`: accept self-signed TLS certificates for trusted hosts (default off)

### YarrWebViewClient

**Purpose**: Controls page loads and navigation decisions

**Responsibilities**:

- Allow navigation only to URLs considered internal by `ServerUrlMatcher`
- Block or open external links according to the user preference (external links are never loaded in the WebView)
- Surface main-frame load errors and blocked SSL errors as toasts
- Conditionally accept self-signed certificates, limited to `localhost`, `127.0.0.1` or the configured server host

### YarrWebChromeClient

**Purpose**: Chrome-level WebView events

**Responsibilities**:

- Report load progress (toolbar progress bar) and page titles
- Implement `onShowFileChooser` so Yarr's OPML import (`<input type=file>`) opens the system file picker. Any callback still pending from a previous invocation is resolved with `null` before the new one is stored, so the WebView callback is always answered exactly once — including when the picker is cancelled.

### FeedRefresher

**Purpose**: Native feed refresh without a pull-to-refresh gesture

**Responsibilities**:

- POST to the server's refresh endpoint via injected JavaScript
- Poll the server status endpoint with a bounded number of attempts (no infinite polling)
- Reload the WebView when the refresh finishes so updated feeds are shown
- Report start/pending/finished/failed states to the UI through `RefreshCallbacks` toasts

### YarrDownloadListener

**Purpose**: Handle downloads started by the WebView (Yarr's OPML export, served with `Content-Disposition: attachment`)

**Responsibilities**:

- Accept only URLs internal to the configured server; anything else is rejected with a toast and never downloaded
- Enqueue the download in the system `DownloadManager` with a visible completion notification
- Save to the app-specific external downloads directory (`Android/data/com.danielfn.yarrand/files/Download/`), which needs no storage permission
- Derive the file name from the URL path (fallback `yarr.opml`), since a DownloadListener cannot see the Content-Disposition header
- Copy the session cookie from `CookieManager` and the WebView User-Agent into the request: `DownloadManager` does not use the WebView cookie jar, so without the cookie an authenticated Yarr would return the login page as the `.opml` file

### ServerUrlMatcher

**Purpose**: Decide which URLs belong to the configured Yarr server

**Responsibilities**:

- Compare candidate URLs against the configured server origin
- Validate that configured URLs use http:// or https://

### JsAssets and assets/js

**Purpose**: Bundled JavaScript helpers injected into the WebView

**Responsibilities**:

- `navigation.js`: finds the current Yarr view (article / article list / feeds) by label text and `#app` class strategies, and clicks the appropriate in-page back button so the Android back gesture maps to in-app navigation
- `refresh.js`: starts a feed refresh and polls status with bounded attempts

## Data Flow

```text
User Action → Activity → YarrandPreferences → SharedPreferences
                 ↓
             WebView (loads Yarr)
```

### Startup Flow

1. App launches → MainActivity.onCreate()
2. Load preferences via YarrandPreferences
3. Check if server URL is configured
4. If not configured → Show SettingsActivity
5. If configured → Load URL in WebView
6. WebView renders Yarr interface
7. Enable cookie persistence for session management

### Settings Flow

1. User opens Settings from menu
2. SettingsActivity loads current preferences
3. User modifies settings
4. Validation on save
5. If valid → Save to SharedPreferences
6. Return to MainActivity
7. MainActivity checks if URL changed
8. If changed → Reload WebView

### Navigation Flow

1. User presses back button
2. `onBackPressedDispatcher` invokes the registered callback
3. `navigation.js` is injected into the WebView to find the current Yarr view
4. If a view above the feeds root is active, the script clicks the matching in-page back button (navigation handled inside the SPA)
5. If the script reports the root view, the app calls `moveTaskToBack(true)` so the app state is kept and the app is backgrounded instead of being destroyed

### Refresh Flow

1. User taps the toolbar refresh action
2. `FeedRefresher` injects `refresh.js`, which POSTs to the refresh endpoint
3. The script polls the status endpoint with a bounded number of attempts until `running` reaches `0`
4. Status changes are reported to the UI as toasts via `AndroidRefreshStatus` bridging
5. On completion the WebView reloads to display updated feeds
6. All requests use relative URLs resolved against the configured server

### OPML Import Flow (file chooser)

1. User taps Yarr's import button, which triggers `<input type=file>`
2. `YarrWebChromeClient.onShowFileChooser` resolves any pending callback with `null`, stores the new callback in MainActivity and launches the system file picker via `ActivityResultContracts`
3. The selected file is parsed with `FileChooserParams.parseResult` and delivered to the WebView so the multipart upload proceeds
4. If the picker is cancelled or the launch fails, the callback is answered with `null` so a subsequent import works immediately

### OPML Export Flow (download)

1. Yarr serves `/opml/export` with `Content-Disposition: attachment`
2. The WebView routes it to `YarrDownloadListener`
3. The listener checks the URL is internal, attaches the session cookie and the WebView User-Agent, and enqueues a DownloadManager request to the app-specific external downloads directory
4. A completion notification appears; toasts report start/failure

## WebView Configuration

### JavaScript & Storage

```kotlin
javaScriptEnabled = true         // Required for modern web apps
domStorageEnabled = true         // LocalStorage support
databaseEnabled = true           // IndexedDB support
```

### Caching

```kotlin
cacheMode = WebSettings.LOAD_DEFAULT  // Standard HTTP cache
```

### Security

```kotlin
allowFileAccess = false          // Prevent file:// URLs
allowContentAccess = false       // Prevent content:// URLs
mixedContentMode = MIXED_CONTENT_COMPATIBILITY_MODE
```

### Cookie Management

```kotlin
CookieManager.setAcceptCookie(true)
CookieManager.setAcceptThirdPartyCookies(webView, false)   // first-party only
```

Cookies are persisted to support the "Keep me logged in" setting. When enabled the app calls `CookieManager.flush()` during lifecycle pause to persist cookies; when disabled the app clears cookies on startup. Only first-party cookies are accepted.

## Security Considerations

### URL Filtering

- Only allows navigation within the configured Yarr server (origin-based matching via `ServerUrlMatcher`)
- External links are blocked by default and show a toast message
- Prevents unintended navigation to malicious sites

### HTTPS

- HTTPS is recommended for production
- HTTP is allowed for local development/testing
- Cleartext traffic enabled in manifest for local servers

Additional behaviour:

- The app includes a setting to allow self-signed TLS certificates for localhost/trusted dev servers. This option is disabled by default and limited to `localhost`, `127.0.0.1` or the configured server host. If disabled, WebView will cancel loads on SSL errors.
- `android:allowBackup="false"`: app data (including session cookies backups) is excluded from cloud backups and device transfers.

### JavaScript Injection

- The app injects small, app-owned scripts from `assets/js` (navigation, refresh) into the page
- `FeedRefresher` exposes a single, minimal `@JavascriptInterface` bridge (`AndroidRefreshStatus`) whose methods only report refresh status; no general-purpose interface is exposed to web content

## Resource Structure

```text
res/
├── layout/
│   ├── activity_main.xml        # Main screen with WebView
│   └── activity_settings.xml    # Settings screen
├── menu/
│   └── main_menu.xml            # Toolbar menu items
├── values/
│   ├── strings.xml              # Core user-facing strings
│   ├── strings_refresh.xml      # Refresh toast texts
│   ├── strings_downloads.xml    # Download toast texts
│   ├── colors.xml               # App color palette
│   └── themes.xml               # Material Design theme
└── mipmap/                      # App launcher icons
```

## Build Configuration

### Gradle Modules

- **Root project**: Configuration and plugin versions
- **app module**: Application code and resources

### Key Dependencies

- **AndroidX**: Core Android libraries
- **Material Components**: UI components following Material Design
- **WebKit**: Advanced WebView features

### Build Variants

- **Debug**: No minification, debugging enabled
- **Release**: ProGuard enabled, optimized

## Testing Strategy (Planned)

### Unit Tests

- `YarrandPreferences` - preferences management
- URL validation and origin matching logic

### Instrumented Tests

- WebView initialization
- Navigation flow
- Settings persistence

### UI Tests

- Settings screen interactions
- Menu actions
- Back button behavior

## Performance Considerations

### WebView Lifecycle

- Properly pause/resume WebView with activity lifecycle
- Destroy WebView in onDestroy to prevent memory leaks

### Progress Indication

- Horizontal progress bar for page loading, automatically hidden when loading completes

### Memory Management

- Single WebView instance per activity
- No WebView caching across activities
- Cookies persisted via CookieManager, not in-memory

## Future Enhancements

### Potential Improvements

1. **Service Worker Support**: Enable for offline caching
2. **Multiple Profiles**: Support multiple Yarr servers
3. **Background Sync**: Periodic feed checking with notifications
4. **Custom User Agent**: Identify as Yarrand for server-side customization

### Architecture Evolution

As features grow, consider:

- **ViewModel + LiveData**: For settings management
- **Repository Pattern**: For data access abstraction
- **Dependency Injection**: Using Hilt for testability
- **Navigation Component**: For multi-screen flows

## Code Style

- **Language**: Kotlin
- **Naming**: camelCase for variables/functions, PascalCase for classes
- **Comments**: Document non-obvious behavior
- **String Resources**: All user-facing text in strings*.xml
- **Null Safety**: Leverage Kotlin's null safety features

## License

MIT License - See LICENSE file for details
