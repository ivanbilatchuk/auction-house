# AuctionHouse — аукціон колекційних предметів

Kotlin Multiplatform (Android, iOS, Desktop) + Compose Multiplatform. Лабораторна робота №11.

## Що реалізовано
- Кастомна тема: кольори та форми (темна палітра «графіт + золото»), шрифти Playfair Display та Inter — `shared/.../ui/theme`
- Логування — **Kermit**, налаштування користувача — **multiplatform-settings** (`data/AppSettings.kt`)
- Онбординг на `HorizontalPager` (4 слайди) — `ui/onboarding`, показується один раз: результат зберігається через `CompleteOnboardingUseCase` → `OnboardingRepository` → multiplatform-settings
- Локалізація українською та англійською — `composeResources/values` і `values-uk`, перемикач мови на головному екрані (вибір зберігається)
- Головний екран із перемикачем мови — `ui/main/MainScreen.kt`
- Дизайн «Нуар-галерея»: головна, каталог, лот, кабінет (перемикач мови — у кабінеті) та адаптивний макет (нижня навігація на телефоні, верхня на десктопі) — `ui/screens`, `ui/main`
- Шпалери із золотою ґраткою, золоті багетні рамки з паспарту та фонові фото-плейсхолдери — `ui/components/Decor.kt` (`wallpaper`, `GoldFrame`, `BackdropPhoto`). Реальні знімки підключаються через параметр `painter`

- Навігація — **Navigation 3** (`navigation/Route.kt`, `NavDisplay` в `App.kt`): онбординг → авторизація → головна. `MainViewModel` через `IsOnboardingCompletedUseCase` обирає стартовий екран
- Ін'єкція залежностей — **Koin** (`di/AppModule.kt`, `initKoin()` у кожній точці входу)
- MVI (Action / Event / State / ViewModel) для онбордингу та авторизації — `ui/onboarding`, `ui/auth`
- Екран авторизації — `ui/auth`: вхід, реєстрація, відновлення пароля, валідація email і пароля (`domain/auth/AuthValidator.kt`), дії клавіатури (Email → пароль, пароль → вхід). Бекенд ще не підключено
- Адаптивна розмітка онбордингу й логіну через **WindowSizeClass** (`material3-adaptive`, `currentWindowAdaptiveInfoV2()`): `ui/adaptive/WindowLayout.kt` зводить клас вікна до `ScreenLayout` (Compact / Expanded / Landscape), і кожен екран має окремий макет під кожен варіант.
- Каталог лотів із посторінковим завантаженням — **AndroidX Paging** (`paging-common`, `paging-compose`): `GET api/items?page=&pageSize=` (`data/catalog/AppCatalogRepository.kt`) → `GetLotsPageUseCase` → `LotsPagingSource` (ключ — номер сторінки, `nextKey = null`, коли завантажено `totalCount`) → `Pager(...).flow.cachedIn(viewModelScope)` у `CatalogViewModel` → `collectAsLazyPagingItems()` у `LazyColumn` зі стабільними ключами `itemKey { it.id }`. Стани `refresh`/`append` показують індикатор або помилку з кнопкою «Повторити» (`retry()`), кнопка «Оновити» викликає `refresh()` — `ui/catalog`
- Розмітка список-деталі — `ListDetailPaneScaffold` (`material3-adaptive-layout` / `-navigation`): на телефоні одна панель (лот відкривається поверх списку, системне «Назад» повертає до списку), від 600dp і в ландшафті — список і подробиці лота поруч
- Локальна колекція лотів на **Room** (`room3` + `sqlite-bundled`, KSP) — `data/local`: лот можна зберегти закладкою в каталозі, і він разом з описом і тегами доступний на вкладці «Колекція» без мережі та після перезапуску
  - Схема (`shared/schemas/.../1.json`): `saved_lots` (картка лота), `lot_details` (опис, 1:1), `lot_tags` (теги, 1:N); опис і теги видаляються каскадом разом із лотом
  - Зв'язки через `@Embedded` + `@Relation` у `@Transaction`-запитах: `observeSavedLotWithDetails()` (1:1), `observeSavedLotWithTagsList()` (1:N), `observeFull()` для екрана колекції
  - Каталог знає лише картку лота, тож під час збереження `ToggleSavedLotUseCase` догружає `api/items/{id}`; повторне натискання видаляє лот із бази. Стан закладки (контурна / заповнена) береться з `Flow` збережених id
  - Одна база на застосунок: `getDatabaseBuilder()` у `androidMain` / `iosMain` / `jvmMain` (Desktop — тека даних застосунку для ОС: `%APPDATA%\AuctionHouse`, `~/Library/Application Support/AuctionHouse`, `~/.local/share/AuctionHouse`; старий файл з `~/.auctionhouse/` переноситься автоматично), `getRoomDatabase()` з `BundledSQLiteDriver` і `Dispatchers.IO` — `single` у Koin
