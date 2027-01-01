# NutriTrack AI — Phase 1 UI Audit (Read-Only)

**Status:** Audit complete. No files were modified, created, renamed, moved, or deleted. No Gradle/build command was run (builds write into `build/` and `.gradle/`). No Git commands were run; the folder is not a Git repository.

---

## 1. Existing Project Architecture

**Stack and build configuration**

| Item | Value |
|---|---|
| Module | Single module `:app` |
| Package / applicationId | `com.nutritrack.ai` |
| Language | Kotlin `2.2.10` |
| Build system | Gradle Kotlin DSL, wrapper `9.5.0`, AGP `9.3.3`, KSP `2.3.16` |
| UI | Jetpack Compose, Compose BOM `2026.02.01`, Material 3, Material Icons Extended `1.7.8` |
| SDK | `minSdk 26`, `compileSdk 37`, `targetSdk 37` |
| Java | 11 |
| Version | `versionCode 2`, `versionName "2.0"` |
| Key libraries | Navigation Compose `2.10.2`, Lifecycle `2.11.1`, Activity Compose `1.13.1`, Room `2.8.5`, CameraX `1.7.0`, TensorFlow Lite `2.17.0` |
| DI | None (manual `AppContainer` in `NutriTrackApp.kt`) |
| UI tooling present | `ui-tooling`, `ui-tooling-preview` dependencies, but **zero `@Preview` functions** in source |
| Main source size | 47 Kotlin files (~9,300 lines), of which 22 files (~6,900 lines) are UI/theme |

**Entry chain**

`MainActivity` → `NutriTrackAITheme` → `NutriTrackNavHost` → screen composables → ViewModels → `NutriRepository` → Room / remote clients / `FoodClassifier`.

**Layers**

| Layer | Location | Key files | Notes |
|---|---|---|---|
| App setup | `app/src/main/java/com/nutritrack/ai/` | `MainActivity.kt`, `NutriTrackApp.kt` | `AppContainer` creates DB, repository, TFLite classifier, external search service |
| Presentation / UI | `ui/theme`, `ui/components`, `ui/navigation`, `ui/screens/*`, `ui/util` | 22 files | 7 screens, each with a ViewModel |
| Domain | `domain/` | `MealType.kt`, `NutritionCalculator.kt`, `InputValidation.kt`, `FoodSearch.kt` | Pure logic; must not change |
| Data — local | `data/local/`, `data/SeedFoods.kt`, `data/seed/` | `NutriTrackDatabase.kt`, `Entities.kt`, `Daos.kt` | Room DB v2, 5 entities, migration 1→2 |
| Data — repository | `data/` | `NutriRepository.kt`, `FoodSource.kt` | Single entry point; exposes Room `Flow`s |
| Data — remote | `data/remote/` | `UsdaFoodClient.kt`, `OpenFoodFactsClient.kt`, `ExternalFoodSearchService.kt`, `HttpJsonClient.kt`, etc. | Optional online lookup, cached locally |
| ML | `ml/` | `FoodClassifier.kt`, `ImageLoader.kt` | TFLite model `assets/food_classifier.tflite` (21 MB) + labels |
| Resources | `app/src/main/res/` | `values/colors.xml`, `values/themes.xml`, `values/strings.xml`, launcher vectors, mipmaps | **No** `layout/`, `font/`, `values-night/`, `dimens.xml` |
| Tests | `app/src/test/...` (9 suites, 77 tests), `androidTest` (1 example test) | Domain + remote-client unit tests only | No Compose UI tests |

**Data flow pattern:** ViewModels expose `StateFlow<UiState>` collected via `collectAsStateWithLifecycle()`. One-off messages use `Channel` → `receiveAsFlow()` (Plan, Weight, Search) or state fields (Diary undo, Portion saved). Navigation callbacks are passed into screens as lambdas.

---

## 2. Existing Theme Structure

