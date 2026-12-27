# NOOP — independent product requirements

This document records fork-specific product requirements; it supplements the README, docs/SCOPE.md, docs/PRIVACY_SECURITY.md and upstream feature documentation without altering upstream ownership or license.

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

## NOOP-UPD-001 — Startup update notification (approved; implementation pending)

- Check official fork release metadata on eligible app startup, respecting automatic-update preference and onboarding/terms gates. Network failure must not block startup.
- Show installed and latest compatible stable versions, release notes, Download update and Remind me later. Never offer an incompatible platform asset or force installation.
- Persist reminder dismissal until the next local calendar day across restarts; separate reminder state from network throttling and inbox deduplication.
- Preserve existing user data and package identity. No new telemetry or health-data upload. Maintain Android, iOS and macOS parity where platform installation rules permit.

### Acceptance and traceability

Follow [issue #54](https://github.com/binesheb/noop/issues/54) for implementation and test gates; see [independent maintenance](INDEPENDENT_MAINTENANCE.md), [privacy](PRIVACY_SECURITY.md) and [implementation roadmap](IMPLEMENTATION-ROADMAP.md). Do not claim delivery until implementation, platform builds and release evidence are verified.
