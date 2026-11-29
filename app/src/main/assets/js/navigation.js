(function() {
    // Returns "true" if back was handled inside Yarr's SPA, "false" if we are
    // at the top level and the app should background/exit.

    function isVisible(el) {
        return el !== null && el.offsetParent !== null;
    }

    function isClickable(el) {
        return el !== null && isVisible(el) && !el.disabled;
    }

    // Strategy 1: label match (Yarr <= 2.6)
    var closeByLabel = document.querySelector(
        'button[title="Close Article"], button[aria-label="Close Article"]'
    );
    if (isClickable(closeByLabel)) {
        closeByLabel.click();
        return "true";
    }

    var showFeedsByLabel = document.querySelector(
        'button[title="Show Feeds"], button[aria-label="Show Feeds"]'
    );
    if (isClickable(showFeedsByLabel)) {
        showFeedsByLabel.click();
        return "true";
    }

    // Strategy 2: class match (Yarr >= 2.9)
    var app = document.getElementById('app');
    if (app !== null) {
        var classes = app.className || '';

        if (classes.indexOf('item-selected') !== -1) {
            // An article is open; close it via the #col-item toolbar.
            var closeButton = document.querySelector(
                '#col-item button[aria-label]:last-of-type'
            );
            if (isClickable(closeButton)) {
                closeButton.click();
                return "true";
            }
            // Sub-view indicated but no button found: do not guess.
            return "false";
        }

        if (classes.indexOf('feed-selected') !== -1) {
            // A feed's article list is open; go back to the feeds list.
            var feedsButton = document.querySelector(
                '#col-item-list button.c-button-pill'
            );
            if (isClickable(feedsButton)) {
                feedsButton.click();
                return "true";
            }
            // Sub-view indicated but no button found: do not guess.
            return "false";
        }
    }

    // Strategy 3: top level
    return "false";
})();