| File | Contents |
|---|---|
| `ui/theme/Color.kt` (35 lines) | 26 top-level `val` colors for the dark **"Botanical"** palette: `Ink #07100B`, `InkGlow`, `Pine #101B15`, `PineHigh #16241C`, `PineSoft #1C2D23`, `Hairline #22332A`, `HairlineStrong #2E4638`; accents `Leaf #B8F26B`, `LeafInk`, `LeafSoft`, `LeafPale`, `Mint`, `Honey`, `Coral` (+ Ink/Soft variants each); text `Parchment #F1F6EC`, `Sage #A6B8AB`, `Moss #70877A`; macro colors `ProteinBlue #7CC4FA`, `CarbsGold #F4C56A`, `FatViolet #C7A6FF` |
| `ui/theme/Theme.kt` (64 lines) | One private `NutriDarkColors = darkColorScheme(...)` with 7 inline `Color(0x...)` literals. `NutriShapes`: extraSmall 8dp, small 12dp, medium 16dp, large 24dp, extraLarge 28dp (rounded). `NutriTrackAITheme(content)` takes **only** `content` and always applies the dark scheme. No light scheme, no dynamic color, no `darkTheme` flag |
| `ui/theme/Type.kt` (121 lines) | `NutriTypography` using `FontFamily.SansSerif` for the full M3 scale. Heavy weights on headings (`Black`/`ExtraBold`/`Bold`), tight negative letter-spacing (`-1.5.sp` to `-0.2.sp`) on display/headline styles. `TabularNumbers` helper defined but **unused**; screens inline `fontFeatureSettings = "tnum"` 12 times |
| `MainActivity.kt` | `enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(TRANSPARENT), navigationBarStyle = SystemBarStyle.dark(TRANSPARENT))` — fixed light-icons/dark style |
| `res/values/colors.xml` | Single color `nutritrack_ink = #FF07100B` |
| `res/values/themes.xml` | `Theme.NutriTrackAI` (parent `android:Theme.Material.NoActionBar`): dark `windowBackground`/`colorBackground`, transparent bars, `windowLightStatusBar = false` |
| `AndroidManifest.xml` | Applies `Theme.NutriTrackAI` to both `<application>` and `MainActivity` |

**Theme switching capability: none exists.**
- No `isSystemInDarkTheme()`, `darkTheme`, `UiMode`, `AppCompatDelegate`, or theme-mode state anywhere.
- No `DataStore`, no `SharedPreferences` usage, and `UserProfileEntity` has no theme column (and DB schema is frozen).
- No settings/preferences screen; the "Plan" tab (`Daily plan`) is only display name + calorie/macro targets.
- Comment in `Theme.kt:55` confirms the design intent: *"NutriTrack always uses its own dark theme, regardless of the system setting."*
- `values/` has no `values-night/` variant.

So "Light and Dark modes" is a **new capability**, not a conversion of an existing toggle. It needs theme-mode state, system-bar handling, and a place for the user to choose — those are decisions for you in Phase 2 (see end of report).

---

## 3. Screen-by-Screen UI Inventory

### 3.1 Navigation chrome

| Component | File | Description |
|---|---|---|
| `NutriTrackNavHost` | `ui/navigation/NutriTrackNavHost.kt` (340 lines) | `Scaffold` + `NavHost`, start destination `home`. Bottom bar shown only on the 5 top-level destinations; hidden via `AnimatedVisibility` on Search and Portion |
| `NutriBottomBar` | same file, lines 268–340 | Custom floating card (not M3 `NavigationBar`): `RoundedCornerShape(26.dp)`, `Pine` fill, `HairlineStrong` 1dp border, horizontal 16dp / vertical 10dp outer padding, `navigationBarsPadding()`. Five items: Home, Diary, Scan, Weight, Plan. Selected item: `Leaf` tint + `Leaf.copy(alpha=0.12f)` rounded(18dp) background. Scan item uses a 28dp `Leaf` circle disc. Colors are hardcoded tokens, not `colorScheme` |

**Routes**

| Route | Type | Arguments |
|---|---|---|
| `home`, `diary`, `scan`, `weight`, `plan` | Top-level tabs | — |
| `search?meal={meal}&date={date}&origin={origin}&q={q}` | Pushed (bar hidden) | meal name, epoch day, origin (`tab`/`scan`), initial query |
| `portion?foodId={foodId}&logId={logId}&meal={meal}&date={date}&origin={origin}` | Pushed (bar hidden) | food id, optional log id for edit, meal, epoch day, origin |

Navigation options (`popUpTo` start destination with `saveState`/`restoreState`, `launchSingleTop`) and post-save return logic in `PortionScreen` callback are behavior that must stay intact.

### 3.2 Reusable Compose components (`ui/components/Components.kt`, 344 lines)

