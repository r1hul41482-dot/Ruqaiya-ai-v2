# Ruqaiya AI

Native Android app — Kotlin, single module, **no AndroidX / AppCompat / Material / Compose / external libraries**.
Only `android.*` framework classes + `org.json`. Whole UI is built in code in `MainActivity.kt`.

- Package: `com.rubel.ruqaiya`
- compileSdk 34 / targetSdk 34 / minSdk 26
- AGP 8.5.2, Kotlin 1.9.24
- Debug signing only — no keystore anywhere
- No Gradle wrapper — the GitHub Actions workflow supplies Gradle 8.7

## Build

Push to GitHub → Actions runs `gradle assembleDebug` → download artifact **Ruqaiya-APK**.

Locally (with Android SDK + JDK 17):

```bash
gradle assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## First run

1. App opens straight to Home — **no permission prompt on launch**.
2. Settings → paste API key (Gemini `AIza...`) → **Save**.
   Saving automatically fetches the live model list from
   `GET https://generativelanguage.googleapis.com/v1beta/models`, keeps only models that
   support `generateContent` and whose name contains `gemini` or `gemma`, and fills the
   dropdown newest-first. New Gemini models therefore appear without an app update.
3. **Key Test Koro** sends a tiny `hi` request and shows the real success/error text.
4. Chat tab → type or tap 🎤 → reply comes from the OpenAI-compatible endpoint.

## Live Voice mode

Big pulsing **LIVE VOICE** circle on Home and Chat.

- Uses `android.speech.SpeechRecognizer` directly (no system popup) for continuous listening.
- Loop: listen → heard text becomes a user message → local phone command check → API → speak →
  listen again automatically.
- **Barge-in:** while the AI is speaking, tapping the circle stops the speech instantly and
  starts listening again.
- TTS language order: `bn-BD` → `bn-IN` → `en-IN` → `en-US`. If no voice data exists you get a
  toast, never a crash.
- Speech errors (no speech / network / busy) restart listening after 1 second.
- Leaving the screen or closing the app stops both listening and speaking (`onPause` / `onDestroy`).
- A 20-second watchdog releases the loop if a TTS engine never reports completion.

## Model auto-fallback

If the selected model returns **404** or **429**, the app retries automatically in this order:

```
gemini-3.8-flash → gemini-3.6-flash → gemini-3.5-flash-lite → gemini-3.1-flash-lite
```

When a fallback model answers, the chat shows `(model: <name>)` above the reply.

## Phone control (all OFF by default)

Settings toggles: Phone Control, Voice Reply Auto, Torch Shortcut.
Accessibility is **never auto-enabled** — tap "Accessibility On Koro" and turn it on yourself.

Safe actions only: `scroll down`, `scroll up`, `back`, `home`, `recent`.
The service cannot read window content (`canRetrieveWindowContent="false"`), so passwords,
OTP and banking screens are never read, and nothing is ever tapped on screen.

## Permissions

All 15 permissions are **declared** in the manifest, but **none is requested on launch**.
Each one is requested only when its feature is first used, and Settings → Permissions lists
every permission with a live **Granted / Not granted** status plus a button to request it or
open app settings.

| Permission | Used by |
|---|---|
| INTERNET, ACCESS_NETWORK_STATE | API calls |
| RECORD_AUDIO | mic + Live Voice (requested on first mic tap) |
| CAMERA, FLASHLIGHT | torch |
| VIBRATE | haptics |
| POST_NOTIFICATIONS | notifications |
| READ_CONTACTS | contact lookup |
| CALL_PHONE | `call koro` → opens dialer |
| SEND_SMS | `sms pathao` → opens SMS app |
| ACCESS_FINE_LOCATION | `location kothay` → last known location |
| READ_MEDIA_IMAGES | image picking |
| FOREGROUND_SERVICE, WAKE_LOCK | background work |
| QUERY_ALL_PACKAGES | finding installed apps |

Nothing is ever auto-called or auto-sent: `call koro` opens the dialer and `sms pathao` opens
the SMS app, and the user taps confirm in the system app.

## Local commands (checked before the API)

`torch on` · `torch off` · `youtube kholo` · `whatsapp kholo` · `camera kholo` ·
`chrome kholo` · `settings kholo` · `time koto` · `battery koto` · `call koro` ·
`sms pathao` · `location kothay` · `scroll down` · `scroll up` · `back` · `home` · `recent`

## Crash-proofing

Every feature is wrapped in try-catch. No feature can crash the app. No splash library,
no ads, no analytics, no Firebase.
