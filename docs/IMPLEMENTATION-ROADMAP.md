# Implementation Roadmap

> **Authority:** This is the canonical implementation and governance roadmap for the independent `binesheb/noop` distribution. It does not represent upstream `ryanbr/noop` plans or decisions. Preserve upstream ownership, attribution, notices, and license.
>
> **Assessment state:** Documentation baseline established from the repository README and `docs/INDEPENDENT_MAINTENANCE.md`. A complete source/CI/dependency audit has not yet been performed in this run. Uninspected controls remain **NOT ASSESSED**; no certification or compliance claim is made.

**Product feature register:** [FEATURE-ROADMAP.md](FEATURE-ROADMAP.md) tracks approved and proposed product changes, detailed acceptance criteria, release evidence and device confirmation. This engineering roadmap retains audit and governance authority.

## 1. Scope and lifecycle

NOOP is a local-first, multi-platform companion for supported wearable devices. The documented architecture includes Swift packages and macOS/iOS clients, a Kotlin Android client, Bluetooth protocol handling, local SQLite persistence, importers, analytics, and optional integrations. The product's stated privacy boundary is on-device processing by default, with optional network features documented separately.

Lifecycle: requirements and protocol research → design/ADR → implementation → automated verification → platform/hardware validation → signed/reproducible release where feasible → supported maintenance and security response. This roadmap governs the independent distribution only.

## 2. Requirements and traceability

The README is the current product overview and feature inventory; `docs/SCOPE.md`, `docs/PRIVACY_SECURITY.md`, `docs/PROTOCOL.md`, platform build guides, and release notes are supporting normative sources where applicable. Fork-specific requirements are recorded in [PRD.md](PRD.md), including NOOP-WA-001.

| Requirement area | Source of truth | Implementation / verification trace |
|---|---|---|
| Supported devices and protocol behavior | `docs/PROTOCOL.md`, protocol package docs | Protocol decoders, fixtures, compatibility tests |
| Local persistence and analytics | README architecture; package docs | `WhoopStore`, `StrandAnalytics`, migration and calculation tests |
| Imports and exports | README; importer docs | `StrandImport`, fixture-based parser tests |
| Privacy and network behavior | `docs/PRIVACY_SECURITY.md` | Per-feature data-flow review and opt-in/default tests |
| Platform behavior | `docs/BUILD.md`, `docs/IOS.md`, platform docs | Platform CI plus physical-device smoke tests |
| Distribution and updates | `docs/INDEPENDENT_MAINTENANCE.md`, release notes | Release workflow and artifact/install verification |

Maintain a stable requirement ID for each new normative requirement and link its implementation, tests, and release evidence. Record contradictions rather than silently choosing between documents.

## 3. Architecture and decisions

Documented architecture boundaries:
- Protocol packages decode BLE frames and device-specific data.
- Store layer owns local SQLite persistence and schema migrations.
- Analytics layer performs local calculations and should remain deterministic and testable.
- Import layer parses user-provided exports.
- Platform applications own UI, Bluetooth lifecycle, permissions, and platform integrations.

Maintain ADRs for changes to trust boundaries, cryptography/key storage, protocol compatibility, database schema, network egress, update/release mechanisms, and cross-platform parity. Each ADR records context, decision, alternatives, consequences, security/privacy impact, and migration/rollback.

## 4. Prioritized phased milestones

Owners are **UNASSIGNED** unless explicitly recorded in repository governance. Dates are intentionally not invented.

| ID | Priority / phase | Deliverable and dependency | Owner | Status | Acceptance criteria |
|---|---|---|---|---|---|
| R-001 | P0 Governance baseline | Confirm PRD/spec index and link all canonical documents; depends on doc inventory | Unassigned | IN PROGRESS | One authoritative roadmap; every normative doc linked; requirements trace to tests |
| R-002 | P0 Security baseline | Complete source-level threat model and security review; depends on source/CI inventory | Unassigned | NOT ASSESSED | Findings have IDs, evidence, CWE, severity, remediation, tests, residual risk |
| R-003 | P0 Privacy boundary | Reconcile README claims with `PRIVACY_SECURITY.md`, platform code, telemetry/update/network paths | Unassigned | NOT ASSESSED | Every network path has purpose, destination, payload, trigger, consent/default, retention |
| R-004 | P1 Protocol reliability | Maintain device/firmware compatibility matrix and protocol fixtures | Unassigned | NOT ASSESSED | Supported claims backed by reproducible fixture and hardware evidence |
| R-005 | P1 Data integrity | Verify SQLite migrations, import idempotency, backup/export and recovery behavior | Unassigned | NOT ASSESSED | Migration tests, corruption/error handling, restore test and data-integrity checks |
| R-006 | P1 Platform parity | Track macOS, iOS, Android capability and limitation matrix | Unassigned | NOT ASSESSED | Every advertised feature has platform-specific tests or an explicit limitation |
| R-007 | P1 Build and supply chain | Harden CI, dependency review, SBOM, provenance and artifact integrity | Unassigned | NOT ASSESSED | Least-privilege workflows; scans and SBOM attached to release; provenance/signing documented |
| R-008 | P2 Release assurance | Reproducible release process, checksums, install/upgrade/rollback and hardware smoke tests | Unassigned | NOT ASSESSED | Release checklist evidence for each platform; failed/partial workflow cannot be announced |
| NOOP-WA-001 | P1 Android workflow | Workout approval overlay, pending queue, decision history, permission and notification fallback | Unassigned | IMPLEMENTED — ANDROID CI PASSED; DEVICE VALIDATION PENDING | PRD.md acceptance; WorkoutApprovalPolicyTest, WorkoutApprovalRepositoryTest, Android CI and physical phone smoke test |
| R-009 | P2 Operations and support | Incident, vulnerability intake, support, deprecation and recovery runbooks | Unassigned | NOT ASSESSED | Named response path, supported-version policy, restore/rollback procedure and user notice |

