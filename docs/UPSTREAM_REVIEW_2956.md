# Upstream #2956 / #2955 — Android uninstall warning

- Source: [PR #2956](https://github.com/ryanbr/noop/pull/2956), [issue #2955](https://github.com/ryanbr/noop/issues/2955), by @eabdenna. Credit retained; no upstream changes made.
- Stable IDs: PR-02956 / ISSUE-02955; roadmap R-005, R-008.
- Priority: high documentation correction (potential irreversible loss of a user's only local database); scope README only. Owner unassigned. No dependency on other PRs. No BLE, scoring, schema, build or UI changes.
- Evidence: README Download's prior wording said uninstalling was safe while explicitly acknowledging a fresh database. Current Android manifest declares `android:allowBackup="false"`. FAQ heading “Does my data ever leave my device?” documents `.noopbak` as a whole-local-database copy. Upstream patch changes one README bullet; discussion supports distinguishing in-place updates from reinstallation.
- Remediation: warn that uninstall clears local data; recommend saving an accessible backup outside the app before uninstalling; distinguish a compatible same-signature update in place. Do not promise cloud recovery or automatic restoration.
- Acceptance, independently checked 2026-12-23: previous reassurance removed; README replacement explicitly warns of local loss and no cloud restore; relative FAQ link resolves to existing heading; manifest agrees; unrelated README content remains unchanged. Documentation review only; no new app binary or actual restore test required for this change.
- Status: VERIFIED (documentation scope). Residual risk: backup creation/restoration and APK signature compatibility still need ordinary device/release verification; a backup must remain accessible outside the application. Upstream issue remains open; this fork does not close it.
