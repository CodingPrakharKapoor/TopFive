# TopFive

A tiny, lightweight **Android notes / tasks app** that pins a persistent notification to the
status bar showing your **top 5 tasks** with a checkbox on each. Tick a checkbox right from the
notification shade — the task instantly leaves the notification and moves into the app's
"Completed" section (with the time you ticked it, so you can undo an accidental tap). When the
completed list starts piling up, hit **Remove all** to delete them.

Built for **Android 14+** (minSdk 34), written in Kotlin, no third-party frameworks — just
AndroidX + Room. Target APK size after R8/minify is well under 2 MB.

---

## Features

- **Pinned notification** that can't be swiped away, always at the top of your shade.
- **Top 5 tasks by priority** are shown in the expanded notification, each with a checkbox.
- **Tick from the notification** → task is marked done, time-stamped, removed from the
  notification, and kept in the app so you can undo it.
- **In-app re-ranking** — tap the up-arrow on a task to move it up the priority list; the top 5
  land in the notification automatically.
- **Per-task brief** — each task has a heading (shown in the notification) and an optional
  longer description (shown only in the app).
- **Remove all completed** button so completed tasks don't pile up.
- **Survives reboot** — a `BOOT_COMPLETED` receiver restarts the pinned notification.
- **Day/Night Material 3 theme**, fully offline, no ads, no network, no accounts.

---

## Project layout

```
TopFive/
├── app/
│   ├── build.gradle.kts              # app module config (compileSdk 35, minSdk 34)
│   ├── proguard-rules.pro            # R8 keep rules for Room + receivers
│   └── src/main/
│       ├── AndroidManifest.xml       # permissions, service, receivers
│       ├── java/com/topfive/app/
│       │   ├── data/                 # Room: Task, TaskDao, TopFiveDatabase, TaskRepository
│       │   ├── notification/         # NotificationHelper, RemoteViewsBuilder,
│       │   │                         #   TopFiveNotificationService, receivers
│       │   └── ui/                   # MainActivity, TaskAdapter, TaskDialog, TaskViewModel
│       └── res/                      # layouts, values, drawables, mipmap launcher icons
├── gradle/
│   ├── libs.versions.toml            # version catalog (single source for all versions)
│   └── wrapper/                      # gradle-wrapper.jar + properties (Gradle 8.10.2)
├── build.gradle.kts                  # root project
├── settings.gradle.kts               # includes :app
├── gradle.properties                 # AndroidX, parallel build, JVM args
├── gradlew / gradlew.bat             # wrapper scripts (no Gradle install needed)
└── README.md                         # this file
```

---

## Prerequisites (one-time, on your laptop)

You do **not** need Android Studio. You only need:

1. **JDK 17** — install from https://adoptium.net/temurin/releases/?version=17
   Check with `java -version` (it should print `17.x.x`).
