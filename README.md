# Yarrand

A lightweight Android client for [Yarr](https://github.com/nkanaev/yarr) - the self-hosted RSS feed reader.

## 🎯 Motivation

Yarr is an excellent, minimalist RSS feed reader perfect for self-hosting. However, its web interface doesn't properly handle browser history, which creates UX issues on mobile devices - pressing the back button closes the app instead of navigating within the interface.

**Yarrand** solves this by providing a native Android wrapper that:

- ✅ Properly handles the back button for in-app navigation
- ✅ Provides a fullscreen experience without browser UI
- ✅ Persists user sessions across app restarts
- ✅ Optional dark mode support
- ✅ Pull-to-refresh functionality
- ✅ Fast, lightweight, and simple

## 📱 Features

- **Smart Navigation**: Back button works correctly within the Yarr SPA (Article → Articles List → Feeds → Exit)
- **API-based Refresh**: Pull-to-refresh triggers actual feed update via Yarr API with status polling
- **Configurable Server**: Set your own Yarr server URL in settings
- **Dark Mode**: Force dark theme in WebView (Android 10+)
- **Session Persistence**: Stay logged in between app sessions
- **Secure**: Only allows navigation within your configured Yarr server
- **Lightweight**: Minimal wrapper around WebView, no bloat

## 🔧 Requirements

- Android 8.0 (API 26) or higher
- A running Yarr server (self-hosted or accessible over network)

## 🚀 Installation

### From Source

1. Clone this repository:

   ```bash
   git clone https://github.com/danielfn/yarrand.git
   cd yarrand
   ```

2. Build using Gradle:

   ```bash
   ./gradlew assembleRelease
   ```

3. Install the APK:

   ```bash
   adb install app/build/outputs/apk/release/app-release.apk
   ```

### First Run

1. Open Yarrand
2. You'll be prompted to configure your server URL
3. Enter your Yarr server URL (e.g., `https://feeds.example.com` or `http://192.168.1.100:7070`)
4. Tap "Save Settings"
5. Enjoy your feeds!

## 🛠️ Development

### Prerequisites

- JDK 17 or higher
- Android SDK with API 34
- Android Studio (optional, but recommended)

Or use [mise](https://mise.jdx.dev/) for tool management:

```bash
mise install
```

### Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test

# Install on connected device
./gradlew installDebug
```

### Project Structure

```text
yarrand/
├── app/
│   ├── src/main/
│   │   ├── java/com/danielfn/yarrand/
│   │   │   ├── MainActivity.kt          # Main WebView activity
│   │   │   ├── SettingsActivity.kt      # Settings configuration
│   │   │   └── YarrandPreferences.kt    # Preferences manager
│   │   ├── res/
│   │   │   ├── layout/                  # UI layouts
│   │   │   ├── menu/                    # App menus
│   │   │   ├── values/                  # Strings, colors, themes
│   │   │   └── mipmap/                  # App icons
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
└── settings.gradle.kts
```

## ⚙️ Configuration

### Settings Screen

Access via the menu (⋮) → Settings:

- **Server URL**: Your Yarr server address
  - Example: `https://feeds.mydomain.com`
  - Example: `http://192.168.1.100:7070`
- **Dark Mode**: Force dark theme in WebView
- **Test Connection**: Verify server accessibility

### Security

- Only HTTPS is recommended for remote servers
- HTTP is allowed for local network testing
- External links are blocked for security
- Cleartext traffic is enabled for local development

## 🐛 Troubleshooting

### Can't connect to server

1. Verify your Yarr server is running
2. Check the URL is correct (include http:// or https://)
3. For local servers, ensure your device is on the same network
4. For remote servers, ensure HTTPS is configured correctly

### Back button doesn't work

The app overrides the back button to navigate within Yarr. If you're at the initial page, back will exit the app as expected.

### Dark mode not working

Dark mode requires Android 10+ and WebView support. Some Yarr themes may override this setting.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Yarr](https://github.com/nkanaev/yarr) - The excellent RSS reader this app wraps
- Material Design Components for Android

## � Documentation

- [Quick Start Guide](docs/quickstart.md) - Get started in minutes
- [Building from Source](docs/building.md) - Detailed build instructions
- [Architecture](docs/architecture.md) - Technical architecture overview
- [Contributing](CONTRIBUTING.md) - How to contribute
- [Project Status](docs/status.md) - Current status and roadmap
- [Changelog](CHANGELOG.md) - Version history

## �📧 Contact

Daniel FN - [@danielfn](https://github.com/danielfn)

Project Link: [https://github.com/danielfn/yarrand](https://github.com/danielfn/yarrand)
Lightweight Androidclient for yarr
