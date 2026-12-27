# NOOP — living feature roadmap

**Authority:** independent binesheb/noop product backlog; not upstream policy. Engineering/security audit remains in [IMPLEMENTATION-ROADMAP.md](IMPLEMENTATION-ROADMAP.md); normative requirements in [PRD.md](PRD.md). Preserve upstream attribution and license.
**Reviewed:** 2026-12-28; baseline main `5781f7156fb982c74d27f6c18054f16413c5e6d5`; latest public release v12.1.8. Owner confirmed Android v12.1.8 installed and working. No new feature implementation is claimed by this document.

## 1. Execution register

| Change | Requirement | Priority | Authorization | Delivery state | Dependency |
|---|---|---|---|---|---|
| 01 | FR-001 Today ordering | P1 | Approved | Released v12.1.7; owner device confirmed | None |
| 02 | FR-002 Sleep ordering | P1 | Approved | Released v12.1.8; owner device confirmed | 01 |
| 03 | FR-003 / NOOP-UPD-001 Android updater | P1 | Approved | Source investigation underway; implementation not verified | 02 |
| 04 | FR-004 / NOOP-WA-001 extension | P1 | Approved | Existing approval engine implemented previously; new discovery modal and sequential review pending | 03 |
| 05 | FR-005 Large backup import | P0 | Reported; implementation approval pending | Failure reported at ~400 MB; root cause unverified | Triage now; proposed fix separately |
| 06 | FR-006 Early values/calibration | P1 | Requested; detailed implementation approval pending | Metric inventory pending | Analytics validation |
| 07 | FR-007 Usability | P1 | Requested; standalone remediation approval pending | Cross-cutting acceptance gate now; full audit pending | All features |

P0 = data integrity/release blocker; P1 = important product improvement; P2 = optional enhancement. Approved sequence 03 then 04; recommend prioritizing 05 ahead of 04 only with owner agreement. Do not infer permission to change unrelated functionality. Version targets are assigned at release planning, not reserved here; use repository version policy.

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

### Tests and closure
- [ ] Unit tests: semantic version ordering, stable selection, no APK, malformed metadata, timeout, reminder/day rollover, opt-out, concurrent triggers, wrong hash/package/signature/version, interrupted download.
- [ ] UI/lifecycle tests: offline startup, rotation/fold, cancel/retry, permission denied, installer return, modal arbitration, accessibility.
- [ ] Android CI, Linux acceptance, localization, hygiene, applicable CodeQL; signed staging release and public download checksum/tag verification.
- [ ] Physical upgrade from v12.1.8 and subsequent real in-app discovery/install of a newer signed build; distinguish first manual installation of updater from later self-update validation. Confirm retained records/settings.

## 4. FR-004 — workout discovery and individual review

Reuse existing NOOP-WA-001 detector, persistent queue and decision journal. Existing implementation evidence is in engineering roadmap; new presentation is not yet delivered. No changes to detection thresholds, BLE, scoring or schema merely for UI.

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

- Before each implementation: fetch latest main, inspect related code/PRs, reconcile this register with PRD, engineering roadmap, privacy inventory and release notes; record exact SHA and conflicts.
- One scoped change at a time; direct main unless owner authorizes branch/PR or existing guarded release policy requires isolation. Never bypass checks or rewrite published APKs.
- Status lifecycle: REPORTED → PROPOSED → APPROVED → IN PROGRESS → IMPLEMENTED → CI VERIFIED → RELEASED → DEVICE VERIFIED; BLOCKED/HOLD/REJECTED are explicit. A checkmark requires evidence, not intent.
- Each task records requirement ID, priority, approval, dependencies, affected paths, commit/PR, test commands and results, release tag/asset digest, device evidence, limitations and next action. Unknowns remain unknown.
- Android release gates: exact candidate Linux checks, release unit tests, signed APK, package/version/certificate, actual downloaded SHA-256, immutable tag/asset, previous release unchanged. Obsolete Apple runner work may be cancelled when blocking newer Android releases; never cancel active required Android checks.
- Maintain this document in the same change or immediately following verified milestone; update PRD for normative changes, engineering roadmap for audit findings, and versioned release notes for delivered scope. No automatic release for documentation-only changes.
- No autonomous maintenance schedule is established by this document. Update on each feature request, approval, implementation checkpoint, test result, release and owner confirmation.

## 9. Checkpoint log

2026-12-28: baseline v12.1.8 owner-confirmed; 03/04 approved; 05 reported; 06/07 requested. Main inspected at SHA above. Open PRs #63 (Oura), #60 (diagnostic), #57 (historical notes) observed; not merged or included by this roadmap. No feature code or release changed by this checkpoint.