| Component | Lines | Purpose | Styling coupling |
|---|---|---|---|
| `AppCard` | 69–94 | Rounded card with 1dp border, optional click | Defaults to `surfaceContainer`/`outlineVariant` but callers often pass tokens; corner radius 24dp param |
| `MacroProgressBar` | 97–119 | Canvas pill progress bar | Uses passed `color`; track = `color.copy(alpha=0.16f)` |
| `ChoiceChip` | 122–146 | Selectable pill for categories/diet/meals/grams | Uses `colorScheme.primary/surfaceContainerHigh` — one of the few M3-scheme-aware components |
| `categoryColor(category)` | 148–168 | Maps 18 food categories to colors | Non-composable; **13 inline `Color(0x...)` literals** |
| `CategoryTile` | 171–195 | Monogram tile with category tint | Uses `categoryColor()`; 0.16 alpha fill + 0.28 alpha border |
| `StatusPill` | 197–215 | Small tinted pill | Caller color, 0.14 alpha fill |
| `SectionHeader` | 217–231 | Title row with optional trailing slot | Hardcoded `Parchment` title |
| `EmptyState` | 233–273 | Icon circle + title + message + optional action | Hardcoded `PineHigh`, `Leaf`, `Parchment`, `Sage` |
| `nutriFieldColors()` | 276–307 | Shared `OutlinedTextFieldDefaults.colors(...)` for all forms | Hardcoded `Parchment`, `Sage`, `Moss`, `Leaf`, `Hairline`, `Coral`, `Pine` |
| `TopScrim` | 313–328 | Status-bar fade gradient over scrolling content | Default `color = Ink`; callers pass `ScreenTop` |
| `mealColor(meal)` | 330–336 | Accent per meal | Non-composable; `Honey`/`Mint`/`FatViolet`/inline `Color(0xFFFFAE70)` |
| Semantic aliases | 338–344 | `ProteinColor`, `CarbsColor`, `FatColor`, `CardOutline`, `ScreenInk`, `ScreenTop = Color(0xFF0C1B13)` | Static top-level vals; `CardOutline`/`ScreenInk` unused; `ScreenTop` duplicates the gradient top color hardcoded in 4 screens |

**Screen-local reusable composables** (not in `Components.kt`, but repeated/candidate for extraction):

- **Dashboard:** `DashboardHeader`, `EnergyHeroCard`, `EnergyRing` (Canvas), `QuickActionsRow`, `MacroCard`/`MacroRow`, `MealsCard`, `WeightPreviewCard`, `WeightSparkline` (Canvas)
- **Diary:** `DiaryHeader`, `DateArrowButton`, `DiarySummaryCard`, `MacroMiniStat`, `MealSectionCard`, `DiaryEntryRow`
- **Scanner:** `ModelBanner`, `MealPicker`, `PhotoFrame`, `FrameMessage`, `LiveCameraView` (camera pipeline), `CameraPermissionPrompt`, `ResultsSection`, `PredictionRow`, `ViewfinderCorners` (Canvas)
- **Weight:** `LatestWeightCard`, `WeightTrendChart` (Canvas), `WeightHistoryRow`
- **Plan:** `MacroTargetField`, `MacroSplitBar`
- **Portion:** `PortionHeader`, `SelectedFoodCard`, `WeightCard`, `NutritionPreviewCard`, `MacroCell`, `DetailCell`, `MealCard`
- **Search (`SearchComponents.kt`, 423 lines):** `foodSourceColor`, `VegMark`, `SourceBadge`, `FoodRow`, `FoodShelfCard`, `CustomFoodDialog`, `CustomField`, `SearchResultHint`, `per100Summary`
- **Search screen-local:** `SearchHeader`, `FoodShelfRow`, `OnlineSectionHeader`, `OnlineStatusCard`, `OnlineErrorCard`, `NoFilterMatchCard`, `CustomFoodCta`, `SearchDivider`

No component has a `@Preview`. There is no design-system layer beyond `theme/` + `Components.kt`.

### 3.3 Screens

