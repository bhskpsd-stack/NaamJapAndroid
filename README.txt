NAAM JAP - Cloud build project

Features:
- Separate saved counter for each mantra
- Add your own mantras
- Unlimited total count (does not reset at 108)
- Every 108 counts: completed mala total increases and 3 short vibrations play
- Shows current mala progress
- Vibration ON/OFF
- Saves each mantra's count on the phone

CLOUD BUILD USING GITHUB ACTIONS:
1. Create/sign in to a GitHub account.
2. Create a new repository named NaamJapAndroid.
3. Upload all files and folders inside this project to the repository root.
   Include the hidden .github/workflows/android.yml file.
4. Open the repository's Actions tab and enable workflows if prompted.
5. Select "Build Naam Jap APK" and click "Run workflow".
6. When it finishes successfully, open the run and download "Naam-Jap-debug-apk".
7. Extract the downloaded artifact ZIP; it contains app-debug.apk.
8. Send app-debug.apk to your Android phone and install it.

GitHub Actions builds the APK in the cloud; Android Studio is not needed on your PC.
This is a debug APK for personal testing, not a Play Store release.