## 5. Security and privacy governance

Baseline:
- NIST SP 800-218 SSDF 1.1 (final); track SP 800-218 Rev. 1 / SSDF 1.2 as a draft until finalized.
- OWASP ASVS 5.0.0 applies only to web/API surfaces if present; select Level 1 as a provisional baseline for low-risk public web/API functionality, Level 2 for authenticated or sensitive-data surfaces, and document exclusions. This is not a blanket certification.
- OWASP Top 10 and relevant Cheat Sheets inform applicable application reviews.
- CWE identifiers classify weaknesses.
- SLSA and OpenSSF Scorecard guide build and supply-chain controls.
- Apply relevant Apple, Android, Swift, Kotlin, SQLite, Bluetooth/BLE and OS vendor guidance. CIS benchmarks apply to any managed build/release infrastructure, not indiscriminately to end-user devices.

For this native/embedded-adjacent product, prioritize BLE trust and pairing, parser bounds/robustness, local database protection, OS keychain/keystore use, export/import safety, optional AI/network data minimization, update integrity, permissions, diagnostics redaction, and dependency/CI integrity.

### Finding register

No new source-level finding is asserted from the limited material inspected in this update. Findings must use stable IDs and this schema:

| Field | Required content |
|---|---|
| ID / status | Stable ID; NOT ASSESSED, OPEN, PLANNED, IN PROGRESS, BLOCKED, FIXED—UNVERIFIED, VERIFIED, ACCEPTED RISK |
| Severity / confidence | Critical, High, Medium, Low, Informational; confidence High/Medium/Low |
| Evidence | Exact file and line/section, commit/ref, reproducible observation |
| Impact / assets | Confidentiality, integrity, availability, privacy; affected data/platform/release path |
| Classification | Relevant CWE and mapped SSDF/OWASP/SLSA/CIS/vendor control |
| Remediation | Specific change and linked roadmap task |
| Verification | Test/scan/review evidence, reviewer and date; required before VERIFIED |
| Residual risk | Remaining exposure and explicit acceptance authority where accepted |

## 6. Test strategy and quality gates

Required proportionate gates:
1. Reproducible build or documented reproducibility limitation per platform.
2. Unit tests for protocol parsing, analytics, persistence/migrations and importers.
3. Integration tests for BLE/session lifecycle, database flows and optional integrations.
4. Static analysis and language-native compiler/linter checks.
5. Dependency/SCA and license review; pin and review dependency changes.
6. Secret scanning and safe handling of test fixtures.
7. IaC/container scanning only where those assets exist.
8. SBOM per release; artifact provenance and signing where feasible.
9. Least-privilege CI permissions, pinned third-party actions, protected branches and review.
10. Release/rollback runbook and install/upgrade smoke test on supported platforms.
11. Backup/export and restore test for stateful local data paths.

Risk thresholds must account for legacy compatibility. Do not perform blanket dependency or protocol upgrades without compatibility tests and a rollback path.

## 7. Deployment, rollback and release gates

Use `docs/INDEPENDENT_MAINTENANCE.md` as the release-process authority. A release is ready only when version metadata agrees across platforms, the complete intended workflow succeeds, expected assets and checksums are present, release notes are accurate, install/upgrade smoke tests pass, and platform limitations are disclosed. Keep prior known-good artifacts and document downgrade/data-migration compatibility before recommending rollback. Never describe a source snapshot or tag as a verified binary release.

## 8. Operations, observability and support

Document user-visible diagnostics without collecting health data by default. Logs must avoid secrets, biometric payloads, auth keys, and unnecessary identifiers. Record supported platform/OS/firmware versions, known limitations, vulnerability reporting channel, incident triage, dependency update cadence, deprecation policy, and recovery/export guidance. Optional network features must be independently disableable where practical and reflected in the privacy inventory.

## 9. Documentation map and maintenance

