# Test-Only Android Package Interception Fixtures

This directory contains standalone, test-only Android fixture applications built specifically to verify package-interception behavior on emulators where official Google Play Store applications are unavailable:

* `com.instagram.android` (`instagram/instagram-fixture.apk`)
* `com.facebook.katana` (`facebook/facebook-fixture.apk`)
* `com.snapchat.android` (`snapchat/snapchat-fixture.apk`)

## Purpose
Each fixture contains a minimal single-activity implementation (`MainActivity`) designed solely to evaluate `AntiBrainrotAccessibilityService`'s ability to:
1. Detect foreground package switches for target platform IDs.
2. Intercept native launches and display `BlockingActivity` when **Redirect Distraction Apps** is enabled.
3. Allow the fixture app to remain in the foreground when **Redirect Distraction Apps** is disabled.

## Scope & Disclaimers
* **Test-Only**: These fixtures are strictly auxiliary test harnesses and are never bundled with the production app, Gradle build dependencies, or release APKs.
* **Not Official Social Apps**: These test runs verify emulator package-interception mechanics. They do not verify or simulate internal proprietary behaviors, proprietary obfuscated classes, or in-app flows of the official Instagram, Facebook, or Snapchat applications.
* **Uninstallation**: All fixture APKs are uninstalled from test devices immediately upon test completion.
