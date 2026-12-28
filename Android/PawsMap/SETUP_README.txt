PAWSMAP ANDROID PROJECT - INTEGRATED VERSION

1. Open the PawsMap folder in Android Studio.
2. Create a root-level secrets.properties file (same folder as settings.gradle.kts).
   Add: MAPS_API_KEY=YOUR_GOOGLE_MAPS_ANDROID_API_KEY
   Do not share this key publicly.
3. local.defaults.properties is included with DEFAULT_API_KEY as a fallback.
4. Sync Gradle, then run the app on an emulator.
5. Start the Laravel backend on the host computer:
   php artisan serve --host=0.0.0.0 --port=8000
6. The Android emulator uses http://10.0.2.2:8000/api/reports.
   For a physical phone, change API_URL in MainActivity.java to the computer's LAN IP.

INTEGRATION CHANGE
Map marker info windows now show report status and adoption contact number (when present).
Reports are refreshed when the main screen resumes. Existing report submission and GPS
functionality are retained.

NOTE
The Google Maps API key is intentionally not included. The project source has not been
compiled on your local Android Studio installation; run Gradle Sync and Build there.
