# Compose Hot Reload

Compose Hot Reload застосовує зміни UI до вже запущеного Desktop-застосунку. На відміну від `@Preview`, оновлюється саме
вікно програми, а не окремий макет у редакторі.

![](/images/hr_banner.png)

У цій практиці Compose Multiplatform 1.12 уже містить Hot Reload для модуля `desktopApp`. Окремий плагін додавати не
потрібно. Потрібна JVM-ціль (вона є в `desktopApp`) і JetBrains Runtime. Завантаження JBR у проєкті вже увімкнене через
плагін `foojay-resolver` у `settings.gradle.kts`.

Hot Reload працює для спільного коду в `composeApp`, якщо застосунок запущено з `desktopApp`. На емуляторі Android
миттєве оновлення таким способом недоступне: для швидкої перевірки екранів запускайте Desktop.

Офіційний опис: [Compose Hot Reload](https://github.com/JetBrains/compose-hot-reload/blob/master/README.md)
і [документація Kotlin](https://kotlinlang.org/docs/multiplatform/compose-hot-reload.html).

## Запуск з IDE

Потрібен [плагін Kotlin Multiplatform](https://plugins.jetbrains.com/plugin/14936-kotlin-multiplatform) (IntelliJ IDEA
2025.2.2+ або Android Studio Otter 2025.2.1+).

1. Відкрийте `desktopApp/src/main/kotlin/ua/kpi/its/compose/main.kt`.
2. Біля функції `main()` натисніть значок запуску в полі редактора й виберіть **Run 'desktopApp' with Compose Hot
   Reload**.

![](/images/hr_run.png)

3. Змініть composable-функцію в `composeApp` і збережіть файл. Інтерфейс у вікні оновиться.
4. Якщо оновлення не відбулося само, натисніть **Reload UI** на панелі Hot Reload.

![](/images/hr_toolbar.png)

Режим перемикається в **Settings | Tools | Compose Hot Reload**:

- **Auto** — перезбірка після збереження файлів.
- **Explicit** — оновлення лише після **Reload UI** або заданого скорочення.

Після змін у Gradle-файлах натисніть синхронізацію проєкту.

![](/images/gradle_sync.png)

## Запуск з командного рядка

`desktopApp` — звичайний Kotlin/JVM модуль, тому задача називається `hotRun`:

```shell
./gradlew :desktopApp:hotRun --auto
```

`--auto` (або `--autoReload`) вмикає оновлення після змін на диску. Без цього прапорця перезавантаження потрібно
викликати окремо:

```shell
./gradlew :desktopApp:reload
```

## MCP-сервер для AI-агентів

Починаючи з Compose Hot Reload 1.2, до запущеного застосунку можна підключити [MCP](https://modelcontextprotocol.io/)
-сервер. Агент сам перезбирає UI, робить знімок вікна, читає семантичне дерево і логи. Вам не потрібно після кожної
правки описувати, що з’явилося на екрані.

Сервер запускає сам агент. Окремо тримати термінал із Gradle-задачею не потрібно: сервер дочекається старту застосунку і
підключиться знову після перезапуску.

Спочатку запустіть Desktop через **Run with Compose Hot Reload** або `./gradlew :desktopApp:hotRun --auto`. Після цього
агент зможе викликати інструменти.

### Підключення в Cursor

У корені репозиторія створіть `.cursor/mcp.json`:

```json
{
  "mcpServers": {
    "compose-hot-reload": {
      "command": "./gradlew",
      "args": [
        "--no-daemon",
        "--quiet",
        "--console=plain",
        ":desktopApp:hotMcpServer"
      ]
    }
  }
}
```

Після збереження відкрийте **Cursor Settings → Tools & MCP** і переконайтеся, що сервер `compose-hot-reload` увімкнений.
Якщо статус помилки, перезапустіть Cursor з кореня цього репозиторія: `./gradlew` має виконуватися звідти.

Для інших агентів JetBrains наводить той самий блок у файлі `.mcp.json`. Коротка назва задачі `hotMcpServer` теж
підходить, якщо в проєкті одна JVM-ціль. Тут явний шлях `:desktopApp:hotMcpServer` вказує саме на Desktop-застосунок.

### Що може агент

| Інструмент                       | Навіщо                                                                  |
|----------------------------------|-------------------------------------------------------------------------|
| `status`                         | Чи підключений застосунок, чи йде перезавантаження, яка остання помилка |
| `reload`                         | Перекомпілювати зміни й застосувати їх до запущеного вікна              |
| `await_reload`                   | Дочекатися автоматичного оновлення, якщо застосунок запущено з `--auto` |
| `take_screenshot`                | Знімок поточного вікна                                                  |
| `get_semantic_tree`              | Структура UI: ролі, підписи, стани й межі елементів                     |
| `get_logs` / `get_ui_error`      | Останні логи й виняток під час малювання composable                     |
| `click`, `type_text`, `scroll`   | Імітація дій користувача                                                |
| `list_windows` / `resize_window` | Список вікон і зміна розміру                                            |
| `restart` / `reset_ui`           | Перезапуск процесу або скидання `remember`-стану                        |

Повний список параметрів є
в [README Compose Hot Reload](https://github.com/JetBrains/compose-hot-reload/blob/master/README.md#mcp-server-for-ai-agents).

Приклад запиту агенту:

> Запусти перезавантаження UI, зроби знімок вікна Desktop-застосунку і перевір, що на екрані профілю є ім’я, локація і
> три показники.
