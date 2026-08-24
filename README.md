# Android Wallpaper Widget (Kotlin)

Minimal scaffold for a home-screen widget that stores simple "profiles" for wallpapers and assigns them to widget instances. Notes:

- You must place widgets manually on the home screen and choose a profile in the configuration screen.
- Launchers do not allow apps to programmatically reposition or add third-party widgets; the app stores mappings and updates widget content.
- To build the APK, use Android Studio or `./gradlew assembleDebug` on a machine with the Android SDK installed.

Quick build commands:

```bash
cd "android-widget"
./gradlew assembleDebug
```

Live preview:

- Run the app on a device and open the configuration screen for a widget. Use the "Preview" button to see an in-app rendering of the widget with the selected profile.

Low-spec PC notes:

- If your PC can't run the Android emulator, build the APK with `./gradlew assembleDebug` on the machine and transfer the `app/build/outputs/apk/debug/app-debug.apk` to a phone for testing.
- You can also set up a CI runner (GitHub Actions) to build artifacts remotely.

Publish to GitHub so you can download APK directly:

1. Create a new GitHub repository (web UI) or via `gh` (example repo name: `nexa-labs`):

```bash
cd "android-widget"
git init
git add .
git commit -m "Initial scaffold"
# replace USERNAME and repo name as you prefer
gh repo create YOUR_USERNAME/nexa-labs --public --source=. --remote=origin
git push -u origin main
```

2. The included GitHub Actions workflows will run on push. There are two options:

- `android-build.yml` (artifact upload): produces an Actions artifact named `app-debug-apk` you can download from the Actions run.
- `release-upload.yml` (release): creates a Release and attaches `app-debug.apk` as a release asset. After the run completes, you can download it directly at:

```
https://github.com/YOUR_USERNAME/nexa-labs/releases/latest/download/app-debug.apk
```

Replace `YOUR_USERNAME` with your GitHub username. If you want I can prepare a zip of this workspace ready to upload, or walk you through creating the repo and pushing it.
