# InkPanel

**Public showcase:** https://ky437217-oss.github.io/InkPanel/

A free digital e-comic book store and interactive reader built with **Kotlin** and **Jetpack Compose (Material 3)** for Android.

## Features

- **Comic Storefront & Catalog** — Browse, search, and filter free digital comics, inspect issue details, claim titles to your bag, and view `$0.00` order receipts with barcode rendering.
- **Library & Profile** — Track owned series, reading progress, saved bookmarks, wishlist, and reader settings.
- **Immersive Interactive Comic Reader**
  - **Panel-by-Panel Zoom & Guided Reading Mode** — Tap any panel to zoom in with spotlight dimming, navigate via edge taps or horizontal swipes, control playback with the floating pill, and use word-count-paced auto-play.
  - **Smooth Page Swipe Transitions** — Switch between **3D Curl**, **Depth**, and **Slide** transitions with an interactive miniature page thumbnail strip.
  - **Reader Comfort Controls** — Paged or vertical strip mode, issue switcher, Read-Aloud TTS (0.85x / 1.0x / 1.25x), page bookmarks, and software brightness dimmer.
- **Reading Skills Hub** — Daily reading goal tracking, WPM/session logs, badges, vocabulary flashcards, and AI-powered comprehension quizzes and reading tips via Firebase AI Logic.

## Tech Stack

- **UI:** Kotlin, Jetpack Compose, Material Design 3, Edge-to-Edge WindowInsets
- **Architecture:** MVVM, StateFlow, Navigation Compose
- **Local Storage:** Room Database
- **Media & Images:** Coil
- **AI & Security:** Firebase AI Logic with Firebase App Check

## Viewing in a Browser vs. Android

Because **InkPanel** is a **native Android app** (Kotlin & Jetpack Compose), **GitHub Pages** cannot run the APK directly in a browser.

- **View in Browser:** Use the shared **AI Studio Streaming Emulator** link to interact with the live app directly in a web browser.
- **Run on Android:** Clone this repository and open it in **Android Studio** (or generate an APK/AAB via AI Studio settings).
  - Note: For local Gradle debug builds outside AI Studio, decode `debug.keystore.base64` into `debug.keystore` at the project root (or configure your own local debug signing config).
  - Firebase AI Logic is pre-configured through `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` (no manual `GEMINI_API_KEY` required).
