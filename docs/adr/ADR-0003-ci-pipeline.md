# ADR-0003: CI pipeline (GitHub Actions)
**Status:** Accepted (G2 approved by CEO, 2026-12-06) · **Date:** 2026-12-06 · **Owner:** cto-architect

## Context
CLAUDE.md §8a and Standards require the strict order **build → code review → fix → build → test**. Tests must not run before review approval and a green build of the fixed commit. Secrets must never live in git (CLAUDE.md §6). G6 requires 1 human reviewer plus green CI before merge to `main`.

## Decision
Three workflows on GitHub-hosted `ubuntu-latest`, JDK 17 (Temurin), with `gradle/actions/setup-gradle` caching:

1. **`build.yml`**, on `pull_request` (opened/synchronize) and `push` to `main`
   `./gradlew assembleDebug lint detekt ktlintCheck`, then upload the lint/detekt SARIF reports.
   Required check name: **`build`**. Any new push restarts it, so the fixed commit is always rebuilt.
2. **Review gate:** no workflow. It is enforced by branch protection.
   An agent reviewer comments, then the human approves with a GitHub review. "Dismiss stale approvals on new commits" is **on**, so every fix needs a re-approval of the changed lines.
3. **`test.yml`**, on `pull_request_review` (`submitted`, state `approved`) and `workflow_dispatch`
   - Job `gate`: through the API, check that (a) the PR's head SHA has a successful `build` check and (b) the latest approval is for that same head SHA. If either fails, stop. That means no tests before approval and green build.
   - Job `test` (needs `gate`): `./gradlew testDebugUnitTest koverVerify`, then instrumented/Compose tests on an emulator (`reactivecircus/android-emulator-runner`, API 26 + latest).
   - It publishes a commit status **`tests`** on the head SHA. A failure sends the work back to the fix step, and a new push resets the approval and the build.
4. **`release.yml`**, on tag `v*.*.*` with manual approval through GitHub Environment `release` (G7 reviewers: Release owner + CEO)
   `bundleRelease`, signed with the upload key, then upload to the Play **internal** track. Promotions to other tracks stay manual.

**Branch protection on `main`:** PR required; required checks `build` + `tests`; 1 human approval; stale approvals dismissed; linear history; no force-push; no admin bypass; CODEOWNERS for `docs/adr/`, `.github/`, `assets/brand/` and `THIRD_PARTY_NOTICES.md`.

**Secrets:**
- These live only in GitHub Environment `release`: `UPLOAD_KEYSTORE_B64`, `UPLOAD_KEYSTORE_PASSWORD`, `UPLOAD_KEY_ALIAS`, `UPLOAD_KEY_PASSWORD`, and `PLAY_SERVICE_ACCOUNT_JSON`. The `release` environment is restricted to `v*` tags with required reviewers.
- PR workflows get **no** secrets. `pull_request` from forks runs with read-only `GITHUB_TOKEN`, and we never use `pull_request_target`.
- Workflows set `permissions:` at least privilege (`contents: read` by default; `statuses: write` and `pull-requests: read` only in `test.yml`).
- Third-party actions are pinned to a full commit SHA, and Dependabot updates the actions and the Gradle catalog weekly.
- The keystore is decoded to `$RUNNER_TEMP` and deleted in an `always()` step. No secret is ever echoed.
- `gitleaks` runs in `build.yml`.

## Consequences
- + The order is mechanically enforced: tests cannot report green on code that was not approved and built.
- + No signing material is reachable from PR code.
- − Every fix push needs a fresh human approval, which slows iteration. We accept that because the order is mandated.
- − Emulator tests take about 10 to 15 minutes. They run only after approval, which saves runner minutes.
- Play Store app signing (Play App Signing) holds the real signing key. CI only has the upload key.