| # | Screen | Route / Tab | Files | Key UI sections | Dark/hardcoded styling notes |
|---|---|---|---|---|---|
| 1 | **Dashboard** | `home` tab | `dashboard/DashboardScreen.kt` (680), `DashboardViewModel.kt` (71) | Loading spinner; `DashboardHeader` (date, greeting + name, 46dp avatar circle → Plan); `EnergyHeroCard` (status pill, `EnergyRing` canvas, remaining/over kcal, % of goal); `QuickActionsRow` (primary "Log {meal}" + outlined "Log weight"); `MacroCard` (protein/carbs/fat bars); `MealsCard` (4 meal rows with initial tile, kcal, add button); `WeightPreviewCard` (latest weight, delta, sparkline) | Vertical gradient `#0C1B13 → background → background`; hero card gradient `#162A1E → Pine → Pine`; `TopScrim(ScreenTop)`; ring uses `Leaf`/`Mint`/`Honey` sweep gradient; sparkline mint fill; 65 palette refs; 4 inline `.sp` sizes |
| 2 | **Diary** | `diary` tab | `diary/DiaryScreen.kt` (476), `DiaryViewModel.kt` (107) | `DiaryHeader` with day arrows + center "return to today"; `DiarySummaryCard` (consumed/target, remaining, progress bar, 3 macro mini-stats, optional fibre/sugar/sodium); 4 `MealSectionCard`s (accent initial tile, Add button, divider, `DiaryEntryRow` with name/grams/source/P-C-F/kcal/delete); empty/loading states; Undo snackbar | Gradient `#0C1B13 → Ink → Ink`; transparent `Scaffold` + `SnackbarHost`; `TopScrim(ScreenTop)`; 38 palette refs |
| 3 | **Scanner** | `scan` tab | `scanner/ScannerScreen.kt` (837), `ScannerViewModel.kt` (153) | Header + long description; `ModelBanner` (ready/unavailable); `MealPicker` (horizontal chips); `PhotoFrame` 3:4 portrait rounded 28dp with states: preview+analyzing overlay, model unavailable, camera permission prompt, camera error, live `PreviewView` (`LiveCameraView` + viewfinder corners + "Live preview" chip + shutter disc + "Tap to capture" chip); Gallery / Retake outlined buttons; `ResultsSection` (error card, "no confident match", "Possible matches" header, low-confidence banner, `PredictionRow` cards with confidence bar, footnote); primary "Confirm food manually" button; privacy footnote | Background `Ink`; frame `#040806`; **four `0xB3000000` black overlays** and white-ish text over camera/photo (correct for image legibility, should stay dark-on-image); 70 palette refs; CameraX + gallery + TFLite wiring lives in this same file |
| 4 | **Weight** | `weight` tab | `weight/WeightScreen.kt` (528), `WeightViewModel.kt` (74) | Header + subtitle; loading card; empty card; `LatestWeightCard` (weight, date, delta, `WeightTrendChart`); "Today's weigh-in / Update today's weight" card with `OutlinedTextField` + validation + save button; History card (count, `WeightHistoryRow`s with divider, delta, delete); footer note | Gradient `#0C1B13 → Ink → Ink`; transparent `Scaffold` + snackbar; `TopScrim(ScreenTop)`; chart uses `Mint`/`Leaf`/`Hairline` + hardcoded `#0E1A13` center dot; 40 palette refs |
| 5 | **Plan** (Daily plan) | `plan` tab | `plan/PlanScreen.kt` (499), `PlanViewModel.kt` (39) | Header + subtitle; loading; Display name card; Calorie target card (field + 5 preset `ChoiceChip`s); Macro targets card (3 fields in a row, `MacroSplitBar`, preview text, "Balance 30 / 40 / 30" outlined button, helper copy); Save plan button (disabled until dirty) + hint; About card (disclaimer) | Gradient `#0C1B13 → Ink → Ink`; transparent `Scaffold` + snackbar; `TopScrim(ScreenTop)`; About card `Color.Transparent` + `Hairline`; 29 palette refs. **Copy issue:** line 422 says *"The scanner shows a live camera preview only and does not identify food"*, which contradicts the implemented on-device classifier |
| 6 | **Search** | pushed, bar hidden | `search/SearchScreen.kt` (615), `search/SearchComponents.kt` (423), `SearchViewModel.kt` (360) | Full-screen `Ink` + `imePadding`; header (back, "Search foods", "Adding to {meal} · day"); search `OutlinedTextField`; two horizontal chip rows (Diet, Categories); LazyColumn: Recently searched shelf, Frequently logged shelf, "Browse all foods" + count + hint, result count, `FoodRow`s, online loading/error/load-more/manual-search/empty states, `NoFilterMatchCard`, `CustomFoodCta`; `CustomFoodDialog` (AlertDialog with 6 fields, validation, save/cancel) | `Ink` background; `TopScrim(ScreenTop)`; `AlertDialog` container `PineHigh`; card borders `Hairline`; `VegMark` hardcoded `#5FD37A`/`#E0675A`; Coral custom-food CTA; 73 palette refs across both files |
| 7 | **Portion** (Add food / Edit entry) | pushed, bar hidden | `portion/PortionScreen.kt` (507), `PortionViewModel.kt` (223) | Loading; "Entry not found" `EmptyState` + Go back; scrollable content: `PortionHeader` (back, title, "day · meal"); `SelectedFoodCard` (tile, name, subtitle, source pill, per-100g line); `WeightCard` ("How much did you have?", gram field, quick chips 50–250 g); `NutritionPreviewCard` (kcal preview, gram pill, 3 macro cells, divider, fibre/sugar/sodium cells, formula note); `MealCard` (4 meal chips); save error; primary save button (spinner/"Saving…" or check + "Add to Meal"/"Save Changes"); footnote | Background `Ink` (no gradient); `TopScrim()` default `Ink`; hardcoded `PineHigh` macro cells; `StatusPill` + `sourceColor()` duplicated from search's `foodSourceColor()`; 44 palette refs; save success shown via Android `Toast` |

---

## 4. Hardcoded Colours and Styling

### 4.1 Scope of the problem

