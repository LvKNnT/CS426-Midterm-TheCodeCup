# The Code Cup — Midterm Project TODO

CS426 Mobile Device Application Development. Coffee-shop ordering app.
**Deadline: July 29th** (8 days from today, 2026-07-21).

Stack: Native Android · Kotlin 2.2.10 · Jetpack Compose · Material3 (Compose BOM 2026.02.01) · minSdk 26 / targetSdk 36.

Scoring is `Min(150, sum of features)` + Code Quality/Report/Demo (±10). The `User-Defined Features` line is worth **50 points** — that's a third of the cap, so budget real time for polish and extras, not just the required screens.

---

## Phase 0 — Project setup & foundations

- [x] Add dependencies to `gradle/libs.versions.toml` + `app/build.gradle.kts`:
  - [x] `androidx.navigation:navigation-compose` (multi-screen nav)
  - [x] `androidx.lifecycle:lifecycle-viewmodel-compose` (state management)
  - [x] `androidx.datastore:datastore-preferences` (persistence)
  - [x] `androidx.compose.material:material-icons-extended` (icons for nav/edit/etc.)
  - [x] `kotlinx-serialization-json` (model persistence to DataStore)
  - [x] Skipped Coil — coffee "photos" are drawn as tinted vector art (`CoffeeArt.kt`) instead of sourcing image assets.
- [x] Package structure under `com.LvKNnT.thecodecup`: `ui/screens/`, `ui/components/`, `ui/theme/`, `data/model/`, `data/repository/`, `viewmodel/`, `navigation/`
- [x] Theme: navy/cream/gold palette + full dark scheme, `CoffeeShapes.kt` for consistent corner radii across the app.
- [x] Replaced the `Greeting` template in `MainActivity.kt` with the nav host root.

## Phase 1 — Data models & state architecture

- [x] `Coffee` model + static `CoffeeCatalog` (6 drinks).
- [x] `CartItem` model (shot/style/size/ice enums, computed unit/total price).
- [x] `Order` model (items, timestamp, address, total, points, `OrderStatus`).
- [x] `UserProfile` + `UserPreferences` (favorites, theme mode, onboarding flag) models.
- [x] `RewardsState` + `RewardHistoryEntry` + `RedeemableReward`/`RedeemableCatalog`.
- [x] `AppViewModel` exposing cart/orders/profile/rewards/preferences as `StateFlow`.
- [x] `AppRepository` — DataStore Preferences, JSON-serialized. Mutations go through **atomic `edit{}` transforms** (`updateCart`/`updateOrders`/`updateRewards`/`updatePreferences`), not read-cached-value-then-write — fixes a real race condition found during testing (see Bugs below).

## Phase 2 — Navigation

- [x] `NavHost` with routes: Onboarding, Home, Details/{coffeeId}, Cart, OrderSuccess, MyOrders, Rewards, Redeem, Profile.
- [x] Bottom nav (Home / Rewards / Orders), centralized `SnackbarHost`, slide+fade screen transitions.
- [x] Back navigation handling throughout.

## Phase 3 — Screens (mapped to grading points) — all done

- [x] **Home — 15 pts**: header, bottom nav, loyalty card, coffee grid → Details. Plus search, favorites filter, cart badge (user-defined additions).
- [x] **Details — 13 pts**: shot/style/size/ice customization, Add to Cart → persists + navigates, cart-preview bottom sheet, live price total, back → Home.
- [x] **My Cart — 15 pts**: item list w/ customization summary, aggregate total, swipe-left to remove, Checkout → Order Success.
- [x] **Order Success — 2 pts**: confirmation UI, "Track My Order" → My Orders.
- [x] **My Orders — 7 pts**: On going/History tabs, tap to complete → awards stamp + points, status badges.
- [x] **Rewards — 12 pts**: stamp += 1/order (capped 8), tap full card to reset, points at 4/$ (matches mockup), history list.
- [x] **Redeem — 3 pts**: lists `RedeemableCatalog`, decrements points, blocks + message if insufficient.
- [x] **Profile — 6 pts**: avatar header, per-field inline edit, save confirmation.

