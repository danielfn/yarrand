package com.danielfn.yarrand

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.*
import android.net.Uri
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewFeature
import com.danielfn.yarrand.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    // Interface for JS to call with refresh status
    inner class RefreshStatusInterface {
        @android.webkit.JavascriptInterface
        fun onStatusUpdate(pending: Int) {
            runOnUiThread {
                if (pending > 0) {
                    Toast.makeText(this@MainActivity, "Refreshing feeds... $pending pending", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity, "Refreshing finished", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    private lateinit var binding: ActivityMainBinding
    private lateinit var preferences: YarrandPreferences

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferences = YarrandPreferences(this)

        setupToolbar()
        setupWebView()
        setupBackPressHandler()
        loadYarrUrl()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.apply {
            webViewClient = YarrandWebViewClient()
            webChromeClient = YarrandWebChromeClient()
            addJavascriptInterface(RefreshStatusInterface(), "AndroidRefreshStatus")

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                loadWithOverviewMode = true
                useWideViewPort = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            }
        }

        // Enable cookie persistence
        CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(binding.webView, true)

            // Handle authentication cookie persistence based on user preference
            if (!preferences.isPersistAuthEnabled()) {
                // If user disabled persistence, remove cookies on app start
                removeAllCookies(null)
            }
        }
    }

    private fun refreshYarrFeeds() {
        // Call the Yarr API to refresh feeds, then poll /api/status until running==0
        val serverUrl = preferences.getServerUrl()
        binding.webView.evaluateJavascript("""
            (function() {
                function pollStatus() {
                    fetch('$serverUrl/api/status')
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
                fetch('$serverUrl/api/feeds/refresh', {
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
        """.trimIndent(), null)
    }

    private fun loadYarrUrl() {
        val serverUrl = preferences.getServerUrl()
        if (serverUrl.isBlank()) {
            // Show settings if no URL is configured
            showSettingsForFirstTime()
        } else {
            binding.webView.loadUrl(serverUrl)
        }
    }

    private fun showSettingsForFirstTime() {
        Toast.makeText(
            this,
            R.string.configure_server_url_first,
            Toast.LENGTH_LONG
        ).show()
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_refresh -> {
                refreshYarrFeeds()
                true
            }
            R.id.action_home -> {
                loadYarrUrl()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Try to navigate back within Yarr's SPA by clicking the appropriate back button
                binding.webView.evaluateJavascript("""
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
                """.trimIndent()) { result ->
                    // If result is "true", we handled back within the SPA, do nothing more
                    // If result is "false", we're at the top level and should exit
                    if (result == "false" || result == null) {
                        finish()
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()

        // Reload if URL was changed in settings
        val currentUrl = binding.webView.url
        val configuredUrl = preferences.getServerUrl()
        if (currentUrl != null && !currentUrl.startsWith(configuredUrl)) {
            loadYarrUrl()
        }
    }

    override fun onPause() {
        binding.webView.onPause()

        // Flush cookies to ensure they are persisted
        if (preferences.isPersistAuthEnabled()) {
            CookieManager.getInstance().flush()
        }

        super.onPause()
    }

    override fun onDestroy() {
        binding.webView.destroy()
        super.onDestroy()
    }

    private inner class YarrandWebViewClient : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?
        ): Boolean {
            val url = request?.url?.toString() ?: return false
            val serverUrl = preferences.getServerUrl()

            // Only allow navigation within the configured Yarr server
            return if (url.startsWith(serverUrl)) {
                false // Let WebView handle it
            } else {
                // External links - check preference
                if (preferences.isBlockExternalLinksEnabled()) {
                    Toast.makeText(
                        this@MainActivity,
                        R.string.external_link_blocked,
                        Toast.LENGTH_SHORT
                    ).show()
                    true // Block the navigation
                } else {
                    // Open external link in browser/app
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            R.string.external_link_open_failed,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    true // Prevent WebView from loading
                }
            }
        }

        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            binding.progressBar.visibility = View.VISIBLE
        }

        override fun onPageFinished(view: WebView?, url: String?) {
            super.onPageFinished(view, url)
            binding.progressBar.visibility = View.GONE
            // Removed swipeRefresh.isRefreshing
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            super.onReceivedError(view, request, error)
            if (request?.isForMainFrame == true) {
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.error_loading_page, error?.description),
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onReceivedSslError(view: WebView?, handler: android.webkit.SslErrorHandler?, error: android.net.http.SslError?) {
            // If the user has enabled allowing self-signed certs, permit it for localhost or the configured host
            try {
                val allow = preferences.isAllowSelfSignedEnabled()
                val sslError = error
                val sslHandler = handler
                val urlHost = sslError?.url?.let { android.net.Uri.parse(it).host } ?: ""
                val configuredHost = preferences.getServerUrl().let {
                    if (it.isBlank()) "" else android.net.Uri.parse(it).host ?: ""
                }

                if (allow && (urlHost == "localhost" || urlHost == "127.0.0.1" || urlHost == configuredHost)) {
                    sslHandler?.proceed()
                    return
                }
            } catch (e: Exception) {
                // Fall through to cancel below
            }

            // Default: cancel and show a helpful message
            try {
                handler?.cancel()
            } catch (_: Exception) {}
            Toast.makeText(
                this@MainActivity,
                getString(R.string.ssl_error_blocked),
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private inner class YarrandWebChromeClient : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            binding.progressBar.progress = newProgress
        }

        override fun onReceivedTitle(view: WebView?, title: String?) {
            super.onReceivedTitle(view, title)
            supportActionBar?.title = title ?: getString(R.string.app_name)
        }
    }
}