- Product overview and feature claims: `README.md`
- Scope and exclusions: `docs/SCOPE.md`
- Protocol behavior: `docs/PROTOCOL.md` and device-specific protocol docs
- Privacy/security and network inventory: `docs/PRIVACY_SECURITY.md`
- Build and platform setup: `docs/BUILD.md`, `docs/IOS.md`, platform-specific docs
- Independent ownership and release policy: `docs/INDEPENDENT_MAINTENANCE.md`
- Release history: `CHANGELOG.md` and `docs/releases/`
- This document: canonical implementation roadmap

Update this roadmap whenever requirements, architecture, release workflow, security posture, or phase status changes. Link detailed plans rather than duplicating their task lists. Review status on each engineering audit.

## 10. Risks and release gates

| Risk | Mitigation / gate |
|---|---|
| Device firmware/protocol drift | Versioned fixtures, compatibility matrix, hardware validation; mark unsupported combinations explicitly |
| Incorrect or overconfident health-derived metrics | Clearly label approximations and non-medical status; validate algorithms and avoid clinical claims |
| Sensitive biometric data exposure | Local-first defaults, explicit opt-in, data minimization, redacted diagnostics, documented exports |
| Optional AI/network feature scope creep | Explicit consent, endpoint/payload inventory, key storage and disable controls |
| Cross-platform behavioral divergence | Shared requirement IDs, parity matrix and platform-specific regression tests |
| Unsigned or unverifiable distribution | Document signing/notarization limitations, publish checksums/provenance where feasible, disclose warnings accurately |
| Database migration/data loss | Migration fixtures, export/backup guidance, restore and downgrade tests |

## 11. Standards references

- NIST SP 800-218 SSDF 1.1: https://csrc.nist.gov/pubs/sp/800/218/final
- NIST SP 800-218 Rev. 1 initial public draft (not final): https://csrc.nist.gov/pubs/sp/800/218/r1/ipd
- OWASP ASVS 5.0.0: https://asvs.owasp.org/
- OWASP Top 10: https://owasp.org/www-project-top-ten/
- OWASP Cheat Sheet Series: https://cheatsheetseries.owasp.org/
- CWE: https://cwe.mitre.org/
- SLSA: https://slsa.dev/
- OpenSSF Scorecard: https://scorecard.dev/
- CIS Benchmarks: https://www.cisecurity.org/cis-benchmarks
- Apple Platform Security: https://support.apple.com/guide/security/welcome/web
- Android Security: https://source.android.com/docs/security

## 12. Audit record

- 2026-12-16: Created canonical roadmap from the available README and independent-maintenance policy. Source, tests, dependency manifests, workflows, platform configuration and release artifacts remain to be inspected; related controls are NOT ASSESSED until evidence is collected.


## Governance addendum — milestones, operations and observability

This addendum supplements the existing canonical roadmap. It does not claim implementation or verification of any control.

### Phased milestones and ownership

| Phase | Deliverable | Owner | Status | Dependencies | Acceptance evidence |
|---|---|---|---|---|---|
| 1. Requirements and design | Confirm lifecycle, PRD traceability, architecture, threat model and ADRs | NOT ASSIGNED | NOT ASSESSED | Product context | Reviewed requirement-to-component/test mapping and ADR record |
| 2. Implementation | Deliver prioritized features and remediation tasks with unit/integration/regression tests | NOT ASSIGNED | NOT ASSESSED | Phase 1 | Reproducible build and passing automated tests |
| 3. Security and quality | Complete SAST, SCA, secret, license, privacy and supply-chain reviews appropriate to project type | NOT ASSIGNED | NOT ASSESSED | Phase 2 | Scan evidence; critical/high findings dispositioned before release |
| 4. Release and operations | Validate deployment, rollback, monitoring, incident response and recovery | NOT ASSIGNED | NOT ASSESSED | Phase 3 | Release evidence, rollback rehearsal and restore evidence where stateful |

### Operations and observability

Define health checks, structured logs, metrics, error/latency or device-health signals, alert thresholds, audit events, escalation paths, retention limits and runbook links. Web services should monitor request/error/latency and authorization-denial rates; device/software-update projects should monitor update verification, activation, rollback and recovery; data-processing projects should monitor job freshness, failures and data-quality outcomes. Do not log credentials, tokens, personal data or raw customer/employee payloads unless explicitly necessary and protected. Current implementation and runtime evidence: NOT ASSESSED.

### Security and release gates

Use NIST SSDF SP 800-218 v1.1 as the SDLC baseline. For web/API components, select and document a proportionate OWASP ASVS 5.0.0 verification level and map applicable versioned requirements; classify weaknesses with CWE and use OWASP Top 10/Cheat Sheets. For other project types, use relevant CIS and platform/vendor hardening guidance. Review least-privilege CI, protected reviews, reproducible builds, unit/integration tests, SAST, SCA, secret scanning, license review, IaC/container scanning where applicable, SBOM, signed/provenanced artifacts where feasible, deployment/rollback and backup-restore evidence for stateful systems. Apply SLSA v1.2 and OpenSSF Scorecard practices proportionately. A checklist is not certification. Status remains NOT ASSESSED until test output, evidence reference, reviewer and date are recorded.


