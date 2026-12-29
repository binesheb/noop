# NOOP — independent product requirements

This document records fork-specific product requirements; it supplements the README, docs/SCOPE.md, docs/PRIVACY_SECURITY.md and upstream feature documentation without altering upstream ownership or license.

## Information and communication take priority

A user should be able to tell what happened, why it matters and what they can do next without opening diagnostics. Apply this requirement across Android screens and notifications. These are acceptance criteria for design and implementation, not a claim that every screen already meets them.

- Lead with the result or decision. Put the important number, units and time beside it. Put explanations, technical details and diagnostics below the main action. Use readable text, accessible labels and layout that survives large fonts, long translations and narrow screens. Never rely on colour alone.
- Distinguish a live reading, the last recorded value, an estimate, an unsupported sensor and a temporarily missing reading. Identify the wearable and time. Never display a missing reading as zero. Explain which source was used when devices disagree.
- During calibration, show valid measurements first. Example with two qualifying nights — “2 of 4 nights recorded. We’re collecting your data. Your personal trends become more reliable over time.” Explain a missing night and how to improve coverage if known. Label preliminary and established scores separately.
- Before a merge, explain that current readings, settings and pairings stay in place. Show separate counts for records to add, duplicates, conflicts where the phone’s value wins and records skipped for another reason. Use a specific action such as “Add 124 records”. For duplicates only, say “Your history is already up to date” with a Close action. With zero additions and conflicts or skipped rows, explain why nothing was added. Do not offer an unavailable action.
- During a long task, name the current step and show measured progress where available. Distinguish checking, saving a safety copy, applying changes and recalculating insights. Explain when cancellation is safe. On completion, show what changed and whether any background work remains.
- Failures should explain what was preserved and offer a relevant recovery action. For example, “New readings arrived. Review the updated counts before merging.” Only promise unchanged data when confirmed. Avoid raw exception text and generic storage advice for unrelated errors.
- For updates, communicate installed and available versions, user-visible changes, download and verification state, Android installation confirmation and a retry path. Verify the installed version before claiming success.
- Review the first screen, empty state, partial data, success, interruption and error states for each changed flow. Check screen-reader order, contrast, large text, locale-specific numbers and plural forms. Validate example copy against real data and keep sample counts out of production.

## NOOP-WA-001 — Android workout approval overlay

- Retain the default-off auto-detect toggle and the existing on-device, conservative HR-only detector (12-minute baseline, no algorithm or scoring change). Require a later recorded sample at least five minutes after the candidate end before queuing. Missing or unsupported data must not invent sport, confidence, distance or calories.
- Scan after successful offload, on Today data refresh and via best-effort 15-minute Android WorkManager scheduling. Background delivery is subject to OS scheduling, battery and connection constraints.
- Persist all distinct suggestions locally before alerting; overlapping original or edited windows, prior decisions and existing workout rows must suppress duplicates.
- With user-granted Android display-over-other-apps permission, show a compact, secure, non-focusable card while the phone is interactive and unlocked. Approve, Edit, Reject and Later are explicit actions. Later or timeout never rejects the suggestion.
- If overlays are unavailable or blocked, provide a private notification opening the same review queue. A notification is also retained as a recovery path when the overlay is transient. If notifications are denied, Today and Settings remain available.
- Approve creates a validated manual workout only after user action. Edit changes sport and local start/end before explicit approval. Reject never writes workout rows. Recheck saved workouts transactionally before any approval, even if imported after detection.
- Retain original detection, final decision, edited values and decision timestamp locally; pending/history survive process death. Disabling stops scans/new alerts and retains history. No new network, BLE command, telemetry or account.
- Android-specific presentation journal is private SharedPreferences, not a cross-platform database/backup key. Apple continues its existing Today suggestion workflow; native overlay capability is Android-specific. Workout rows keep the existing manual schema and normal downstream analysis.
- If a process dies between the Room write and local journal commit, retry cannot duplicate the workout; the queue reports Already recorded if overlap exists. No automatic removal of independent imported workouts.

### Acceptance

1. Multiple completed candidates appear once, with stable pending state after restart.
2. Overlay permission denied, revoked, screen locked and notification denied each leave a usable queue.
3. Approve, edited approve, reject and Later behave as above; repeated or racing actions do not create duplicate workouts.
4. Source and repository tests cover queue policy and transactional overlap prevention; Android debug build and unit tests pass; a physical phone verifies overlay, notification and background timing.

