package com.yhxjlb.apkdownloader.util

import android.content.Context
import android.content.SharedPreferences

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    var downloadMethod: String
        get() = prefs.getString(KEY_DOWNLOAD_METHOD, METHOD_SYSTEM) ?: METHOD_SYSTEM
        set(value) = prefs.edit().putString(KEY_DOWNLOAD_METHOD, value).apply()

    var postDownloadAction: String
        get() = prefs.getString(KEY_POST_DOWNLOAD, ACTION_AUTO_INSTALL) ?: ACTION_AUTO_INSTALL
        set(value) = prefs.edit().putString(KEY_POST_DOWNLOAD, value).apply()

    var backgroundTheme: String
        get() = prefs.getString(KEY_BG_THEME, THEME_SKY_BLUE) ?: THEME_SKY_BLUE
        set(value) = prefs.edit().putString(KEY_BG_THEME, value).apply()

    companion object {
        private const val PREF_NAME = "apk_downloader_prefs"
        const val KEY_DOWNLOAD_METHOD = "download_method"
        const val KEY_POST_DOWNLOAD = "post_download"
        const val KEY_BG_THEME = "bg_theme"
        const val METHOD_SYSTEM = "system"
        const val METHOD_IN_APP = "in_app"
        const val ACTION_AUTO_INSTALL = "auto_install"
        const val ACTION_MANUAL_INSTALL = "manual_install"
        const val THEME_SKY_BLUE = "sky_blue"
        const val THEME_SAKURA_PINK = "sakura_pink"
    }
}
