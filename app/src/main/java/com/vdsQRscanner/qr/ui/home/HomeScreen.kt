package com.vdsQRscanner.qr.ui.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.vdsQRscanner.qr.R
import com.vdsQRscanner.qr.ui.theme.VDS_QRScannerTheme
import com.vdsQRscanner.qr.util.AppLanguage
import com.vdsQRscanner.qr.util.QrContent

/** Какой диалог о разрешении на камеру сейчас показан. */
private enum class PermissionDialog { None, Rationale, OpenSettings }

/**
 * Главный экран вместе с логикой разрешения на камеру.
 * [onStartScan] вызывается, только когда доступ к камере уже есть.
 */
@Composable
fun HomeRoute(
    topBar: @Composable () -> Unit,
    result: QrContent?,
    onStartScan: () -> Unit,
    onOpenLink: (Uri) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var dialog by rememberSaveable { mutableStateOf(PermissionDialog.None) }

    fun shouldShowRationale(): Boolean =
        activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        dialog = when {
            granted -> {
                onStartScan()
                PermissionDialog.None
            }
            // Пользователь отказал, но запросить ещё раз можно — объясняем зачем нужна камера.
            shouldShowRationale() -> PermissionDialog.Rationale
            // Система больше не показывает запрос («Больше не спрашивать») — только через настройки.
            else -> PermissionDialog.OpenSettings
        }
    }

    HomeScreen(
        topBar = topBar,
        result = result,
        onScanClick = {
            when {
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED -> onStartScan()
                shouldShowRationale() -> dialog = PermissionDialog.Rationale
                else -> permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        },
        onOpenLink = onOpenLink,
        onCopy = onCopy,
        modifier = modifier,
    )

    when (dialog) {
        PermissionDialog.Rationale -> PermissionAlertDialog(
            text = stringResource(R.string.camera_permission_rationale),
            confirmText = stringResource(R.string.action_allow),
            onConfirm = {
                dialog = PermissionDialog.None
                permissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onDismiss = { dialog = PermissionDialog.None },
        )

        PermissionDialog.OpenSettings -> PermissionAlertDialog(
            text = stringResource(R.string.camera_permission_settings),
            confirmText = stringResource(R.string.action_open_settings),
            onConfirm = {
                dialog = PermissionDialog.None
                context.startActivity(
                    Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        "package:${context.packageName}".toUri(),
                    )
                )
            },
            onDismiss = { dialog = PermissionDialog.None },
        )

        PermissionDialog.None -> Unit
    }
}

/** Радиус углов — как у фона в ic_scan_logo (16% от размера), чтобы эффект нажатия не выходил за иконку. */
private val ScanIconShape = RoundedCornerShape(percent = 16)

/**
 * Главный экран: верхняя панель и иконка-кнопка «Сканировать».
 * Если есть [result] — вместо кнопки QR-код, его содержимое и кнопки «Открыть» / «Скопировать»
 * (к кнопке сканирования возвращает системная кнопка «Назад»).
 */
@Composable
fun HomeScreen(
    topBar: @Composable () -> Unit,
    result: QrContent?,
    onScanClick: () -> Unit,
    onOpenLink: (Uri) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        topBar()
        if (result == null) {
            StartContent(onScanClick = onScanClick, modifier = Modifier.weight(1f))
        } else {
            // Как в Penpot: содержимое сверху с отступом 40; длинный текст или альбомная ориентация — прокрутка.
            ScanResult(
                result = result,
                onOpenLink = onOpenLink,
                onCopy = onCopy,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 40.dp),
            )
        }
    }
}

/**
 * Стартовый вид (как в Penpot): верх кнопки «Сканировать» — на 1/3 высоты экрана, под ней подсказка.
 * Отступ считаем от верхнего края экрана: вычитаем строку состояния и верхнюю панель, которые выше.
 */
@Composable
private fun StartContent(onScanClick: () -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val screenHeight = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    val systemBarTop = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding()
    val topSpace = (screenHeight / 3 - systemBarTop - HomeTopBarHeight).coerceAtLeast(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, top = topSpace, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScanButton(onClick = onScanClick)
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.scan_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 312.dp),
        )
    }
}

@Composable
private fun ScanButton(onClick: () -> Unit) {
    Image(
        painter = painterResource(R.drawable.ic_scan_logo),
        // Для читалок экрана иконка остаётся кнопкой «Сканировать».
        contentDescription = stringResource(R.string.scan_button),
        modifier = Modifier
            .size(128.dp)
            .clip(ScanIconShape)
            .clickable(role = Role.Button, onClick = onClick),
    )
}

/** Отсканированный QR-код, его содержимое и действия с ним. */
@Composable
private fun ScanResult(
    result: QrContent,
    onOpenLink: (Uri) -> Unit,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        QrCodeImage(
            content = result.value,
            contentDescription = stringResource(R.string.result_qr_description),
            modifier = Modifier.size(216.dp),
        )
        Spacer(Modifier.height(16.dp))
        SelectionContainer {
            Text(
                text = result.value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = if (result is QrContent.Link) 3 else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(16.dp))
        when (result) {
            is QrContent.Link -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onOpenLink(result.uri) }) {
                    Text(stringResource(R.string.action_open))
                }
                OutlinedButton(onClick = { onCopy(result.value) }) {
                    Text(stringResource(R.string.action_copy_link))
                }
            }

            is QrContent.PlainText -> OutlinedButton(onClick = { onCopy(result.value) }) {
                Text(stringResource(R.string.action_copy_text))
            }
        }
    }
}

@Composable
private fun PermissionAlertDialog(
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.camera_permission_title)) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmText) } },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    )
}

@Composable
private fun PreviewTopBar() {
    HomeTopBar(
        darkTheme = false,
        onDarkThemeChange = {},
        autoOpenLinks = false,
        onAutoOpenLinksChange = {},
        language = AppLanguage.EN,
        onLanguageSelected = {},
        onPrivacyPolicyClick = {},
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenPreview() {
    VDS_QRScannerTheme {
        HomeScreen(
            topBar = { PreviewTopBar() },
            result = null,
            onScanClick = {},
            onOpenLink = {},
            onCopy = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun HomeScreenResultPreview() {
    VDS_QRScannerTheme {
        HomeScreen(
            topBar = { PreviewTopBar() },
            result = QrContent.Link("https://example.com/promo/2026".toUri()),
            onScanClick = {},
            onOpenLink = {},
            onCopy = {},
        )
    }
}
