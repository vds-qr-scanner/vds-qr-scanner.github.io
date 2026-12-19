package com.vdsQRscanner.qr.ui.scanner

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

private val MaxFrameSize = 300.dp
private val FrameCornerRadius = 16.dp
private val FrameCornerLength = 32.dp
private val FrameStrokeWidth = 4.dp

/**
 * Затемнение поверх превью камеры с прозрачным квадратным «окошком» по центру,
 * уголками рамки, анимированной линией сканирования и подсказкой под окошком.
 */
@Composable
fun ScannerOverlay(hint: String, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val frameSize = min(min(maxWidth, maxHeight) * 0.7f, MaxFrameSize)

        val transition = rememberInfiniteTransition(label = "scanLine")
        val linePosition by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "scanLinePosition",
        )
        val lineColor = MaterialTheme.colorScheme.primary

        Spacer(
            modifier = Modifier
                .fillMaxSize()
                // Отдельный слой нужен, чтобы BlendMode.Clear «прорезал» затемнение, а не превью.
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithCache {
                    val framePx = frameSize.toPx()
                    val topLeft = Offset((size.width - framePx) / 2, (size.height - framePx) / 2)
                    val cornerRadius = FrameCornerRadius.toPx()
                    val corners = frameCornersPath(topLeft, framePx, cornerRadius, FrameCornerLength.toPx())
                    val cornerStroke = Stroke(
                        width = FrameStrokeWidth.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    val lineInset = 12.dp.toPx()

                    onDrawBehind {
                        drawRect(Color.Black.copy(alpha = 0.6f))
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = topLeft,
                            size = Size(framePx, framePx),
                            cornerRadius = CornerRadius(cornerRadius),
                            blendMode = BlendMode.Clear,
                        )
                        drawPath(corners, Color.White, style = cornerStroke)

                        // Состояние анимации читается только при отрисовке — без лишних рекомпозиций.
                        val y = topLeft.y + framePx * (0.05f + 0.9f * linePosition)
                        drawLine(
                            color = lineColor,
                            start = Offset(topLeft.x + lineInset, y),
                            end = Offset(topLeft.x + framePx - lineInset, y),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }
                }
        )

        Text(
            text = hint,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = frameSize / 2 + HintOffset)
                .padding(horizontal = 32.dp),
        )
    }
}

private val HintOffset: Dp = 40.dp

/** Четыре скруглённых уголка рамки окошка. */
private fun frameCornersPath(topLeft: Offset, size: Float, radius: Float, length: Float): Path {
    val left = topLeft.x
    val top = topLeft.y
    val right = left + size
    val bottom = top + size
    return Path().apply {
        // Левый верхний
        moveTo(left, top + length)
        lineTo(left, top + radius)
        quadraticTo(left, top, left + radius, top)
        lineTo(left + length, top)
        // Правый верхний
        moveTo(right - length, top)
        lineTo(right - radius, top)
        quadraticTo(right, top, right, top + radius)
        lineTo(right, top + length)
        // Правый нижний
        moveTo(right, bottom - length)
        lineTo(right, bottom - radius)
        quadraticTo(right, bottom, right - radius, bottom)
        lineTo(right - length, bottom)
        // Левый нижний
        moveTo(left + length, bottom)
        lineTo(left + radius, bottom)
        quadraticTo(left, bottom, left, bottom - radius)
        lineTo(left, bottom - length)
    }
}
