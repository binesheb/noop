# FR-021 Android backup merge: implementation contract

Refs #67, #65. Base: `2c3142cf1da427dcbbe8bbff73508cc0a0abfad8` (Room schema 43).
Both Android import routes offer a preview followed by explicit merge confirmation. This is a
release candidate under test. Historical checkpoints below describe earlier revisions.

## Root cause

The previous Android importer closed Room, replaced the live database, dropped its sidecars
and reapplied older settings. That lost newer records and left strap offload holding stale DAOs.

## Record identity

The production allowlist, `BackupMergePolicy.tables`, covers the 36 Android entities and is tested
against the shared schema oracle. Primary keys and all three natural unique secondary keys are
explicit; SQLite internal tables, Room metadata, arbitrary tables, and Apple-only tables are
excluded. Column values are compared including null and blob content; a different surrogate ID
with the same natural identity is a conflict. No raw timestamp-only deduplication and no
INSERT OR REPLACE.

| Role | Tables | Intended merge decision |
|---|---|---|
| Observation | hrSample, rrInterval, event, battery, spo2Sample, skinTempSample, stepSample, sleepStateSample, respSample, gravitySample, ppgHrSample, ppgWaveformSample, ecgWaveformSample, v18AuxSample, appleDaily, appleStepHour | Import missing exact keys; retain current conflicts; do not replace/fill fields without provenance. RR seq and ECG sequence remain key components. |
| Fuzzy observation | ouraMetSample | Existing per-device half-shorter-period twin rule; source sorted deterministically, compare incoming rows against accepted earlier rows too. |
| User records | journal, workout, sleepSession, labMarker, liveSession, coachMessage, liftExercise, liftProgram | Current wins on overlap; suppress incoming sleep/detected workout if current deletion marker overlaps; preserve edits, no bulk deletion. Workout sport is a key component. Lab markers/exercises require alternate key checks. |
| Registry and ownership | device, pairedDevice, dayOwnership | No changes to existing current ownership or pairing, no imported peripheral ID activation; identity ambiguity requires reporting, not remapping by timestamp. |
| Deletion markers | dismissedWorkout, dismissedSleep | Preserve current markers including hidden ones; import an old marker only if it does not suppress a current restored/edited session. Current undo and conflicting spans need explicit reporting. |
| Linked records | liftProgramItem, liftSession, liftSet | Resolve parent identity and matching device before insert; a collided surrogate ID cannot be used as the child's parent. Reject/report ambiguous references, never orphan a set. |
| Derived cache | dailyMetric, metricSeries, scoreInputProvenance | Keep current observations/derived results; distinguish imported-only inputs from computed caches. Recompute affected periods through existing analytics; do not blindly copy a score and its provenance independently. |

## Android merge and recovery

1. Stage the selected SQLite or ZIP payload privately, enforce size and disk limits, check origin,
   supported schema objects and integrity, then run Room migrations on the private copy. Discard
   archived settings. Apple GRDB databases remain unsupported.
2. Count source rows and run the same writer used by Apply. Preview always rolls the transaction
   back before asking for consent. Show inserted, duplicate, conflicting and deferred row counts.
   Defer unfinished live sessions, computed series and provenance. Historical pairings are archived
   without peripheral identifiers. Current preferences and connections remain in place.
3. Recheck the extracted database digest, checkpoint the live WAL and acquire the Room writer lock.
   Stop if another commit has populated the WAL. Sync and check the safety copy before renaming
   it to `noBackupFilesDir/before-merge.sqlite`. This private snapshot is replaced on the next
   snapshot attempt that passes verification. It is not an automatic rollback over newer data.
4. Reclassify inside one transaction. Abort on changed counts, cancellation, failed integrity
   checks or write failures. Release the writer before normal strap writes resume. A committed
   merge leaves a private rescore marker. The app wakes the existing analysis loop and requests
   its 4,000-day history window, preserving unscored days. A later launch retries pending work.
   A crash before commit can cause a harmless extra rescore. Older raw history remains stored.
5. Verify migration, overlapping and repeated imports, linked conflicts, tombstones, current
   preferences, concurrent writes, process interruption, low storage, CI and signed APK before
   release. Owner hardware validation is tracked separately. No Apple verification is claimed.

## Evidence at this checkpoint

All 60 fork PRs and seven standalone issues were re-enumerated; two open PRs (#57 stale notes and
#60 diagnostics) are unrelated and not to be merged. Open issues #54, #65–68 remain tracked; #67 is
the active P0, #65 contributes shared progress. #64 is the owner-confirmed size-only repair.
This is inventory reconciliation and focused source inspection, not a completed technical review
of every historical/upstream PR. The local environment has no Kotlin compiler or Android SDK;
the exact 36-table registry was compared to the schema oracle with Python, and JVM/JDBC tests are
provided but not yet run.

The next implementation slice adds a streaming exact-key observation merger and a Room writer
adapter. The adapter takes a separately validated staged source and an existing Room writer
transaction; it refuses specialized roles, validates matching columns, binds values, and throws
rather than hiding insert failures. JVM/JDBC and Robolectric Room tests cover overlap, idempotence,
and rollback on cancellation. Independent Python/SQLite identity/preservation smoke check passed;
the Kotlin and Room tests still require CI. The latest draft connects the observation adapter to the import preview.


## Preview and parity correction

Exact head `c6504f1a53a85105a50582c4529589e19f942410` stages and migrates the chosen backup, runs the observation merge in a Room writer transaction, and deliberately rolls back the successful simulation. Both Android import routes display the observation counts and number of deferred rows; no merge is applied. Full role-specific preview, persistent safety snapshot and apply are still release blockers.

On that head both Linux Tools jobs (161608400243, 161608400534) eliminated the test-only-callsite failure and independently emitted identical semantic authority. Only the stale compact authority assertion failed. Refresh those exact hashes, record 16 precise Android-specific declaration dispositions, and retain all original finding baselines and ratchet checks. The four preview labels are translated for every existing Android locale; fresh CI is required. No Apple implementation, physical backup replay or APK publication is claimed.

## Exact-head verification and multi-device regression

At head `96a288f5a4d9589232248da7226519a74b80aae0`, Android CI (52259581736), parity (52259581831), source hygiene (52259581710), localization (52259581764), and Tools Python (52259581729) succeeded. CodeQL run 52259581641 reports failure at workflow level: Java/Kotlin job 161609862108, Python 161609862532 and Actions 161609862671 succeeded; Swift 161609862559 was cancelled. This does not establish Apple verification.

Commit `d584b6f710654baa6fbd6a40592756b4b9fadbab` adds a Room regression for equal timestamps across distinct device identities, duplicate/conflict classification and repeat-preview rollback. Exact-head workflow snapshot:

- Android CI (52301662370): in_progress, no conclusion yet.
- Source Hygiene (52301662504): completed, success.
- CodeQL Advanced (52301662353): queued, no conclusion yet.
- i18n Coverage (52301662445): completed, success.
- Tools Python CI (52301662348): completed, success.
- Parity Governance CI (52301662357): completed, success.

The test is not an implementation of multi-wearable collection (FR-022). No live merge, destructive replacement, version bump or release is authorized by this checkpoint. Full specialized-role handling, safety snapshot and apply remain blocking gates.
