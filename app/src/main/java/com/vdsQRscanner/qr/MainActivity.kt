package com.vdsQRscanner.qr

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.vdsQRscanner.qr.ui.home.HomeRoute
import com.vdsQRscanner.qr.ui.home.HomeTopBar
import com.vdsQRscanner.qr.ui.scanner.ScannerScreen
import com.vdsQRscanner.qr.ui.theme.VDS_QRScannerTheme
import com.vdsQRscanner.qr.util.AppLanguage
import com.vdsQRscanner.qr.util.AppSettings
import com.vdsQRscanner.qr.util.QrContent
import com.vdsQRscanner.qr.util.QrContentSaver
import com.vdsQRscanner.qr.util.copyToClipboard
import com.vdsQRscanner.qr.util.openLinkOrToast
import com.vdsQRscanner.qr.util.privacyPolicyUri
import com.vdsQRscanner.qr.util.setAppLanguage

// AppCompatActivity нужна для смены языка приложения (setApplicationLocales) и темы День/Ночь.
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val settings = AppSettings(this)
        // Тему применяем до super.onCreate, чтобы экран сразу открылся в нужных цветах.
        AppCompatDelegate.setDefaultNightMode(settings.nightMode)
        super.onCreate(savedInstanceState)

        // При первой установке приложение открывается на английском (если язык ещё не выбран в системе).
        if (settings.isFirstLaunch) {
            settings.isFirstLaunch = false
            if (AppCompatDelegate.getApplicationLocales().isEmpty) {
                setAppLanguage(AppLanguage.EN)
            }
        }

        enableEdgeToEdge()
        setContent {
            VDS_QRScannerTheme {
                QrScannerApp(settings)
            }
        }
    }
}

/** Экраны приложения. */
private enum class Screen { Home, Scanner }

@Composable
private fun QrScannerApp(settings: AppSettings) {
    val context = LocalContext.current
    // rememberSaveable — состояние переживает поворот экрана и смену темы/языка.
    var screen by rememberSaveable { mutableStateOf(Screen.Home) }
    var result by rememberSaveable(stateSaver = QrContentSaver) { mutableStateOf<QrContent?>(null) }
    var autoOpenLinks by remember { mutableStateOf(settings.autoOpenLinks) }

    // «Назад»: из сканера — на главный экран; с результата — к кнопке «Сканировать».
    // На стартовом экране обработчик выключен, и «Назад» закрывает приложение как обычно.
    val backState = rememberNavigationEventState(currentInfo = NavigationEventInfo.None)
    NavigationBackHandler(
        state = backState,
        isBackEnabled = screen == Screen.Scanner || result != null,
        onBackCompleted = {
            if (screen == Screen.Scanner) screen = Screen.Home else result = null
        },
    )

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        when (screen) {
            Screen.Home -> HomeRoute(
                topBar = {
                    val darkTheme = isSystemInDarkTheme()
                    val language = AppLanguage.from(LocalConfiguration.current.locales[0])
                    HomeTopBar(
                        darkTheme = darkTheme,
                        onDarkThemeChange = { dark ->
                            val mode = if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                            settings.nightMode = mode
                            AppCompatDelegate.setDefaultNightMode(mode)
                        },
                        autoOpenLinks = autoOpenLinks,
                        onAutoOpenLinksChange = { enabled ->
                            autoOpenLinks = enabled
                            settings.autoOpenLinks = enabled
                            Toast.makeText(
                                context,
                                if (enabled) R.string.auto_open_on else R.string.auto_open_off,
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        language = language,
                        onLanguageSelected = ::setAppLanguage,
                        onPrivacyPolicyClick = { context.openLinkOrToast(privacyPolicyUri(language)) },
                    )
                },
                result = result,
                onStartScan = { screen = Screen.Scanner },
                onOpenLink = { context.openLinkOrToast(it) },
                onCopy = { context.copyToClipboard(it) },
                modifier = Modifier.padding(innerPadding),
            )

            // Сканер рисует камеру на весь экран и сам учитывает системные отступы.
            Screen.Scanner -> ScannerScreen(
                onResult = { content ->
                    result = content
                    screen = Screen.Home
                    // «☑» включён — сразу переходим по ссылке; на главном экране остаётся результат.
                    if (autoOpenLinks && content is QrContent.Link) {
                        context.openLinkOrToast(content.uri)
                    }
                },
                onClose = { screen = Screen.Home },
            )
        }
    }
}