- Outside `ui/theme/`, there are **~416 direct references to palette tokens** (excluding import lines) across 10 UI files:
  - `ScannerScreen.kt` 70, `DashboardScreen.kt` 65, `Components.kt` 51, `PortionScreen.kt` 44, `SearchScreen.kt` 43, `WeightScreen.kt` 40, `DiaryScreen.kt` 38, `PlanScreen.kt` 29, `SearchComponents.kt` 26, `NutriTrackNavHost.kt` 10.
- Only **17 references** use `MaterialTheme.colorScheme` anywhere in the app. The Material theme is largely bypassed; screens import static dark colors directly.
- Because those tokens are top-level `val`s (not `CompositionLocal` or scheme lookups), **none of them can change with light/dark mode as written**.

### 4.2 Colour literals outside `Color.kt`

| File:Line | Literal | Use |
|---|---|---|
| `Components.kt:152–166` | 13 literals (`#86E39B`, `#8CCBFA`, `#9AD7F5`, `#E6C88A`, `#FFAE70`, `#FF9EC4`, `#D9D48A`, `#E0C27A`, `#D8A978`, `#B8C4A8`, `#FF8F6B`, `#F2B84B`, `#C6A7F0`) | `categoryColor()` |
| `Components.kt:335` | `#FFAE70` | Snacks meal accent |
| `Components.kt:344` | `#0C1B13` | `ScreenTop` alias |
| `DashboardScreen.kt:117` | `#0C1B13` | Screen gradient top |
| `DashboardScreen.kt:234` | `#162A1E` | Energy hero gradient top |
| `DiaryScreen.kt:119` | `#0C1B13` | Screen gradient top |
| `WeightScreen.kt:147`, `468` | `#0C1B13`, `#0E1A13` | Screen gradient top; chart dot fill |
| `PlanScreen.kt:189` | `#0C1B13` | Screen gradient top |
| `ScannerScreen.kt:343`, `360`, `377`, `508`, `568` | `#040806`, `0xB3000000` ×4 | Photo frame background; image scrims/chips |
| `SearchComponents.kt:80` | `#5FD37A`, `#E0675A` | Vegetarian / non-vegetarian mark |
| `Theme.kt:19,23,40–44` | 7 literals | Inside `darkColorScheme` |
| `MainActivity.kt:15–16` | `android.graphics.Color.TRANSPARENT` | System bars |
| `res/values/colors.xml:3` | `#FF07100B` | XML window background |
| Launcher vectors | `#3DDC84`, `#33FFFFFF`, `#FFFFFF`, etc. | Default Android robot/grid icon (not app-branded) |

### 4.3 Hardcoded styling beyond colours

- **Shapes:** 54 `RoundedCornerShape(...)` literals across screens/components/nav (values 2.5, 6, 8, 10, 12, 13, 14, 16, 18, 20, 22, 26, 28 dp) instead of using `MaterialTheme.shapes` (`NutriShapes` is essentially unused by screens).
- **Typography:** 50 inline `fontWeight = ...` overrides; 12 inline `fontFeatureSettings = "tnum"`; 4 literal `.sp` overrides in Dashboard; uppercase section labels (`"NUTRITION"`, `"ADD TO"`) hardcoded.
- **Spacing/sizing:** per-screen literal `dp` paddings (mostly 20dp horizontal, 16dp item spacing, 14dp top), button heights 38/42/46/48/52/54/56dp, card radius 24dp by default.
- **Gradients/scrims that assume a near-black canvas:**
  - `Dashboard/Diary/Weight/Plan`: `Brush.verticalGradient(listOf(Color(0xFF0C1B13), Ink, Ink))`
  - `Dashboard` hero: `Brush.linearGradient(listOf(Color(0xFF162A1E), Pine, Pine))`
  - `TopScrim`: `color → color → transparent` vertical fade; passed `ScreenTop` on most screens, defaults to `Ink` on Portion/Scanner.
  - All seven screens compensate for edge-to-edge with `statusBarsPadding()` + scrim; Scaffold `contentWindowInsets = WindowInsets(0,0,0,0)`.
- **Canvas-drawn UI reading fixed palette values:** `EnergyRing` (Dashboard), `WeightSparkline` (Dashboard), `WeightTrendChart` (Weight), `ViewfinderCorners` (Scanner).
- **Material component defaults affected by theme:** `AlertDialog` (hardcoded `PineHigh` container), `SnackbarHost` (uses scheme inverse colors; Diary sits on transparent Scaffold over a gradient), `OutlinedTextField`/`Button`/`TextButton`/`OutlinedButton` (mostly explicit colors). System `Toast` in Portion is OS-themed automatically.
- **Alpha-tint pattern everywhere:** accent at 0.07–0.16 alpha for fills, 0.28–0.3 alpha for borders, with the same accent as text color. Works on dark; on light ivory these pastel accents will need darker "on-container" text tokens for contrast.