## NOOP-UPD-001 — Native Android in-app updater (FR-003; Android v12.1.11 released, owner installation confirmed; in-app upgrade validation pending)

- Check official fork release metadata on eligible app startup, respecting automatic-update preference and onboarding/terms gates. Network failure must not block startup.
- Show installed and latest compatible stable versions, release notes, Download update and Remind me later. Never offer an incompatible platform asset or force installation.
- Persist reminder dismissal until the next local calendar day across restarts; separate reminder state from network throttling and inbox deduplication.
- Download the compatible APK inside the Android app (not a browser redirect); show measured bytes/progress/speed and approximate ETA when supported, allow retry/cancel, validate published SHA-256, package identity, newer versionCode, SDK and signing certificate before handing to the native Android installer. Explain unknown-source permission; no silent install or uninstall. Preserve existing user data, settings, pairing and package identity. No telemetry or health-data upload. Android-only increment after the backup merge; assess iOS/macOS parity separately.

### Acceptance and traceability

Owner approved the isolated Android increment 2026-12-29 against exact main `0443a525faf16a146e75e7fef0e43872df903b59`; target v12.1.11 subject to CI and immutable publication. The existing fork staging package is the only eligible in-app install target; debug/demo/production packages cannot consume this staging asset. Signer rotation is not accepted in this increment. Startup uses validated connectivity and the existing daily request guard; reminder date is separate. Manual download requires explicit approval; permission and installer never auto-launch on startup. Release and real-device verification remain distinct. No other UX or Apple behavior is in scope.

