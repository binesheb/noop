# Upstream PR #2998 review — Oura ring bed-window fallback

**Upstream PR:** [ryanbr/noop#2998](https://github.com/ryanbr/noop/pull/2998)  
**Title:** `fix(oura): use the ring's own bed window when it sends no hypnogram`  
**Author:** @coder-kuttappan  
**Classification:** Bug fix + new feature  
**Diff:** 53 files, 1,136 additions, 25 deletions  
**Related issue:** none filed, according to the PR.

## Reported defect

The author reports Oura Gen 3 nights with heart-rate and R-R records but no hypnogram. In those cases, NOOP fell back to heart-rate-only sleep-window estimation and could start the sleep session substantially later than the ring's own bed window.

## Proposed behaviour

- Decode Oura event tag `0x76` (`bedtime_period`) as start and end ring-times.
- Reject records with the wrong payload length, empty/reversed bounds, or an end later than the record timestamp.
- Store the result as an `OURA_BED_WINDOW` event without a database migration.
- When no ring hypnogram exists, use the ring's bed window for session bounds; a real hypnogram still takes precedence.
- Keep estimated sleep stages labelled heart-rate-only. The ring's bed window is not treated as proof that the user was asleep.
- Apply a minimum 60-minute window and 50% heart-rate coverage gate; a wake heuristic marks sustained high heart rate as wake.
- Add an Oura/NOOP sleep-start-and-end setting, backup persistence, rescoring and cross-platform localization.

## Author-reported evidence (not independently reproduced)

- 348 captured `0x76` records adjacent to `0x49` summaries reportedly agree within one minute.
- A wake rule was evaluated against 63 past ring nights and roughly 24,700 minutes the ring labelled asleep.
- A replay reportedly moved one night from a heart-rate-derived 03:40–08:28 window to the ring's 23:35–08:10 window.
- Swift package tests reportedly pass for OuraProtocol, WhoopStore and StrandAnalytics.
- The author reports 2,303 macOS tests with one `AppLanguageTests` failure, 6,764 Android tests with two `RecoveryDriversTest` failures, and an iOS build passing.
- The author explicitly says no live night on a phone with this build and no Android device test were performed.

## Review findings / remaining questions

1. This is a protocol-sensitive change. Independently inspect the raw `0x76` records and the paired `0x49` samples before treating the tag layout and tick rate as established.
2. Confirm ring-time anchoring and conversion around midnight, clock corrections, daylight-saving transitions and malformed/out-of-order records.
3. Validate the 60-minute / 50%-HR gates and wake heuristic against representative nights; ensure the heuristic never converts time-in-bed into asserted sleep.
4. Review session deduplication, previous-night hypnogram ownership, rescoring side effects and backup migration/round-trip behaviour.
5. Verify Swift/Kotlin parity and the parity ledger for every new event, setting and scoring path.
6. Require at least one live Oura phone capture with a missing hypnogram before enabling this path by default.

## Disposition

**Hold — high-complexity protocol and sleep-scoring change.** The reported evidence is promising, but it remains author-reported and has not been independently reproduced. Do not port until protocol evidence, data provenance, parity and live-device behaviour are independently verified.