---

## 5. Files Requiring Visual Updates

### 5.1 Existing files that must change (16 files, ~5,490 lines)

| Group | File | What changes |
|---|---|---|
| Theme foundation | `ui/theme/Color.kt` | Replace Botanical dark palette with Ivory Minimal **Light + Dark** palettes (raw tokens only) |
| Theme foundation | `ui/theme/Theme.kt` | Add light `lightColorScheme` + dark `darkColorScheme`, theme-mode parameter (Light/Dark/System), shapes, plus a theme-aware extended-color accessor for categories/meals/sources/macros/scrims |
| Theme foundation | `ui/theme/Type.kt` | New Ivory Minimal typography scale/weights/tracking |
| Theme foundation | `MainActivity.kt` | System bar style must follow active light/dark theme instead of fixed `SystemBarStyle.dark`; pass theme mode into `NutriTrackAITheme` |
| Theme foundation | `res/values/colors.xml` | Window background token(s) for light/dark |
| Theme foundation | `res/values/themes.xml` | `windowLightStatusBar`, window background, parent/bar behavior for both modes (likely plus a new `values-night/themes.xml` or runtime switching) |
| Shared shell | `ui/components/Components.kt` | All shared components, `categoryColor`, `mealColor`, `nutriFieldColors`, `TopScrim`, semantic aliases → theme-aware tokens |
| Shared shell | `ui/navigation/NutriTrackNavHost.kt` | `NutriBottomBar` and Scaffold background → theme-aware + new visual language |
| Screen | `ui/screens/dashboard/DashboardScreen.kt` | Full restyle incl. gradient background, hero card, ring, sparkline |
| Screen | `ui/screens/diary/DiaryScreen.kt` | Full restyle incl. gradient, cards, snackbar surface |
| Screen | `ui/screens/scanner/ScannerScreen.kt` | Restyle UI chrome only; **leave CameraX bind/capture, permission flow, gallery picker, and result callbacks untouched**; overlays over camera/photo should remain dark-on-image |
| Screen | `ui/screens/weight/WeightScreen.kt` | Full restyle incl. gradient, cards, chart |
| Screen | `ui/screens/plan/PlanScreen.kt` | Full restyle incl. form cards, split bar, buttons; About copy fix if approved |
| Screen | `ui/screens/search/SearchScreen.kt` | Full restyle incl. header, search field, shelves, online states, CTA |
| Screen | `ui/screens/search/SearchComponents.kt` | `FoodRow`, `FoodShelfCard`, `CustomFoodDialog`, badges, veg mark, hint strip |
| Screen | `ui/screens/portion/PortionScreen.kt` | Full restyle incl. preview cells, cards, primary button |

### 5.2 Files to preserve unchanged (functional core)

- **All 7 ViewModels:** `DashboardViewModel.kt`, `DiaryViewModel.kt`, `PlanViewModel.kt`, `WeightViewModel.kt`, `PortionViewModel.kt`, `ScannerViewModel.kt`, `SearchViewModel.kt`
- `ui/AppViewModelProvider.kt`, `ui/util/Formatters.kt`
- **All of `domain/`** (nutrition calculations, validation, meal types, search)
- **All of `data/`** (Room DB, entities, DAOs, repository, seeds, remote clients)
- **All of `ml/`** and `assets/food_classifier.tflite`, `assets/food_labels.txt`
- `NutriTrackApp.kt`
- `AndroidManifest.xml` (permissions/activity config; theme attribute name can stay the same)
- `build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`, `gradle/libs.versions.toml`, `gradle.properties`
- All existing tests

### 5.3 Likely new files in Phase 2 (for approval, not created now)

- A theme-mode holder / preference helper (e.g., `ui/theme/ThemeMode.kt` or similar) using Android's built-in `SharedPreferences` — **no new dependency, no DB schema change**.
- Possibly `res/values-night/` or color resources for launch/system background.
- Possibly a theme toggle control somewhere in the UI (placement needs your decision; no settings screen exists today).
- Optional, needs separate approval: replacement launcher icon vectors (`res/drawable/ic_launcher_background.xml`, `ic_launcher_foreground.xml`), custom font files under `res/font/` if the design calls for a non-system typeface (asset addition, not a Gradle dependency).

---

## 6. Potential Risks and Dependencies

