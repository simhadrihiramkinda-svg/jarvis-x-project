# PROJECT JARVIS X — Local-first starter (v0.1.0)

A dependency-free Node.js + Progressive Web App starter built from the supplied master specification. It is a real, runnable codebase, but it is **not yet the full autonomous assistant ecosystem** described in the brief.

## What works in this build

- Responsive dark JARVIS dashboard with navigation and status panels.
- PWA manifest, offline shell cache, and install prompt where supported.
- Local task manager with priorities, due dates, completion and deletion confirmation.
- Workspace persistence in `storage/workspace.json` when using the Node server; browser `localStorage` fallback when the API is unavailable.
- Local command-based assistant for task creation and navigation. This is a deterministic command router, not an LLM.
- Browser speech input using Web Speech API when implemented by the browser; speech output using browser speech synthesis.
- YouTube creator draft templates (title, hook, description, hashtags). Nothing is uploaded or published.
- Study notes and a 25-minute focus timer.
- User-selected local file preview (text, image, video, PDF where the browser supports it).
- Basic local FFmpeg MP4 trimming and optional 9:16 / 16:9 crop/scale from selected files.
- System status cards and JSON backup export.

## Not implemented / not connected

- A production AI model / Claude / OpenAI / Gemini API. No API keys are included. The current chat intentionally uses local commands and clearly reports its limits.
- Native Android companion source scaffold (tap-to-open YouTube/VN and Android settings shortcuts are coded, but not compiled/device-tested); remote phone control, wake-word listening, accessibility service or app-to-app automation are not implemented.
- Reliable Android background reminders. Browser reminders only run while the page is open.
- YouTube OAuth, uploads, analytics, comments or publishing.
- VN project/timeline integration, automatic highlight detection, captions, music mixing, beat sync, transitions or full multi-track editing.
- Cloud accounts, multi-user authentication, cloud database or public deployment.

## Requirements

- Node.js 22 or newer.
- FFmpeg available on PATH for video export. The UI remains usable without FFmpeg; video export will report that the dependency is missing.
- A modern browser. PWA install requires HTTPS or localhost/127.0.0.1. Web Speech support varies by browser and language.

## Run locally

```bash
npm start
```

Open `http://127.0.0.1:4173` in a browser. The server binds to loopback by default and refuses cross-origin API calls. It is intended for local development, not direct public exposure.

For auto-reload during development:

```bash
npm run dev
```

## Tests

```bash
npm test
```

The test suite checks the HTTP app shell, API health/state persistence and an actual FFmpeg trim if FFmpeg is available.

## Data and privacy

- Local state is stored in `storage/workspace.json` with restrictive file permissions on supported systems.
- Backups are downloaded by the user from System Center.
- Selected files are read by the browser; ordinary file previews are not uploaded.
- Video export sends the selected file to the local Node server on loopback for FFmpeg processing. Temporary files are removed afterward.
- Do not expose this starter server to the internet. It has no production user authentication, TLS termination, account isolation, or cloud secret management.

## Android and background work

A web/PWA install is not the same as an Android APK and cannot provide unrestricted system control. A native Kotlin companion is a separate build phase and requires Android SDK/Gradle. For reliable eligible scheduled work, Android's official WorkManager API is the intended foundation; it remains subject to system scheduling and foreground-service constraints. A foreground service is not a universal always-on escape hatch.

## Architecture

```text
Browser PWA
  ├─ Dashboard / assistant / creator / video / study / files
  ├─ Web Speech APIs (browser-dependent)
  ├─ localStorage fallback
  └─ service worker (static shell only)
          │ same-origin loopback HTTP
          ▼
Node.js local server
  ├─ /api/health
  ├─ /api/state (validated JSON persistence)
  └─ /api/video/trim (FFmpeg child process; fixed argument list)
          │
          ▼
storage/workspace.json
```

## Next engineering phases

1. Compile and device-test the native Android companion scaffold; then add secure pairing and approval-gated commands.
2. Add a provider adapter with server-side secrets, quotas, model selection and structured tool schemas.
3. Add a secure authenticated backend and database for deployment.
4. Add OAuth-based YouTube integration with explicit confirmation before uploads.
5. Add richer media timeline editing and testable exports.
6. Add Android WorkManager scheduling and visible, permission-based foreground services only for appropriate tasks.
7. Add automated security, accessibility, browser and Android device tests.

## License

MIT for the source code in this starter. Third-party browser services, fonts and FFmpeg have their own licenses/terms. The app fetches Google Fonts from fonts.googleapis.com when online; system fonts are used if unavailable.

## Browser-only preview (no Node install)

After extracting the ZIP, open `public/index.html` in a modern desktop browser. The local command assistant, browser-stored tasks/notes/memories, creator templates and selected-file preview are designed to fall back to browser storage. Some browsers restrict `file://` pages; in that case use the Node server instructions above. The PWA install prompt and service worker require a secure origin (localhost or HTTPS). FFmpeg export requires the Node server.

## Android use

This ZIP includes an Android Studio Kotlin source scaffold in `android-companion/`, but it has not been compiled and does not contain an APK. To install this web workspace on Android as a PWA, it must first be served from an HTTPS website; then open that URL in a supported Android browser and use its install/add-to-home-screen option. Creating and testing a native Android companion requires Android Studio/SDK tooling, which was not available in the inspected build environment.
