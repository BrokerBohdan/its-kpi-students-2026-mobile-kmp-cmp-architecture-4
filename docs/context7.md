# Context7 MCP: актуальна документація для агента

Моделі часто пам’ятають старі приклади Compose і Kotlin. [Context7](https://github.com/upstash/context7) під час
відповіді читає поточну документацію бібліотек і підставляє її в контекст агента.

Для цієї практики це корисно для Compose Multiplatform, Material 3 і Gradle: версії в `gradle/libs.versions.toml` новіші
за те, що модель могла бачити під час навчання.

Офіційна інструкція для Cursor: [Context7 + Cursor](https://context7.com/docs/clients/cursor).

> ![NOTE]
> Приклади використовують API ключ для підʼєднання MCP.
> Без ключа діє нижча безкоштовна квота. Для нашого використання можна використовувати Context7 без
> авторизації, оскільки запитів повинно бути небагато.

## Встановлення в Cursor

Потрібен Node.js 18 або новіший. У терміналі:

```bash
npx ctx7 setup --cursor
```

Команда відкриє вхід через OAuth, створить API-ключ і додасть сервер Context7 у `~/.cursor/mcp.json`. Можна вибрати
режим MCP (інструменти всередині агента) або CLI.

Щоб налаштувати лише цей репозиторій, а не всі проєкти на комп’ютері:

```bash
npx ctx7 setup --cursor --project
```

Тоді конфігурація ляже в `.cursor/mcp.json` цього проєкту. Файл з ключем не комітьте.

### Вручну

Ключ створюється в кабінеті [context7.com](https://context7.com). У `~/.cursor/mcp.json` або в `.cursor/mcp.json`
репозиторія:

```json
{
  "mcpServers": {
    "context7": {
      "url": "https://mcp.context7.com/mcp",
      "headers": {
        "Authorization": "Bearer YOUR_API_KEY"
      }
    }
  }
}
```

Замініть `YOUR_API_KEY` на свій ключ. Той самий URL підходить і іншим MCP-клієнтам; заголовок авторизації називається
`Authorization` зі значенням `Bearer <ключ>`.

Після збереження відкрийте **Cursor Settings → Tools & MCP** і увімкніть сервер `context7`.

## Правило для агента

`ctx7 setup` ставить skill, який сам звертається до Context7 на питання про бібліотеки. Якщо skill не спрацьовує,
додайте правило: **Cursor Settings → Rules and Commands → Add Rule**.

Текст правила (англійською, так його надійніше читає агент):

```text
Always use Context7 MCP when I ask about library documentation,
API references, or need code examples from external packages.
```

## Як користуватися

У запиті достатньо фрази `use context7`:

```text
use context7: як у Compose Multiplatform задати лінійний градієнт для Text
```

```text
use context7: приклади Modifier.padding і Arrangement у Foundation для поточної версії Compose
```

Агент спочатку викликає `resolve-library-id` (знаходить ідентифікатор бібліотеки на кшталт
`/jetbrains/compose-multiplatform`), потім `query-docs` (забирає фрагмент документації під ваше питання). Якщо
ідентифікатор уже відомий, його можна назвати прямо в запиті й пропустити пошук.

> ![NOTE]
> Якщо агент пише про вичерпаний ліміт, перевірте, що в конфігурації стоїть ваш
ключ і сервер увімкнений, після чого почніть новий чат.