# PR and issue traceability checkpoint

Date: 2026-12-28. Fork: binesheb/noop. Baseline main: `6c4fae7715ca6684cbfc0ea94c658f1ad9f91457`. Published Android v12.1.9 verified via release metadata; user reports successful restore. No source change or release requested by this documentation checkpoint.

## Review policy

See [PRD.md](PRD.md#mandatory-pr--issue--prd-traceability). Maintain a complete paginated inventory; investigate all open/new/changed entries and revalidate historical entries when their evidence changes. The initial historical mapping below is metadata triage only, not diff/test verification. Upstream inventory and prior dispositions must be reconciled separately (AUD-026). No new product work approved by this inventory.

## Historical open items at 2026-12-28 intake

| Item | PRD / disposition | Next action |
|---|---|---|
| [#67](https://github.com/binesheb/noop/issues/67) | FR-021 / NOOP-BAK-MERGE-001, approved P0 | Implement merge and test before publishing v12.1.10; do not overwrite current store. |
| [#65](https://github.com/binesheb/noop/issues/65) | FR-005B, approved per owner comment | Reconcile actual restore progress and ETA with FR-021; independently track any remaining scope. |
| [#54](https://github.com/binesheb/noop/issues/54) | FR-003 / NOOP-UPD-001 | Original startup dialog requirements remain; superseding approved Android in-app download requirement in PRD; target v12.1.11 after merge. |
| [#66](https://github.com/binesheb/noop/issues/66) | ENG-001, approved; AUD-010/013/026 | Separate engineering work, do not weaken parity checks. |
| [PR #60](https://github.com/binesheb/noop/pull/60) | Diagnostic-only; changed file is android-release-install-diagnostic.yml | Hold unmerged as specified; check diagnostic results and relevance to installer and current signed package. No evidence of device upgrade from its existence. |
| [PR #57](https://github.com/binesheb/noop/pull/57) | Historical v12.1.6 notes draft; only docs/releases/v12.1.6.md changed | Reconcile with published v12.1.6 and PR #59; do not merge stale notes or rewrite release. |

All five pre-existing open items were read including complete issue descriptions and returned comment timelines; the two open PR file lists were inspected. No review of full PR diffs or CI results claimed in this checkpoint. Issue #67 created from the explicit owner approval, not an invented new scope.

## Complete fork inventory at intake

60 PRs: 50 merged, 8 closed unmerged, 2 open. Five pre-existing standalone issues (three open and two closed) plus newly filed #67. Both initial API responses returned fewer than 100 items; PR entries of the issues response were deduplicated. Current source/test status of historical entries requires separate evidence.

| Issue | Status | Requirement / disposition |
|---|---|---|
| [#11](https://github.com/binesheb/noop/issues/11) | closed | Mi Band scope; closed report, do not infer actual strap support; hardware evidence required |
| [#45](https://github.com/binesheb/noop/issues/45) | closed | FR-011 / global sync progress; PR #46 merged, device/CI not revalidated |
| [#54](https://github.com/binesheb/noop/issues/54) | open | FR-003 / updater; approved, pending |
| [#65](https://github.com/binesheb/noop/issues/65) | open | FR-005B / measured progress; approved, pending |
| [#66](https://github.com/binesheb/noop/issues/66) | open | ENG-001 / parity governance; approved, pending |
| [#67](https://github.com/binesheb/noop/issues/67) | open | FR-021 / backup merge; approved, P0 pending |

| PR | GitHub state | Preliminary requirement/topic mapping (verify against actual diff and tests) |
|---|---|---|
| [#1](https://github.com/binesheb/noop/pull/1) — NOOP Next: reliable WHOOP call haptics | Merged | Notification/call haptics / local privacy |
| [#2](https://github.com/binesheb/noop/pull/2) — Rebuild Android notification control centre | Merged | Notification/call haptics / local privacy |
| [#3](https://github.com/binesheb/noop/pull/3) — Improve privacy-preserving VoIP call detection | Merged | Notification/call haptics / local privacy |
| [#4](https://github.com/binesheb/noop/pull/4) — NOOP Next: reliable WHOOP call haptics | Merged | Notification/call haptics / local privacy |
| [#5](https://github.com/binesheb/noop/pull/5) — NOOP Next: notification center polish | Merged | Notification/call haptics / local privacy |
| [#6](https://github.com/binesheb/noop/pull/6) — feat(rhythm): add non-diagnostic clinician export foundation | Closed unmerged | Non-diagnostic export / privacy / scope |
| [#7](https://github.com/binesheb/noop/pull/7) — feat(rhythm): add share-ready export contract | Closed unmerged | Non-diagnostic export / privacy / scope |
| [#8](https://github.com/binesheb/noop/pull/8) — feat(watch): haptic feedback for charger connect and disconnect | Closed unmerged | Watch haptics / platform parity |
| [#9](https://github.com/binesheb/noop/pull/9) — feat(watch): haptic feedback for charger connect and disconnect | Closed unmerged | Watch haptics / platform parity |
| [#10](https://github.com/binesheb/noop/pull/10) — docs: refresh README from latest mainline | Closed unmerged | README / docs alignment |
| [#12](https://github.com/binesheb/noop/pull/12) — feat(watch): add charger connect/disconnect haptics | Closed unmerged | Watch haptics / platform parity |
| [#13](https://github.com/binesheb/noop/pull/13) — feat(rhythm): add Android share artifact contract | Merged | Non-diagnostic export / privacy / scope |
| [#14](https://github.com/binesheb/noop/pull/14) — feat(watch): add charger connect/disconnect haptics | Merged | Watch haptics / platform parity |
| [#15](https://github.com/binesheb/noop/pull/15) — fix(watch): disable battery monitoring on charger observer teardown | Merged | Watch haptics / platform parity |
| [#16](https://github.com/binesheb/noop/pull/16) — docs(miband): define first BLE interoperability slice | Merged | Issue #11 / experimental Mi Band interoperability |
| [#17](https://github.com/binesheb/noop/pull/17) — docs(miband): add BLE capture checklist | Merged | Issue #11 / experimental Mi Band interoperability |
| [#18](https://github.com/binesheb/noop/pull/18) — feat(miband): add discovery model and invariant tests | Merged | Issue #11 / experimental Mi Band interoperability |
| [#19](https://github.com/binesheb/noop/pull/19) — fix(miband): align service capability with evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#20](https://github.com/binesheb/noop/pull/20) — fix(miband): reject empty GATT evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#21](https://github.com/binesheb/noop/pull/21) — feat(miband): add generation signature matching | Merged | Issue #11 / experimental Mi Band interoperability |
| [#22](https://github.com/binesheb/noop/pull/22) — fix(miband): normalize GATT UUID evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#23](https://github.com/binesheb/noop/pull/23) — fix(miband): reject empty generation signatures | Merged | Issue #11 / experimental Mi Band interoperability |
| [#24](https://github.com/binesheb/noop/pull/24) — fix(miband): reject blank generation signature identifiers | Merged | Issue #11 / experimental Mi Band interoperability |
| [#25](https://github.com/binesheb/noop/pull/25) — fix(miband): fail closed on ambiguous generation signatures | Merged | Issue #11 / experimental Mi Band interoperability |
| [#26](https://github.com/binesheb/noop/pull/26) — test(miband): cover normalized duplicate UUID evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#27](https://github.com/binesheb/noop/pull/27) — fix(miband): expose signature validation boundary | Merged | Issue #11 / experimental Mi Band interoperability |
| [#28](https://github.com/binesheb/noop/pull/28) — feat(miband): add validated signature registry | Merged | Issue #11 / experimental Mi Band interoperability |
| [#29](https://github.com/binesheb/noop/pull/29) — feat(miband): add canonical registry lookup | Merged | Issue #11 / experimental Mi Band interoperability |
| [#30](https://github.com/binesheb/noop/pull/30) — test(miband): make empty signature registry explicit | Merged | Issue #11 / experimental Mi Band interoperability |
| [#31](https://github.com/binesheb/noop/pull/31) — fix(watch): make charger haptic states Sendable | Closed unmerged | Watch haptics / platform parity |
| [#32](https://github.com/binesheb/noop/pull/32) — feat(miband): expose explicit registry empty state | Merged | Issue #11 / experimental Mi Band interoperability |
| [#33](https://github.com/binesheb/noop/pull/33) — feat(miband): route default discovery through verified registry | Merged | Issue #11 / experimental Mi Band interoperability |
| [#34](https://github.com/binesheb/noop/pull/34) — docs(miband): document verified support boundary | Merged | Issue #11 / experimental Mi Band interoperability |
| [#35](https://github.com/binesheb/noop/pull/35) — docs(miband): add protocol capture evidence template | Merged | Issue #11 / experimental Mi Band interoperability |
| [#36](https://github.com/binesheb/noop/pull/36) — docs: expose Mi Band support evidence docs | Merged | Issue #11 / experimental Mi Band interoperability |
| [#37](https://github.com/binesheb/noop/pull/37) — docs(miband): clarify stable identity evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#38](https://github.com/binesheb/noop/pull/38) — test(miband): reject marketing-name-only identification | Merged | Issue #11 / experimental Mi Band interoperability |
| [#39](https://github.com/binesheb/noop/pull/39) — fix(miband): keep service inventory tied to service evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#40](https://github.com/binesheb/noop/pull/40) — test(miband): preserve registry signature details | Merged | Issue #11 / experimental Mi Band interoperability |
| [#41](https://github.com/binesheb/noop/pull/41) — fix(miband): gate service inventory capability on observed services | Merged | Issue #11 / experimental Mi Band interoperability |
| [#42](https://github.com/binesheb/noop/pull/42) — test(miband): keep manufacturer data fail-closed | Merged | Issue #11 / experimental Mi Band interoperability |
| [#43](https://github.com/binesheb/noop/pull/43) — test(miband): keep advertisement metadata from overriding GATT identity | Closed unmerged | Issue #11 / experimental Mi Band interoperability |
| [#44](https://github.com/binesheb/noop/pull/44) — test(miband): reject mismatched GATT service evidence | Merged | Issue #11 / experimental Mi Band interoperability |
| [#46](https://github.com/binesheb/noop/pull/46) — Add a global sync progress indicator across app screens | Merged | Issue #45 / FR-011 sync lifecycle |
| [#47](https://github.com/binesheb/noop/pull/47) — fix(battery): name the active device in battery alerts | Merged | Battery/active device; AUD-026 |
| [#48](https://github.com/binesheb/noop/pull/48) — fix(oura): use the ring's own bed window when it sends no hypnogram | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#49](https://github.com/binesheb/noop/pull/49) — fix(oura): light the sync indicators during a ring history drain | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#50](https://github.com/binesheb/noop/pull/50) — fix(oura): tell "schedule not loaded yet" from a cold start in the all-day HR stand-down | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#51](https://github.com/binesheb/noop/pull/51) — feat(oura): send the official app's SetNotification mask ff on every session | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#52](https://github.com/binesheb/noop/pull/52) — feat(oura): active calories from the ring's own MET stream, behind a default-off Experimental toggle | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#53](https://github.com/binesheb/noop/pull/53) — Adapt the Android layout to foldables and wide windows | Merged | FR-007 / adaptive layout |
| [#56](https://github.com/binesheb/noop/pull/56) — Fix Android Kotlin compilation after Oura bed-window integration | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#57](https://github.com/binesheb/noop/pull/57) — docs: draft NOOP v12.1.6 release notes | Open | Release governance / version metadata |
| [#58](https://github.com/binesheb/noop/pull/58) — fix(oura): restore the code lost while merging the Oura PRs | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#59](https://github.com/binesheb/noop/pull/59) — Reconcile v12.1.6 release metadata | Merged | Release governance / version metadata |
| [#60](https://github.com/binesheb/noop/pull/60) — Diagnostic only: verify released Android APK clean install and upgrade | Open | FR-003 / Android upgrade diagnostics |
| [#61](https://github.com/binesheb/noop/pull/61) — Automate immutable Android releases and isolate Apple runners | Merged | Release governance / version metadata |
| [#62](https://github.com/binesheb/noop/pull/62) — fix(oura): start one auth handshake per ring link | Merged | AUD-026 / experimental Oura; build and protocol evidence |
| [#63](https://github.com/binesheb/noop/pull/63) — fix(oura): ask for the services again when a restored link is repeated | Merged | AUD-026 / experimental Oura |
| [#64](https://github.com/binesheb/noop/pull/64) — Fix Android large backup restore blocked by size-only refusal | Merged | FR-005 |

## Historical release gates (v12.1.9 intake)

- v12.1.9 owner-confirmed size-only restore. Backup merge is not implemented. #63 was merged after the published tag, so do not infer its release or Apple verification.
- FR-008 is already imported sleep efficiency (proposed); preserve it. The conversational backup-merge FR-008 approval is recorded as FR-021, not a new requirement or changed approval.
- Before publishing v12.1.10, verify all active in-scope critical defects and the approved FR-021 acceptance criteria; exact CI, artifact signing/digest and device confirmation are separate states. Do not advance to updater before release gates.

## Follow-up intake: issue #68 (2026-12-28)

[FR-006 / #68](https://github.com/binesheb/noop/issues/68) — requested: display available readings during recovery calibration. Source inspected at `860de9dd0512e2e111af37533c44e9e095404f78`: `Baselines.kt` has 4/14 thresholds; `RecoveryScorer.kt` withholds the unseeded score; `TodayScreen.kt` has separate dated vitals carryovers. No complete UI audit or implementation claimed. PRD and feature roadmap updated; owner approved 2026-12-28; queued after FR-021 → FR-003 → FR-004. Fork inventory now 60 PRs and 7 standalone issues (5 open, 2 closed); previous table is an intake snapshot.

## FR-022 approval and implementation tracking

Issue [#70](https://github.com/binesheb/noop/issues/70), [owner approval](https://github.com/binesheb/noop/issues/70#issuecomment-8151498799): approved 2026-12-28; queued, not implemented. See PRD and FEATURE-ROADMAP FR-022A–H for requirements and release checklist. Related #11, FR-013, FR-017, FR-010 and FR-021; do not conflate experimental support with verified compatibility. PR #69 remains active FR-021, not FR-022 implementation. No version reserved, no APK published, no new full inventory audit claimed.

## Android v12.1.10 release verification

[PR #69](https://github.com/binesheb/noop/pull/69) implements [FR-021 / #67](https://github.com/binesheb/noop/issues/67) including shared progress from #65. This entry supersedes the earlier pending status. #57 and #60 were excluded.

- [Published release](https://github.com/binesheb/noop/releases/tag/v12.1.10) and [APK](https://github.com/binesheb/noop/releases/download/v12.1.10/NOOP-android-v12.1.10.apk). Tag matches source `b7790cff1e92ef2c0a78ea98a5e1356effc3e935`.
- [Release run](https://github.com/binesheb/noop/actions/runs/52314259047) verified the fork staging package `com.noop.whoop.staging`, version `12.1.10-staging` (568) and expected fork certificate. This fork uses its repository debug keystore. Check the artifact digest against the trusted release record.
- Downloaded APK SHA-256 `9543205eb2599f0e02851d0b3092a50eca5b5bbf2fa3ecbcee8918771d2586e1`. Publish job 161798849510 confirmed the downloaded bytes, stable publication and tag.
- PR head `2cc44b4097b6b5f616564d8cc3befb1b76c5663a` passed Android 52309882212, Tools 52309882215, parity 52309882206, hygiene 52309882197 and localization 52309882237. CodeQL 52309882267 failed at workflow level because Swift was cancelled. Java/Kotlin, Python and Actions passed.
- Tests include file-backed migration, preserved preferences, final snapshot reopen, repeated preview, linked records and interrupted apply with concurrent sync. Linux SQLite process-kill and storage tests are separate from Android hardware tests. Owner upgrade, real backup and strap replay remain unverified. Apple builds were queued separately. No Apple merge support is claimed.

## 2026-12-29 — R001 inventory and decisions

Approved main baseline `a2ce09a6527b2729a96ea15ad6fe4751b9f52158`. New tracking issue [#71](https://github.com/binesheb/noop/issues/71). At intake, 61 fork PRs (51 merged, 8 closed unmerged, 2 open) and 8 standalone issues (6 open, 2 closed); after creating #71, 9 standalone issues (7 open, 2 closed). All returned records enumerated, issue entries deduplicated; open issue bodies/comment timelines and open PR file lists reviewed. These are metadata and scope reconciliations, not full implementation/CI/upstream audits. Earlier sections are historical checkpoints.

| Open report / pull request | Current status and evidence | Next action / disposition |
|---|---|---|
| [#54](https://github.com/binesheb/noop/issues/54) | FR-003 / NOOP-UPD-001 Android v12.1.11 released; signed/download evidence verified | Owner installation confirmed; retain open for data retention and subsequent native update test. |
| [#65](https://github.com/binesheb/noop/issues/65) | FR-005B approved; shared merge progress delivered in #69; independent remaining scope unverified | Reconcile source, progress and ETA acceptance separately; retain open. |
| [#66](https://github.com/binesheb/noop/issues/66) | ENG-001 approved; AUD-010/013/026 unresolved | Separate parity governance assessment; do not weaken gates. |
| [#67](https://github.com/binesheb/noop/issues/67) | FR-021 delivered Android v12.1.10; download verified in earlier release record; physical upgrade/merge pending | Retain open for owner hardware validation and any evidence-based residual defect. |
| [#68](https://github.com/binesheb/noop/issues/68) | FR-006 approved including adaptive calibration refinement | Published v12.1.13; physical verification remains open. |
| [#73](https://github.com/binesheb/noop/issues/73) | FR-023 explicitly approved; immediate next release | Exact-head applicable CI and signed Android v12.1.14 publication verified; physical device acceptance pending; keep open. |
| [#70](https://github.com/binesheb/noop/issues/70) | FR-022 approved by owner comment despite earlier pending wording | Separate A–H increments; no verified new compatibility or reserved version. |
| [#71](https://github.com/binesheb/noop/issues/71) | NOOP-R001 / GOV-001–003 approved documentation scope | Verify exact main, files, register and preserved release; record completion evidence for maintainer disposition. |
| [PR #57](https://github.com/binesheb/noop/pull/57) | Open draft historical v12.1.6 notes; one release-notes file | Hold until reconciled with actual published notes and PR #59; no stale merge or asset rewrite. |
| [PR #60](https://github.com/binesheb/noop/pull/60) | Open draft diagnostic-only installer job | Hold unmerged; review historical results and current relevance before any separate disposition. |

[PR #69](https://github.com/binesheb/noop/pull/69) is merged (FR-021). Historical inventory includes #11 and #45 closed; no reopening/closing other items or merging drafts in R001. Exact-head source/diff, upstream review and technical disposition remain required for each affected item before implementation. Preserve prior release evidence, including Swift CodeQL cancellation and unverified physical-device/Apple behavior. No application version change or new artifact in R001. New UX requirements and candidates are traced to [PRD](PRD.md#noop-r001--single-change-delivery-governance-2026-12-29) and [feature register](FEATURE-ROADMAP.md#noop-r001--prioritized-single-change-ux-register). Create/reuse a scoped issue for each approved implementation, and add precise test evidence before maintainer closure.

## FR-003 / #54 — implementation checkpoint (2026-12-29)

Owner individually approved against main `0443a525faf16a146e75e7fef0e43872df903b59`, target v12.1.11; Android staging updater only. Source check found existing UpdateCheck release page URL and Settings browser handoff, automatic inbox only. Candidate adds compatible stable APK selection, private verified download and native installer handoff with persistent local-date reminder; PRD synchronized. Source and added tests awaiting exact-head CI; prior v12.1.10 remains the published release until all gates pass. No unrelated issue/PR disposition or Apple delivery claim.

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


### FR-004 — approved single change (2026-12-29)

[#72](https://github.com/binesheb/noop/issues/72) tracks approved Android workout discovery and individual review, exact base `5acd353a56a013623c1e8451dd61983d63e69003`, intended v12.1.12. Direct-main candidate per owner governance; no additional PR branch or unrelated issue disposition. Source and PRD updated together; CI and signed release pending. Keep #72 open for verification and #54 open for real native upgrade evidence. FR-006 and all later items remain unchanged.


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
