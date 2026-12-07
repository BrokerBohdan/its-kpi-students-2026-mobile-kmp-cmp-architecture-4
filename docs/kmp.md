# Загальна структура Compose Multiplatform проєкту

Інтерфейс спільний для Android і Desktop, а точки входу розведені по окремих Gradle-модулях.
Спільний код сам не запускається: його підключають модулі застосунків.

Конкретні пакети й файли всередині модулів залежать від завдання. Нижче описано лише сталу схему проєкту.

## Модулі

1. `composeApp` — спільна бібліотека. Тут UI на Compose, ресурси й тести. Це Kotlin Multiplatform модуль з цілями Android і JVM. Він не є застосунком і не містить `MainActivity` чи `main()`.
2. `androidApp` — Android-застосунок. Точка входу — `MainActivity`: вона викликає спільний composable і більше нічого не описує.
3. `desktopApp` — Desktop-застосунок на JVM. Точка входу — `main()`: вона відкриває вікно і викликає той самий спільний composable.

Версії плагінів і бібліотек зібрані в `gradle/libs.versions.toml`. Кореневий `build.gradle.kts` лише оголошує плагіни з `apply false`, щоб кожен модуль підключав лише потрібні.

## Структура директорій

```
rootProject/
├── build.gradle.kts              // плагіни для всіх модулів
├── settings.gradle.kts           // список модулів
├── gradle/libs.versions.toml     // версії залежностей
├── composeApp/                   // спільний UI і логіка
│   ├── build.gradle.kts
│   └── src/
│       ├── commonMain/
│       │   ├── kotlin/           // спільний код, пакети завдання
│       │   └── composeResources/ // рядки, зображення
│       └── commonTest/
│           └── kotlin/           // спільні тести
├── androidApp/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── kotlin/               // MainActivity
│       └── res/                  // іконка застосунку
└── desktopApp/
    ├── build.gradle.kts
    └── src/main/kotlin/          // main()
```

`commonMain` компілюється і для Android, і для Desktop. Код з `androidApp` на Desktop недоступний, і навпаки. Екрани, тему й ресурси додають у `composeApp`; модулі застосунків лишаються точками запуску.

## Gradle

`composeApp/build.gradle.kts` підключає Kotlin Multiplatform, Compose Multiplatform і Android-бібліотеку (не Android-застосунок):

```kotlin
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}
```

`androidApp` і `desktopApp` залежать від спільного модуля:

```kotlin
dependencies {
    implementation(projects.composeApp)
}
```

У `desktopApp` клас запуску заданий у блоці desktop-застосунку. Ім’я класу збігається з пакетом функції `main()` і суфіксом `Kt`:

```kotlin
compose.desktop {
    application {
        mainClass = "<package>.MainKt"
    }
}
```

## Запуск і тести

- Android: конфігурація `androidApp` в Android Studio.
- Desktop: `./gradlew :desktopApp:run` або конфігурація запуску модуля `desktopApp`.
- Спільні тести на JVM: `./gradlew :composeApp:jvmTest`.

Зміни спільного UI можна бачити без перезапуску Desktop-застосунку через [Compose Hot Reload](./hot-reload.md).
