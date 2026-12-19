package com.vdsQRscanner.qr.util

import android.net.Uri
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Языки приложения. Названия — на самом языке (endonym), поэтому не переводятся.
 * Список должен совпадать с res/xml/locales_config.xml и localeFilters в build.gradle.kts.
 */
enum class AppLanguage(val tag: String, val endonym: String) {
    EN("en", "English"),
    DE("de", "Deutsch"),
    FR("fr", "Français"),
    RU("ru", "Русский"),
    ES("es", "Español"),
    PT("pt", "Português");

    /** Короткий код для кнопки в верхней панели: EN, DE, … */
    val code: String get() = name

    companion object {
        /** Язык, на котором сейчас показан интерфейс. Неизвестный язык → английский (ресурсы по умолчанию). */
        fun from(locale: Locale?): AppLanguage =
            entries.firstOrNull { it.tag == locale?.language } ?: EN
    }
}

/** Переключает язык приложения; Activity пересоздаётся автоматически. */
fun setAppLanguage(language: AppLanguage) {
    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.tag))
}

/**
 * Адрес политики конфиденциальности на GitHub Pages: сайт организации vds-qr-scanner
 * (этот же репозиторий vds-qr-scanner.github.io, страницы — в папке docs).
 */
private const val PRIVACY_POLICY_BASE_URL = "https://vds-qr-scanner.github.io/"

/** Страница политики на нужном языке, например …/vds-qr-scanner/de.html. */
fun privacyPolicyUri(language: AppLanguage): Uri =
    "$PRIVACY_POLICY_BASE_URL${language.tag}.html".toUri()