## Phase 4 — General application requirements

- [x] **State & Lifecycle Management (12)**: `AppViewModel` retained via Activity `ViewModelStore` across rotation; `rememberSaveable` for transient UI state; `MainActivity` overrides `onPause`/`onResume`/`onStop` (logged).x
- [x] **Data Persistence & Initialization (6)**: DataStore persists on every mutation (now atomic); `seedIfNeeded()` seeds defaults on first launch only.
- [x] **User-Defined Features (50)** — all implemented:
  - [x] Search coffees by name/description on Home
  - [x] Favorites (heart toggle per coffee, filter chip to show favorites-only)
  - [x] Snackbar feedback across every mutating action (add to cart, remove, checkout, order received, redeem, profile save, loyalty reset)
  - [x] Dark mode toggle (System/Light/Dark segmented control in Profile → Appearance)
  - [x] Onboarding carousel (3-page `HorizontalPager`, first-launch only, skippable)
  - [x] Screen transition animations (slide + fade on the NavHost)
  - [x] Empty-state illustrations (`EmptyState` component — empty cart, no orders, no search results)

### Additional user-defined features (buffer & polish)

The 7 above already cover the 50-pt line, but that line caps low relative to its weight — extra, *demoable* features are cheap insurance and give the report/demo more to show. Ordered roughly quick-win → bigger. Effort: **S** ≈ <1h, **M** ≈ 1–3h, **L** ≈ half-day.

