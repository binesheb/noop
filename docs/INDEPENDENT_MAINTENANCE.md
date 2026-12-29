# Independent maintenance of NOOP

This repository is an independently maintained distribution of [NOOP](https://github.com/ryanbr/noop), maintained at [binesheb/noop](https://github.com/binesheb/noop).

## Relationship to upstream

- The upstream project and its original ownership remain with the upstream maintainers.
- This repository is a fork, not a successor by transfer, and does not speak for the upstream project.
- The initial independent distribution was based on the upstream `main` snapshot at commit `2a1de7609843b095505274ad6fc811757210be80`.
- The independent distribution retains upstream application behavior and attribution unless a change is explicitly documented in this repository.
- All original copyright, attribution, trademark, disclaimer, and license notices must remain intact. Contributions and distribution must comply with [LICENSE](../LICENSE).
- Fork-specific changes must be narrowly scoped, tested on the affected platforms, and documented in release notes.

## Independent update infrastructure

- macOS, iOS and Android in-app release checks use the public GitHub Releases endpoint for `binesheb/noop`.
- The AltStore / SideStore source is hosted at `https://raw.githubusercontent.com/binesheb/noop/main/altstore-source.json`.
- The fork's release workflow updates the versioned changelog and the AltStore manifest as part of publishing.
- Historical AltStore entries may continue to link to upstream release assets where those versions were originally distributed by upstream. New fork releases must link to this repository.
- The update check reads public release metadata only; it does not upload health data or app data.

## Release status and policy

As of the 2026-12-29 FR-003 release checkpoint, the latest [published fork release is v12.1.11](https://github.com/binesheb/noop/releases/tag/v12.1.11). See the [release verification record](PR-ISSUE-TRACEABILITY.md#android-v1211-release-verification--fr-003-2026-12-29) for source tag, prior test and downloaded asset evidence. The Android artifact is the fork test-signed staging package (`com.noop.whoop.staging`), not a production-signed APK. Physical-device upgrade and backup merge remain pending; Apple artifacts and device verification are separate and must never be inferred from Android publication.

Historical release v12.1.5 (2026-12-27, one-time authorization in commit `bd465b05fb8ad2d1aea1ef3c99d2d13152770977`) was Android-only; v12.1.1 (2026-12-20, commit `9dc97ae4fe1a389b3e97f2ba1a5c37b8bf31ae8e`) included Android, macOS and unsigned iOS artifacts after successful workflow jobs. They are historical, not the latest release.

## Release checklist

The repository is authoritative: [PRD](PRD.md), [feature register](FEATURE-ROADMAP.md), [implementation roadmap](IMPLEMENTATION-ROADMAP.md), [traceability ledger](PR-ISSUE-TRACEABILITY.md), [contributor register](../CONTRIBUTORS.md), versioned release notes and actual published artifacts must agree. Follow [NOOP-GOV-001–003](PRD.md#noop-r001--single-change-delivery-governance-2026-12-29). The existing Android-first guarded release policy permits Android publication without waiting for unavailable Apple runners, but never waives required Android checks or permits claiming unpublished platform artifacts. Documentation-only checkpoints do not require an application release.

1. Confirm exact latest `main` and record the single approved scope, issue and base commit. Recheck version and existing tags.
2. Update PRD, roadmaps, checklist and issue in the same change; prepare `docs/releases/vX.Y.Z.md` for the application increment with valid front matter and localized in-app title strings. Preserve prior release notes and versions.
3. Use the existing guarded **Release build (fork)** workflow (main push selects checked-in release notes or authorized manual dispatch) and verify intended version and generated changelogs across platform version constants.
4. Run exact-candidate required Android, Tools, parity, hygiene, localization and relevant security checks; resolve actual failures without weakening guards.
5. Verify Android signed staging APK package/version/certificate, downloaded SHA-256, source tag and immutable published asset. Confirm the release is not a prerelease. Verify macOS/iOS/AltStore jobs and artifacts separately when published; never claim absent artifacts or update an Apple manifest to a missing IPA. Apple release limits must be recorded.
6. Confirm release metadata, notes, changelogs, source tag and actual assets agree; preserve previous artifacts. Record release URL, download, digest, commit, checks and limitations in the traceability ledger and PRD/release record.
7. Smoke-test installation and update discovery on appropriate hardware before describing a platform as device-verified. Back up iOS app data before replacing an existing production-bundle installation. Do not treat publication as physical-device confirmation.

## Maintenance principles

- Preserve attribution and upstream license obligations.
- Track upstream changes and review them before selectively integrating them; do not blindly merge.
- Keep fork-specific changes isolated, documented and covered by regression tests.
- Keep update endpoints, download URLs, release notes and AltStore metadata within the independent repository.
- Treat CI success as source-level evidence only. It does not prove that a release asset installs or works on physical hardware.
- Do not claim signing, notarization, reproducible builds, artifact provenance or device testing unless the corresponding evidence exists.

## Collaboration

Contributions are welcome through issues and pull requests in this repository. Coordinate changes with upstream where appropriate, preserve contributor credits, and avoid presenting this fork's roadmap or decisions as upstream decisions.

## Project links

- Independent repository and releases: https://github.com/binesheb/noop
- Upstream project: https://github.com/ryanbr/noop
- Upstream community: https://www.reddit.com/r/NoopBand/

### Android v12.1.11 release verification — FR-003 (2026-12-29)

- [Stable release v12.1.11](https://github.com/binesheb/noop/releases/tag/v12.1.11), source/tag `ec8c6ed0cf38f56649bf172f8bc247d691504661`; [Android APK](https://github.com/binesheb/noop/releases/download/v12.1.11/NOOP-android-v12.1.11.apk), 22,685,714 bytes.
- [Guarded release workflow](https://github.com/binesheb/noop/actions/runs/52491076284): Android unit tests and signed release build passed; signature/identity job 162389708955 verified package `com.noop.whoop.staging`, versionName `12.1.11-staging`, versionCode 569, certificate SHA-256 `4511d9037513f582e52a82ac03d8f928655d29e86a21245dce59a133a2fee3ab`. Fork test signing, not production signing.
- Publish job 162397326041 downloaded and verified APK bytes, confirmed stable tag/source; SHA-256 `d23792cc55b2cc5fcc4b011836a08003d99c7bbee9a9266ec4c2de34c04e9e23`, matches public asset metadata.
- Original candidate CodeQL all four languages passed. Release-preparation commit `3012832fb4371c82525244460279e396c5004ded` also passed hygiene, i18n, Linux Tools and Java/Kotlin, Python and Actions CodeQL; Swift was cancelled on that repeat run (52491076376). Independent Apple asset run 52493572992: iOS/macOS cancelled, AltStore skipped. No new Apple artifact or device validation claimed.
- FR-003 Android implementation, CI and signed publication verified. Owner must first install v12.1.11 via the old update path; physical upgrade/data retention, permission/cancellation/restart and subsequent native in-app upgrade on a newer compatible release remain pending. Issue #54 stays open for hardware evidence. The scheduled follow-up's earlier HOLD reflected missing retrieval evidence, not failed Android publication; this exact workflow and public metadata verification supersede it. Next FR-004 requires separate exact-main approval; no app changes or version bump in this evidence-only checkpoint.

### FR-003 owner installation confirmation — 2026-12-29

Owner reports "Installed successfully" for the published Android v12.1.11 staging APK. Physical installation is owner-confirmed; actual in-app download/installer handoff from v12.1.11 to a later compatible release, data/settings retention and permission, cancellation and lifecycle scenarios remain unconfirmed. Keep #54 open for these tests. This is an evidence-only checkpoint; no application code, version, or release changes. FR-004 remains a separate approval and implementation.
