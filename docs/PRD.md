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

## NOOP-UPD-001 — Native Android in-app updater (approved; implementation pending)

- Check official fork release metadata on eligible app startup, respecting automatic-update preference and onboarding/terms gates. Network failure must not block startup.
- Show installed and latest compatible stable versions, release notes, Download update and Remind me later. Never offer an incompatible platform asset or force installation.
- Persist reminder dismissal until the next local calendar day across restarts; separate reminder state from network throttling and inbox deduplication.
- Download the compatible APK inside the Android app (not a browser redirect); show measured bytes/progress/speed and approximate ETA when supported, allow retry/cancel, validate published SHA-256, package identity, newer versionCode, SDK and signing certificate before handing to the native Android installer. Explain unknown-source permission; no silent install or uninstall. Preserve existing user data, settings, pairing and package identity. No telemetry or health-data upload. Android-only increment after the backup merge; assess iOS/macOS parity separately.

### Acceptance and traceability

Follow [issue #54](https://github.com/binesheb/noop/issues/54) for implementation and test gates; see [independent maintenance](INDEPENDENT_MAINTENANCE.md), [privacy](PRIVACY_SECURITY.md) and [implementation roadmap](IMPLEMENTATION-ROADMAP.md). Do not claim delivery until implementation, platform builds and release evidence are verified.

## NOOP-BAK-MERGE-001 / FR-021 — Intelligent Backup Merge (Android released in v12.1.10 via #69)

Owner approval dated 2026-12-28, target v12.1.10, P0. [Issue #67](https://github.com/binesheb/noop/issues/67). The conversation called this FR-008; FR-008 in the existing research register remains imported sleep efficiency, so FR-021 is the unambiguous repository identifier for the same approved change.

- Restore merges historical backup with existing/new app and strap data by default; never silently replace the live store. Provide optional destructive replace only after specific informed confirmation. Preserve latest settings and pairing by default.
- Audit record identity (including source/device, natural and unique keys, relationships, timestamps, edited/deleted records and derived caches); document a deterministic per-table conflict policy. Import backup-only records, retain current-only records, skip duplicates, fill missing values only when safe, preserve current conflicts unless a verified rule applies, and recalculate affected derived periods without destroying source observations.
- Validate origin, schema, integrity and storage. Preview real import/duplicate/conflict counts, preserve a safety snapshot, coordinate concurrent writers and strap sync, and make operation atomic/recoverable if cancelled, interrupted, process killed or storage exhausted. No destructive fallback. Keep existing backup format; assess Apple compatibility and disclose platform limits.
- Implement measured stage progress/report and safe cancellation, including relevant shared restore-progress requirements in [#65](https://github.com/binesheb/noop/issues/65). No fabricated totals/ETA.
- Acceptance: repeated import is idempotent; old/new overlap, conflicts, linked tables, tombstones, preservation of current settings, failure rollback, concurrent sync and process interruption tested. Existing oversize and origin/integrity gates remain. Android CI and applicable release gates pass before signed APK publication. Owner physical upgrade/merge/strap-sync validation remains distinct. Do not start FR-003 until the signed merge release is verified.

## FR-006 — Available readings during calibration (approved; queued)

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
