# Политика конфиденциальности VDS QR Scanner (GitHub Pages)

Папка `docs` — сайт политики на 6 языках. GitHub Pages публикует его из этой папки.

| Файл | Язык |
|---|---|
| `en.html` | English (открывается по умолчанию) |
| `de.html` | Deutsch |
| `fr.html` | Français |
| `ru.html` | Русский |
| `es.html` | Español |
| `pt.html` | Português |
| `index.html` | перенаправляет на `en.html` |
| `style.css`, `icon.png` | оформление и иконка |
| `.nojekyll` | публиковать файлы как есть, без обработки Jekyll |

## Адрес

- Репозиторий: `https://github.com/vds-qr-scanner/vds-qr-scanner.github.io` (должен быть **публичным**).
- Политика: `https://vds-qr-scanner.github.io/` (английская версия),
  `https://vds-qr-scanner.github.io/ru.html` — русская, и так далее для `de`, `fr`, `es`, `pt`.
- Приложение открывает страницу на текущем языке (кнопка «≡» на главном экране);
  адрес задан в `app/src/main/java/com/vdsQRscanner/qr/util/AppLanguage.kt`.
- Этот же адрес указывается в Google Play Console:
  **Policy and programs → App content → Privacy policy**.

## Настройка GitHub Pages (один раз)

**Settings → Pages → Build and deployment**: *Source* — **Deploy from a branch**,
*Branch* — **main**, папка **/docs** → **Save**. Через 1–2 минуты страницы откроются.

## Изменение политики

Отредактируйте файлы в `docs`, сделайте коммит и отправьте его в `main` — сайт обновится сам.
Если меняется смысл политики, обновите дату вступления в силу на всех 6 страницах.
