# Yarr SPA Navigation Analysis

## Navigation Structure

Yarr uses a Single Page Application (SPA) architecture with three main views:

### 1. **Feeds List View** (Initial view)

- Shows all feeds organized in folders
- Has a top toolbar with:
  - Unread/Starred/All buttons
  - Settings button
- Clicking on a feed navigates to the Feed Articles View

### 2. **Feed Articles View**

- Shows list of articles from selected feed
- Top toolbar with:
  - **`<` button** (uid: "Show Feeds") - Goes back to Feeds List
  - Search box
  - Feed Settings button
- Clicking on an article navigates to Article Reading View

### 3. **Article Reading View**

- Shows full article content
- Top toolbar with multiple buttons:
  - Mark Starred
  - Mark Unread
  - Appearance
  - Read Here
  - Open Link
  - **`<` button** (uid: "Previous Article") - Goes to previous article (disabled if first)
  - **`>` button** (uid: "Next Article") - Goes to next article
  - **`×` button** (uid: "Close Article") - Goes back to Feed Articles View

## Key Navigation Buttons

The buttons that handle "back" navigation in Yarr are:

1. **In Feed Articles View**:
   - Button "Show Feeds" - Returns to feeds list

2. **In Article Reading View**:
   - Button "Close Article" - Returns to articles list

## Proposed Solution for Android Back Button

Instead of trying to track URL changes (which don't happen in this SPA), we should:

1. **Inject JavaScript** to detect which view is currently active
2. **Map the Android back gesture** to programmatically click the appropriate "back" button:
   - If in Article Reading View → Click "Close Article" button
   - If in Feed Articles View → Click "Show Feeds" button
   - If in Feeds List View → Exit app

## Implementation Strategy

```kotlin
// Pseudo-code for back button handler
when (getCurrentView()) {
    VIEW_ARTICLE -> clickButton("Close Article")
    VIEW_FEED_ARTICLES -> clickButton("Show Feeds")
    VIEW_FEEDS_LIST -> exitApp()
}
```

The JavaScript injection should:

1. Detect which view is active by checking DOM elements
2. Find and click the appropriate back button when Android back is pressed
3. Prevent default back behavior (exiting app)

## Technical Details

- Yarr doesn't change URLs when navigating (stays at `http://example.com:7070/`)
- Navigation is handled entirely through JavaScript/DOM manipulation
- The SPA uses radio buttons for feed selection
- Article view uses clickable elements with specific button roles

## Next Steps

Implement JavaScript injection in WebView that:

1. Detects current view state
2. Exposes a `goBack()` function to Android
3. Maps Android back press to appropriate Yarr UI button click

---

# Yarr API Endpoints & Integration

## Endpoints Used

### 1. `/api/feeds/refresh` (POST)

- **Purpose:** Starts the refresh of all feeds configured in Yarr.
- **Method:** `POST`
- **Required Headers:**
  - `Content-Type: application/json`
  - `X-Requested-By: yarr`
- **Body:** (empty)
- **Response:**
  - 200 OK if the request was accepted
  - No relevant content in the response body
- **Usage in the app:**
  - Called when pressing the refresh button
  - After the call, polling to `/api/status` is started to monitor progress

### 2. `/api/status` (GET)

- **Purpose:** Returns the current status of feed refresh and other instance data
- **Method:** `GET`
- **Response (example):**

```json
{
  "version": "2.4.2",
  "feeds": 42,
  "articles": 1234,
  "unread": 56,
  "starred": 7,
  "running": 3,
  "uptime": 123456
}
```

- **Key field:**
  - `running`: Number of feeds currently being refreshed
- **Usage in the app:**
  - After starting the refresh, this endpoint is polled every second
  - When `running` reaches 0, the refresh is finished and the page is reloaded

## Android Integration Strategy

- When pressing the refresh button:
  1. Call `/api/feeds/refresh` (POST)
  2. Start a polling loop to `/api/status` (GET) every 1s
  3. When `running == 0`, reload the WebView to show updated feeds

## Other relevant endpoints

- `/api/feeds/errors` (GET): Returns recent feed errors
- `/api/status` (GET): General instance status
- `/api/feeds` (GET): List of feeds and folders

## Integration example (Kotlin + JS)

```kotlin
// Kotlin: Injects JS to refresh feeds and monitor status
val js = """
(function() {
    function pollStatus() {
        fetch('http://example.com:7070/api/status')
            .then(resp => resp.json())
            .then(data => {
                if (data.running === 0) {
                    window.location.reload();
                } else {
                    setTimeout(pollStatus, 1000);
                }
            })
            .catch(() => setTimeout(pollStatus, 1000));
    }
    fetch('http://example.com:7070/api/feeds/refresh', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Requested-By': 'yarr'
        }
    }).then(resp => {
        if (resp.ok) pollStatus();
    });
})();
"""
webView.evaluateJavascript(js, null)
```