- Міграції Room (лаба 10): база проходить v1 → v2 → v3 → v4 без втрати даних, кожна версія схеми — окремий `N.json` у `shared/schemas` і окремий коміт
  - **1→2** `AutoMigration`: у `saved_lots` додано `status` з `defaultValue = 'Unknown'` — старі рядки отримують значення за замовчуванням («Статус невідомий» у «Колекції»)
  - **2→3** `AutoMigration` + `AutoMigrationSpec`: `saved_lots.category` перейменовано на `category_name` через `@RenameColumn` (`Migration2To3` в `AuctionDatabase.kt`). Без специфікації KSP не збирає проєкт — текст помилки в `docs/lab10/2to3-without-spec.txt`
  - **3→4** ручна `MIGRATION_3_4` (`data/local/Migrations.kt`): `lot_details.provenance` («Private collection, Lyon») розділено на `provenance_source` і `provenance_place` по першій комі; таблицю перебудовано (CREATE нова → INSERT … SELECT з розбиттям → DROP → RENAME), каскадне видалення збережено
  - Тести (`room3-testing`, `MigrationTestHelper`): кожен крок окремо і наскрізний v1→v4 — `MigrationTest`; демо-база v1 (`docs/demo/auction_house-v1.db`) відкривається поточною версією — `DemoDatabaseTest`
- Тести (лаба 11), `kotlin-test` + `kotlinx-coroutines-test`:
  - **Unit-тести мапперів** (`shared/src/commonTest/.../data`): `CatalogMappingTest` (DTO → `Lot` / `LotDetails` / `LotPage`, JSON з API), `AuthMappingTest` (дати сервера, сесія, токени, `ProblemDetails` → `AuthError`), `LocalMappingTest` (доменні моделі ↔ Room-сутності, розбиття provenance, статус за замовчуванням)
  - **Unit-тести ViewModel** (`shared/src/commonTest/.../ui`): `AuthViewModel`, `OnboardingViewModel`, `MainViewModel`, `AccountViewModel`, `CatalogViewModel`, `CollectionViewModel` — дія → стан / подія. Репозиторії підмінено фейками (`testing/Fakes.kt`), `Dispatchers.Main` — `UnconfinedTestDispatcher` (`runViewModelTest`)
  - **Instrumented-тести бази** (`shared/src/androidDeviceTest/.../AuctionDatabaseInstrumentedTest.kt`, `AndroidJUnit4` на пристрої / емуляторі): файлова база в `databases/` застосунку через той самий `getRoomDatabase()` — upsert і сортування, 1:1 деталі, 1:N унікальні теги, зовнішні ключі, каскадне видалення, `status` за замовчуванням, `RoomCollectionRepository` наскрізь, дані після перевідкриття файлу

### Демонстрація лаб 9 і 10 (Desktop, Linux)
Git-теги: `lab-9` — база v1, `lab-10` — база v4. Застосунок старої версії не відкриє вже змігровану базу, тож показ іде від v1 до v4.

```bash
# 1. Лаба 9 — база v1 (код лаби 9 бере базу з ~/.auctionhouse/)
rm -rf ~/.local/share/AuctionHouse ~/.auctionhouse
git checkout lab-9
mkdir -p ~/.auctionhouse && cp docs/demo/auction_house-v1.db ~/.auctionhouse/auction_house.db
./gradlew :desktopApp:run          # «Колекція»: 3 лоти, без статусу

# 2. Лаба 10 — та сама база, міграція до v4 під час запуску
git checkout lab-10
./gradlew :desktopApp:run          # файл переноситься в ~/.local/share/AuctionHouse/, лоти на місці, «Статус невідомий»

# 3. Тести міграцій
./gradlew :shared:jvmTest --tests "*MigrationTest*" --tests "*DemoDatabaseTest*"
```
Покроково (v2, v3) — так само, лише `git checkout` на коміти «Lab 10 step 1->2» / «step 2->3». Щоб почати знову, видаліть `~/.local/share/AuctionHouse/`.

Шрифти: Google Fonts (SIL Open Font License).

---

This is a Kotlin Multiplatform project targeting Android, iOS, Desktop (JVM).

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :desktopApp:hotRun --auto`
  - Standard run: `./gradlew :desktopApp:run`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Android instrumented tests (needs a running emulator/device): `./gradlew :shared:connectedAndroidDeviceTest`
- Desktop tests: `./gradlew :shared:jvmTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…