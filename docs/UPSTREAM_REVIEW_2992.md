# Upstream PR #2992 review — date-named wellness JSON import

**Upstream PR:** [ryanbr/noop#2992](https://github.com/ryanbr/noop/pull/2992)  
**Title:** `fix(import): let date-named wellness JSON reach brand detection`  
**Author:** @coder-kuttappan  
**Classification:** Bug fix  
**Upstream base/head:** `2a1de7609843b095505274ad6fc811757210be80` / `8b45fcd5040236d3771da46b7229f2521667b99f`  
**Review snapshot:** 2026-12-20

## Problem and expected behaviour

A valid wellness JSON export can be named only by date (for example `2026-07-17.json`). The import gate currently accepts JSON only when the filename contains one of a fixed set of wellness keywords. A date-only filename therefore gets discarded before the importer can inspect its content and detect Garmin/Fitbit/Oura data.

Expected: accept date-named JSON only when the existing brand-shape detector recognizes its content; continue rejecting unrelated JSON and non-wellness files.

## Upstream PR contents

| Area | Upstream change | Review finding |
|---|---|---|
| Swift importer | After filename hints fail, call `brandFromJSONShape(data)`. | Reuses the same content probe already used for brand detection. |
| Swift test | Date-named Garmin JSON is accepted; unrelated JSON is rejected. | Appropriate positive and negative regression assertions. |
| Kotlin importer | Adds the same fallback using `brandFromJsonShape(data)`. | Required platform-parity twin. |
| Kotlin test | Adds equivalent positive and negative assertions. | Appropriate twin test. |

**Diff size:** 4 files, 31 additions, 3 deletions.  
**Directly linked upstream issue:** none identified in the PR body or explicit references.

## PR discussion and upstream verification

- A reviewer noted that the initial Swift-only fix left the identical Android gate unfixed and requested the Kotlin twin.
- The author replied that commit `8b45fcd5040236d3771da46b7229f2521667b99f` added the Kotlin fallback and matching test.
- The author explicitly stated that Android tests had not been run locally because no Android toolchain was available.
- The upstream PR had no review submissions or inline review threads in the inspected response. Its head commit status was pending with zero status checks at review time.
- The description reports the Swift `StrandImport` package tests passing; this is author-reported, not independent verification by this fork.

## Independent fork review

The same defect was present in both current `binesheb/noop` importer gates:

- `Packages/StrandImport/Sources/StrandImport/WearableExportImporter.swift`
- `android/app/src/main/java/com/noop/ingest/WearableExportImporter.kt`

The existing brand detectors already recognize the Garmin daily JSON shape using `calendarDate` together with `deepSleepSeconds` or `restingHeartRate`. Reusing those helpers keeps filename filtering and brand detection aligned; it avoids introducing a second schema detector.

## Implementation in binesheb/noop

Implemented directly on `main` (no feature branch created):

| Commit | Change |
|---|---|
| [`a70b4cd`](https://github.com/binesheb/noop/commit/a70b4cd7d4591babf1dcfedde76a732fce6ac245) | Add content-probe fallback and paired Swift/Kotlin regression tests. |
| [`467ae89`](https://github.com/binesheb/noop/commit/467ae8957c7b7ca52cc8f601cf4eddcf08089f52) | Correct Swift raw-string fixture and clean test-file whitespace. |
| [`f71f28a`](https://github.com/binesheb/noop/commit/f71f28a29fc15e926f6797ee0784e577e28c47d5) | Correct Kotlin JSON fixture literal. |
| [`39144ad`](https://github.com/binesheb/noop/commit/39144add34f74c4db0a9ad2e40e38fc61b93f9fd) | Clarify the Kotlin gate's filename/content-probe behaviour. |

### Acceptance criteria

- [x] Date-named Garmin wellness JSON reaches the brand-detection gate on Swift.
- [x] Equivalent Kotlin fallback is implemented.
- [x] Positive regression fixture added for both platforms.
- [x] Negative fixture added to ensure unrelated JSON remains rejected.
- [x] Existing filename-hint and CSV filtering behaviour retained by the patch.
- [x] Swift `StrandImport` unit tests pass in CI on the corrected commit; the new regression test is present in the log: [Swift Packages CI run 50633121566](https://github.com/binesheb/noop/actions/runs/50633121566).
- [x] Android full-debug unit tests pass in CI on the corrected commit: [Android CI run 50633121546](https://github.com/binesheb/noop/actions/runs/50633121546).
- [x] Source Hygiene and i18n Coverage pass on the corrected commit: [Source Hygiene run 50633121523](https://github.com/binesheb/noop/actions/runs/50633121523), [i18n Coverage run 50633121571](https://github.com/binesheb/noop/actions/runs/50633121571).
- [x] iOS simulator build passes: [App build run 50633121494](https://github.com/binesheb/noop/actions/runs/50633121494).
- [x] Final code diff reviewed: exactly four intended importer/source and unit-test files changed from the pre-change snapshot.
- [ ] macOS app build/test leg completes successfully (still running in the same App build run).

## Current disposition

**Importer verification passed on Swift and Android; macOS app integration test remains in progress.** Keep the item in Verification until the macOS leg finishes. If it passes, mark Verified in fork; if it fails, fix and rerun before moving to PR #2997.


## CI failure and remediation record

- The first `Swift Packages CI` run on commit [`467ae89`](https://github.com/binesheb/noop/commit/467ae8957c7b7ca52cc8f601cf4eddcf08089f52) failed while compiling `WearableExportImporterTests.swift`. The failure was caused by an editing script replacing every test-file line containing the token `foo`, which unintentionally altered an existing unrelated fixture. This was an implementation-editing error, not evidence of a defect in the importer fallback.
- Recovery: restored both importer test files from the pre-change main snapshot (`7036c51`), appended the two new regression tests at the class end, corrected the Swift/Kotlin JSON literal syntax, and trimmed trailing whitespace.
- Recovery commits: [`82f1d7b`](https://github.com/binesheb/noop/commit/82f1d7b2621b151b535b0dc85a7005fd7a39e5d0) and [`d7d2e1d`](https://github.com/binesheb/noop/commit/d7d2e1dc879a12ab9d70fead506da22516e3de7f).
- Source Hygiene passed on the corrected commit: [run 50633121523](https://github.com/binesheb/noop/actions/runs/50633121523).
- Corrected verification is running on commit `d7d2e1d`: [Swift Packages CI](https://github.com/binesheb/noop/actions/runs/50633121566), [Android CI](https://github.com/binesheb/noop/actions/runs/50633121546), and [macOS/iOS app build](https://github.com/binesheb/noop/actions/runs/50633121494). All relevant runs subsequently completed successfully; see the acceptance criteria and current disposition above.
