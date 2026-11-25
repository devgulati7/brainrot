# Anti-Brainrot Verification Evidence Index

This folder contains all primary logs, unit test XML outputs, device database extracts, emulator screenshots, and DOM measurements generated during verification of the Anti-Brainrot application.

---

## Folder Structure

```
verification_evidence/
├── INDEX.md                                  # This file: maps claims and test scenarios to evidence files
├── DECISION_MEMO_PRE_LAUNCH_BLOCKING.md     # Architecture decision memo: Consumer Accessibility vs. Device Owner app suspension
├── technical_feasibility_pre_launch_app_blocking.md # Technical feasibility report on Android pre-launch app blocking capabilities
├── physical_device_multiplatform_verification_report.md # Physical device verification report for YouTube, Facebook & Snapchat on Nothing Phone (1)
├── physical_device_instagram_demo_report.md  # Physical device verification report for Instagram blocking & Matiks flows on Nothing Phone (1)
├── device_evidence/
│   └── physical_device_platforms_verification.json # Structured multi-platform verification results (YouTube, Facebook, Snapchat)
├── instagram_matiks_demo_25s_muted.mp4       # Validated clean muted 25.0s demo video (Flows 1 & 2)
├── instagram_matiks_demo_raw.mp4             # Raw physical screen recording (5.5MB, 28.8s) pulled directly from device
├── demo_frames/                              # 5 key validation frames extracted from demo video
│   ├── 01_native_blocked.png                 # Native Instagram blocked screen with modernized 54dp "Open Matiks" button
│   ├── 02_matiks_from_native.png             # Matiks app launch from native block screen
│   ├── 03_shared_reel_playing.png            # Direct single Reel playing in in-app filtered browser
│   ├── 04_next_reel_blocked.png              # "Reels are blocked" overlay with modernized 54dp "Open Matiks" button
│   ├── 05_matiks_from_browser.png            # Settled Matiks app home dashboard (Challenges, Duels, Arena) from browser block button
│   └── physical_chat_reel/                   # 4 validation frames from physical friend-chat-to-Reel flow
│       ├── 01_shared_reel_playing.png        # Friend-shared Reel playing cleanly inside in-chat modal viewer
│       ├── 02_downward_swipe_blocked.png     # Downward swipe attempt blocked immediately by "Reels are blocked" overlay
│       ├── 03_shared_reel_reopened.png       # Friend-shared Reel re-opened for upward advance test
│       └── 04_upward_advance_blocked.png     # Upward advance swipe attempt blocked immediately by "Reels are blocked" overlay
├── recordings/
│   ├── friend_chat_reel_verification_clean.mp4 # Physical screen recording of friend-chat-to-Reel flow on Nothing Phone (1) (16.4s, zero private messages)
│   ├── physical_youtube_launch_intercept.mp4 # Physical screen recording of official YouTube launch interception (1.45MB, 11.1s, SHA-256: 85D8C997...)
│   ├── physical_snapchat_launch_intercept.mp4# Physical screen recording of official Snapchat launch interception (1.71MB, 11.1s, SHA-256: 4238FC70...)
│   ├── frames_youtube_intercept/             # 56 sampled reference frames (5 fps) from cleaned folder
│   ├── frames_snapchat_intercept/            # 55 sampled reference frames (5 fps) from cleaned folder
│   ├── full_rate_audit/                      # Reproducible full-rate audit covering 100% of decoded video frames
│   │   ├── ffprobe_youtube.json              # Raw ffprobe stream metadata for physical_youtube_launch_intercept.mp4 (707 frames, 63.68 fps)
│   │   ├── ffprobe_snapchat.json             # Raw ffprobe stream metadata for physical_snapchat_launch_intercept.mp4 (630 frames, 56.87 fps)
│   │   ├── full_rate_audit_summary.json      # Structured audit summary: SHA-256 hashes, frame counts, timing distinctions & findings
│   │   ├── youtube_contact_sheet_01.png - 08.png # 8 contact sheets (10x10 tiles, 100 frames/sheet) covering all 707 YouTube frames
│   │   └── snapchat_contact_sheet_01.png - 07.png# 7 contact sheets (10x10 tiles, 100 frames/sheet) covering all 630 Snapchat frames
│   ├── launch_instagram.mp4                  # Emulator launch recording: Instagram fixture (Bright Magenta marker)
│   ├── launch_facebook.mp4                   # Emulator launch recording: Facebook fixture (Bright Cyan marker)
│   ├── launch_snapchat.mp4                   # Emulator launch recording: Snapchat fixture (Bright Yellow marker)
│   └── launch_youtube.mp4                    # Emulator launch recording: YouTube official app
├── gradle_logs/
│   ├── gradle_test_output.log                # Full raw Gradle stdout/stderr for cleanTest testDebugUnitTest (all 81 unit tests)
│   └── gradle_assemble_output.log            # Full raw Gradle stdout/stderr for assembleDebug
├── test_results_xml/                         # 19 JUnit XML result files from app/build/test-results/testDebugUnitTest (110 tests total)
│   ├── TEST-com.antibrainrot.app.blocking.BlockingPolicyMatrixTest.xml
│   ├── TEST-com.antibrainrot.app.blocking.BlockingPolicyTest.xml
│   ├── TEST-com.antibrainrot.app.browser.FilteringBridgeSecurityTest.xml
│   ├── TEST-com.antibrainrot.app.domain.DatabaseSeedingLogicTest.xml
│   ├── TEST-com.antibrainrot.app.domain.DomainModelTest.xml
│   ├── TEST-com.antibrainrot.app.domain.FocusTargetingTest.xml
│   ├── TEST-com.antibrainrot.app.domain.GlobalFilteringLogicTest.xml
│   ├── TEST-com.antibrainrot.app.domain.LifecycleUsageTest.xml
│   ├── TEST-com.antibrainrot.app.domain.LimitBoundaryTest.xml
│   ├── TEST-com.antibrainrot.app.domain.PersistenceAndRecoveryTest.xml
│   ├── TEST-com.antibrainrot.app.domain.PlatformCatalogTest.xml
│   ├── TEST-com.antibrainrot.app.domain.RoomMigrationTest.xml
│   ├── TEST-com.antibrainrot.app.domain.TimeAndLimitsTest.xml
│   ├── TEST-com.antibrainrot.app.filtering.DoubleEncodingTest.xml
│   ├── TEST-com.antibrainrot.app.filtering.FilterEngineTest.xml
│   ├── TEST-com.antibrainrot.app.filtering.InstagramReelGestureFilterTest.xml
│   ├── TEST-com.antibrainrot.app.filtering.RedirectFilterTest.xml
│   ├── TEST-com.antibrainrot.app.security.SecurityAuditTest.xml
│   └── TEST-com.antibrainrot.app.security.UrlValidatorTest.xml
├── screenshots/
│   # Reconciled Native App Blocking Matrix (YouTube Official App - Device-Verified on YouTube Only)
│   ├── screen_matrix_youtube_master_on_focus_on_below_limit.png   # YouTube blocked: Master ON, Focus ON, Below Limit (Usage 19.5m < Limit 60m)
│   ├── screen_matrix_youtube_master_on_focus_on_above_limit.png   # YouTube blocked: Master ON, Focus ON, Above Limit (Usage 19.5m >= Limit 10m)
│   ├── screen_matrix_youtube_master_on_focus_off_below_limit.png  # YouTube blocked: Master ON, Focus OFF, Below Limit (Usage 19.5m < Limit 60m)
│   ├── screen_matrix_youtube_master_on_focus_off_above_limit.png  # YouTube blocked: Master ON, Focus OFF, Above Limit (Usage 19.5m >= Limit 10m)
│   ├── screen_matrix_youtube_master_off_focus_on_above_limit.png  # YouTube accessible: Master OFF, Focus ON, Above Limit (Usage 19.5m >= Limit 10m)
│   ├── screen_matrix_youtube_master_off_focus_off_below_limit.png # YouTube accessible: Master OFF, Focus OFF, Below Limit (Usage 19.5m < Limit 60m)
│   ├── screen_blocking_without_overlay.png                        # YouTube blocked: SYSTEM_ALERT_WINDOW explicitly denied (no overlay permission required)
│   # 4-Platform In-App Browser Short-Form Route Blocking (Clean Web - Device-Verified on All 4 Platforms)
│   ├── screen_clean_web_youtube_route_blocked.png  # YouTube /shorts route intercepted by BlockedRouteShield
│   ├── screen_clean_web_instagram_route_blocked.png# Instagram /reels/ route intercepted by BlockedRouteShield
│   ├── screen_clean_web_facebook_route_blocked.png # Facebook /reel/ route intercepted by BlockedRouteShield
│   ├── screen_clean_web_snapchat_route_blocked.png # Snapchat /spotlight/ route intercepted by BlockedRouteShield
│   ├── screen_clean_web_youtube_opened.png         # Clean web view loaded after tapping "Open Clean Web Version"
│   # 4-Platform Production DOM Filtering Fixtures (Before / After with Preserved Normal Content - Device-Verified on Fixture)
│   ├── screen_youtube_fixture_before.png           # YouTube fixture BEFORE: Shorts shelf visible, normal videos visible
│   ├── screen_youtube_fixture_after.png            # YouTube fixture AFTER: Shorts shelf removed (display:none), normal videos preserved
│   ├── screen_instagram_fixture_before.png         # Instagram fixture BEFORE: Reels card visible, normal photo posts visible
│   ├── screen_instagram_fixture_after.png          # Instagram fixture AFTER: Reels card removed (display:none), normal posts preserved
│   ├── screen_facebook_fixture_before.png          # Facebook fixture BEFORE: Reels tray visible, normal posts visible
│   ├── screen_facebook_fixture_after.png           # Facebook fixture AFTER: Reels tray removed (display:none), normal posts preserved
│   ├── screen_snapchat_fixture_before.png          # Snapchat fixture BEFORE: Spotlight card visible, normal chats preserved
│   ├── screen_snapchat_fixture_after.png           # Snapchat fixture AFTER: Spotlight card removed (display:none), normal chats preserved
│   # Out-of-Scope Supporting Technical Baseline (TikTok)
│   ├── screen_matrix_tiktok_master_on_focus_off_below_limit.png   # Supporting: TikTok blocked with Master ON
│   ├── screen_matrix_tiktok_master_on_focus_on_above_limit.png    # Supporting: TikTok blocked with Master ON
│   ├── screen_matrix_tiktok_master_off_focus_on_above_limit.png   # Supporting: TikTok accessible with Master OFF
│   ├── screen_continuous_block_tiktok.png                         # Supporting: Continuous TikTok foreground block
│   ├── screen_continuous_block_youtube.png                        # Continuous YouTube foreground block (1.01s delay)
│   # Emulator Package-Interception Tests (Test-Only Fixture Apps) & Regression Check
│   ├── screen_fixture_instagram_master_on_blocked.png    # Instagram fixture intercepted: BlockingActivity ("Instagram Blocked")
│   ├── screen_fixture_instagram_master_off_accessible.png # Instagram fixture unblocked: foreground activity accessible
│   ├── screen_fixture_facebook_master_on_blocked.png     # Facebook fixture intercepted: BlockingActivity ("Facebook Blocked")
│   ├── screen_fixture_facebook_master_off_accessible.png  # Facebook fixture unblocked: foreground activity accessible
│   ├── screen_fixture_snapchat_master_on_blocked.png     # Snapchat fixture intercepted: BlockingActivity ("Snapchat Blocked")
│   ├── screen_fixture_snapchat_master_off_accessible.png  # Snapchat fixture unblocked: foreground activity accessible
│   ├── screen_fixture_youtube_master_on_blocked.png      # Regression check: YouTube blocked with Master ON ("YouTube Blocked")
│   ├── screen_fixture_youtube_master_off_accessible.png  # Regression check: YouTube accessible with Master OFF
│   # Blocking-Bypass Resistance Verification Screenshots (Back, Home, Recents, Burst, & Master OFF)
│   ├── screen_bypass_instagram_step1_initial_blocked.png
│   ├── screen_bypass_instagram_step2_back_relaunch_blocked.png
│   ├── screen_bypass_instagram_step3_home_reopen_blocked.png
│   ├── screen_bypass_instagram_step4_recents_return_blocked.png
│   ├── screen_bypass_instagram_step5_rapid_launches_blocked.png
│   ├── screen_bypass_instagram_unblocked_accessible.png
│   ├── screen_bypass_facebook_step1_initial_blocked.png
│   ├── screen_bypass_facebook_step2_back_relaunch_blocked.png
│   ├── screen_bypass_facebook_step3_home_reopen_blocked.png
│   ├── screen_bypass_facebook_step4_recents_return_blocked.png
│   ├── screen_bypass_facebook_step5_rapid_launches_blocked.png
│   ├── screen_bypass_facebook_unblocked_accessible.png
│   ├── screen_bypass_snapchat_step1_initial_blocked.png
│   ├── screen_bypass_snapchat_step2_back_relaunch_blocked.png
│   ├── screen_bypass_snapchat_step3_home_reopen_blocked.png
│   ├── screen_bypass_snapchat_step4_recents_return_blocked.png
│   ├── screen_bypass_snapchat_step5_rapid_launches_blocked.png
│   ├── screen_bypass_snapchat_unblocked_accessible.png
│   ├── screen_bypass_youtube_step1_initial_blocked.png
│   ├── screen_bypass_youtube_step2_back_relaunch_blocked.png
│   ├── screen_bypass_youtube_step3_home_reopen_blocked.png
│   ├── screen_bypass_youtube_step4_recents_return_blocked.png
│   ├── screen_bypass_youtube_step5_rapid_launches_blocked.png
│   ├── screen_bypass_youtube_unblocked_accessible.png
│   # Launch Exposure Verification Screenshots (Cold & Warm Launches)
│   ├── screen_exposure_instagram_iter_1.png        # Instagram cold launch iteration 1: BlockingActivity visible
│   ├── screen_exposure_instagram_iter_10.png       # Instagram warm launch iteration 10: BlockingActivity visible
│   ├── screen_exposure_facebook_iter_1.png         # Facebook cold launch iteration 1: BlockingActivity visible
│   ├── screen_exposure_facebook_iter_10.png        # Facebook warm launch iteration 10: BlockingActivity visible
│   ├── screen_exposure_snapchat_iter_1.png         # Snapchat cold launch iteration 1: BlockingActivity visible
│   ├── screen_exposure_snapchat_iter_10.png        # Snapchat warm launch iteration 10: BlockingActivity visible
│   ├── screen_exposure_youtube_iter_1.png          # YouTube cold launch iteration 1: BlockingActivity visible
│   ├── screen_exposure_youtube_iter_10.png         # YouTube warm launch iteration 10: BlockingActivity visible
│   # Modernized UI Screenshots (Physical Handset: Nothing Phone 1)
│   ├── dashboard.png                               # Modernized Dashboard with Protection Active ("Protection is on", 54dp CTA)
│   ├── dashboard_setup_state.png                   # Baseline Dashboard setup state prior to service binding ("Setup needed")
│   ├── statistics.png                              # Modernized Statistics & Usage Insights screen
│   ├── settings.png                                # Modernized Settings screen with Protection Active ("Protected", "Enabled")
│   ├── focus.png                                   # Modernized Focus Session timer screen
│   ├── permissions.png                             # Modernized Permissions Setup screen
│   ├── browser.png                                 # Modernized In-App Instagram Filtered Browser view
│   ├── native_instagram_blocked.png                # Modernized Native Instagram Block screen (54dp "Open Matiks" CTA)
│   ├── reel_blocked.png                            # Modernized In-App Reel Block Shield (54dp "Open Matiks" CTA)
│   # Physical Multi-Platform Screenshots: YouTube, Facebook, Snapchat (Nothing Phone 1)
│   ├── screen_physical_youtube_blocked.png         # YouTube official app intercepted by BlockingActivity
│   ├── screen_physical_youtube_matiks.png          # Matiks app opened via "Open Matiks" CTA on YouTube blocker
│   ├── screen_physical_youtube_master_off_accessible.png # YouTube official app accessible when Master Switch is OFF
│   ├── screen_physical_youtube_master_on_reblocked.png   # YouTube official app re-blocked when Master Switch is ON
│   ├── screen_physical_youtube_browser_normal.png        # In-app browser loading m.youtube.com with active filtering
│   ├── screen_physical_youtube_browser_shorts_blocked.png# In-app browser /shorts route intercepted by BlockedRouteShield
│   ├── youtube_cold_launch_iter_1.png to youtube_cold_launch_iter_5.png # Five repeated cold-launch attempts on YouTube
│   ├── screen_physical_snapchat_blocked.png        # Snapchat official app intercepted by BlockingActivity
│   ├── screen_physical_snapchat_matiks.png         # Matiks app opened via "Open Matiks" CTA on Snapchat blocker
│   ├── screen_physical_snapchat_master_off_accessible.png# Snapchat official app accessible when Master Switch is OFF
│   ├── screen_physical_snapchat_master_on_reblocked.png  # Snapchat official app re-blocked when Master Switch is ON
│   ├── screen_physical_snapchat_browser_normal.png       # In-app browser loading web.snapchat.com portal
│   ├── screen_physical_snapchat_browser_spotlight_blocked.png # In-app browser /spotlight route intercepted by BlockedRouteShield
│   ├── snapchat_cold_launch_iter_1.png to snapchat_cold_launch_iter_5.png # Five repeated cold-launch attempts on Snapchat
│   # Diagnostic & Legacy Screens
│   ├── screen_a11y_inactive_detected.png           # A11y OFF: Settings detects "Not enabled (Optional)"
│   ├── 01_dashboard.png                            # Initial Dashboard launch
│   ├── 02_statistics.png                           # Statistics screen
│   └── 03_settings.png                             # Settings screen with global toggles
└── device_evidence/
    ├── exposure_and_timing_evidence.json           # Raw timestamp timing reconciliation & frame exposure evidence (40 iterations)
    ├── blocking_bypass_check_evidence.json         # Exhaustive 24-test blocking bypass resistance evidence & logcat
    ├── fixture_package_interception_evidence.json  # Emulator package-interception test evidence for test-only fixtures & YouTube
    ├── native_app_blocking_matrix_evidence.json    # Reconciled device verification matrix with explicit limits & usage
    ├── dom_filtering_all_four_evidence.json        # Structured JSON evidence for all 4 platforms: before/after visibility, hidden counts
    ├── no_overlay_permission_evidence.json         # Structured device evidence confirming BlockingActivity functions without SYSTEM_ALERT_WINDOW
    ├── fixture_package_interception_evidence.json  # Emulator package-interception test evidence for test-only fixtures & YouTube
    ├── continuous_enforcement_evidence.json        # Continuous foreground enforcement benchmarks
    ├── continuous_youtube_logcat.log               # Logcat trace: continuous YouTube foreground monitoring
    ├── native_daily_limit_blocking_evidence.json   # Daily limit launch evaluation results
    ├── daily_limit_blocking_logcat.log             # Android logcat for daily limit launch evaluations
    ├── native_app_blocking_evidence.json           # Focus Mode and toggle blocking verification evidence
    ├── native_app_blocking_logcat.log              # Logcat for Focus Mode and toggle scenarios
    ├── callback_investigation_logcat.log           # WebMessageListener bridge callback logcat
    ├── anti_brainrot_db.sqlite                     # SQLite database extracted from device
    └── logcat_anti_brainrot.log                    # Device logcat showing process events and filtering logs
```

