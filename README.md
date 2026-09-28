# MindMate — Intelligent AI Assistant

MindMate is a personal AI assistant for Android built to replace Google Assistant for power users.
It is **fast** (responses stream in well under 2s), **contextual** (remembers you across
conversations), and **reliable** (keeps working when the network drops).

Built with Kotlin, Jetpack Compose (Material 3), MVVM + Clean Architecture, Hilt, Coroutines/Flow,
and Room. Cloud inference is **Gemini 2.0 Flash via Firebase AI Logic**; the offline fallback is
**Gemini Nano via ML Kit GenAI**.

---

## The four pillars

1. **Multimodal chat** — mix text and images (up to 4) in one conversation; responses stream token
   by token into a single bubble that updates in place.
2. **Agentic tools** — the assistant can `searchWeb`, `setReminder`, `saveNote`, and `readNotes`,
   running a multi-step tool loop (with parallel tool calls) until it has a final answer.
3. **Three-layer memory** — in-session context (handled by the Gemini chat), durable cross-session
   facts (extracted, de-duplicated, injected into the system prompt), and context-window compression.
4. **Offline fallback** — three graceful levels: full online, on-device (summarise/proofread/describe),
   and offline (cached answers + honest messaging).

## The router — the brain of the app

Every message flows through one decision point, `domain/router/AssistantRouter.kt`. It weighs the
kill switch, network status, and on-device capability, then returns exactly one `AssistantSession`:

| Condition                              | Session                | Capability                          |
|----------------------------------------|------------------------|-------------------------------------|
| AI kill switch is **off**              | `AssistantSession.Offline` | Honest "disabled" message       |
| **Online**                             | `AssistantSession.Cloud`   | Gemini 2.0 Flash + all tools     |
| Offline **and** Gemini Nano available  | `AssistantSession.OnDevice`| Summarise / proofread / describe |
| Otherwise                              | `AssistantSession.Offline` | Cached responses + honest message|

There are **no scattered `if (isOnline)` checks** anywhere else in the codebase — this is the single
source of truth, which makes behaviour trivial to reason about and test. The chosen mode is shown to
the user at all times via the top-bar `ModeIndicator` (cloud / phone / cloud-off).

---

## Project structure (Clean Architecture)

```
domain/      Pure Kotlin: models, engine interfaces, router, repository interfaces (no Android AI deps)
  model/       ChatMessage, ChatEvent, AssistantSession, AssistantMode, Note, MemoryFact
  engine/      CloudChatEngine, OnDeviceChatEngine, OfflineResponder, OnDeviceAvailability
  router/      AssistantRouter  ← the brain
  repository/  NotesRepository, MemoryRepository
  config/      FeatureFlags (kill switches)
data/        Implementations
  ai/          GeminiChatSession (streaming + agentic loop), GeminiNanoSession, availability checker,
               ToolDeclarations, OfflineResponderImpl, ResponseCache
  tool/        ToolExecutorImpl, WebSearchService
  memory/      MemoryExtractor, ContextManager, EmbeddingService (on-device de-dup)
  reminder/    AlarmScheduler, NaturalTimeParser
  local/       Room database, DAOs, entities
  network/     NetworkMonitorImpl (ConnectivityManager callbackFlow)
  config/      FeatureFlagsImpl
  repository/  NotesRepositoryImpl, MemoryRepositoryImpl
presentation/ Jetpack Compose UI + ViewModels
  chat/ memory/ notes/ settings/ navigation/ components/
di/          Hilt modules (AppModule, BindingsModule)
```

Build order followed: **Message model + Router → Multimodal Chat → Tool Usage → Memory → Offline → UI.**

---

## Setup

### 1. Prerequisites
- Android Studio (Ladybug or newer)
- JDK 17
- An Android device/emulator on **API 26+** (Gemini Nano features need a physical **Pixel 8/9-class**
  device with AICore; the app degrades gracefully everywhere else)

### 2. Firebase setup (required for cloud Gemini)
MindMate uses **Firebase AI Logic** to reach Gemini 2.0 Flash.

