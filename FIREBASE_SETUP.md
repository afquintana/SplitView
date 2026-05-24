# Firebase Setup

Firebase Analytics and Crashlytics SDKs are included, and the Google Services Gradle plugin is configured to activate when `app/google-services.json` exists.

1. Create a Firebase Android app with package `com.afquintana.splitview`.
2. Download the real `google-services.json` from Firebase Console.
3. Place it at `app/google-services.json`.
4. Keep the file out of source control.

The app disables Advertising ID collection for Firebase Analytics in `AndroidManifest.xml` and removes the `com.google.android.gms.permission.AD_ID` permission from the merged manifest.
