# Политика конфиденциальности VDS QR Scanner — публикация на GitHub Pages

В этой папке — готовый сайт политики на 6 языках:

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

## Перед публикацией

1. Во всех шести `*.html` замените `CONTACT_EMAIL` на адрес для вопросов о политике (встречается 2 раза в каждом файле).
2. В приложении, в файле `app/src/main/java/com/vdsQRscanner/qr/util/AppLanguage.kt`, замените
   `YOUR_GITHUB_LOGIN` на ваш логин GitHub.

## Публикация

1. Войдите на <https://github.com> и создайте **публичный** репозиторий с именем `vds-qr-scanner`
   (кнопка **New repository**).
2. На странице репозитория нажмите **Add file → Upload files** и перетащите **содержимое** этой папки
   (файлы, а не саму папку `privacy-policy`). Нажмите **Commit changes**.
3. Откройте **Settings → Pages**. В разделе **Build and deployment** выберите
   *Source*: **Deploy from a branch**, *Branch*: **main**, папка **/ (root)**, затем **Save**.
4. Через 1–2 минуты сайт будет доступен по адресу:
   `https://<ваш-логин>.github.io/vds-qr-scanner/`
   - английская версия: `…/vds-qr-scanner/en.html`
   - русская версия: `…/vds-qr-scanner/ru.html` (и так далее для `de`, `fr`, `es`, `pt`).
5. Этот же адрес (`https://<ваш-логин>.github.io/vds-qr-scanner/`) укажите в Google Play Console:
   **Policy and programs → App content → Privacy policy**.

Приложение открывает страницу на текущем языке интерфейса: кнопка «≡» на главном экране.