- [x] **In-cart quantity stepper (S)** — wire the already-existing but unused `AppViewModel.updateCartItemQuantity` into `CartScreen`: −/＋ buttons on each row so users adjust quantity without deleting and re-adding. The VM plumbing and persistence are done; this is pure UI. *Quick win with real value.*
- [x] **Reorder from history (S)** — a "Reorder" button on each `OrderStatus.HISTORY` row in `MyOrdersScreen` that pushes that order's `items` back into the cart via `addToCart` and navigates to Cart. Uses only existing state; no model changes.
- [x] **Order detail / receipt screen (M)** — tap any order in `MyOrdersScreen` → a detail route showing itemized lines, customizations, subtotal, points earned, address, and timestamp. New read-only screen + one nav route; reuses the existing `Order`/`CartItem` data. Pairs naturally with Reorder.
- [x] **Points-to-earn preview in Cart (S)** — show "You'll earn N points" on the checkout bar, computed as `(total * POINTS_PER_DOLLAR).toInt()` (same formula `checkout()` uses). Ties the ordering flow to the rewards loop visually.
- [x] **Per-item special instructions (M)** — optional free-text note field on `DetailsScreen` (e.g. "extra hot, oat milk"), stored on `CartItem` (add a `note: String = ""` field — it's `@Serializable`, so it persists for free) and surfaced in Cart + the receipt. Shows off model evolution + persistence.
- [x] **Time-of-day greeting on Home (S)** — "Good morning/afternoon/evening, {name}" using `profile.name` + local time. Tiny personalization touch; no new state.
- [x] **Haptic feedback on key actions (S)** — light `HapticFeedback` pulse on add-to-cart, checkout, and order-complete. One-line-per-callsite polish that reads well in a live demo.

### Requested features — this round (priority)

Explicitly requested; implement these first. Effort tags as above.

- [x] **Loyalty card detail screen (M)** — clicking the loyalty card currently *instantly resets it* (`RewardsScreen` line 66, `onClick` → `resetLoyaltyCard()`), which is easy to trigger by accident. Replace that with navigation to a new **Loyalty detail** screen (`Routes.LOYALTY`) showing the stamp grid, stamps-earned / stamps-to-go, and total points. When `stamps >= MAX_STAMPS`, show a **congratulations** state + an explicit "Redeem free coffee" button (which is what actually calls `resetLoyaltyCard()` now). Reuses `RewardsState`; no model change.
- [x] **Loyalty free-coffee picker → Cart at $0 (M)** — from the loyalty detail screen's congratulations state, instead of a bare reset, let the user **choose which drink** to claim (a picker over `CoffeeCatalog`) and drop it into **My Cart priced at $0**, mirroring the My-Points flow. Requires a "free item" concept on `CartItem` — add `val redeemed: Boolean = false` (it's `@Serializable`, persists free) and make `unitPrice`/`totalPrice` return `0.0` when `redeemed`. Then reset the card. *Depends on the free-item model change shared with the next item.*
- [x] **Redeem coffee → add to Cart at $0 instead of just a toast (M)** — today `RedeemScreen`'s `onRedeem` only decrements points and shows a snackbar. Change it to also `addToCart` the redeemed drink as a `redeemed = true` (i.e. $0) `CartItem`, so redemptions actually flow through checkout like the mockup implies. Uses the same `CartItem.redeemed` flag as the loyalty picker above — build that flag once, both features consume it.
- [x] **Order detail screen — tap ongoing/history order (M)** — tap any row in `MyOrdersScreen` → a detail route (`Routes.ORDER_DETAIL/{orderId}`) showing itemized lines, per-item customizations, subtotal, points earned, address, and timestamp. New read-only screen + one nav route; reuses existing `Order`/`CartItem`. **Note:** this replaces the whole-card `onClick = onComplete` behavior — completing an ongoing order moves to the green-check button below, freeing the card tap for "view details."
- [x] **Choose address at checkout (M)** — `checkout()` currently hardcodes `profile.value.address` into the `Order`. Add a checkout step/sheet in `CartScreen` letting the user keep the default address or type a one-off delivery address; thread it through as `checkout(address: String)`. `Order.address` already exists, so only the write path changes.
- [x] **Phone-number login on the splash screen (M)** — fold login **into the splash screen itself** rather than a separate route: after the branded splash (see below), if not yet logged in, show a **phone-number-only** login field (no password/OTP/backend for this project — enter phone → Continue). On submit, save the number to `UserProfile.phone` and flip a new `isLoggedIn: Boolean = false` flag in `UserPreferences` (same gating pattern as `hasCompletedOnboarding`). Gate the flow in `AppNavHost`: while `!isReady` show the splash; once ready, if `!isLoggedIn` stay on the splash/login step, else pick `startDestination` (Onboarding → Home) as today. Validate the number is non-empty / roughly phone-shaped before enabling Continue.
- [x] **Avatar image picker (M)** — let the user set a profile photo on `ProfileScreen`. Use the Android Photo Picker (`ActivityResultContracts.PickVisualMedia`, no storage permission needed), persist the returned `content://` URI as `avatarUri: String? = null` on `UserProfile`, and render it in the avatar circle. **Caveat:** Coil was deliberately skipped (Phase 0), so either (a) add Coil now just for this, or (b) decode the URI to a `Bitmap` via `ImageDecoder` and show with `Image(bitmap)`. Persist a URI you retain read access to (take a persistable permission).
- [x] **Branded loading / splash screen (S–M)** — there's already a minimal ready-gate (`AppNavHost` lines 50–58: a bare `CircularProgressIndicator` on `CoffeeNavy` while DataStore loads). Upgrade it to a branded splash (logo + "The Code Cup" wordmark), and optionally adopt the Android 12 `core-splashscreen` API for the cold-start window so it looks intentional rather than like a spinner. **This splash is also where the phone-number login lives** (above) once the initial load finishes.
- [x] **English / Vietnamese language toggle (L)** — a language button in the Home top-right `Row`, next to the existing Profile `RoundIconButton` (`HomeScreen` ~line 127), that switches the whole app between English and Vietnamese. **Scope warning — this is the biggest item here:** almost every UI string is currently hardcoded in Kotlin (`strings.xml` holds only `app_name`), so the real work is *externalizing all user-facing strings* to `res/values/strings.xml` + adding a `res/values-vi/strings.xml` translation, then switching locale at runtime. Use the per-app language API — `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("vi"|"en"))` (needs `androidx.appcompat`, and `autoStoreLocales`/an `AndroidManifest` locales config so the choice persists) — and reflect the current language on the toggle (e.g. "EN"/"VI" pill or a small flag). Consider doing the string extraction as its own pass; the toggle button itself is trivial once strings are resource-backed.
- [x] **App launcher icon (S)** — done: the adaptive icon foreground (`ic_launcher_foreground.xml`) is already a coffee-cup mark over the navy background layer (`ic_launcher_background.xml`, `#324A59`). Vector foreground + solid branded background; no new deps.

