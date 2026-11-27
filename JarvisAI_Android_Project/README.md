# JARVIS AI — Android starter project

A native Android Kotlin/Jetpack Compose starter for a voice-and-chat assistant with a futuristic blue interface, Android speech recognition, Android text-to-speech, conversation context, and an AI backend.

## Important status

This is the **Android Studio source project**, not a compiled APK yet. The build environment used to prepare this project does not have the Android SDK or Gradle installed, so it cannot compile an APK in this session. Open the project in Android Studio to build it.

## Build the APK

1. Install Android Studio on a computer.
2. Open this folder (`JarvisAI_Android_Project`) in Android Studio.
3. Allow Gradle sync and install the Android SDK Platform 35 if prompted.
4. Set up and deploy the backend in `backend/` (instructions below).
5. In `MainActivity.kt`, replace `https://YOUR_BACKEND_DOMAIN/chat` with your deployed HTTPS backend URL.
6. Select **Build > Build APK(s)**.
7. Android Studio will show the APK location, typically `app/build/outputs/apk/debug/app-debug.apk`.

## AI backend setup

The Android app must not contain your private AI API key. Keep the key on the backend.

1. Install Node.js 18+.
2. Open a terminal in `backend/` and run `npm install`.
3. Set environment variables on your server:
   - `AI_API_KEY` — your provider API key (secret; never put this in the APK)
   - Optional `AI_API_URL` — defaults to an OpenAI-compatible chat completions endpoint
   - Optional `AI_MODEL` — defaults to `gpt-4o-mini`
4. Run `npm start` and deploy behind HTTPS.
5. Configure the app with your backend URL.

Example local run (Linux/macOS):
```bash
export AI_API_KEY="your-secret-key"
npm start
```

## Features included

- Dark, futuristic JARVIS-inspired interface
- Chat screen and conversation history in current session
- Android speech recognition via system speech service
- Android Text-to-Speech replies
- AI prompt focused on empathy, context, natural conversation, and honest emotional understanding
- Backend proxy so the provider key is not embedded in the APK

## Not included / next development

- Wake-word detection ("Hey JARVIS") while the app is closed
- Persistent memory across app launches
- Phone actions such as opening apps, calling, or setting alarms
- Production rate limiting, user authentication, and privacy controls for a public backend

AI can infer emotional cues and respond empathetically; it does not literally experience emotions or have human consciousness.


## Build without installing Android Studio (GitHub Actions)

This project includes `.github/workflows/build-apk.yml`.

1. Create a GitHub repository and upload/push the contents of this project.
2. Open the repository's **Actions** tab.
3. Select **Build JARVIS AI APK** and click **Run workflow** (or push to main/master).
4. When the workflow completes, open its run and download the **JARVIS-AI-debug-APK** artifact.
5. Extract the ZIP artifact to get `app-debug.apk`, then transfer it to your Android phone and install it.

The APK can be built with the placeholder backend URL, but intelligent AI chat will not work until you deploy the backend and set the URL in `MainActivity.kt`. Android may ask you to allow installation from your file manager/browser.
