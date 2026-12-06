package com.danielfn.yarrand

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.ValueCallback
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.danielfn.yarrand.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), RefreshCallbacks {
    private lateinit var binding: ActivityMainBinding
    private lateinit var preferences: YarrandPreferences
    private lateinit var feedRefresher: FeedRefresher
    private var requestedUrl: String? = null

    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null
    private val fileChooserLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            fileChooserCallback?.onReceiveValue(
                WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            )
            fileChooserCallback = null
        }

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
            webViewClient = createWebViewClient()
            webChromeClient = YarrWebChromeClient(
                onProgress = { progress -> binding.progressBar.progress = progress },
                onTitle = { title -> supportActionBar?.title = title ?: getString(R.string.app_name) },
                onFileChooserPending = { callback ->
                    // Answer any callback left pending by a previous chooser run
                    // exactly once, then keep the new one for the launcher result.
                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = callback
                },
                showFileChooser = { intent ->
                    try {
                        fileChooserLauncher.launch(intent)
                        true
                    } catch (e: ActivityNotFoundException) {
                        fileChooserCallback?.onReceiveValue(null)
                        fileChooserCallback = null
                        false
                    }
                }
            )
            setDownloadListener(
                YarrDownloadListener(
                    context = this@MainActivity,
                    serverUrl = { preferences.getServerUrl() },
                    userAgent = { settings.userAgentString }
                )
            )
            feedRefresher = FeedRefresher(
                webView = binding.webView,
                callbacks = this@MainActivity,
                serverUrl = { preferences.getServerUrl() }
            )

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
            setAcceptThirdPartyCookies(binding.webView, false)

            // Handle authentication cookie persistence based on user preference
            if (!preferences.isPersistAuthEnabled()) {
                // If user disabled persistence, remove cookies on app start
                removeAllCookies(null)
            }
        }
    }

    private fun createWebViewClient() = YarrWebViewClient(
        isInternal = { url -> ServerUrlMatcher.isInternal(url, preferences.getServerUrl()) },
        blockExternal = { preferences.isBlockExternalLinksEnabled() },
        onExternalBlocked = {
            Toast.makeText(this, R.string.external_link_blocked, Toast.LENGTH_SHORT).show()
        },
        openExternal = { url ->
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, R.string.external_link_open_failed, Toast.LENGTH_SHORT).show()
            }
            true
        },
        onMainFrameError = { description ->
            Toast.makeText(
                this,
                getString(R.string.error_loading_page, description),
                Toast.LENGTH_LONG
            ).show()
        },
        onPageStarted = { binding.progressBar.visibility = View.VISIBLE },
        onPageFinished = {
            binding.progressBar.visibility = View.GONE
            // Restore a visible scrollbar in article view (WebView hides nested ones)
            JsAssets.injectCss(binding.webView, "scrollbar.css")
        },
        allowSelfSigned = { preferences.isAllowSelfSignedEnabled() },
        configuredHost = {
            preferences.getServerUrl().let {
                if (it.isBlank()) "" else Uri.parse(it).host ?: ""
            }
        },
        onSslErrorBlocked = {
            Toast.makeText(this, R.string.ssl_error_blocked, Toast.LENGTH_LONG).show()
        }
    )

    override fun onStarted() {
        Toast.makeText(this, R.string.refresh_started, Toast.LENGTH_SHORT).show()
    }

    override fun onPending(pending: Int) {
        Toast.makeText(this, getString(R.string.refresh_pending, pending), Toast.LENGTH_SHORT).show()
    }

    override fun onFinished() {
        Toast.makeText(this, R.string.refresh_finished, Toast.LENGTH_SHORT).show()
    }

    override fun onFailed() {
        Toast.makeText(this, R.string.refresh_failed, Toast.LENGTH_SHORT).show()
    }

    private fun loadYarrUrl() {
        val serverUrl = preferences.getServerUrl()
        if (serverUrl.isBlank()) {
            // Show settings if no URL is configured
            showSettingsForFirstTime()
        } else {
            requestedUrl = serverUrl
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
                feedRefresher.refreshFeeds()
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
                binding.webView.evaluateJavascript(
                    JsAssets.load(this@MainActivity, "navigation.js")
                ) { result ->
                    // If result is "true", we handled back within the SPA, do nothing more
                    // If result is "false", we're at the top level and should exit
                    if (result == "true") {
                        // Back was handled within the SPA, nothing more to do
                    } else {
                        // At the top level: keep the app's state and background it
                        moveTaskToBack(true)
                    }
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()

        // Load the URL if it has never been requested (first launch) or was
        // changed in Settings; avoids a double load on the first onResume.
        val configuredUrl = preferences.getServerUrl()
        if (configuredUrl.isNotBlank() && configuredUrl != requestedUrl) {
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
        // Never leave the WebView with an unanswered file chooser callback.
        fileChooserCallback?.onReceiveValue(null)
        fileChooserCallback = null
        binding.webView.destroy()
        super.onDestroy()
    }
}
