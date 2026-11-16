# AuctionHouse: специфікація застосунку

Документ описує застосунок таким, яким він є в коді зараз: стан `main` після коміту `1a96c1f` плюс незакомічена зміна кольору `Noir.Mat`. Якщо він розходиться з README, CLAUDE.md або `docs/PROJECT_GUIDE.md`, правильний саме цей документ (перелік розбіжностей у [розділі 16](#16-розбіжності-в-документації)).

**Що перевірено:** `:shared:jvmTest` і `:desktopApp:compileKotlin` проходять на Linux (JDK 21). Android та iOS у межах цієї перевірки не збирались, застосунок не запускався. Висновки про поведінку в [розділі 15](#15-відомі-проблеми) зроблені з читання коду.

## Зміст

1. [Що це за застосунок](#1-що-це-за-застосунок)
2. [Стек](#2-стек)
3. [Структура проєкту](#3-структура-проєкту)
4. [Архітектура](#4-архітектура)
5. [Запуск застосунку](#5-запуск-застосунку)
6. [Ін'єкція залежностей](#6-інєкція-залежностей)
7. [Навігація](#7-навігація)
8. [MVI: спільний шаблон](#8-mvi-спільний-шаблон)
9. [Онбординг](#9-онбординг)
10. [Авторизація](#10-авторизація)
11. [Головний екран](#11-головний-екран)
12. [Локалізація](#12-локалізація)
13. [Тема, декор, адаптивність, логування, збереження даних](#13-тема-декор-адаптивність-логування-збереження-даних)
14. [Важливі моменти](#14-важливі-моменти)
15. [Відомі проблеми](#15-відомі-проблеми)
16. [Розбіжності в документації](#16-розбіжності-в-документації)
17. [Відповідність лабораторній №5](#17-відповідність-лабораторній-5)
18. [Збірка і тести](#18-збірка-і-тести)
19. [Як додати новий екран](#19-як-додати-новий-екран)

---

## 1. Що це за застосунок

AuctionHouse це аукціон колекційних предметів (монети, марки, живопис, антикваріат) для Android, iOS і Desktop. Це навчальний проєкт: зараз виконано лабораторну №5. Весь UI спільний, написаний на Compose Multiplatform.

| Функція | Стан |
|---|---|
| Онбординг із 4 слайдів, показується один раз | Працює, результат зберігається |
| Вибір стартового екрана | Працює |
| Вхід, реєстрація, відновлення пароля, вхід як гість | Лише UI і валідація, бекенду немає |
| Головна | Статичний вміст, зашитий у коді |
| Каталог | Заглушка «Незабаром» |
| Кабінет | Лише перемикач мови |
| Перемикання мови uk/en | Працює, вибір зберігається |
| Лоти, ставки, сесія користувача, вихід з акаунта | Немає |

Застосунок не має мережевого шару. Постійно зберігаються лише два значення: мова та прапорець проходження онбордингу.

---

## 2. Стек

Версії задані в `gradle/libs.versions.toml`.

| Інструмент | Версія | Роль |
|---|---|---|
| Kotlin Multiplatform | 2.4.20 | Спільний код для трьох платформ |
| Compose Multiplatform | 1.12.1 | Спільний UI |
| Material 3 | 1.12.0-alpha03 | Тема. Більшість компонентів власні |
| Navigation 3 | 1.2.0 | Навігація між кореневими екранами |
| AndroidX Lifecycle | 2.11.0 | `ViewModel`, `collectAsStateWithLifecycle`, ViewModel на рівні запису навігації |
| Koin | 4.2.1 | Ін'єкція залежностей |
| kotlinx.serialization | 1.12.0 | Серіалізація маршрутів |
| multiplatform-settings (no-arg) | 1.3.0 | Key-value сховище |
| Kermit | 2.0.4 | Логування |
| kotlinx-coroutines-swing | 1.11.0 | `Dispatchers.Main` на Desktop |
| AGP | 9.1.1 | Збірка Android. compileSdk і targetSdk 37, minSdk 24 |

---

## 3. Структура проєкту

```
auction-house/
├─ shared/       весь код застосунку (KMP-бібліотека)
├─ androidApp/   AppApplication (initKoin) + MainActivity (App)
├─ desktopApp/   main.kt: initKoin + Window { App() }
├─ iosApp/       Xcode-проєкт, ContentView викликає MainViewController()
├─ docs/         документація
└─ exercise-5-auth-ui.pdf   текст лабораторної
```

`iosApp` не є модулем Gradle: `settings.gradle.kts` підключає тільки `androidApp`, `desktopApp` і `shared`.

Вміст `shared/src/commonMain/kotlin/com/bilatchuk/auctionhouse/`:

```
App.kt                     кореневий composable: мова, NavDisplay
Localization.kt            expect fun applyAppLanguage
navigation/Route.kt        маршрути + конфігурація серіалізації
di/AppModule.kt            модуль Koin
di/KoinInit.kt             initKoin()
data/AppSettings.kt        обгортка над Settings
data/AppOnboardingRepository.kt   реалізація репозиторію
domain/onboarding/         інтерфейс репозиторію, два use case
domain/auth/AuthValidator.kt      правила валідації
ui/onboarding/             Action, Event, State, ViewModel, Screen
ui/auth/                   Action, Event, State, ViewModel, Screen, Fields
ui/main/                   MainState, MainViewModel, MainScreen, HomeContent, AccountContent
ui/components/             Components, Decor, ObserveEvents
ui/theme/                  Color, Theme, Type
```

Платформний код мінімальний: `actual fun applyAppLanguage` для кожної платформи і `MainViewController` для iOS.

Ресурси в `shared/src/commonMain/composeResources/`:

| Папка | Вміст |
|---|---|
| `values/strings.xml` | Англійська, 77 рядків |
| `values-uk/strings.xml` | Українська, 77 рядків (ключі збігаються, невикористаних немає) |
| `font/` | `inter.ttf`, `playfair_display.ttf` |
| `drawable/` | `photo_hall`, `photo_painting`, `photo_stamps`, `photo_talar` |

---

## 4. Архітектура

Застосунок має три шари. Залежності спрямовані до `domain`: `data` реалізує його інтерфейс, а `ui` викликає його use case.

```mermaid
flowchart LR
    subgraph ui
        Screen --> VM[ViewModel]
    end
    subgraph domain
        UC[Use case] --> Repo[[OnboardingRepository]]
        Val[AuthValidator]
    end
    subgraph data
        Impl[AppOnboardingRepository] --> Set[AppSettings]
        Set --> MS[(multiplatform-settings)]
    end
    VM --> UC
    VM --> Val
    Impl -. реалізує .-> Repo
```

Повний ланцюжок використано лише для онбордингу:

```
OnboardingViewModel → CompleteOnboardingUseCase → OnboardingRepository
    → AppOnboardingRepository → AppSettings → Settings
MainViewModel → IsOnboardingCompletedUseCase → той самий репозиторій
```

Три місця, де шаблон навмисно спрощено:

- `App.kt` бере `AppSettings` напряму і керує мовою сам, без ViewModel і use case.
- `AuthViewModel` викликає `AuthValidator` напряму. Це чисті функції без стану, тому репозиторій їм не потрібен.
- `MainScreen` тримає вибраний розділ у локальному `remember`, бо це стан лише цього екрана.

---

## 5. Запуск застосунку

```mermaid
sequenceDiagram
    participant P as Точка входу
    participant K as Koin
    participant A as App()
    participant VM as MainViewModel
    participant S as AppSettings
    P->>K: initKoin()
    P->>A: App()
    A->>VM: koinViewModel()
    VM->>S: onboardingCompleted?
    S-->>VM: true / false
    VM-->>A: startRoute = Auth / Onboarding
    A->>S: language?
    A->>A: applyAppLanguage(saved)
    A->>A: rememberNavBackStack(startRoute)
    A->>A: key(language) { AuctionTheme { NavDisplay } }
```

Правило вибору стартового екрана (`MainViewModel`):

```kotlin
MainState(startRoute = if (isOnboardingCompleted()) Route.Auth else Route.Onboarding)
```

`Route.Main` ніколи не є стартовим, бо сесія не зберігається. Користувач, який пройшов онбординг, при кожному холодному запуску бачить авторизацію.

Значення читається синхронно при створенні ViewModel, тому екрана завантаження немає. Після завершення онбордингу `startRoute` не оновлюється, але це не має значення: його використовують лише для створення стека.

Точка входу на кожній платформі:

| Платформа | Де викликається `initKoin()` | Де викликається `App()` |
|---|---|---|
| Android | `AppApplication.onCreate` | `MainActivity.setContent` |
| Desktop | На початку блоку `application { }` | У `Window` |
| iOS | `configure` у `ComposeUIViewController` | Вміст `ComposeUIViewController` |

---

## 6. Ін'єкція залежностей

Усі залежності описані в `di/AppModule.kt`.

| Оголошення | Область життя | Чому |
|---|---|---|
| `single { AppSettings() }` | Один на застосунок | Обгортка над сховищем |
| `singleOf(::AppOnboardingRepository) { bind<OnboardingRepository>() }` | Один на застосунок | Отримується через інтерфейс із `domain` |
| `factoryOf(::CompleteOnboardingUseCase)`, `factoryOf(::IsOnboardingCompletedUseCase)` | Новий на кожен запит | Стану не мають |
| `viewModelOf(::MainViewModel)`, `::OnboardingViewModel`, `::AuthViewModel` | ViewModel | Отримуються через `koinViewModel()` |

`AppSettings` оголошено через `single { AppSettings() }`, а не `singleOf(::AppSettings)`. Варіант із посиланням на конструктор змусив би Koin шукати `Settings` у графі, а такого визначення немає. Значення за замовчуванням `Settings()` спрацьовує лише при прямому виклику.

`MainViewModel` живе довго: він створюється в `App()`, поза `NavDisplay`, тобто на рівні кореневого власника. `OnboardingViewModel` і `AuthViewModel` створюються всередині `entry<...>`, тому належать запису навігації й очищуються, коли запис зникає зі стека. Це забезпечує `rememberViewModelStoreNavEntryDecorator()`.

---

## 7. Навігація

У застосунку два рівні навігації.

**Перший рівень, Navigation 3.** Три кореневі екрани.

```mermaid
stateDiagram-v2
    [*] --> Onboarding: онбординг не пройдено
    [*] --> Auth: онбординг пройдено
    Onboarding --> Auth: OnSkip або OnNext на останньому слайді
    Auth --> Main: валідна форма або гість
```

Маршрути описані в `navigation/Route.kt` як `sealed interface Route : NavKey`. `NavDisplay` у `App.kt` зіставляє їх з екранами через `entryProvider`.

Переходи виконує функція `replaceWith`:

```kotlin
private fun NavBackStack<NavKey>.replaceWith(route: Route) {
    add(route)
    removeAll { it != route }
}
```

Спершу новий маршрут додається, і лише потім видаляється решта, бо стек не можна лишати порожнім навіть на мить. У результаті в стеку завжди один запис: кнопка «Назад» на Android не повертає на попередній екран, а закриває застосунок.

**Другий рівень, розділи всередині `MainScreen`.** `enum Section { Home, Catalog, Account }` і `var section by remember { ... }`. Navigation 3 тут не використовується, розділи перемикаються звичайним `when (section)`.

Екрани не знають про навігацію. Вони отримують колбек (`onNavigateToAuth`, `onNavigateToMain`), а стеком керує лише `App.kt`.

---

## 8. MVI: спільний шаблон

Онбординг і авторизація побудовані однаково.

```mermaid
flowchart LR
    UI[Composable] -- Action --> VM[ViewModel.onAction]
    VM -- StateFlow зі станом --> UI
    VM -- Channel з подіями --> OE[ObserveEvents]
    OE -- колбек --> Nav[App: replaceWith]
```

| Складова | Тип | Призначення |
|---|---|---|
| `State` | `@Immutable data class` | Усе, що показує екран |
| `Action` | `sealed class` | Усе, що робить користувач |
| `Event` | `sealed class` | Одноразові дії, зараз лише навігація |
| `ViewModel` | `@Stable` | Єдина точка входу `onAction`, стан у `MutableStateFlow` |

Екран розділено на дві функції. `XxxScreen` отримує ViewModel, підписується на стан і події. `XxxContent` отримує лише `state` і `onAction`, тому від Koin не залежить.

```kotlin
val state by viewModel.state.collectAsStateWithLifecycle()
ObserveEvents(viewModel.events) { event -> ... }
OnboardingContent(state, viewModel::onAction)
```

**Чому події передаються через `Channel`, а не через стан.** Подія має спрацювати рівно один раз. Якби навігація була полем стану, її довелося б скидати вручну, інакше вона повторилась би після перестворення екрана. `Channel` із буфером ще й зберігає подію, якщо UI зараз не слухає, і віддає її, коли підписка відновиться.

**`ObserveEvents`** (`ui/components/ObserveEvents.kt`):

- `repeatOnLifecycle(STARTED)` слухає події лише поки екран видимий;
- `Dispatchers.Main.immediate` виконує обробку одразу, без постановки в чергу;
- `rememberUpdatedState` гарантує виклик найновішого колбека без перезапуску підписки.

Надсилання виконується через `trySend`: він не є suspend-функцією, тому `viewModelScope` не потрібен.

---

## 9. Онбординг

Файли: `ui/onboarding/*`.

**Стан:** `page`, `pageCount = 4` і обчислюване `isLastPage`.

| Action | Результат |
|---|---|
| `OnPageChanged(page)` | Записує `page` |
| `OnNext` | На останньому слайді `finish()`, інакше `page + 1` |
| `OnSkip` | `finish()` |

`finish()` спершу синхронно записує `onboarding_completed = true`, а потім надсилає `NavigateToAuth`. Тому застосунок запам'ятає результат, навіть якщо закриється одразу після переходу.

**Вміст слайдів** задано у списку `pages` в `OnboardingScreen.kt`. Кожен слайд зберігає ключі `StringResource`, а не готовий текст, тому переклад вибирається під час показу. `SlideFrame` задає форму рамки: `Square`, `Wide`, `Arch` (аркова) і `Tall` (нахил -5°).

**Двостороння синхронізація з пейджером.** Сторінка змінюється і зі стану (кнопка, точки), і з пейджера (свайп), тому є два зустрічні потоки:

```kotlin
// стан → пейджер
LaunchedEffect(state.page) {
    if (pager.currentPage != state.page) pager.animateScrollToPage(state.page)
}
// пейджер → стан
LaunchedEffect(pager) {
    snapshotFlow { pager.settledPage }.collect { onAction(OnboardingAction.OnPageChanged(it)) }
}
```

| Сценарій | Що відбувається |
|---|---|
| Свайп | `settledPage` змінюється → `OnPageChanged` → `state.page` оновлюється → умова `!=` хибна, анімації немає |
| «Далі» або точка | `state.page` змінюється → `animateScrollToPage` → `settledPage` стає тим самим значенням → `update` нічого не змінює |

Використано саме `settledPage`, а не `currentPage`. `currentPage` змінюється посеред анімації: при стрибку з першого слайда на четвертий він пройде проміжні значення, кожне потрапить у стан, перезапустить `LaunchedEffect(state.page)` і зіб'є анімацію.

Через це підпис кнопки «Далі/Почати» при свайпі змінюється тільки після зупинки пейджера. Точки використовують `pager.currentPage`, тому реагують одразу.

---

## 10. Авторизація

Файли: `ui/auth/*`, `domain/auth/AuthValidator.kt`. Один екран має чотири режими (`AuthMode`), перемикання між ними не проходить через Navigation 3.

### Стан

```kotlin
data class AuthState(
    val mode: AuthMode = AuthMode.Login,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isEmailError: Boolean = false,
    val isPasswordError: Boolean = false,
    val isConfirmPasswordError: Boolean = false,
    val isTermsError: Boolean = false,
)
```

### Режими і переходи

```mermaid
stateDiagram-v2
    [*] --> Login
    Login --> Register: вкладка
    Register --> Login: вкладка
    Login --> Forgot: «Забули пароль?»
    Forgot --> Login: «Повернутися до входу»
    Forgot --> Sent: валідний email
    Sent --> Login: «Повернутися до входу»
    Sent --> Forgot: «Надіслати ще раз»
    Login --> [*]: валідна форма або гість
    Register --> [*]: валідна форма або гість
    Forgot --> [*]: гість
    Sent --> [*]: гість
```

| Режим | Поля | Що робить `OnSubmit` |
|---|---|---|
| `Login` | Email, пароль | `signIn()` |
| `Register` | Email, пароль, повтор, згода з правилами | `register()` |
| `Forgot` | Email | `sendResetLink()` |
| `Sent` | Немає | Нічого: кнопка тут надсилає `OnModeSelected(Login)` |

Посилання «як гість» є в усіх режимах і надсилає `NavigateToMain` без перевірок.

Правила поведінки стану:

- Зміна поля скидає помилку тільки цього поля.
- `selectMode` скидає всі помилки, але не значення: email і пароль лишаються при перемиканні режимів.
- Помилки показуються лише після натискання кнопки, а не під час введення.
- `isPasswordVisible` один на обидва поля пароля.

### Валідація

Правила в `AuthValidator`:

```kotlin
Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")    // email, перевіряється після trim()
password.length >= 8                           // пароль
```

| Вхід | Результат | Причина |
|---|---|---|
| `a@b.co` | Валідний | |
| `  a@b.co  ` | Валідний | Пробіли обрізаються |
| `a@b.c` | Невалідний | Домен верхнього рівня коротший за 2 символи |
| `a@b` | Невалідний | Немає крапки після `@` |
| `a b@c.de` | Невалідний | Пробіл у локальній частині |
| `a@b@c.de` | Невалідний | Другий `@` |
| Пароль `1234567` | Невалідний | 7 символів |
| Пароль із 8 пробілів | Валідний | Перевіряється лише довжина |

У стані email зберігається як введено, без `trim()`. Обрізане значення зараз використовується лише у тексті режиму `Sent`, тож майбутній виклик API теж має робити `trim()`.

| Сценарій | Умова успіху | Результат |
|---|---|---|
| `signIn` | Валідні email і пароль | `NavigateToMain` |
| `register` | Те саме, плюс `confirmPassword == password` і `termsAccepted` | `NavigateToMain` |
| `sendResetLink` | Валідний email | Режим `Sent`, лист насправді не надсилається |

Усі поля перевіряються одночасно, щоб користувач одразу бачив усі помилки, а не по одній. Правило входу за email замість імені користувача задане майбутнім API.

### Дії клавіатури

| Поле | Режим | Кнопка клавіатури | Дія |
|---|---|---|---|
| Email | Login, Register | `Next` | Фокус на пароль |
| Email | Forgot | `Done` | Submit |
| Пароль | Login | `Done` | Submit, те саме, що «Увійти» |
| Пароль | Register | `Next` | Фокус на повтор пароля |
| Повтор пароля | Register | `Done` | Submit |

Фокус передається через `FocusRequester`. Кнопка на екрані й клавіатурний `Done` використовують одну лямбду `submit`: вона ховає клавіатуру, знімає фокус і надсилає `OnSubmit`.

Для email вимкнено автокорекцію і велику літеру на початку.

### Вигляд

`AuthContent` вибирає макет за шириною:

- `CompactLayout` (до 840dp): фон, печатка `GoldSeal`, форма, знизу посилання для гостя.
- `WideLayout` (від 840dp): ліворуч панель `ShowcasePanel` з картиною в рамці та цитатою, праворуч форма.

Форма в компактному макеті одночасно притискає низ до краю екрана й прокручується:

```kotlin
.verticalScroll(rememberScrollState())
.heightIn(min = maxHeight)
```

`heightIn(min = maxHeight)` робить вміст не нижчим за екран, тому `Arrangement.SpaceBetween` розводить форму і нижній блок. Коли відкрита клавіатура зменшує доступну висоту через `imePadding()`, вміст стає вищим за простір і прокручується.

`AuthField` побудований на `BasicTextField`, а не на Material-полі, щоб відповідати макету. Колір рамки вибирається за пріоритетом: помилка, фокус, звичайний стан. Значки (око, галочка, конверт) намальовані на `Canvas`, щоб не підключати бібліотеку іконок.

---

## 11. Головний екран

`MainScreen` отримує `currentLanguage` і `onLanguageSelected` від `App` і показує:

- `HomeContent`: блок-заставка з кнопкою «До каталогу», чотири категорії, три лоти «Завершуються найближчим часом»;
- `StubContent` для каталогу;
- `AccountContent`: дві кнопки мови.

Дані головної зашиті у `HomeContent.kt` (`categories`, `endingLots`). Ціни задані рядками (`"₴ 18 400"`), час незмінний, таймера немає. Категорії та лоти не реагують на натискання.

Широкий макет показує `TopNav` зверху, а вміст обмежує шириною 1280dp. Вузький показує `BottomNav` знизу. Підкреслення активної вкладки намальоване через `drawBehind`, щоб лінія не впливала на вимірювання вкладки.

---

## 12. Локалізація

Механізм складається з трьох частин.

**1. Застосування мови до платформи.** `expect fun applyAppLanguage(tag)`:

| Платформа | Реалізація |
|---|---|
| Android, JVM | `Locale.setDefault(Locale.forLanguageTag(tag))` |
| iOS | Запис `AppleLanguages` у `NSUserDefaults` |

**2. Перебудова UI.** `stringResource` не реагує на зміну локалі сам, тому дерево обгорнуто в `key(language)`. Зміна ключа знищує вміст блоку і створює його заново, і рядки читаються вже новою мовою.

**3. Порядок дій при виборі мови** (`App.kt`):

```kotlin
settings.language = tag     // зберегти
applyAppLanguage(tag)       // змінити локаль
language = tag              // перебудувати UI
```

Порядок важливий: локаль має змінитись раніше, ніж `key` перебудує дерево.

При старті збережена мова застосовується в `remember { ... }`, тобто під час першої композиції, а не в `LaunchedEffect`. Ефект виконався б уже після побудови екрана, і перший кадр вийшов би системною мовою. Якщо мову ще не вибирали, `language == null` і діє мова системи.

Стек навігації створено поза `key(language)`, тому зміна мови не повертає користувача на онбординг чи вхід.

---

## 13. Тема, декор, адаптивність, логування, збереження даних

### Тема

`AuctionTheme` підтримує лише темну схему. Об'єкт `Noir` (`Color.kt`) задає палітру, `Theme.kt` мапить її на ролі Material 3.

| Колір | Значення | Роль |
|---|---|---|
| `Background` | `#0C0B0A` | Фон |
| `Surface`, `SurfaceHigh` | `#131110`, `#1C1917` | Поверхні |
| `Ink` | `#EDE6D8` | Основний текст |
| `Muted`, `Faint` | `#A39A89`, `#7D7568` | Другорядний текст |
| `Gold` | `#C9A96B` | Акцент |
| `GoldLine`, `GoldLineStrong` | Золотий, 30% і 50% | Лінії та рамки |
| `GildEdge` | `#B08D4A` | Зовнішній край рамки |
| `Mat` | `#1C1917` | Паспарту. Було `#E6DDC8`, зміна ще не закомічена, вона відходить від макета |
| `Danger`, `OnDanger` | `#E8877A`, `#3A0E08` | Помилки |

`Shapes` задають майже прямі кути (0, 2 і 4 dp). `CompositionLocalProvider(LocalContentColor provides Noir.Ink)` потрібен, бо без `Surface` колір тексту за замовчуванням чорний, тобто непомітний на темному фоні.

Шрифти: Playfair Display для заголовків, Inter для тексту. `Font(Res.font.*)` є composable-викликом, тому `auctionTypography()` теж `@Composable`.

### Декор (`ui/components/Decor.kt`)

| Елемент | Призначення |
|---|---|
| `Modifier.wallpaper()` | Фон екрана: заливка, ромбова ґратка, золоте сяйво згори |
| `BackdropPhoto` | Затемнений фон секції. Без `painter` малює золотистий градієнт із ґраткою |
| `GoldFrame` | Багетна рамка з паспарту. `arch = true` дає аркову форму |
| `PhotoSlot` | Вміст рамки: фото, підпис або значок камери |
| `GoldSeal` | Кругла печатка з літерою |

`GoldFrame` складено шарами модифікаторів, і їх порядок визначає вигляд: тінь → фон → край → `padding` → золотий градієнт → `padding(rim)` → паспарту → `padding(mat)` → фото. Кожен `padding` звужує область для наступного шару.

Спільні компоненти `Eyebrow`, `GoldButton`, `OutlineButton`, `GoldChip` лежать у `Components.kt`. Це `Box` із `clickable(role = ...)`, тому екранні читачі розпізнають їх як кнопки. Мінімальна висота 44 або 52 dp.

### Адаптивність

Межа 840dp, вимірюється через `BoxWithConstraints`, а не за платформою. Тому планшет отримує широкий макет, а вузьке вікно Desktop отримує телефонний.

`enableEdgeToEdge()` на Android малює застосунок під системними панелями, тому відступи додано явно: `systemBarsPadding()`, `statusBarsPadding()`, `navigationBarsPadding()`, а для клавіатури `imePadding()` разом із `adjustResize` у маніфесті.

### Логування

Kermit, по одному логеру з тегом на файл або клас: `AuctionHouse`, `AppSettings`, `Navigation`, `Onboarding`. Логи в composable загорнуті в `LaunchedEffect(key)`, інакше вони писались би при кожній рекомпозиції. Паролі не логуються.

### Збереження даних

| Ключ | Тип | Значення |
|---|---|---|
| `language` | `String?` | `en`, `uk`, або відсутній |
| `onboarding_completed` | `Boolean` | За замовчуванням `false` |

`Settings()` без аргументів дає сховище платформи за замовчуванням. Дані не шифруються, тому майбутні токени сюди класти не можна.

---

## 14. Важливі моменти

Це місця, де очевидна на вигляд правка щось зламає.

1. **`initKoin()` має виконатись до `App()`.** `App()` отримує ViewModel параметром за замовчуванням через Koin. З цієї ж причини `App()` не працює в `@Preview`. Для попереднього перегляду використовуйте функції `XxxContent`.
2. **Захист у `initKoin()` потрібен.** На Desktop виклик стоїть у composable-блоці `application { }`, який може виконатись повторно, а другий `startKoin` кинув би виняток.
3. **Новий маршрут додається у двох місцях:** у `sealed interface Route` і в `SerializersModule` у `RouteSavedStateConfiguration`. Без другого кроку збереження стека впаде.
4. **`replaceWith` має спершу додавати маршрут, а потім видаляти решту.** Обернений порядок спорожнить стек.
5. **`rememberNavBackStack` стоїть поза `key(language)`.** Перенесення всередину скидатиме стек при зміні мови.
6. **`rememberViewModelStoreNavEntryDecorator()` не можна прибирати.** Без нього ViewModel екранів належали б кореневому власнику й не очищувались би при переході.
7. **`applyAppLanguage` при старті має лишатись у `remember`.** Див. [розділ 12](#12-локалізація).
8. **`settledPage` в онбордингу не можна замінювати на `currentPage`.** Див. [розділ 9](#9-онбординг).
9. **`OnboardingState.pageCount` і список `pages` мають збігатись.** Кількість задана двічі. Якщо `pageCount` більший за `pages.size`, `pages[index]` кине виняток.
10. **`AppSettings` не можна переводити на `singleOf`.** Див. [розділ 6](#6-інєкція-залежностей).
11. **Desktop потребує `kotlinx-coroutines-swing`.** Без нього немає `Dispatchers.Main`, на який спирається `ObserveEvents`.
12. **Кожен новий рядок додається в обидва `strings.xml`.**
13. **Порядок модифікаторів значущий.** Особливо у `GoldFrame` і в парі `verticalScroll` + `heightIn`.
14. **`AuthState` містить пароль, а `toString()` у `data class` виводить усі поля.** Не логуйте стан цілком.

---

## 15. Відомі проблеми

Усе нижче виявлено читанням коду. Запуском підтверджено не було.

| # | Проблема | Наслідок | Як виправити |
|---|---|---|---|
| 1 | `section` у `MainScreen` живе в `remember` всередині `key(language)` | Після вибору мови в кабінеті користувача перекине на головну | Винести `section` за межі `key(language)` або у ViewModel |
| 2 | При `language == null` жодна кнопка мови не виділена | Новий користувач не бачить поточну мову | Визначати поточну мову, якщо збереженої немає |
| 3 | Немає виходу з акаунта, а сесія не зберігається | З `Main` не можна повернутись на вхід, після перезапуску знову показується вхід | Додати разом із бекендом |
| 4 | Режими авторизації не є маршрутами | «Назад» у `Forgot` на Android закриває застосунок замість повернення до входу | Обробити «Назад» у режимах `Forgot` і `Sent` |
| 5 | Помилка `isConfirmPasswordError` скидається лише при зміні поля повтору | Якщо виправити основний пароль, помилка лишається до наступного натискання | Скидати її і в `OnPasswordChanged` |
| 6 | «Надіслати ще раз» лише повертає в `Forgot` | Назва кнопки обіцяє більше, ніж вона робить | Виправити разом із бекендом |
| 7 | Посилання «Переглянути каталог як гість» веде на головну, а каталог є заглушкою | Текст не відповідає результату | Перехід у `Section.Catalog`, коли каталог з'явиться |
| 8 | Межа 840dp оголошена тричі | При зміні легко забути одне з місць | Винести в спільну константу |
| 9 | `android:theme` у маніфесті світлий | На старті можливий білий спалах перед темним UI | Вказати темну тему вікна |
| 10 | Не перевірено, чи `AppleLanguages` змінює мову без перезапуску на iOS | Перемикання на iOS може не спрацювати до перезапуску | Перевірити на пристрої, потрібен macOS |
| 11 | Гілка `label` у `PhotoSlot` не використовується: усі виклики передають `""` | Зайвий код | Прибрати параметр або використати його |
| 12 | Тестів логіки немає | Валідацію й ViewModel ніщо не захищає від регресій | Див. [розділ 18](#18-збірка-і-тести) |

Відкрите рішення: реєстрація, відновлення пароля і гість є лише в макеті й не вимагаються лабою. Вони лишаються в застосунку, поки не вирішено інше.

---

## 16. Розбіжності в документації

| Файл | Що застаріло |
|---|---|
| `docs/PROJECT_GUIDE.md` | Описує стан до Лаби 5: згадує `data/Models.kt`, `data/Format.kt`, `ui/screens/*`, каталог і лот, ручну навігацію, стверджує, що MVI і ViewModel немає, а онбординг показується щоразу |
| `README.md` | Згадує `ui/screens`, екрани каталогу й лота. Пункт про перемикач мови на головному екрані теж застарів: перемикач у кабінеті |
| `CLAUDE.md`, розділ Decor | Згадує плейсхолдери й `Lot.photo`, але `Lot` немає, а на екранах вже справжні фото через `painter`. Твердження про збереження екрана при зміні мови правильне лише для `Route`, не для `section` |
| `CLAUDE.md`, розділ Auth | Актуальний. Він не згадує вхід як гість |

---

## 17. Відповідність лабораторній №5

| # | Вимога | Стан | Де |
|---|---|---|---|
| 1 | Navigation 3 | Виконано | `navigation/Route.kt`, `App.kt` |
| 2 | Koin | Виконано | `di/` |
| 3 | multiplatform-settings | Виконано | `data/AppSettings.kt` |
| 4 | MVI онбордингу, use case, репозиторій | Виконано | `ui/onboarding`, `domain/onboarding`, `data/AppOnboardingRepository.kt` |
| 5 | Новий екран авторизації | Виконано | `ui/auth` |
| 6 | Перехід з онбордингу на авторизацію | Виконано | `OnboardingEvent.NavigateToAuth`, `replaceWith` |
| 7 | ViewModel і use case для головного екрана | Виконано | `MainViewModel`, `IsOnboardingCompletedUseCase` |
| 8 | Вибір екрана за результатом онбордингу | Виконано | `MainViewModel` |
| 9 | Дизайн і MVI авторизації | Виконано | `ui/auth` |
| 9a | Валідація імені користувача та пароля | Виконано з відступом | Замість імені використано email, бо цього вимагатиме API |
| 9b | Дії клавіатури | Виконано | Email → пароль, пароль → вхід |
| 10 | Коміт | Виконано | `1a96c1f` |
| 11 | Посилання в moodle | Перевірити самостійно | Поза репозиторієм |

Понад вимоги лаби зроблено реєстрацію, відновлення пароля і вхід як гість. У прикладах викладача їх теж немає: там лише вхід.

Відступ у пункті 9a варто пояснити викладачу, бо в тексті лаби прямо сказано про ім'я користувача.

---

## 18. Збірка і тести

```bash
./gradlew :androidApp:assembleDebug        # Android
./gradlew :desktopApp:run                  # Desktop
./gradlew :desktopApp:hotRun --auto        # Desktop з hot reload
./gradlew :shared:jvmTest                  # тести common + JVM
./gradlew :shared:testAndroidHostTest      # Android host
./gradlew :shared:iosSimulatorArm64Test    # iOS, потрібен macOS
```

iOS запускається з Xcode, папка `iosApp/`.

**На Linux:** `gradlew` у git не має права на виконання (режим `100644`), а `java` може бути відсутня в `PATH`. Працює такий варіант, де JDK 21 узято з кешу Gradle:

```bash
J=~/.gradle/jdks/azul_systems__inc_-21-amd64-linux.2
JAVA_HOME=$J PATH=$J/bin:$PATH sh gradlew :shared:jvmTest
```

**Тести.** У кожному source set лежить один шаблонний тест, який перевіряє `1 + 2 == 3`. Тому успішний `jvmTest` підтверджує лише те, що проєкт компілюється.

Найкорисніші перші тести в `commonTest`:

- `AuthValidator`: таблиця з [розділу 10](#валідація);
- `AuthViewModel`: переходи режимів, скидання помилок, подія лише при валідній формі;
- `OnboardingViewModel`: `OnNext` на останній сторінці викликає збереження;
- `MainViewModel` з фейковим `OnboardingRepository`.

ViewModel не залежать від Android, а `trySend` не потребує диспетчера, тому це звичайні unit-тести. Для перевірки подій знадобиться `kotlinx-coroutines-test`, зараз у `commonTest` є лише `kotlin-test`.

---

## 19. Як додати новий екран

На прикладі гіпотетичного каталогу як окремого маршруту:

1. Додати `Route.Catalog` у `sealed interface Route` і в `SerializersModule`.
2. Створити `ui/catalog/` з `CatalogAction`, `CatalogEvent`, `CatalogState`, `CatalogViewModel`.
3. Для даних додати інтерфейс репозиторію в `domain`, реалізацію в `data`, use case в `domain`.
4. Зареєструвати все в `di/AppModule.kt`: `singleOf(...) { bind<...>() }`, `factoryOf(...)`, `viewModelOf(...)`.
5. Створити `CatalogScreen` (ViewModel, `ObserveEvents`) і `CatalogContent` (лише `state` і `onAction`).
6. Додати `entry<Route.Catalog> { ... }` в `App.kt`. Для екрана, з якого треба повертатись, використовувати `backStack.add(...)`, а не `replaceWith`.
7. Додати рядки в обидва `strings.xml`.
8. Написати тести ViewModel у `commonTest`.
