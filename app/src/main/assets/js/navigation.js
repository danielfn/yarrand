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
            // In Yarr >= 2.9 every toolbar button sits inside its own tooltip
            // <span>; the close button is the last child of the first toolbar
            // row (see ColumnItemView.tsx upstream).
            var closeButton = document.querySelector(
                '#col-item > div:first-child > span:last-of-type > button'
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
            // The "show feeds" button is the first child of the first toolbar
            // row of #col-item-list, hidden on >= md widths (see
            // ColumnItemList.tsx upstream).
            var feedsButton = document.querySelector(
                '#col-item-list > div:first-child > span:first-of-type > button'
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
