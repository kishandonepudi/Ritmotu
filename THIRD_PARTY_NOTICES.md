# Third-Party Notices · Ritmotu – TV Remote

> **DRAFT.** Ticket RIT-006 · Owner: legal-compliance · Gate: G5 (human Legal owner).
> Built from the *planned* stack in docs/05-ENGINEERING-STANDARDS.md, ADR-0001, ADR-0002, the product spec and the brand guidelines. `gradle/libs.versions.toml` (RIT-002) does not exist yet, so versions are TBD. When the catalog lands, this file must be checked against it entry by entry: add any missing artifact, remove any unused one, and fill in versions.
> **VERIFY** = license or copyright line not yet confirmed against the upstream LICENSE/NOTICE file at the pinned version. Every VERIFY must be cleared before G5.
> Approved licenses (CLAUDE.md §2.3, legal guidelines): Apache-2.0, MIT, BSD; OFL-1.1 for fonts only. Anything else goes to the CTO and Legal owner first.

## 1. Libraries shipped in the app

| Component (planned artifacts) | License | Copyright line | Upstream | Status |
|---|---|---|---|---|
| Kotlin standard library (`org.jetbrains.kotlin:kotlin-stdlib`) | Apache-2.0 | Copyright JetBrains s.r.o. and Kotlin Programming Language contributors | https://github.com/JetBrains/kotlin | VERIFY copyright line and NOTICE |
| Kotlin coroutines (`org.jetbrains.kotlinx:kotlinx-coroutines-core`, `-android`) | Apache-2.0 | Copyright JetBrains s.r.o. and Kotlin Programming Language contributors | https://github.com/Kotlin/kotlinx.coroutines | VERIFY copyright line |
| AndroidX core, activity-compose, lifecycle, navigation-compose | Apache-2.0 | Copyright The Android Open Source Project | https://developer.android.com/jetpack/androidx · source https://android.googlesource.com/platform/frameworks/support | OK (confirm per artifact via POM) |
| Jetpack Compose (BOM, ui, foundation, material3, material-icons if used) | Apache-2.0 | Copyright The Android Open Source Project | https://developer.android.com/jetpack/compose · same source repo | OK (confirm per artifact via POM) |
| AndroidX DataStore (`androidx.datastore:datastore-preferences` / `datastore`) | Apache-2.0 | Copyright The Android Open Source Project | https://developer.android.com/jetpack/androidx/releases/datastore | OK |
| AndroidX Security Crypto (`androidx.security:security-crypto`, EncryptedFile) | Apache-2.0 | Copyright The Android Open Source Project | https://developer.android.com/jetpack/androidx/releases/security | VERIFY artifact status – see note A |
| Hilt / Dagger (`com.google.dagger:hilt-android`, `hilt-compiler` via KSP; `androidx.hilt:hilt-navigation-compose`) | Apache-2.0 | Copyright The Dagger Authors (AndroidX parts: The Android Open Source Project) | https://github.com/google/dagger | OK; compiler is build-time only |
| Protocol Buffers Java Lite runtime (`com.google.protobuf:protobuf-javalite` 4.36.2) – ATV v2 framing (RIT-012) | BSD-3-Clause | Copyright Google Inc. (also LLC) | https://github.com/protocolbuffers/protobuf | VERIFY exact copyright years/holder at pinned version |
| Tink for Android (`com.google.crypto.tink:tink-android` 1.24.0) – Keystore-wrapped AEAD for pins/keys (D-016, RIT-012) | Apache-2.0 | Copyright Google LLC – VERIFY | https://github.com/tink-crypto/tink-java | VERIFY copyright line, NOTICE and transitive deps |
| dadb (`dev.mobile:dadb:2.0.0`) – Fire TV ADB transport (ADR-0002, D-027, RIT-014) | Apache-2.0 | VERIFY (repo owner: mobile.dev / mobile-dev-inc) | https://github.com/mobile-dev-inc/dadb | In catalog. Transitive: Okio 2.10.0 (Apache-2.0), kotlin-stdlib-jdk8 (Apache-2.0). VERIFY copyright line |
| Google Play Billing Library (`com.android.billingclient:billing-ktx`) – D-012 | **Not open source.** Distributed under Google's Android SDK / Play terms – VERIFY | Google LLC | https://developer.android.com/google/play/billing | **Flagged to CTO + Legal owner – see note B** ⚖️ |

Transitive dependencies (for example `kotlinx-coroutines` pulled by AndroidX, Okio pulled by dadb, Guava `listenablefuture` stubs) must also be listed once the license report exists (section 4).

## 2. Fonts and icons bundled in the app

| Asset | License | Copyright line | Upstream | Status |
|---|---|---|---|---|
| Plus Jakarta Sans (headings) | SIL Open Font License 1.1 | Copyright 2020 The Plus Jakarta Sans Project Authors | https://github.com/tokotype/PlusJakartaSans | VERIFY copyright line and any Reserved Font Name |
| Inter (UI text) | SIL Open Font License 1.1 | Copyright (c) 2016 The Inter Project Authors | https://github.com/rsms/inter | VERIFY Reserved Font Name (none expected) |
| Material Symbols Rounded (icons) | Apache-2.0 | Copyright Google LLC | https://github.com/google/material-design-icons · https://fonts.google.com/icons | OK; VERIFY delivery form (font file vs. vector drawables) |