2. **Android SDK command-line tools** — the smallest way to get them:
   - Download `commandlinetools-win-*_latest.zip` from
     https://developer.android.com/studio#command-line-tools-only
   - Unzip it so you end up with `C:\Android\sdk\cmdline-tools\latest\bin\`.
   - Set two environment variables (System → Environment variables, or in CMD each session):
     ```cmd
     setx ANDROID_HOME "C:\Android\sdk"
     setx PATH "%PATH%;%ANDROID_HOME%\cmdline-tools\latest\bin;%ANDROID_HOME%\platform-tools"
     ```
   - Accept SDK licences and install the platform + build tools:
     ```cmd
     sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"
     sdkmanager --licenses
     ```
     (Press `y` and Enter for every licence prompt.)
3. **Git** — https://git-scm.com/download/win

After this, open a fresh CMD window (so the new PATH is active) and verify:

```cmd
java -version
sdkmanager --version
git --version
```

---

## How to use the app (on your phone)

1. Install the APK (see build instructions below) — you can send it from your laptop to your
   phone via Telegram, then tap the file → Install. On first install Android will warn that
   the app is from an unknown source; allow it.
2. Open **TopFive**. On first launch it asks for the **Notifications** permission — tap Allow.
   A persistent notification appears in your shade titled **"TopFive — your top N tasks"**.
3. Tap the **+** floating button to add a task:
   - **Task heading** (required) — this is what shows in the notification.
   - **Brief / description** (optional) — shown only inside the app, under the heading.
   - **Priority** (1 = highest) — lower numbers rank first. The 5 lowest-numbered pending
     tasks are the ones that appear in the notification.
4. To re-rank, tap the **▲ up-arrow** button on a pending task to move it above the task
   immediately above it. The notification refreshes automatically.
5. Pull down the notification shade, expand the TopFive notification, and tick the checkbox
   next to a task to mark it done. It instantly leaves the notification and shows up in the
   app's **Completed** section, with the time you ticked it.
6. Ticked one by mistake? In the app's **Completed** section, **tap the checkbox again** to
   undo — the task moves back to Pending and (if it's now in the top 5) reappears in the
   notification.
7. When the Completed list piles up, tap **Remove all** to delete every completed task at once.
   (Pending tasks are never affected.)
8. The notification survives a phone reboot — it comes back automatically.

---

## Build the APK (CMD-only)

All commands assume you are in `C:\TopFive` (the project folder you extracted the zip into).

> The Gradle wrapper (`gradlew.bat`) downloads Gradle 8.10.2 on the first run, so you never
> have to install Gradle manually. The first build also downloads AndroidX + Room, so it needs
> internet and takes a few minutes; later builds are much faster.

### 1. Debug APK (quick, signed with the debug key)

```cmd
cd /d C:\TopFive
gradlew.bat assembleDebug
```

Output:
```
app\build\outputs\apk\debug\app-debug.apk
```

### 2. Release APK (smaller, minified, ready to share)

```cmd
cd /d C:\TopFive
gradlew.bat assembleRelease
```

Output:
```
app\build\outputs\apk\release\app-release.apk
```

The release variant is signed with the **debug keystore** by default (so it installs on a real
phone without you having to generate a keystore). It still runs R8 + resource shrinking, so it
is small. For Play Store distribution later, generate your own keystore and update
`signingConfigs` in `app/build.gradle.kts`.

### 3. Clean rebuild (if something is weird)

```cmd
gradlew.bat clean assembleRelease
```

### 4. Copy the APK somewhere easy to find

```cmd
copy app\build\outputs\apk\release\app-release.apk C:\Users\prakh\Downloads\TopFive.apk
```

Then send `TopFive.apk` to your phone via Telegram and install it.

---

## Push the code to GitHub

This repo lives at https://github.com/CodingPrakharKapoor/TopFive. From `C:\TopFive`:

```cmd
git init
git remote add origin https://github.com/CodingPrakharKapoor/TopFive.git
git branch -M main
git add .
git commit -m "Initial commit: TopFive Android app"
git push -u origin main
```

If you later make changes:

```cmd
git add .
git commit -m "Describe your change"
git push
```

The `.gitignore` already excludes `local.properties`, the `build/` folders, and `*.apk` files,
so the repo stays clean.

---

## How the pinned notification works (technical note)

- `TopFiveNotificationService` is a **foreground service** of type `specialUse`. It calls
  `startForeground()` with an ongoing notification, so Android keeps it alive and the
  notification can't be dismissed.
- The notification uses a **custom `RemoteViews`** (`notification_collapsed.xml`) with 5 rows,
  each containing a `CheckBox` and a `TextView`. Each checkbox gets its own
  `PendingIntent.getBroadcast()` carrying the task id.
- Tapping a checkbox fires `NotificationActionReceiver`, which marks the task complete in Room
  (with a timestamp) and rebuilds the notification from a fresh DB snapshot.
- The service observes the top-5-pending LiveData, so any add / complete / delete / reorder in
  the app also refreshes the notification automatically.
- After a reboot, `BootReceiver` restarts the service so the notification comes back.

---

## Troubleshooting

- **`sdkmanager` not found** → your PATH doesn't include
  `%ANDROID_HOME%\cmdline-tools\latest\bin`. Open a new CMD window after `setx`.
- **`SDK location not found`** → create `C:\TopFive\local.properties` with one line:
  `sdk.dir=C:\\Android\\sdk` (double backslashes). This file is git-ignored.
- **Build fails with `Java 17 required`** → install JDK 17 (Adoptium Temurin) and make sure
  `java -version` prints 17. Set `JAVA_HOME` to the JDK folder if needed.
- **Permission denied installing the APK** → on Android 14+, go to Settings → Apps →
  TopFive → Permissions → Notifications, and allow "Install unknown apps" for whichever app
  you used to open the APK (e.g. Telegram).
- **Notification doesn't appear** → Settings → Apps → TopFive → Notifications → allow. Also
  check that battery optimization is off for TopFive so the foreground service isn't killed.

---

## License

You own this code — do whatever you like with it. Built for you by request.
