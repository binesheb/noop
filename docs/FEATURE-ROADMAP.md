# NOOP — living feature roadmap

**Authority:** independent binesheb/noop product backlog; not upstream policy. Engineering/security audit remains in [IMPLEMENTATION-ROADMAP.md](IMPLEMENTATION-ROADMAP.md); normative requirements in [PRD.md](PRD.md). Preserve upstream attribution and license.
**Reviewed:** 2026-12-30; R001 baseline main `a2ce09a6527b2729a96ea15ad6fe4751b9f52158`; latest public release [v12.1.14](https://github.com/binesheb/noop/releases/tag/v12.1.14), signed Android APK and download verified; hardware confirmation pending. Owner confirmed successful backup restoration on v12.1.9; v12.1.10 download verified, physical merge confirmation pending. FR-023 is individually approved, candidate checks and signed Android publication verified; physical Android acceptance pending. See [single-change UX register](#noop-r001--prioritized-single-change-ux-register).

## 1. Execution register

| Change | Requirement | Priority | Authorization | Delivery state | Dependency |
|---|---|---|---|---|---|
| 01 | FR-001 Today ordering | P1 | Approved | Released v12.1.7; owner device confirmed | None |
| 02 | FR-002 Sleep ordering | P1 | Approved | Released v12.1.8; owner device confirmed | 01 |
| 03 | FR-003 / NOOP-UPD-001 Android updater | P1 | Approved | Android v12.1.11 released, download verified and owner installation confirmed; subsequent native upgrade test pending | 02 |
| 04 | FR-004 / NOOP-WA-001 extension | P1 | Released v12.1.12 | Android CI and signed publication verified; device checks open in #72 | 03 |
| 05 | FR-005 Large backup import | P0 | Approved | Released v12.1.9; owner confirmed restore succeeded | Completed size-only repair; merge is separate |
| 05B | FR-005B Shared restoration progress (#65) | P1 | Approved | Shared merge progress delivered in #69; remaining stand-alone scope not verified | 05 |
| 08M | FR-021 / NOOP-BAK-MERGE-001 Intelligent Backup Merge (#67) | P0 | Approved | [Android v12.1.10 published](https://github.com/binesheb/noop/releases/tag/v12.1.10). Download verified. Owner hardware check pending | 05; before 03/04 |
| 06 | FR-006 Early values/calibration | P1 | Approved | v12.1.13 released; physical validation pending (#68) | Analytics validation |
| 23 | FR-023 Silent background activity | P1 | Approved | v12.1.14 released; applicable CI and signed Android publication verified; physical acceptance pending (#73) | FR-006 verified release |
| 07 | FR-007 Usability | P1 | Requested; standalone remediation approval pending | Cross-cutting acceptance gate now; full audit pending | All features |

P0 = data integrity/release blocker; P1 = important product improvement; P2 = optional enhancement. Approved sequence FR-021 (released v12.1.10), FR-003 native updater (released v12.1.11), then FR-004 (released v12.1.12), FR-006 (released v12.1.13), then FR-023 (released v12.1.14; physical acceptance pending). Issue #65 shared restore progress is approved; align the overlapping merge progress, track any remaining independent increment separately. ENG-001 (#66) remains approved and separate. Do not infer permission to change unrelated functionality. Version targets are assigned at release planning, not reserved here; use repository version policy.

## 2. FR-001 / FR-002 — completed layout changes

- [x] Today default order: HERO, SYNTHESIS, RECOVERY_VITALS, KEY_METRICS, LIVE_SESSION, WORKOUTS, HEART_RATE, MENSTRUAL_CYCLE, YOUR_CARDS, JOURNAL, ADDED_CARDS.
- [x] Sleep: pinned performance hero, HOURS_VS_NEEDED, ASLEEP_DURATION, STAGES, STAGES_VS_TYPICAL, NIGHT_DETAIL, SLEEP_DEBT, CONSISTENCY, BODY_CLOCK, SLEEP_MARKS.
- [x] Preserve complete saved custom layouts, visibility, pane assignments and nested naps; merge missing entries into partial layouts.
- [x] Android release and owner smoke confirmation. Evidence: [v12.1.7](https://github.com/binesheb/noop/releases/tag/v12.1.7), [v12.1.8](https://github.com/binesheb/noop/releases/tag/v12.1.8), [release run](https://github.com/binesheb/noop/actions/runs/52167917545), [PR 61](https://github.com/binesheb/noop/pull/61).
- [ ] Comprehensive device matrix remains an engineering audit item, not implied by owner smoke confirmation.

## 3. FR-003 — Android in-app updater

Goal: discover and install compatible fork APKs without leaving the app except for native installer/permission screens. Extend existing updater; no parallel update service. Android only for this change; broader Apple parity remains AUD-005.

### Discovery and presentation
- [ ] Trace current startup, Settings, update preference, onboarding/terms, notification and release metadata paths at exact main SHA.
- [ ] Cold-start check when validated internet is available and automatic checks enabled; avoid duplicate checks on recomposition, rotation, resume and concurrent triggers.
- [ ] Respect existing daily throttling and next-local-calendar-day reminder suppression; manual check bypasses reminder suppression. Distinguish reminder from fetch cache.
- [ ] Show shared in-app modal: checking connectivity, connecting to server, checking release, update available/up-to-date/error. States must reflect actual work; indeterminate when no measured fraction exists.
- [ ] Startup network check bounded to 10 seconds; offline, timeout or server failure allows normal app use. Up-to-date state dismisses briefly; Later dismisses and persists reminder.
- [ ] Display installed/available version, release notes, APK size when known, update action and Later; manual Settings check and disable automatic checks.
- [ ] Notify about new verified metadata subject to existing notification settings; no claim of verified APK before download.

### Download and trust
- [ ] Select stable public fork release with compatible Android asset; reject drafts, prereleases, missing assets, malformed versions and downgrades. Apple assets not required.
- [ ] HTTPS, trusted GitHub release destinations/redirects, bounded metadata and download size, safe private storage, no health data or telemetry sent.
- [ ] Stream APK with measured byte progress, cancellation, retry, free-space check, cleanup of incomplete files; no fake progress or duplicate download.
- [ ] Require valid published SHA-256 for this fork's APK; compare actual bytes; fail closed on missing/mismatched digest.
- [ ] Verify package identity, newer versionCode, SDK compatibility and installed signing certificate compatibility using Android-supported APIs; reject mismatches. Do not trust filename alone.
- [ ] Revalidate before handoff; use scoped content URI or PackageInstaller with least privilege. Explain unknown-source permission and denial; never silent install or uninstall.
- [ ] Preserve database/settings; installer cancellation returns to usable app. No automatic rollback/downgrade.

### Implementation checkpoint — 2026-12-29
Owner-approved FR-003 at base `0443a525faf16a146e75e7fef0e43872df903b59`, issue #54. Source: existing UpdateCheck/UpdateWatch, activity-scoped controller, shared dialog, private cache download and package trust; separate Android installer/source permission. Added metadata, trust, digest and calendar-date unit tests; local and device verification not yet claimed. Target v12.1.11, release notes only after candidate checks. Same one-change scope; Apple updater unchanged.

### Tests and closure
- [ ] Unit tests: semantic version ordering, stable selection, no APK, malformed metadata, timeout, reminder/day rollover, opt-out, concurrent triggers, wrong hash/package/signature/version, interrupted download.
- [ ] UI/lifecycle tests: offline startup, rotation/fold, cancel/retry, permission denied, installer return, modal arbitration, accessibility.
- [ ] Android CI, Linux acceptance, localization, hygiene, applicable CodeQL; signed staging release and public download checksum/tag verification.
- [ ] Physical upgrade from v12.1.8 and subsequent real in-app discovery/install of a newer signed build; distinguish first manual installation of updater from later self-update validation. Confirm retained records/settings.

## 4. FR-004 — workout discovery and individual review

Reuse existing NOOP-WA-001 detector, persistent queue and decision journal. Existing implementation evidence is in engineering roadmap; FR-004 source, CI and signed Android release verified (v12.1.12); device verification pending in #72. No changes to detection thresholds, BLE, scoring or schema merely for UI.

- [ ] Trace offload, refresh, background scheduling, default-off toggle, HR-only detection and queue; retain existing completion gate and deduplication.
- [ ] Shared modal with actual available processing stages: preparing records, analysing available samples, identifying candidates, checking existing workouts, complete. Do not claim movement/sport inference if unavailable.
- [ ] Foreground discovery progress; no intrusive modal when locked/backgrounded; preserve existing permission/notification fallback and local queue access.
- [ ] Show one candidate at a time with index/total, time range, duration and supported evidence; unknown sport remains unknown until chosen.
- [ ] Approve only current candidate; Edit type/start/end with validation and explicit approval; Reject records decision without workout; Later defers without loss.
- [ ] Advance to next candidate after decision; no bulk approval or automatic acceptance. Deferred candidates accessible later; no endless loop.
- [ ] Persist pending and decisions across restart; transactional overlap check against saved/imported workouts; idempotent racing actions and process-death recovery.
- [ ] Zero candidates: brief completion and dismiss; errors/cancel: safe return and retry; background continuation only where supported.
- [ ] Shared modal coordinator prevents overlapping updater/discovery; defer nonurgent modal while user is editing or installing; preserve navigation and accessibility.
- [ ] Tests: multiple candidates, duplicate/overlap, edited approval, rejection, deferral, restart, concurrent decisions, disabled toggle, permissions revoked, no data, process death, rotation, notification fallback.
- [ ] Android CI and signed release; physical phone review of multiple candidates, actual offload and background timing. No hardware claims from JVM tests.

## 5. FR-005 — large backup import reliability

Reported symptom: import fails for approximately 400 MB backup. Format, compressed/uncompressed size, device free space, error and failure stage unknown. No diagnosis yet.

- [ ] Collect redacted error, app/OS version, backup format/size and available storage; never request health backup publicly.
- [ ] Trace import/export path, parser, decompression, temporary copies, transactions, indexes, memory allocation and cancellation; reproduce with synthetic equivalent data.
- [ ] Measure peak heap, disk amplification, throughput and failure stage at small, 400 MB and larger synthetic sizes; test low-memory device.
- [ ] Design bounded-memory streaming/batching or staging as appropriate to format; validate schema, sizes, paths, archive expansion and malformed records; protect against zip traversal/bombs.
- [ ] Preflight free space; preserve source file and existing database; define merge/replace semantics from existing contract, never silently switch.
- [ ] Ensure atomic recovery or explicit resumable checkpoints with idempotency; no partial destructive restore; cancellation/process death safe; clean temporary data.
- [ ] Shared progress modal: reading, validating, importing, finalizing, verifying; actual bytes/records where known; accessible cancel and actionable errors.
- [ ] Verify counts, key uniqueness, timestamps, units, relationships and representative values; compare export/restore roundtrip; no silent truncation or duplicates.
- [ ] Tests: legacy formats, empty/corrupt/truncated input, 400 MB+, low disk, low heap, interruption, repeated restore, existing data preservation and malicious archive.
- [ ] Document measured limits and recovery procedure; physical large-file restore before closure. Do not claim arbitrary size support.

## 6. FR-006 — early metrics and transparent calibration

Goal: show meaningful available values without waiting unnecessarily for multiple days; never fabricate health measurements or hide uncertainty.

Owner request [#68](https://github.com/binesheb/noop/issues/68): display actual live and dated overnight measurements during calibration, with a clear trend/collection notice and real valid-night progress. Source `860de9dd` confirms 4 valid nights for provisional recovery and 14 for established baseline. Preserve scoring gates; do not fabricate recovery scores or treat stale or unsupported values as live. Some vitals are already independently surfaced; audit actual gaps. Owner approved 2026-12-28; queued after FR-021 → FR-003 → FR-004. Released v12.1.13; device verification remains open.

- [ ] Inventory each metric, source, minimum sample count, baseline window, current withholding rule and UI surfaces; distinguish raw measurements from derived scores.
- [ ] For each metric document whether provisional calculation is scientifically defensible; retain genuine minimum evidence requirements.
- [ ] Show available observed values immediately; derived provisional values only when validated method supports them. Missing/invalid data remains unavailable with reason, not zero.
- [ ] Show calibration state, observed days/samples versus actual requirement where known, reason for uncertainty and what improves it; no invented universal calibration duration.
- [ ] Clearly distinguish provisional, calibrated, stale and unavailable values across Today, Sleep, Trends and details; preserve units, timestamps and provenance.
- [ ] No misleading precision, clinical claims or alerts based on unreliable provisional scores; maintain existing non-medical disclaimer.
- [ ] If formulas or scoring change, follow VALIDATION_PROTOCOL.md, preregister prediction, held-out validation and parity ledger/oracles; no unreviewed threshold relaxation.
- [ ] Tests: zero/one/few days, sparse/invalid data, missing sensor, timezone/DST, imported history, transition to calibrated, regression against established baseline.
- [ ] Document metric-specific acceptance and platform differences; physical review and owner approval before release.

## 7. FR-007 — usability and accessibility

Cross-cutting acceptance for every change; standalone full-app audit is a separate backlog item.
- [ ] Inventory screens, navigation, settings, actions, permissions, empty/loading/error/success states and recovery paths.
- [ ] Use existing NOOP design tokens, typography, spacing, surfaces and theme support; no ad hoc redesign.
- [ ] Clear primary action, meaningful labels, safe destructive confirmation, visible progress and cancel/retry; no overlapping modals or blocked navigation.
- [ ] Test phone/foldable portrait/landscape, hinge/pane changes, large fonts, screen reader, focus order, contrast, touch targets, keyboard and long translations.
- [ ] Preserve user layout preferences, data, permissions and existing feature access; no removal without approval.
- [ ] Review screenshots and interaction evidence per changed screen; distinguish emulator from physical validation.
- [ ] Record each finding with severity, screen, reproduction, expected behavior, proposed fix, test and approval state. Prioritize data-loss and inaccessible core flows.

## 8. Maintenance and release governance

- Before each implementation/release: apply the mandatory all-PR/all-issue inventory and PRD mapping in [PRD.md](PRD.md#mandatory-pr--issue--prd-traceability) and [PR-ISSUE-TRACEABILITY.md](PR-ISSUE-TRACEABILITY.md); fetch latest main and reconcile related code, reviews, tests, privacy inventory and release notes. Record exact SHA, conflicts, approval and blocking disposition.
- One scoped change at a time; direct main unless owner authorizes branch/PR or existing guarded release policy requires isolation. Never bypass checks or rewrite published APKs.
- **Owner release cadence (2026-12-28): every independently approved application change, however small, is a separate update.** This includes feature additions, bug fixes, UI adjustments and application performance improvements. Split larger roadmap candidates into individually reviewable, coherent increments with their own approval and acceptance criteria; bundle only changes expressly approved together or strictly necessary to deliver the same safe increment.
- After each approved increment, continue through implementation, required checks, signed Android APK build, immutable versioned publication, downloaded-asset verification and a release/download link for owner testing; do not wait for unrelated backlog items or unavailable Apple runners. Assign the next version according to the existing version policy (normally a patch increment for a compatible small fix); do not reuse or replace an existing published version. Keep device confirmation distinct from CI/release verification. Never treat a failed test or security check as optional. A blocked release must be resolved within approved scope or reported for owner decision.
- Research, approval records and documentation-only housekeeping do not by themselves require an APK rebuild; the existing documentation-only exception remains. No candidate is approved merely by being listed. Maintain the checklist and release notes for each increment and proceed sequentially under the Approve / Reject / Hold model.
- Status lifecycle: REPORTED → PROPOSED → APPROVED → IN PROGRESS → IMPLEMENTED → CI VERIFIED → RELEASED → DEVICE VERIFIED; BLOCKED/HOLD/REJECTED are explicit. A checkmark requires evidence, not intent.
- Each task records requirement ID, priority, approval, dependencies, affected paths, commit/PR, test commands and results, release tag/asset digest, device evidence, limitations and next action. Unknowns remain unknown.
- Android release gates: exact candidate Linux checks, release unit tests, signed APK, package/version/certificate, actual downloaded SHA-256, immutable tag/asset, previous release unchanged. Obsolete Apple runner work may be cancelled when blocking newer Android releases; never cancel active required Android checks.
- Maintain this document in the same change or immediately following verified milestone; update PRD for normative changes, engineering roadmap for audit findings, and versioned release notes for delivered scope. No automatic release for documentation-only changes.
- No autonomous maintenance schedule is established by this document. Update on each feature request, approval, implementation checkpoint, test result, release and owner confirmation.

## 9. Checkpoint log

2026-12-28: baseline v12.1.8 owner-confirmed; 03/04 approved; 05 reported; 06/07 requested. Main inspected at SHA above. Open PRs #63 (Oura), #60 (diagnostic), #57 (historical notes) observed; not merged or included by this roadmap. No feature code or release changed by this checkpoint.

## 10. Comparative GitHub research — 2026-12-28

Evidence register: [FEATURE-RESEARCH.md](FEATURE-RESEARCH.md). Review of representative direct and adjacent open projects, including upstream, 35 individual PRs (16 merged, 14 open, 5 closed unmerged), and selective per-file patches. Source comparison pinned to `eafe0621a588754f11f9bf8f38115400b0707150`. No external code copied or executed. These proposed tasks do not change the approved 03/04 sequence or authorize implementation. FR-005 remains reported P0; FR-008 is a recommended P0 data-integrity triage, not a proven user-facing production incident. A pending audit is not proof a feature is missing.

| ID | Candidate | Priority | Authorization | Evidence state | Dependencies / existing audit |
|---|---|---|---|---|---|
| FR-008 | Imported sleep efficiency unit integrity | P0 | Proposed — approval pending | Source-confirmed contract mismatch; runtime impact unmeasured | AUD-016/017; FR-006 |
| FR-009 | Localized Apple Health archive recognition | P1 | Proposed — approval pending | Source-confirmed filename restriction; not reproduced on a translated device | AUD-017; FR-005 |
| FR-010 | Health Connect historical coverage and permission clarity | P1 | Proposed — approval pending | Missing manifest declaration at reviewed SHA; existing category and paging support | AUD-019/021 |
| FR-011 | Reliable history-sync progress and lifecycle | P1 | Proposed — approval pending | Existing sync state; measured completion/frontier and lifecycle robustness require verification | AUD-015/023/024; FR-004/007 |
| FR-012 | Calendar-day correctness and historical backfill | P1 | Proposed — approval pending | Existing DST diagnostics and membership tests; fixed-window scoring policy explicitly unresolved | AUD-016; FR-006 |
| FR-013 | Metric data provenance and quality detail | P1 | Proposed — approval pending | Existing source badges, provenance storage, calibration and source arbitration; completeness unverified | AUD-016/018; FR-006/007 |
| FR-014 | Workout interchange and route roundtrip | P2 | Proposed — approval pending | Activity import, route export and Health Connect route handling already exist; embedded Apple ZIP routes/policy require targeted review | AUD-017/021; FR-005 |
| FR-015 | Workout session and history integrity | P1 | Proposed — approval pending | Existing active workout store, approval journal and tests; full lifecycle audit needed | AUD-007/017; FR-004 |
| FR-016 | Local training-log depth and planning | P2 | Proposed — approval pending | Existing lifting import, workout catalog and manual editing; planned functionality parity not established | AUD-021; FR-004/007 |
| FR-017 | Device capability and battery-pack transparency | P1 | Proposed — approval pending | BatteryPackInfo protocol and tests already exist; visibility/device-specific support audit | AUD-015/021/024 |
| FR-018 | Large-history UI performance and accessibility | P1 | Proposed — approval pending | Existing usability backlog; performance budgets and long-history test gaps require characterization | AUD-022/023; FR-005/007 |
| FR-019 | Portable local exports and user-selected data ranges | P2 | Proposed — approval pending | Existing WHOOP CSV, backup and default-off self-hosted push; export granularity and coverage need inventory | AUD-017/018/019; FR-005 |
| FR-020 | Background resource and privacy regression suite | P1 | Proposed — approval pending | Existing AUD-015/018/019/020/024; targeted peer failure modes not verified | AUD-015/018/019/020/024; FR-003/004/011 |

### FR-008 — Imported sleep efficiency unit integrity (P0)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Source-confirmed contract mismatch; runtime impact unmeasured. **Dependencies:** AUD-016/017; FR-006. **Peer evidence:** [upstream #2941](https://github.com/ryanbr/noop/pull/2941).

- [ ] Trace all persisted daily/session efficiency values and display consumers across Android and Swift; reproduce with synthetic Oura/Fitbit/Garmin/Mi Band exports.
- [ ] Normalize explicitly declared input units at ingestion to the established fraction contract; reject invalid/ambiguous values; do not infer blindly from magnitude or rescale existing valid rows.
- [ ] Design a provenance-aware migration/repair only if affected stored rows can be identified safely; document how re-import behaves and protect unrelated data.
- [ ] Test explicit 0%, 85%, 100%, missing, invalid and fallback-derived values; verify both storage and UI, cross-platform oracle and existing database/backup roundtrip.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-009 — Localized Apple Health archive recognition (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Source-confirmed filename restriction; not reproduced on a translated device. **Dependencies:** AUD-017; FR-005. **Peer evidence:** [upstream #2914](https://github.com/ryanbr/noop/pull/2914), [OpenTracks #1868](https://github.com/OpenTracksApp/OpenTracks/pull/1868).

- [ ] Safely recognize the main HealthData XML from localized archives on Kotlin and Swift, prioritizing an unambiguous valid document and excluding unrelated XML/CDA.
- [ ] Use bounded streaming; preserve archive safety, path validation, parser limits, schema validation and existing English/raw XML support.
- [ ] Test English, Chinese, Russian, nested, mixed-case, ambiguous/malformed and missing main documents; fail with explanation and no partial destructive import.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-010 — Health Connect historical coverage and permission clarity (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Missing manifest declaration at reviewed SHA; existing category and paging support. **Dependencies:** AUD-019/021. **Peer evidence:** [HealthConnect Export #95](https://github.com/kas-cor/healthconnect-export/pull/95), [#109](https://github.com/kas-cor/healthconnect-export/pull/109).

- [ ] Audit available platform feature and history permission support against official Android documentation before coding; request explicit opt-in only when necessary.
- [ ] Show available date coverage by selected source/metric, limits, missing consent and permission-denied help; no claim that all historical data is obtainable.
- [ ] Retain existing least-privilege categories, paging, origin attribution and dedup; support old OS/provider fallback and permission revocation.
- [ ] Test recent and historical records with granted/denied/revoked permission, unsupported provider, unknown stage enum, partial grants and repeated imports.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-011 — Reliable history-sync progress and lifecycle (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing sync state; measured completion/frontier and lifecycle robustness require verification. **Dependencies:** AUD-015/023/024; FR-004/007. **Peer evidence:** [upstream #2751](https://github.com/ryanbr/noop/pull/2751), [#2756](https://github.com/ryanbr/noop/pull/2756), [#2946](https://github.com/ryanbr/noop/pull/2946), [WearSync #6](https://github.com/malik3d/Wearsync/pull/6).

- [ ] Inventory foreground/background sync state, timestamps, known backlog/chunks, connection status and previous successful sync; preserve existing completion gates.
- [ ] Show a consistent stage and last successful timestamp; estimate completion/ETA only with defensible denominator and uncertainty; otherwise indeterminate. Keep dashboard card positions stable.
- [ ] Trace cancellation/resume, disconnected/stalled link, process death and locks; use bounded retry/backoff and ensure no duplicate write or sync loss; do not change BLE protocol without hardware evidence.
- [ ] Test interruption, zero/unknown backlog, offline, rotation/fold, background OS limits and real strap history; collect CPU/battery, duration and no false-complete evidence.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-012 — Calendar-day correctness and historical backfill (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing DST diagnostics and membership tests; fixed-window scoring policy explicitly unresolved. **Dependencies:** AUD-016; FR-006. **Peer evidence:** [upstream #2856](https://github.com/ryanbr/noop/pull/2856), [wger #2591](https://github.com/wger-project/wger/pull/2591), [#2628](https://github.com/wger-project/wger/pull/2628).

- [ ] Review production day ownership and persisted offsets across sources; characterize adjacent-day membership and recomputation with existing diagnostics, not just totals.
- [ ] Propose explicit local-day/travel/DST semantics and migration strategy separately; no silent score change, timezone rewrite or universal 24 h assumption.
- [ ] Test 23/25-hour days, half-hour DST, IST, travel, midnight crossing, late import and backdated edits; check samples are not double-counted or dropped under approved policy.
- [ ] Require preregistered analytics validation, Swift/Kotlin oracle vectors and user-visible historical impact before any change.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-013 — Metric data provenance and quality detail (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing source badges, provenance storage, calibration and source arbitration; completeness unverified. **Dependencies:** AUD-016/018; FR-006/007. **Peer evidence:** [HealthConnect Export #85](https://github.com/kas-cor/healthconnect-export/pull/85), [#109](https://github.com/kas-cor/healthconnect-export/pull/109), [upstream #2583](https://github.com/ryanbr/noop/pull/2583).

- [ ] Map each displayed metric to device/origin, measured vs imported vs estimated, sample count/coverage, last observation, unit and calibration status.
- [ ] Expose provenance/why selected and conflicting/stale source information locally without exposing raw private data by default; do not mix incompatible HRV families or choose sources silently.
- [ ] Keep missing unknown values distinct from zero; audit source transitions and confidence language, preserve non-diagnostic scope.
- [ ] Test two conflicting sources, source removed, sparse/invalid sample, sensor/firmware transition, timezone and backup/restore parity.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-014 — Workout interchange and route roundtrip (P2)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Activity import, route export and Health Connect route handling already exist; embedded Apple ZIP routes/policy require targeted review. **Dependencies:** AUD-017/021; FR-005. **Peer evidence:** [upstream #2984](https://github.com/ryanbr/noop/pull/2984), [OpenTracks #2106](https://github.com/OpenTracksApp/OpenTracks/pull/2106), [#1980](https://github.com/OpenTracksApp/OpenTracks/pull/1980).

- [ ] Inventory supported GPX/TCX/FIT/KML/CSV formats per platform; don't promise unsupported formats. Verify explicit Apple Health export route references and safe match to workout.
- [ ] Define stable ID and timezone/units rules, preserve route association and precision; optional map/route export only on user action and no network dependency.
- [ ] Test roundtrips for supported formats, duplicate/mismatched routes, malformed coordinates, elevation, HR units and missing fields. No synthetic GPS if absent.
- [ ] Show route/location sensitivity before sharing and redact by default from diagnostics. Consider additional formats only after owner approval and license review.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-015 — Workout session and history integrity (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing active workout store, approval journal and tests; full lifecycle audit needed. **Dependencies:** AUD-007/017; FR-004. **Peer evidence:** [Goose #58](https://github.com/b-nnett/goose/pull/58), [wger #2512](https://github.com/wger-project/wger/pull/2512), [#2614](https://github.com/wger-project/wger/pull/2614).

- [ ] Test finish/dismiss/start again, stop/cancel/resume, process death and rotation; no stale summary or duplicate active workout.
- [ ] Ensure changing/deleting routine metadata does not erase completed records unless user explicitly confirms intended deletion; audit all relationships and recovery.
- [ ] Ensure deterministic list ordering and stable ID tie-breakers; transactional overlap/dedup, late imports and approval decisions remain intact.
- [ ] Add app-level regressions for parallel actions, long histories, same timestamp, rejected/deferred candidates and old database migration.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-016 — Local training-log depth and planning (P2)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing lifting import, workout catalog and manual editing; planned functionality parity not established. **Dependencies:** AUD-021; FR-004/007. **Peer evidence:** [wger README](https://github.com/wger-project/wger), [#2462](https://github.com/wger-project/wger/pull/2462), [#2591](https://github.com/wger-project/wger/pull/2591), [GoldenCheetah #5013](https://github.com/GoldenCheetah/GoldenCheetah/pull/5013).

- [ ] Inventory existing sets/reps/weights, notes, templates, progression, planned-vs-completed and personal record views; avoid duplicate feature implementation.
- [ ] Propose only missing offline pieces (e.g. user-authored session/sets notes, routine templates, planned vs completed history); defer nutrition database, gym accounts and cloud services.
- [ ] Keep edit history safe; dated zone/profile ranges may be absent and must never crash or silently provide false metrics.
- [ ] Test optional notes/empty fields, units, backdated records, routine changes, stable history and accessibility; no automated risky training prescriptions.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-017 — Device capability and battery-pack transparency (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** BatteryPackInfo protocol and tests already exist; visibility/device-specific support audit. **Dependencies:** AUD-015/021/024. **Peer evidence:** [Goose #49](https://github.com/b-nnett/goose/pull/49), [#50](https://github.com/b-nnett/goose/pull/50), [Gadgetbridge](https://github.com/Freeyourgadget/Gadgetbridge).

- [ ] Maintain verified model/firmware/OS feature capability matrix; distinguish supported, experimental, unavailable and not-tested, including current last-seen state.
- [ ] Trace existing charge pack/strap battery distinction and freshness/presence; expose only measured information, prevent stale or wrong-device values.
- [ ] Test absent pack, connect/disconnect, low battery, model change, unsupported command, invalid frame and battery stale state on real hardware when available.
- [ ] Keep new device onboarding and firmware changes separate; no vendor firmware, bypass or undocumented feature claim.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-018 — Large-history UI performance and accessibility (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing usability backlog; performance budgets and long-history test gaps require characterization. **Dependencies:** AUD-022/023; FR-005/007. **Peer evidence:** [HealthConnect Export #110](https://github.com/kas-cor/healthconnect-export/pull/110), [GoldenCheetah #4995](https://github.com/GoldenCheetah/GoldenCheetah/pull/4995), [upstream #2762](https://github.com/ryanbr/noop/pull/2762).

- [ ] Profile cold start, scrolling, metric plots, workout lists and import/restore progress at synthetic 1 day, 1 year and multi-year/400 MB workloads; record device/OS.
- [ ] Propose measured budgets and lazy/paged UI, bounded background work or render decimation where warranted; never decimate stored raw data or computed metrics.
- [ ] Keep UI responsive and progress cancellable; avoid retaining entire export text or all history in memory; compare repeated runs for memory growth.
- [ ] Test accessibility, large text, foldables, no network and slow storage; record baseline/post-change timing/heap/dropped frames and regressions.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-019 — Portable local exports and user-selected data ranges (P2)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing WHOOP CSV, backup and default-off self-hosted push; export granularity and coverage need inventory. **Dependencies:** AUD-017/018/019; FR-005. **Peer evidence:** [HealthConnect Export README](https://github.com/kas-cor/healthconnect-export), [#85](https://github.com/kas-cor/healthconnect-export/pull/85), [GoldenCheetah #4976](https://github.com/GoldenCheetah/GoldenCheetah/pull/4976).

- [ ] Inventory existing export formats, categories, date filters, raw samples/aggregates, units/offset/provenance, settings and schema version; do not create parallel backup format.
- [ ] Propose missing user-controlled local file exports (date range and selected categories); default to local/manual, optional scheduled local export only after approval.
- [ ] Use streaming, bounded files and clear counts, progress, cancellation and partial-export errors; preserve existing schema/version compatibility.
- [ ] Verify repeated export, actual file readability, date range and sample/source fidelity; no vendor cloud, mandatory account, telemetry or new external endpoint.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### FR-020 — Background resource and privacy regression suite (P1)

**Status:** PROPOSED (not approved). **Evidence/disposition:** Existing AUD-015/018/019/020/024; targeted peer failure modes not verified. **Dependencies:** AUD-015/018/019/020/024; FR-003/004/011. **Peer evidence:** [InfiniTime #2522](https://github.com/InfiniTimeOrg/InfiniTime/pull/2522), [WearSync #7](https://github.com/malik3d/Wearsync/pull/7), [upstream #2946](https://github.com/ryanbr/noop/pull/2946).

- [ ] Audit wake locks, foreground services, BLE callbacks, retries and coroutine cancellation on every terminal path; profile idle, syncing, alarm and workout sessions.
- [ ] Check debug/export redaction, secrets ignore/scan coverage, log retention, optional integration permissions and no health data sent by updater.
- [ ] Test deny/revoke permission, timeout, screen off, app restart, process death and constrained background execution; track battery, CPU and outbound network evidence.
- [ ] Retain security checks, existing default-off gates and release safeguards; document platform-specific limitations and unsupported device tests.
- [ ] Record exact source/test evidence, approval, applicable platform validation and unresolved limitations before implementation/closure.

### Research refinements to existing tasks (no new change approval)

- [ ] FR-005: reproduce the reported 400 MB backup with synthetic format/size/heap/disk cases; compare compressed/uncompressed bytes and current 2 GiB decompressed SQLite guard versus wearable importer's 256 MiB per-entry/1 GiB aggregate ceilings. Explicitly test oversize/partial-result and rollback safety; guards remain intact. Peer: [GoldenCheetah #4995](https://github.com/GoldenCheetah/GoldenCheetah/pull/4995), [OpenTracks #2125](https://github.com/OpenTracksApp/OpenTracks/pull/2125) (closed unmerged), [WearSync #6](https://github.com/malik3d/Wearsync/pull/6).
- [ ] FR-006/AUD-016: retain existing paired Banister coefficients and DST characterizations; audit citation-to-method and source/epoch calibration claims; no generic countdown copied from a peer. Peer: [upstream #2858](https://github.com/ryanbr/noop/pull/2858), [#2859](https://github.com/ryanbr/noop/pull/2859), [#2583](https://github.com/ryanbr/noop/pull/2583).
- [ ] FR-007: include long-history responsiveness and stable dashboard status placement, localized plural/status behavior, visible permission recovery and stable scroll position; no hiding/enabling/reordering existing cards without separate authorization. Peer: [upstream #2756](https://github.com/ryanbr/noop/pull/2756), [HealthConnect Export #110](https://github.com/kas-cor/healthconnect-export/pull/110).
- [ ] AUD-017: date-only wellness JSON fallback already present in Android; verify cross-platform behavior and regression coverage, do not reimplement blindly. Peer: [upstream #2992](https://github.com/ryanbr/noop/pull/2992).
- [ ] AUD-026: reconcile incoming upstream PRs by exact code comparison and status; recheck open research PRs before proposing implementation and retain disposition/evidence for rejected/superseded items.

**Research maintenance:** Before adding future candidate, search direct upstream and comparable projects, read individual PR (status/body/relevant patch), compare exact current source/test/docs, classify confirmed defect / partial / existing / unassessed / out of scope, then assign auditable acceptance tasks and owner decision. Research only; no feature source, PRD scope, tests, version, release or previous asset changes.

### 2026-12-28 — FR-005 urgent restore size refusal

Owner reported exact failure: “The backup archive is too large to restore safely.” The Android 2 GiB limit applies to decompressed SQLite, not the compressed file. At main `5f8567602376f1f614ec79ead6b3dc2738040af4`, BackupSyncScreen.kt mapped the recoverable TooLarge result to a dead-end failure, unlike SettingsScreen.kt. The scope of this expedited patch is confirmed size-only retry, conservative disk preflight and staging budget (including rollback/replacement and 64 MiB free-space reserve), separate non-overridable settings size rejection and retention of a rollback snapshot if its copy fails. No default cap removal, no validation bypass. Test cases exercise real ZIP/raw staging under a synthetic small storage budget and the unmodified 2 GiB policy boundary. No real 400 MB user backup has been inspected; physical restore and all FR-005 performance and process-death criteria remain pending. Release notes staged for v12.1.9; actual publication and device confirmation require evidence. Approved Change 03 and 04 remain in sequence after urgent recovery work.

**CI correction evidence (PR #64):** exact candidate `bd414b56dedc1b33c7ca700bdd4e62b1556b07a6` passed Android CI (52208996442), source hygiene (52208996449), localization (52208996473) and the Linux CodeQL Java/Kotlin, Python and Actions jobs (52208996505); Swift was cancelled. Both Linux Tools jobs (161448137479, 161448138031 in run 52208996461) ran 50 acceptance tests and failed only `test_checked_metadata_is_compact_v3_and_expands_losslessly` at line 215. Both independently emitted identical current semantic authority. The patch changes four net function and two constant identities, all unpaired; the existing staging signature changed from arity 5 to 6. The compact manifest is refreshed from those exact CI-derived hashes, and seven precise Android-local typed dispositions record the added identities (including the replacement signature). Existing pair and finding baselines, tests and guards remain unchanged. Local exact-file scanner confirmed the declaration deltas; complete checkout/Android execution was unavailable (Git certificate-chain failure). Fresh full CI and release verification remain required; physical restore remains unverified.

## Communication review

Use the [PRD information and communication criteria](PRD.md#information-and-communication-take-priority) in every approved increment. Review the installed version, available version, download, verification and installation messages first in FR-003. Track these remaining Android merge improvements with #65. The current zero-addition preview can still ask for confirmation with a disabled button. Distinguish all-duplicate previews from conflicts and deferred items, lead with what was preserved, explain background scoring and replace technical errors with actionable localized guidance.

## FR-021 — Intelligent Backup Merge

Owner approval dated 2026-12-28, target v12.1.10, P0. [Issue #67](https://github.com/binesheb/noop/issues/67). The conversation called this FR-008; FR-008 in the existing research register remains imported sleep efficiency, so FR-021 is the unambiguous repository identifier for the same approved change.

- Restore merges historical backup with existing/new app and strap data by default; never silently replace the live store. Provide optional destructive replace only after specific informed confirmation. Preserve latest settings and pairing by default.
- Audit record identity (including source/device, natural and unique keys, relationships, timestamps, edited/deleted records and derived caches); document a deterministic per-table conflict policy. Import backup-only records, retain current-only records, skip duplicates, fill missing values only when safe, preserve current conflicts unless a verified rule applies, and recalculate affected derived periods without destroying source observations.
- Validate origin, schema, integrity and storage. Preview real import/duplicate/conflict counts, preserve a safety snapshot, coordinate concurrent writers and strap sync, and make operation atomic/recoverable if cancelled, interrupted, process killed or storage exhausted. No destructive fallback. Keep existing backup format; assess Apple compatibility and disclose platform limits.
- Implement measured stage progress/report and safe cancellation, including relevant shared restore-progress requirements in [#65](https://github.com/binesheb/noop/issues/65). No fabricated totals/ETA.
- Acceptance: repeated import is idempotent; old/new overlap, conflicts, linked tables, tombstones, preservation of current settings, failure rollback, concurrent sync and process interruption tested. Existing oversize and origin/integrity gates remain. Android CI and applicable release gates pass before signed APK publication. Owner physical upgrade/merge/strap-sync validation remains distinct. Do not start FR-003 until the signed merge release is verified.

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

## NOOP-R001 — prioritized single-change UX register

2026-12-29; [#71](https://github.com/binesheb/noop/issues/71); approved documentation baseline `a2ce09a6527b2729a96ea15ad6fe4751b9f52158`. Normative requirements: [PRD](PRD.md#noop-r001--single-change-delivery-governance-2026-12-29). This is the implementation queue, not a claim of completed features. R001 is approved documentation-only; R002 is conditional; all other R candidates require exact-head owner approval, source-gap audit and independent version assignment. If existing equivalent behavior is confirmed, record evidence instead of manufacturing a release. Priority P0 blocking integrity/security, P1 core usefulness, P2 optional enhancement; dependency order takes precedence. Within the new UX queue, prioritize reliable data/states, understanding alerts and user-visible clarity before decorative enhancement; motion foundation before effects. The R IDs are stable identifiers, not a promise of version numbers or strict priority between independent branches.

**Preserved existing queue:** FR-021 released v12.1.10 (hardware confirmation pending); original functional sequence FR-003 native updater (#54, released v12.1.11), FR-004 workout discovery (released v12.1.12; physical validation pending), FR-006 calibration (#68, released v12.1.13), FR-023 silent background activity (#73, released v12.1.14; physical acceptance pending), then independent FR-022A–H (#70; no reserved version). Recheck critical blockers before the next release. Reconcile approved #65 residual progress and #66 ENG-001 separately; do not conflate or bundle them. Existing FR-008–020 and FR-007 retain their own priorities, evidence and approvals; resolve overlap with these R candidates in the same requirement mapping (not duplicate implementation). New UX branches proceed in owner-approved dependency order after the applicable earlier release gates. Haptic R022–R024 and connection/freshness R003–R007 are P1 information-first candidates, not delayed by optional animations.

| Candidate | Requirement (NOOP prefix) | Priority | Single increment | Depends on | Acceptance target |
|---|---|---|---|---|---|
| R001 | GOV-001–003 | P0 | Consolidate existing roadmap and PRD | — | Docs-only checkpoint; verify exact main and scoped files |
| R002 | AUD / FR-008 | P0 | First confirmed critical in-scope defect (conditional) | R001 | New exact evidence, single defect, dedicated approval; skip if no confirmed blocker |
| R003 | UX-015 | P1 | Bluetooth connection state | R001 | Show connecting/connected/disconnected, verified source and recovery action |
| R004 | UX-015 / FR-011 | P1 | Sync state and progress | R003 | Distinguish sync from connection; measured progress or indeterminate, failure/retry |
| R005 | UX-008 / FR-013 | P1 | Reading freshness | R004 | Show measured time/age; stale/live/history distinct |
| R006 | UX-017 / FR-013 | P1 | Data completeness | R005 | Explain valid coverage, missing and unsupported data independently |
| R007 | UX-017 / FR-006 | P1 | Estimate identification | R006 | Label estimated/preliminary/measured; keep source and uncertainty |
| R008 | UX-003 | P1 | Shared motion framework | R001 | Lifecycle, reduced motion, static fallback, power/performance and theme token tests |
| R009 | UX-004 | P1 | Pulse Halo on existing live HR card | R005, R008 | Only reliable live HR drives cadence; stop gracefully on stale/disconnect |
| R010 | UX-004 | P1 | Pulse animation style preference | R009 | Select Halo/Ripple/decorative trace/Living Orb/Classic Heart/None; persist choice; real trace never imply ECG |
| R011 | UX-004 | P2 | Adaptive pulse zone colours | R010 | Use existing validated zones; text and contrast; neutral if unknown |
| R012 | UX-004 | P2 | Motion intensity preference | R010 | Persistent intensity; system reduce-motion overrides |
| R013 | UX-004 | P2 | Beat-to-beat timing | R009 | Use verified R-R intervals if available, else explicitly HR-paced, no synthetic measured beats |
| R014 | UX-029 / FR-017 | P1 | Energy Halo charging state | R008, R003 | Theme-consistent energetic animation only for confirmed charging, static unknown state |
| R015 | UX-029 | P1 | Fluidic green charging fill | R014 | Radiating green fluid follows actual charge %, never animates fabricated progress |
| R016 | UX-029 | P2 | Charging style preference | R015 | Persist Energy Halo/Fluidic/Static selection, accessible preview |
| R017 | UX-029 | P2 | Charging completion transition | R014 | Transition once only on verified completion; no false 100% |
| R018 | UX-029 | P2 | Charging interruption state | R014 | Distinguish disconnect/interrupted/unknown; stop animation |
| R019 | UX-014 / FR-017 | P1 | Battery history | R014 | Time-stamped measured values and device source; gaps explicit |
| R020 | UX-014 | P2 | Charging ETA | R019 | Estimate only when defensible; qualify uncertainty, no invented ETA |
| R021 | UX-014 | P2 | Battery lifetime estimate | R019 | Evidence-based discharge estimate, label uncertainty, no fabricated values |
| R022 | UX-001 | P1 | Local app-triggered haptic event record | R001 | Minimal typed reason/time/source; distinguish command sent/acknowledged or unknown |
| R023 | UX-001 | P1 | Why did my band vibrate? | R022 | Show latest verified event/reason and honest unknown for unattributed vibration |
| R024 | UX-001 | P1 | Haptic event history | R023 | Chronology/filter, data minimization and retention; no private notification content |
| R025 | UX-001 | P2 | Optional phone alert explanation | R023 | Opt-in permission-aware notification; avoid duplicate or sensitive alerts |
| R026 | UX-001 | P2 | Distinct haptic patterns | R022 | Verified supported commands only, preserve safety/protocol limits and existing defaults |
| R027 | UX-001 / FR-017 | P2 | Device-generated haptic events | R024 | Capability-gated verified event evidence; unknown where firmware provides none |
| R028 | UX-005 | P1 | HRV card clarity | R005 | One card; measured value, time, source, baseline context and missing state |
| R029 | UX-005 | P1 | Resting HR card clarity | R028 | One card; units, measured age, trend, source and availability |
| R030 | UX-005 / FR-006 | P1 | Recovery card clarity | R029 | One card; measured versus preliminary score, existing validated thresholds |
| R031 | UX-005 / FR-002 | P1 | Sleep card clarity | R030 | One card; measured duration/coverage, date and data gaps |
| R032 | UX-005 | P1 | Strain card clarity | R031 | One card; existing calculation, trend/context and date |
| R033 | UX-005 | P1 | Stress card clarity | R032 | One card only if supported; qualified metric and age |
| R034 | UX-005 | P1 | SpO2 card clarity | R033 | One card; percent, timestamp and device availability |
| R035 | UX-005 | P1 | Respiratory rate card clarity | R034 | One card; units, source, date and unsupported state |
| R036 | UX-005 | P1 | Skin temperature card clarity | R035 | One card; units, baseline deviation only when valid, no clinical interpretation |
| R037 | UX-005 | P1 | Energy card clarity | R036 | One card; label existing computed metric and evidence; no new score |
| R038 | UX-005 | P1 | Activity or steps card clarity | R037 | One identified card, avoid duplicated counts; other cards need separate approval |
| R039 | UX-010 / UX-002 | P1 | Global feature search | R001 | Local index links to actual available existing destinations/actions |
| R040 | UX-009 / FR-012 | P1 | Unified date selector | R001 | One surface initially; timezone/local-day correctness, retain navigation |
| R041 | UX-006 | P1 | Expandable details | R028 | One existing card first; accessible disclosure with all existing information |
| R042 | UX-016 | P1 | Interactive chart detail | R041 | One chart; touch/accessibility value, date, units and missing state |
| R043 | UX-018 | P1 | Contextual bottom sheet | R041 | One existing flow; focus, dismiss, back and retained state |
| R044 | UX-002 / UX-003 | P1 | Expose one hidden feature | R039 | Approve exact feature and location after audit; keep other cards and functionality unchanged |
| R045 | UX-007 | P1 | Card visibility control | R044 | Audit existing feature first; persist/restore one card visibility without data loss |
| R046 | UX-007 | P1 | Card ordering control | R045 | Audit existing ordering first; one card move, saved layout intact |
| R047 | UX-027 | P2 | Layout reset | R046 | Explicit confirmation; restore defaults without health data deletion |
| R048 | UX-012 | P2 | Compact density | R045 | Opt-in density; preserve readable fonts/touch targets |
| R049 | UX-012 | P2 | Focus view | R048 | Optional focus, reversible, no removed functionality |
| R050 | UX-013 | P2 | Morning context | R049 | Opt-in contextual emphasis, no automatic card relocation |
| R051 | UX-013 | P2 | Afternoon context | R050 | Independent daypart with stable saved layout |
| R052 | UX-013 | P2 | Evening context | R051 | Independent daypart with stable saved layout |
| R053 | UX-013 | P2 | Night context | R052 | Independent daypart, minimize motion and preserve readability |
| R054 | UX-011 | P1 | Health timeline | R005 | Local chronological evidence, source, no duplication |
| R055 | UX-021 / FR-004 | P1 | Workout focus view | R005 | One bounded existing workout view; preserve detection and approval behavior |
| R056 | UX-022 / UX-001 | P1 | Notification centre refinement | R024 | Audit existing notification center; one specific surface improvement, no privacy regression |
| R057 | UX-025 | P1 | Privacy mode | R001 | Mask sensitive data where selected; explicit reversible status |
| R058 | UX-024 | P2 | AMOLED theme option | R008 | Use Liquid Metal tokens, contrast and persistent choice |
| R059 | UX-023 | P2 | One-handed reachability | R044 | One agreed screen/action; no removed options |
| R060 | UX-028 | P2 | Foldable layout improvement | R044 | Audit existing adaptive panes; one surface, posture and saved state tests |
| R061 | UX-028 | P2 | Tablet layout improvement | R060 | Separate responsive surface, rotation and accessible pane tests |
| R062 | UX-019 | P2 | Heart rate widget | R005, R057 | Opt-in, source/age, stale handling, privacy and lifecycle tests |
| R063 | UX-019 | P2 | Battery widget | R014, R057 | Opt-in, measured %, charging/unknown and age |
| R064 | UX-019 | P2 | Recovery widget | R030, R057 | Opt-in, appropriate score availability and privacy |
| R065 | UX-020 | P2 | Lock-screen heart rate | R062, R057 | Platform support and permission audit, private by default, stop control |
| R066 | UX-026 | P2 | Onboarding clarity | R044 | One bounded onboarding step; permissions, capabilities and existing setup preserved |
| R067 | UX-004 | P2 | Pulse trend context | R009 | Separate measured HR trend from decorative animation; stale handling |
| R068 | UX-004 | P2 | Pulse colour preference | R011 | Fixed/adaptive/monochrome, accessible contrast and persistent choice |
| R069 | UX-004 | P2 | Pulse style preview/reset | R010 | Clearly labeled preview, reset preference without changing health data |
| R070 | UX-029 | P2 | Charging-start transition | R014 | One event per verified start; no animation on uncertain state |
| R071 | UX-029 | P2 | Charging completion notification | R017 | Optional privacy-conscious notification once on verified completion |
| R072 | UX-029 | P2 | Charging interruption notification | R018 | Optional privacy-conscious alert only when verified; no duplicates |
| R073 | UX-003 / UX-004 | P2 | Low-power animation behavior | R008 | System battery saver and lifecycle respect; stop or limit rendering; measured resource regression |
| R074 | UX-003 | P2 | Breathing-context motion | R008 | Optional existing breathing surface only, not an inferred respiratory reading |
| R075 | UX-003 | P2 | Sleep-context motion | R008 | Optional sleep surface, no fake measurement, reduced-motion compliant |
| R076 | UX-002 | P2 | Discoverable quick action | R044 | One exact existing action, user control and retained original access |
| R077 | UX-002 | P2 | Additional hidden feature / card relocation | R044 | Repeat only via new unique increment ID, one card or feature per release after approval |

**Information architecture boundary:** Today / Health / Activity / Insights / Device are conceptual destinations for future audit, not permission for a new navigation bar or mass relocation. Document current screen/card/More-menu inventory first, including existing customization and wide layouts. Propose exact one feature/card location change and verify all original functions remain discoverable; repeated moves receive independent IDs, approvals and releases. Competitive research is maintained in existing FR-008–020 and the existing feature research documentation; use it for comparisons, not for copying another product. 

**Per-candidate decision record:** ID, issue, exact latest main SHA, proposed version (assigned only after version checks), evidence and scope/exclusions, affected paths and dependencies, approval/hold/rejection and date, test plan and results, PRD/roadmap/trace links, release SHA/tag/download/digest, hardware status, limitations and next action. Follow NOOP-GOV-001–003. No automatic execution schedule.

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

### FR-006 Android release gate — 2026-12-29

Exact source candidate `512e6799785f2262bf73b45d5aeffd4322980fe8`: [Android debug build and unit tests](https://github.com/binesheb/noop/actions/runs/52559937511), [Tools Python 3.11/3.12 acceptance and parity](https://github.com/binesheb/noop/actions/runs/52559937394), [i18n](https://github.com/binesheb/noop/actions/runs/52559937287), and [source hygiene](https://github.com/binesheb/noop/actions/runs/52559937336) passed. [CodeQL](https://github.com/binesheb/noop/actions/runs/52559937280): Java/Kotlin, Actions and Python passed; Swift cancelled, overall workflow failure due to cancelled leg; no Apple verification claimed. Android FR-006 implementation accepted for guarded v12.1.13 release attempt; signed build, publication, checksum and physical-device acceptance remain pending. Keep #68 open. No other feature authorized by this checkpoint.

### FR-006 Android publication evidence — 2026-12-29

FR-006 Android v12.1.13 published 2026-12-29 17:46:58 UTC. [Guarded release run 52576669659](https://github.com/binesheb/noop/actions/runs/52576669659) passed bump, signed Android unit tests/build, signature/package/version verification, immutable attachment and downloaded APK checksum/publication. Latest stable [v12.1.13](https://github.com/binesheb/noop/releases/tag/v12.1.13) points to `1d53efbd3202ce3ea1b0e10a03a211c20d3e9c2f`; APK `NOOP-android-v12.1.13.apk`, 22730410 bytes, SHA-256 `f8ca3b596771bd06af65e95e2b86f7ab4b3784a85d9c2a90aa9bfe0d19667811`, matching publication workflow hash and GitHub asset digest. Package `com.noop.whoop.staging`, versionName `12.1.13-staging`, versionCode 571 (previous 570), signer SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab` matched workflow continuity guard. Candidate Android and Tools gates recorded above; Java/Kotlin CodeQL passed, Swift cancelled. Independent [Apple run 52578432506](https://github.com/binesheb/noop/actions/runs/52578432506): iOS/macOS cancelled, AltStore skipped. No physical device test or Apple release acceptance claimed; #68 remains open for hardware acceptance. No FR-022 work.

## FR-023 — Silent background activity indicators (Android v12.1.14 published; device acceptance pending)

Owner approval 2026-12-29, [#73](https://github.com/binesheb/noop/issues/73); base `9f19f50c0374e6eb6f86b9a31d60c4b4cb18f3c1`, a documentation-only successor of audited release source `1d53efbd3202ce3ea1b0e10a03a211c20d3e9c2f`, after verified FR-006 release. FR-022A remains multi-wearable collection, not this change. Priority P1 (immediate next release). Reuse the existing app-shell sync status surface. Show actual history offload (acknowledged chunks, starting page backlog), existing BLE post-offload history analysis, and actual workout discovery stages together with one muted indeterminate progress indicator. There is no reliable total; no fabricated percent or ETA. Respect reduced motion with a nonmoving cue; localized labels use Liquid Metal design tokens. Do not block navigation, create a card, issue a routine alert, or show a successful completion popup. Each completed activity disappears independently; queued history is explicitly pending, not active. Lifecycle, update, changelog and editor presentation gates hide the strip without cancelling the worker; a resumed or rotated shell observes the current process state. Cancellation and disabling discovery reset its snapshot, late callbacks cannot revive it, and failures are inline with retry/dismiss. Keep pending candidate journal, review screen/card/Settings, notification and opt-in background overlay for actual decisions; no automatic approvals. Mandatory connection foreground-service notification is already silent, low importance, no vibration/sound; retain disconnect and OS behavior. Keep the existing tappable Today sync chip and local sleep freshness/error context, but remove duplicated Today progress and the Sleep pulse. User-initiated import, backup/restore, firmware/update, and the opt-in Self-hosted Push screen retain their dedicated progress, intervention and failure paths; the durable push status is not assumed to represent current worker execution in the shell. No change to detector, scorer, BLE protocol, data, permissions, backup, Apple code or navigation/card order.

Acceptance evidence: `GlobalSyncProgressStateTest` and `BackgroundActivityStateTest` cover honest measured counts, overlap, independent completion, pending vs active, pause/resume presentation, late callbacks, failure/retry state and dismissal. Existing workout queue policy tests remain authoritative for approval semantics. Source audit only for mandatory notification and action preservation; nine locale resource files added. Android build/JVM, Tools Python, i18n, source hygiene and applicable CodeQL passed on the exact corrected source candidate (evidence below); signed release verification subsequently passed (see publication evidence below). Hardware test: start sync and discovery together; navigate Today/More/Sleep, rotate/background/resume, enable reduced motion, cancel/disable and re-enable detection, verify silent routine progress clears and real review/Retry remains reachable. Confirm Android upgrade data retention and notification channel behavior separately; keep #73 open until physical evidence. Versioned release notes were withheld until the corrected candidate checks passed.

Initial FR-023 [Android build 52598574469](https://github.com/binesheb/noop/actions/runs/52598574469) failed at compilation on the Health and Intelligence screens: two remaining callers still passed the removed chunk-count parameter to the contextual freshness note. Convert those callers to the same static text; Intelligence observes only the backfilling Boolean. The app shell remains the single progress-count/animation authority; all existing sync/reconnect controls stay intact. The corrected candidate passed all applicable source gates; see the release gate below.

### FR-023 Android release gate — 2026-12-30

Exact corrected source candidate `f01c3a122225cb4b5de735b4a3c2e3c5462f703b` (two commits ahead of the approved FR-006 documentation base; no unrelated changes): [Android debug build and full JVM unit tests 52599268887](https://github.com/binesheb/noop/actions/runs/52599268887), [Tools Python 3.11/3.12 repository acceptance, parity and legacy R-R contract 52599268754](https://github.com/binesheb/noop/actions/runs/52599268754), [i18n 52599268766](https://github.com/binesheb/noop/actions/runs/52599268766) and [source hygiene 52599268765](https://github.com/binesheb/noop/actions/runs/52599268765) all passed. [CodeQL 52599268824](https://github.com/binesheb/noop/actions/runs/52599268824) had all three applicable analysis jobs pass (Java/Kotlin 162760630549, Python 162760630659, Actions 162760630702); Swift 162760630064 cancelled, overall workflow failure, no Apple verification claimed. [Release selector 52599268800](https://github.com/binesheb/noop/actions/runs/52599268800) correctly skipped Android and publication without versioned notes. Latest stable was still v12.1.13 and v12.1.14 release/tag absent at this gate. All applicable candidate checks passed; the owner-approved FR-023 is eligible for the guarded Android v12.1.14 release attempt via the versioned notes in this commit only. At that candidate gate, signed release build, package/signature/version checks, downloaded checksum and publication were still pending; these subsequently passed (see below). Physical device acceptance remains pending. Keep #73 open; do not authorize another feature.

### FR-023 Android publication evidence — 2026-12-30

FR-023 Android [v12.1.14](https://github.com/binesheb/noop/releases/tag/v12.1.14) was published 2026-12-30 04:11:06 UTC (09:41:06 IST); GitHub latest release and tag metadata independently agree that this is the latest stable, non-draft, non-prerelease release (release ID 503407849). Tag target and release target are exactly `57031520142f8117fc8f85a6af2451a9a6253bb5`. The guarded [release run 52675002188](https://github.com/binesheb/noop/actions/runs/52675002188), triggered on `13c9baba9b5aa8a4547634e055c6cfa6475aad53`, passed all four jobs:

- [Bump 163015079207](https://github.com/binesheb/noop/actions/runs/52675002188/job/163015079207) passed and pushed the exact direct successor `57031520142f8117fc8f85a6af2451a9a6253bb5`; diff contains only Android/Apple version/build-number and generated What's New/changelog locale updates.
- [Android 163015440001](https://github.com/binesheb/noop/actions/runs/52675002188/job/163015440001) checked out that exact SHA; full unit tests and staging-release APK build passed, as did signature/identity check, draft creation and guarded immutable attachment (no-overwrite protection). APK identity: `com.noop.whoop.staging`, versionName `12.1.14-staging`, versionCode 572. V2 signer certificate SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab` matches the actual v12.1.13 signing log ([job 162683009661](https://github.com/binesheb/noop/actions/runs/52576669659/job/162683009661), code 571). This is the fork's staging/test signing identity, not official production signing.
- [Publish 163021013238](https://github.com/binesheb/noop/actions/runs/52675002188/job/163021013238) downloaded and checksum-verified the APK (`NOOP-android-v12.1.14.apk: OK`), verified tag/target and published. GitHub public asset metadata: [NOOP-android-v12.1.14.apk](https://github.com/binesheb/noop/releases/download/v12.1.14/NOOP-android-v12.1.14.apk), asset ID 969310346, 22,733,862 bytes, SHA-256 `ff53bd23d92175a0b3d1b8e0f24c9599d70f25b25a7daecb4390b6e1eab39d4e` exactly matches the publication job's computed hash; no local APK download or physical install performed during this evidence checkpoint. GitHub release-level immutable flag is false; the workflow's attachment guard, not a GitHub immutable-release setting, prevents overwrite during publishing.
- [Apple queue 163021220640](https://github.com/binesheb/noop/actions/runs/52675002188/job/163021220640) successfully queued the independent Apple workflow. [Apple run 52676906770](https://github.com/binesheb/noop/actions/runs/52676906770), exact release source, overall failure: prepare 163021327562 and unsigned iOS build/attach 163021535803 passed; macOS 163021535862 cancelled; AltStore update 163025608258 passed. The independently attached unsigned iOS IPA (asset 969355393, 22,022,555 bytes) is not a signed or device-accepted Apple release. Swift CodeQL was cancelled on the candidate; no Apple physical acceptance or Apple feature change claimed.

Exact main lineage verified: approved base `9f19f50c0374e6eb6f86b9a31d60c4b4cb18f3c1` → FR-023 implementation `622a4f38aa5d7e25f41117ff2110f717a7486ed5` → Android caller correction `f01c3a122225cb4b5de735b4a3c2e3c5462f703b` → five-file documentation/notes `13c9baba9b5aa8a4547634e055c6cfa6475aad53` → guarded version/changelog bump `57031520142f8117fc8f85a6af2451a9a6253bb5` (tag) → automated AltStore-only `a2eee49ed9026b5f6cde4473785ff5a896b0cb62` (owner authorized reconciliation on 2026-12-30; Apple job log confirms direct push and diff lists only `altstore-source.json`). Source candidate comparison is exactly two commits and 25 files: 11 Android UI Kotlin files, nine background activity locale resources, one JVM test file and four governance docs. No scoring, BLE, storage or Apple feature implementation changes. No asset overwritten, release republished, or new version triggered by this checkpoint.

**Delivery: FR-023 implemented, signed Android publication verified.** [#73](https://github.com/binesheb/noop/issues/73) remains open for physical Android acceptance (upgrade/data retention, overlap, navigation, rotation/background/resume, reduced motion, dismissal/retry, and low/silent mandatory notification behavior). FR-022A remains reserved for multi-wearable; #68, #72 and #54 unchanged. No other feature authorized.

### NOOP-A11Y-001 — Live heart-rate accessibility (2026-12-30; approved, candidate v12.1.15)

Owner approved the single Android presentation change against main `3bb24ffcb4047363a7de8bd8476755b2d15abba6`: `LiveScreen.kt` HeartReadout currently clears the semantics of its animated BPM number. Set the accessible description to the current BPM target value, not the visual count-up intermediate; retain the adjacent existing Heart Rate and bpm text, null placeholder, animation and touch behavior. FR-007 / NOOP-UX-003 accessibility. No heart-rate computation, data, Bluetooth, privacy, permissions, Apple or card layout changes. [Android Compose semantics guidance](https://developer.android.com/develop/ui/compose/accessibility/merging-clearing); [Apple accessibility guidance](https://developer.apple.com/design/human-interface-guidelines/accessibility). Candidate acceptance: exact scoped source/Android build/JVM/i18n/hygiene/applicable CodeQL checks before the guarded signed staging release, plus physical TalkBack reading of present/no-data states and unchanged vessel interaction (device acceptance pending). No release claimed until actual package, monotonic versionCode, signer and downloaded digest are verified. All prior physical gates remain open.

### NOOP-A11Y-001 candidate release gate — 2026-12-30

Exact source `88e4df1010d7dd81c86120e19fa38f522d3c8153` contains one accessibility line in HeartReadout and four documentation deltas. [Android CI 52713878453](https://github.com/binesheb/noop/actions/runs/52713878453) debug APK and full JVM unit-test task passed; [source hygiene 52713878446](https://github.com/binesheb/noop/actions/runs/52713878446), [i18n 52713878463](https://github.com/binesheb/noop/actions/runs/52713878463), [Tools Python 52713878513](https://github.com/binesheb/noop/actions/runs/52713878513) passed. [CodeQL 52713878505](https://github.com/binesheb/noop/actions/runs/52713878505) Java/Kotlin, Python and Actions passed; Swift cancelled without runner allocation (no Apple code changed). Proceed with owner-approved guarded Android staging release v12.1.15 using matching notes; no device deployment or physical TalkBack claim. Verify actual signed APK, tag target, versionCode, signer and download digest independently before recording publication.

### NOOP-A11Y-001 delivery — 2026-12-30

[v12.1.15 Android staging release](https://github.com/binesheb/noop/releases/tag/v12.1.15) published 09:27:59 UTC (14:57:59 IST), non-draft/non-prerelease. [Guarded release 52718981238](https://github.com/binesheb/noop/actions/runs/52718981238) passed bump, Android unit tests, staging APK build, package/signature verification, attachment and downloaded SHA-256 check; tag and release target both `c6cca0c5f57c24ebec0ec9557f3abdb02d34f50c`. APK `NOOP-android-v12.1.15.apk`, 22,735,078 bytes, SHA-256 `b936d0f4d5da1ebdb6c89a0cb5f2b4ff25a5f0529b395987402dbb1148807d65` (GitHub asset digest equals verified publish-run hash). Package `com.noop.whoop.staging`, versionName `12.1.15-staging`, versionCode 573 (previous 572), signer SHA-256 continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag is false; guarded workflow preserves tag and asset without overwriting. Apple artifact workflow queued independently; no Apple source feature change, no installability claim. Physical TalkBack, upgrade/data retention and previous hardware acceptance remain open. Only the approved accessibility increment was released.

### NOOP-MOTION-001 — Quiet progress respects low-power motion preferences (2026-12-30; approved, candidate v12.1.16)

Owner approved one Android presentation line against main `d4c4a4e8d10cde1d0e2bdd1ffbbda0a55640d881`: GlobalSyncProgressHost uses the existing `rememberPoseStill()` instead of `rememberReduceMotion()`, so system reduced motion, battery saver, or in-app Quiet Motion show the existing static indeterminate cue. Normal mode continues the existing subtle animation. Stage text, measured sync counts, pending/failure handling, background workers, notifications, layouts and data remain unchanged. R008/R073 and FR-023. [Android power-save guidance](https://developer.android.com/reference/android/os/PowerManager); [Apple motion guidance](https://developer.apple.com/design/human-interface-guidelines/motion). Candidate acceptance: exact one-line scope, applicable Android build/JVM/i18n/hygiene/CodeQL checks; physical toggle each preference during active sync/discovery, verify the cue and text remain, work continues, normal motion returns. No measured battery saving or hardware claim. Guarded signed staging release v12.1.16 only after source checks and package/version/signer/download digest verification. Prior device acceptance remains open.

### NOOP-MOTION-001 candidate release gate — 2026-12-30

Exact source `34ca7ffc159271a9d0f125292a76813d83cae8c8` contains one GlobalSyncProgressHost motion-guard line and four governance documentation deltas. [Android CI 52728762793](https://github.com/binesheb/noop/actions/runs/52728762793) debug APK and full JVM test task passed; [source hygiene 52728762877](https://github.com/binesheb/noop/actions/runs/52728762877), [i18n 52728762839](https://github.com/binesheb/noop/actions/runs/52728762839), [Tools Python 52728762840](https://github.com/binesheb/noop/actions/runs/52728762840) passed. [CodeQL 52728762944](https://github.com/binesheb/noop/actions/runs/52728762944) Java/Kotlin, Python and Actions passed; Swift cancelled before runner allocation (no Apple feature change). Owner-approved guarded v12.1.16 staging release may proceed with matching notes; verify actual signed APK and downloaded digest. Physical preference-toggle, sync and upgrade acceptance remain open; no measured power reduction or device deployment claimed.

### NOOP-MOTION-001 delivery — 2026-12-30

[v12.1.16 Android staging release](https://github.com/binesheb/noop/releases/tag/v12.1.16) published 10:55:47 UTC (16:25:47 IST), non-draft/non-prerelease. [Guarded release 52733134659](https://github.com/binesheb/noop/actions/runs/52733134659) passed bump, Android unit tests, staging APK build, package/signature verification, attachment and downloaded SHA-256 check; tag and release target both `05b8b17433aead2750f1e0f0f11639d7ad099d5f`. APK `NOOP-android-v12.1.16.apk`, 22,736,158 bytes, SHA-256 `89ff0f7e0101c020f203a09eace90507c99bc9296b529954f52f1ab25375f211` (GitHub asset digest matches verified download hash). Package `com.noop.whoop.staging`, versionName `12.1.16-staging`, versionCode 574 (previous 573), signer SHA-256 continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag is false; guarded workflow preserves tag/asset without overwriting. Apple artifact workflow independent; no Apple feature change or installability claim. Physical smoke test: upgrade without uninstall, preserve existing data/settings, active progress with normal motion then Quiet Motion, Battery Saver and Reduce Motion separately, navigation/rotation/review/Retry, TalkBack BPM. These remain device gates, not claimed verified. No other feature released.

### NOOP-HR-TIME-001 — Timestamped live HR chart (2026-12-30; approved, candidate v12.1.17)

Owner approved one Android presentation line against main `d52e7ba9d1e648285cc06ba982bb8f68daa79ff3`: HealthScreen HeartRateSection uses its timestamped UI sample buffer instead of `hrSeries` fallback points whose timestamps were synthesized from untimed R-R values or a duplicated reading. Until two actual UI sample ticks exist, retain the existing numeric or no-reading fallback; then render the existing time-axis chart. These are screen sample timestamps, not claimed raw sensor timestamps. Numeric HR including existing R-R-derived fallback, sampling cadence/cap, chart design, sensing, scoring, storage, permissions and Apple behavior remain unchanged. R005 / UX-008 data honesty; [Apple chart guidance](https://developer.apple.com/design/human-interface-guidelines/charts). Acceptance: source diff, Android build/full JVM/i18n/hygiene/applicable CodeQL, physical zero/one/two samples and reconnect/no-data transitions. No release until guarded signed staging package, monotonic versionCode, signer and downloaded digest are verified. No physical device acceptance claimed.

### NOOP-HR-TIME-001 candidate release gate — 2026-12-30

Exact source `730fced17e1442dadd259af2fd183a5a1334d0d6` contains one HealthScreen chart selection line and four governance documentation deltas. [Android CI 52751009260](https://github.com/binesheb/noop/actions/runs/52751009260) debug build and full JVM test task passed; [source hygiene 52751009271](https://github.com/binesheb/noop/actions/runs/52751009271), [i18n 52751009285](https://github.com/binesheb/noop/actions/runs/52751009285), [Tools Python 52751009330](https://github.com/binesheb/noop/actions/runs/52751009330) passed. [CodeQL 52751009302](https://github.com/binesheb/noop/actions/runs/52751009302) Java/Kotlin, Python and Actions passed; Swift cancelled before runner allocation (no Apple feature change). Approved guarded Android staging release v12.1.17 can proceed with matching notes. Physical chart/reconnect, data-preserving upgrade and previous acceptance gates remain open; verify actual signed APK and downloaded digest.

### NOOP-HR-TIME-001 delivery — 2026-12-30

[v12.1.17 Android staging release](https://github.com/binesheb/noop/releases/tag/v12.1.17) published 13:16:17 UTC (18:46:17 IST), non-draft/non-prerelease. [Guarded release 52755649732](https://github.com/binesheb/noop/actions/runs/52755649732) passed bump, unit tests, staging APK build, signature/package identity, attachment and downloaded SHA-256 check; tag and release target both `c9d688d7bf1858ddfc95e2b7ec885d9b0b845239`. APK `NOOP-android-v12.1.17.apk`, 22,737,650 bytes, SHA-256 `f478a6d74b12439fb455ba4441b25e4cd410b208c96af009d52edb892ca884f4` (GitHub digest matches publish-run download verification). Package `com.noop.whoop.staging`, versionName `12.1.17-staging`, versionCode 575 (previous 574), signer SHA-256 continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag is false; guarded workflow preserves tag/asset without overwriting. Apple asset workflow independent; no Apple feature/installation claim. Physical live chart startup/reconnection, TalkBack, motion preferences, in-place upgrade/data retention remain open; no other feature delivered.

### NOOP-HALO-001 — Device heartbeat halo: live-packet foundation (2026-12-30; owner approved; candidate v12.1.18)

R005/R008/R009 / UX-004. Implement the Android WHOOP-only receipt observation prerequisite for the requested quiet device-icon halo. The validated live notification paths carry a link token and monotonic receipt time; repeated same-BPM packets refresh the observation without rewriting LiveState, and replayed history, invalid HR, keep-alive initialization, retired-link tokens and mismatched device identity do not refresh it. Disconnect/reset and switching away clear it. The existing watchdog, capture cadence, historical storage and BLE activation logic are unchanged; observation is in memory only. This is not a measured beat timestamp or ECG. The faint HR-paced device icon animation, stale timeout, reduced-motion static cue, external sources and Apple UI remain separate approvals. Acceptance: synthetic observation tests (null startup, unchanged BPM refresh, invalid/replayed evidence, source identity and reconnect/reset, out-of-order delivery), Android build/JVM, source hygiene/i18n/Tools Python and applicable CodeQL; physical link/switch and in-place upgrade remain unverified. Android clock reference: https://developer.android.com/reference/android/os/SystemClock.

### NOOP-HALO-001 candidate release gate — 2026-12-30

Exact source `80ad0db7038fc0f9011c786fad650c731f05fe8a` contains the WHOOP link-scoped observation, notification integration, five synthetic tracker tests and governance updates. [Android CI 52761048998](https://github.com/binesheb/noop/actions/runs/52761048998) full debug APK and JVM test task succeeded; [source hygiene 52761048909](https://github.com/binesheb/noop/actions/runs/52761048909), [i18n 52761048842](https://github.com/binesheb/noop/actions/runs/52761048842), [Tools Python 52761048950](https://github.com/binesheb/noop/actions/runs/52761048950) and [CodeQL 52761049142](https://github.com/binesheb/noop/actions/runs/52761049142) (Java/Kotlin, Actions, Python and Swift) all passed. Guarded Android staging v12.1.18 may now build and validate signed package/version/signer/digest. Physical WHOOP switching, reconnect, live packet qualification and in-place upgrade remain pending; no visible halo or new data collection is claimed.

### NOOP-HALO-001 delivery — 2026-12-30

[v12.1.18 Android staging release](https://github.com/binesheb/noop/releases/tag/v12.1.18) published 14:20:29 UTC (19:50:29 IST), non-draft/non-prerelease. [Guarded release 52766216740](https://github.com/binesheb/noop/actions/runs/52766216740) passed bump, Android full JVM tests, signed staging APK, package/version/signer validation, upload and downloaded SHA-256 verification; tag and target both `4cde8cef099582619233ea2a96dd4c1f6657537c`. APK `NOOP-android-v12.1.18.apk`, 22,740,546 bytes, SHA-256 `6ebb6e25b5a8e44f7179e52abd73beb3d8e63500cf6310dbb196642100ad5173` (GitHub asset digest matches downloaded publish-run verification). Package `com.noop.whoop.staging`, versionName `12.1.18-staging`, versionCode 576 (previous 575), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite this tag/asset. Apple assets independently queued; no installation or Apple feature claim. Source verification includes all four CodeQL language jobs. Physical WHOOP receipt/source switch, disconnect/reconnect and data-preserving upgrade remain open. This release is the observation prerequisite, not a visible halo; NOOP-HALO-002 UI requires separate approval.

### NOOP-HALO-002 — Quiet active-device heartbeat halo (2026-12-30; owner approved; candidate v12.1.19)

R005/R008/R009 / UX-004 and NOOP-HALO-001. Android Today phone header and adaptive rail share the same subtle inner halo on the existing 36dp WHOOP battery/device control. A local lifecycle-aware collector uses only matching connected active WHOOP live-packet evidence from v12.1.18, expires at 5 seconds since the monotonic receipt, and clears on stop/disconnect/source change; same BPM refreshes expiry without restarting motion. The low-contrast rim uses HR-paced decorative opacity (not measured beat timing; fast cadence capped at 2.5 cycles/s) and poses still with Quiet Motion, Battery Saver or Reduce Motion via rememberPoseStill. Existing battery percentage, glyph, label, tap and layout are retained, with existing localized Live HR state description when fresh; no per-beat announcements, new stream activation, storage, sounds or history-sync changes. Existing external devices and Apple UI unchanged. Focused synthetic freshness/identity/cadence tests plus full applicable CI and signed staging release gate. Physical ring rendering, active-source/reconnect, motion modes, TalkBack and preserving upgrade remain separate device checks. Motion guidance: https://developer.apple.com/design/human-interface-guidelines/motion.

### NOOP-HALO-002 candidate release gate — 2026-12-30

Exact source `21fc982f65bc3a2b4b86f6eb2110444c17d1e7eb` contains local lifecycle-aware ring collection, shared phone/rail rendering, five synthetic halo eligibility/cadence tests and governance documentation. [Android CI 52769722972](https://github.com/binesheb/noop/actions/runs/52769722972) full debug APK and full JVM tests passed; [source hygiene 52769722924](https://github.com/binesheb/noop/actions/runs/52769722924), [i18n 52769722825](https://github.com/binesheb/noop/actions/runs/52769722825), [Tools Python 52769722946](https://github.com/binesheb/noop/actions/runs/52769722946) passed. [CodeQL 52769722970](https://github.com/binesheb/noop/actions/runs/52769722970) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple behavior change). The subsequent `7b8a203b15af5c816e7f09df6dd334a001987b0e` changes only AltStore source metadata for v12.1.18; exact tested Android source is unchanged. Guarded Android staging v12.1.19 may build and verify. Physical device UI/connection, motion modes, TalkBack and upgrade remain unverified.

### NOOP-HALO-002 delivery — 2026-12-30

[v12.1.19 Android staging release](https://github.com/binesheb/noop/releases/tag/v12.1.19) published 15:02:46 UTC (20:32:46 IST), non-draft/non-prerelease. [Guarded release 52774532330](https://github.com/binesheb/noop/actions/runs/52774532330) passed bump, Android JVM tests, staging signed APK, package/version/signature, attachment and actual downloaded SHA-256 verification; tag and release target both `e228baa66f1cc1956d9bf30bfc0faef4ce1b9ab3`. APK `NOOP-android-v12.1.19.apk`, 22,748,706 bytes, SHA-256 `99497c3b8c4a3637376ec260240c6a555b3766d532e23e3d1caa246a9ea7ac76` (matches GitHub asset metadata and publish download check). Package `com.noop.whoop.staging`, versionName `12.1.19-staging`, versionCode 577 (previous 576), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; no Apple behavior change/installability claim. Applicable source CodeQL passed; Swift cancelled before allocation. Visible WHOOP halo delivered in Android release; real device appearance, 5-second timeout/reconnect, motion modes, TalkBack, tablet and data-preserving upgrade remain unverified on hardware, so no physical acceptance claimed.

### NOOP-MOTION-002 — Quiet Live connection status (2026-12-30; owner approved; candidate v12.1.20)

R005/R008. Android Live ConsoleHeader's existing connection pill pulses only for the visible Searching state rather than continuously while bonded. The exact one-line predicate requires scanning and no connected, bonded or encrypted-bond state. This keeps labels, color, controls, history sync badge/counts, global progress and the separate genuine live-HR device halo unchanged; ConnectionDot already respects Quiet Motion, Reduce Motion and Battery Saver. A synthetic exhaustive 64-combination check of the connection/stream/backfill/scanning flags matched the selected Searching branch in every case. No BLE, storage, Apple or layout changes. Full applicable CI and guarded signed release required; physical appearance and upgrade remain separate acceptance checks. Motion guidance: https://developer.apple.com/design/human-interface-guidelines/motion.

### NOOP-MOTION-002 candidate release gate — 2026-12-30

Exact source `79a7bb45f8149ada2ac2cf549579feb414beea6c` contains one LiveScreen connection-pill predicate line and four governance documentation deltas. All 64 synthetic flag combinations matched the displayed Searching branch. [Android CI 52783382099](https://github.com/binesheb/noop/actions/runs/52783382099) full debug APK and JVM tests passed; [source hygiene 52783382005](https://github.com/binesheb/noop/actions/runs/52783382005), [i18n 52783382014](https://github.com/binesheb/noop/actions/runs/52783382014), [Tools Python 52783382224](https://github.com/binesheb/noop/actions/runs/52783382224) passed. [CodeQL 52783382036](https://github.com/binesheb/noop/actions/runs/52783382036) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple behavior change). Guarded Android staging v12.1.20 may now build and verify signed package/version/signer and downloaded digest. Physical appearance and in-place upgrade remain pending.

### NOOP-MOTION-002 delivery — 2026-12-30

[v12.1.20 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.20) published 16:27:58 UTC (21:57:58 IST), non-draft/non-prerelease. [Guarded release 52788352191](https://github.com/binesheb/noop/actions/runs/52788352191) attempt 1 failed 37 of 6,885 JVM tests with repeated HttpURLConnection I/O exceptions; publication was skipped. Retried failed jobs only against the identical bumped source, with no test/signing bypass. Attempt 2 passed full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 check; all four jobs succeeded. Tag and release target both `3a084f3e128be78c0770009520975c3e7619b23d`. APK `NOOP-android-v12.1.20.apk`, 22,749,726 bytes, SHA-256 `09ffeeb6858c38d11ed778e4269db425ce42e503df8b35edf2ce515d5cbbb4a6` (matches GitHub asset metadata and publish download verification). Package `com.noop.whoop.staging`, versionName `12.1.20-staging`, versionCode 578 (previous 577), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; no Apple behavior/installability claim. Applicable source scans passed; Swift cancelled before allocation. Device UI and data-preserving upgrade remain unverified on hardware.

### NOOP-HR-FRESH-002 — 2026-12-30

Owner approved the one-block Live heart-rate vessel motion gate (R005/R008/UX-008) against `ecd0e14a23f3d91f55e4675155af343027bd773d` at 16:45 UTC. The visible HeartReadout now reuses the lifecycle-aware WHOOP freshness helper (matching active connected strap, genuine packet receipt less than five seconds old). Only decorative vessel motion is gated; cached numeric BPM, fill, zone, tint, haptics, status labels, calculations and storage remain unchanged. Non-WHOOP animation behavior is unchanged; existing pose-still settings remain in force. Synthetic eight-case eligibility truth table passed; existing live observation and freshness policy tests plus complete Android and applicable source CI must pass before a guarded signed patch release. Physical device and in-place upgrade checks remain open.

### NOOP-HR-FRESH-002 source verification — 2026-12-30

Exact candidate `15af41814c80b711ea77dc8b655124b0d2620921`: [Android CI 52795065908](https://github.com/binesheb/noop/actions/runs/52795065908) debug APK and JVM tests, [localization 52795065912](https://github.com/binesheb/noop/actions/runs/52795065912), [source hygiene 52795065945](https://github.com/binesheb/noop/actions/runs/52795065945), [Tools Python 52795065909](https://github.com/binesheb/noop/actions/runs/52795065909) passed. [CodeQL 52795065801](https://github.com/binesheb/noop/actions/runs/52795065801) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple application behavior change). Guarded Android staging v12.1.21 may now build and verify signed package/version/signer and downloaded digest. Physical appearance and in-place upgrade remain pending.

### NOOP-HR-FRESH-002 delivery — 2026-12-30

[v12.1.21 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.21) published 17:24:59 UTC (22:54:59 IST), non-draft/non-prerelease. [Guarded release 52799572553](https://github.com/binesheb/noop/actions/runs/52799572553) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `e3be05acdaa2916c6e0e229cdecb6e25c8bfec23`; comparison to source candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.21.apk`, 22,751,510 bytes, SHA-256 `c478f9fe48a31ecf0c3991c694a5ed92a4cfaea118f93ef80d0ddc6254cefdd3` matches GitHub asset metadata and signed release download verification. Package `com.noop.whoop.staging`, versionName `12.1.21-staging`, versionCode 579 (previous 578), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; no Apple behavior/installability claim. Applicable source scans passed; Swift cancelled before runner allocation. Device UI and data-preserving upgrade remain unverified on hardware.

### NOOP-FR005B-ETA-001 — 2026-12-30

Implement the already owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) record-stage ETA requirement, not the entire restore backlog. Approval confirmed in the owner comment dated 2026-12-28; Binesh confirmed 2026-12-30 that no duplicate approval is needed for explicitly approved PRD scope. Base `64d557e50eed052a25a78f45376436a378cbdfe3`. Both backup entry paths share BackupMergeDialog; existing real record progress has a known denominator but no ETA. Show a localized approximate remaining record-processing time only after at least two seconds of actual progress, averaging measured monotonic stage throughput and rounding up to five-second buckets. Hide on unknown total, completion, stale progress (five seconds), cancellation, clock reversal, retry or stage reset; a duplicate callback cannot renew freshness. No estimate for reading/checking/snapshot/finalization, no change to import/storage/cancellation/transaction/safety or merge policy. Existing counters and progress presentation remain; this is not overall restore ETA or full FR-005B delivery. Five focused regression tests cover measured rate, warm-up, duplicate/stall, unknown/complete stage, retry/reset and bounds. Full Android/JVM, localization, hygiene, Tools Python, applicable CodeQL and signed release gates required. Physical large-backup and remaining FR-005B acceptance remain open.

### NOOP-FR005B-ETA-001 source verification — 2026-12-30

Exact source `159487a949f70bfd9036f4b7096d21af8a278eb6`: [Android CI 52803407390](https://github.com/binesheb/noop/actions/runs/52803407390) debug build and full JVM tests (including the five new BackupRecordProgress cases), [localization 52803407339](https://github.com/binesheb/noop/actions/runs/52803407339), [source hygiene 52803407418](https://github.com/binesheb/noop/actions/runs/52803407418), [Tools Python 52803407376](https://github.com/binesheb/noop/actions/runs/52803407376) passed. [CodeQL 52803407398](https://github.com/binesheb/noop/actions/runs/52803407398) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple behavior change). Proceed with guarded staging v12.1.22 only for the record-stage ETA; no full restore acceptance claim. Signed asset, downloaded digest and physical large-backup verification remain distinct gates.

### NOOP-FR005B-ETA-001 delivery — 2026-12-30

[v12.1.22 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.22) published 18:08:48 UTC (23:38:48 IST), non-draft/non-prerelease. [Guarded release 52807102365](https://github.com/binesheb/noop/actions/runs/52807102365) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `f6915220fc510e1e794c47fbbac42878937cd5ce`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.22.apk`, 22,755,862 bytes, SHA-256 `110dca8d5063fbb2c4f7aa9d4086cb9a2787355c44d9221bab0a200ae105c575` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.22-staging`, versionCode 580 (previous 579), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; no Apple behavior/installability claim. Applicable source scans passed; Swift cancelled before runner allocation. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.

### NOOP-FR005B-FINAL-002 — 2026-12-31

Implement the existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) acceptance requirement to avoid displaying 100% before actual verification. Owner approved 2026-12-28 and directed reuse of approved PRD scope on 2026-12-30. Base `29d21acb85206a399c2bd9a0aa5b6c88ee5cb6c1`. In the shared BackupMergeDialog, a genuine incomplete record stage retains its measured count and fraction strictly below 100%. When the record count reaches its real total (including an empty record stage), show the exact count with a localized finishing label and indeterminate indicator until the actual preview/merge result returns. Unknown/invalid totals remain indeterminate. ETA still disappears at completion, and no backend stage, storage, transaction, integrity, cancellation, snapshot or result behavior changes. One focused regression test covers initial/partial/final/empty/unknown/invalid/large counts; verify full Android/JVM, i18n/hygiene/Tools Python, applicable CodeQL and guarded signed release. Physical large-backup and remaining FR-005B acceptance remain open.

### NOOP-FR005B-FINAL-002 source verification — 2026-12-31

Exact source `79589bbdec819a503897779066c0633f758469b5`: [Android CI 52814968816](https://github.com/binesheb/noop/actions/runs/52814968816) debug build and full JVM tests, [localization 52814968886](https://github.com/binesheb/noop/actions/runs/52814968886), [source hygiene 52814968810](https://github.com/binesheb/noop/actions/runs/52814968810), [Tools Python 52814968807](https://github.com/binesheb/noop/actions/runs/52814968807) passed. [CodeQL 52814968731](https://github.com/binesheb/noop/actions/runs/52814968731) all four analysis jobs passed, including Swift, Java/Kotlin, Actions and Python. Prior v12.1.22 Apple workflow finished (macOS asset published; iOS cancelled before runner allocation; no installability claim). Guarded Android staging v12.1.23 may now build for finalization presentation only. Physical large-backup and full FR-005B acceptance remain open.

### NOOP-FR005B-FINAL-002 delivery — 2026-12-31

[v12.1.23 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.23) published 2026-12-30 19:17:04 UTC (2026-12-31 00:47:04 IST), non-draft/non-prerelease. [Guarded release 52820054035](https://github.com/binesheb/noop/actions/runs/52820054035) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `fd7cdeab30f0f6805493bd5294311b5dbab39be1`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.23.apk`, 22,757,706 bytes, SHA-256 `059d2f3f694a423ea6347dd28519acfecbc971aa0e82205c1bf3a0454dc375c9` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.23-staging`, versionCode 581 (previous 580), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; all four candidate CodeQL scans passed, no Apple behavior/installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.

### NOOP-FR005B-ELAPSED-003 — 2026-12-31

Implement the existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) shared restore elapsed-time requirement, owner approval dated 2026-12-28 and reuse of approved PRD scope directed 2026-12-30. Base `8bf8bd7c015e8dc96ab30bfdc4b71f026adaa83b` (prior Apple release completed with AltStore-only metadata advance, preserved). Display localized elapsed duration from monotonic start of each actual preview/merge/oversize-retry attempt, ticking once per second while in progress including reading, validation, snapshot, record processing, finalization and cancellation. Reset when attempt changes; do not count waiting for preview approval or retry; hide on result. Use the same clock tick for record-stage ETA. No changed backend, actual counts, progress fraction, measurements, data, merge policy, integrity, cancellation, snapshots or result handling. One focused regression test covers missing/invalid clock and duration/reset; Android/JVM, localization, hygiene, Tools Python and applicable CodeQL plus guarded signed release required. Full FR-005B and physical large-backup acceptance remain open.

### NOOP-FR005B-ELAPSED-003 source verification — 2026-12-31

Exact source `0bc6d7a0e68dce261136e13322100f41511a19a8`: [Android CI 52825256121](https://github.com/binesheb/noop/actions/runs/52825256121) debug build and full JVM tests, [localization 52825256293](https://github.com/binesheb/noop/actions/runs/52825256293), [source hygiene 52825256325](https://github.com/binesheb/noop/actions/runs/52825256325), [Tools Python 52825256551](https://github.com/binesheb/noop/actions/runs/52825256551) passed. [CodeQL 52825256199](https://github.com/binesheb/noop/actions/runs/52825256199) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple application behavior change). Prior v12.1.23 Apple workflow finished with an explicitly unsigned iOS IPA and AltStore metadata update; macOS cancelled before allocation. No installability claim. Proceed with guarded Android staging v12.1.24 for elapsed-time display only. Physical large-backup and full FR-005B acceptance remain open.

### NOOP-FR005B-ELAPSED-003 delivery — 2026-12-31

[v12.1.24 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.24) published 2026-12-30 20:18:39 UTC (2026-12-31 01:48:39 IST), non-draft/non-prerelease. [Guarded release 52829635613](https://github.com/binesheb/noop/actions/runs/52829635613) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `5845316189e7ccaadb2220d33f83a87909bf6707`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.24.apk`, 22,760,262 bytes, SHA-256 `b69d4664c6079ba3cccdfbd0a00c3360f1b442d9bf597a3d629507ee26b69db3` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.24-staging`, versionCode 582 (previous 581), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; applicable candidate scans passed, Swift cancelled before allocation; no Apple behavior/installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.

### NOOP-FR005B-SNAPSHOT-004 — 2026-12-31

Implement owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) actual stage-specific progress requirement, approved 2026-12-28 and no repeat approval for approved PRD scope directed 2026-12-30. Base `5a212a1837326bd1cbd1a0edca571fcf674cf875`. The safety-copy message previously began before WAL checkpoint, record count and writer lock acquisition; move the existing progress event to immediately before the existing snapshot callback, after those prerequisites and only on approved apply. Preview reports no safety-copy state, and a failed snapshot cannot emit record progress. The stage signal moves; actual checkpoint, snapshot, backup data, rollback, transaction, integrity, cancellation, row counts, labels, ETA, elapsed time and result handling do not change. One isolated Robolectric test exercises preview, injected snapshot failure without row progress or inserts, and approved apply event order. Full Android/JVM, localization, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup and remaining FR-005B acceptance remain open.

### NOOP-FR005B-SNAPSHOT-004 source verification — 2026-12-31

Exact source `6d8ea330e0e79500db5744c7a799ae1e6da327df`: [Android CI 52835096568](https://github.com/binesheb/noop/actions/runs/52835096568) debug build and full JVM tests (including new isolated Robolectric stage-order regression), [localization 52835096477](https://github.com/binesheb/noop/actions/runs/52835096477), [source hygiene 52835096709](https://github.com/binesheb/noop/actions/runs/52835096709), [Tools Python 52835096637](https://github.com/binesheb/noop/actions/runs/52835096637) passed. [CodeQL 52835096723](https://github.com/binesheb/noop/actions/runs/52835096723) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple application behavior change). Prior Apple release workflow finished with both native build legs cancelled before allocation. Guarded staging Android v12.1.25 may now build for the safety-copy stage signal only. Physical large-backup and full FR-005B acceptance remain open.

### NOOP-FR005B-SNAPSHOT-004 delivery — 2026-12-31

[v12.1.25 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.25) published 2026-12-30 21:15:38 UTC (2026-12-31 02:45:38 IST), non-draft/non-prerelease. [Guarded release 52839121719](https://github.com/binesheb/noop/actions/runs/52839121719) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `01a7595467be9ad121605f375fa5e75397d445bf`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.25.apk`, 22,760,942 bytes, SHA-256 `c185dc875b4b45a2b9a25de0e3a768fcfd4d173965e70743ddda46a99c820da9` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.25-staging`, versionCode 583 (previous 582), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; applicable candidate scans passed, Swift cancelled before allocation; no Apple behavior/installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.

### NOOP-FR005B-RECORD-LABEL-005 — 2026-12-31

Implement the existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) clear restore stage and actual counters requirement, approved 2026-12-28 and no repeat approval for approved PRD scope directed 2026-12-30. Base `aea1f78f928b65dc49728eca04bb61c1cf998771` (prior Apple release finished with AltStore-only metadata advance, preserved). Shared BackupMergeDialog previously used identical record-count and finishing labels for preview and approved merge. Use the existing approval flag to distinguish localized Preview checked-record counts from Merge processed-record counts, and retain the correct label in the finishing state. No changes to actual counters, elapsed duration, ETA, progress fraction, stage timing, preview consent, data, checkpoint, snapshot, integrity, transaction, cancellation or result handling. One focused four-case resource-selection regression plus localization, full Android/JVM, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup and remaining FR-005B acceptance remain open.

### NOOP-FR005B-RECORD-LABEL-005 source verification — 2026-12-31

Exact source `8ab8abb6998100746d61a32ffbc174a57afa4506`: [Android CI 52845663537](https://github.com/binesheb/noop/actions/runs/52845663537) debug build and full JVM tests, [localization 52845663569](https://github.com/binesheb/noop/actions/runs/52845663569), [source hygiene 52845663483](https://github.com/binesheb/noop/actions/runs/52845663483), [Tools Python 52845663470](https://github.com/binesheb/noop/actions/runs/52845663470) passed. [CodeQL 52845663506](https://github.com/binesheb/noop/actions/runs/52845663506) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple application behavior change). Prior v12.1.25 Apple workflow completed with explicitly unsigned iOS IPA and AltStore-only metadata update; macOS cancelled before allocation; no installability claim. Proceed with guarded Android staging v12.1.26 for preview/merge label scope only. Physical large-backup and full FR-005B acceptance remain open.

### NOOP-FR005B-RECORD-LABEL-005 delivery — 2026-12-31

[v12.1.26 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.26) published 2026-12-30 22:12:23 UTC (2026-12-31 03:42:23 IST), non-draft/non-prerelease. [Guarded release 52849082700](https://github.com/binesheb/noop/actions/runs/52849082700) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `a63113cdff0f91f91b8141280ac09cf8ccdd525a`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.26.apk`, 22,764,626 bytes, SHA-256 `89f8cb88e6c5510c24e373844c35aa4a1ca6dbe143744379a125da3943eb13dc` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.26-staging`, versionCode 584 (previous 583), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; applicable candidate scans passed, Swift cancelled before allocation; no Apple behavior/installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.

### NOOP-FR005B-SNAPSHOT-BYTES-006 — 2026-12-31

Implement the existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) actual stage byte counts and coalesced progress requirement, approved 2026-12-28 and no repeat approval for approved PRD scope directed 2026-12-30. Base `a1643cbae56cd34eafce29b0428f3d277c4a3881`. While the existing safety-snapshot copy runs, report actual bytes written at 256 KiB intervals and the exact final copied length. Show a localized copied-byte count using the existing safety-copy stage; it stays indeterminate during copying and integrity checks and does not imply verification or overall progress. Existing path, copy, fsync, cancellation, caps, rollback, database integrity, transaction, merge policy, preview/approval and result handling remain unchanged. Extend the existing isolated file-import regression with monotonic byte count and equality to actual verified snapshot file length. Full Android/JVM, i18n, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup and remaining FR-005B acceptance remain open.

### NOOP-FR005B-SNAPSHOT-BYTES-006 source verification — 2026-12-31

Exact source `a03f01130d5cc85b9fbadc76b4c8ed17e322a02e`: [Android CI 52853259062](https://github.com/binesheb/noop/actions/runs/52853259062) debug APK and full JVM tests including isolated file-import byte-count regression, [localization 52853259001](https://github.com/binesheb/noop/actions/runs/52853259001), [source hygiene 52853259036](https://github.com/binesheb/noop/actions/runs/52853259036), [Tools Python 52853259014](https://github.com/binesheb/noop/actions/runs/52853259014) passed. [CodeQL 52853259192](https://github.com/binesheb/noop/actions/runs/52853259192) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation (no Apple application behavior change). Prior v12.1.26 Apple workflow completed with both native build legs cancelled before allocation. Guarded staging Android v12.1.27 may now build for snapshot copied-byte count only. Physical large-backup and full FR-005B acceptance remain open.

### NOOP-FR005B-SNAPSHOT-BYTES-006 delivery — 2026-12-31

[v12.1.27 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.27) published 2026-12-30 23:01:00 UTC (2026-12-31 04:31:00 IST), non-draft/non-prerelease. [Guarded release 52856317283](https://github.com/binesheb/noop/actions/runs/52856317283) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `129f247ea701cc8d227500e0c7ebd8603ac1566d`; comparison to candidate shows release notes, changelogs, version and localized release metadata only. APK `NOOP-android-v12.1.27.apk`, 22,767,366 bytes, SHA-256 `6dbc1e146be770ac7b52261557c81a9ca99be93dab79d7a0165dd61f4ea35a2e` matches GitHub asset metadata and publish download verification. Package `com.noop.whoop.staging`, versionName `12.1.27-staging`, versionCode 585 (previous 584), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; applicable candidate scans passed, Swift cancelled before allocation; no Apple behavior/installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.


### NOOP-FR005B-STAGED-BYTES-007 — approved staged database byte progress (2026-12-31)

Existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65), confirmed by owner on 2026-12-28 and no repeat approval for approved PRD scope directed 2026-12-30. Base `f262c43987275583b0b354347e07822c92947d94`. Compressed input bytes can appear stalled while a much larger SQLite database is being extracted. Switch to actual database bytes successfully written once its staging starts, including zero, coalesced at 256 KiB and exact final count; never mix settings/header/container bytes into that count. The shared dialog displays a localized indeterminate database byte count, not a guessed total, percent, ETA or verification. Preserve existing copy bounds, source cancellation checks, storage, integrity, consent and merge behavior. Synthetic compressed ZIP/raw fixtures verify monotonic actual file length and rejection within the existing cap; full Android/JVM, localization, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup and remaining FR-005B acceptance remain open.

Exact source `45695366196974e939e6fbed9ae467cf23bd58ed`: [Android CI 52863116230](https://github.com/binesheb/noop/actions/runs/52863116230) debug build and full JVM tests including ZIP/raw/cap regressions passed. Both Python versions derived identical function/unpaired-function identity digests after the optional callback signature changes; the follow-up `6a1723e57cd39a79171dd1ff7d68cdfc7f5804f6` refreshes only those two deterministic hashes, no changed counts, paired identities, waivers, gates or source. [Tools Python 52863966290](https://github.com/binesheb/noop/actions/runs/52863966290), [Parity Governance 52863966304](https://github.com/binesheb/noop/actions/runs/52863966304), [localization 52863966320](https://github.com/binesheb/noop/actions/runs/52863966320), [source hygiene 52863966317](https://github.com/binesheb/noop/actions/runs/52863966317) passed. [CodeQL 52863966287](https://github.com/binesheb/noop/actions/runs/52863966287) Actions, Java/Kotlin and Python passed; Swift cancelled before runner allocation; no Apple behavior changes. Previous Apple release workflow completed with both native legs cancelled before allocation. Proceed with guarded Android staging v12.1.28 for database staging progress only; physical large-backup and full FR-005B acceptance remain open.

[v12.1.28 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.28) published 2026-12-31 00:24:16 UTC (05:54:16 IST), non-draft/non-prerelease. [Guarded release 52868379910](https://github.com/binesheb/noop/actions/runs/52868379910) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `5fe550d7661c0092bedbe5e887733d386cd2e407`; comparison to qualified source contains only release docs, changelogs, version and localized metadata. APK NOOP-android-v12.1.28.apk, 22,769,478 bytes, SHA-256 `f26d20dfdd7915b41adf8861f03688373f9849edc3315ecfc3eeaffa9794b040` matches GitHub asset metadata and actual published download. Package `com.noop.whoop.staging`, versionName `12.1.28-staging`, versionCode 586 (previous 585), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Apple assets independently queued; applicable source scans passed, Swift cancelled before allocation; no Apple installability claim. Physical large-backup, full FR-005B scope, and data-preserving upgrade remain open; retain issue #65.


### NOOP-FR005B-STAGE-CANCEL-008 — cancellation at output-copy checkpoints (2026-12-31)

Existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) safe staging cancellation requirement, confirmed by owner 2026-12-28 and approval reuse directed 2026-12-30. Base `d76cc280a28854affbf5e3d69499326124a4d65c`. A highly compressed ZIP can emit many database output chunks between compressed source reads. Invoke the existing cancellation predicate immediately after each actual staged-byte callback; no extra threads, source reads, writes or later transaction/rollback/cancellation policy changes. Existing cleanup runs on cancellation. Regression uses a highly compressible synthetic ZIP, requests cancellation at the first positive byte checkpoint, verifies exact staged size at cancellation, no validation/merge event, temporary-file cleanup, source retained and seeded live observation unchanged. This improves bounded staging responsiveness, not interruption of a blocked provider read. Full Android/JVM, i18n, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup, full FR-005B and device acceptance remain open.
