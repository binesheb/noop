# Upstream PR #2997 review — iOS release and signing instructions

**Upstream PR:** [ryanbr/noop#2997](https://github.com/ryanbr/noop/pull/2997)  
**Title:** `Document the iOS release filename and how to verify signing renewal`  
**Author:** @yemcharlapavankalyan  
**Classification:** Documentation  
**Diff:** 2 files, 29 additions, 22 deletions  
**Related issue:** none identified in the PR body.

## Problem

The upstream README and iOS installation guide use a release filename that does not match the actual IPA asset. The guide also implies that keeping the sideloader installed guarantees automatic signing renewal. The PR corrects the filename and explains the difference between installing a new app version and renewing the signing profile of the already-installed app.

## Upstream change review

- Corrects the iOS IPA filename in `README.md` and `docs/IOS.md`.
- Explains that adding the source lets users find new versions; it does not mean an app update and a signing refresh are the same operation.
- Warns that free provisioning expires after seven days and that background refresh can fail.
- Documents different refresh requirements for AltStore Classic and SideStore.
- Advises keeping NOOP installed if refresh fails because deleting it can erase local history.
- No comments, review submissions, or inline review threads were returned for the PR.
- The PR description reports a comparison against the v12.0.0 release asset and SHA-256; this is author-reported evidence.

## Applicability to binesheb/noop

Verified our current v12.1.3 release through the GitHub Releases API:

- Actual IPA asset: `NOOP-ios-unsigned-v12.1.3.ipa`.
- Our README already uses the fork's correct pattern: `NOOP-ios-unsigned-vX.Y.Z.ipa`.
- Our `docs/IOS.md` still says `NOOP-v<version>-ios.ipa`, so the installation guide is stale.
- Our README currently describes the source as providing “one-tap install + auto-updates”; this overstates the guarantee and should be changed to say that the source helps users find new versions.
- Our iOS guide still implies automatic renewal. It should explain that the free signing window is seven days and that users must verify renewal in the sideloader.
- **Fork-specific warning to preserve:** our staging/unsigned IPA uses the production bundle ID; installing it replaces an existing official NOOP app and shares its local data. Users must back up before installing. The upstream PR does not cover this fork-specific behaviour.
- Keep all links pointing to `binesheb/noop`, not `ryanbr/noop`.

## Proposed implementation scope

1. Correct the filename in `docs/IOS.md`.
2. Replace guaranteed auto-update/auto-renew language with accurate update-versus-signing-refresh guidance.
3. Document the seven-day free-signing window and the need to verify remaining time in My Apps.
4. Preserve the AltStore Classic / SideStore distinction, but re-check instructions against their current official docs before copying.
5. Preserve the fork's production-bundle-ID and local-data warning.
6. Keep README and iOS guide consistent with the actual v12.1.3 release asset.

## Acceptance criteria

- [x] Actual v12.1.3 IPA asset filename independently verified.
- [x] README and iOS guide compared against upstream PR.
- [x] Fork-specific installation/data warning identified and protected from accidental removal.
- [ ] Corrected README and iOS guide committed to fork main.
- [ ] All relative links and release asset references checked.
- [ ] Documentation/source-hygiene CI passes.

**Disposition:** **Next candidate, not yet implemented.** Wait for PR #2992's importer CI to complete before beginning this item.


## Official sideloader documentation cross-check (2026-12-20)

The operational guidance in the proposed rewrite was checked against the sideloaders' current documentation:

- **AltStore Classic:** [AltServer requirements](https://faq.altstore.io/altstore-classic/altserver) say AltServer must be running on the same Wi-Fi network or the device connected by USB. AltStore attempts background refresh during the week, but that depends on AltServer being available. [AltStore's My Apps guide](https://faq.altstore.io/altstore-classic/your-altstore) confirms a seven-day expiry and manual refresh is available.
- **SideStore:** [Prerequisites](https://docs.sidestore.io/docs/installation/prerequisites) say a computer is needed only for initial installation and LocalDevVPN must be connected whenever installing, updating or refreshing. [Install guide](https://docs.sidestore.io/docs/installation/install) describes the My Apps “7 DAYS” counter and manual refresh.
- Therefore, documentation should not promise that the NOOP source itself updates the installed app or that signing refresh is guaranteed. It should distinguish finding/installing a new NOOP release from refreshing the existing app's provisioning profile.


## Implementation in binesheb/noop

Committed directly to `main` in [`7d39099`](https://github.com/binesheb/noop/commit/7d39099d07e6bdec903e81ab0540b11a0bb9d497).

Files changed:
- `README.md`: removed the “one-tap install + auto-updates” promise; it now says the source lets users browse/find releases and preserves the production-bundle-ID warning.
- `docs/IOS.md`: corrected the release filename to `NOOP-ios-unsigned-v<version>.ipa`; clarified computer-based first-time setup, personal Apple Account signing and seven-day expiry; distinguished installing a new app release from refreshing the current signing profile; documented AltStore Classic's AltServer reachability and SideStore's LocalDevVPN/Wi-Fi requirements; added the production-bundle-ID/data-sharing warning.
- Preserved the existing fork source URL and the warning to back up before installing over an official NOOP app.

### Verification

- [x] README iOS release row checked.
- [x] No stale `NOOP-v<version>-ios.ipa` filename remains in `docs/IOS.md`.
- [x] No claim that the source automatically installs app updates or guarantees signing renewal remains in `docs/IOS.md`.
- [x] Fork-specific bundle-ID/data warning preserved.
- [x] Sideloader operational guidance cross-checked against official docs linked above.
- [x] Source Hygiene passes on the documentation commit: [run 50634386575](https://github.com/binesheb/noop/actions/runs/50634386575).
- [x] i18n Coverage passes on the documentation commit: [run 50634386578](https://github.com/binesheb/noop/actions/runs/50634386578).

**Current disposition:** **Verified in fork.** README and iOS guide are updated; Source Hygiene and i18n Coverage pass. No upstream PR was opened or merged.