1. **Static colour tokens block dark/light switching.** ~416 direct references to top-level `val`s must migrate to theme-aware lookups (`MaterialTheme.colorScheme` or a custom `CompositionLocal` palette). Removing or renaming tokens in `Color.kt` will cause compile errors across all 10 UI files unless migrated in controlled order. Keeping old names as static aliases would silently break light mode.
2. **Non-composable colour helpers.** `categoryColor()`, `mealColor()`, `foodSourceColor()`, `sourceColor()` and the `ProteinColor`/`CarbsColor`/`FatColor`/`CardOutline`/`ScreenInk` vals are static. They are called from composables and Canvas code; they need to become theme-aware (keeping the category/meal/source key mappings intact) without changing data-layer constants (`FoodCategories`, `MealType`, `FoodSource`).
3. **Canvas drawing and scrims.** `EnergyRing`, `WeightSparkline`, `WeightTrendChart`, `ViewfinderCorners`, and `TopScrim` read palette values inside draw/gradient code. Compose colours must be resolved outside the `Canvas` lambda (captured as locals), and each screen's scrim must match its new background or content will ghost under the status bar.
4. **System bars and launch theme.** `MainActivity`, `themes.xml`, `colors.xml` are all hardwired dark. In light mode, `SystemBarStyle.dark` (light icons) on an ivory background would be unreadable, and the XML window background causes a dark flash at launch. These must switch together with the Compose theme.
5. **Scanner camera overlays vs. app theme.** Black scrims (`0xB3000000`) and `#040806` frame over the live camera/photo are intentional for legibility regardless of app theme. Restyling should not tokenise those into light-mode colors. CameraX/TFLite/gallery logic shares `ScannerScreen.kt` with the UI — edits must stay confined to presentation code.
6. **Material component fallbacks.** `SnackbarHost`, `AlertDialog`, `OutlinedTextField` defaults, and disabled button states rely on scheme roles (`inverseSurface`, `surfaceContainerHigh`, etc.). The new light and dark schemes must define all M3 roles properly, and Diary's transparent `Scaffold` + parent gradient must be reworked together.
7. **Contrast in light mode.** The current accent-on-accent-tint pattern (alpha 0.08–0.16 fills with matching accent text) and muted `Moss`/`Sage` labels may fail contrast on ivory. Light mode needs distinct "container" and "on-container" tones per accent. Macro/meal/category identity colors also need light/dark variants.
8. **Duplicate colour mapping.** `foodSourceColor()` (`SearchComponents.kt:68`) and `sourceColor()` (`PortionScreen.kt:501`) are identical; category/meal accents are also mirrored in multiple files. Unifying them reduces drift during redesign.
9. **No theme persistence or settings surface.** A Light/Dark toggle needs (a) a preference mechanism that is not Room schema and not a new dependency → `SharedPreferences`, and (b) a UI location. The Plan tab is a profile/targets form, and the bottom dock already has 5 items. Placement and "follow system vs manual only" must be decided before building it.
10. **No custom fonts present.** `Type.kt` only uses `FontFamily.SansSerif`. A distinctive serif/display face for "Ivory Minimal" would require bundling font files or using a downloadable font provider; neither exists today. System fonts keep scope smaller and avoid asset/licensing questions.
11. **No visual test safety net.** There are zero `@Preview`s and zero Compose UI tests. The 77 existing unit tests cover domain logic and remote parsing only. Restyling regressions must be caught by manual QA on a device/emulator (camera, gallery, TFLite, confirm→portion→save, search online/offline, diary undo, weight, plan, dark/light).
12. **No version control.** The directory is not a Git repository (`.git` absent). There is no diff/rollback baseline. Before Phase 2 I recommend you initialise Git and make a local baseline commit (I will not do this without your instruction), or at minimum take a folder backup.
13. **Stale build artifacts.** The existing lint report references `ui/screens/addfood/AddFoodScreen.kt`, which is not in the current source tree — it predates the current code. See Section 8.
14. **Scope creep in visual pass.** `PlanScreen` About copy contradicts the real scanner feature, the launcher icon is the default Android asset, and the app name string has no space (`NutriTrackAI`). These are content/branding decisions outside pure theme tokens and should be explicitly included or excluded.
15. **No dependency changes are available as an escape hatch.** No DataStore, Coil, Hilt, Compose Material 3 Adaptive, or splashscreen library is present; the redesign must be achieved with existing Compose/Material3/Foundation APIs and Android platform APIs only.

---

## 7. Recommended Implementation Sequence (for Phase 2, after approval)

