(function() {
    function pollStatus() {
        fetch("__SERVER_URL__/api/status")
            .then(resp => resp.json())
            .then(data => {
                if (window.AndroidRefreshStatus && typeof window.AndroidRefreshStatus.onStatusUpdate === 'function') {
                    window.AndroidRefreshStatus.onStatusUpdate(data.running);
                }
                if (data.running === 0) {
                    window.location.reload();
                } else {
                    setTimeout(pollStatus, 1000);
                }
            })
            .catch(() => {
                setTimeout(pollStatus, 1000);
            });
    }
    fetch("__SERVER_URL__/api/feeds/refresh", {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'X-Requested-By': 'yarr'
        }
    })
    .then(response => {
        if (response.ok) {
            pollStatus();
        } else {
            window.AndroidRefreshComplete && window.AndroidRefreshComplete.onComplete();
        }
    })
    .catch(error => {
        console.error('Refresh failed:', error);
        window.AndroidRefreshComplete && window.AndroidRefreshComplete.onComplete();
    });
    return true;
})();
