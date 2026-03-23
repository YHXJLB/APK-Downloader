package com.yhxjlb.apkdownloader

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.yhxjlb.apkdownloader.databinding.ActivityMainBinding
import com.yhxjlb.apkdownloader.fragment.DownloadFragment
import com.yhxjlb.apkdownloader.fragment.SettingsFragment
import com.yhxjlb.apkdownloader.util.AppPreferences

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val downloadFragment = DownloadFragment()
    private val settingsFragment = SettingsFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .add(R.id.fragment_container, downloadFragment, "download")
                .add(R.id.fragment_container, settingsFragment, "settings")
                .hide(settingsFragment)
                .commit()
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_download -> {
                    supportFragmentManager.beginTransaction()
                        .show(downloadFragment)
                        .hide(settingsFragment)
                        .commit()
                    true
                }
                R.id.nav_settings -> {
                    supportFragmentManager.beginTransaction()
                        .hide(downloadFragment)
                        .show(settingsFragment)
                        .commit()
                    true
                }
                else -> false
            }
        }
    }

    fun applyTheme() {
        val prefs = AppPreferences(this)
        val bgRes = if (prefs.backgroundTheme == AppPreferences.THEME_SAKURA_PINK) {
            R.drawable.bg_sakura_pink
        } else {
            R.drawable.bg_sky_blue
        }
        binding.root.setBackgroundResource(bgRes)
    }
}
