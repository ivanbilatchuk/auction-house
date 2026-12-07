# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

AuctionHouse — a collectibles auction app built with Kotlin Multiplatform + Compose Multiplatform (Android, iOS, Desktop/JVM). It's a university lab project (currently Lab 11); the README is in Ukrainian and lists what each lab adds.

## Commands

Run on Windows with `./gradlew` from Git Bash or `.\gradlew.bat` from PowerShell.

- Android: `./gradlew :androidApp:assembleDebug`
- Desktop: `./gradlew :desktopApp:run` (hot reload: `./gradlew :desktopApp:hotRun --auto`)
- iOS: open `iosApp/` in Xcode (needs macOS)
- Tests:
  - common + JVM: `./gradlew :shared:jvmTest`
  - Android host: `./gradlew :shared:testAndroidHostTest`
  - Android instrumented (Lab 11, emulator/device must be running): `./gradlew :shared:connectedAndroidDeviceTest` — `src/androidDeviceTest` (also runs commonTest)
  - iOS: `./gradlew :shared:iosSimulatorArm64Test`
- Single test: `./gradlew :shared:jvmTest --tests "com.bilatchuk.auctionhouse.SharedCommonTest"` (add `.methodName` to run one method)

Dependency versions live in `gradle/libs.versions.toml`.

## Architecture

- All app code is in `:shared`. `androidApp`, `desktopApp` and `iosApp` are thin entry points that just call `App()` (iOS goes through `MainViewController.kt`).
- `App.kt` is the root composable. It owns the selected language and hosts Navigation 3: a `NavDisplay` over `Route.Onboarding`, `Route.Auth` and `Route.Main` (`navigation/Route.kt`). The back stack sits outside `key(language)` so a language change keeps the current screen. `MainViewModel` picks the start route with `IsOnboardingCompletedUseCase`.
- **MVI**: `ui/onboarding` and `ui/auth` each have `*Action`, `*Event`, `*State` and `*ViewModel`; one-off navigation goes through `events` and `ObserveEvents`.
- **DI**: Koin, `di/AppModule.kt`. Every entry point calls `initKoin()` (`AppApplication`, desktop `main`, `MainViewController`), so `App()` cannot run in a preview.
- **Auth**: `ui/auth/AuthScreen` follows the design canvas (login, register, forgot, sent). Validation is in `domain/auth/AuthValidator`. There is no backend yet: a valid form goes straight to `Route.Main`, and sign-in uses email because the API will require it.
- **Adaptive layouts**: `ui/adaptive/WindowLayout.kt` maps `currentWindowAdaptiveInfoV2().windowSizeClass` (material3-adaptive) to `ScreenLayout` — Compact (width <600dp), Expanded (≥600dp, two panes), Landscape (width ≥600dp but height <480dp, a phone on its side). `OnboardingScreen` and `AuthScreen` call `currentScreenLayout()` once, and branch on it with `when`/`if` for both structure and values. For a pane that should be vertically centred but scroll when it doesn't fit, use `ui/components/CenteredScrollColumn`. Every `Text` on these screens and in `Components.kt` passes `autoSize = KeepWords` (`ui/components/KeepWords.kt`): it shrinks the font only when a word would otherwise be split mid-word in a narrow pane; add it to new text there too.
- **Catalog** (`ui/catalog`, Lab 8): AndroidX Paging over `GET api/items` (Catalog service via the gateway, needs a bearer token). `LotsPagingSource` uses the page number as key, so `initialLoadSize` must equal `pageSize`. Paging types stay in the presentation layer; the repository returns `AuthResult<LotPage>`. `CatalogScreen` is a `ListDetailPaneScaffold` (one pane on Compact, two otherwise); the navigator's `contentKey` is the selected lot id and the ViewModel follows it. CMP has no `NavigableListDetailPaneScaffold`, so back is handled with `NavigationBackHandler`.
- **Collection** (`ui/collection`, `data/local`, Lab 9): Room 3 (`androidx.room3`, KSP, schemas in `shared/schemas`). `AuctionDatabase` has `saved_lots` + `lot_details` (1:1) + `lot_tags` (1:N, cascade delete). One instance: each `platformModule` provides `getDatabaseBuilder()`, `appModule` builds it with `getRoomDatabase()`. Catalog rows get a `BookmarkToggle` driven by `ObserveSavedLotIdsUseCase`; `ToggleSavedLotUseCase` fetches details before saving. Schema changes go through migrations (Lab 10, now v4): bump `version`, add an `AutoMigration` (with an `AutoMigrationSpec` for renames/deletes) or a manual `Migration` in `data/local/Migrations.kt` registered in `getRoomDatabase()`, commit the new `N.json`, never edit an existing one, and cover it in `MigrationTest` (`MigrationTestHelper`, schemas via the `room.schemaDir` system property). Room 3 `@Relation` takes `parentColumns`/`entityColumns` arrays.
- **Theme** (`ui/theme`): `AuctionTheme` is dark-only (graphite + gold). Colors are in `Color.kt`, custom `Shapes` in `Theme.kt`, and typography in `Type.kt` (Playfair Display for headings, Inter for body). The fonts are loaded from `composeResources/font` through `Res.font.*`, so `auctionTypography()` must be `@Composable`.
- **Decor** (`ui/components/Decor.kt`): `Modifier.wallpaper()` (ромбова ґратка + сяйво) для кореня екрана, `GoldFrame` (багет + паспарту, `arch` для аркової рамки) навколо фото, `FittedGoldFrame` — та сама рамка, що сама вписується в доступне місце зі збереженням пропорції (для адаптивних екранів), `BackdropPhoto` як затемнений фон секції. Фото поки плейсхолдери з підписом (`Lot.photo`); щоб підставити знімок, передайте `painter` у `GoldFrame`/`BackdropPhoto`.
- **Resources**: strings are in `composeResources/values/strings.xml` (English) and `values-uk/strings.xml` (Ukrainian), accessed through the generated `auction_house.shared.generated.resources.Res`. Add every new string to both files.
- **Localization switching**: `expect fun applyAppLanguage(tag)` in `Localization.kt`. On Android and JVM it calls `Locale.setDefault`; on iOS it writes `AppleLanguages` to `NSUserDefaults`. `App` wraps the whole tree in `key(language)` so the UI recomposes and resources resolve again after a language change.
- **Persistence**: `data/AppSettings` wraps multiplatform-settings (`Settings()`, no-arg platform default). It stores the language and the onboarding result; `data/AppOnboardingRepository` exposes the latter to the domain layer.
- **Tests** (Lab 11): mapper and ViewModel unit tests in `commonTest`; fakes and `runViewModelTest` (sets `Dispatchers.Main` to `UnconfinedTestDispatcher`) in `commonTest/.../testing/Fakes.kt`. Create the ViewModel inside the test body, after `setMain`, because `stateIn(viewModelScope)` starts in the constructor. Room instrumented tests are in `androidDeviceTest`.
- **Logging**: Kermit, using `Logger.withTag(...)` for each file or class.