## 3. Build-time and test-only tools (not shipped in the APK)
Listed for completeness. They do not create in-app notice obligations, but their licenses are still checked.

| Tool | License | Upstream | Status |
|---|---|---|---|
| Kotlin Symbol Processing (KSP) | Apache-2.0 | https://github.com/google/ksp | OK |
| detekt | Apache-2.0 | https://github.com/detekt/detekt | OK |
| ktlint | MIT | https://github.com/pinterest/ktlint | OK |
| ktlint Gradle plugin (`org.jlleitschuh.gradle.ktlint`) | MIT – VERIFY | https://github.com/JLLeitschuh/ktlint-gradle | VERIFY |
| Kover | Apache-2.0 | https://github.com/Kotlin/kotlinx-kover | OK |
| protoc compiler (`com.google.protobuf:protoc` 4.36.2) | BSD-3-Clause | https://github.com/protocolbuffers/protobuf | OK; generates code from our own `.proto` only |
| Protobuf Gradle plugin (`com.google.protobuf` 0.10.1) | BSD-3-Clause – VERIFY | https://github.com/google/protobuf-gradle-plugin | VERIFY |
| Android Gradle Plugin | VERIFY (Apache-2.0 source; binary under Android SDK terms) | https://developer.android.com/build | VERIFY |
| Test libraries (JUnit, Turbine, MockK, etc.) | TBD when chosen. JUnit 4 is EPL-1.0: acceptable for test-only use only if the CTO + Legal owner agree, never shipped | – | Pending catalog |

## 4. How this file is kept up to date
1. Every PR that changes `gradle/libs.versions.toml` or adds a font/icon asset must update this file in the same PR (Definition of Done, CLAUDE.md §5).
2. A Gradle license report runs on each catalog change and in CI, and fails the build on any license outside the approved list. Proposed tool: `app.cash.licensee` (Apache-2.0) with an allow-list of Apache-2.0, MIT, BSD-2/3-Clause, plus explicit per-artifact exceptions approved by the Legal owner (for example Play Billing, if accepted). The CTO picks the tool and wires it in a separate ticket; legal-compliance does not edit build files.
3. legal-compliance compares the report output with this file before each release (gate G5) and flags any non-approved license to the CTO.
4. The in-app "Open-source licenses" screen (legal guidelines) is generated from the same data, so the app and this file never drift apart.

## 5. Obligations checklist (must be met in the shipped app)
**Apache-2.0** (Kotlin, coroutines, AndroidX, Compose, Hilt/Dagger, dadb, Material Symbols, Okio):
- Ship a copy of the Apache License 2.0 text (in-app licenses screen).
- Keep every copyright notice from the upstream source.
- If an upstream artifact ships a `NOTICE` file, reproduce its attribution text in the in-app licenses screen. VERIFY for each artifact at its pinned version (check the JAR/AAR `META-INF` and the repo root).
- If we modify any Apache-licensed file (not planned), mark it as changed.
- No trademark rights are granted: do not use upstream names or logos as Ritmotu branding (also CLAUDE.md §2.2).

**BSD-3-Clause** (protobuf-javalite):
- Reproduce the copyright notice, the list of conditions and the disclaimer in the in-app licenses screen.
- Do not use Google's or the contributors' names to endorse or promote Ritmotu.

**SIL OFL 1.1** (Plus Jakarta Sans, Inter):
- Bundle the copyright notice and full OFL text with the fonts (brand guidelines: "Bundle the fonts with their licenses"). The in-app licenses screen satisfies this.
- Do not sell the font files on their own. Embedding them in the app is allowed.
- If we modify or subset a font in a way that counts as a "Modified Version", do not use any Reserved Font Name for it. VERIFY whether either font declares one.
- Derivative font files must stay under OFL 1.1.

## Notes
**A. EncryptedFile / security-crypto.** AndroidX has announced the deprecation of `androidx.security:security-crypto` – VERIFY current status. This is not a license problem (it is Apache-2.0), but CLAUDE.md §2.4 and ADR-0001 rely on it. QUESTION to CTO / security-engineer: confirm the storage approach before RIT-002 pins it.

**B. Play Billing Library.** It is a closed-source Google binary, not under Apache/MIT/BSD. CLAUDE.md §2.3 and RIT-006 allow only those licenses, yet D-012 and the spec require Play Billing. It is Google's own SDK used as intended (we copy no code), so it is likely acceptable, but the written rule does not cover it. NEEDS-DECISION: the CEO (owner of CLAUDE.md) to approve a documented exception for official Google Play SDKs, with counsel to confirm the license terms. ⚖️

---
Full license texts: Apache-2.0 https://www.apache.org/licenses/LICENSE-2.0 · BSD-3-Clause https://opensource.org/license/bsd-3-clause · OFL-1.1 https://openfontlicense.org

## Reference implementations (no code included)
Protocol behaviour was studied, never copied, from: tronikos/androidtvremote2 (Apache-2.0), louis49/androidtv-remote (MIT), Home Assistant androidtv_remote (Apache-2.0). See docs/legal/atv-provenance.md.
