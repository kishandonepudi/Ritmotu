# Engineering Standards
Owner: CTO

## Stack
Kotlin (latest stable), Compose + Material 3, Hilt, Coroutines/Flow, DataStore, protobuf-lite, dadb, Gradle version catalog, KSP. JDK 17+.

## Code
- ktlint + detekt with zero warnings. No `!!`. No blocking I/O on the main thread. Every network call has a timeout.
- Never log secrets, PINs, IPs or typed text (use the `RedactingLogger`).
- Public APIs get KDoc. Strings live in resources; no hard-coded UI text.
- Comments, KDoc, commit messages and PR text are written in a plain human voice (CLAUDE.md 9b, D-035). Comment the why, not the what. Example commit: `fix(atv): re-pair only when the TV rejects our cert` with a body like "A reset after the pin check is a network blip, not a lost pairing." Not: "This commit ensures robust handling of..."

## Pipeline order (strict, saves time and tokens)
1. **Build**: the author implements and runs `./gradlew assembleDebug assembleDebugAndroidTest lint detekt ktlintCheck`. It must be green.
2. **Code review**: a reviewer agent and a human review the diff. They read it only; nothing is run.
3. **Fix**: the author fixes every review comment, and the reviewer re-checks only the changed lines.
4. **Build again**: CI is green on the fixed commit.
5. **Test, only now**: QA runs unit tests (`./gradlew testDebugUnitTest`), instrumented and Compose tests, then device-matrix tests.
6. Security, legal, merge and release gates follow.
Testing never starts before steps 1–4 pass. If a test fails, go back to step 3.

## Tests (written alongside the code, run at step 5)
Unit tests for logic, golden-byte tests for protocol framing and pairing hashes, Compose UI tests for screens, and a manual real-device matrix: 2 Google TV, 2 Android TV, and 3 Fire TV (Fire OS 7/8).

## Token and cost discipline for agents
- Read only the files you need. Use grep before you open whole files.
- Show diffs, not whole files. Keep handoffs to the template only.
- Never re-run a full build or test suite to "double check" when nothing has changed.
- **One Gradle build at a time on the dev laptop (D-028).** Before running gradlew, wait until no other build is running (check for a GradleWrapperMain process).
- **Real device only (D-040).** Run instrumented tests, installs and screenshots on the physical device connected over USB ADB. Never create or boot an emulator/AVD. If `adb devices` shows no physical device, stop and ask the owner to connect one.
- Never paste long logs. Quote only the failing lines.

## PR template
```
Ticket: RIT-___ | Type: feat/fix/chore
Summary (≤3 lines):
Build: green (y/n) | Review fixes applied (y/n) | Tests: run after fixes (y/n)
Permissions/SDK/data change: none | describe (needs G3)
### HANDOFF (see charter §5)
```

## Release
Every release has its notes in `docs/releases/<versionName>.md` (CLAUDE.md rule 11): version table, Play "What's new" (≤ 500 characters), full notes, tests run and a pre-release checklist. Write them before the signed build, and link them from the CHANGELOG section.

SemVer, `versionCode = major*10000+minor*100+patch`. Play App Signing, with the upload key kept in CI secrets. Tracks: internal → closed → production staged 10/50/100%. Halt the rollout if the crash-free rate drops below 99.5%.

## Pre-release cleanup (mandatory, D-025)
Before every release tag (G7), with no agent or build running:
1. `powershell -File scripts/cleanup.ps1 -DryRun` and check the list.
2. `powershell -File scripts/cleanup.ps1`. This removes project build/.gradle/.kotlin outputs, Claude temp files and tool outputs older than 24 h, and Gradle daemon logs. Add `-Deep` to also clear Gradle download caches.
3. Rebuild from clean for the release candidate (`./gradlew assembleRelease`) so the release artifact comes from a fresh build.
Never deleted: source, git, local.properties, Claude memory, the Android SDK and emulators.
