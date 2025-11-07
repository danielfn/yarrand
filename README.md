# Yarrand

A lightweight Android client for [Yarr](https://github.com/nkanaev/yarr) - the self-hosted RSS feed reader.

## 🎯 Motivation

Yarr is an excellent, minimalist RSS feed reader perfect for self-hosting. However, its web interface doesn't properly handle browser history, which creates UX issues on mobile devices e.g.pressing the back button closes the app instead of navigating within the interface.

**Yarrand** solves this by providing a native Android wrapper that:

- Properly handles the back button for in-app navigation
- Provides a fullscreen experience without browser UI
- Convenience buttons for refreshing feeds and back to home
- Persists user sessions across app restarts
- Lightweight and simple, no bloat

## 📱 Screenshots

TODO: Add screenshots here from the Main Activity and Settings Activity.

## 🔧 Requirements

- Android 8.0 (API 26) or higher
- A running Yarr server (self-hosted or accessible over network)

## 🚀 Installation

### From Releases

This APK is not available in the Google Play Store, so fetch the latest release APK from the [Releases](https://github.com/danielfn/yarrand/releases) page. Still, you can build it from source as described below.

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
