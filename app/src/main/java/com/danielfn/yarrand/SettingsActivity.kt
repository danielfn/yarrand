package com.danielfn.yarrand

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.danielfn.yarrand.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var preferences: YarrandPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        preferences = YarrandPreferences(this)

        setupToolbar()
        loadSettings()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = getString(R.string.settings_title)
        }
    }

    private fun loadSettings() {
        binding.serverUrlInput.setText(preferences.getServerUrl())
        binding.persistAuthSwitch.isChecked = preferences.isPersistAuthEnabled()
        binding.allowSelfSignedSwitch.isChecked = preferences.isAllowSelfSignedEnabled()
        binding.blockExternalLinksSwitch.isChecked = preferences.isBlockExternalLinksEnabled()
    }

    private fun setupListeners() {
        binding.saveButton.setOnClickListener {
            saveSettings()
        }

        binding.testConnectionButton.setOnClickListener {
            testConnection()
        }
    }

    private fun saveSettings() {
        val url = binding.serverUrlInput.text.toString().trim()

        if (url.isBlank()) {
            binding.serverUrlInput.error = getString(R.string.error_url_empty)
            return
        }

        if (!isValidUrl(url)) {
            binding.serverUrlInput.error = getString(R.string.error_url_invalid)
            return
        }

        // Remove trailing slash
        val cleanUrl = url.trimEnd('/')

        preferences.setServerUrl(cleanUrl)
        preferences.setPersistAuth(binding.persistAuthSwitch.isChecked)
        preferences.setAllowSelfSigned(binding.allowSelfSignedSwitch.isChecked)
        preferences.setBlockExternalLinks(binding.blockExternalLinksSwitch.isChecked)

        Toast.makeText(
            this,
            R.string.settings_saved,
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }

    private fun testConnection() {
        val url = binding.serverUrlInput.text.toString().trim()

        if (url.isBlank()) {
            binding.serverUrlInput.error = getString(R.string.error_url_empty)
            return
        }

        if (!isValidUrl(url)) {
            binding.serverUrlInput.error = getString(R.string.error_url_invalid)
            return
        }

        Toast.makeText(
            this,
            getString(R.string.test_connection_info, url),
            Toast.LENGTH_LONG
        ).show()
    }

    private fun isValidUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
