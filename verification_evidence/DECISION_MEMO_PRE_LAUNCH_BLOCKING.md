# Architecture Decision Memo: Pre-Launch App Blocking

**To:** CEO & Product Leadership  
**From:** Anti-Brainrot Engineering  
**Date:** 2026-11-25  
**Subject:** Comparative Evaluation: Consumer Accessibility vs. Device Owner App Suspension for Pre-Launch Interception  
**Status:** Recommendation Submitted for CEO Approval (Zero-Visible-Launch Requirement Active & Currently Unmet)  
**Related Documents:**
* Feasibility Report: [`technical_feasibility_pre_launch_app_blocking.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/technical_feasibility_pre_launch_app_blocking.md)
* Physical Device Multi-Platform Report: [`physical_device_multiplatform_verification_report.md`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/physical_device_multiplatform_verification_report.md)
* Physical Multi-Platform Evidence JSON: [`device_evidence/physical_device_platforms_verification.json`](file:///d:/Documents/GitHub/whatever/brainrot/verification_evidence/device_evidence/physical_device_platforms_verification.json)

---

## 1. Context & The Core Requirement

Our current product specification establishes a strict requirement:
> **"No visible native-app launch"**: Anti-Brainrot must intercept distraction applications (YouTube, Instagram, Facebook, Snapchat) without allowing the native target application to open or render any frame on screen.

### Current Physical Hardware Findings (Nothing Phone (1), Android 15 API 35)
Full-rate video audits from the physical device tests (commit `8687a62`) established the following:
* **YouTube (`v21.46.522`)**: The official dark splash window is visible in the recording for **~0.50s** (~0.9s from launch injection). Across all 707 decoded frames, **no feed content** (video recommendations, thumbnails, comments, or search bars) was observed before `BlockingActivity` appeared.
* **Snapchat (`v14.33.2.0`)**: The official bright yellow splash window is visible in the recording for **~0.77s** (~1.1s from launch injection). Across all 630 decoded frames, **no camera viewport, story, or chat content** was observed before `BlockingActivity` appeared.
* **Facebook (`com.facebook.katana`)**: Not installed on the physical handset; formally marked **`UNAVAILABLE / UNTESTED ON DEVICE`**.
* **Requirement Status**: Because target splash windows are visibly displayed, the strict **"no visible native-app launch" requirement is NOT MET** by the current implementation. This requirement is not waived or modified; any change to the requirement requires formal CEO approval.

This memo evaluates whether **Device Owner App Suspension** (`setPackagesSuspended`) or the **Consumer Accessibility Approach** can fulfill product requirements, compares their technical and operational constraints, and provides an engineering recommendation awaiting CEO decision.

---

## 2. Technical Evaluation of Approaches

### Option 1: Current Consumer Accessibility Approach
* **OS Mechanism:** Standard Android `AccessibilityService` listening for `TYPE_WINDOW_STATE_CHANGED`. Fast in-memory policy evaluation (<1ms) dispatches `BlockingActivity` via `Intent.FLAG_ACTIVITY_NEW_TASK`.
* **Observed Content Shielding:** In the reviewed physical recordings on Nothing Phone (1) Android 15, no video feed, recommendation, story, or camera viewport content was observed for the tested YouTube and Snapchat runs. Facebook remains untested on physical hardware. Universal protection across untested apps, Android versions, or OEM skins is not claimed.
* **Visible Splash Exposure:** The target app process is initialized by Android `ActivityTaskManagerService` (ATMS), and its initial splash window is drawn before the accessibility event reaches our service (~0.50s for YouTube, ~0.77s for Snapchat in physical tests).
* **Meets "No Visible Native-App Launch" on Consumer Phones?**  
  **NO (NOT MET).** Non-privileged applications cannot hook into ATMS or WindowManager before the target application's window is initialized and drawn.
* **User Onboarding & Friction:** Moderate consumer flow. The user navigates to *Settings $\to$ Accessibility $\to$ Installed Apps $\to$ Anti-Brainrot* to enable the service.
* **UX & Brand Value:** Launches Anti-Brainrot's custom Compose UI ("Open Matiks" 54dp CTA, "Continue in Filtered Browser", and mindful interruption prompts).
* **Google Play Distribution:** Standard consumer distribution path under Google Play's Accessibility API Policy for digital wellbeing/app management, requiring prominent in-app disclosure and affirmative user consent.

---

### Option 2: Device Owner App Suspension (`setPackagesSuspended`)
* **OS Mechanism:** Enterprise MDM API (`DevicePolicyManager.setPackagesSuspended`) invoked by an active Device Policy Controller (DPC).
* **Documented Guarantee & Prototype Evidence:**
  - *Android Documentation Guarantee:* Under official Android documentation, suspended packages cannot start activities; launch intents are blocked by the OS framework, and the system displays `ActionDisabledByAdminDialog`.
  - *Empirical Prototype Evidence:* On an Android 13 API 33 emulator (`RUN-DPC-20261108-V2`), `setPackagesSuspended()` was validated on the `com.instagram.android` test fixture, preventing fixture activity launch with 0 fixture frames rendered. This empirical prototype demonstrates API behavior under test conditions; it is not generalized as a universal guarantee across all Android OEM variants or hardware.
* **Meets "No Visible Native-App Launch" on Ordinary Consumer Phones?**  
  **NO (INCOMPATIBLE WITH STANDARD CONSUMER ONBOARDING).** While the API guarantees activity blocking when Device Owner is active, ordinary consumer devices in active daily use cannot be provisioned as Device Owner without specialized, high-friction setup.
* **Provisioning Models & User Onboarding:**
  1. *Enterprise Production Provisioning (QR / Zero-Touch / NFC):* Device Owner enrollment must occur during initial setup (OOBE) on an unprovisioned or factory-reset device, *before* personal user accounts are added.
  2. *Development / ADB Provisioning:* On an already-configured device, setting Device Owner via USB debugging (`dpm set-device-owner`) requires that no user accounts exist on the device, failing with `IllegalStateException` if accounts are present.
  3. *Profile Owner Nuance:* On personally-owned devices (BYOD), a Profile Owner manages only the work profile container and cannot control applications in the personal profile (User 0), where consumer social apps reside. While organization-owned managed profiles (COPE on Android 11+) possess specific delegated parent-profile capabilities, consumer devices do not operate under enterprise COPE management.
  4. *Consumer Friction:* Requiring a factory reset during OOBE or developer USB ADB setup introduces severe onboarding friction compared to standard consumer in-app settings guidance.
* **UX Impact:** When a suspended package is launched, the OS framework displays `ActionDisabledByAdminDialog` ("Can't open app / Action disabled by admin") with an "OK" button. Anti-Brainrot's custom Compose UI ("Open Matiks", clean-web redirection) cannot be presented by this API directly.
* **Google Play Distribution & Review Status:**
  - DPC applications can be published on Google Play (e.g. enterprise EMM agents). However, installing an app from Google Play does not and cannot grant Device Owner authority automatically; Device Owner requires out-of-band provisioning (OOBE QR enrollment or ADB).
  - The review outcome and policy reception of a consumer-facing digital wellbeing app requiring out-of-band Device Owner provisioning on Google Play is **unknown and unverified**.

---

## 3. Side-by-Side Comparison

| Dimension | Option 1: Consumer Accessibility (Current) | Option 2: Device Owner App Suspension |
| :--- | :--- | :--- |
| **Observed Content Shielding (Feeds/Camera)** | **No feed/camera content observed in tested YouTube & Snapchat runs; Facebook untested** | **Documented OS activity block; 0 fixture frames in emulator prototype** |
| **Target App Splash Window Visible?** | **Yes (~0.5s–~0.8s observed on Nothing Phone (1))** | **No (OS cancels launch prior to window composition)** |
| **Meets Current "No Visible Launch" Requirement?** | **NO (Requirement currently NOT MET)** | **Technically yes if provisioned; unviable consumer setup** |
| **Presents Branded "Open Matiks" / Clean-Web UI** | **Yes (Native Compose screen with 54dp CTA)** | **No (Rigid OS `ActionDisabledByAdminDialog`)** |
| **Setup & Onboarding Model** | **Standard in-settings toggle (Accessibility)** | **Out-of-band provisioning (Factory reset OOBE or ADB with 0 accounts)** |
| **Target Application Scope** | **Primary personal profile (User 0)** | **Primary personal profile (User 0)** |
| **Play Store Distribution Model** | **Direct consumer install via Play Store** | **Play Store install cannot grant DO; requires out-of-band enrollment** |
| **Play Policy Review Outcome** | **Subject to Accessibility API wellbeing review** | **Unknown / unverified for consumer wellbeing DPC** |

---

## 4. Engineering Recommendations (Submitted for CEO Approval)

Engineering submits the following recommendations for CEO consideration and decision:

1. **Recommendation A: Retain Option 1 (Consumer Accessibility) as the Practical Path**
   - *Rationale:* Consumer Accessibility allows standard Play Store distribution, preserves the branded "Open Matiks" and clean-web redirection experience, and successfully shielded feed and camera content in all tested physical runs.
   - *Limitation Acknowledged:* It cannot satisfy the strict "no visible native-app launch" requirement because splash screens are visible.

2. **Recommendation B (Proposed Product Decision): Consider Formally Reframing the Acceptance Criteria**
   - Engineering recommends that CEO/Product consider reframing the acceptance criteria from *"no visible native-app launch"* to **"no distraction-content exposure"** (confirming that algorithmic feeds, recommendations, reels, stories, and cameras never render).
   - **Decision Status:** **PENDING CEO APPROVAL.** The "no visible native-app launch" requirement remains in effect as **NOT MET** until the CEO formally decides to reframe or retain it.

3. **Recommendation C: Reject Option 2 (Device Owner) for Consumer Release**
   - *Rationale:* Out-of-band provisioning (OOBE QR setup after factory reset or account-free ADB setup) is incompatible with ordinary consumer onboarding, and the system error dialog (`ActionDisabledByAdminDialog`) eliminates Anti-Brainrot's core mindful redirection value.

---

## 5. Unresolved Assumptions & Risks

1. **CEO Decision on Acceptance Criteria:**
   - Whether the product will retain the strict "no visible native-app launch" goal (which cannot be met on consumer Android without Device Owner setup) or formally reframe to "no distraction-content exposure".
2. **User Perception of Splash Screen Interception:**
   - Whether users find a ~0.5s–~0.8s splash screen acceptable if no feeds/cameras are exposed and the mindful redirect immediately appears.
3. **Google Play Accessibility API Policy Review:**
   - Play Store approval is subject to Google Play policy team evaluation of non-disability Accessibility usage with prominent in-app disclosure and affirmative consent.
4. **Facebook Hardware Verification:**
   - Official Facebook app behavior remains `UNAVAILABLE / UNTESTED ON DEVICE` until installed and verified on physical hardware.
