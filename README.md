<h1 align="center">Curio</h1>

<p align="center">
  <strong>Collect your ideas and Claude's suggestions in one place, from spark to shipped.</strong><br>
  A personal Android app built with Kotlin and Jetpack Compose.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/platform-Android-3DDC84.svg" alt="Platform: Android">
  <img src="https://img.shields.io/badge/language-Kotlin-7F52FF.svg" alt="Language: Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="UI: Jetpack Compose">
</p>

---

Curio is a personal Android app for gathering ideas—both your own and proposals generated with Claude—and tracking each item through its lifecycle until it takes shape.

## Project Structure

| Path | Description |
| --- | --- |
| `app/` | Android application (Kotlin, Jetpack Compose, Room) |
| `server/` | Companion server on Cloudflare Workers (TypeScript), in progress for v0.3.0 |
| [docs/](docs/README.md) | Architecture, specifications, release plan, and screen designs |
| `scripts/` | Lightweight static verification (`check.py`) |

## Getting Started

### Prerequisites

- **JDK 21**
- **Android SDK** with `ANDROID_HOME` configured
- A **UTF-8 locale** on Linux (e.g., `LC_ALL=C.UTF-8`), as unit tests include Japanese test names

### Build & Run Checks

```sh
python3 scripts/check.py   # Fast static checks (links, secrets, conventions)
./gradlew ci               # Formatting, Android/Compose lint, tests, and APK build
./gradlew ktlintFormat     # Auto-format Kotlin source files
```

The server has its own checks (`npm run ci`); see [server/README.md](server/README.md). GitHub Actions CI runs the same commands, skipping the parts a pull request does not touch.

### Installing on a Device

For daily device installs, use a minified release APK:

- Download the `curio` artifact produced by CI on `develop`, or
- Build locally with `./gradlew :app:assembleRelease` (outputs to `app/build/outputs/apk/release/`).

> Pull request CI builds only the debug APK (`curio-debug`) to keep feedback fast.

### Consistent Signing Key for CI Builds

To overwrite existing CI APK installs without losing on-device data, generate a stable keystore, place it at `app/debug.keystore` (gitignored), and store its base64-encoded contents in the repository secret `DEBUG_KEYSTORE_BASE64`:

```sh
keytool -genkeypair -keystore app/debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -validity 10950 -dname "CN=Curio Debug"
base64 -w0 app/debug.keystore   # On macOS: base64 -i app/debug.keystore
```

## Documentation

- [docs/README.md](docs/README.md) — Documentation map and single-source-of-truth rules
- [docs/design.md](docs/design.md) — Product design, workflows, and item state transitions
- [docs/spec.md](docs/spec.md) — Database schema, MCP tools, API, sync, and authentication
- [docs/plan.md](docs/plan.md) — Release milestones and task breakdown
- [AGENTS.md](AGENTS.md) — Contributor and agent guidelines
