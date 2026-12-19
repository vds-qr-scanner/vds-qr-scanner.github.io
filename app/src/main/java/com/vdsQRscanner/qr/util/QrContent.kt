package com.vdsQRscanner.qr.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.runtime.saveable.Saver
import androidx.core.net.toUri
import com.google.mlkit.vision.barcode.common.Barcode
import com.vdsQRscanner.qr.R

/** Что содержится в QR-коде. */
sealed interface QrContent {
    /** Текст, который показываем пользователю и копируем в буфер обмена. */
    val value: String

    /** Веб-ссылка (http/https) — её можно открыть в браузере или приложении. */
    data class Link(val uri: Uri) : QrContent {
        override val value: String get() = uri.toString()
    }

    /** Всё остальное: текст, Wi‑Fi, контакт, ссылки других типов и т.п. */
    data class PlainText(val text: String) : QrContent {
        override val value: String get() = text
    }
}

private val WEB_SCHEMES = setOf("http", "https")

/** Разбирает распознанный ML Kit QR-код. Возвращает null для пустого кода. */
fun Barcode.toQrContent(): QrContent? {
    val raw = rawValue?.trim()
    if (raw.isNullOrEmpty()) return null

    // Для кодов типа URL ML Kit отдельно выделяет саму ссылку.
    val isUrlType = valueType == Barcode.TYPE_URL
    val candidate = url?.url?.trim()?.takeIf { isUrlType && it.isNotEmpty() } ?: raw
    val uri = candidate.toUri().normalizeScheme()

    return when {
        uri.scheme in WEB_SCHEMES && !uri.host.isNullOrEmpty() -> QrContent.Link(uri)
        // Ссылка без схемы, например «example.com/page».
        isUrlType && uri.scheme == null -> QrContent.Link("https://$candidate".toUri())
        else -> QrContent.PlainText(raw)
    }
}

/** Сохраняет результат сканирования при повороте экрана и пересоздании Activity (смена темы/языка). */
val QrContentSaver = Saver<QrContent?, String>(
    save = { content ->
        when (content) {
            is QrContent.Link -> "L" + content.value
            is QrContent.PlainText -> "T" + content.value
            null -> null
        }
    },
    restore = { saved ->
        val value = saved.drop(1)
        if (saved.startsWith("L")) QrContent.Link(value.toUri()) else QrContent.PlainText(value)
    },
)

/**
 * Открывает ссылку: Android сам выберет браузер или приложение, которое её обрабатывает.
 * Возвращает false, если открыть ссылку нечем.
 */
fun Context.openLink(uri: Uri): Boolean = try {
    startActivity(
        Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
    )
    true
} catch (_: ActivityNotFoundException) {
    false
}

/** Как [openLink], но если открыть нечем — показывает подсказку. */
fun Context.openLinkOrToast(uri: Uri) {
    if (!openLink(uri)) {
        Toast.makeText(this, R.string.link_no_app, Toast.LENGTH_SHORT).show()
    }
}

/** Копирует текст в буфер обмена. */
fun Context.copyToClipboard(text: String) {
    val clipboard = getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), text))
    // С Android 13 система сама показывает уведомление о копировании.
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }
}