### Bug fixes / UX polish — this round

- [x] **Kill the large blank gap above the Rewards / My Orders (etc.) titles** — root cause: the outer `Scaffold` in `AppNavHost` applies its `innerPadding` (which *includes the status-bar top inset*) to the `NavHost`, and each screen's own inner `Scaffold` + `TopAppBar` applies the status-bar inset **again** → the top inset is doubled, leaving a tall empty band above every title. Fix once at the boundary: give the inner `Scaffold`s `contentWindowInsets = WindowInsets(0)` (or strip the top from the outer `innerPadding`) so the inset is consumed exactly once. Affects Rewards, My Orders, and any other screen with its own top bar.
- [x] **Cart: swipe to *reveal* a ✕ remove button (not swipe-to-dismiss)** — today `CartScreen`'s `SwipeToDismissBox` deletes the item the moment the swipe passes the threshold (one gesture = gone, easy to trigger by accident). Change it to a swipe-to-reveal pattern: swiping the row left slides it aside to expose a ✕ / delete button underneath, and **removal only happens when the user taps that button** (`viewModel.removeCartItem(item.id)`). So the ✕ is hidden until you swipe — not shown from the start — and the swipe itself never deletes; it just reveals the confirm action. Implement with an anchored/offset row (e.g. `anchoredDraggable`, or keep `SwipeToDismissBox` but make `confirmValueChange` return `false` and render the tappable button as the revealed background instead of auto-removing).
- [x] **My Orders (ongoing): explicit green ✓ complete button** — pair with the order-detail feature: change `OrderRow` so the card tap opens details (above) and a dedicated green check (`Icons.Filled.CheckCircle`, `CoffeeSuccess`) `IconButton` is what marks the order received via `completeOrder(order.id)`. Replaces today's "tap the whole card to complete" + the "Tap to mark as received" hint.
- [x] **Merge identical cart items** — `addToCart` currently always appends, so adding the same drink twice makes two rows. Change it (in `AppViewModel.addToCart` or the repo transform) to detect an existing line with identical attributes — `coffeeId`, `shot`, `style`, `size`, `ice`, and `note`/`redeemed` if added — and bump that line's `quantity` instead of appending. Keeps the cart clean and makes the quantity stepper feel consistent.

