# Nour Companion — Linux desktop

A native Linux port of the Nour Companion 2.5.0 Android app, built with
Compose Multiplatform Desktop 1.7.3 and Kotlin 2.0.21.

## Features

- Complete Quran (114 surahs, 6,236 ayat) with a 604-page mushaf, verse view,
  tafsir, inline tafsir under every ayah, English/French translations, search,
  bookmarks (add or move an existing one) and hifz mode. Right-click an ayah
  for tafsir, bookmark, copy, recitation and reading-position actions.
- Arabic-Indic (٠١٢٣) or Western (0123) digits for the whole interface,
  selectable in Settings → Appearance.
- Offline prayer times for built-in cities or manual coordinates, with adhan
  notifications, pre-prayer reminders and an optional background daemon.
- Nova Island: an optional always-on-top capsule at the top of the screen with
  a live clock, Hijri date, next-prayer countdown, rotating dhikr/du'a/ayah
  cards and prayer/adhan alerts. It sits as a small down-arrow until opened,
  expands into a six-tab panel, and keeps running — with reminders, radio and
  timers — after the main window is closed. Enable it in Settings → Nova
  Island; its state and options are stored in the same XDG settings file.
- Azkar with counters, the Forty Hadith of an-Nawawi, the 99 Names of Allah,
  authentic ruqyah, a digital tasbih and a khatmah planner.
- Arabic, English and French interfaces with full RTL layout; light, dark and
  sepia modes plus five color palettes; bundled Amiri and Cairo fonts with
  Quranic marks.
- Keyboard shortcuts: `Ctrl+1`…`Ctrl+0`, `Ctrl+F`, `Ctrl+,`, `Ctrl+Q`,
  `Ctrl++`/`Ctrl+-`, `F11`, `Esc`.

## Build

Requirements: JDK 17+, `dpkg-deb` and `jlink`. The Gradle wrapper is pinned to
Gradle 8.10.2.

The `.deb` bundles a private runtime produced by `jlink`. Build it with a JDK
whose runtime libraries target glibc 2.35 or older; Eclipse Temurin is
portable, while distribution JDKs on recent releases (for example Ubuntu
24.04's OpenJDK) link against the host glibc and produce a package that will
not start on Ubuntu 22.04. Point `JAVA_HOME` at a portable JDK; the packaging
script aborts if the linked runtime needs a newer glibc.

```sh
cd desktop
./gradlew :desktopApp:stageApp     # compile and stage the app image
JAVA_HOME=/path/to/portable-jdk ./packaging/build-deb.sh
                                   # build dist/nour-companion_<version>_<arch>.deb
```

Run from the staged image during development:

```sh
java -Dfile.encoding=UTF-8 \
  -cp "desktopApp/build/app/nour-companion.jar:desktopApp/build/app/lib/*" \
  com.example.desktop.MainKt
```

## Package layout

| Path | Contents |
| --- | --- |
| `/opt/nour-companion/runtime` | private Java runtime (jlink, JDK 17+) |
| `/opt/nour-companion/app` | application jar, Compose/Skiko/JavaFX libraries, Quran data and fonts |
| `/usr/bin/nour-companion` | launcher |
| `/usr/share/applications/nour-companion.desktop` | desktop entry |
| `/usr/share/icons/hicolor/*/apps/nour-companion.png` | icons 16–512 px |
| `/usr/lib/systemd/user/nour-companion.service` | optional reminder daemon user unit |

## User data

- Settings: `~/.config/nour-companion/settings.json`
- Recitations, downloads and logs: `~/.local/share/nour-companion/`
- Cache: `~/.cache/nour-companion/`

Settings and downloads are deliberately left in place when the package is
removed or purged.

## Command line

```sh
nour-companion --version
nour-companion --help
nour-companion --screen=quran --surah=36
nour-companion --daemon
```

## Source layout

- `core/` — pure Kotlin: prayer calculations, Hijri conversion, Quran
  repository/search, azkar, hadith, ruqyah, Asma ul-Husna, khatmah, settings.
- `desktopApp/` — Compose UI, theme, audio, notifications and XDG services.
- `packaging/` — Debian control files, launcher, desktop entry, icons and the
  reproducible `build-deb.sh`.