## 2026-12-23 maintenance checkpoint

- Canonical upstream intake: [queue snapshot](UPSTREAM-QUEUE-TRACKER-2026-12-20.md); current disposition in [contribution tracker](UPSTREAM_CONTRIBUTION_TRACKER.md). The snapshot is historical, not the current implementation status.
- R-007: PR-02994 verified (Python 3.11/3.12 matrix, parity governance, safe extraction; [evidence](UPSTREAM_REVIEW_2994.md)). This does not establish complete supply-chain assurance.
- R-005 / R-008: PR-02956 / ISSUE-02955 documentation fix verified; [review](UPSTREAM_REVIEW_2956.md). Physical backup/restore and release-signature testing remain separate gates.
- Latest published version remains v12.1.3; do not create a binary release for a README-only change. Latest successful Android runtime-source build is [run 50635423763](https://github.com/binesheb/noop/actions/runs/50635423763); debug artifact is not a verified release upgrade.
- PR-02999 remains in review, PR-02998 on hold, and offload issues #2995/#2991 need hardware/log evidence. New upstream issues and PRs observed since the 2026-12-20 snapshot require intake and review before porting.

### Battery evaluation checkpoint (2026-12-23)

- R-006 / R-008: NOOP-2999-A (Android evaluation gate and WHOOP escalation gating) implemented at `4b2fa06` and verified in Android CI; full debug APK produced and inspected, device testing outstanding. NOOP-2999-B (per-device notification copy and sample attribution) remains OPEN. See [upstream review with evidence](UPSTREAM_REVIEW_2999.md). No claim that upstream PR #2999 was merged.

## NOOP-UPD-001 — Android in-app update delivery (approved 2026-12-23)

Status: PLANNED; owner unassigned. Inspect and extend the existing updater rather than duplicate it. Use binesheb/noop public release metadata; select the newest compatible stable Android APK even when Apple assets are absent. Provide Settings manual check, automatic check preference, version and release notes, in-app download progress/cancel/retry, and Android package installer confirmation. Validate HTTPS download, expected package identity, newer version code, installed signing certificate compatibility and published checksum where available; fail closed on mismatches. Use scoped storage/FileProvider or PackageInstaller, handle unknown-source permission explicitly, preserve app data, and never expose signing secrets. Tests: version ordering, absent APK, draft/prerelease exclusion, interrupted download, wrong package/signature/checksum, permission denial and upgrade from prior signed release. Release gate: passing Android CI, signed APK, physical-device upgrade and update discovery evidence. No implementation or verification claimed yet.


### Lifecycle script review — 2026-12-25

NOOP-UPD-002 (high, BLOCKED for legacy local publish helpers): Tools/release.sh defaults to upstream ryanbr/noop; Tools/update-altstore-source.sh and Tools/update-homebrew-cask.sh default to NoopApp and the local Strand checkout, and the latter pushes external taps. These inherited scripts are not the independent fork's supported updater/release entry point. Do not run them for binesheb/noop; follow docs/INDEPENDENT_MAINTENANCE.md and fork-release.yml. Acceptance: explicit fork-only destination verification, valid matching version/assets, no upstream writes, dry-run inert fixture, actual owner-authorized release and per-platform upgrade/rollback smoke. No upstream code or publishing action taken; NOOP-UPD-001 remains separate.

Reviewer: ChatGPT, 2026-12-25.

## NOOP-APP-001 — Approval overlay feasibility

PLANNED: Prototype a default-off, read-only approval-count overlay with synthetic local data, showing one pending decision at a time. Follow Apple HIG and native platform conventions; hide sensitive details when locked. No network, GitHub credentials, health-data access or approval submission. Preserve NOOP's offline wearable scope and noncommercial license; if business approval coordination is required, design a separate independently licensed application. Review scope, license, privacy and platform feasibility before implementation.


NOOP-WA-001 supersedes this feasibility-only proposal for **workout** approval on Android. It does not authorize business workflow, GitHub, or career approval integrations. Apple retains its existing suggestion card; no cross-platform analytics or database schema change is introduced.


NOOP-WA-001 verification: Android CI [run 87](https://github.com/binesheb/noop/actions/runs/52091217806) passed debug APK build, JVM tests and artifact upload for implementation commit `1418cf4`. Parity Governance [run 43](https://github.com/binesheb/noop/actions/runs/52091795576) passed after exact source-inventory refresh. Focus-locale resources were added after the Home localization acceptance check reported missing strings; the resulting localized build and JVM test task passed in [Android CI run 88](https://github.com/binesheb/noop/actions/runs/52092205569), and both Tools Python jobs passed in [run 127](https://github.com/binesheb/noop/actions/runs/52092205652) for commit `88659de`. The APK artifact is available from run 88. CodeQL was queued at the time of review. Physical-device acceptance remains open.

## 2026-12-27 — Repository-wide pending execution checklist

This is the actionable breakdown of R-001–R-009 and NOOP-UPD-001. Items are pending unless evidence is recorded; inventory is not source review. Execute in priority order, one scoped change at a time, on main unless authorized otherwise. For each item record affected paths, commit SHA, verification commands/results, remaining limitations and status. Do not close a task merely because documentation exists.

### P0 — Release blockers

- [ ] AUD-001 (IN PROGRESS) — Confirm latest release assets, tag SHA, source version and signing; reconcile maintenance policy with v12.1.5 and explicit Android-only exception.
- [ ] AUD-002 — Resolve PR #48 conflicts; investigate CodeQL Java/Kotlin failure; verify sleep fallback on hardware.
- [ ] AUD-003 — Recheck PR #51 mergeability; resolve conflicts if present; verify packed notification parsing and Android hardware.
- [ ] AUD-004 — Integrate PR #52 after #48; verify migration, deduplication, default-off toggle and calorie oracle.
- [ ] AUD-005 — Implement NOOP-UPD-001 / issue #54 in Kotlin and Swift; test startup, midnight suppression, opt-out, offline, compatible download and data preservation.
- [ ] AUD-006 — Rerun cancelled CI jobs and investigate failed security checks on exact candidate SHA; document root cause and disposition.
- [ ] AUD-007 — Verify Android workout overlay on physical phone; test permissions, process death and duplicate prevention.
- [ ] AUD-008 — Build intended Android/iOS/macOS artifacts; verify signing, checksums, install/upgrade, manifest and release links. No publication until gates pass or explicit scoped exception.

### P0 — Documentation and governance

- [ ] AUD-009 — Inventory all tracked files by subsystem and record reviewed SHA, status and evidence; initial tree contains 3,426 entries including directories.
- [ ] AUD-010 — Reconcile PRD, README, scope, features, architecture, privacy, roadmap and platform docs against actual code; link requirements to tests.
- [ ] AUD-011 (IN PROGRESS) — Reconcile root changelog, versioned release notes, in-app localized changelog and manifest; preserve historical upstream credits.
- [ ] AUD-012 — Audit internal Markdown links, paths, commands, external fork/upstream references and obsolete instructions; distinguish intentional upstream links.
- [ ] AUD-013 — Reconcile all merged PRs, original authors, issues and testing credits with CONTRIBUTORS.md; add release acknowledgements; investigate native sidebar with GitHub Support without rewriting history.

### P1 — Source, security and privacy

- [ ] AUD-014 — Map Swift packages, Apple app targets, Kotlin modules, scripts and generated files to architecture; inspect each tracked source file in batches.
- [ ] AUD-015 — Review BLE pairing, session lifecycle, frame bounds, malformed inputs, reconnect/backfill and device firmware compatibility; add regression fixtures.
- [ ] AUD-016 — Review analytics units, thresholds, missing data, timezone/DST, device attribution and cross-platform oracle coverage.
- [ ] AUD-017 — Review database migrations, transactions, deduplication, backup/export/import, restore and downgrade; test existing user data preservation.
- [ ] AUD-018 — Inventory every network endpoint, payload, consent/default, retention and credential; verify local-first claims and log redaction.
- [ ] AUD-019 — Review permissions, secure storage, file handling, deep links, optional integrations and update asset trust; record findings with severity and evidence.
- [ ] AUD-020 — Audit dependency locks, licenses, vulnerabilities, secrets, workflow permissions and action pins; generate SBOM and provenance where feasible.

### P1 — Quality and platform parity

- [ ] AUD-021 — Map each advertised feature to Android/iOS/macOS implementation, tests and explicit limitations.
- [ ] AUD-022 — Run Swift package suites, Android JVM/instrumentation tests, Apple app builds/tests, parity governance, localization and documentation lint.
- [ ] AUD-023 — Validate foldable layout, accessibility, screen sizes, translations, background behavior and device-specific settings.
- [ ] AUD-024 — Run physical device matrix for supported wearables and OS versions; document untested combinations and known gaps.
- [ ] AUD-025 — Review install/build scripts, clean build, release automation, rollback and artifact verification on supported platforms.

### P2 — Maintenance and support

- [ ] AUD-026 — Reconcile upstream issue and PR trackers; record merged, pending, rejected and superseded work with evidence.
- [ ] AUD-027 — Identify dead code, duplicate docs and stale generated outputs; remove only after reference and regression checks.
- [ ] AUD-028 — Document vulnerability intake, supported versions, recovery guidance and incident response; validate links.
- [ ] AUD-029 — Record audit coverage and unresolved risks before each release; update roadmap and contributor credits; retain evidence at exact SHA.

### AUD-001 evidence — 2026-12-27

GitHub latest release v12.1.5 contains only `NOOP-android-v12.1.5.apk`; release notes disclose staging signing and pending physical/Apple verification. Android build.gradle.kts and project.yml both declare 12.1.5. Maintenance documentation correction committed at `c06f690b265807ea3ef7802d3e48d96e7567f03d`. Remaining: verify tag SHA, manifest and changelog alignment, artifact integrity and signing independently. Keep AUD-001 open. Repository files and linked exact-SHA evidence are the source of truth; chat summaries are not authoritative.

### AUD-001 follow-up evidence — 2026-12-27

- Tag `v12.1.5` resolves directly to `26fce2213046ebd13e1c8703605a61c5c4ada1b7`.
- GitHub reports APK size 22,573,774 bytes and digest `sha256:5e3012c74ba0f36756f5364eddd463d4dbe4f84cde1f9d211e2cdf7565243b36`. This is published metadata, not an independently computed binary hash or signing certificate check.
- `altstore-source.json` latest entry 12.1.3 links to the published fork IPA, size 21,959,155 bytes, matching GitHub release metadata. Keep unchanged until a newer IPA is published.
- `docs/releases/v12.1.5.md` exists; root CHANGELOG.md lacks headings for 12.1.3–12.1.5. Reconcile under AUD-011 using versioned notes and actual releases, without rewriting upstream history.
- Previous roadmap commit `426496353262bfc96cc706561582875770798340` read back successfully. AUD-001 remains open for independent APK hash/signing and changelog reconciliation. No new release or manifest modification.

### AUD-011 evidence — 2026-12-27

Root CHANGELOG.md now records published fork v12.1.1–v12.1.5, actual platform asset scope and original release acknowledgements, preserving upstream history (commit `4fc1f3ab0983a74cbac36c5544d42fe72aeb3204`). Remaining: verify generated localized in-app changelogs and release generator compatibility; do not mark complete until tested. AUD-001 still requires independent binary hash/signature and physical install evidence.

### AUD-011 generator review — 2026-12-27

Source review: `Tools/appchangelog-gen.py`, `Tools/test_appchangelog_gen.py`, `.github/workflows/fork-release.yml`, `Strand/System/AppChangelog.swift`, `android/app/src/main/java/com/noop/ui/AppChangelog.kt`. Both in-app constants and newest entries match 12.1.5; newest item prose matches versioned notes. Prior roadmap commit `2a6e7a7c8cc1470d6eeaa952f5dd3375194d9249` read back successfully.

- [ ] AUD-011A — Refresh complete existing release entry (title/date/items) on rerun; reject historical-version duplication or downgrade; test Kotlin and Swift idempotence and edits.
- [ ] AUD-011B — Refresh existing Android localized title values when notes change, including replacement of English fallback; test escaping, missing locales and repeat runs.
- [ ] AUD-011C — Make root fork changelog a derived publication index from versioned notes and actual asset scope; preserve upstream history; do not advertise unpublished artifacts. Add consistency checks to release workflow, including bump=none path.
- [ ] AUD-011D — Run generator regression tests and verify current locale resources and Apple catalog; document English fallback for long-form items. Verify exact candidate SHA before closure.

Canonical authored release content remains `docs/releases/vX.Y.Z.md`; generated in-app entries and root publication index are downstream representations. No generator code changes or test execution in this review.

## Continuous repository audit register — 2026-12-27

Inventory snapshot `e6dbf65bfd6f3dd516c98810b630dd50140aa0ef`: 3,230 tracked blobs, complete recursive tree. Counts: Android 1447; Packages 770; Strand 330; StrandTests 301; docs 147; Tools 109; StrandiOS 50; .github 17; root 17; NOOPWatch 14; StrandiOSWidgets 10; StrandiOSShared 7; NOOPWatchComplications 5; marketing 3; Config 2; Strand.xcodeproj 1. Inventory is complete, content audit is partial. Review all groups in batches; record paths and exact blob/commit SHA, findings, test evidence and exclusions for generated/binary files. Reconcile changed paths on each subsequent audit. This roadmap is the permanent checklist; do not mark uninspected files verified.

### Newly identified workflow findings

- [ ] AUD-030 (P1, confirmed) — `.github/workflows/publish-android-v12.1.5.yml`: shell backticks around `$APK` inside double quotes perform command substitution rather than Markdown formatting; published release body has an empty Android filename. Correct quoting and release notes; retire the one-time workflow after preserving evidence and confirming no active dependency. Do not republish binaries.
- [ ] AUD-031 (P0, investigation) — `.github/workflows/codeql.yml`: Java/Kotlin autobuild has no explicit Android environment/build setup; prior Java/Kotlin failures remain unresolved. Obtain job logs before assigning root cause; configure reproducible Android extraction if needed and verify CodeQL succeeds on candidate SHA. Related AUD-006.
- [ ] AUD-032 (P1, confirmed configuration risk) — `.github/workflows/prune-stale-branches.yml`: scheduled run executes branch deletion with contents:write; manual runs default dry-run. Review fork-specific authorization, protected refs, recovery manifest and refusal tests; default to non-destructive operation unless deletion policy is explicitly approved.
- [ ] AUD-033 (P1, confirmed) — The three inspected workflows reference mutable action version tags (e.g. checkout@v7/v5, codeql-action@v4). Review all 13 workflows, pin verified immutable action SHAs with version annotations, and validate dependency update process. Related AUD-020.

Continuous maintenance means update this register during each audit/change and reconcile existing tasks rather than duplicating them. No autonomous schedule or full source review is claimed by this entry.

### Mandatory repository intake and traceability (owner instruction, 2026-12-28)

Apply [PRD mandatory PR/issue traceability](PRD.md#mandatory-pr--issue--prd-traceability) and maintain [PR-ISSUE-TRACEABILITY.md](PR-ISSUE-TRACEABILITY.md) at every maintenance/release checkpoint. Track all open and closed reports and PRs with exact review evidence; retain prior verified dispositions, never infer technical validation from status. AUD-010, AUD-013, AUD-026 and approved ENG-001 #66 are related, not automatically complete. At that checkpoint, the P0 approved merge (#67, FR-021) was the next product release; #65 shared progress and #54 native updater required reconciliation without scope creep. FR-021 has since been released in Android v12.1.10; physical confirmation remains pending.

## 2026-12-29 — NOOP-R001 single-change governance checkpoint

Owner-approved scope [#71](https://github.com/binesheb/noop/issues/71), base `a2ce09a6527b2729a96ea15ad6fe4751b9f52158`. [NOOP-GOV-001–003 and UX-001–029](PRD.md#noop-r001--single-change-delivery-governance-2026-12-29) are normative; [R001–R077 register](FEATURE-ROADMAP.md#noop-r001--prioritized-single-change-ux-register) is the sole detailed UX execution queue. [PR/issue ledger](PR-ISSUE-TRACEABILITY.md#2026-12-29--r001-inventory-and-decisions) records current issue/watch state. Existing AUD findings and validation obligations remain active; R002 is conditional on a confirmed single critical defect, not a blanket approval or completed audit. No app code, migration, dependency, version or release change is in R001. Every application increment: exact prior main, one decision, PRD delta, a single coherent change and separately verified immutable release, at most one card move; use current guards, preserve existing design/functionality and explicitly record limits. Documentation-only checkpoints retain existing no-APK policy; no competing roadmap or new release version. Before selecting each candidate reconcile related FR and AUD entries, investigate actual source and existing behavior, then present Approve / Reject / Hold. Prior approved release sequence remains FR-003 → FR-004 → FR-006 → separate FR-022A–H after FR-021 release, subject to critical in-scope blockers. No full source/security audit, device validation or CI success claimed by this documentation checkpoint.

## FR-003 implementation checkpoint — 2026-12-29

Owner-approved Android native updater only (issue #54, base `0443a525faf16a146e75e7fef0e43872df903b59`); target v12.1.11 after exact candidate checks. APK metadata, verified download, signer/package/version/SDK checks, single activity-scoped dialog, permission/installer and reminder are within the same increment. Preserve staging package and saved data; no silent installation. Existing Apple path and audit findings remain separate. CI, release and physical device evidence pending. See PRD and FEATURE-ROADMAP.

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


### FR-004 candidate — 2026-12-29

Owner-approved single Android presentation change [#72](https://github.com/binesheb/noop/issues/72), base `5acd353a56a013623c1e8451dd61983d63e69003`, target v12.1.12. Source changes implement real scan-stage progress and one-at-a-time review with session deferral and modal priority, keeping NOOP-WA-001 storage/detection and Apple behavior unchanged. Existing overlap and journal tests remain; session tests cover distinct candidates, deferral, concurrent prior decisions, empty session and new candidates. Android CI, release verification and physical-device scenarios are pending; no release authorization beyond FR-004.

Initial candidate `3e4e1df9c022ba4995ea344c4116d84bc14a6f62`: Source Hygiene passed; [i18n check](https://github.com/binesheb/noop/actions/runs/52513256720) found the generic stored sport identifier rendered in a UI conditional as a hardcoded literal. It is now expressed through a named non-UI constant without changing storage or display behavior. Recheck exact new head; no release published.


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

Exact source `0cbf37a29702228307541cac2181ee45be770bb3`: [Android CI 52871123884](https://github.com/binesheb/noop/actions/runs/52871123884) debug build and full JVM tests including isolated compressed staging cancellation regression passed. [Tools Python 52871123787](https://github.com/binesheb/noop/actions/runs/52871123787), [localization 52871123814](https://github.com/binesheb/noop/actions/runs/52871123814), [source hygiene 52871123721](https://github.com/binesheb/noop/actions/runs/52871123721) passed. [CodeQL 52871123807](https://github.com/binesheb/noop/actions/runs/52871123807) all four analyses passed, including Swift, Java/Kotlin, Actions, and Python. v12.1.28 Apple workflow finished with macOS ZIP published; iOS cancelled before allocation, no installability claim. Proceed with guarded Android staging v12.1.29 for staged output cancellation only. Physical large-backup and full FR-005B acceptance remain open.

[v12.1.29 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.29) published 2026-12-31 01:10:17 UTC (06:40:17 IST), non-draft/non-prerelease. [Guarded release 52874464249](https://github.com/binesheb/noop/actions/runs/52874464249) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `b797286f5034fe5a469a5df7be86b0cecd8ce703`; qualified-source comparison contains only release docs, changelogs, version and localized metadata. APK NOOP-android-v12.1.29.apk, 22,770,802 bytes, SHA-256 `f201bf4567e386b137725b7055f037834afc62f502c46639fee1c5b28d5c1315` matches GitHub and actual downloaded asset verification. Package `com.noop.whoop.staging`, versionName `12.1.29-staging`, versionCode 587 (previous 586), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. All four source CodeQL analyses passed. Apple assets independently queued; no Apple installability claim. Physical large-backup, full FR-005B scope and data-preserving upgrade remain open; retain issue #65.


### NOOP-FR005B-ATTEMPT-STATE-009 — isolated restore attempt presentation (2026-12-31)

Existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65) truthful progress, retry and approval-transition scope; owner approved 2026-12-28 and directed no repeat approval for approved PRD scope on 2026-12-30. Base `a3bffa947e73c3e95a9c596c8566d3feea7b2195`. The shared dialog held result, progress and cancellation flags only by URI, so the frame before the new effect started could show previous preview counts or state. Scope these state holders and elapsed start to identical URI, oversize and approval keys as the actual effect. New attempts are fresh immediately; an old callback captures only its original state's holder. Existing effect, consent, backend/copy/validation/merge/rollback/cancellation behavior and data remain unchanged. Robolectric Compose regression exercises actual remembered state across oversize retry, approval and URI change with late prior updates. Full Android/JVM, localization, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Orientation, physical large-backup, full FR-005B and device acceptance remain open.

Exact source `a2ea7baf1d1ee9f9348789b38d4a1a29d4b5cf5a`: [Android CI 52879796935](https://github.com/binesheb/noop/actions/runs/52879796935) debug build and full JVM tests including the Compose attempt-state regression passed. [Tools Python 52879797070](https://github.com/binesheb/noop/actions/runs/52879797070), [localization 52879796998](https://github.com/binesheb/noop/actions/runs/52879796998), [source hygiene 52879796975](https://github.com/binesheb/noop/actions/runs/52879796975) passed. [CodeQL 52879796955](https://github.com/binesheb/noop/actions/runs/52879796955) Java/Kotlin, Actions and Python passed; Swift cancelled before runner allocation; no Apple application behavior change. Prior Apple release workflow completed with both native legs cancelled before allocation. Proceed with guarded Android staging v12.1.30 for isolated attempt presentation only. Physical large-backup, orientation and full FR-005B acceptance remain open.

[v12.1.30 Android staging](https://github.com/binesheb/noop/releases/tag/v12.1.30) published 2026-12-31 02:14:11 UTC (07:44:11 IST), non-draft/non-prerelease. [Guarded release 52883213728](https://github.com/binesheb/noop/actions/runs/52883213728) all four jobs passed, including full JVM tests, staging APK build, signature/package/version verification, publication and actual downloaded SHA-256 verification. Tag and release target both `4a7879ac8a7c5e777448a67fab3d21bde5dd60c8`; qualified-source comparison contains only release docs, changelogs, version and localized metadata. APK NOOP-android-v12.1.30.apk, 22,772,622 bytes, SHA-256 `75bbab8f32c46a0b845eb7de45f59cada10aed6bd8787b1e719944271ae7eb79` matches GitHub and actual downloaded asset verification. Package `com.noop.whoop.staging`, versionName `12.1.30-staging`, versionCode 588 (previous 587), signer continuity `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. GitHub immutable-release flag false; guarded workflow does not overwrite published tags/assets. Applicable source CodeQL passed, Swift cancelled before runner allocation. Apple assets independently queued; no Apple installability claim. Physical large-backup, orientation, full FR-005B scope and data-preserving upgrade remain open; retain issue #65.


### NOOP-FR005B-HASH-PROGRESS-010 — actual fingerprint stage byte progress (2026-12-31)

Existing owner-approved [FR-005B / #65](https://github.com/binesheb/noop/issues/65), confirmed 2026-12-28 and no repeat approval for approved PRD scope directed 2026-12-30. Base `b2797443c96013e463c8916e017eb0ae0624fddd`. The existing read of the staged database to calculate its SHA-256 fingerprint can take time; report actual bytes hashed, coalesced at 256 KiB and exact final count, with the open local staged file's measured length as stage-only denominator. Shared dialog displays a localized distinct fingerprint stage, measured fraction below 100% only while incomplete, indeterminate at completion and subsequent schema/integrity work; if counts exceed initial length fall back to actual bytes only. No overall percent or estimated completion, no change to hash inputs, digest comparison, bounds, integrity, approval, cancellation, merge, or recovery. Existing isolated actual-file import regression checks real length, count order, and final count; attempt-state regression ensures the stage resets. Full Android/JVM, i18n, hygiene, Tools Python, applicable CodeQL and guarded signed release required. Physical large-backup, orientation and FR-005B acceptance remain open.
