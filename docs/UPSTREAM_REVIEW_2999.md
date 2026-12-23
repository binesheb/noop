# Upstream PR #2999 review — device-aware battery alerts

**Upstream PR:** [ryanbr/noop#2999](https://github.com/ryanbr/noop/pull/2999)  
**Title:** `fix(battery): name the active device in battery alerts`  
**Author:** @pipiche38  
**Classification:** Bug fix  
**Diff:** 17 files, 408 additions, 19 deletions  
**Related issue:** none filed, according to the PR.

## Reported defect

Battery state is delivered through a shared live-state path for WHOOP straps, Oura rings, chest straps, Amazfit and gym devices. The notifications were all phrased as WHOOP notifications, so a non-WHOOP device could trigger misleading copy such as “Your WHOOP is at 100%.”

The PR also reports an Android defect: `lastBatteryAlertKey` was compared but not stored, causing alert-policy evaluation on every live HR update.

## Proposed behaviour

- Low, fully charged and last-seen-low alerts identify the active non-WHOOP device.
- WHOOP wording remains unchanged for WHOOP.
- Critical, predictive-runtime and bedtime alerts remain WHOOP-only because their rated-life and cutoff assumptions are WHOOP-specific.
- Android stores the last battery alert key to avoid repeated policy evaluation.

## Code and test review

- Changes are paired across Swift and Kotlin.
- Tests exercise device-name resolution for WHOOP, Oura, a nicknamed chest strap, unknown ID and empty registry.
- New localization strings are added for all shipped locales.
- At initial review the PR had no comments. On 2026-12-22 the author requested preservation of original commit and licence for ports; see the upstream discussion.
- The author reports 2,303 macOS tests with one existing `AppLanguageTests` failure, 6,753 Android tests with two existing `RecoveryDriversTest` failures, and an iOS device build passing on a test branch.
- The author explicitly says a real notification was not tested on a phone.

## Review findings / remaining questions

1. The new unit tests cover device-name resolution, but do not directly assert the actual notification title/body for WHOOP vs Oura vs generic straps.
2. Add coverage for the WHOOP-only critical/runtime/bedtime gates on both platforms.
3. Verify stale-battery notification wording uses the correct last-known device and cannot misattribute a stale reading after switching active devices.
4. Confirm all battery-notification call sites pass the correct device identity and no call site silently falls back to WHOOP wording for a non-WHOOP.
5. Verify localization placeholders and escaped percent signs across Android XML and Apple string catalogs.
6. Reproduce at least one low/full notification on an actual non-WHOOP device before calling the user-facing behaviour verified.

## Disposition

**In review; not ready to implement yet.** Good cross-platform bug fix candidate, but notification-path tests and device verification should be strengthened before porting. Consider it after PR #2992 and the smaller iOS documentation correction in PR #2997.


## 2026-12-23 independent implementation checkpoint

- Original contribution: [pipiche38 / d6923ce](https://github.com/ryanbr/noop/commit/d6923ce0d52807826f248c2cd6119abe128dab20). Source commit is one commit ahead of the common ancestor and the fork is 100 commits ahead on its own history. Do not mark the original commit merged unless its entire change is integrated; preserve author and licence if merging it.
- **NOOP-2999-A (medium):** redundant Android evaluation is independently reproducible by source inspection: lastBatteryAlertKey is compared but never assigned. Replace with a deterministic gate over selected device ID, percent, charging, and WHOOP classification, with a bounded 60-second refresh and reset on disabled/absent readings. Persisted crossing policy remains untouched. Gate runtime and bedtime evaluation to WHOOP selection and key it by device/reading; reset when disabled or absent. Critical gating follows WHOOP selection. Test unchanged ticks, charging/percent/device transitions, permission retry interval, opt-out/null and clock reset. Status: VERIFIED (automated scope; physical device delivery not verified). No original PR commit imported; this is a narrower independent fix, with upstream credit.
- **NOOP-2999-B (medium):** device-name copy and stale-reading attribution remain OPEN. The Android BLE field can retain a previous source's charge; the Oura coordinator separately mirrors its own charge, and external battery callbacks currently lack owner identity. Apple stale lookup is asynchronous. A correct port must prove the reading owner, avoid attributing cached samples to a newly selected device, key persisted latches to the correct device, verify translated notification titles/bodies, and test both platform paths. Do not ship misleading names. Physical non-WHOOP notification validation remains required.
- Residual risk: basic existing low/full text remains unchanged; existing global persisted latches remain shared. WHOOP classification is a selected-source flag, not a sample-provenance guarantee. New gate tests are pure JVM tests, not notification delivery tests. No upstream mutation.

### Verification evidence

- Implementation: [4b2fa06](https://github.com/binesheb/noop/commit/4b2fa06e85f9999c98ce7d6fb379f1b3bfffee9d).
- [Android CI](https://github.com/binesheb/noop/actions/runs/51344852243): assembleFullDebug, testFullDebugUnitTest and APK upload all passed, including the new evaluation-gate tests. [Tools Python CI](https://github.com/binesheb/noop/actions/runs/51344852311): both 3.11 and 3.12 passed. [Source Hygiene](https://github.com/binesheb/noop/actions/runs/51344852538) and [i18n](https://github.com/binesheb/noop/actions/runs/51344852400) passed.
- APK artifact 17666039953, verified ZIP and APK v2 signature/content digest; SHA-256 `3776ba684ae8b95ccc55960536e7b2f9d20a0e7fb505104bc01a994dd82fc89b`; debug signer SHA-256 matches the prior tested APK (`4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`). No physical install or notification delivery asserted for this build; no new public release.
- Reviewer: independent fork maintenance, 2026-12-23. NOOP-2999-A verified in automated scope only; NOOP-2999-B remains OPEN with source-ownership and translation/device acceptance gates above.
