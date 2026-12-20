# Upstream bug triage — historical offload and live-data stalls

**Source:** [ryanbr/noop](https://github.com/ryanbr/noop)  
**Snapshot:** 2026-12-20  
**Status:** Triage only — neither issue is mapped to a confirmed fix yet.

## Side-by-side issue comparison

| Field | [Issue #2995](https://github.com/ryanbr/noop/issues/2995) | [Issue #2991](https://github.com/ryanbr/noop/issues/2991) |
|---|---|---|
| Platform | iOS 18.6 | macOS 27.2.1 |
| Reported app | 12.0.0 | 12.0.0 and 12.1.0 Staging (198) |
| Device | WHOOP 5.0 | WHOOP 4.0, firmware 41.17.6.0 |
| Live HR | Continues working | Stops intermittently despite “Active · Live” |
| Historical transfer | `puffin` stalls after about 60 seconds; `rows=0` | `SEND_HISTORICAL_DATA` remains pending; idle timeout, `rows=0` |
| BLE signal | RSSI reported degrading from roughly -67/-72 to -86/-91 dBm | Strong RSSI reported around -53 dBm |
| Clock / R-R | R-R intervals drop to zero after the reported time | Repeated GET_CLOCK correlation failures |
| Other observations | Background tasks will not register because of sideloaded bundle-ID mismatch; profile/device-ID mismatch is suspected | Bonding succeeds; GET_DATA_RANGE is valid; repeated automatic disconnect/reconnect |
| Recovery | No confirmed recovery described | Strap reboot through official app and re-pairing temporarily recovered about 207,842 rows; issue returned later |
| Evidence | Strap log attached to the upstream issue; not yet independently replayed | Diagnostic ZIP path is reported, but not attached as a public downloadable file in the issue body |
| Directly linked PR | None | None |

## Issue #2995 — iOS WHOOP 5.0 offload stalls

### Facts from the report

- Live heart-rate streaming works normally.
- Two historical `puffin` attempts end with `reason=timeout` and `stalled (idle timeout, rows=0)`.
- The report says daily/sleep/recovery summaries appear under one profile/device identity while historical samples are not saved under the strap identity.
- RSSI degrades over the reported session and R-R intervals become zero.
- Diagnostic output says background tasks will not register because of a sideloaded bundle-identifier mismatch.
- The reporter says the failure occurs while manually running the backfill in the foreground.

### Competing hypotheses — not conclusions

1. **BLE/session quality:** RSSI degradation may interrupt the historical stream even while live HR continues.
2. **Offload queue/state:** a stale queue, retry state or acknowledgement path may stop the transfer before any rows are banked.
3. **Device/profile identity:** summaries and samples may be attributed to different device identities, making successfully received rows appear missing.
4. **Background scheduling:** the bundle-ID warning may prevent background task registration, but by itself does not explain a foreground manual transfer timing out.
5. **Interaction between the above:** the profile mismatch or degraded connection may leave the offload session in a state that does not recover on the next attempt.

### Candidate PR comparison

[PR #2946](https://github.com/ryanbr/noop/pull/2946) fixes an iOS log-parsing CPU hotspot during history drain and hands a still-running background scan to a targeted reconnect. It may improve background reliability, but the reported #2995 failure is a foreground/manual `rows=0` timeout. **Do not treat #2946 as the fix without reproducing the same path.**

### Required investigation

- Inspect the attached strap log and reconstruct the complete command/response/ack sequence for both `puffin` attempts.
- Determine whether rows are received but attributed to the wrong device/profile, or whether no records arrive at all.
- Check BLE connection state, RSSI, R-R frames, sequence numbers, offload timeout and retry/backoff state together.
- Verify that foreground manual backfill does not depend on background-task registration.
- Reproduce with the same iOS/strap combination and a known-good sideload configuration.

## Issue #2991 — macOS WHOOP 4.0 sync stops after reconnect

### Facts from the report

- Successful encrypted Bluetooth bonding and strong signal are reported.
- GET_DATA_RANGE returns valid data, but GET_CLOCK correlation repeatedly fails.
- Historical transfer stays pending and ends with an idle timeout and zero rows.
- The UI can show “Active · Live” while no new HR/RR data is being received.
- The strap continues recording internally; rebooting it and re-pairing temporarily recovered a large backlog.
- The failure recurs after subsequent reconnections.

### Candidate PR comparison

[PR #2919](https://github.com/ryanbr/noop/pull/2919) adds a macOS App Nap exemption while a strap link is active, using an activity option that still permits system sleep. This could explain delayed timers or stalled history processing when the app is napped, but the issue report does not establish whether the window was hidden or App Nap was active. It also does not directly explain repeated GET_CLOCK correlation failures.

PR #2946 is iOS-only and should not be treated as a direct fix for this macOS issue.

### Required investigation

- Obtain and inspect the diagnostic ZIP for a failed and a successful session from the same hardware/firmware.
- Determine whether App Nap/background state correlates with the stall.
- Trace GET_CLOCK request, response, clock-correlation parser and the state used to decide whether a strap is live.
- Verify the historical-transfer acknowledgement path after reconnect and confirm that the backfill queue is re-armed.
- Reproduce multiple disconnect/reconnect cycles without rebooting the strap; assert live data resumes and historical rows are banked.

## Prioritization and acceptance criteria

| Issue | Priority | First engineering action | Acceptance criteria |
|---|---|---|---|
| #2995 | High — data offload failure | Inspect attached log and instrument/replay foreground offload state before porting any PR. | Foreground offload completes and banks rows; no false “live” or wrong-device attribution; retry recovers after timeout; background-task registration is not a prerequisite for manual transfer. |
| #2991 | High — repeated reconnect/data-loss risk | Obtain the diagnostic ZIP and trace GET_CLOCK plus backfill state across reconnect. | Live HR/RR resumes after reconnect; GET_CLOCK correlation is valid; historical backlog drains; no repeated disconnect loop; App Nap behaviour is tested separately. |

**No root cause is assigned yet.** The PR references above are symptom-based leads only. Keep both issues open until logs and regression tests establish the fix.
