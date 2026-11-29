(function() {
    // Helper to check if element is visible
    function isVisible(el) {
        return el && el.offsetParent !== null;
    }

    // Check if we're in article reading view (close button exists and is visible)
    const closeButton = document.querySelector('button[title="Close Article"]');
    if (isVisible(closeButton)) {
        closeButton.click();
        return true;
    }

    // Check if we're in feed articles view (show feeds button exists and is visible)
    const showFeedsButton = document.querySelector('button[title="Show Feeds"]');
    if (isVisible(showFeedsButton)) {
        showFeedsButton.click();
        return true;
    }

    // We're in the main feeds list, can't go back further
    return false;
})();
