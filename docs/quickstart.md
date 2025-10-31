# Quick Start Guide

Get Yarrand up and running in minutes!

## Prerequisites

- Android 8.0 or higher
- A running Yarr server (self-hosted or accessible)

## Installation

### Option 1: Build from Source

```bash
# Clone the repository
git clone https://github.com/danielfn/yarrand.git
cd yarrand

# Build the APK
./gradlew assembleDebug

# Install on connected device
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Option 2: Download Release (when available)

Download the latest APK from the [Releases](https://github.com/danielfn/yarrand/releases) page.

## First-Time Setup

1. **Open Yarrand** on your device
2. You'll see the settings screen automatically
3. **Enter your Yarr server URL**:
   - For remote server: `https://feeds.example.com`
   - For local server: `http://192.168.1.100:7070`
4. **Tap "Save Settings"**
5. Yarr will load in the app!

## Basic Usage

### Navigation

- **Back button**: Navigate backward within Yarr
- **Home button** (toolbar): Return to Yarr home
- **Refresh button** (toolbar): Reload current page
- **Pull down**: Refresh the current view

### Settings

Access settings from the menu (⋮ in toolbar):

- **Server URL**: Change your Yarr server
- **Dark Mode**: Toggle forced dark theme
- **Test Connection**: Verify server is accessible

### Tips

- **First login**: Log in to your Yarr account - the session will persist
- **Local servers**: Make sure your device is on the same network
- **HTTPS**: Recommended for remote servers
- **Multiple devices**: Use the same server URL on all devices

## Troubleshooting

### Can't connect to server

✓ Verify Yarr is running
✓ Check the URL is correct (include http:// or https://)
✓ For local servers, ensure same network
✓ Test the URL in your mobile browser first

### App won't install

✓ Enable "Install from unknown sources" in Settings
✓ Check Android version (8.0+)
✓ Ensure previous version is uninstalled (if updating)

### Feeds not loading

✓ Pull down to refresh
✓ Tap refresh button in toolbar
✓ Check internet connection
✓ Verify Yarr server is responding

### Back button closes app

✓ This is expected if you're at the initial page
✓ Otherwise, the back button should navigate within Yarr

### Dark mode not working

✓ Requires Android 10 or higher
✓ Some Yarr themes may override the setting
✓ Try toggling the setting in Yarrand Settings

## Common Tasks

### Change Server URL

1. Open menu (⋮)
2. Tap "Settings"
3. Update Server URL
4. Tap "Save Settings"

### Clear Session / Logout

Since Yarrand uses browser cookies:

1. Go to Android Settings
2. Apps → Yarrand
3. Storage
4. Clear Data
5. Reopen Yarrand

### Update Yarrand

1. Download new APK
2. Install over existing version
3. Settings are preserved

## Keyboard Shortcuts (Physical Keyboard)

- **Back**: Navigate back
- **Menu**: Open menu

## Next Steps

- Explore [full documentation](README.md)
- Report issues on [GitHub](https://github.com/danielfn/yarrand/issues)
- Contribute via [pull requests](CONTRIBUTING.md)

## Getting Help

- Check [README.md](README.md) for detailed information
- Review [troubleshooting](#troubleshooting) above
- Open an issue on [GitHub](https://github.com/danielfn/yarrand/issues)

---

**Enjoy reading your feeds with Yarrand!** 📰
