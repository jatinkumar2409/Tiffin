# Tiffin — Project Requirements

## 1. Overview & Technical Constraints
- **App Name:** Tiffin (`com.igurus.tiffin`)
- **Architecture:** Single-module Android application (`:app`)
- **Language & UI:** Kotlin with Jetpack Compose (Material 3)
- **Minimum SDK:** API 24 (Android 7.0)
  - *Note:* Since `minSdk = 24`, any date formatting for the 24-hour billing date must be API-24 safe (e.g., `Calendar` + `SimpleDateFormat`, or core library desugaring if using `java.time`).
- **Backend:** None. All kitchen and menu data must be bundled as a **local JSON resource** (`app/src/main/res/raw/kitchens.json`) authored in the project, containing **12 kitchens**.

---

## 2. Screens & Core User Flows

### Screen 1: Kitchens List ("Kitchens near you")
- Loads the 12 kitchens from the local JSON asset.
- Each kitchen item must display:
  - **Name**
  - **Cuisine**
  - **Price per tiffin** (e.g., ₹)
  - **Veg / Non-Veg** indicator
  - **Rating**
- **UI States (Real, Resolvable States — Not an Infinite Spinner):**
  - **Loading:** Brief/realistic loading state while reading and parsing the local JSON asset.
  - **Content:** Scrollable list of kitchens with navigation to the Detail screen on tap.
  - **Empty:** Reachable empty state (e.g., via search/veg filter yielding zero matches, or empty dataset handling) with a clear message and action to reset/reload.
  - **Error:** Reachable error state (e.g., malformed/missing asset or simulated load failure toggle/retry) with a clear error message and a working **Retry** action.

### Screen 2: Kitchen Detail
- Displays the selected kitchen's summary information.
- Displays the kitchen's **weekly menu** (day-by-day meals for the week).
- Includes a **"Subscribe"** button:
  - If not yet paid, tapping **"Subscribe"** opens the **Paywall** screen.
  - Once paid, the paywall must not be shown again (button reflects active/subscribed state).

### Screen 3: Paywall
- **Open Triggers:**
  1. Automatically opens on the **3rd app launch** (if not already paid).
  2. Opens on **any "Subscribe" tap** from the Detail screen (if not already paid).
- **Required Copy (In Words):**
  - Must explicitly state, **in words**, that **₹1 is charged now** and **₹249 is charged on a named date 24 hours later** (dynamically formatted with the actual calendar date 24 hours from now, e.g., *"₹1 is charged now and ₹249 will be charged on December 25, 2026"*).
- **Simulated Purchase & Persistence:**
  - No payment SDK integration.
  - Provide a fake purchase / continue-to-pay CTA that marks the user as **"paid"**.
  - Persist the user's payment/subscription state locally in a **Room database** so that once paid, the paywall is **never shown again** (neither on future launches nor on Subscribe taps).

---

## 3. State Survival & Lifecycle Requirements
- **Configuration Changes (Rotation):** Current screen, selected kitchen, scroll/filter state, and paywall state must survive screen rotation cleanly.
- **Process Death:** Navigation destination, selected kitchen ID, and transient UI state must restore accurately after system-initiated process death (`SavedStateHandle` / `rememberSaveable`).
- **Force-Stop & Reopen:**
  - User payment/subscription states must be persisted in a **Room database** (including `"paid"` status and related payment/subscription metadata) so they reliably survive force-stopping and relaunching the app.
  - App launch count (for the 3rd-launch paywall trigger) must also be durably persisted locally (via Room or `SharedPreferences`/`DataStore`).
  - *Reinstall Note:* Configure Android Auto Backup rules (`backup_rules.xml` / `data_extraction_rules.xml`) to include the Room database files where applicable.

---

## 4. Analytics (`analytics.kt`)
- Include an `analytics.kt` file defining:
  - A **single analytics interface**
  - A **Logcat implementation**
- Instrument and call it at the **4 most meaningful moments** in the user journey, with clear event names/properties so reviewers can inspect which 4 moments were chosen directly from `analytics.kt` and its call sites (for example: list loaded/viewed, kitchen detail viewed, paywall shown with trigger source, and fake purchase completed).

---

## 5. Verification Checklist
- [ ] Single `:app` module, Kotlin, Jetpack Compose, `minSdk = 24`.
- [ ] Local JSON asset bundled with 12 kitchens and weekly menus.
- [ ] List screen shows name, cuisine, price per tiffin, veg/non-veg, and rating.
- [ ] List screen demonstrates real Loading, Empty, and Error states (with working Retry).
- [ ] Detail screen shows weekly menu and Subscribe button.
- [ ] Launch 1 & 2 open normally; Launch 3 automatically opens the Paywall (when unpaid).
- [ ] Tapping Subscribe opens the Paywall (when unpaid).
- [ ] Paywall explicitly states in words that ₹1 is charged now and ₹249 on a named date 24 hours later.
- [ ] Completing fake purchase persists `"paid"` / payment state in Room database; Paywall never reappears on subsequent launches or Subscribe taps.
- [ ] Rotation, process death, and force-stop + reopen preserve expected UI and persisted Room/local state.
- [ ] `analytics.kt` contains 1 interface + 1 Logcat implementation, invoked at 4 deliberate moments.