1. Create a project at <https://console.firebase.google.com>.
2. Add an Android app with package name **`com.anandgaur.mindmateassistant`**.
3. Download the generated **`google-services.json`** and place it in **`app/google-services.json`**.
4. In the Firebase console, open **Build → AI Logic** (Firebase AI Logic) and enable it. Choose the
   **Gemini Developer API** backend (this project calls `GenerativeBackend.googleAI()`).
5. Sync Gradle and run.

> If you don't have `google-services.json` yet, comment out the `alias(libs.plugins.google.services)`
> line in `app/build.gradle.kts` so the project can sync, then restore it after adding the file.

No raw Gemini API key is stored in the app — auth is handled by Firebase AI Logic via
`google-services.json`.

### 3. Web search (required for the `searchWeb` tool)
Live search needs a provider key. Out of the box the tool reports "search unavailable" and the
assistant answers honestly from its own knowledge instead of hallucinating.

To enable it, see `data/tool/WebSearchService.kt` (marked with a `TODO`):
1. Pick a provider (Tavily, Brave Search API, SerpApi, Google Programmable Search, …).
2. Put the key in `local.properties` as `WEB_SEARCH_API_KEY=...` and expose it through `BuildConfig`,
   or paste it into `apiKey` for a quick local test.
3. Adjust `endpointFor()` / `parse()` to match your provider (the sample targets Tavily's JSON API).

### 4. Gemini Nano (optional, for offline mode)
The on-device path uses **ML Kit GenAI** (`genai-summarization`, `genai-proofreading`,
`genai-image-description`). These run on **AICore / Gemini Nano**-capable devices only. On first use
the feature may download in the background; `GeminiNanoAvailabilityChecker` probes support and the
Settings screen shows whether it's available. On unsupported hardware the app simply falls through to
the cached-offline tier — nothing crashes.

---

## What requires a key / backend (all marked `TODO` in code)

| Feature            | File                                   | What you provide                              |
|--------------------|----------------------------------------|-----------------------------------------------|
| Cloud Gemini       | `app/build.gradle.kts`, Firebase console | `app/google-services.json` + AI Logic enabled |
| Web search tool    | `data/tool/WebSearchService.kt`        | A search-provider API key                     |
| Remote kill switch | `data/config/FeatureFlagsImpl.kt`      | (Optional) wire to Firebase Remote Config     |
| Embeddings quality | `data/memory/EmbeddingService.kt`      | (Optional) swap local embedder for a real one |

---

## Non-negotiable design principles (and where they live)

1. **Streaming is mandatory** — `GeminiChatSession.send()` emits `ChatEvent.Token`s; `ChatViewModel`
   folds them into one assistant bubble updated in place.
2. **The router pattern** — `AssistantRouter.getActiveSession()` is the only place the model is chosen.
3. **Memory transparency** — the Memory screen shows every stored fact with per-fact delete + "Clear all".
4. **Tool transparency** — `ChatEvent.ToolStarted` is emitted *before* a tool runs; the UI shows
   "Checking: searchWeb…" and lists tools used on the finished bubble.
5. **Graceful offline degradation** — `GeminiNanoSession` / `OfflineResponderImpl` always return a
   helpful "here's what I can still do" message, never a cryptic error.
6. **Kill switch** — `FeatureFlags` gates all AI; toggles live on the Settings screen.

---

## Notes on library versions

The two AI SDKs are **beta and evolving**:
- `com.google.firebase:firebase-ai` (Firebase AI Logic) — type names under `com.google.firebase.ai.*`
  and function-calling shapes can change between releases.
- `com.google.mlkit:genai-*` — request/result classes are beta.

Pinned versions live in `gradle/libs.versions.toml`. If a version isn't resolvable or an API name has
shifted in your SDK, update the catalog and the small number of call sites in `data/ai/`. Everything
else (domain, UI, DI, Room) is stable Android/Jetpack and independent of these SDKs, thanks to the
interface boundaries.

## Screens

**Chat · Memory · Notes · Settings** (bottom navigation). Chat streams multimodal replies with tool
transparency; Memory manages what MindMate remembers; Notes is the local store the note tools read and
write; Settings holds the kill switches and live status (network, Nano availability, active mode).