Follow [issue #54](https://github.com/binesheb/noop/issues/54) for implementation and test gates; see [independent maintenance](INDEPENDENT_MAINTENANCE.md), [privacy](PRIVACY_SECURITY.md) and [implementation roadmap](IMPLEMENTATION-ROADMAP.md). Do not claim delivery until implementation, platform builds and release evidence are verified.

## NOOP-BAK-MERGE-001 / FR-021 — Intelligent Backup Merge (Android released in v12.1.10 via #69)

Owner approval dated 2026-12-28, target v12.1.10, P0. [Issue #67](https://github.com/binesheb/noop/issues/67). The conversation called this FR-008; FR-008 in the existing research register remains imported sleep efficiency, so FR-021 is the unambiguous repository identifier for the same approved change.

- Restore merges historical backup with existing/new app and strap data by default; never silently replace the live store. Provide optional destructive replace only after specific informed confirmation. Preserve latest settings and pairing by default.
- Audit record identity (including source/device, natural and unique keys, relationships, timestamps, edited/deleted records and derived caches); document a deterministic per-table conflict policy. Import backup-only records, retain current-only records, skip duplicates, fill missing values only when safe, preserve current conflicts unless a verified rule applies, and recalculate affected derived periods without destroying source observations.
- Validate origin, schema, integrity and storage. Preview real import/duplicate/conflict counts, preserve a safety snapshot, coordinate concurrent writers and strap sync, and make operation atomic/recoverable if cancelled, interrupted, process killed or storage exhausted. No destructive fallback. Keep existing backup format; assess Apple compatibility and disclose platform limits.
- Implement measured stage progress/report and safe cancellation, including relevant shared restore-progress requirements in [#65](https://github.com/binesheb/noop/issues/65). No fabricated totals/ETA.
- Acceptance: repeated import is idempotent; old/new overlap, conflicts, linked tables, tombstones, preservation of current settings, failure rollback, concurrent sync and process interruption tested. Existing oversize and origin/integrity gates remain. Android CI and applicable release gates pass before signed APK publication. Owner physical upgrade/merge/strap-sync validation remains distinct. Do not start FR-003 until the signed merge release is verified.

## FR-006 — Available readings during calibration (released on Android v12.1.13; hardware acceptance pending)

See [#68](https://github.com/binesheb/noop/issues/68). Show actual available live and overnight measurements immediately, independent of the personal recovery baseline where the measurement is valid. Label live versus last recorded readings and timestamps/sources. Keep 4 valid nights for provisional recovery and 14 for established baseline; do not fabricate an early recovery score or silently treat an unsupported measurement as zero. Use clear localized notice: “Building your personal baseline. Your health data is being collected. Personalized insights become more reliable as more data and trends are established over time.” Show the actual valid-night count and honest missing-data reasons. Audit existing Android/Apple gating, parity and dated carryover; test missing/invalid observations, 0–3/4/14 valid nights, recalibration and imports. Owner approved 2026-12-28; queue after FR-021 → FR-003 → FR-004, as a separate verified release.

## Mandatory PR / issue → PRD traceability

On every maintenance cycle and before each release, enumerate **all** pull requests and issues in the project (including closed, merged, unmerged and reported/reopened items), paginate to completion, deduplicate issue API PR entries, and reconcile with the saved inventory. Review new/changed items, all open items, review comments, linked issues, relevant diffs/tests and existing code at an exact commit. Historical entries may use their previous verified disposition unless evidence or code has changed. Include relevant direct-upstream changes and reports for a fork; track their exact source and upstream status separately. A title/status scan alone is not a completed technical review.

Every item must have a requirement ID or explicitly recorded out-of-scope/duplicate/superseded/needs-evidence disposition, priority, approval, code/test evidence, platform/security/privacy impact and next action. Trace approved changes to product PRD, feature and engineering roadmaps, repository docs and release notes; record any gap in [PR-ISSUE-TRACEABILITY.md](PR-ISSUE-TRACEABILITY.md). New functionality requires owner approval; a reported issue is not authorization to merge or expand scope. Never close a report or merge a PR merely because it is catalogued. Block a release for unresolved critical in-scope data-integrity, security or verification failures; unrelated backlog stays tracked. One approved change at a time; no release solely for documentation. Preserve previous published releases and distinguish CI verification from real-device confirmation.

## FR-022 — Measurement-centric multi-wearable intelligence (approved 2026-12-28)

Owner approval: [issue #70](https://github.com/binesheb/noop/issues/70#issuecomment-8151498799). Android first; no version reserved. Queue after FR-021, FR-003, FR-004 and FR-006 unless owner explicitly changes priority.

### Product requirements

- Register and collect from multiple supported wearables independently. Separate collection eligibility from the primary daily-score owner; parallel connections only when verified, otherwise serialize without losing offload data. Preserve existing pairing and history.
- Discover actual exposed and validated measurements, not advertised hardware alone. Track device identity, protocol, permissions, collection mode, supported metrics, connection state, freshness, coverage and quality evidence. Unsupported or unavailable is not zero.
- Persist original observations independently by stable source/device, native record identity and timestamp. Handle clock drift, timezone, reconnect, restart, duplicate delivery and overlapping imports. Do not acknowledge offload before durable persistence.
- Resolve each vital independently: eligible validated sources, explicit user preference when usable, metric-specific quality/coverage/freshness, deterministic tie-break and fallback. HR uses validated signal quality and motion context; HRV uses valid RR intervals and comparable conditions; SpO2 uses available reliable measurements; temperature uses comparable sensor/site and baseline; sleep uses overnight coverage; ECG requires actual ECG; steps/activity must avoid overlapping totals; GPS uses location accuracy. Never claim a sensor is best without evidence. Do not blindly average or substitute derived scores for measurements.
- Display source, observation timestamp, live versus historical state, quality limitations and fallback reason. Preserve raw readings and source-specific trends. Allow per-vital preference and automatic fallback; disclose discontinuities. Integrate backup merge and privacy-local defaults.
- Retain existing single-day scoring ownership and baseline rules until cross-device scoring is separately validated and approved. No unsupported vendor integrations or permission bypass. Apple parity tracked separately.

### Acceptance and incremental release checklist

- [ ] FR-022A: audit supported protocols and connection lifecycle; collect from two verified wearables without breaking existing pairing or scoring. Stable source identity and durable isolated persistence are mandatory in this first release; test reconnect, restart, serialized/parallel sync, offload acknowledgement and no loss/duplicates.
- [ ] FR-022B: expose verified capability inventory and availability per device; test missing sensor, unsupported protocol, revoked permission, stale reading and disconnect.
- [ ] FR-022C: complete source-specific history and backup merge integration; test equal timestamps on different devices, overlapping imports, clock drift, timezone, edits and repeated restore.
- [ ] FR-022D: implement per-vital source resolution with documented metric-specific eligibility and deterministic priority; test HR quality, complementary SpO2, incompatible HRV/temperature, stale data, ties and missing quality evidence.
- [ ] FR-022E: implement safe automatic fallback and recovery; test intermittent links, source change, freshness expiry, restart and no oscillation or fabricated values.
- [ ] FR-022F: unified dashboard with source, age, live/history, availability and fallback labels; test accessibility, localization and existing layouts.
- [ ] FR-022G: persistent per-metric user preferences with transparent fallback when preferred source is unavailable; test backup, restart and permission changes.
- [ ] FR-022H: cross-device analytics research and validation; separate owner approval required before changing score ownership, baseline or fusion algorithms. Test overlap, discontinuity and no double counting against reference data.

### Mandatory gate for each functional increment

- [ ] Scope one functional change; reconcile PRD, roadmap, checklist and issue; no unrelated changes or documentation-only release.
- [ ] Implement focused tests and run exact-head Android build/unit tests, Linux Tools, parity, hygiene, localization and relevant security checks; fix actual failures without weakening guards. Apple runner unavailability alone does not block Android; disclose platform limitations.
- [ ] Verify data integrity and privacy; record physical-device evidence separately from CI, including actual two-wearable tests for compatibility claims.
- [ ] Merge only verified scope; use existing guarded immutable release workflow, unique version/tag, signed APK package/version/certificate and actual downloaded SHA-256 verification; preserve prior assets.
- [ ] Record public release URL, APK URL, digest, source commit, tests and limitations. Do not begin next increment until downloadable APK is verified.

## FR-006 refinement — Adaptive progressive calibration (owner approved)

Approval: [#68](https://github.com/binesheb/noop/issues/68#issuecomment-8151612430). Display valid measured vitals immediately; use available compatible historical, backup and wearable observations to build preliminary metric-specific baselines whenever statistically sufficient. Distinguish measured value, preliminary baseline and validated personalized score; show actual sample/night count, source, coverage and uncertainty. Recalculate as valid data arrives, preserve source-specific baselines where measurements are not comparable, and never fabricate values. Four and fourteen valid nights remain existing recovery-score gates pending separately validated earlier scoring; fourteen nights is not a universal display gate.

- [ ] Audit metric-specific baseline eligibility and UI gating; remove unnecessary display waits without weakening recovery scoring.
- [ ] Test zero history, first valid observations, 2–3/4/14 valid nights, sparse/invalid data, historical imports, source changes and recalculation.
- [ ] Verify Android exact-head CI, signed APK, immutable release and downloaded checksum; disclose physical and Apple validation limits. One functional release only; do not bundle unfinished backup merge.

## NOOP-R001 — single-change delivery governance (2026-12-29)

Owner approval: "Proceed" for the R001 documentation checkpoint and mandatory PRD synchronization. Tracking [#71](https://github.com/binesheb/noop/issues/71); approved baseline `a2ce09a6527b2729a96ea15ad6fe4751b9f52158`. This authorization does not initiate any other application change. Prior UX direction approvals are preserved; fresh isolated execution approval is required for each release candidate.

- **NOOP-GOV-001 — one change, one release:** One bounded functional change (including UI, defect, performance or feature) per separately versioned release, at most one card relocation per change; no bulk redesign. Existing functionality, user data, saved layout, preferences, local-first privacy and upstream attribution must survive. Maintain the existing Liquid Metal theme. Android-first release policy and immutable publication remain in force. Documentation-only checkpoints do not produce APKs or consume an application version.
- **NOOP-GOV-002 — Approve / Reject / Hold on latest main:** Before any implementation, inspect the exact current main SHA, related source/tests, PRs/issues and prerequisites. Present one change ID, evidence of need, scope and exclusions, dependencies, priority, risk, exact acceptance checks, proposed version and source SHA. Record owner decision (Approve / Reject / Hold); rejection/hold causes no implementation. Reconcile and seek fresh approval if main changed materially, scope changed or a newer blocker affects acceptance. Direction or bulk roadmap approval is not authorization to bundle release candidates. Direct main only unless separately authorized or required by existing guarded release workflow. No force push or bypass of required checks.
- **NOOP-GOV-003 — mandatory PRD synchronization:** Update PRD in every implementation change, including bug fixes and UI refinements; record change ID, decision, exact base, requirement/acceptance, affected behavior and compatibility, tests/results, version and trace links. Use a same-commit requirements/acceptance record and subsequent evidence-only update for actual results. Synchronize feature register, engineering findings/checklist, PR/issue ledger, relevant docs and release notes. For pure docs/maintenance record PRD delta or explicit no behavior change rationale, no artificial release.

Release gates: exact candidate checks and applicable hardware evidence; do not conflate source/CI/release/device states. Verify actual downloaded signed Android APK, package/version/certificate/digest, immutable tag and links, preserve existing versions. Distinguish Android staging signing from production signing and Apple limits. Fix failures within approved scope or report blocker, never weaken checks. Gate future work on the previous downloadable release and any unresolved critical in-scope failure. See [feature execution register](FEATURE-ROADMAP.md#noop-r001--prioritized-single-change-ux-register), [engineering roadmap](IMPLEMENTATION-ROADMAP.md), [traceability ledger](PR-ISSUE-TRACEABILITY.md) and [validation protocol](VALIDATION_PROTOCOL.md).

### UX product acceptance register

These are approved directions and proposed independent implementation candidates, not delivered features. The register adds requirements without replacing FR-001–FR-022 or existing source behavior. First inspect whether functionality already exists; verify or propose only its precise gap. No new diagnostic/medical claims, unsupported device commands, external telemetry, fake measurements, or exact reproduction of proprietary interfaces.

| Requirement | Intent | Release candidates | Acceptance principle |
|---|---|---|---|
| NOOP-UX-001 | Haptic alert intelligence | R022–R027 | Explain the latest confirmed reason, history and uncertainty; distinguish requested from confirmed vibration. Never invent device-side causes. |
| NOOP-UX-002 | Feature discoverability | R044 | Inventory hidden functionality; move or expose only one feature per increment, retain all access paths until equivalent discoverability is proven. |
| NOOP-UX-003 | Unified information-first UI | R008, R028–R038, R044 | One card or bounded surface per release; lead with meaning, value, units, age, action and detail; preserve Liquid Metal design and existing functionality. |
| NOOP-UX-004 | Live heart pulse | R009–R013, R067–R069 | Pulse Halo default design candidate with user-selectable alternatives; validated live HR drives cadence; R-R only when trustworthy; no fabricated ECG. |
| NOOP-UX-005 | Health card clarity | R028–R038 | One metric card per release; explain meaning, value, trend, age, source and appropriate limitations. |
| NOOP-UX-006 | Progressive detail | R041 | Keep headline visible; expandable detail preserves existing actions and accessibility. |
| NOOP-UX-007 | Card personalization | R045–R046 | Persist visibility/order and preserve existing layouts; change one card at a time. |
| NOOP-UX-008 | Data freshness | R005 | Show observation age, live/stale/history states, source and last sync distinctly. |
| NOOP-UX-009 | Date navigation | R040 | One consistent accessible date selector; correct calendar day and timezone, no silent date reset. |
| NOOP-UX-010 | Feature search | R039 | Find existing screens and actions including hidden features; local search; no network dependence. |
| NOOP-UX-011 | Health timeline | R054 | Chronological local events with source, date and data gaps; no duplicate events. |
| NOOP-UX-012 | Compact and focus views | R048–R049 | Optional density/focus choices with persistent preferences and unchanged feature access. |
| NOOP-UX-013 | Context-aware information | R050–R053 | Optional time-of-day prioritization by daypart; do not unexpectedly reorder saved layouts. |
| NOOP-UX-014 | Battery intelligence | R019–R021 | Observed history, qualified ETA and lifetime estimates only when data supports them; distinguish unknown. |
| NOOP-UX-015 | Connection and synchronization | R003–R004 | Distinct connection and sync states, meaningful progress, timestamp, error and recovery action. |
| NOOP-UX-016 | Interactive charts | R042 | Accessible selection, value/unit/time/source, empty and partial states; do not change underlying calculation. |
| NOOP-UX-017 | Data quality and completeness | R006–R007 | Separate unavailable/unsupported/stale/preliminary/estimated/measured; no missing data shown as zero. |
| NOOP-UX-018 | Contextual sheets | R043 | Progressive disclosure without losing prior screen state or hiding necessary actions. |
| NOOP-UX-019 | Home-screen widgets | R062–R064 | One widget per release, consistent data freshness and privacy controls. |
| NOOP-UX-020 | Lock-screen live HR | R065 | Opt-in supported platform surface with explicit permissions, private defaults, stale state and stop control. |
| NOOP-UX-021 | Workout focus | R055 | Existing workout features preserved; actionable workout state without unrelated card relocation. |
| NOOP-UX-022 | Notification centre | R056 | Local explainable alert history and controls; preserve prior notification/haptic privacy and permissions. |
| NOOP-UX-023 | One-handed use | R059 | Reachability of essential actions in one bounded surface; no hidden feature or accessibility regression. |
| NOOP-UX-024 | AMOLED option | R058 | Optional true-black variant within Liquid Metal design tokens; accessible contrast and saved choice. |
| NOOP-UX-025 | Privacy mode | R057 | Opt-in masking of sensitive values in supported views; explicit status and easy reversal. |
| NOOP-UX-026 | Onboarding clarity | R066 | Explain permissions, capabilities and first actions without mandatory account/cloud or removed options. |
| NOOP-UX-027 | Layout reset | R047 | Confirm explicit reset to current defaults; no data deletion or unintended configuration loss. |
| NOOP-UX-028 | Foldables and tablets | R060–R061 | Audit existing pane layouts; independent adaptive releases; preserve saved pane/card state and accessibility. |
| NOOP-UX-029 | Charging animation | R014–R018, R070–R072 | Energy Halo and fluidic green fill, actual battery percentage, verified charging status, user-selectable theme-aligned effects, reduced-motion and static mode. |

All UX changes: existing functionality and accessibility (screen reader, large type, contrast, touch targets, localization, reduced motion) are required. Never rely on colour alone. Motion stays theme-aligned, finite or lifecycle-bound, power-conscious and optional where appropriate; no perpetual animation for missing/stale data. Live HR pacing is an illustrative visual unless verified individual beat timing is available. Battery state is observed, not guessed. Research comparisons inform distinct design; they do not establish clinical validity, device feature availability, or licensing permission.

### FR-003 candidate CI verification — 2026-12-29

Exact candidate `86afc554ce6f062cae883c1b839e2dcdfb21949c`: [Android build and JVM tests](https://github.com/binesheb/noop/actions/runs/52475749872), [Python CI and parity acceptance](https://github.com/binesheb/noop/actions/runs/52475749795), [hygiene](https://github.com/binesheb/noop/actions/runs/52475749963), [i18n](https://github.com/binesheb/noop/actions/runs/52475749850), and [CodeQL](https://github.com/binesheb/noop/actions/runs/52475749806) all completed successfully; Java/Kotlin job 162337945537 and Python, Actions and Swift analysis passed. Approved v12.1.11 notes prepared for guarded publication; signed release and downloaded checksum remain pending. Physical Android installation/data preservation and subsequent native upgrade are not verified; install v12.1.11 via existing path first. Apple updater unchanged; no Apple build/device delivery claim. Issue #54 remains open.

### Android v12.1.11 release verification — FR-003 (2026-12-29)

- [Stable release v12.1.11](https://github.com/binesheb/noop/releases/tag/v12.1.11), source/tag `ec8c6ed0cf38f56649bf172f8bc247d691504661`; [Android APK](https://github.com/binesheb/noop/releases/download/v12.1.11/NOOP-android-v12.1.11.apk), 22,685,714 bytes.
- [Guarded release workflow](https://github.com/binesheb/noop/actions/runs/52491076284): Android unit tests and signed release build passed; signature/identity job 162389708955 verified package `com.noop.whoop.staging`, versionName `12.1.11-staging`, versionCode 569, certificate SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Fork test signing, not production signing.
- Publish job 162397326041 downloaded and verified APK bytes, confirmed stable tag/source; SHA-256 `d23792cc55b2cc5fcc4b011836a08003d99c7bbee9a9266ec4c2de34c04e9e23`, matches public asset metadata.
- Original candidate CodeQL all four languages passed. Release-preparation commit `3012832fb4371c82525244460279e396c5004ded` also passed hygiene, i18n, Linux Tools and Java/Kotlin, Python and Actions CodeQL; Swift was cancelled on that repeat run (52491076376). Independent Apple asset run 52493572992: iOS/macOS cancelled, AltStore skipped. No new Apple artifact or device validation claimed.
- FR-003 Android implementation, CI and signed publication verified. Owner must first install v12.1.11 via the old update path; physical upgrade/data retention, permission/cancellation/restart and subsequent native in-app upgrade on a newer compatible release remain pending. Issue #54 stays open for hardware evidence. The scheduled follow-up's earlier HOLD reflected missing retrieval evidence, not failed Android publication; this exact workflow and public metadata verification supersede it. Next FR-004 requires separate exact-main approval; no app changes or version bump in this evidence-only checkpoint.

### FR-003 owner installation confirmation — 2026-12-29

Owner reports "Installed successfully" for the published Android v12.1.11 staging APK. Physical installation is owner-confirmed; actual in-app download/installer handoff from v12.1.11 to a later compatible release, data/settings retention and permission, cancellation and lifecycle scenarios remain unconfirmed. Keep #54 open for these tests. This is an evidence-only checkpoint; no application code, version, or release changes. FR-004 remains a separate approval and implementation.


## FR-004 — Individual workout discovery and review (v12.1.12 released; physical validation pending)

Owner approved only FR-004 against main `5acd353a56a013623c1e8451dd61983d63e69003`; tracked in [#72](https://github.com/binesheb/noop/issues/72). Android presentation extension to NOOP-WA-001; no Apple workflow, detector, BLE command, scoring or schema change. Actual scan stages are preparing records, reading/analysing HR, checking existing workout windows, identifying completed candidates, completion or error. Foreground progress is indeterminate; it does not estimate percentages or infer movement/sport. The update dialog and manual editor take priority; interruption closes progress without cancelling durable work. Background scans retain private notification and existing unlocked, opt-in non-modal overlay fallback, suppressed during update/edit/review. The review screen snapshots pending IDs newest first; one candidate, position/total, time span, duration and HR evidence. Unknown sport is labelled unknown; unedited approval retains the existing generic Workout label. Approve/Edit/Reject use the existing journal and transactional overlap check; Later advances the session cursor without a journal mutation. Explicit review again includes deferred/new pending items. Rotation retains cursor and edit draft; restart reopens the durable pending queue. No auto/bulk approval. A zero-result scan briefly shows completion; failed foreground scan offers retry.

Verification gates: Android CI, repository checks and signed immutable release; actual offload/background timing, permissions, rotation and process death must be confirmed on physical Android. Owner's v12.1.11 native updater test remains separately tracked in #54. Candidate implementation is not release or hardware evidence.

Initial candidate localization gate identified a literal in the new UI condition; corrected to use the existing generic stored-sport value through a named constant. No requirement or scope change. Exact-head verification still required.


### FR-004 candidate CI verification — 2026-12-29

Exact candidate `894c349ae8e5b5f409250231748d76f2fbcce24a`, issue [#72](https://github.com/binesheb/noop/issues/72): [Android build and JVM tests](https://github.com/binesheb/noop/actions/runs/52513523721) passed (job 162465053929); [Tools Python 3.11 and 3.12 including parity](https://github.com/binesheb/noop/actions/runs/52513523767) both passed; [localization](https://github.com/binesheb/noop/actions/runs/52513523882) and [source hygiene](https://github.com/binesheb/noop/actions/runs/52513523754) passed. [CodeQL](https://github.com/binesheb/noop/actions/runs/52513523738) Java/Kotlin (162464911795), Python and Actions passed; Swift cancelled, no Apple verification claimed. Initial localization failure corrected on exact candidate. Android candidate gates passed; guarded v12.1.12 publication initiated by versioned notes, signed artifact and downloaded checksum pending. Physical review, rotation, offload, permissions, background and persistence checks remain open in #72; native upgrade from v12.1.11 remains open in #54. No other feature authorized or started.


### FR-004 Android release verification — 2026-12-29

[Stable v12.1.12](https://github.com/binesheb/noop/releases/tag/v12.1.12) was published 2026-12-29 18:56 IST at immutable tag/commit `0a267b9b53b0aaa1c2be7c92c50d3e6b7f1fbfbe`. Approved candidate `894c349ae8e5b5f409250231748d76f2fbcce24a` passed Android debug build and JVM tests, both Tools Python jobs, localization, source hygiene, parity governance and Java/Kotlin, Python and Actions CodeQL. The overall CodeQL workflow was non-green only because its separate Swift leg was cancelled; no Apple verification claim.

- [Guarded release workflow](https://github.com/binesheb/noop/actions/runs/52528474338): version bump, Android unit tests, staging APK build, signature/identity check, immutable attachment and downloadable APK SHA-256 verification/publication all passed. Android job 162515964779 verified package `com.noop.whoop.staging`, versionName `12.1.12-staging`, versionCode 570 and certificate SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab` (same fork test signing identity as 12.1.11; not production signing).
- Public release metadata confirms latest stable, non-draft and non-prerelease; sole Android asset `NOOP-android-v12.1.12.apk` (22,708,346 bytes), SHA-256 `414b537dd76c922435321fb06251b9a058ac311a2c9f1ce714c83b8775d22e40`. The release workflow downloaded and verified the artifact before publication. This checkpoint independently checked metadata and workflow logs, not a local APK download.
- [Apple asset run](https://github.com/binesheb/noop/actions/runs/52530464205) macOS/iOS cancelled; AltStore skipped. No Apple asset supplied by this Android release.
- FR-004 implemented and Android publication verified; physical workout discovery/review and lifecycle testing remain open in [#72](https://github.com/binesheb/noop/issues/72). Native in-app upgrade from v12.1.11, preserved data/settings and installer behavior remain open in [#54](https://github.com/binesheb/noop/issues/54). No other feature begun, no new version or application code in this evidence-only checkpoint.


### FR-006 candidate implementation — 2026-12-29

Owner individually approved FR-006 against main `47c4ea11df2e3b5893f508652e7be78d5ce6e695`, target Android v12.1.13; [#68](https://github.com/binesheb/noop/issues/68). Verified existing `ChargeBaselines.resolve` already implements per-metric 21-day imported seeding, source handoff at 14 valid own nights, epochs, and separate HRV/RHR/respiration histories. Preserve these rules and all scoring/validation thresholds (4 seed, 14 trust), existing live HR, Rest/Effort behavior, Health/Sleep/trend readouts and Apple analytics. Source audit found Today Key Metrics HRV/RHR used a recovery-scored carry even when measured values existed; Recovery Vitals used a single shared row, and its header could imply mixed dates came from one night. All existing Today vital surfaces now share independent recorded-day rows with 7-day carry expiry, no cross-day carry on historical selection, no invalid/nonfinite or invented zero values; calibrated SpO₂ retains priority and experimental estimates are explicitly labelled. Skin temperature keeps absolute and deviation on one night. Date labels describe the observed day; no vendor provenance is invented for merged rows. Existing dismissible calibration notice and Charge breakdown show actual accepted counts and per-metric status/target, an available baseline only when the existing fold says usable, and imported seeding window/own-valid count without equating imported rows to valid nights. No percentage estimate, earlier score, new sensor inference, data/schema, network or card relocation. The dashboard respiration baseline's mixed-device-era limitation from the existing resolver remains; no new analytics/Apple changes. Tests added for 0–3/4/13/14 nights, invalid/missing, per-metric/dated carry, expiry/future/past selection, skin zero deviation, imported overlap and recalibration. CI, signed immutable release and physical device validation pending. This is a source candidate, not publication evidence.

Initial candidate `80c3a143955efb70219da66a8a3076b7d903ee4d` source hygiene passed; the localization gate [52559640871](https://github.com/binesheb/noop/actions/runs/52559640871) flagged concatenation of a localized accessibility label and dated caption. Use the existing list-join accessibility pattern without changing copy or behavior; exact corrected head requires all checks.

### FR-006 Android release gate — 2026-12-29

Exact source candidate `512e6799785f2262bf73b45d5aeffd4322980fe8`: [Android debug build and unit tests](https://github.com/binesheb/noop/actions/runs/52559937511), [Tools Python 3.11/3.12 acceptance and parity](https://github.com/binesheb/noop/actions/runs/52559937394), [i18n](https://github.com/binesheb/noop/actions/runs/52559937287), and [source hygiene](https://github.com/binesheb/noop/actions/runs/52559937336) passed. [CodeQL](https://github.com/binesheb/noop/actions/runs/52559937280): Java/Kotlin, Actions and Python passed; Swift cancelled, overall workflow failure due to cancelled leg; no Apple verification claimed. Android FR-006 implementation accepted for guarded v12.1.13 release attempt; signed build, publication, checksum and physical-device acceptance remain pending. Keep #68 open. No other feature authorized by this checkpoint.

### FR-006 Android publication evidence — 2026-12-29

FR-006 Android v12.1.13 published 2026-12-29 17:46:58 UTC. [Guarded release run 52576669659](https://github.com/binesheb/noop/actions/runs/52576669659) passed bump, signed Android unit tests/build, signature/package/version verification, immutable attachment and downloaded APK checksum/publication. Latest stable [v12.1.13](https://github.com/binesheb/noop/releases/tag/v12.1.13) points to `1d53efbd3202ce3ea1b0e10a03a211c20d3e9c2f`; APK `NOOP-android-v12.1.13.apk`, 22730410 bytes, SHA-256 `f8ca3b596771bd06af65e95e2b86f7ab4b3784a85d9c2a90aa9bfe0d19667811`, matching publication workflow hash and GitHub asset digest. Package `com.noop.whoop.staging`, versionName `12.1.13-staging`, versionCode 571 (previous 570), signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab` matched workflow continuity guard. Candidate Android and Tools gates recorded above; Java/Kotlin CodeQL passed, Swift cancelled. Independent [Apple run 52578432506](https://github.com/binesheb/noop/actions/runs/52578432506): iOS/macOS cancelled, AltStore skipped. No physical device test or Apple release acceptance claimed; #68 remains open for hardware acceptance. No FR-022 work.
