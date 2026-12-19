package com.vdsQRscanner.qr.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

/** Настройки, которые приложение помнит между запусками (хранятся только на устройстве). */
class AppSettings(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Режим темы для [AppCompatDelegate.setDefaultNightMode]. По умолчанию — как в системе. */
    var nightMode: Int
        get() = prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) = prefs.edit { putInt(KEY_NIGHT_MODE, value) }

    /** Переключатель «☑»: открывать ссылку сразу после сканирования. По умолчанию выключен. */
    var autoOpenLinks: Boolean
        get() = prefs.getBoolean(KEY_AUTO_OPEN_LINKS, false)
        set(value) = prefs.edit { putBoolean(KEY_AUTO_OPEN_LINKS, value) }

    /** true, пока приложение ни разу не запускалось (нужно, чтобы выбрать английский язык). */
    var isFirstLaunch: Boolean
        get() = prefs.getBoolean(KEY_FIRST_LAUNCH, true)
        set(value) = prefs.edit { putBoolean(KEY_FIRST_LAUNCH, value) }

    private companion object {
        const val PREFS_NAME = "settings"
        const val KEY_NIGHT_MODE = "night_mode"
        const val KEY_AUTO_OPEN_LINKS = "auto_open_links"
        const val KEY_FIRST_LAUNCH = "first_launch"
    }
}