> Suggested order for the remaining days: land the **`CartItem.redeemed` flag once** (unblocks both redeem-to-cart features), the **address-at-checkout** and **order-detail** changes, then the four **fixes** (they're small and very visible in a demo), then Splash+phone-login / Avatar / Icon as polish. Treat the **English/Vietnamese toggle** as its own dedicated pass — the string-extraction work is large and best not interleaved with feature changes; do it last or in parallel by someone else. The buffer items above (quantity stepper, reorder, greeting, haptics) fill any leftover time.

### Follow-up changes & fixes (post-review polish)

Refinements made after the features above landed, driven by on-device review:

- [x] **Default cup size is Small** — `CartItem.size` and the Details selector default to `CupSize.SMALL` (0.0 delta) so a default drink's price matches the base price shown on the Home grid (Medium +$0.50, Large +$1.00 remain upcharges). Unit tests in `CartItemTest` updated to match (Small = baseline, added a Medium-upcharge test).
- [x] **Checkout bottom sheet shape** — the app theme sets `extraLarge = RoundedCornerShape(percent = 50)` (stadium pill for CTA buttons), and `ModalBottomSheet` uses `shapes.extraLarge` as its default shape and clips content to it → the sheet rendered as a giant arc that cut off the "Checkout" title. Fixed by passing an explicit `shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)` to the checkout sheet and the Details cart-preview sheet (also `skipPartiallyExpanded = true`).
- [x] **Green Tea Latte photo** — wired the added `matcha_latte.png` into `CoffeeCatalog` (was tinted vector art before).
- [x] **Language toggle spacing** — the Home EN/VI toggle got a right margin so it no longer sits flush against the cart icon.
- [x] **Ongoing order confirm = swipe-to-reveal** — extracted the cart's swipe-to-reveal into a shared `SwipeToRevealRow` component; ongoing order cards now open detail on tap and reveal a green ✓ confirm button on swipe-left (tap to mark received). Replaces the inline check button. History rows keep the Reorder action.
- [x] **Points redemption → congratulations + history (not cart)** — `redeemReward` no longer drops a $0 cart item; it logs the drink straight into rewards history as a *collected* `RewardHistoryEntry(redeemed = true)` (shown with a redeem icon, "Redeemed" label, and `-<cost> Pts`), and the Redeem screen routes to a new `CongratulationScreen` (`redeem_success/{coffeeId}`).
- [x] **Dark mode: text legibility** — `CoffeeNavyText`/`CoffeeCaption` are now theme-aware (`onSurface`/`onSurfaceVariant`); a new `CoffeeAccent` lightens navy icon/emphasis tints in dark mode. Raw ink kept as `CoffeeInk` for the light color scheme.
- [x] **Dark mode: Onboarding** — the onboarding screen no longer hardcodes the light cream background + navy; it falls back to the themed dark background and theme-aware accent/onBackground text when dark (previously broke when the system was already dark).
- [x] **Loyalty stat tiles aligned** — the Earned / To-go / Points tiles now share one value+label layout at equal height (`IntrinsicSize.Min` + `fillMaxHeight`) instead of mismatched single-line vs. two-line content.
- [x] **Free coffee is customizable + quantity-locked** — claiming the loyalty free coffee now routes through the Details screen in a `redeem` mode (customize shot/style/size/ice/note, price shows FREE) via `AppViewModel.claimFreeCoffee`. Free (`redeemed`) items are forced to quantity 1, never merged with other lines, and show no quantity stepper in the cart.
- [x] **Points redemption is also customizable** — the Redeem-with-points drink now routes through the Details screen too (`points` mode) so the user customizes shot/style/size/ice/note before spending points. On redeem it still deducts points, logs a collected `RewardHistoryEntry` (now carrying the chosen `customization`, shown in the rewards history row), and shows the congratulations screen — no cart step. `redeemReward` replaced by `AppViewModel.redeemRewardCustom(coffeeId, customization)`.

### Requested features — Rewards history item breakdown

- [ ] **Rewards history: show multi-item orders like My Orders (M)** — earned entries currently store only the *first* item's name (`completeOrder` in `AppViewModel` sets `coffeeName = order.items.firstOrNull()?.coffeeName`, dropping the rest), so a multi-drink order collapses to one drink in Rewards → *History rewards*. Persist the full breakdown: add a `@Serializable` per-line type (e.g. `RewardLine(coffeeName: String, quantity: Int, points: Int)`) plus `val lines: List<RewardLine> = emptyList()` on `RewardHistoryEntry` — defaulted, so old and redeemed entries still deserialize from DataStore untouched. Populate `lines` in `completeOrder` from `order.items`, then render the collapsed `RewardHistoryRow` like `MyOrdersScreen` does (line 128): `"Flat White +1 more"` when `lines.size > 1`, else the single name. Redeemed (single-drink) entries are unaffected.
- [ ] **Rewards history: tap an order to expand items + per-item points (M)** — make each multi-item earned row in `RewardHistoryRow` tappable to reveal an itemized breakdown beneath the header, one line per drink with its own points. Depends on the `lines` field above. Example:
  ```
  Flat White +1 more          ← collapsed (tap to expand)
    • Flat White     +14 Pts
    • Americano      +12 Pts  ← expanded
  ```
  Per-item points = `(item.totalPrice * POINTS_PER_DOLLAR).toInt()` (the same rate `checkout()`/`completeOrder` use). **Rounding caveat:** the per-item points may not sum *exactly* to the entry's stored total — reconcile by putting any remainder on the last line, or keep the stored total as the header figure and show the per-line values only as the breakdown. Hold expanded/collapsed state per row with `rememberSaveable`; single-drink and redeemed entries stay non-expandable.

## Phase 5 — Quality, submission & deliverables (±10 pts)

- [x] Manual device testing on Pixel 8 Pro emulator via adb — full flow driven end-to-end, screenshotted, and verified (see Bugs found below).
- [x] Rotation test: customized Details screen (qty 3, double shot, iced, L, no ice) survived portrait→landscape→portrait with all fields intact.
- [x] Process-death test: force-stopped the app with a 3-item cart, relaunched cold — cart, dark-mode setting, and all DataStore-backed data survived intact.
- [x] Clean code pass: removed leftover template `colors.xml` (unused default purple/teal colors from the AS project generator); confirmed no TODO/FIXME markers or unused imports; replaced the trivial `ExampleUnitTest` placeholder with 6 real unit tests covering `CartItem` pricing logic (shot/size upcharges, quantity multiplication, customization summary).

---

## Bugs found & fixed during on-device testing

1. **Snackbar overlapped Cart/Details' own bottom bar** — those two screens render their own bottom action bar inside their own `Scaffold`, which the outer `Scaffold`'s `SnackbarHost` didn't know about. Fixed by padding the snackbar above it on those routes.
2. **Bottom-nav "Home" tab intermittently did nothing** — took several rounds to isolate. The actual cause: `navigateToTab`'s early-return guard (`if (route == currentRoute) return`) checked a `currentRoute` value captured from `currentBackStackEntryAsState()` in the enclosing composable's closure; after a couple of tab switches that captured value could fall behind the NavController's real current destination, so the guard wrongly believed we were "already on Home" and silently swallowed the tap. (Two earlier attempts — switching `popUpTo`/`launchSingleTop` options, then adding a `Lifecycle.State.RESUMED` gate — treated symptoms and were reverted; the RESUMED gate in particular made things *worse*, deterministically blocking navigation from certain screens.) Fixed by reading the live route directly from `navController.currentDestination?.route` at the moment of the tap instead of trusting the closure. Verified reliable under repeated single taps, the exact previously-broken multi-hop sequence, and rapid-tap stress sequences (15+ taps at 0.3s intervals).
3. **Race condition losing reward history entries** — `completeOrder`/`redeemReward`/etc. read `StateFlow.value` (a cached snapshot) and wrote back a full replacement object; two mutations close together could lose an update. Fixed by moving the read-modify-write inside DataStore's `edit{}` transaction (reads the true current value from the transaction's own snapshot). Verified: points total and history entry count now stay in sync.

