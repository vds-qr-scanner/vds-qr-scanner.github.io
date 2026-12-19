package com.vdsQRscanner.qr.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vdsQRscanner.qr.R
import com.vdsQRscanner.qr.util.AppLanguage

/** Высота верхней панели (нужна главному экрану, чтобы поставить кнопку на 1/3 высоты экрана). */
val HomeTopBarHeight = 56.dp

/**
 * Верхняя панель главного экрана:
 * слева — переключатель День/Ночь, справа — «≡» (политика), «☐/☑» (сразу открывать ссылки) и выбор языка.
 */
@Composable
fun HomeTopBar(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    autoOpenLinks: Boolean,
    onAutoOpenLinksChange: (Boolean) -> Unit,
    language: AppLanguage,
    onLanguageSelected: (AppLanguage) -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(HomeTopBarHeight)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemeSwitch(darkTheme = darkTheme, onDarkThemeChange = onDarkThemeChange)

        Spacer(Modifier.weight(1f))

        IconButton(onClick = onPrivacyPolicyClick) {
            Icon(
                painter = painterResource(R.drawable.ic_menu),
                contentDescription = stringResource(R.string.privacy_policy),
            )
        }
        IconToggleButton(checked = autoOpenLinks, onCheckedChange = onAutoOpenLinksChange) {
            Icon(
                painter = painterResource(
                    if (autoOpenLinks) R.drawable.ic_check_box else R.drawable.ic_check_box_outline_blank
                ),
                contentDescription = stringResource(R.string.auto_open_description),
            )
        }
        LanguageMenu(current = language, onSelected = onLanguageSelected)
    }
}

/** «Солнце — переключатель — Полумесяц». Нажатие в любом месте ряда переключает тему. */
@Composable
private fun ThemeSwitch(darkTheme: Boolean, onDarkThemeChange: (Boolean) -> Unit) {
    val description = stringResource(R.string.dark_theme)
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .semantics { contentDescription = description }
            .toggleable(value = darkTheme, role = Role.Switch, onValueChange = onDarkThemeChange)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_light_mode),
            contentDescription = null,
            tint = if (darkTheme) inactive else active,
        )
        // onCheckedChange = null: нажатие обрабатывает весь ряд (так удобнее и для TalkBack).
        Switch(
            checked = darkTheme,
            onCheckedChange = null,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Icon(
            painter = painterResource(R.drawable.ic_dark_mode),
            contentDescription = null,
            tint = if (darkTheme) active else inactive,
        )
    }
}

/** Кнопка «EN ▾» и выпадающий список языков. */
@Composable
private fun LanguageMenu(current: AppLanguage, onSelected: (AppLanguage) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val description = stringResource(R.string.language_menu_description)
    Box {
        TextButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.semantics { contentDescription = "$description: ${current.endonym}" },
        ) {
            Text(text = current.code, fontWeight = FontWeight.SemiBold)
            Icon(painter = painterResource(R.drawable.ic_arrow_drop_down), contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AppLanguage.entries.forEach { language ->
                DropdownMenuItem(
                    text = { Text(language.endonym) },
                    // Код языка — только для глаз; TalkBack читает название языка.
                    leadingIcon = {
                        Text(
                            text = language.code,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clearAndSetSemantics { },
                        )
                    },
                    trailingIcon = if (language == current) {
                        { Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null) }
                    } else {
                        null
                    },
                    onClick = {
                        expanded = false
                        if (language != current) onSelected(language)
                    },
                )
            }
        }
    }
}
