# Upstream PR #2999 review — device-aware battery alerts

**Upstream PR:** [ryanbr/noop#2999](https://github.com/ryanbr/noop/pull/2999)  
**Title:** `fix(battery): name the active device in battery alerts`  
**Author:** @coder-kuttappan  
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
- The PR has no comments, review submissions or inline threads in the inspected API response.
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
