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

- Yarr doesn't change URLs when navigating (stays at `http://kuiper:7070/`)
- Navigation is handled entirely through JavaScript/DOM manipulation
- The SPA uses radio buttons for feed selection
- Article view uses clickable elements with specific button roles

## Next Steps

Implement JavaScript injection in WebView that:
1. Detects current view state
2. Exposes a `goBack()` function to Android
3. Maps Android back press to appropriate Yarr UI button click