### Status
All 8 screens, the full ordering/rewards loop, and all 7 user-defined features are implemented, wired, and manually tested end-to-end on-device — including finding and fixing 3 real bugs (a layout overlap, a stale-closure navigation bug that took several iterations to properly root-cause, and a data-integrity race condition). Rotation and process-death persistence are both verified on-device. Code quality pass done (dead resource file removed, real unit tests added). Estimated score: `150/150` feature points + demo/report to finish. Remaining work is purely submission packaging: release build, demo video, and the written report (see next section).

## Still needed for submission

- [ ] **Release build** — `Build → Generate Signed Bundle/APK` in Android Studio → `StudentID-app.apk`. Needs your keystore; not something to automate.
- [ ] **Demo video** — screen-record the emulator walking through the golden path (Home → search/favorite → Details → Cart → Checkout → Order Success → My Orders → complete order → Rewards → Redeem → Profile edit → dark mode toggle) → `StudentID-demo.mp4` (or `demo.txt` with a YouTube link).
- [ ] **Report** (`StudentID-report.pdf`) — features, architecture, third-party libraries attribution, user-defined features explanation. Can draft the content on request; you'd export to PDF.
- [ ] Clean temporary build files (`.gradle`, `build/`) before zipping.
- [ ] Package as `StudentID.zip`: `StudentID/source/`, `StudentID-demo.mp4`, `StudentID-app.apk`, `StudentID-report.pdf`.