1. **Freeze the design specification.** Agree Ivory Minimal tokens for Light and Dark (surface, surface-container tiers, outline, text primary/secondary/tertiary, accent + container/on-container pairs, macro/category/meal/source accents, scrim/gradient behavior, corner radii, spacing, typography). *The brief names "Ivory Minimal" but supplies no hex/type values, so I will not invent them unilaterally.*
2. **Decide theme-mode behavior.** Light/Dark/System? Default? Where does the user change it (e.g., Plan tab header/profile section or Dashboard avatar)? Confirm `SharedPreferences` persistence is acceptable given the no-new-dependency and no-schema-change constraints.
3. **Build the theme foundation first.** Rework `Color.kt`, `Theme.kt`, `Type.kt`; add theme-aware palette access (Material scheme + extended colours for macro/category/meal/source/scrims); wire `MainActivity` system bars and XML window theme. Compile check.
4. **Migrate the shared shell.** `Components.kt` (cards, chips, pills, fields, scrim, empty state, colour helpers) and `NutriBottomBar`/`NavHost`. Compile + quick run check.
5. **Restyle top-level tab screens one at a time** with a build check after each: Dashboard → Diary → Plan → Weight. Preserve all copy, state branches, and callbacks at this stage (copy corrections separately approved).
6. **Restyle Scanner UI only.** Touch only presentation blocks in `ScannerScreen.kt`; diff-review to confirm CameraX binding, `ImageCapture`, permission launcher, `PickVisualMedia`, and TFLite result handlers are unchanged; keep camera overlays dark.
7. **Restyle Search → Portion.** `SearchComponents.kt` + `SearchScreen.kt`, then `PortionScreen.kt`. Unify duplicated source-colour mapping.
8. **Add the theme switch control and persistence** (if approved) and verify system-bar/launch-theme behavior in both modes, including cold start.
9. **Polish and optional scope items** (only if approved): Plan About copy correction, launcher icon, optional font assets, gradient/scrim simplification.
10. **Verification.** With your approval to run Gradle (it writes build outputs only): `.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` from the project root, then manual QA on emulator/device for every flow listed in risk #11 in both Light and Dark, API 26+ if possible. Existing 77 unit tests should remain green with no edits to domain/data tests.

---

## 8. Build Configuration and Existing Build Status

**Can it be checked without modifying files?** Not a fresh build — any Gradle invocation writes to `.gradle/`, `build/`, and `app/build/`. I did **not** run Gradle. Instead I inspected existing artifacts already in `app/build/`:

| Artifact | Result | Date |
|---|---|---|
| `app/build/outputs/apk/debug/app-debug.apk` | Exists, **61,115,102 bytes** | Built 29-12-2026 16:17 local |
| `app/build/test-results/testDebugUnitTest/*.xml` | **77 tests, 0 failures, 0 errors, 0 skipped** across 9 suites (ExampleUnitTest 1, SeedFoods 9, NutritionCalculator 19, MealType 3, InputValidation 11, FoodSearch 13, UsdaFoodClient 9, OpenFoodFactsClient 6, ExternalFoodSearchService 6) | Run 29-12-2026 ~10:46 UTC |
| `app/build/reports/lint-results-debug.xml` | **8 issues: 7 warnings, 1 hint, 0 errors**. Warnings: `RedundantLabel` (manifest), `AndroidGradlePluginVersion`, `NewerVersionAvailable` (Kotlin Compose plugin), 4× `GradleDependency`. Hint: `AutoboxingStateCreation` in `ui/screens/addfood/AddFoodScreen.kt` | 29-12-2026 15:24 local |

**Caveats:**
- These artifacts are 3 days old relative to today (1 Jan 2027) and are not proof that the current working tree compiles.
- The lint report references `ui/screens/addfood/AddFoodScreen.kt`, which is **not present** in the current source tree, so the lint report is confirmed stale.
- No live compile/test/build was run in Phase 1. Current build status should be treated as **"last recorded build green (29 Dec 2026); not re-verified."**

**Gradle/config observations relevant to the redesign:** `org.gradle.configuration-cache=true`; release has `optimization { enable = false }`; `androidResources { noCompress += "tflite" }`; BuildConfig field `USDA_API_KEY` defaults to `DEMO_KEY`; `testOptions.unitTests.isIncludeAndroidResources = false`; no Compose compiler metrics/reports configured; no lint baseline. No dependency or build-script changes are needed for a pure Compose theme redesign.

---

## Decisions Needed From You Before Phase 2

1. **Ivory Minimal token source:** do you have exact palette/typography specs, or should I propose a Light + Dark token set for your approval first?
2. **Theme mode behavior & placement:** Light/Dark/System? Where should the user switch it (Plan tab, Dashboard avatar menu, or elsewhere)? Is `SharedPreferences` persistence acceptable (no new dependency, no DB schema change)?
3. **Typographies:** system fonts only, or bundle a custom font family (new asset files, no Gradle dependency)?
4. **Out-of-scope confirmations:** keep the Plan "About" scanner copy as-is for now or correct it during restyle? Keep the default launcher icon or include an Ivory Minimal icon replacement?
5. **Verification:** approve running `.\gradlew.bat :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` (writes only build outputs) once implementation starts, and do you want a local Git baseline/backup created first (no remote push)?

Stopping here as requested. No files have been changed; awaiting your approval and answers before any implementation.
