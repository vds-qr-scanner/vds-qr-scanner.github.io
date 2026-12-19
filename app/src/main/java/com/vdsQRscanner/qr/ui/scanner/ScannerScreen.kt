package com.vdsQRscanner.qr.ui.scanner

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.LocalActivity
import androidx.camera.core.Camera
import androidx.camera.core.TorchState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vdsQRscanner.qr.R
import com.vdsQRscanner.qr.util.QrContent
import com.vdsQRscanner.qr.util.toQrContent

/**
 * Экран сканера: превью камеры на весь экран, окошко сканирования, фонарик.
 * Первый распознанный QR-код передаётся в [onResult] — дальше решает главный экран.
 */
@Composable
fun ScannerScreen(
    onResult: (QrContent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    // Разрешение могли отозвать, пока приложение было в фоне — тогда возвращаемся на главный экран.
    val hasCameraPermission = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
    }
    if (!hasCameraPermission) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    LightSystemBarIcons()

    var camera by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf(false) }
    // Анализатор может прислать ещё несколько кадров, пока экран закрывается, — берём только первый код.
    var delivered by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        if (cameraError) {
            Text(
                text = stringResource(R.string.scanner_camera_error),
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.Center),
            )
        } else {
            QrCameraPreview(
                onQrCode = { barcode ->
                    if (delivered) return@QrCameraPreview
                    val content = barcode.toQrContent() ?: return@QrCameraPreview
                    delivered = true
                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                    onResult(content)
                },
                onCameraReady = { camera = it },
                onError = { cameraError = true },
                modifier = Modifier.fillMaxSize(),
            )
            ScannerOverlay(hint = stringResource(R.string.scanner_hint))
        }

        ScannerTopBar(
            camera = camera,
            onClose = onClose,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                ),
        )
    }
}

/** Кнопки поверх камеры: «Закрыть» слева, фонарик справа (если он есть на устройстве). */
@Composable
private fun ScannerTopBar(camera: Camera?, onClose: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.action_close),
                tint = Color.White,
            )
        }
        if (camera != null && camera.cameraInfo.hasFlashUnit()) {
            TorchButton(camera)
        }
    }
}

@Composable
private fun TorchButton(camera: Camera) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var torchOn by remember(camera) { mutableStateOf(false) }

    // Следим за реальным состоянием фонарика: он выключается, например, когда приложение свёрнуто.
    DisposableEffect(camera, lifecycleOwner) {
        val torchState = camera.cameraInfo.torchState
        val observer = Observer<Int> { torchOn = it == TorchState.ON }
        torchState.observe(lifecycleOwner, observer)
        onDispose { torchState.removeObserver(observer) }
    }

    IconButton(onClick = { camera.cameraControl.enableTorch(!torchOn) }) {
        Icon(
            painter = painterResource(if (torchOn) R.drawable.ic_flash_off else R.drawable.ic_flash_on),
            contentDescription = stringResource(if (torchOn) R.string.torch_off else R.string.torch_on),
            tint = Color.White,
        )
    }
}

/** Светлые значки в строке состояния и панели навигации, пока открыт тёмный экран камеры. */
@Composable
private fun LightSystemBarIcons() {
    val activity = LocalActivity.current ?: return
    val view = LocalView.current
    DisposableEffect(activity, view) {
        val controller = WindowCompat.getInsetsController(activity.window, view)
        val wasLightStatusBars = controller.isAppearanceLightStatusBars
        val wasLightNavigationBars = controller.isAppearanceLightNavigationBars
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        onDispose {
            controller.isAppearanceLightStatusBars = wasLightStatusBars
            controller.isAppearanceLightNavigationBars = wasLightNavigationBars
        }
    }
}
