# Building YESMIN AI from your phone

Honest note: nothing here was run by the author. Option A is the reliable one.

## Option A (recommended): Termux for git, GitHub builds the APK
1. Termux:  `pkg update && pkg upgrade`  then  `pkg install git unzip`
2. Make a GitHub account and an empty repo (private is fine). Create a personal access token (repo scope).
3. Copy the zip into Termux:  `termux-setup-storage`  then  `cp ~/storage/downloads/yesmin-ai-full.zip ~ && unzip yesmin-ai-full.zip && cd yesmin-ai`
4. Push:
   ```
   git init && git add . && git commit -m "yesmin"
   git branch -M main
   git remote add origin https://github.com/<you>/<repo>.git
   git push -u origin main
   ```
   (username = your GitHub name, password = the token)
5. GitHub -> Actions -> "Build APK" -> run (it also runs on push). When green, open the run and download artifact `yesmin-debug-apk`.
6. Unzip it, open the .apk, allow "install unknown apps", install.
7. If the run is red: open the failed step, copy the error lines, send them to Claude.

## Option B: native build inside Termux (best effort, often breaks)
Problem: Google's Android SDK tools (aapt2) are x86-64 Linux binaries and do not run on ARM Termux.
```
pkg update && pkg upgrade
pkg install openjdk-17 gradle git wget unzip aapt2
gradle -v        # must be 8.7 or newer for AGP 8.5.2; if older, use Option A
```
Android SDK (only platform jar + build-tools stubs are needed):
```
mkdir -p ~/android-sdk/cmdline-tools && cd ~/android-sdk
# download Google's "commandlinetools-linux" zip from developer.android.com into here, unzip so you get
# ~/android-sdk/cmdline-tools/latest/bin/sdkmanager (it is a Java program and may run)
export ANDROID_HOME=$HOME/android-sdk
yes | $ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager --licenses
$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager "platforms;android-34" "build-tools;34.0.0"
```
Tell Gradle to use Termux's aapt2 and where the SDK is:
```
cd ~/yesmin-ai
echo "sdk.dir=$HOME/android-sdk" > local.properties
echo "android.aapt2FromMavenOverride=$PREFIX/bin/aapt2" >> gradle.properties
gradle :app:assembleDebug --no-daemon
```
APK location: `app/build/outputs/apk/debug/app-debug.apk`  -> `cp` to `~/storage/downloads/` and install.
Release APK needs your own signing key (`keytool -genkey ...`) and `assembleRelease`; not set up in this build.

## Troubleshooting
- "aapt2 ... Syntax error: Unterminated quoted string" / exec format error: you are using the x86 aapt2. Use Option A.
- "Unsupported Gradle version": need Gradle >= 8.7 and JDK 17.
- "SDK location not found": create local.properties as shown.
- Out of memory: close apps; `org.gradle.jvmargs=-Xmx1g` in gradle.properties.
- Any compile error: send the full error text to Claude.
