package com.vdsQRscanner.qr.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.WriterException
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.math.floor

private val QrCardShape = RoundedCornerShape(16.dp)

/**
 * Картинка QR-кода для [content]: чёрные модули на белой карточке с тонкой рамкой (как в Penpot).
 * Белое поле вокруг (quiet zone) нужно, чтобы код можно было отсканировать с экрана другим телефоном.
 */
@Composable
fun QrCodeImage(content: String, contentDescription: String, modifier: Modifier = Modifier) {
    val matrix = remember(content) { encodeQrCode(content) }
    Box(
        modifier = modifier
            .clip(QrCardShape)
            .background(Color.White)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, QrCardShape)
            .padding(16.dp)
            .semantics {
                this.contentDescription = contentDescription
                role = Role.Image
            },
    ) {
        if (matrix != null) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val path = matrix.toPath(size)
                        onDrawBehind { drawPath(path, Color.Black) }
                    },
            )
        }
    }
}

/** Кодирует текст в матрицу QR-кода (1 элемент = 1 модуль). null — если текст не помещается в QR. */
private fun encodeQrCode(content: String): BitMatrix? = try {
    QRCodeWriter().encode(
        content,
        BarcodeFormat.QR_CODE,
        0,
        0,
        mapOf(
            EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
            EncodeHintType.MARGIN to 0,
        ),
    )
} catch (_: WriterException) {
    null
} catch (_: IllegalArgumentException) {
    null
}

/** Все тёмные модули одним контуром; размер модуля — целое число пикселей, чтобы не было полос между ними. */
private fun BitMatrix.toPath(area: Size): Path {
    val modules = width
    val cell = floor(area.minDimension / modules).coerceAtLeast(1f)
    val origin = Offset((area.width - cell * modules) / 2f, (area.height - cell * modules) / 2f)
    return Path().apply {
        for (y in 0 until height) {
            for (x in 0 until modules) {
                if (get(x, y)) {
                    addRect(Rect(Offset(origin.x + x * cell, origin.y + y * cell), Size(cell, cell)))
                }
            }
        }
    }
}
