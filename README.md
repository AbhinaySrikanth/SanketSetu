# SanketSetu

An Android app to learn Indian Sign Language (ISL) signs, practise them, and show phrase cards to other people. English and Gujarati, no internet needed.

Final year college project, 2025.

**It is not a translator.** It does not read sentences or conversations and does not replace an interpreter.

| What | Count |
|---|---|
| Signs in the public build | 182 |
| Lessons in the public build | 11 |
| Phrase cards | 32 |

A unit test compares these numbers with the app.

The Gujarati text and the signs have not been checked by a Gujarati reader or an ISL user.

## Screenshots

Taken on an Android emulator with the `open` build.

<p>
<img src="docs/screenshots/home.jpg" width="240" alt="Home">
<img src="docs/screenshots/learn.jpg" width="240" alt="Lessons">
<img src="docs/screenshots/sign.jpg" width="240" alt="A sign with its video">
</p>
<p>
<img src="docs/screenshots/number.jpg" width="240" alt="An ISL number">
<img src="docs/screenshots/quiz.jpg" width="240" alt="A quiz answer">
<img src="docs/screenshots/phrase.jpg" width="240" alt="A phrase card">
</p>

## What it does

| Area | What is there |
|---|---|
| Learn | Eleven lessons, each showing how much of it you have learned. Search in English or Gujarati, saved signs, half speed video |
| Practice | Flashcards that bring back what you miss, quizzes, a daily goal, an optional 6 pm reminder |
| Camera check | Experimental. Checks the Indian Sign Language numbers 0 to 9 made with one hand, left or right, on the phone itself. See [MODEL_CARD.md](MODEL_CARD.md) |
| Phrases | Large phrase cards for four situations, read aloud with the phone's own voices |
| Settings | Gujarati on or off, text size, high contrast, goal, reminder, reset |

## Pictures and videos

| Used for | Source | Licence |
|---|---|---|
| 172 signs | [INCLUDE](https://zenodo.org/records/4010759) by Advaith Sridhar, Rohith Gandhi Ganesan, Pratyush Kumar and Mitesh Khapra, signed by deaf students of St. Louis School for the Deaf, Adyar, Chennai | CC BY 4.0 |
| 10 numbers, in both builds | [ISL number photos](https://data.mendeley.com/datasets/2tj6c7pzfk/1) by Sarthak Hambir and others | CC BY 4.0 |

The clips were made smaller and their sound was removed. The app shows the source and licence on each sign's own page, and `OpenClips.kt` gives the original file of each one.

## Two builds

| Build | Media | Who it is for |
|---|---|---|
| `open` | Openly licensed clips only | Anyone |
| `college` | Media collected online in 2025, with no licence to share | One laptop and one phone. Its files are not in this version of the code |

They have different app ids, so both can sit on one phone.

## Build

You need JDK 17 and the Android SDK (platform 36).

```
./gradlew :app:testOpenDebugUnitTest :app:assembleOpenDebug
```

For how to fetch the public clips, run `python tools/fetch_open_clips.py --help`.

## Where things are

| Folder | What is in it |
|---|---|
| `app/src/main` | The app. `data/SignCatalog.kt` holds every word, `ml/` the camera check, `ui/` the screens |
| `app/src/open`, `app/src/college` | `SignMedia.kt` for each build: which clip shows a sign, its source, licence and signer (the public build's list is in `OpenClips.kt`) |
| `model/` | The camera model's scripts, and the Python copy of the app's hand sums |
| `tools/` | Scripts that fill each build with its media |
