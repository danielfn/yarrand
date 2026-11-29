(function () {
  var MAX_POLLS = 60, POLL_MS = 1000, MAX_CONSECUTIVE_FAILURES = 10;
  var polls = 0, failures = 0;

  function bridge(name, arg) {
    var b = window.AndroidRefreshStatus;
    if (b && typeof b[name] === 'function') b[name](arg);
  }

  function done(failed) {
    bridge('onComplete', !!failed);
  }

  function poll() {
    if (++polls > MAX_POLLS) return done(true);
    fetch('./api/status', { headers: { 'X-Requested-By': 'yarr' } })
      .then(function (r) { if (!r.ok) throw 0; return r.json(); })
      .then(function (d) {
        failures = 0;
        bridge('onStatusUpdate', d.running | 0);
        if (d.running === 0) {
          done(false);
          window.location.reload();
        } else {
          setTimeout(poll, POLL_MS);
        }
      })
      .catch(function () {
        if (++failures >= MAX_CONSECUTIVE_FAILURES) return done(true);
        setTimeout(poll, POLL_MS);
      });
  }

  fetch('./api/feeds/refresh', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'X-Requested-By': 'yarr'
    }
  })
    .then(function (r) { if (!r.ok) throw 0; poll(); })
    .catch(function () { done(true); });
  return true;
})();
