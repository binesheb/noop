# NOOP independent maintenance roadmap

**Repository:** [binesheb/noop](https://github.com/binesheb/noop)  
**Upstream:** [ryanbr/noop](https://github.com/ryanbr/noop)  
**Roadmap baseline:** 20 December 2026  
**Product direction:** maintain a faithful, independently distributed fork first. Preserve upstream attribution, license notices, product behavior and community credit. Fork-specific product changes require a documented rationale and review.

This roadmap distinguishes implemented source changes from work that still requires a release, CI evidence, or physical-device validation. A checked item is not a claim of a published or device-verified release.

## Current status (historical 20 December baseline)

For current execution decisions, see the [canonical implementation roadmap](IMPLEMENTATION-ROADMAP.md), [single-change feature register](FEATURE-ROADMAP.md#noop-r001--prioritized-single-change-ux-register), [PRD](PRD.md#noop-r001--single-change-delivery-governance-2026-12-29), and [PR/issue ledger](PR-ISSUE-TRACEABILITY.md). As of the 29 December R001 checkpoint, Android v12.1.10 is published and download verified per the release ledger; hardware confirmation is pending. The older milestones and blockers below are historical, not a current release gate. Each new functional change requires individual latest-main approval, PRD synchronization and a separately verified release; pure documentation checkpoints do not consume app versions.

- [x] Independent GitHub repository and fork identity documented.
- [x] Android and Apple in-app update endpoints target `binesheb/noop`.
- [x] Android and Swift regression tests pin the independent release endpoint.
- [x] Versioned 12.1.1 release notes prepared, including the one-time "What's New" explanation.
- [x] Source Hygiene, i18n Coverage and Tools Python CI passed for commit `9c0dd3de0175213484b8aeec84a5ccefb0082ea0`.
- [ ] Publish v12.1.1 and verify all three platform artifacts.
- [ ] Verify the one-time changelog card in installed Android and Apple builds.
- [ ] Smoke-test upgrade and update discovery on physical devices.
- [ ] Verify the independent AltStore / SideStore source end to end.

## Phase 1 — Independent distribution integrity

**Goal:** ensure every new installation and update path resolves to this fork.

- [x] Pin Android release metadata checks to the fork.
- [x] Pin Apple release metadata checks to the fork.
- [x] Add endpoint regression tests on both platforms.
- [x] Point the AltStore / SideStore manifest and iOS installation guide to this fork.
- [ ] Publish a complete v12.1.1 release.
- [ ] Confirm new release entries use fork-owned IPA URLs; retain upstream URLs only for historical releases that were originally distributed upstream.
- [ ] Validate the source JSON against the current AltStore / SideStore schema and test source refresh on-device.

**Acceptance:** no new-release endpoint, install guide or current manifest entry directs users to the upstream release feed or upstream binary. Historical provenance remains explicit.

## Phase 2 — Release engineering and artifact integrity

**Goal:** make releases repeatable and fail closed when required outputs are missing.

- [x] Versioned release notes are the source for the in-app changelog.
- [x] Release workflow now treats changelog generation and the AltStore manifest update as required gates.
- [ ] Add SHA-256 checksums for every published binary and verify them after download.
- [ ] Add a release summary that records source commit, tag, build numbers, artifact names and checksums.
- [ ] Verify the generated APK, universal macOS archive and unsigned iOS IPA are attached to the same non-prerelease tag.
- [ ] Evaluate signed provenance / attestations where the build environment and project identity make them meaningful.
- [ ] Document macOS notarization and Android signing limitations accurately; do not imply that unsigned or ad-hoc artifacts are platform-vetted.

**Acceptance:** a release cannot be marked complete if any supported platform asset, changelog entry, or AltStore manifest update is missing. Every asset has a published checksum and traceable source commit.

## Phase 3 — Security and privacy assurance

**Goal:** preserve the offline-first model and reduce supply-chain and local-input risks.

- [ ] Establish a repeatable dependency inventory and vulnerability review for Swift packages, Gradle dependencies and build tooling.
- [ ] Review GitHub Actions permissions and pin third-party actions to immutable commit SHAs.
- [ ] Add automated secret scanning and repository security checks where available.
- [ ] Review Bluetooth frame parsing, archive/CSV imports, SQLite migrations and file handling as untrusted-input boundaries.
- [ ] Re-check that update requests transmit only public release metadata requests and no health, account or device data.
- [ ] Review optional network paths against `docs/PRIVACY_SECURITY.md`; keep default-off features and user consent explicit.
- [ ] Record findings with severity, evidence, remediation, tests and residual risk.

**Acceptance:** each security finding has reproducible evidence and a verification result; no privacy claim is broader than the source and network inventory support.

## Phase 4 — Cross-platform quality

**Goal:** keep the independent distribution reliable across Android, iOS and macOS.

- [ ] Run platform build and unit-test workflows for release candidates, not only source-hygiene checks.
- [ ] Add or maintain parity tests for shared update, version comparison and changelog behavior.
- [ ] Test fresh install, upgrade, first launch, one-time changelog display and dismissal persistence.
- [ ] Test update checks with network failure, rate limiting, malformed release metadata and no newer release.
- [ ] Maintain a hardware/device smoke-test matrix with OS version, device model, build, result and date.
- [ ] Track known platform-specific limitations in release notes and installation docs.

**Acceptance:** release CI is green, and each platform's installation/update path has documented test evidence. CI alone is not treated as physical-device validation.

## Phase 5 — Sustainable fork maintenance

**Goal:** integrate upstream improvements without losing independent release control.

- [ ] Establish a regular upstream comparison and review cadence.
- [ ] Classify incoming changes as security, correctness, compatibility, feature, UI or documentation.
- [ ] Merge selectively after reviewing license, attribution, tests and platform impact.
- [ ] Keep fork-only changes in small, clearly named commits with regression tests.
- [ ] Maintain a concise changelog and decision record for every fork-specific behavior change.
- [ ] Revisit product branding only after the fork's maintenance, release and support model is stable.

**Acceptance:** upstream synchronization is deliberate, auditable and does not overwrite fork-specific update infrastructure or documentation.

## Release blockers and known constraints

1. The prepared v12.1.1 workflow requires a manual GitHub Actions dispatch; it is not triggered by a normal push.
2. The GitHub integration available to this assistant can inspect and edit repository files, but does not expose the workflow-dispatch action. A repository maintainer must start the release workflow in GitHub Actions.
3. The iOS IPA uses the production bundle identifier and can replace an existing official NOOP installation. Back up data before installing it.
4. macOS notarization and production signing are not claimed. Follow the repository's installation instructions and inspect artifacts before use.
5. The current successful CI evidence covers Source Hygiene, i18n Coverage and Tools Python CI for the recorded commit; it does not prove platform builds or physical-device behavior.

## Android workout approvals (NOOP-WA-001)

- [x] Local pending queue, approve/edit/reject/later, decision history and transactional overlap checks implemented.
- [x] Optional Android overlay and private notification fallback; existing detector remains unchanged.
- [x] Android CI debug build and unit tests passed on implementation commit `1418cf4` ([run 87](https://github.com/binesheb/noop/actions/runs/52091217806)); APK artifact uploaded.
- [x] Parity Governance CI passed after exact authority refresh ([run 43](https://github.com/binesheb/noop/actions/runs/52091795576)).
- [x] Subsequent focus-locale update verified: Android build, JVM test task and APK artifact ([run 88](https://github.com/binesheb/noop/actions/runs/52092205569)); both Tools Python jobs including Home localization ([run 127](https://github.com/binesheb/noop/actions/runs/52092205652)).
- [ ] Physical Android device: grant/revoke overlay and notification permissions, background/offload alert, restart queue, duplicate actions and confirmed workout list. See [PRD.md](PRD.md).

### NOOP-NAV-003B — include the pinned update shortcut in More search (2026-12-31)

Existing NOOP-UX-002 / FR-003 / NOOP-NAV-003: the owner wants available features and updates easy to find. Base `81cdd80632238123c0a856bc767c930f4a8cbda2`. Searching the visible localized “Check for updates” or installed version currently reports no matching features, although the pinned card is present. Count the pinned shortcut once when either of its actual localized labels matches the trimmed query, without duplicating the card, changing its controller, altering destination routes, persisted group expansion, or triggering an update automatically. Keep the fixed shortcut accessible for unrelated queries and preserve the existing no-results behavior for unmatched terms. Verify case/whitespace/localized/version matching and actual Compose search feedback, including no automatic check and disabled state. Routine compatible correction of existing discovery feature under the owner's 15:08 and 18:09 IST standing instructions; proposed patch v12.3.5 (not new navigation or update capability). Full CI, signed staging release and physical device acceptance remain separate gates.

Verification (2026-12-31): exact source `b435b7fc4c84877d91c784df22a8ee813baf48fe`; Android CI [52981879090](https://github.com/binesheb/noop/actions/runs/52981879090) passed full debug build and JVM tests, including localized action/version matching and Compose result feedback with existing disabled controller; i18n 52981878936, hygiene 52981879072, Tools Python 52981879061 and fork build 52981878946 passed. CodeQL 52981878999 Java/Kotlin, Python and Actions passed; unchanged Swift cancelled before runner allocation. Patch v12.3.5 corrects search feedback for existing update discovery. Signed staging artifact/signer/digest and physical search on device remain separate gates.

Publication verification (2026-12-31 20:37 IST): [v12.3.5](https://github.com/binesheb/noop/releases/tag/v12.3.5) tag/commit `9655cd01203ddd7a9ac5f152d0fe60480ff8760b`, guarded release [52985384286](https://github.com/binesheb/noop/actions/runs/52985384286) bump/Android/publish/queue-Apple all passed. Actual staging package `com.noop.whoop.staging`, versionCode 600 (previous 599), versionName 12.3.5-staging, existing signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`; Android APK 22801850 bytes, release-asset digest `c5a57bc397399801867ec5a094c224b8ef60b5fd9ce35884fdf349a5e9722855` matches guarded publish job downloaded checksum. Exact source-to-tag diff limited to generated versions/changelogs and release documentation; no other code changes. Physical device search/TalkBack, Apple asset qualification and upgrade acceptance remain open.

### NOOP-NAV-004 — preview features in collapsed More groups (2026-12-31)

Existing NOOP-UX-002 / FR-003 and owner request to make available features and their locations understandable. Base `081be98ef6e5db1c26c5294dc50325de9a2942ca`. Display a compact two-line preview of the actual localized destination titles beneath each collapsed group heading, in canonical order. The preview is part of the same header toggle (not new routes or actions); expanded groups show their existing rows only, search behavior and saved expansion remain unchanged. Screen readers receive the full localized title list even when visual text is ellipsized. Routine compatible discovery feature under the owner's 15:08 and 18:09 IST standing instructions; minor v12.4.0 because this adds a new user-facing collapsed-group preview capability. Verify canonical title mapping and actual Compose expand/collapse, unchanged navigation/search/persistence and full CI, then guarded signed staging release. Physical large text/foldable/TalkBack acceptance remains separate.

Verification (2026-12-31): exact corrected candidate `fb82bec43d3d92976a4382e78e2a74e11fb96619`; [Android CI 52993100826](https://github.com/binesheb/noop/actions/runs/52993100826) passed debug build/full JVM suite, including canonical source contract and actual Compose collapsed preview/expand/collapse regression. i18n 52993100894, source hygiene 52993100845, Tools Python 52993100820 and fork build 52993100806 passed. Initial i18n run 52992103420 flagged an interpolated accessibility literal; corrected by joining the actual localized labels with punctuation, not weakening the audit. CodeQL 52993100865 Java/Kotlin, Python and Actions jobs passed; unchanged Swift cancelled before runner allocation (overall workflow reported failure). Minor v12.4.0 adds a compatible visual/accessible menu preview feature; no routes, card preferences or update controller changed. Guarded signed staging and physical large-text/TalkBack acceptance remain separate.

Published and verified 2026-12-31 22:12 IST: [v12.4.0](https://github.com/binesheb/noop/releases/tag/v12.4.0), tag/commit `449896a738eda9e27755d3e6b30917a513b88b9a`, guarded release [53000121400](https://github.com/binesheb/noop/actions/runs/53000121400) bump/Android/publish/queue-Apple all passed. Actual signed staging package `com.noop.whoop.staging`, versionCode 601 (previous 600), versionName 12.4.0-staging, existing signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,803,438 bytes, SHA-256 `fc331c1d6a03e69fb5120fa1ffbab62cd7d402f0604c08970e227ece803a7d53` equals guarded publish job's actual downloaded and verified APK checksum and GitHub release asset metadata. Release is not draft/prerelease; no prior tags overwritten. Exact verified source-to-tag diff limited to generated versions, localized changelog strings and release documentation. Apple assets separately queued; no Apple installability claim. Physical device large-text/foldable/TalkBack and signed upgrade acceptance remain open.

### NOOP-UX-007D — live configured counts in card arrangement editors (2026-12-31)

Existing NOOP-UX-007 / FR-001 and owner request for understandable cards and menus. Base `0608decfd864953569d8e2b3eef0c8545c2b8313`. The shared Shown/Hidden editor headings previously did not indicate how many configured cards or sections were in each draft group. Show the exact current list sizes beside the existing localized labels using the existing translated joiner and locale-aware number formatting, with heading accessibility semantics and no extra row. Counts reflect draft configuration, not the number of currently rendered conditional cards or stored metrics. Applies to the shared Today, Key Metrics, Your Cards and Added Cards arrangement editor; existing controls, scroll constraints, save/dismiss behavior, order and selection state remain unchanged. Verify actual Compose hide/show moves, explicit zero shown/hidden, and existing persistence/boundary tests, full CI and guarded staging release. Routine compatible improvement under owner 15:08 and 18:09 IST standing instructions; minor v12.5.0 adds a new user-visible arrangement count capability. Physical visual/large text/TalkBack remains separate.

Verification (2026-12-31): exact source `8a30a17b22bc96a083754580827522c6c3fcc5e7`; [Android CI 53008340331](https://github.com/binesheb/noop/actions/runs/53008340331) passed full debug build and JVM suite including actual Compose editor hide/show and zero-count regression; i18n 53008340363, source hygiene 53008340227, Tools Python 53008340325, fork build 53008340290 passed. CodeQL 53008340313 Java/Kotlin, Python and Actions jobs all passed; unchanged Swift cancelled before runner allocation (overall workflow unsuccessful). New compatible configuration count capability warrants minor v12.5.0. Guarded signed Android staging, physical layout and TalkBack remain separate gates.

Published and verified 2027-01-01 00:00 IST: [v12.5.0](https://github.com/binesheb/noop/releases/tag/v12.5.0), tag/commit `87d1edf67fd353310db7315694658ceea8e22b84`, guarded release [53012306031](https://github.com/binesheb/noop/actions/runs/53012306031) bump/Android/publish/queue-Apple all passed. Actual signed staging package `com.noop.whoop.staging`, versionCode 602 (previous 601), versionName 12.5.0-staging, existing signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,805,746 bytes, SHA-256 `3836055e08fba8bedff5bc08fedfd3963bfed46821ec26080e6a3c2503c5eb47` equals guarded publish job actual downloaded and verified APK checksum and GitHub release asset metadata. Non-draft/non-prerelease. Exact source-to-tag diff limited to generated versions/changelog strings and release documentation; no prior tags overwritten. Apple assets separately queued, no Apple installability claim. Physical appearance/TalkBack, install upgrade and data preservation remain separate gates.

### NOOP-UX-007E — preserve unsaved Added Cards arrangement on activity recreation (2027-01-01)

Existing NOOP-UX-007 / FR-001 and owner standing approval of existing PRD improvements (31 Dec 15:08 and 18:09 IST). Base `ccb66d2ffc72cc4337fb68c607a63fa341f8c74c`. The Added Cards dialog's visibility and order lists were only remembered in composition even though the dialog-open state was saveable. Activity recreation could discard the unsaved selection and order. Retain both independent lists using the existing stable hosted card codec and saveable instance state, including explicit empty selection. Existing Done/Cancel, nested Today draft, selection preference format, metrics and routes remain unchanged. No new capability; patch v12.5.1.

Verification: exact source `31730c61bb92bf4194284abb149a94a7e9db5a16`; [Android CI 53026114976](https://github.com/binesheb/noop/actions/runs/53026114976) passed debug build and full JVM suite including Compose state restoration of reordered and explicitly empty drafts. i18n 53026114964, source hygiene 53026114981, Tools Python 53026115124 and fork build 53026114951 passed. CodeQL 53026115054 Java/Kotlin, Python and Actions passed; unchanged Swift cancelled before runner allocation (overall workflow unsuccessful). Guarded signed staging release and physical rotation/device upgrade remain separate gates.

Published and verified 2027-01-01 01:47 IST: [v12.5.1](https://github.com/binesheb/noop/releases/tag/v12.5.1), tag/commit `781c3618a9fb0e8b35f609dd07caaeb99105ed5a`, guarded release [53029615559](https://github.com/binesheb/noop/actions/runs/53029615559). First guarded Android attempt failed 44 Robolectric tests due to MavenArtifactFetcher HTTP IOException before signing; source CI was green, tag/release did not exist. Failed-job retry passed full Android tests, signed build, publish and queue-Apple; bump succeeded. Actual package `com.noop.whoop.staging`, versionCode 603 (previous 602), versionName 12.5.1-staging, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,808,050 bytes, SHA-256 `ff84629a963f9541f3250a4f0d13111f38839411407dee76544f147315b907bb` matches actual downloaded publish job checksum and GitHub release asset metadata. Non-draft/non-prerelease. Source-to-tag diff limited to release docs and generated version/changelog resources; no existing tag overwritten. Physical rotation and actual device upgrade/data preservation remain open; Apple artifacts queued separately.

### NOOP-UX-007F — restore missing optional Skin Temp in the Key Metrics editor (2027-01-01)

Existing NOOP-UX-007 / FR-001 and owner standing approval for existing PRD improvements (31 Dec 15:08 and 18:09 IST). Base `1e5ddfae40cddb0326bf723c933be7334106a796`. KeyMetric.SKIN_TEMP is an existing supported opt-in tile intentionally excluded from defaultOrder. The editor derived hidden tiles from defaultOrder and cleared them entirely on Reset, making the existing optional tile unreachable. Compute the hidden list as the exact complement of all supported entries, both initially and after Reset. Preserve saved/default layout semantics, existing Done/Cancel, rendering, and measured data. Patch v12.5.2, no new sensor or calculation.

Verification: exact source `f202f01fee1698e749b632d9941d0016facf0e21`; initial Android CI 53034243962 failed one dialog regression on composition because the test fixture lacked the localized application resource context. The follow-up test-only commit attaches the existing resource context without starting production workers. [Android CI 53035228116](https://github.com/binesheb/noop/actions/runs/53035228116) passed full debug build and JVM suite including actual editor select/reset/select/Done and exact hidden complement/default tests. Source hygiene 53035228200, i18n 53035228147, Tools Python 53035228146 and fork build 53035228178 passed. CodeQL 53035228110 Java/Kotlin, Python and Actions passed; unchanged Swift cancelled before runner allocation (overall workflow unsuccessful). Signed staging build and device acceptance remain separate.

Published and verified 2027-01-01 03:03 IST: [v12.5.2](https://github.com/binesheb/noop/releases/tag/v12.5.2), tag/commit `a05bc67c0cc974e216c97ca19a8f481f324165be`, guarded release [53039981415](https://github.com/binesheb/noop/actions/runs/53039981415). First attempt failed 46 Robolectric tests due to MavenArtifactFetcher HTTP IOException before signing; exact source CI had passed and tag/release did not exist. Failed-job retry passed full Android tests, signed build, publish and queue-Apple; bump succeeded. Actual package `com.noop.whoop.staging`, versionCode 604 (previous 603), versionName 12.5.2-staging, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,809,242 bytes, SHA-256 `6db55931b125855ac7b36071c4ba73b5ef5dc0bf40a359b9f1685bd0789c44d8` matches downloaded publish job integrity check and GitHub asset metadata. Non-draft/non-prerelease. Source-to-tag differences limited to release docs and generated version/changelog resources; no old tags overwritten. Physical device visual and actual upgrade/data preservation remain separate, and Apple assets queued separately.

### NOOP-UX-007G — retain unsaved Key Metrics customization on activity recreation (2027-01-01)

Existing NOOP-UX-007 / FR-001 and owner standing approval for routine PRD implementation (31 Dec 15:08 and 18:09 IST). Base `b340e0ab553b3401c41f73617eab7d01a36c5c4e`. The editor-open flag, shown and hidden lists, detailed selection and trend window used composition-only remember, so activity recreation dismissed the editor and discarded the in-progress draft. Use saveable instance state for all these values; restore exact ordered list tokens without default backfill into an empty hidden list. Keep Done/dismiss, persisted preference format, default layout and metrics unchanged. Patch v12.5.3.

Verification: exact source `93a041f2f22958661fbe3ea69da3ef230fd33700`; [Android CI 53048560777](https://github.com/binesheb/noop/actions/runs/53048560777) passed debug build and full JVM suite, including actual Key Metrics editor state restoration: adding Skin Temp, explicit empty hidden list, choosing Trends and 30-day window, reordering/hiding a tile, second restoration and exact Done callback without early preference write. Source hygiene 53048560771, i18n 53048560828, Tools Python 53048560799 and fork build 53048560747 passed. CodeQL 53048560787 Java/Kotlin, Python and Actions passed; unchanged Swift cancelled before runner allocation (overall workflow unsuccessful). Guarded Android staging release and physical rotate/upgrade remain separate gates.

Published and verified 2027-01-01 04:40 IST: [v12.5.3](https://github.com/binesheb/noop/releases/tag/v12.5.3), tag/commit `69894710888edc97f8011a47c5d0a4465564161d`, guarded release [53051766321](https://github.com/binesheb/noop/actions/runs/53051766321) bump, Android unit tests and signed build, publish and queue-Apple all succeeded on the first attempt. Actual package `com.noop.whoop.staging`, versionCode 605 (previous 604), versionName 12.5.3-staging, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,811,754 bytes, SHA-256 `ca15b1aee6318e475f00d187c55d58e31585892c9377b1a07e4a73e4fb04ec21` matches downloaded publish-job checksum and GitHub asset metadata. Non-draft/non-prerelease. Source-to-tag differences limited to generated versions/changelog resources and release documentation; no existing tags overwritten. Physical device rotation, appearance and actual upgrade/data-preservation remain separate. Apple assets queued separately.

### NOOP-NAV-003C — Multi-word More search (v12.6.0)

Authorized under existing NOOP-UX-002 / FR-003 / NOOP-NAV-003 and owner navigation/discoverability direction. A compatible new capability warrants a MINOR release. All whitespace-separated terms must match the localized destination and/or its own group label, in any order; a full group-label match retains its destinations. Pinned Software Update matches across action and installed version. Literal matching avoids interpreting regular expressions. No canonical routes, persisted expansion, update checks/consent or health data changed.

Source `91da7ddcdc9c540d9e9ee44c0733fce29181f5b4` (base `b7f2aca012c5a594a34c5c532d8585e6c93a2227`): Android debug build and JVM tests [53055308253](https://github.com/binesheb/noop/actions/runs/53055308253) passed, including reordered terms, mixed group/destination labels, localized labels, nonbreaking whitespace, unrelated siblings, literal metacharacters, empty and unknown searches and pinned update-count/consent regression. Hygiene 53055308181, i18n 53055308215, Tools Python 53055308204, fork 53055308217 and all four CodeQL 53055308246 languages passed. Concurrent `f8eba28a4f5e6aff4e72ffa31024c71b237b19d8` changed only AltStore source metadata for the previous release; preserved. Guarded Android staging release and real-device search/accessibility/upgrade acceptance remain separate gates.

Published and verified 2027-01-01 05:42 IST: [v12.6.0](https://github.com/binesheb/noop/releases/tag/v12.6.0), tag/commit `cafb3302bd9446cbca3b3536132073b70b0f991d`, guarded [release 53058414220](https://github.com/binesheb/noop/actions/runs/53058414220) bump, Android unit tests/signed build, publish and queue-Apple all passed on the first attempt. Actual APK package `com.noop.whoop.staging`, versionCode 606 (previous 605), versionName 12.6.0-staging, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`, 22,812,134 bytes and SHA-256 `b57d35fd8d0fba153da283c7cc1c18c9fed4ecf82c7d4eec074d5f89ed3a909a` matches the downloaded publish-job checksum and release asset metadata. Non-draft/non-prerelease, previous tags preserved. Source-to-tag differences limited to prior release AltStore metadata, release docs and generated versions/changelog resources. Physical-device search/accessibility and upgrade/data-preservation remain separate; Apple assets queued.

### NOOP-UX-007H — Retain unsaved Your Cards customization through activity recreation (v12.6.1)

Existing NOOP-UX-007 / FR-001 and owner standing PRD approval. Fix editor-open state and exact ordered Shown/Hidden draft lists using saveable instance state and stable DashboardCard raw IDs. An explicitly empty Hidden list remains empty, rather than falling back to the nonempty saved preference default. Preserve Done/dismiss, at-least-one-shown constraint, defaults, persisted preference format, data and routes. PATCH for corrected existing behavior.

Base `99e96185eee632e4cf531f3b2c73db7099073185`, Android source `001b50b4923aebd18009d64ecc726603a7558ce0`: [Android CI 53062881555](https://github.com/binesheb/noop/actions/runs/53062881555) debug build and full JVM tests passed, including real Compose editor open state, show Coach, empty Hidden after restoration, reorder Coach/hide HRV, restore and exact Done callback without early save. Tools Python 53062881616 failed two positive synthetic parity tests because the fixture's expiry was hardcoded 2026-12-31. Test-only correction `0b99acebe8693850eee356e352bbccaa9aaae8ff` makes that synthetic fixture expiry calendar-relative; explicit expired-disposition regression and production ratchet remain unchanged. Android code blobs unchanged. Corrected source hygiene 53064772468, i18n 53064772477, fork 53064772449, Tools Python 53064772460, Parity Governance 53064772491 passed. CodeQL 53064772559 Java/Kotlin, Python and Actions passed; unchanged Swift cancelled before runner allocation (overall workflow unsuccessful). Guarded Android staging release and physical rotate/accessibility/upgrade remain separate gates.

Published and verified 2027-01-01 07:14 IST: [v12.6.1](https://github.com/binesheb/noop/releases/tag/v12.6.1), tag/commit `547d45f8027d714f7de925197e9419473d844b15`, guarded [release 53069379555](https://github.com/binesheb/noop/actions/runs/53069379555) bump, Android unit tests/signed build, publish and queue-Apple all passed first attempt. Actual package `com.noop.whoop.staging`, versionCode 607 (previous 606), versionName 12.6.1-staging; established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. APK 22,815,266 bytes, SHA-256 `4f6b2ebcdb0e8226766522bf9babf88071a4b1340b139387e4b5a9e397733269` matches downloaded publish-job checksum and GitHub asset metadata. Non-draft/non-prerelease; source-to-tag differences limited to release documentation and generated version/changelog resources. No existing tags overwritten. Physical rotation, large-text accessibility and upgrade/data-preservation remain separate; Apple assets queued.

### NOOP-UX-007I — Keep Key Metrics editor actions reachable on constrained screens (v12.6.2)

Existing NOOP-UX-007 / FR-001 and owner usability/PRD approval. Key Metrics contains additional trend controls but previously gave its scrolling list unweighted height before the Reset and Done footer. Reserve the fixed header, trend controls and footer first, using the proven Today layout editor's weighted non-filling scroll-list pattern. Keep controls, selected tiles, preference format, Done/Reset semantics and measured data unchanged. PATCH, an existing layout correction.

Source `dc3f8ac53aa28e73b195825d31d8968d263348c9` (base `0c3a467035ae6658af130d070316efc59b7844da`). [Android CI 53076609802](https://github.com/binesheb/noop/actions/runs/53076609802) debug build/full JVM tests passed, including real Compose Key Metrics editor at 420 × 520 dp with both trend controls, displayed Reset/Done before and after scrolling to add Skin Temp, exact Done callback and unchanged trend selection, no early save. Source hygiene 53076609677, i18n 53076609700, Tools Python 53076609684, fork 53076609727 and all four CodeQL 53076609784 languages passed. Guarded signed staging release, physical fold/large-text/TalkBack acceptance and data-preserving upgrade remain separate.

Publication verified 2027-01-01 08:49 IST: [v12.6.2](https://github.com/binesheb/noop/releases/tag/v12.6.2), signed staging Android APK, guarded run [53080169927](https://github.com/binesheb/noop/actions/runs/53080169927) all four jobs passed. Tag `96ae66b93701956fa9441a5695efd6a6c2c16f27`; package `com.noop.whoop.staging`, versionCode 608, versionName `12.6.2-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum verified against published asset: `d1751f96882f5f1f43dc2416624de6ebb64f6316b583fe3cc4ec13c3a30b5737` (22,816,622 bytes). Physical-device acceptance and separately queued Apple builds remain unverified.

### FR-004A — Reachable workout approval edit fields on constrained screens (v12.6.3)

Existing FR-004 owner-approved individual workout review [#72](https://github.com/binesheb/noop/issues/72). On constrained heights, the edit dialog's three unscrollable fields and validation message could be clipped. Place only the real edit fields and error inside a vertical scroll container; the existing Material dialog retains confirmation and cancellation slots, saved edit values, exact unchanged timestamp seconds and decision callbacks. No detector, scoring, BLE, journal, persistence or schema change. PATCH, correcting existing UI behavior.

Source `78ccb80571b0d69dea2e7887a4c96071427a97a4` (starting base `20f7a106fc5ee5d947882466e2c692657bfdf043`; concurrent AltStore metadata preserved). Initial Android CI 53082991332 failed because the Robolectric platform dialog did not idle at setContent; no assertion ran. Corrected test exercises the actual production scrollable field content in a bounded 170 dp container, reaching start/end/type and validation message while preserving draft values. [Android CI 53084321081](https://github.com/binesheb/noop/actions/runs/53084321081) full JVM tests/debug build passed, i18n 53084321162, hygiene 53084321059, Tools Python 53084321159, fork 53084321174, and all four CodeQL 53084321062 analyses passed. Material confirmation/cancellation slots and edit validation are unchanged from the previously released code. Physical full dialog, keyboard, large text and rotation acceptance remain open, as do actual signed staging publication and upgrade verification.

Publication verified 2027-01-01 10:10 IST: [v12.6.3](https://github.com/binesheb/noop/releases/tag/v12.6.3), [guarded run 53088516258](https://github.com/binesheb/noop/actions/runs/53088516258) all four jobs passed. Tag `972d31e73f60ed7127f89481a43aaac59eb9d102`; package `com.noop.whoop.staging`, versionCode 609, versionName `12.6.3-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `e031ed103cfa62c024c5b33ccc64b8086a6c2954f23c6cabbeb811fa78c2d4f2` (22,818,626 bytes). Physical-device full dialog/IME, upgrade acceptance and independently queued Apple builds remain unverified.

### FR-023A — Coalesce overlapping workout discovery retries (v12.6.4)

Existing FR-023 owner-approved muted background activity and actionable errors [#73](https://github.com/binesheb/noop/issues/73). Previously, repeated taps on Retry could launch several serialized scans while the original scan lock was held. Allow only one explicit retry to wait for or run the existing scan; recheck the unresolved error inside that lock so a dismissed error or successful background scan is not retried. Failure/cancellation releases the separate retry gate. Regular scheduled and post-sync scans, data, scoring, BLE, approval journal and notification behavior remain unchanged. PATCH, existing reliability correction.

Source `091200f5ae12742a203f221aa5dfb3914c08f795` (base `ca371cf8dbf8834e45ad65802c4e974811fed81b`). [Android CI 53094662910](https://github.com/binesheb/noop/actions/runs/53094662910) debug build and full JVM tests passed, including deterministic coroutine tests of overlapping retry rejection, subsequent retry after failure/cancellation, and unresolved-only permission. Source hygiene 53094662886, i18n 53094662881, Tools Python 53094662867, fork 53094662906 and all four CodeQL 53094662898 analyses passed. Guarded signed staging publication and physical concurrent discovery/error/dismiss acceptance remain separate.

Publication verified 2027-01-01 11:29 IST: [v12.6.4](https://github.com/binesheb/noop/releases/tag/v12.6.4), [guarded run 53096695151](https://github.com/binesheb/noop/actions/runs/53096695151) all four jobs passed. Tag `3b47bf6dca4adc985823813a9b9fe8120611d38c`; package `com.noop.whoop.staging`, versionCode 610, versionName `12.6.4-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `8f3a586a3ed839d255ac5e6946190f7939348a61f43a428663def9b4d786cc0f` (22,821,022 bytes). Physical concurrent retry/error/dismiss, device upgrade and independently queued Apple builds remain unverified.

### NOOP-NAV-004A — Actual destination counts in More group headers (v12.7.0)

Existing NOOP-UX-002 / NOOP-NAV-004 and owner request to make available features and their locations easy to understand. Add the exact canonical group's destination count alongside its current localized title, in both expanded and collapsed headers; use the existing translated count joiner and locale-aware integers. Include the same visible count in the accessibility description. Counts represent existing navigation destinations, not claims of device capability or newly enabled features. Preview, saved expansion, search behavior/results, pinned update card, all routes and preferences remain unchanged. MINOR: new compatible, user-visible group summary capability.

Source `edd54733286dd7a8681609d725d39e16d65fab99` (base `b52b80c89757c7e56c44a486c919f0aaf211443b`). [Android CI 53100603681](https://github.com/binesheb/noop/actions/runs/53100603681) passed debug build/full JVM tests, including real Compose header with visible and accessible count through expand/collapse and canonical group-size source contract. i18n 53100603770, source hygiene 53100603766, Tools Python 53100603793, fork 53100603708 and all four CodeQL 53100603703 analyses passed. Guarded signed staging publication, physical large-text/foldable and TalkBack acceptance remain separate.

Publication verified 2027-01-01 12:42 IST: [v12.7.0](https://github.com/binesheb/noop/releases/tag/v12.7.0), [guarded run 53103946565](https://github.com/binesheb/noop/actions/runs/53103946565) all four jobs passed. Tag `4ff9e543929d2f4a2901c8374e20aae5075fceb6`; package `com.noop.whoop.staging`, versionCode 611, versionName `12.7.0-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `c2caf2c9f929217ad93e7422aea4dbedfe619b5eec5bcaae7d62703bf03ff26d` (22,822,962 bytes). Physical large-text/foldable, TalkBack and upgrade acceptance and independently queued Apple builds remain unverified.

### FR-005B-UI-001 — Keep long backup progress details reachable (1 Jan 2027)

Existing owner-approved FR-005B ([#65](https://github.com/binesheb/noop/issues/65)) responsive backup progress correction; no new approval or scope. The shared backup merge dialog now scrolls its existing progress/details body independently of confirmation/cancellation actions. Exact messages, elapsed and estimated time, determinate/indeterminate progress, transaction and import/restore behavior remain unchanged. Actual production body exercised in a bounded 100dp Compose regression test with a long status; elapsed and approximate remaining time remain reachable.

Source `1733fcc9cf5a92dac1e84c7813914d72d02e85b5`: Android build/JVM 53107185794, i18n 53107185769, hygiene 53107185895, Tools Python 53107185817, fork source check 53107185779 and all four CodeQL 53107185887 analyses passed. PATCH because this corrects reachability of existing progress information. Guarded signed staging release and real full-dialog/device short-screen, keyboard, fold, rotation and accessibility acceptance remain separate. No real backup or user data exercised.

Publication verified 2027-01-01 13:54 IST: [v12.7.1](https://github.com/binesheb/noop/releases/tag/v12.7.1), [guarded run 53111104500](https://github.com/binesheb/noop/actions/runs/53111104500) all four jobs passed. Tag `c7ffae8207d5425a980c0a241805d7550bff5863`; package `com.noop.whoop.staging`, versionCode 612, versionName `12.7.1-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `1f971da16a971c43732d0d7e94c6256787843562f3d4adf7dfed12f7891a3e1b` (22,824,406 bytes). Full physical-dialog, short/folded screen, large text, TalkBack, rotation, upgrade and independently queued Apple builds remain unverified.

### FR-003-ETA-001 — Honest Android update download rate and ETA (1 Jan 2027)

Existing owner-approved NOOP-UPD-001 / FR-003 ([#54](https://github.com/binesheb/noop/issues/54)) measured transfer speed and approximate ETA correction. The rate now samples monotonic elapsed time after a successful read and write (including time spent waiting for that chunk), rather than using the preceding timestamp. Positive incomplete estimates round up to at least one second; ETA is absent before measurement and after all bytes arrive for the separate verification stage. Actual byte counts, download limits, endpoint/redirect validation, timeouts, cancellation, SHA-256/package/version/signing verification, and native user-confirmed installer remain unchanged. Two focused JVM tests cover rate measurement, rounding, no/invalid measurement and completed or invalid counts.

Source `91096ee33d4f6c8eda391d9fdd1282094417ef62`: Android build/JVM 53114030184, i18n 53114030171, hygiene 53114030227, Tools Python 53114030268, fork source check 53114030265 and all four CodeQL 53114030283 passed. PATCH for correction of existing progress metrics; independent AltStore-only metadata preserved. Guarded signed staging release, real network/download timing, cancellation, physical update and data-preserving installation remain separate. No production signer or physical device interaction.

Publication verified 2027-01-01 14:54 IST: [v12.7.2](https://github.com/binesheb/noop/releases/tag/v12.7.2), [guarded run 53117506895](https://github.com/binesheb/noop/actions/runs/53117506895) all four jobs passed. Tag `6c5ba1d0720e6ae31febea2c9a51fc0cd72dd8d0`; package `com.noop.whoop.staging`, versionCode 613, versionName `12.7.2-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `341ab24fc7ef241c005c3756b1e3c46cc5b49bc3add5f593371d464315971771` (22,825,430 bytes). Physical download/network/cancellation, update/data retention and independently queued Apple builds remain unverified.

### NOOP-NAV-003D — Accent-tolerant localized More search (1 Jan 2027)

Existing owner-approved localized feature discovery NOOP-NAV-003/NOOP-UX-002 and FR-003. Canonically equivalent Unicode spellings now match and Latin accents are optional (e.g. Gerate finds Geräte, mise a jour finds Mise à jour). Combining marks remain meaningful in non-Latin scripts; displayed localized labels and existing literal all-term/group/destination/pinned shortcut matching semantics remain unchanged. No routes, saved section choices, device/health information or automatic update behavior changed. Tests cover accent-free and decomposed searches across localized group/destination and pinned update card, non-Latin canonical equality and preserved Greek/Hindi marks, unmatched/mixed and regex-literal queries.

Source `3b346bd81bd43a332e6ed4a8c8e7c23b96b2d168`: Android build/JVM 53119732341, i18n 53119732400, hygiene 53119732424, Tools Python 53119732392, fork source check 53119732372 and applicable Java/Kotlin, Python and Actions CodeQL 53119732374 passed. Swift CodeQL was cancelled before runner allocation (no steps; no Swift application changes; prior source Swift passed 53114030283), so no new Swift validation claim. MINOR because accent-tolerant localized search is a compatible new discovery capability. Guarded signed staging release and physical localized search/TalkBack, navigation and upgrade acceptance remain separate.

Publication verified 2027-01-01 15:44 IST: [v12.8.0](https://github.com/binesheb/noop/releases/tag/v12.8.0), [guarded run 53122880478](https://github.com/binesheb/noop/actions/runs/53122880478) all four jobs passed. Tag `e5d28f849bc6457b205503610c40fe33322fc178`; package `com.noop.whoop.staging`, versionCode 614, versionName `12.8.0-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `c08b336451c8c4f1cb69846d70c8fdb9abf322540f8f28ec1223a6fa9ec2082b` (22,827,458 bytes). Physical localized search/TalkBack, device upgrade and independently queued Apple builds remain unverified.


### NOOP-NAV-004B — Localized More disclosure accessibility state (1 Jan 2027)

Existing owner-approved NOOP-NAV-004/UX-002 and FR-007/UX-003 accessibility scope is reused. The More group header now announces the existing localized expanded/collapsed disclosure strings rather than hard-coded English. Actual German Compose regression toggles Reduziert → Erweitert → Reduziert. Visible layout, group counts/previews, navigation, saved section choices, health data and update behavior remain unchanged.

Source `be4c1e975d1b7e0c752c5211b203d58ca94f8a8c`: Android build/JVM 53125997025, i18n 53125996946, hygiene 53125997047, Tools Python 53125996890, fork source check 53125996948 and applicable Java/Kotlin, Python and Actions CodeQL 53125996939 passed. Swift was cancelled before runner allocation (unchanged Swift source; prior Swift passed 53114030283), no new Swift validation claim. PATCH: existing accessibility correction. Guarded signed staging release and physical TalkBack/localization/upgrade acceptance remain separate.

Publication verified 2027-01-01 16:49 IST: [v12.8.1](https://github.com/binesheb/noop/releases/tag/v12.8.1), [guarded run 53129896433](https://github.com/binesheb/noop/actions/runs/53129896433) all four jobs passed. Tag `25ee1073242c5e12ee3a4ea4b1582bacae0c4b64`; package `com.noop.whoop.staging`, versionCode 615, versionName `12.8.1-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `52c09c242ab5110bda652f8918e2c8a02194612175e8047c5e9e5380dfc6e2fc` (22,828,658 bytes). Physical TalkBack/localization, device upgrade and independently queued Apple build remain unverified.


### NOOP-UX-003-INBOX-001 — Localized quiet Updates inbox summary (1 Jan 2027)

Existing owner-approved NOOP-UX-003 / FR-007 information-first UI and localization scope; quiet update feedback remains intact. The Inbox heading and previously English-only empty/read/unread summary use localized resources in all nine supported Android locales, with the actual store unread count. No automatic live announcement, changed layout, stored data, notification behavior, read/dismiss/restore, update checks or navigation. Actual German Compose regression covers empty → 2 unread → all read → empty.

Source `0cbbe4a0ee5474eab8c24f76acef1d4a74c6ac5e`: Android build/JVM 53132115997, i18n 53132115909, hygiene 53132115946, Tools Python 53132115884, fork source 53132115914 and all four CodeQL analyses (Java/Kotlin, Swift, Actions, Python) 53132115932 passed. PATCH because the existing presentation is corrected. Guarded signed staging publication and physical localization/accessibility/upgrade acceptance remain separate.

Publication verified 2027-01-01 17:36 IST: [v12.8.2](https://github.com/binesheb/noop/releases/tag/v12.8.2), [guarded run 53134880245](https://github.com/binesheb/noop/actions/runs/53134880245) all four jobs passed. Tag `dcdda58c50b6342f0460c0a17da3516c1b29fa1f`; package `com.noop.whoop.staging`, versionCode 616, versionName `12.8.2-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `dfb5341c45377b5fba9e74672784a6ed40d4bcc6f3ae22ef4d5429d455547b36` (22,832,358 bytes). Physical localized inbox, accessibility, device upgrade and independently queued Apple builds remain unverified.


### NOOP-UX-003-INBOX-002 — Localized unread row accessibility (1 Jan 2027)

Reuse existing owner-approved FR-007 and NOOP-UX-003 accessibility/localization scope. The previously English-only unread screen-reader row description uses localized formatting in all nine supported Android locales, preserving actual title/message, exact read description, tap/routing/read flags, quiet notifications, card layout and on-device data. Actual German Compose row regression verifies unread description, one tap and corresponding read description.

Source `ad29ceb51bd0f54b914735cfac1251962e0432d5`: Android build/JVM 53139376356, i18n 53139376331, hygiene 53139376345, Tools Python 53139376360, fork source 53139376368 and applicable Java/Kotlin, Python and Actions CodeQL 53139376403 passed. Swift was cancelled before runner allocation, unchanged Swift app source, prior Swift passed 53132115932. PATCH existing accessibility correction. Guarded signed staging and physical TalkBack/localization/upgrade remain separate.

Publication verified 2027-01-01 18:47 IST: [v12.8.3](https://github.com/binesheb/noop/releases/tag/v12.8.3), [guarded run 53142453507](https://github.com/binesheb/noop/actions/runs/53142453507) all four jobs passed. Tag `38e210c1c9bdc7f2f2b56820ad76ed29b3d9f6da`; package `com.noop.whoop.staging`, versionCode 617, versionName `12.8.3-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `2fa416f9da97459cdf32b4fd65ebcf0aeaa8d83ecd9827e43a538c208959bcc1` (22,835,014 bytes). Physical TalkBack/localization, upgrade and independently queued Apple builds remain unverified.


### FR-005B-UI-002 — Scrollable backup snapshot choice (1 Jan 2027)

Existing owner-approved FR-005B / NOOP-UX-003 backup and accessibility scope. The folder snapshot picker's plain Column could clip older backups on constrained screens. Only the details/choices now scroll; the existing Cancel action, ordering, resolved-time/filename labels, exact selected URI and preview consent flow remain unchanged. Actual constrained 100dp Compose regression scrolls to the twelfth synthetic snapshot and verifies exactly one selection carrying its original name and URI. No file access, backup retention, data, merge, integrity, cancellation or approval backend changes.

Source `b827dfacc4ca384e0ef0932dadc7e0171e6c99da`: Android build/JVM 53144867262, i18n 53144867313, hygiene 53144867306, Tools Python 53144867326, fork source 53144867274 and applicable Java/Kotlin, Python and Actions CodeQL 53144867314 passed. Swift cancelled before runner allocation; unchanged Swift app source, prior Swift passed 53132115932. PATCH existing layout correction. Guarded signed staging and physical short/folded screens, backup selection/restore and upgrade remain separate.

Publication verified 1 Jan 2027, 19:45 IST: [v12.8.4](https://github.com/binesheb/noop/releases/tag/v12.8.4), [guarded run 53148713356](https://github.com/binesheb/noop/actions/runs/53148713356) all four jobs passed. Tag `ad34bfd2c8c3b3843cac1e9f0551a580bd84c0d8`; package `com.noop.whoop.staging`, versionCode 618, versionName `12.8.4-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `2a23f4f83c89f83857d0d1b51112f11d19537211f77862ed2289bcddc1218c34` (22,837,770 bytes). Physical short/folded screens, actual backup selection/restore, upgrade and independently queued Apple builds remain unverified.


### FR-021-UX-001 — Localized backup preview source (1 Jan 2027)

Existing owner-approved FR-021 backup merge and NOOP-UX-003 information-first localization. Two English-only source labels embedded in an otherwise localized preview now use the nine Android locale resources: selected file and dated backup. The displayed relative date, undated filename, exact URI, preview confirmation, backup selection, cancellation and merge behavior remain unchanged. German regressions verify selected-file preview and real dated snapshot selection carries the localized label and exact URI; the existing filename/URI and constrained picker tests remain.

Exact source `079d03038feb2bf57fa981194594c4e2e7be7a1e`: Android 53152524990, i18n 53152525026, hygiene 53152525062, Tools Python 53152525009, fork source 53152525000 and applicable Java/Kotlin, Python and Actions CodeQL 53152524974 passed. Swift cancelled before allocation; unchanged Swift source, prior Swift passed 53132115932. PATCH existing localization correction. Guarded signed staging, physical localized preview/restore and upgrade remain separate.

Publication verified 1 Jan 2027, 20:39 IST: [v12.8.5](https://github.com/binesheb/noop/releases/tag/v12.8.5), [guarded run 53155283705](https://github.com/binesheb/noop/actions/runs/53155283705) all four jobs passed. Tag `2c683c52e63cb656c3f90583c119ba01c395979c`; package `com.noop.whoop.staging`, versionCode 619, versionName `12.8.5-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `30dcfa25021c33b2815d4bca9d161316d477b48b61f8d6a080ebd04ad03f8cd4` (22,840,702 bytes). Physical localized preview/restore, upgrade and independently queued Apple builds remain unverified.


### NOOP-HOME-LIVE-001 — Profile heartbeat halo (1 Jan 2027)

Owner explicitly requested at 20:07–20:08 IST that Today feel live and the pulsating heartbeat sit over the profile picture. This supersedes the earlier device-battery-ring placement, within the established FR-023 and information-first UX. The compact header and adaptive rail now show the gentle metric-rose pulse over the profile image/fallback instead of the battery ring; the localized live-HR state follows the avatar. It reuses only valid fresh WHOOP BPM and the existing source/address/connection and five-second expiry gate, with a static cue in Quiet Motion/Battery Saver. The animation follows BPM cadence, not individual measured beat timing. Profile/settings and Devices taps, picture, charge arc, data, BLE, privacy, sync and analytics remain unchanged. Actual Compose regression exercises no reading, fresh reading, changing BPM and stale reading, preserving the profile action; existing freshness, invalid-source and cadence tests remain. Broader home liveness can proceed in separate meaningful increments.

Exact source `199815a38b31896981a931ad4e83ed3f1d41f6e9`: Android 53157180984, i18n 53157180899, hygiene 53157180908, Tools Python 53157180946, fork source 53157181043 and applicable Java/Kotlin, Python and Actions CodeQL 53157180951 passed. Swift cancelled before runner allocation; unchanged Swift source, prior Swift passed 53132115932. PATCH existing halo placement correction. Guarded signed staging and actual device photo/fallback, live/stale, reduced-motion, TalkBack and upgrade acceptance remain separate.

Publication verified 1 Jan 2027, 21:31 IST: [v12.8.6](https://github.com/binesheb/noop/releases/tag/v12.8.6), [guarded run 53161120218](https://github.com/binesheb/noop/actions/runs/53161120218) all four jobs passed. Tag `1af5894df933f79b791431ea8bf7bed049339c85`; package `com.noop.whoop.staging`, versionCode 620, versionName `12.8.6-staging`, established signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Downloaded APK checksum matched published asset SHA-256 `fa57b6acfbeb45e28bb92d2043825f2e2e10c0452c867a020809308decc50d81` (22,842,154 bytes). Physical photo/fallback, live/stale, TalkBack, reduced-motion and upgrade acceptance and independently queued Apple builds remain unverified.

## NOOP-HOME-LIVE-002 — Keep actual home sync age current (FR-023)

Owner direction 1 Jan 2027: the home page should feel live. Existing compact Today sync age could remain stale until unrelated recomposition; both compact and adaptive layouts now share a lifecycle-aware 30-second local clock in the sync chip, active only with a known history-sync timestamp and no active backfill. Actual timestamp, state priority, counts, reconnect tap and data remain unchanged; no new BLE/network polling or simulated sync. Virtual-clock and Compose regressions cover cadence, backfill precedence, actual timestamp reset and reconnect action. Source `981c66e41c23dba4c916f2f12eb334ee776424f7`; Android 53166761417, i18n 53166761228, hygiene 53166761065, Tools Python 53166761041, fork source 53166761131 and applicable Java/Kotlin, Python and Actions CodeQL 53166761490 passed; Swift cancelled before runner allocation (unchanged Swift, prior Swift 53132115932 passed). PATCH correcting stale age display. Guarded signed staging and physical scroll, battery, TalkBack, age transition and upgrade acceptance remain separate.
