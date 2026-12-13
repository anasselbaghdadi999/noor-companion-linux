# Third-party notices

Nour Companion is distributed under the GNU General Public License v3.0 or
later (see [`LICENSE`](LICENSE)). It bundles or links to the third-party works
below. Each remains under its own licence; nothing here changes those terms.

## Quran data — `quran/s_*.json`

`desktop/desktopApp/src/main/resources/quran/` contains 114 files, one per
surah (`s_<surah>.json`), each row laid out as:

```
[ayah_id, ayah, arabic, english, french, tafsir]
```

`ayah_id` is the verse's position in the whole Quran (1–6236), not the surah
number; field 1 is the ayah number within that surah.

- **Arabic text** — Uthmani orthography, in the tradition of the Tanzil project
  (<https://tanzil.net>), bundled as received with the Nour Android app.
- **English translation** — Sahih International, as distributed by Tanzil
  (<https://tanzil.net/trans/>).
- **French translation** — Muhammad Hamidullah, as distributed by Tanzil
  (<https://tanzil.net/trans/>).
- **Arabic tafsir** — *Tafsir Al-Muyassar* (*Al-Muyassar fi Tafsir al-Qur'an
  al-Karim*), prepared by the King Fahd Glorious Quran Printing Complex and
  bundled as received with the Nour Android app.

The Quran text is reproduced unchanged. Translations and tafsir are the work of
their respective authors and are used for non-commercial devotional display.
If you redistribute this data, keep these attributions and confirm the terms of
each upstream source.

## Fonts

Desktop builds bundle these unmodified files under
`desktop/desktopApp/src/main/resources/fonts/` and use them to render the
interface and Quran text:

- **Amiri** (Regular, Bold) and **Amiri Quran** — the Amiri Project, by Khaled
  Hosny and contributors, under the SIL Open Font License 1.1.
- **Cairo** (400/500/600/700/800) — the Cairo Project, by Mohamed Gaber and
  contributors, under the SIL Open Font License 1.1.

SIL OFL 1.1 text and FAQ: <https://openfontlicense.org/>.

The Android target ships different files: `app/src/main/res/font/amiri.ttf` and
`app/src/main/res/font/cairo.ttf`. Both are small Latin-only subsets of the
Amiri and Cairo families (under 300 glyphs each) with no Arabic glyphs, so
Arabic text on Android is drawn with the device's system font. There are no
font files under `app/src/main/assets/`.

## Adhan audio — `desktop/desktopApp/src/main/resources/audio/`

- `adhan_full.mp3`, `adhan_fajr.mp3`, `takbeer_short.wav` are adhan and takbeer
  recordings bundled with the Nour Android app. They carry no embedded licence
  or source tag. They are reproduced here for devotional use only; if you
  redistribute this repository, confirm the recording's terms or replace it
  with a recording you are licensed to share.

The Android target ships the same audio under `app/src/main/res/raw/`.

## Network endpoints referenced in the source

The apps do not bundle these recordings; they stream or download them at
runtime. Endpoints appear in the source and may change or be withdrawn by their
operators.

- `desktop/core/.../quran/QuranReciter.kt` — surah and ayah recitation from
  **mp3quran.net** (`server8/11/12/13/14.mp3quran.net`) and
  **everyayah.com** (`everyayah.com/data/...`).
- `desktop/desktopApp/.../platform/nova/NovaRadioStations.kt` — Quran radio and
  reciter streams from **qurango.net** (`backup.qurango.net/radio/...`) and
  **radiojar.com** (`stream.radiojar.com/...`).

Recitations and radio streams belong to their reciters, publishers and hosting
providers. Use of an endpoint is not a claim of ownership; honour each host's
terms of use.

## Build and runtime dependencies

The desktop build uses Kotlin, Compose Multiplatform, Skiko, JavaFX, Gson,
kotlinx-coroutines and other libraries resolved from Maven Central, Google's
Maven repository and JetBrains' Compose repository. The packaged `.deb` embeds
a private Java runtime built with `jlink`. Each dependency keeps its own
licence; the Gradle build resolves them at build time and does not vendor their
source here.