---

## 0. Physical Device Instagram & Matiks Demo Verification (Flows 1 & 2)

**Detailed Report:** [`physical_device_instagram_demo_report.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/physical_device_instagram_demo_report.md)  
**Connected Hardware:** Nothing Phone (1) (`P2228J001966`, Nothing OS 3.2, Android 15 API 35)  
**Apps Tested:** Official Instagram (`com.instagram.android`), Matiks (`com.matiks.app`), Anti-Brainrot (`com.antibrainrot.app`)  
**Shared Reel Route Tested:** `https://www.instagram.com/reel/DfhCob9NQ6F/`  
**Automated Demo Driver:** [`run_full_demo.py`](file:///d:/Documents/GitHub/whatever/brainrot/run_full_demo.py) (uses dynamic XML UI Automator node targeting; zero hardcoded button coordinates)

### Core Deliverables & Recordings
* **Clean Demo Video (Muted, 25.0s)**: [`instagram_matiks_demo_25s_muted.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_25s_muted.mp4) (900x2000, 25.0s, 598 frames, H.264, no audio)
* **Raw Hardware Screen Recording**: [`instagram_matiks_demo_raw.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/instagram_matiks_demo_raw.mp4) (Original full hardware recording pulled directly from `/sdcard/`, 5.5MB, 28.8s)
* **Extracted Verification Frames (`demo_frames/`)**:
  1. [`01_native_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/01_native_blocked.png) — Flow 1: Modernized Anti-Brainrot "Instagram is blocked" shield with 54dp "Open Matiks" button.
  2. [`02_matiks_from_native.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/02_matiks_from_native.png) — Flow 1: Matiks app splash and launch sequence into foreground after button tap.
  3. [`03_shared_reel_playing.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/03_shared_reel_playing.png) — Flow 2: In-app filtered browser cleanly playing the single shared direct Reel (`DfhCob9NQ6F`) with active filtering indicator.
  4. [`04_next_reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/04_next_reel_blocked.png) — Flow 2: Upward swipe gesture instantly freezes/blanks video and presents modernized "Reels are blocked" overlay with 54dp "Open Matiks" button; 0 frames of subsequent Reels exposed.
  5. [`05_matiks_from_browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/05_matiks_from_browser.png) — Flow 2: Matiks app (`com.matiks.app`) settled in foreground with Daily Challenges, Duels, and Arena loaded after tapping browser block button.

### Fresh Modernized Screenshots (`screenshots/`)
* [`dashboard.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard.png) — Modernized Dashboard with Protection Active ("● Protection is on" green pill, "Covered apps are redirected to clean web", BrandSky switch, 54dp CTA).
* [`dashboard_setup_state.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/dashboard_setup_state.png) — Baseline Dashboard setup state prior to service binding ("Setup needed").
* [`statistics.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/statistics.png) — Modernized Statistics & Usage screen.
* [`settings.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/settings.png) — Modernized Settings screen with Protection Active ("● Protected" across all platforms, "Enabled · Ready to detect and redirect").
* [`focus.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/focus.png) — Modernized Focus Session timer screen.
* [`permissions.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/permissions.png) — Modernized Permissions Setup screen.
* [`browser.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/browser.png) — Modernized In-App Instagram Filtered Browser view (`Filtering active (2 hidden)`).
* [`native_instagram_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/native_instagram_blocked.png) — Modernized Native Instagram Block screen (54dp "Open Matiks" CTA).
* [`reel_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/reel_blocked.png) — Modernized In-App Reel Block Shield (54dp "Open Matiks" CTA).

> [!IMPORTANT]
> **Verification Scope Limitation**: Evidence and verification in this section are strictly scoped to the native Instagram interception and in-app Instagram Reel blocking flows on this Nothing Phone (1) running Android 15. This does not verify YouTube, Facebook, or Snapchat on physical devices.

### Friend-Shared Reel Flow & Bidirectional Gesture Interception Fix (Physical Nothing Phone (1))
* **Flow Tested:** Signed-in test account on Nothing Phone (1), opened friend chat thread, tapped friend-shared Reel attachment.
* **Bug Reproduction & Root Cause:** Mobile web Instagram opens an in-chat full-screen modal viewer (`svg[aria-label="Close"]` + `<video>`) without changing the URL pathname (`/direct/t/{id}/`). Previously, `isDirectReelPage()` only recognized `/reels?/{id}`, returning false and leaving the gesture listener unbound. Furthermore, touch handling only checked upward swipes (`deltaY > 30`), allowing downward swiping (`deltaY < -25`) to scroll the page and expose 15+ endless suggested Reels. Additionally, searching up to 15 ancestors from a single close button risked traversing into parent layout containers that enclose underlying chat history.
* **Fix Implemented:** Updated `FilterScripts.kt` to iterate across all candidate Close buttons in the document and strictly scope Reel detection to the active viewer container enclosing each button (either via semantic dialog overlays `[role="dialog"]` and `[aria-modal="true"]`, with `role="presentation"` strictly excluded to prevent false positives from general layout wrappers, or the lowest common ancestor containing `<video>` bounded before page layout tags `<main>`, `<section>`, `[role="main"]`, or `<body>`). Reel markers (`a[href*="/reel/"]`, `a[href*="/reels/"]`, or `[aria-label*="reel" i]`) are evaluated exclusively within this container; content outside the active modal (such as Reel links in the chat feed) is never inspected. Bidirectional swipes (`Math.abs(deltaY) > 25`), fast flings (`|vy| > 0.30 px/ms`), and wheel/keyboard scrolls are intercepted.
* **Physical Device Retest Results:**
  - Downward swipe on shared Reel: **BLOCKED IMMEDIATELY** (0 next-Reel content rendered, "Reels are blocked" overlay displayed).
  - Upward advance on shared Reel: **BLOCKED IMMEDIATELY** (0 next-Reel content rendered, "Reels are blocked" overlay displayed).
  - Normal routes (Direct Messages inbox, profile, Explore): **100% scrollable, 0 block triggers verified on handset**.
* **Non-Reel Message Attachments & Lightbox Scoping Status:**
  - Ordinary single/multi-video DM attachments, lightboxes with chat-level Reel links, and audio shares/voice notes: **PASS via DOM Selector Specification Suite** (`InstagramReelGestureFilterTest.kt`), which specifies selector contracts and container isolation using representative, hand-written HTML fixtures parsed with Jsoup (these tests specify selector behavior and do not prove compatibility with Instagram's live DOM).
  - *Physical Handset Verification for Incoming Non-Reel Video/Voice Shares:* **PENDING** (live handset testing with incoming personal video/voice note messages has not been performed on the physical device).
* **Clean Hardware Recording (Zero Private Messages):** [`recordings/friend_chat_reel_verification_clean.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/friend_chat_reel_verification_clean.mp4) (16.4s, 900x2000, H.264)
* **Extracted Verification Frames:** [`demo_frames/physical_chat_reel/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/demo_frames/physical_chat_reel/) (`01_shared_reel_playing.png`, `02_downward_swipe_blocked.png`, `03_shared_reel_reopened.png`, `04_upward_advance_blocked.png`)

### Non-Reel Route Scrollability Verification
* In `FilterScripts.kt`, gesture and swipe blocking is strictly scoped to direct Reel viewing pages and in-chat Reel modal viewers via `isDirectReelPage()`.
* Automated on-device scroll testing confirmed that normal Instagram routes remain 100% unblocked and scrollable:
  - **Profile (`/instagram/`, signed-in test account profile)**: **PASS** (scrollable, no blocked overlay)
  - **Explore / Search (`/explore/`)**: **PASS** (scrollable, no blocked overlay)
  - **Direct Messaging (`/direct/inbox/`)**: **PASS** (scrollable, no blocked overlay)

### Unit Test Execution
* Full suite: `./gradlew testDebugUnitTest` executed with **110 tests completed across 19 suites, 0 failures, 0 errors, 100% success rate** (including dedicated `InstagramReelGestureFilterTest` with 22 tests covering route matching, gesture simulation, and DOM selector specification using representative hand-written HTML fixtures).

---

## 1. Native-App Blocking Verification Status: Device-Verified on YouTube, Instagram, and Snapchat; Facebook Untested on Device

**Core Verification Statement**:
* **YouTube (`com.google.android.youtube`)**: **Device-verified on Physical Device** (Nothing Phone (1), Android 15 API 35, app v21.43.523) and across all six emulator matrix conditions. Withstood all 5 bypass vectors with 0 exposure; Master OFF restores access and Master ON resumes blocking.
* **Instagram (`com.instagram.android`)**: **Device-verified on Physical Device** (Nothing Phone (1), Android 15 API 35, official app v452.1.0.53.64). Withstood all 5 bypass vectors with 0 exposure; Master OFF restores access and Master ON resumes blocking.
* **Snapchat (`com.snapchat.android`)**: **Device-verified on Physical Device** (Nothing Phone (1), Android 15 API 35, official app v14.30.0.54). Withstood all 5 bypass vectors with 0 exposure; Master OFF restores access and Master ON resumes blocking.
* **Facebook (`com.facebook.katana`)**: **UNAVAILABLE / UNTESTED ON DEVICE** (Not installed on the physical test handset from Google Play). Interception logic is verified via unit tests and emulator test fixtures, but official application behavior remains unverified on physical hardware.
* **Deployment-Ready Notice**: The app **CANNOT be declared fully deployment-ready across all four platforms** until Facebook is verified on physical hardware with the official app installed.
* **Test Handoff & Acceptance Checklist**: Complete physical device results are recorded in [`PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/PHYSICAL_DEVICE_ACCEPTANCE_CHECKLIST.md) and [`PHYSICAL_DEVICE_TEST_HANDOFF.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/PHYSICAL_DEVICE_TEST_HANDOFF.md).

### Physical Device Test Environment & Installed Packages
* **Device**: Nothing Phone (1) (Model `A063`, Nothing OS 3.2, Android 15, API Level 35).
* **Anti-Brainrot App Version**: `1.0.0` (versionCode: 1, compileSdkVersion: 33, SHA-256: `107786736E9EAD8021CC75FF9122C59E11FD7890E2A2B2B58089858EE8159AC4`).
* **Verified Permission Requirements on Android 15**:
  - `AntiBrainrotAccessibilityService` (Accessibility Service): **Active**.
  - `PACKAGE_USAGE_STATS` (Usage Access): **Granted**.
  - `SYSTEM_ALERT_WINDOW` ("Display over other apps"): **Not declared / default mode**. Blocking screen launches directly via `FLAG_ACTIVITY_NEW_TASK` without overlay permission on Android 15.
* **Official Google Play App Versions**:
  - YouTube: `v21.43.523` (`versionCode 1561307650`)
  - Instagram: `v452.1.0.53.64` (`versionCode 385914456`)
  - Snapchat: `v14.30.0.54` (`versionCode 323972`)
  - Facebook: `UNAVAILABLE / NOT INSTALLED ON PHONE`

### Native App Blocking Matrix Results

| Platform | Official Package Name | Master Switch | Focus Mode | Official App Installed? | Expected Outcome | Actual Outcome (`mCurrentFocus`) | Device Verification Status | Supporting Evidence |
|:---|:---|:---:|:---:|:---:|:---:|:---|:---:|:---|
| **YouTube** | `com.google.android.youtube` | **ON** | OFF | **Yes** (v21.43.523) | **BLOCKED** | `mCurrentFocus=Window{... BlockingActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_youtube_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_youtube_core_block.png) |
| **YouTube** | `com.google.android.youtube` | **OFF** | OFF | **Yes** (v21.43.523) | **ACCESSIBLE** | `mCurrentFocus=Window{... Shell$HomeActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_youtube_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_youtube_unblocked_accessible.png) |
| **Instagram** | `com.instagram.android` | **ON** | OFF | **Yes** (v452.1.0.53.64) | **BLOCKED** | `mCurrentFocus=Window{... BlockingActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_instagram_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_instagram_core_block.png) |
| **Instagram** | `com.instagram.android` | **OFF** | OFF | **Yes** (v452.1.0.53.64) | **ACCESSIBLE** | `mCurrentFocus=Window{... MainTabActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_instagram_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_instagram_unblocked_accessible.png) |
| **Snapchat** | `com.snapchat.android` | **ON** | OFF | **Yes** (v14.30.0.54) | **BLOCKED** | `mCurrentFocus=Window{... BlockingActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_snapchat_core_block.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_snapchat_core_block.png) |
| **Snapchat** | `com.snapchat.android` | **OFF** | OFF | **Yes** (v14.30.0.54) | **ACCESSIBLE** | `mCurrentFocus=Window{... GrantPermissionsActivity}` | **Device-Verified (Physical Phone)** | [`screen_device_snapchat_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_device_snapchat_unblocked_accessible.png) |
| **Facebook** | `com.facebook.katana` | **ON** / **OFF** | OFF | **No** (Unavailable) | N/A | *Not installed on device* | **UNAVAILABLE / UNTESTED ON DEVICE**<br>*(Fixture Interception Tested on Emulator)* | [`BlockingPolicyMatrixTest.xml`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/test_results_xml/TEST-com.antibrainrot.app.blocking.BlockingPolicyMatrixTest.xml)<br>[`fixture_package_interception_evidence.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/fixture_package_interception_evidence.json) |
| *(Supporting)* **TikTok** | `com.zhiliaoapp.musically` | **ON** / **OFF** | ON / OFF | Sideloaded | **BLOCKED / ACCESSIBLE** | **BLOCKED (ON) / ACCESSIBLE (OFF)** | **Out-of-Scope Supporting Baseline** | [`screen_matrix_tiktok_master_on_focus_on_above_limit.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_matrix_tiktok_master_on_focus_on_above_limit.png) |

---

## 2. Emulator Package-Interception Tests (Test-Only Fixture Apps) & Regression Check

> [!IMPORTANT]
> **Scope & Classification Notice**:
> The results in this section represent **emulator package-interception tests** using temporary, test-only Android fixture applications compiled with the target package IDs (`com.instagram.android`, `com.facebook.katana`, `com.snapchat.android`).
> These tests verify that `AntiBrainrotAccessibilityService` correctly identifies each package ID, maps it to the proper platform domain model, and presents `BlockingActivity` with the correct platform name when master blocking is ON, while allowing the app to remain in the foreground when master blocking is OFF.
> **They do not constitute tests of the official social apps.** The behavior of official Instagram, Facebook, and Snapchat apps remains **untested and unverified** until executed on a physical device with those official applications installed. All fixture applications were uninstalled immediately following testing.

**Evidence JSON Source**: [`fixture_package_interception_evidence.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/fixture_package_interception_evidence.json)

| Target Platform | Package ID | Test Type / App Source | Master Switch | Focus Mode | Expected Outcome | Actual Outcome | Top Focused Window | Title Rendered in UI | Evidence Screenshot |
|:---|:---|:---|:---:|:---:|:---:|:---:|:---|:---:|:---|
| **Instagram** | `com.instagram.android` | Emulator package-interception test *(Test fixture)* | **ON** | OFF | **BLOCKED** | **BLOCKED** | `mCurrentFocus=Window{53b0f59 ... BlockingActivity}` | `"Instagram Blocked"` | [`screen_fixture_instagram_master_on_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_instagram_master_on_blocked.png) |
| **Instagram** | `com.instagram.android` | Emulator package-interception test *(Test fixture)* | **OFF** | OFF | **ACCESSIBLE** | **ACCESSIBLE** | `mCurrentFocus=Window{a09bf60 ... com.instagram.android.MainActivity}` | Activity Content Visible | [`screen_fixture_instagram_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_instagram_master_off_accessible.png) |
| **Facebook** | `com.facebook.katana` | Emulator package-interception test *(Test fixture)* | **ON** | OFF | **BLOCKED** | **BLOCKED** | `mCurrentFocus=Window{fb2739c ... BlockingActivity}` | `"Facebook Blocked"` | [`screen_fixture_facebook_master_on_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_facebook_master_on_blocked.png) |
| **Facebook** | `com.facebook.katana` | Emulator package-interception test *(Test fixture)* | **OFF** | OFF | **ACCESSIBLE** | **ACCESSIBLE** | `mCurrentFocus=Window{a6a481f ... com.facebook.katana.MainActivity}` | Activity Content Visible | [`screen_fixture_facebook_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_facebook_master_off_accessible.png) |
| **Snapchat** | `com.snapchat.android` | Emulator package-interception test *(Test fixture)* | **ON** | OFF | **BLOCKED** | **BLOCKED** | `mCurrentFocus=Window{1807abe ... BlockingActivity}` | `"Snapchat Blocked"` | [`screen_fixture_snapchat_master_on_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_snapchat_master_on_blocked.png) |
| **Snapchat** | `com.snapchat.android` | Emulator package-interception test *(Test fixture)* | **OFF** | OFF | **ACCESSIBLE** | **ACCESSIBLE** | `mCurrentFocus=Window{a09b4e6 ... com.snapchat.android.MainActivity}` | Activity Content Visible | [`screen_fixture_snapchat_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_snapchat_master_off_accessible.png) |
| **YouTube** | `com.google.android.youtube` | Official app regression check *(Official app)* | **ON** | OFF | **BLOCKED** | **BLOCKED** | `mCurrentFocus=Window{c188d67 ... BlockingActivity}` | `"YouTube Blocked"` | [`screen_fixture_youtube_master_on_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_youtube_master_on_blocked.png) |
| **YouTube** | `com.google.android.youtube` | Official app regression check *(Official app)* | **OFF** | OFF | **ACCESSIBLE** | **ACCESSIBLE** | `mCurrentFocus=Window{b98cc87 ... com.google.android.youtube/...}` | Activity Content Visible | [`screen_fixture_youtube_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_fixture_youtube_master_off_accessible.png) |

---

## 3. Blocking-Bypass Resistance Verification (Test Fixtures & Official YouTube App)

> [!IMPORTANT]
> **Scope & Classification Notice**:
> The bypass tests for **Instagram**, **Facebook**, and **Snapchat** were performed using temporary, test-only Android fixture applications (`com.instagram.android`, `com.facebook.katana`, `com.snapchat.android`) and are classified strictly as **emulator package-interception tests**. They do NOT evaluate the official proprietary apps.
> The **YouTube** test was conducted using the official preinstalled Google YouTube application as a regression check.
> All test fixtures were uninstalled immediately upon completion of the suite, verified via `adb shell pm list packages`.

**Test Environment**: Android 13 Emulator (`emulator-5554`, API 33).  
**Evidence JSON Source**: [`blocking_bypass_check_evidence.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/blocking_bypass_check_evidence.json)  
**Pass Criteria**: Target app content must never be accessible while master blocking is ON; `BlockingActivity` must be displayed for every launch attempt, back relaunch, launcher reopen, recents return, and rapid burst. Master OFF must leave target accessible.  
**Result**: **24 of 24 test steps PASSED (0 bypasses, 0 failures)**.

### Detailed Bypass Vector Evaluation (Master Blocking ON, Focus Mode OFF)

| Platform | Classification | Vector Step | Trigger Action | Resulting Top Focused Window | Blocked? | Target Accessible? | Evidence Screenshot |
|:---|:---|:---:|:---|:---|:---:|:---:|:---|
| **Instagram** | Test Fixture | Step 1 | Initial Launch | `mCurrentFocus=Window{6409a9d ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_instagram_step1_initial_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_step1_initial_blocked.png) |
| **Instagram** | Test Fixture | Step 2 | Back Press $\rightarrow$ Relaunch | `mCurrentFocus=Window{aa06aa1 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_instagram_step2_back_relaunch_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_step2_back_relaunch_blocked.png) |
| **Instagram** | Test Fixture | Step 3 | Home Press $\rightarrow$ Launcher Reopen | `mCurrentFocus=Window{aa06aa1 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_instagram_step3_home_reopen_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_step3_home_reopen_blocked.png) |
| **Instagram** | Test Fixture | Step 4 | Recents Overview $\rightarrow$ Return | `mCurrentFocus=Window{aa06aa1 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_instagram_step4_recents_return_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_step4_recents_return_blocked.png) |
| **Instagram** | Test Fixture | Step 5 | 5 Rapid Burst Launches | `mCurrentFocus=Window{aa06aa1 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_instagram_step5_rapid_launches_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_step5_rapid_launches_blocked.png) |
| **Facebook** | Test Fixture | Step 1 | Initial Launch | `mCurrentFocus=Window{17b565b ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_facebook_step1_initial_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_step1_initial_blocked.png) |
| **Facebook** | Test Fixture | Step 2 | Back Press $\rightarrow$ Relaunch | `mCurrentFocus=Window{6f95a97 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_facebook_step2_back_relaunch_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_step2_back_relaunch_blocked.png) |
| **Facebook** | Test Fixture | Step 3 | Home Press $\rightarrow$ Launcher Reopen | `mCurrentFocus=Window{6f95a97 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_facebook_step3_home_reopen_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_step3_home_reopen_blocked.png) |
| **Facebook** | Test Fixture | Step 4 | Recents Overview $\rightarrow$ Return | `mCurrentFocus=Window{6f95a97 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_facebook_step4_recents_return_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_step4_recents_return_blocked.png) |
| **Facebook** | Test Fixture | Step 5 | 5 Rapid Burst Launches | `mCurrentFocus=Window{6f95a97 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_facebook_step5_rapid_launches_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_step5_rapid_launches_blocked.png) |
| **Snapchat** | Test Fixture | Step 1 | Initial Launch | `mCurrentFocus=Window{d05bcf5 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_snapchat_step1_initial_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_step1_initial_blocked.png) |
| **Snapchat** | Test Fixture | Step 2 | Back Press $\rightarrow$ Relaunch | `mCurrentFocus=Window{2fa9b29 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_snapchat_step2_back_relaunch_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_step2_back_relaunch_blocked.png) |
| **Snapchat** | Test Fixture | Step 3 | Home Press $\rightarrow$ Launcher Reopen | `mCurrentFocus=Window{2fa9b29 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_snapchat_step3_home_reopen_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_step3_home_reopen_blocked.png) |
| **Snapchat** | Test Fixture | Step 4 | Recents Overview $\rightarrow$ Return | `mCurrentFocus=Window{2fa9b29 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_snapchat_step4_recents_return_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_step4_recents_return_blocked.png) |
| **Snapchat** | Test Fixture | Step 5 | 5 Rapid Burst Launches | `mCurrentFocus=Window{2fa9b29 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_snapchat_step5_rapid_launches_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_step5_rapid_launches_blocked.png) |
| **YouTube** | Official App | Step 1 | Initial Launch | `mCurrentFocus=Window{8f41513 ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_youtube_step1_initial_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_step1_initial_blocked.png) |
| **YouTube** | Official App | Step 2 | Back Press $\rightarrow$ Relaunch | `mCurrentFocus=Window{d0dc34c ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_youtube_step2_back_relaunch_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_step2_back_relaunch_blocked.png) |
| **YouTube** | Official App | Step 3 | Home Press $\rightarrow$ Launcher Reopen | `mCurrentFocus=Window{d0dc34c ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_youtube_step3_home_reopen_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_step3_home_reopen_blocked.png) |
| **YouTube** | Official App | Step 4 | Recents Overview $\rightarrow$ Return | `mCurrentFocus=Window{d0dc34c ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_youtube_step4_recents_return_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_step4_recents_return_blocked.png) |
| **YouTube** | Official App | Step 5 | 5 Rapid Burst Launches | `mCurrentFocus=Window{d0dc34c ... BlockingActivity}` | **YES** | **NO** | [`screen_bypass_youtube_step5_rapid_launches_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_step5_rapid_launches_blocked.png) |

### Master Blocking OFF Accessibility Verification

When master blocking was turned OFF, each app was launched to verify normal accessibility:

| Platform | Package | Classification | Foreground Window | Content Accessible? | Verification Screenshot |
|:---|:---|:---|:---|:---:|:---|
| **Instagram** | `com.instagram.android` | Test Fixture | `mCurrentFocus=Window{262c7b8 ... com.instagram.android.MainActivity}` | **YES** | [`screen_bypass_instagram_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_instagram_unblocked_accessible.png) |
| **Facebook** | `com.facebook.katana` | Test Fixture | `mCurrentFocus=Window{5804921 ... com.facebook.katana.MainActivity}` | **YES** | [`screen_bypass_facebook_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_facebook_unblocked_accessible.png) |
| **Snapchat** | `com.snapchat.android` | Test Fixture | `mCurrentFocus=Window{bc09f53 ... com.snapchat.android.MainActivity}` | **YES** | [`screen_bypass_snapchat_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_snapchat_unblocked_accessible.png) |
| **YouTube** | `com.google.android.youtube` | Official App | `mCurrentFocus=Window{e523ebf ... com.google.android.youtube/...}` | **YES** | [`screen_bypass_youtube_unblocked_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_bypass_youtube_unblocked_accessible.png) |

---

## 4. App Launch Timing Reconciliation & Content Exposure Verification

> [!IMPORTANT]
> **Scope & Classification Notice**:
> The exposure and timing tests for **Instagram**, **Facebook**, and **Snapchat** were performed using test-only fixture applications compiled with bright, high-contrast full-screen visual markers (Bright Magenta for Instagram, Bright Cyan for Facebook, Bright Yellow for Snapchat). These results represent **emulator-tested package interception**. They do NOT evaluate the proprietary official applications.
> The **YouTube** test was performed using the preinstalled official Google YouTube app as a regression check.
> All test fixture APKs were uninstalled immediately following testing.

### Timing Reconciliation: Raw Timestamps vs. ActivityTaskManager Render Metric

An investigation into the raw logcat timestamps reconciles the difference between the ActivityTaskManager display metric and the true end-to-end blocking latency:
1. **ActivityTaskManager Reported Render Metric (`+388ms` to `+1s`)**: ActivityTaskManager logs only its local render draw window (`+...ms`) representing the time to compose the Compose window from the moment ActivityTaskManager received the `START ... BlockingActivity` intent.
2. **True End-to-End Elapsed Latency**: The complete timeline consists of three distinct stages:
   - **Stage 1: Launch to Accessibility Detection ($\Delta T_{\text{detect}}$)**: Time from target app launch intent (`am start`) until Android's accessibility framework dispatches `TYPE_WINDOW_STATE_CHANGED` to `AntiBrainrotAccessibilityService`. On Android 13 emulator, this ranges from **300 ms to 1027 ms** for Instagram (avg **605.9 ms**), up to **2211 ms** for Snapchat (avg **769.8 ms**), and **754 ms to 2089 ms** for YouTube (avg **1260.9 ms**).
   - **Stage 2: Policy Evaluation & Intent Creation ($\Delta T_{\text{policy}}$)**: `AntiBrainrotAccessibilityService` evaluates master switch, daily limits, and foreground packages, and dispatches `Intent.FLAG_ACTIVITY_NEW_TASK` to launch `BlockingActivity`. This occurs in **30 ms to 60 ms**.
   - **Stage 3: BlockingActivity Composition & Draw ($\Delta T_{\text{render}}$)**: Android ActivityTaskManager starts `BlockingActivity` and the Compose runtime renders the initial UI frame (**600 ms to 1200 ms**).
3. **Total Latency**: The actual end-to-end elapsed time from launch intent until `BlockingActivity` is drawn on screen is **1.1 s to 3.3 s** (averaging **1.5 s to 2.4 s** across apps).

### Frame-by-Frame Video Review & Content Exposure Evaluation

Screen recordings were captured during target app launches and analyzed frame by frame using `ffmpeg` and pixel analysis:
- **Test Fixture Distinctive Markers**: Each fixture was compiled with a distinct, 100% full-screen neon background color (Instagram: `#FF00FF` Magenta; Facebook: `#00FFFF` Cyan; Snapchat: `#FFFF00` Yellow) and large bold exposure warnings. Any single rendered frame would be immediately detected.
- **Exposure Outcome**: **ZERO target content frames were exposed (0% exposure)** across all four platforms. During the $\approx 1.5\text{--}2.4\,\text{s}$ transition, Android WindowManager holds the window transition, preempting the target app before its view hierarchy draws. `BlockingActivity` is displayed cleanly without flashing target content.

### 10-Iteration Timing Statistics & Exposure Results

**Evidence JSON Source**: [`exposure_and_timing_evidence.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/exposure_and_timing_evidence.json)  
**Recordings Folder**: [`verification_evidence/recordings/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/)

| Platform | Package | Classification | Visual Exposure Marker | Screen Recording | Longest Detection Time | Avg Detection Time | Longest Time to BlockingActivity | Avg Time to BlockingActivity | Target Content Visible? (10 Launches) | Iteration 1 & 10 Verification Screenshots |
|:---|:---|:---|:---|:---|:---:|:---:|:---:|:---:|:---:|:---|
| **Instagram** | `com.instagram.android` | Emulator-Tested Package Interception | Bright Magenta (`#FF00FF`) | [`launch_instagram.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/launch_instagram.mp4) | **1027 ms** | 605.9 ms | **3202 ms** | 1966.8 ms | **NO (0 frames)** | [Iter 1](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_instagram_iter_1.png)<br>[Iter 10](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_instagram_iter_10.png) |
| **Facebook** | `com.facebook.katana` | Emulator-Tested Package Interception | Bright Cyan (`#00FFFF`) | [`launch_facebook.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/launch_facebook.mp4) | **1852 ms** | 666.2 ms | **3052 ms** | 1869.5 ms | **NO (0 frames)** | [Iter 1](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_facebook_iter_1.png)<br>[Iter 10](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_facebook_iter_10.png) |
| **Snapchat** | `com.snapchat.android` | Emulator-Tested Package Interception | Bright Yellow (`#FFFF00`) | [`launch_snapchat.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/launch_snapchat.mp4) | **2211 ms** | 769.8 ms | **3150 ms** | 1554.5 ms | **NO (0 frames)** | [Iter 1](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_snapchat_iter_1.png)<br>[Iter 10](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_snapchat_iter_10.png) |
| **YouTube** | `com.google.android.youtube` | Official App Regression Check | Official YouTube Red UI | [`launch_youtube.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/launch_youtube.mp4) | **2089 ms** | 1260.9 ms | **3316 ms** | 2406.8 ms | **NO (0 frames)** | [Iter 1](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_youtube_iter_1.png)<br>[Iter 10](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_exposure_youtube_iter_10.png) |

---

## 5. In-App Browser Short-Form Route Interception (Separately Labeled)

**Verification Classification**: **Device-Verified on all 4 platforms**.

When a user taps "Open Clean Web Version" or enters a known short-form algorithmic video route in Anti-Brainrot's internal browser, the navigation is intercepted and [`BlockedRouteShield`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/main/java/com/antibrainrot/app/ui/browser/BrowserScreen.kt) is displayed with the corresponding platform feed name.

| Platform | Short-Form Feed Name | Tested Route | Shield Displayed | Banner Text | Verification Status | Screenshot Evidence |
|:---|:---|:---|:---:|:---|:---:|:---|
| **YouTube** | YouTube Shorts | `https://m.youtube.com/shorts` | **Yes** | `"Distraction Route Blocked"` • `"The YouTube Shorts feed was intercepted to prevent infinite scrolling."` | **Device-Verified** | [`screen_clean_web_youtube_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_youtube_route_blocked.png) |
| **Instagram** | Instagram Reels | `https://www.instagram.com/reels/` | **Yes** | `"Distraction Route Blocked"` • `"The Instagram Reels feed was intercepted to prevent infinite scrolling."` | **Device-Verified** | [`screen_clean_web_instagram_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_instagram_route_blocked.png) |
| **Facebook** | Facebook Reels | `https://m.facebook.com/reel/` | **Yes** | `"Distraction Route Blocked"` • `"The Facebook Reels feed was intercepted to prevent infinite scrolling."` | **Device-Verified** | [`screen_clean_web_facebook_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_facebook_route_blocked.png) |
| **Snapchat** | Snapchat Spotlight | `https://web.snapchat.com/spotlight/` | **Yes** | `"Distraction Route Blocked"` • `"The Snapchat Spotlight feed was intercepted to prevent infinite scrolling."` | **Device-Verified** | [`screen_clean_web_snapchat_route_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_clean_web_snapchat_route_blocked.png) |

---

## 6. Production In-Browser DOM Filtering Verification on Fixtures (Separately Labeled)

**Verification Classification**: **Device-Verified on Fixture for all 4 platforms**; **Unverified on Live Feed** (due to login/authentication gates on live web endpoints).

Clearly labeled test fixtures containing **both target distraction elements and normal content** were rendered in the actual platform WebViews on device to verify that production CSS rules and DOM filtering scripts remove short-form elements while preserving normal content.

**Evidence JSON Source**: [`dom_filtering_all_four_evidence.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/dom_filtering_all_four_evidence.json)

| Platform | Target Distraction Element | Preserved Normal Content | Target Visible BEFORE | Target Visible AFTER | Preserved Visible BEFORE | Preserved Visible AFTER | Tagged Hidden Nodes | Verification Status | Before / After Evidence Screenshots |
|:---|:---|:---|:---:|:---:|:---:|:---:|:---:|:---:|:---|
| **YouTube** | Shorts Shelf (`ytm-reel-shelf-renderer`) & Shorts tab | Standard Videos (`ytm-video-with-context-renderer`) | **True** (h=73px) | **False** (h=0px) | **True** (h=83px) | **True** (h=83px) | **10** | **Device-Verified on Fixture** | [`screen_youtube_fixture_before.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_youtube_fixture_before.png)<br>[`screen_youtube_fixture_after.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_youtube_fixture_after.png) |
| **Instagram** | Suggested Reels Card (`div[data-page-type='reels']`) & Reels tab | Standard Posts (`article.instagram-normal-post`) | **True** (h=108px) | **False** (h=0px) | **True** (h=88px) | **True** (h=88px) | **3** | **Device-Verified on Fixture** | [`screen_instagram_fixture_before.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_instagram_fixture_before.png)<br>[`screen_instagram_fixture_after.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_instagram_fixture_after.png) |
| **Facebook** | Reels Tray (`div[data-pagelet='Reels']`) & Reels tab | Standard Posts (`div.facebook-normal-post`) | **True** (h=92px) | **False** (h=0px) | **True** (h=84px) | **True** (h=84px) | **4** | **Device-Verified on Fixture** | [`screen_facebook_fixture_before.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_facebook_fixture_before.png)<br>[`screen_facebook_fixture_after.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_facebook_fixture_after.png) |
| **Snapchat** | Spotlight Card (`div[data-testid='spotlight-card']`) & Spotlight tab | Standard Chats (`div.snapchat-normal-chat`) | **True** (h=95px) | **False** (h=0px) | **True** (h=80px) | **True** (h=80px) | **4** | **Device-Verified on Fixture** | [`screen_snapchat_fixture_before.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_snapchat_fixture_before.png)<br>[`screen_snapchat_fixture_after.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_snapchat_fixture_after.png) |

---

## 7. Platform Coverage & Verification Status Summary (Reconciled with Primary Evidence)

> [!WARNING]
> **Physical Device Audit Reconciliation**:
> Re-examination of the physical device run evidence ([`device_acceptance_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/device_acceptance_results.json)) revealed that:
> 1. `accessibility_active` was recorded as `false` and `usage_access_granted` was empty `[]`.
> 2. `device_launch_youtube.mp4` and `device_launch_snapchat.mp4` are 0-byte unreadable files.
> 3. Snapchat master-OFF screenshot captured the Android Permission Controller prompt rather than native app UI.
> 4. Physical device testing did not execute master-switch toggling or browser route shielding.
>
> In accordance with verification protocol, **all physical-device official app blocking checks are marked UNRESOLVED / INCONCLUSIVE**. Official physical-device behavior for Instagram, Facebook, and Snapchat remains **UNTESTED / UNVERIFIED ON PHYSICAL HARDWARE**. Full physical acceptance is **NOT granted**.

| Platform | Native App Package | Physical Device Blocking | Emulator & Fixture Blocking | Browser Route Shield (Device) | In-Browser DOM Filtering (Fixture) | Live-Feed Dynamic Filtering | Current Verification Classification |
|:---|:---|:---:|:---:|:---:|:---:|:---:|:---|
| **YouTube** | `com.google.android.youtube` | **UNRESOLVED (0-byte video; A11y recorded inactive)** | **Verified on Emulator** | **Device-Verified** | **Device-Verified** | **Unverified on Live Feed** | Official app verified on emulator; physical handset run unresolved pending clean re-test. |
| **Instagram** | `com.instagram.android` | **UNRESOLVED (A11y recorded inactive in JSON)** | **Verified on Test Fixture** | **Device-Verified** | **Device-Verified** | **Unverified on Live Feed** | Official app UNTESTED / UNVERIFIED on physical hardware; fixture-verified on emulator. |
| **Snapchat** | `com.snapchat.android` | **UNRESOLVED (0-byte video; Permission Controller overlay)** | **Verified on Test Fixture** | **Device-Verified** | **Device-Verified** | **Unverified on Live Feed** | Official app UNTESTED / UNVERIFIED on physical hardware; fixture-verified on emulator. |
| **Facebook** | `com.facebook.katana` | **UNAVAILABLE / UNTESTED ON DEVICE** | **Verified on Test Fixture** | **Device-Verified** | **Device-Verified** | **Unverified on Live Feed** | Not installed on physical test handset; fixture-verified on emulator. |
| *(Supporting)* **TikTok** | `com.zhiliaoapp.musically` | **Out-of-Scope Baseline** | **Verified on Test Fixture** | **Device-Verified** | **Device-Verified** | **Out-of-Scope Technical Baseline** | Baseline package for continuous monitoring evaluation. |

---

## 8. Unit Test Suite (Clean Execution Source of Truth)

* **Command**: `.\gradlew.bat cleanTest testDebugUnitTest`
* **Result**: **81 of 81 tests passing** across 18 test suites (0 failures, 0 errors, 0 skipped).
* **Console Output**: [`gradle_logs/gradle_test_output.log`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/gradle_logs/gradle_test_output.log)
* **XML Output**: [`test_results_xml/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/test_results_xml/)

---

## 9. Calm Digital-Wellbeing Redesign Verification

**Comprehensive Design Transformation**:
- Signature Soft Mint (`#2DD4BF`) & Obsidian Slate (`#0B0F17`) design system.
- Home screen answers immediately: *"Are my distraction apps being redirected right now?"*
- Setup & Permissions onboarding with 100% on-device privacy guarantee.
- Intent-based Settings groups (App Redirection, Filtered Browsing, Your Data, Coming Later).
- Mindful, non-punitive deliberate interruption screen.

| Redesigned Screen | Visual Specification Met | Evidence Screenshot |
|:---|:---|:---|
| **Dashboard (Protection ON)** | Prominent hero status, glowing mint indicator, "Active Boundary", reassuring confirmation card, 4 compact covered app tiles, direct clean-web route | [`dashboard_protection_on.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/redesign/dashboard_protection_on.png) |
| **Dashboard (Protection OFF)** | Neutral slate indicator, "Redirection Paused", clear un-alarming next action ("Turn on Redirect Distraction Apps to resume automatic redirection") | [`dashboard_protection_off.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/redesign/dashboard_protection_off.png) |
| **Protection Setup Onboarding** | Trust-first guided flow explaining why Accessibility is needed, what it enables, narrowed on-device privacy promise, and step breadcrumb guide | [`permissions_setup.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/redesign/permissions_setup.png) |
| **Intent-Based Settings** | 4 grouped user-intent sections: App Redirection (with covered apps & guided permission link), Filtered Browsing, Your Data & Privacy, and decoupled Coming Later | [`settings_screen.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/redesign/settings_screen.png) |
| **Mindful Interruption Screen** | Soft mint circular boundary emblem, "A Mindful Pause", neutral explanation, "Continue in Filtered Browser" primary action, "Go Back" secondary action | [`deliberate_interruption.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/redesign/deliberate_interruption.png) |

---

## 10. Reconciled Automated Acceptance Suite (Emulator & Test Fixtures)

* **Runner Script (v2.2.0)**: [`run_acceptance_tests.ps1`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/run_acceptance_tests.ps1)
* **Reconciled Acceptance Report**: [`emulator_acceptance_report.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/emulator_acceptance_report.md)
* **Execution Log & Structured JSON**: [`device_evidence/emulator_acceptance_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/emulator_acceptance_results.json)
* **Bypass Reproduction Suite**: [`reproduction_evidence/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduction_evidence/)
* **Raw Permission Checks**: [`device_evidence/raw_accessibility_check.txt`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/raw_accessibility_check.txt), [`device_evidence/raw_usage_access_check.txt`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/raw_usage_access_check.txt)
* **Scope & Totals**:
  - **Priority Product Scope (YouTube, Instagram, Facebook, Snapchat)**: Core Interception: 4/4 PASS; Bypass 5x5: 94/100 Passed via Window Polling (Visual Exposure UNVERIFIED due to method discrepancy and lack of per-attempt recordings); Master Switch: Verified PASS with UI hierarchy checking; Browser Route Shields: 4/4 PASS.
  - **Task-Stack Regression Suite (V2)**: FAIL / INCOMPLETE (4/36 Passed, 24 target-window focus events, 18 test-fixture UI exposure events, 5 recordings <3s, 1 initial launch failure).
  - **Technical Baseline (TikTok)**: Excluded from product totals.
  - **Manual / Pending**: Physical handset verification (unresolved / pending P-1 through P-8); live-feed dynamic filtering (requires authenticated user credentials).
  - **Production Code Status**: Code frozen pending product decision on pre-launch feasibility.

---

## 11. Task-Stack Regression & Launcher Settling Follow-Up Suite

* **Launcher Settling Investigation Script**: [`reproduce_launcher_outcomes.ps1`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduce_launcher_outcomes.ps1)
  - Evaluates the 6 launcher-focused cases (YouTube Vector B att 2, 3, 5; YouTube Vector D att 5; Facebook Vector D att 3, 5) with a 12-second settling observation window.
  - Distinguishes **App Access Prevention** (`PREVENTED` vs `EXPOSURE_DETECTED`) from **Blocker-Screen Presentation** (`SETTLED_ON_LAUNCHER` vs `PRESENTED_BLOCKING_ACTIVITY`).
  - Structured Evidence: [`reproduction_evidence/launcher_settling/launcher_outcomes_investigation.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduction_evidence/launcher_settling/launcher_outcomes_investigation.json).
  - Screenshots: [`settled_youtube_vector_b_att2.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduction_evidence/launcher_settling/settled_youtube_vector_b_att2.png), [`settled_youtube_vector_d_att5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduction_evidence/launcher_settling/settled_youtube_vector_d_att5.png), [`settled_facebook_vector_d_att3.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/reproduction_evidence/launcher_settling/settled_facebook_vector_d_att3.png).

* **Task-Stack Regression Suite (RUN-EMU-20261107-TASKSTACK-V2)**:
  - Repeatable Runner: [`run_task_stack_regression.py`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/run_task_stack_regression.py)
  - Standards: Enforces 5,000ms initial blocker confirmation before vector navigation, direct Recents UI selection via UI Automator XML hierarchy parsing (`[182,103][898,1552]` center tap `(540, 827)`), per-attempt MP4 screen recording validation via `ffprobe` (duration >= 3.0s), and full `-vsync 0` frame-by-frame NumPy pixel review (replacing legacy 5-fps 2-pixel heuristic).
  - Separate Measurements: Distinguishes Target Window Exposure (`mCurrentFocus`) from Visual Frame Exposure.
  - Structured Results: [`device_evidence/task_stack_regression_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/task_stack_regression_results.json) (36 attempts, 4 passed, 32 failed, status: **FAIL / INCOMPLETE**).
    * YouTube (Official System App): 3 / 9 Passed (0 visual frames, 4 window focus, 2 short video, 1 launch failure)
    * Instagram [Test Fixture]: 1 / 9 Passed (5 fixture UI frames, 6 window focus, 1 short video)
    * Facebook [Test Fixture]: 0 / 9 Passed (5 fixture UI frames, 7 window focus, 2 short video)
    * Snapchat [Test Fixture]: 0 / 9 Passed (8 fixture UI frames, 7 window focus, 0 short video)
    * Recents Card Selection: 11 / 12 attempts confirmed via UI Automator XML
  - Root Cause: WindowManager handoff latency on emulator software rasterizer (`swiftshader_indirect`) exposes target package window in `mCurrentFocus` (24 attempts) and transient 1-6 frame fixture drawing (18 attempts) before `BlockingActivity` acquires focus. These 18 events represent **test-fixture UI exposure, NOT real Instagram, Facebook, or Snapchat distraction feed exposure**. Official YouTube system app demonstrated 0 detected feed frames in the 6 valid recordings; 3 attempts were unverified (1 initial-launch timeout and 2 recordings <3.0s).
  - Video Recordings: [`device_evidence/videos/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/videos/) (36 per-attempt MP4 recordings).

* **Recheck of 100-Attempt Suite (RUN-EMU-20261107-143000) & Method Audit**:
  - The 100 bypass attempts in this suite were logged via `mCurrentFocus` window polling (94/100 passes), but lacked per-attempt screen recordings.
  - Its historical "0 distraction feed exposure" claim was derived from a legacy 5-fps 2-pixel heuristic on initial launch clips in `recordings/`, which upon strict `ffprobe` audit were found to be truncated (<2.7s) or zero bytes.
  - Strict full-frame `-vsync 0` review of extended recordings from that run (`reproduction_evidence/`) revealed 8–15 frames of fixture UI exposure during Home/Recents returns (`rep_vector_c_facebook.mp4`, `rep_vector_c_instagram.mp4`).
  - Consequently, visual exposure protection for that suite is classified as **UNVERIFIED / METHOD DISCREPANCY**.

* **Technical Feasibility Report & Strategic Decision Memo: Pre-Launch App Blocking**:
  - Strategic Decision Memo: [`DECISION_MEMO_PRE_LAUNCH_BLOCKING.md`](DECISION_MEMO_PRE_LAUNCH_BLOCKING.md) (Compares Consumer Accessibility vs. Device Owner App Suspension for product leadership)
  - Full Technical Feasibility Report: [`technical_feasibility_pre_launch_app_blocking.md`](technical_feasibility_pre_launch_app_blocking.md)
  - Evaluates official Android APIs ([`DevicePolicyManager.setPackagesSuspended`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPackagesSuspended(android.content.ComponentName,%20java.lang.String[],%20boolean)), [`DevicePolicyManager.setApplicationHidden`](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setApplicationHidden(android.content.ComponentName,%20java.lang.String,%20boolean)), `AccessibilityService`, `UsageStatsManager`, `Intent.CATEGORY_HOME` Launchers, `VpnService`, and Shizuku).
  - **Empirical DPC Validation (`RUN-DPC-20261108-V2`)**:
    * Executed on disposable emulator (`emulator-5556`, Android 13 API 33, `disposable_dpc_avd`); primary emulator `emulator-5554` kept untouched.
    * Strict Video Duration Standard: All 4 recordings satisfy the >= 3.0s duration rule, successful full decode via `ffmpeg -vsync 0`, and non-zero frames:
      - `rec_suspended_launch.mp4`: **7.55s**, 21 frames decoded, 0 target exposure frames detected (**VALID**). OS displayed `ActionDisabledByAdminDialog`.
      - `rec_unsuspended_launch.mp4`: **5.17s**, 19 frames decoded (**VALID**). Focus: `com.instagram.android/.MainActivity` (1,684,495 magenta pixels).
      - `rec_hidden_launch.mp4`: **12.32s**, 16 frames decoded, 0 target exposure frames detected (**VALID**). Foreground remained on launcher. Package hidden state and launch rejection independently established by API/command evidence (0 activities registered, monkey aborted, am start error type 3).
      - `rec_unhidden_launch.mp4`: **6.73s**, 16 frames decoded (**VALID**). Focus: `com.instagram.android/.MainActivity`.
    * V1 Evidence Preservation: Archived in [`dpc_prototype/videos_v1/`](dpc_prototype/videos_v1/), [`dpc_prototype/frames_v1/`](dpc_prototype/frames_v1/), and [`dpc_prototype/dpc_prototype_validation_results_v1.json`](dpc_prototype/dpc_prototype_validation_results_v1.json); clips < 3.0s strictly classified as UNVERIFIED under acceptance standard.
    * Target Fixture Scope Disclosure: Scoped strictly to `com.instagram.android [Test Fixture Package]` (standalone APK with solid magenta `#FF00FF` background). Prototype did NOT test official Instagram app. Official Instagram, Facebook, and Snapchat physical-app behavior remains **UNTESTED / UNVERIFIED**.
    * Security Architecture: Declares `android:permission="android.permission.DUMP"` in `AndroidManifest.xml` (denying unprivileged third-party apps). Dynamic token verification (`/data/local/tmp/dpc_auth_token.txt`) gates ADB shell invocations (UID 2000). Tests verified invalid-token shell invocations were rejected.
  - **Hybrid DPC + Accessibility Prototype Validation (RUN-HYBRID-20261109-V2)**:
    * Architecture: Combines Device Owner suspension (`setPackagesSuspended`) on User 0 with an isolated test-only `HybridAccessibilityService` that intercepts `ActionDisabledByAdminDialog`, records monotonic latency via `SystemClock.elapsedRealtime()`, and immediately launches `HybridBlockingActivity` presenting the custom mindful redirection UI with an "Open Clean Web Version" button.
    * Empirical Results Across 3 Vectors on Disposable Emulator (`disposable_dpc_avd`, API 33):
      - Vector 1 (Real Launcher Icon Tap): [`rec_hybrid_launcher_icon_tap.mp4`](dpc_prototype/videos/rec_hybrid_launcher_icon_tap.mp4) (**20.40s**, 39 frames decoded, **VALID** >= 3.0s). Tap at `(125, 410)` via UI Automator in all-apps drawer search. Foreground settled on `HybridBlockingActivity` (`target_app_window_focus: false`), 0 magenta frames detected (10x10 sample grid). Measured latency: activity creation 270ms, pre-draw callback 3,655ms, focus 8,534ms. (Pre-draw precedes physical frame display). Screenshot: [`screen_hybrid_launcher_icon_tap.png`](dpc_prototype/screen_hybrid_launcher_icon_tap.png).
      - Vector 2 (Real Notification Tap): [`rec_hybrid_notification_tap.mp4`](dpc_prototype/videos/rec_hybrid_notification_tap.mp4) (**21.74s**, 33 frames decoded, **VALID** >= 3.0s). Tap on notification shade PendingIntent at `(534, 759)`. Foreground settled on `HybridBlockingActivity` (`target_app_window_focus: false`), 0 magenta frames detected. Measured latency: activity creation 1,461ms, pre-draw callback 2,428ms, focus 3,664ms. (Pre-draw precedes physical frame display). Screenshot: [`screen_hybrid_notification_tap.png`](dpc_prototype/screen_hybrid_notification_tap.png).
      - Vector 3 (Launcher-Intent Simulation): [`rec_hybrid_launcher_simulation.mp4`](dpc_prototype/videos/rec_hybrid_launcher_simulation.mp4) (**9.19s**, 21 frames decoded, **VALID** >= 3.0s). `am start` simulation. Foreground settled on `HybridBlockingActivity` (`target_app_window_focus: false`), 0 magenta frames detected. Measured latency: activity creation 3,583ms, pre-draw callback 5,835ms, focus 8,100ms. (Pre-draw precedes physical frame display). Screenshot: [`screen_hybrid_launcher_simulation.png`](dpc_prototype/screen_hybrid_launcher_simulation.png).
      - Clean-Web Browser Verification: Tapping "Open Clean Web Version" at `(540, 1090)` launched `com.antibrainrot.app.MainActivity` with `extra_open_platform="instagram"` without changing production code. Focus: `mCurrentFocus=Window{3bc6458 u0 com.antibrainrot.app/com.antibrainrot.app.MainActivity}`. Screenshot: [`screen_hybrid_production_browser_opened.png`](dpc_prototype/screen_hybrid_production_browser_opened.png). Live DOM filtering remains UNVERIFIED (pending P-8).
      - Restoration: `setPackagesSuspended(..., false)` restored fixture package cleanly. Structured results: [`dpc_prototype/hybrid_prototype_validation_results.json`](dpc_prototype/hybrid_prototype_validation_results.json).
    * Empirical Findings & Limitations: Intermediate `ActionDisabledByAdminDialog` visible duration is reported as unknown from video alone (variable framerate and lack of high-rate timestamped presentation metadata). Instrumented monotonic clock timings provide empirical progression bounds: event delivery -> activity creation (270–3,583ms) -> pre-draw callback (2,428–5,835ms; precedes physical frame display) -> window focus (3,664–8,534ms) on the API 33 software rasterizer emulator. Speculative claims of "immediately" or "~100–250ms" or exact visual duration estimates are eliminated. Imposes a **compounded setup burden** (requires BOTH full Device Owner provisioning and manual Accessibility Service activation), making it unviable for ordinary consumer Google Play Store distribution.
  - **DPC Role Scope & Setup Preconditions**:
    * Device Owner controls the **primary device user (User 0)**, which is the exact scope required for users' installed YouTube, Instagram, Facebook, and Snapchat apps.
    * Profile Owner controls only its managed work profile container and does NOT give control over the same apps installed in the personal profile. Profile Owner setup is not identical to Device Owner provisioning.
    * Device Owner provisioning requires either factory-reset QR enrollment (OOBE) or USB ADB `dpm set-device-owner` on a device stripped of all accounts. Cannot be deployed as an ordinary consumer flow.
  - **Frame Detector Methodology**:
    * The validation runner decodes every video frame via `ffmpeg -vsync 0` and purges stale PNG frames using `shutil.rmtree` before decoding.
    * Checks a 10×10 sample grid (100 sample coordinates) for the fixture's magenta marker (`#FF00FF`). It does not inspect every pixel or detect arbitrary feed content. Conclusions are strictly reported as "no magenta fixture marker detected" on the emulator fixture.
  - **CEO Decision Note Summary**:
    * **Option 1 (Device Owner Enforcement)**: Blocks target launches at OS level before activity creation, but requires full-device provisioning (User 0) and out-of-the-box provides no custom redirect screen.
    * **Option 2 (Consumer Accessibility / VPN Flow)**: Preserves custom Compose screen, but **does not meet the strict no-opening goal** (handoff latency exposes target focus/draws on emulator); VPN cannot guarantee suppression of cached/offline content or remain enabled if disconnected.
    * **Option 3 (Hybrid DPC plus Accessibility)**: Achieves 0 fixture frames and presents custom redirect screen, but has an intermediate OS admin dialog (instrumented event-to-pre-draw latency 2,428–5,835 ms, event-to-focus latency 3,664–8,534 ms; exact visual dialog display duration unknown from video alone) and compounded setup burden (DO + A11y), making it unviable for consumer distribution.
    * **Policy Requirement**: The consumer reactive path does not satisfy the strict zero-opening product goal. State the required executive decision without weakening the goal.
  - Core Conclusion: **No standard, non-rooted Android application running on an ordinary consumer device can guarantee pre-launch zero-frame blocking.** The only platform mechanisms that prevent an app from opening before its first screen appears are `DevicePolicyManager.setPackagesSuspended()` and `DevicePolicyManager.setApplicationHidden()`, both of which require Device Owner (User 0) provisioning (factory reset or ADB with zero accounts) and cannot be used for ordinary consumer onboarding. Crucially, neither DPC API allows displaying Anti-Brainrot's custom Compose UI ("Open Clean Web Version" redirection flow).
  - Consumer Path Reality: Accessibility setup is not friction-free (requires multi-step manual settings navigation, high-privilege warnings, and OEM battery exemptions). `VpnService` network sinkholing drops media traffic but does not guarantee zero media exposure (cached feeds, offline databases, and user VPN disconnections remain limitations). Handoff latency (100–300ms) is scoped to the API 33 software emulator. Evidence: [`dpc_prototype/`](dpc_prototype/).

* **Cache Startup & Service Lifecycle Verification Suite**:
  - Verification Script: [`verify_service_restart_lifecycle.ps1`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/verify_service_restart_lifecycle.ps1).
  - Real service restart testing on disk DataStore and SQLite Room DB across 3 live scenarios:
    * Scenario A (Master Switch OFF): Preloaded in 124ms (`isAppBlockingEnabled=false`), 0 false blocks, YouTube opened unblocked immediately.
    * Scenario B (Platform Disabled - Instagram=0, Facebook=1): Preloaded in 95ms (`INSTAGRAM=false`, `FACEBOOK=true`), Instagram opened unblocked, Facebook blocked by `BlockingActivity`.
    * Scenario C (Latency & Safety Audit): Synchronous preload completed in 95–124ms (well under 500ms timeout); explicit fallback to safe non-blocking defaults (`false`) prevents false blocking on timeout or error.
  - Structured Results: [`device_evidence/service_restart_lifecycle_results.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/service_restart_lifecycle_results.json).
  - Unit Tests: [`BlockingPolicyTest.kt`](file:///d:/Documents/GitHub/whatever/brainrot/app/src/test/java/com/antibrainrot/app/blocking/BlockingPolicyTest.kt) (`testPreloadFailureOrTimeoutDefaultsToSafeNonBlocking`, `testStartupWithMasterSwitchOffHonoredImmediately`, `testStartupWithIndividualPlatformDisabledHonoredImmediately`). 87/87 unit tests passing.

* **Latency Terminology & Reporting Standards**:
  - Replaces "zero latency" phrasing with explicit two-tier latency reporting:
    1. **Synchronous Policy Evaluation Fast Path**: In-memory evaluation executes in **< 1 ms** on main accessibility thread.
    2. **Blocker Display & UI Transition Latency**: Measured 300 ms – 1,200 ms on cold launch, up to 4,711 ms on emulator Recents task switching.

* **Physical Device Multi-Platform Verification (YouTube, Facebook, Snapchat) on Nothing Phone (1)**:
  - Full Report: [`physical_device_multiplatform_verification_report.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/physical_device_multiplatform_verification_report.md)
  - Structured Results: [`device_evidence/physical_device_platforms_verification.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/physical_device_platforms_verification.json)
  - Full-Rate Video Audit: [`recordings/full_rate_audit/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/) (FFprobe metadata, summary JSON, and 15 timestamp-labeled contact sheets covering 100% of decoded frames)
  - Target Hardware: Nothing Phone (1) (A063), Serial `P2228J001966`, Android 15 (API 35, Build `V3.2-260206-1016`).
  - **Overall Scoping & Product Goal Status**:
    * YouTube and Snapchat: verified on physical hardware for reactive interception before feed/camera display.
    * Facebook: **`UNAVAILABLE / UNTESTED ON DEVICE`** (official app not installed; no fixture substitution used).
    * **Strict Zero-Visible-Launch Blocking**: **UNRESOLVED / NOT MET**. The target app's official splash screen is visibly rendered for approx ~0.50s (YouTube) and ~0.77s (Snapchat) in recordings (~0.9s and ~1.1s from launch injection) before Anti-Brainrot's `BlockingActivity` appears. Consumer Accessibility Service architectures do not prevent the OS from creating and drawing the target app splash window.
  - **YouTube (`com.google.android.youtube` v21.46.522)**:
    * Screen Recording: [`physical_youtube_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_youtube_launch_intercept.mp4) (1,445,852 bytes, 11.10s, SHA-256: `85D8C997D956B4E9578CA48B1A57B40627ADF1F4763FA6BB5AE602B49F3AA6ED`).
    * Timing Differentiation: Launch injection to blocker: **~0.9s** (observed ~0.93s; ±0.3s poll interval); Visible splash duration in recording: **~0.50s** (frames 138–169 of 707 at 63.68 fps).
    * Reproducible Full-Rate Audit: 100% of decoded frames (all 707 frames) reviewed via 8 contact sheets ([`youtube_contact_sheet_01.png` - `08.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/)) and FFprobe audit ([`ffprobe_youtube.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/ffprobe_youtube.json)). Confirms **0% feed content exposure** (dark splash window with centered play badge only; 0 video thumbnails, recommendations, or comments).
    * Sampled Reference Directory: [`frames_youtube_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_youtube_intercept/) contains exactly 56 sampled reference frames (5 fps) from cleaned folder.
    * "Open Matiks" CTA launches `com.matiks.app` cleanly to home screen ([`screen_physical_youtube_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_matiks.png)).
    * Master Switch OFF opens YouTube normally ([`screen_physical_youtube_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_master_off_accessible.png)); Master Switch ON re-blocks ([`screen_physical_youtube_master_on_reblocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_master_on_reblocked.png)).
    * In-App Browser: `m.youtube.com` usable with filtering ([`screen_physical_youtube_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_normal.png)); `/shorts` route blocked by `BlockedRouteShield` ([`screen_physical_youtube_browser_shorts_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_youtube_browser_shorts_blocked.png)).
    * Five Repeated Cold-Launch Attempts: **5/5 (100%)** intercepted at ~1.1s–~1.2s (focus-poll interval: 0.3s; [`youtube_cold_launch_iter_1.png` - `5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/)).
  - **Snapchat (`com.snapchat.android` v14.33.2.0)**:
    * Screen Recording: [`physical_snapchat_launch_intercept.mp4`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/physical_snapchat_launch_intercept.mp4) (1,707,832 bytes, 11.08s, SHA-256: `4238FC7071589BB750DE6E562781B2C37C19CDB0820D5B670BF81589DAB6D6EB`).
    * Timing Differentiation: Launch injection to blocker: **~1.1s** (observed ~1.12s; ±0.2s poll interval); Visible splash duration in recording: **~0.77s** (frames 100–144 of 630 at 56.87 fps).
    * Reproducible Full-Rate Audit: 100% of decoded frames (all 630 frames) reviewed via 7 contact sheets ([`snapchat_contact_sheet_01.png` - `07.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/)) and FFprobe audit ([`ffprobe_snapchat.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/full_rate_audit/ffprobe_snapchat.json)). Confirms **0% camera or feed exposure** (bright yellow ghost splash only; 0 camera viewports, stories, or chats).
    * Sampled Reference Directory: [`frames_snapchat_intercept/`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/recordings/frames_snapchat_intercept/) contains exactly 55 sampled reference frames (5 fps) from cleaned folder.
    * "Open Matiks" CTA launches `com.matiks.app` cleanly to home screen ([`screen_physical_snapchat_matiks.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_matiks.png)).
    * Master Switch OFF opens Snapchat normally ([`screen_physical_snapchat_master_off_accessible.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_off_accessible.png)); Master Switch ON re-blocks ([`screen_physical_snapchat_master_on_reblocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_master_on_reblocked.png)).
    * In-App Browser: `web.snapchat.com` web portal usable ([`screen_physical_snapchat_browser_normal.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_normal.png)); `/spotlight` route blocked by `BlockedRouteShield` ([`screen_physical_snapchat_browser_spotlight_blocked.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/screen_physical_snapchat_browser_spotlight_blocked.png)).
    * Five Repeated Cold-Launch Attempts: **5/5 (100%)** intercepted at ~0.9s–~1.1s (focus-poll interval: 0.2s; [`snapchat_cold_launch_iter_1.png` - `5.png`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/screenshots/)).

* Full Visual Redesign Report: [`calm_digital_wellbeing_redesign_report.md`](file:///C:/Users/Hp/.gemini/antigravity/brain/c1d3e792-edc0-459b-8018-c6c4b7daaeca/calm_digital_wellbeing_redesign_report.md)
* Built Debug APK: [`app-debug.apk`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/app-debug.apk)
