package com.vdsQRscanner.qr.ui.scanner

import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation

/**
 * Превью камеры с распознаванием QR-кодов (CameraX + ML Kit).
 *
 * Камера привязана к жизненному циклу экрана: выключается, когда приложение свёрнуто,
 * и освобождается, когда composable уходит с экрана.
 *
 * @param onQrCode вызывается на главном потоке для каждого кадра, где найден QR-код.
 * @param onCameraReady получает [Camera] после запуска (нужно для фонарика).
 * @param onError вызывается, если камеру запустить не удалось.
 */
@Composable
fun QrCameraPreview(
    onQrCode: (Barcode) -> Unit,
    onCameraReady: (Camera) -> Unit,
    onError: (Throwable) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var surfaceRequest by remember { mutableStateOf<SurfaceRequest?>(null) }
    val currentOnQrCode by rememberUpdatedState(onQrCode)
    val currentOnCameraReady by rememberUpdatedState(onCameraReady)
    val currentOnError by rememberUpdatedState(onError)

    LaunchedEffect(lifecycleOwner) {
        val executor = ContextCompat.getMainExecutor(context)
        // Ищем только QR-коды: быстрее и меньше ложных срабатываний.
        val scanner = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
        )
        val preview = Preview.Builder().build().apply {
            setSurfaceProvider { request -> surfaceRequest = request }
        }
        val analysis = ImageAnalysis.Builder()
            // Анализируем только свежий кадр, старые отбрасываем.
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analysis.setAnalyzer(
            executor,
            MlKitAnalyzer(
                listOf(scanner),
                // Координаты кода на экране не нужны — только его содержимое.
                ImageAnalysis.COORDINATE_SYSTEM_ORIGINAL,
                executor,
            ) { result ->
                result.getValue(scanner)
                    ?.firstOrNull { !it.rawValue.isNullOrEmpty() }
                    ?.let(currentOnQrCode)
            },
        )

        var provider: ProcessCameraProvider? = null
        try {
            val cameraProvider = ProcessCameraProvider.awaitInstance(context)
            provider = cameraProvider
            // На некоторых планшетах и хромбуках есть только фронтальная камера.
            val selector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            val camera = cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            currentOnCameraReady(camera)
            awaitCancellation()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            currentOnError(e)
        } finally {
            provider?.unbind(preview, analysis)
            analysis.clearAnalyzer()
            scanner.close()
        }
    }

    surfaceRequest?.let { request ->
        CameraXViewfinder(surfaceRequest = request, modifier = modifier)
    }
}
