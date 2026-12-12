# Q-ORCHESTRA

Phase 1 starter repository for the Q-ORCHESTRA agentic quantum-circuit platform.

## What Phase 1 includes
- FastAPI backend with health and configuration endpoints.
- Shared `QState` schema based on the Phase 1 architecture document.
- LangGraph workflow skeleton with a real compiled graph.
- Qiskit + Qiskit Aer demonstration circuit and simulation endpoint.
- Provider-independent OpenAI-compatible chat API adapter (disabled until configured).
- Native Android/Kotlin/Jetpack Compose shell with five destinations and backend health check.
- GitHub Actions Android debug-APK build.
- Render Blueprint for backend deployment.

**This is a Phase 1 foundation, not the completed seven-agent product.** The agent modules, optimization arena, durable database, authentication, production observability, and full UI workflows are later milestones.

## Repository layout
```text
Q-ORCHESTRA/
├── android-app/          # Native Android app
├── backend/              # FastAPI, LangGraph, Qiskit
├── .github/workflows/    # Cloud APK build
├── render.yaml           # Render service blueprint
├── .env.example
└── README.md
```

## Requirements
- Python 3.11
- Java 17
- Android Studio with Android SDK (API 36 recommended)
- Git
- A GitHub account for cloud APK builds
- A Render account for backend hosting

## 1. Run the backend locally (Windows PowerShell)
Open PowerShell in the repository root:

```powershell
cd backend
py -3.11 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
Copy-Item .env.example .env
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

If PowerShell blocks activation, use:
```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Check:
- http://127.0.0.1:8000/health
- http://127.0.0.1:8000/docs
- http://127.0.0.1:8000/api/v1/system/info
- POST http://127.0.0.1:8000/api/v1/quantum/demo (JSON: `{"shots": 512}`)

The first install can take several minutes because Qiskit/Aer include compiled dependencies.

## 2. Configure an AI API (optional in Phase 1)
Copy `backend/.env.example` to `backend/.env` and set:
- `LLM_BASE_URL` to the provider's OpenAI-compatible chat-completions endpoint.
- `LLM_API_KEY` to the secret key.
- `LLM_MODEL` to a model name supported by that provider.

The starter adapter is provider-independent and uses the OpenAI-compatible `/chat/completions` request format. It does not call an AI provider unless all required settings are configured. Keep keys only in backend environment variables; never put them in Android source code, Git, or the APK.

## 3. Open the Android app
1. Open Android Studio.
2. Choose **Open** and select `android-app`.
3. Allow Android Studio to sync Gradle and install any requested SDK components.
4. Run the `app` configuration on an emulator or USB-connected Android phone.

The app currently uses `http://10.0.2.2:8000/` for the Android emulator. For a physical phone on the same Wi-Fi network, change `API_BASE_URL` in `android-app/app/build.gradle.kts` to the development computer's LAN address, for example `http://192.168.1.20:8000/`. Keep the trailing slash. Both devices must be on the same network and the computer firewall must allow port 8000.

For a deployed backend, change `API_BASE_URL` to the HTTPS Render service URL, ending in `/`.

**Cleartext HTTP is enabled only for the Phase 1 local-development build.** Before release, use HTTPS only and remove the cleartext allowance.

## 4. Build an APK locally
After Android Studio has synced the project, use its Terminal in `android-app`:

```bash
gradle assembleDebug
```

Output:
`android-app/app/build/outputs/apk/debug/app-debug.apk`

Android Studio may create the Gradle wrapper on first setup. For reproducible local command-line builds, generate and commit the wrapper using the Gradle version configured in the project (8.13):
```bash
gradle wrapper --gradle-version 8.13
```
Then use `./gradlew assembleDebug` (macOS/Linux) or `.\gradlew.bat assembleDebug` (Windows).

## 5. Build an APK with GitHub Actions
1. Create a new **private** GitHub repository named `Q-ORCHESTRA`.
2. Upload/push the contents of this folder to the repository root (not the parent folder).
3. Open the repository's **Actions** tab.
4. Run **Build Android debug APK** or push a commit to `main`.
5. Download the `Q-ORCHESTRA-debug-apk` artifact from the completed workflow.

The cloud workflow builds a debug APK for development/testing. A signed release APK/AAB and secure signing-key management are later release tasks.

## 6. Deploy the backend to Render
1. Push this repository to GitHub.
2. In Render, choose **New → Blueprint** and connect the repository.
3. Render reads `render.yaml`. Confirm the service settings and deploy.
4. Set `LLM_BASE_URL`, `LLM_API_KEY`, and `LLM_MODEL` in the Render service's Environment page when you choose a provider.
5. Copy the deployed HTTPS URL into the Android `API_BASE_URL`, then rebuild the APK.

Render's starter plan and instance limits can affect cold starts and long-running simulation workloads. Do not assume a free instance is suitable for production or heavy quantum jobs.

## 7. Tests
From `backend` with the virtual environment active:
```powershell
pytest
```

## Security and engineering notes
- Never commit `.env`, API keys, database passwords, or signing keys.
- `.env.example` contains placeholders only.
- CORS is open for Phase 1 development; restrict allowed origins before production.
- The demo circuit is a small educational simulation, not a quantum-hardware execution.
- The current LangGraph workflow is a minimal orchestration proof, not the full agent team.
- The QState schema preserves the source document's named fields; its `approval` value is a workflow gate, not proof of external hardware authorization.
- No database persistence is wired in Phase 1. LangGraph in-memory execution is not durable across process restarts.
