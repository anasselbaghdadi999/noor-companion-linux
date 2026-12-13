# Nour Companion — نور

A daily worship companion for Muslims: the complete Quran with tafsir and
translations, prayer times with adhan reminders, azkar, tasbih and a khatmah
planner, in Arabic, English and French with full RTL layout.

The project ships two targets from one repository:

| Target | Directory | Stack |
| --- | --- | --- |
| Android app | `app/` | Kotlin, Jetpack Compose, Material 3 |
| Linux desktop app | `desktop/` | Kotlin, Compose Multiplatform Desktop, Debian packaging |

Both share the same Quran data, translations, tafsir, fonts and adhan audio,
and the desktop build reimplements the Android feature set natively instead of
embedding a phone UI.

## Features

- Complete Quran (114 surahs, 6,236 ayat) with a 604-page mushaf, verse and
  continuous reading modes, inline tafsir, English/French translations, search,
  bookmarks and hifz mode.
- Arabic-Indic (٠١٢٣) or Western (0123) digits, light/dark/sepia modes and five
  color palettes, bundled Amiri, Amiri Quran and Cairo fonts with full Quranic
  marks.
- Offline prayer times for built-in cities or manual coordinates, Hijri date,
  adhan notifications and a post-adhan grace countdown.
- Azkar with counters, the Forty Hadith of an-Nawawi, the 99 Names of Allah,
  authentic ruqyah, a digital tasbih and a Quran khatmah planner.
- Nova Island (desktop): an always-on-top capsule with a live clock, Hijri date,
  prayer countdown and six Linux-native tabs — Media (MPRIS), Radio, Downloads,
  Prayer, Timer and System. It keeps running in the background after the main
  window is closed.

## Android build

Requirements: Android Studio or a JDK 17+ with the Android SDK, and the Gradle
wrapper in the repository root.

```sh
./gradlew :app:assembleDebug     # debug APK
./gradlew :app:test              # unit tests
```

## Desktop build and install

### Supported distributions

The published package targets 64-bit x86 (amd64). It supports Debian 12
(bookworm) and Ubuntu 22.04 LTS or newer, along with derivatives that provide
glibc 2.35 or later, GTK 3 and the X11 libraries declared by the package.
Older releases such as Ubuntu 20.04 LTS and Debian 11 are not supported.

Requirements: JDK 17+, `dpkg-deb` and `jlink`. The Gradle wrapper under
`desktop/` is pinned to Gradle 8.10.2 and downloads it on first use. The
private runtime must target glibc 2.35 or older, so build the package with a
portable JDK such as Eclipse Temurin; the script rejects a runtime that needs
a newer glibc.

```sh
cd desktop
./gradlew :desktopApp:stageApp        # compile and stage the app image
JAVA_HOME=/path/to/portable-jdk ./packaging/build-deb.sh
                                      # build dist/nour-companion_<version>_amd64.deb
sudo apt install ./dist/nour-companion_<version>_amd64.deb
```

The package installs a private Java runtime, a launcher at
`/usr/bin/nour-companion`, a desktop entry, icons and the Nova Island systemd
user unit. Settings stay in `~/.config/nour-companion`, downloads and
recitations in `~/.local/share/nour-companion`, and are preserved on removal.

See [`desktop/README.md`](desktop/README.md) for the package layout, command
line options and source layout.

## Licence

Nour Companion is free software licensed under the
[GNU General Public License, version 3 or later](LICENSE). Third-party fonts,
Quran data, recitations and streaming endpoints are documented in
[`THIRD-PARTY-NOTICES.md`](THIRD-PARTY-NOTICES.md).
