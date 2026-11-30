# My Rings

A cloud-free companion for the **Oura Ring 4**. It talks to the ring directly over Bluetooth, keeps everything on your own devices, and
works out sleep, readiness, stress and activity from the ring's raw data, with no Oura account and no subscription.

There are two apps, both built on the same reverse-engineered protocol:

- **Android app** (`android/`): the main app. Kotlin and Jetpack Compose, Android 10 and newer.
- **PC dashboard** (`app/`): a small local web dashboard for Windows, written in Python with no dependencies.

An iOS port has been started in `ios/` (protocol layer only so far; see [ios/README.md](ios/README.md)).

> **Not affiliated with Oura.** This is an independent project. It is not a medical device, and its scores are estimates, not diagnoses.

## Download

Get the latest APK from [Releases](https://github.com/Aashish-32/my-rings/releases/latest) and install it on the phone. You may need to allow
installs from your browser or file manager. To check which version you have, open **Settings → Apps → My Rings**.

## What it does

**Sync**
- Pairs with the ring and installs its own auth key (after a factory reset), or adopts a ring that already has a key you know.
- Downloads the ring's full event history and keeps it in a local SQLite database.
- Syncs when you open the app, in the background on a timer, and again after a reboot or app update, the way the official app does.
- Sets the ring's clock and time zone on each sync.

**Today**
- Readiness score with Oura's eight contributors: resting heart rate, HRV balance, body temperature, previous night, sleep balance,
  previous day activity, recovery index and activity balance.
- Stress through the day, from daytime heart-rate variability compared with your own baseline.
- Vitals: resting heart rate, HRV, skin-temperature deviation, SpO2.
- "Worth noticing": plain-language notes when something moves away from your normal (see *Heads-ups* below).

**Sleep**
- Sleep score with Oura's contributor weights: total sleep, efficiency, restfulness, REM, deep, latency and timing.
- Hypnogram with awake, light, deep and REM stages. It uses the ring's own staging when the ring provides it, and the app's own stager otherwise (labelled as an estimate).
- Nightly temperature, HRV and SpO2, plus a seven-day view and sleep debt.

**Activity**
- Active and total calories (BMR plus activity), active and inactive minutes, and move reminders.
- Workout detection: stretches of sustained activity with their intensity, heart rate and calories. The ring can't tell what the activity was.
- Step estimate with an optional calibration walk. This is an estimate from motion data, not Oura's step count.
- Resilience estimate built from the last 14 nights.

**Ring**
- Body profile (weight, height, birth year, sex) used for calories, BMR and an age-aware sleep need.
- Live heart rate, and a guided slow-breathing session that shows before-and-after numbers.
- Checks whether daytime heart rate and SpO2 measurement are on, and turns them on.
- Battery level, plus a warning when the battery drains unusually fast.
- Auth-key backup, and CSV export of daily and nightly numbers.
- Developer mode, which adds device details, the ring's firmware log, raw events and extra ring-health checks.

**Elsewhere on the phone**
- Home-screen widget with readiness, sleep and ring battery.
- Heads-ups: local notifications when your heart rate doesn't settle after activity, or last night's heart rate or temperature was off
  your normal. They are worked out on the phone after a sync and can be switched off.

## Privacy

Nothing leaves the device. The app has no server, no analytics and no internet permission. On Android 10 and 11 it asks for location
permission, because those Android versions only show Bluetooth devices to apps that hold it. The app never reads your location.

The ring's auth key is stored only in the app's private storage. If you uninstall the app or wipe the phone without a copy of the key, the
ring needs another factory reset. **Back up your ring's key** on the Ring tab lets you save or share a copy.

## How accurate is it?

The ring does not compute Oura's scores itself; the official app works them out on the phone and in Oura's cloud. This project uses:

- **Ported from the reverse-engineered app**, where it is known: score weights, contributor structure, baselines, nightly temperature,
  SpO2 calibration, metabolic formulas (Schofield BMR, VO2max estimate, activity calories) and the event formats.
- **Its own curves and models**, where Oura's are not known. These are marked as estimates in the code and in the app.

The sleep stager was tuned and checked on public sleep-lab recordings from PhysioNet (the Walch 2019 Apple Watch dataset for heart rate
and motion, and the CAP and MIT-BIH sleep databases for HRV). On held-out nights it agrees with lab scoring at Cohen's κ ≈ 0.37 across four
stages, which is modest. Wrist and finger sensors are well below a sleep lab. Checking it against more real ring nights is listed in
[android/TODO.md](android/TODO.md).

## Building the Android app

You need **JDK 21** (newer JDKs are too new for this Gradle version) and the Android SDK. The Gradle 8.13 wrapper is included.

```powershell
cd android
.\gradlew.bat testDebugUnitTest assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

`-r` keeps the app's data when you reinstall. The unit tests check the protocol and the event decoders against vectors from the
reference implementation, as well as the scores, the analytics and the sleep stager.

## Running the PC dashboard

The dashboard reads the ring through the `oura` command-line tool from [open_oura](https://github.com/Th0rgal/open_oura), so build that first
(`cargo build --release`). Then:

```powershell
$env:OURA_BIN = "C:\path\to\open_oura\target\release\oura.exe"
python app\server.py
```

Open <http://127.0.0.1:8765>. `start.bat` and `stop.bat` start and stop it; edit the folder path in `start.bat` if the repo is not at `D:\oura_ring`.

The ring talks to one device at a time. Stop the dashboard before syncing from the phone, and the other way round.

## Repository layout

| Path | What |
|---|---|
| `android/app/src/main/java/.../protocol` | Packet framing, requests, auth and the event decoders |
| `android/app/src/main/java/.../ble` | Bluetooth transport and the ring client (connect, authenticate, drain history) |
| `android/app/src/main/java/.../data` | Local database, analytics, scores, sleep stager, estimates and exports |
| `android/app/src/main/java/.../service` | Background sync, widget, notifications and the boot receiver |
| `android/app/src/main/java/.../ui` | Compose screens |
| `android/tools/sleep-eval` | Scripts that download and prepare the PhysioNet data for the stager evaluation |
| `app/` | PC dashboard (Python server and a single-page front end) |
| `ios/OuraKit` | Swift port of the protocol layer, tested on a macOS runner in CI |

## Credits

The ring protocol, event formats and the recovered Oura formulas come from [open_oura](https://github.com/Th0rgal/open_oura), a
reverse-engineering of the official app. This project ports that work to Android and adds the app around it.

Sleep evaluation data: [PhysioNet](https://physionet.org/) (Walch et al. 2019; CAP Sleep Database; MIT-BIH Polysomnographic Database).
