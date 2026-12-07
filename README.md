# Практика 4: Архітектура застосунку

## Корисна інформація

- [Загальна структура Compose Multiplatform проєкту](./docs/kmp.md)
- [Compose Hot Reload і MCP для агентів](./docs/hot-reload.md)
- [Context7: актуальна документація для агентів](./docs/context7.md)
- [Створення проєкту в IntelliJ Idea / Android Studio](./docs/new.md)
- [Огляд проєкту в Android Studio](./docs/studio.md)
  - [Підключення мобільного пристрою (для Android Studio)](./docs/device.md)
  - [Створення і запуск емулятора (для Android Studio)](./docs/emulator.md)
- [Огляд проєкту в IntelliJ Idea](./docs/idea.md)
- [Фіксація змін та оновлення репозиторія GitHub](./docs/commit.md)
- [ViewModel у Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-viewmodel.html)
- [Koin: запуск у Compose](https://insert-koin.io/docs/reference/koin-compose/compose/)
- [Koin: ViewModel у Compose](https://insert-koin.io/docs/reference/koin-compose/compose-viewmodel/)

## Завдання

У попередній практиці ви зібрали інтерфейс калькулятора зарплатні: форму, екран результату і навігацію між ними.
У цій практиці той інтерфейс переноситься в цей шаблон і підключається до шарів даних і стану.

Розрахунок зарплатні і визначення рангу більше не живуть у composable-функціях.
Їх виконують `ViewModel` і `SalaryRepository`. Екрани лише показують стан і передають дії користувача.

### 1. Перенести інтерфейс з попередньої практики

Скопіюйте свій код у файли цього шаблону:

| Що переносите | Куди |
| --- | --- |
| Тіло `EditScreen` | `commonMain/kotlin/ua/kpi/its/arch/edit/EditScreen.kt` |
| Тіло `ResultScreen` | `commonMain/kotlin/ua/kpi/its/arch/result/ResultScreen.kt` |
| Гілки `entry<EditRoute>` і `entry<ResultRoute>` | `commonMain/kotlin/ua/kpi/its/arch/main/MainScreen.kt` |
| Кольори, форми і типографіку всередині `MaterialTheme` | `commonMain/kotlin/ua/kpi/its/arch/App.kt` |
| Рядки і картинку | `commonMain/composeResources` |

Залиште з шаблону те, що вже підключене:

- `KoinApplication` в `App.kt`. Тема вставляється всередину нього, а не замість нього.
- Параметри `viewModel` в `EditScreen` і `ResultScreen`. Сигнатури, які викликають тести, теж лишаються: `onClick: (Double) -> Unit` у форми і `value: Double` разом з `onClick: () -> Unit` у результаті.
- `entryDecorators` у `MainScreen`. Вони привʼязують ViewModel до запису в стеку навігації.
- Маршрути `EditRoute` і `ResultRoute`. На екран результату як і раніше передається вже пораховане число.

Поведінка після переносу та сама, що в попередній практиці.

#### Екран форми

- Три поля лише для цифр: базова зарплатня, досвід, коефіцієнт ефективності.
- Перемикачі `Developer` і `Designer`. Для розробника поле коефіцієнта приховане, для дизайнера зʼявляється з анімацією (`AnimatedVisibility`).
- Кнопка «отримати зарплатню» неактивна, доки обовʼязкові поля порожні або коефіцієнт дизайнера поза проміжком від `0` до `1` включно. Порожні поля підсвічуються через `isError`.
- Після натискання пораховане число передається на наступний екран через `onClick`.

Правила розрахунку лежать у сховищі репозиторію, а не в екрані:

- досвід більше `2` років: `baseSalary + 200`;
- досвід більше `5` років: `baseSalary * 1.2 + 500` (цей поріг важливіший за попередній);
- інакше лишається база;
- для дизайнера результат додатково множиться на коефіцієнт ефективності. Для розробника коефіцієнт не застосовується.

#### Екран результату

- Текст рангу, картинка і кнопка «повернутись».
- `0.0 <= зарплатня <= 1000.0` → Junior
- `1000.0 < зарплатня <= 2000.0` → Middle
- `2000.0 < зарплатня <= 3000.0` → Senior
- `зарплатня > 3000.0` → Oligarch
- Натискання на картинку з анімацією (`AnimatedContent` або `Crossfade`) перемикає ранг і число. Повторне натискання повертає ранг.
- Кнопка повертає на форму. Введені на формі дані після повернення зберігаються.

Приклади екранів: ![](./images/edit1.png) ![](./images/edit2.png) ![](./images/edit3.png) ![](./images/result1.png) ![](./images/result2.png)

> [!IMPORTANT]
> Тести шукають англійські рядки `Developer` і `Designer`.

### 2. Реалізувати методи репозиторію

Сховище вже заповнене в `commonMain/kotlin/ua/kpi/its/arch/data/SalaryRepository.kt`.

`InMemorySalaryRepository` тримає в памʼяті два списки:

- `experienceBonuses` — пороги досвіду, множник і фіксована надбавка;
- `rankBands` — назва рангу і межі зарплатні.

Потрібно реалізувати методи інтерфейсу `SalaryRepository`:

- `calculateSalary` читає `experienceBonuses` і повертає зарплатню;
- `rankFor` читає `rankBands` і повертає назву рангу.

Списки не переписуйте: тести звіряють результат із тими самими порогами. Клас репозиторію лишається джерелом даних. Іншого джерела (мережа, база) в цій практиці немає.

### 3. Реалізувати ViewModel і підключити їх до екранів

Порожні класи вже є:

- `edit/EditViewModel.kt` — форма: введені рядки, вибрана роль, валідація, виклик `repository.calculateSalary`. Кнопка екрана викликає `onClick` із числом, яке повернув цей розрахунок.
- `result/ResultViewModel.kt` — уже отримує пораховану `salary` з маршруту. Ранг беріть з `repository.rankFor`. Тут же зберігайте, що зараз показано: ранг чи число.

Стан віддавайте як `StateFlow`. У Kotlin 2.4 для цього є явне backing field. У composable збирайте потік через `collectAsStateWithLifecycle()` з `androidx.lifecycle.compose`.

```kotlin
val uiState: StateFlow<EditUiState>
    field = MutableStateFlow(EditUiState())
```

```kotlin
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```

`EditUiState` і вміст стану визначте самі. ViewModel не переходить між екранами: навігація лишається в `MainScreen`, як у попередній практиці.

Екрани отримують ViewModel з Koin параметрами за замовчуванням. Їх прибирати не потрібно:

```kotlin
viewModel: EditViewModel = koinViewModel()
```

```kotlin
viewModel: ResultViewModel = koinViewModel { parametersOf(value) }
```

### 4. Модуль Koin

Запуск уже зроблений. `App` обгортає інтерфейс у `KoinApplication`, а модуль лежить у `commonMain/kotlin/ua/kpi/its/arch/di/AppModule.kt`.

У модулі зареєстровані:

- `SalaryRepository` як `InMemorySalaryRepository` в одному екземплярі;
- `EditViewModel`;
- `ResultViewModel`, якій у конструктор передається `Double` із `parametersOf`.

> [!NOTE]
> Якщо додасте залежність у конструктор, оновіть відповідний рядок модуля.

### Умови

- Розрахунок і ранг виконуються через репозиторій, а екран читає їх зі стану ViewModel.
- Анімації появи коефіцієнта і зміни рангу на число лишаються.
- Статичні рядки винесені в `commonMain/composeResources`, інтерфейс є англійською і українською.
- Власна схема кольорів з [Material Theme Builder](https://material-foundation.github.io/material-theme-builder/) підключена в `MaterialTheme` в `App.kt`. Окремі світла і темна схеми не обовʼязкові.
- Макет близький до прикладів, не обовʼязково піксель у піксель.
- Тестові теги на елементах обовʼязкові. Константи вже є в `Tags.kt`.

#### Запис відео

Разом із кодом надайте відео роботи додатка: обидва екрани, переходи, кольорову схему і логіку розрахунку.
Завантажте запис на Youtube і додайте посилання у [VIDEO.md](./VIDEO.md).

### Тестові теги

#### Форма

- `BaseSalaryInput` — базова зарплатня.
- `ExperienceInput` — досвід роботи.
- `EfficiencyInput` — коефіцієнт ефективності.
- `GetSalaryButton` — розрахувати зарплатню.

#### Результат

- `ResultText` — результат розрахунку.
- `ResultImage` — картинка.
- `ReturnButton` — повернутись назад.

> [!TIP]
> Беручи тег з enum, використовуйте `EditScreenTestTag.BaseSalaryInput.tag`, а не рядок вручну.

### Додатково

- `koinViewModel()` шукає ViewModel у поточному `ViewModelStoreOwner`. У `MainScreen` кожен запис стека отримує власне сховище через `rememberViewModelStoreNavEntryDecorator()`, тому форма не втрачає стан, коли користувач повертається з результату.
- `collectAsStateWithLifecycle()` імпортується з `androidx.lifecycle.compose`. У вікні Desktop і в Activity `LifecycleOwner` вже є.
- Превʼю не запускає `App`, тому Koin для нього створює `KoinApplicationPreview`. У запущеному застосунку той самий модуль піднімає `KoinApplication` в `App`.
- Приклад роботи інтерфейсу з попередньої практики:

<a href="https://www.youtube.com/watch?feature=player_embedded&v=d_aQg_PdSCY" target="_blank">
 <img src="https://img.youtube.com/vi/d_aQg_PdSCY/mqdefault.jpg" alt="Watch the video" width="384" height="216" border="10" />
</a>
