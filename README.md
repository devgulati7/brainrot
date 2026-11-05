# Anti-Brainrot — Android Distraction-Free Social Media App

**Anti-Brainrot** is a native Android MVP designed to combat short-form algorithmic addiction (YouTube Shorts, Instagram Reels, Facebook Reels, Snapchat Spotlight) by replacing hyper-engaging native apps with a secure, filtered in-app browser.

---

## 1. Key Capabilities

* **Multi-Platform Filtered Browser**: Supports YouTube, Instagram, Facebook, and Snapchat web interfaces via Android WebView.
* **Algorithmic Short-Form Elimination**:
  * **Route Blocking**: Intercepts `/shorts/`, `/reel/`, `/reels/`, `/spotlight/` routes and presents an informative shield dialog with a 1-tap option to return to feed.
  * **DOM & Shelf Filtering**: Injects scoped CSS and debounced `MutationObserver` rules to strip short-form shelves, bottom navigation items, and carousels without degrading normal videos, feeds, search, or messaging.
  * **SPA Navigation Interception**: Hooks the client-side `history.pushState` and `popstate` to intercept in-page client-side transitions.
* **Distraction App Interception (App Blocking)**:
  * Detects foreground launches of native social apps (`com.google.android.youtube`, `com.instagram.android`, `com.facebook.katana`, `com.snapchat.android`).
  * Utilizes `AccessibilityService` (`AntiBrainrotAccessibilityService`) for real-time foreground detection with explicit user disclosure.
  * Fallback to `UsageStatsManager` for usage aggregation.
  * Displays `BlockingActivity` offering a direct shortcut to the filtered web browser.
* **Focus Sessions & Daily Limits**:
  * Configurable focus sessions (15, 25, 45, 60 minutes) with countdown timers.
  * Configurable daily usage limits per platform.
* **Local-First & Privacy-Focused**:
  * Zero remote telemetry. 100% of statistics and logs remain in local SQLite (Room) and DataStore.
  * Web cookies are preserved across launches (`CookieManager`) so users stay signed in.
  * Clearing statistics **never** deletes login cookies.
  * Strict WebView security: `allowFileAccess = false`, `allowContentAccess = false`, `mixedContentMode = NEVER_ALLOW`, and TLS errors are strictly rejected.

---

## 2. Architecture Overview

Built using modern Native Android best practices:
* **UI**: 100% Jetpack Compose with Material 3 Dark/Light themes
* **Language**: Kotlin 1.8.20 / Coroutines & Flow
* **Data Layer**: Room 2.5.2 (Entities: `PlatformConfig`, `FilterRule`, `FocusSession`, `UsageSession`, `BlockedAttempt`) + DataStore Preferences
* **Browser**: Android WebView + `SafeWebViewClient` + `SafeWebChromeClient` + `WebViewSecurityConfig`
* **Filtering**: `FilterEngine` + Per-platform adapters (`YouTubeAdapter`, `InstagramAdapter`, `FacebookAdapter`, `SnapchatAdapter`)

```
app/src/main/java/com/antibrainrot/app/
├── AntiBrainrotApp.kt
├── MainActivity.kt
├── domain/
│   ├── model/ (Platform, PlatformConfig, FilterRule, FocusSession, UsageSession, BlockedAttempt)
│   └── repository/ (PlatformRepository, FilterRuleRepository, FocusRepository, UsageRepository)
├── data/
│   ├── database/ (Room DB, DAOs, Entities)
│   ├── preferences/ (UserPreferencesDataStore)
│   └── repository/ (Repository Implementations)
├── browser/ (SafeWebViewClient, SafeWebChromeClient, CookieManagerHelper)
├── filtering/
│   ├── FilterEngine.kt
│   ├── PlatformAdapter.kt
│   ├── adapters/ (YouTubeAdapter, InstagramAdapter, FacebookAdapter, SnapchatAdapter)
│   └── scripts/ (FilterScripts, DefaultRules)
├── blocking/ (PermissionManager, BlockingPolicy, AntiBrainrotAccessibilityService)
├── security/ (UrlValidator, WebViewSecurityConfig)
└── ui/ (Dashboard, Browser, Focus, Statistics, Settings, BlockingActivity, Theme)
```

---

## 3. Build & Test Instructions

### Prerequisites
* JDK 17 (or Android Studio bundled JBR)
* Android SDK (API 33)

### Verify Unit Tests (21 automated tests)
```bash
./gradlew testDebugUnitTest
```
Tests cover:
* 20 short-form route test cases + 20 legitimate route test cases per platform
* Domain allowlist validation & external intent scheme blocking
* Daily usage calculations and focus session expiry
* Blocking policy evaluation matrix

### Build Debug APK
```bash
./gradlew assembleDebug
```
The output APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

### Install to Device or Emulator
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
