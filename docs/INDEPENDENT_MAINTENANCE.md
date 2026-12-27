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

As verified on 2026-12-27, the latest [published fork release is v12.1.5](https://github.com/binesheb/noop/releases/tag/v12.1.5). Android `versionName` and Apple `MARKETING_VERSION` both identify as 12.1.5. Publication is Android-only under the one-time authorization recorded in commit `bd465b05fb8ad2d1aea1ef3c99d2d13152770977`: the sole asset is `NOOP-android-v12.1.5.apk`, a fork test-signed staging package (`com.noop.whoop.staging`), not a production-signed APK. Apple builds and physical-device validation remain pending; the AltStore source was unchanged. This exception does not waive future release gates.

Historical release v12.1.1 (2026-12-20, commit `9dc97ae4fe1a389b3e97f2ba1a5c37b8bf31ae8e`) included Android, macOS and unsigned iOS artifacts after successful workflow jobs.

These are CI-built release artifacts, not yet verified on physical devices. Do not describe installation, runtime behavior, signing, notarization or update discovery as device-verified until the corresponding smoke tests have been completed.

## Release checklist

The repository is the authoritative record: [PRD](PRD.md), [implementation roadmap and pending checklist](IMPLEMENTATION-ROADMAP.md), [contributor register](../CONTRIBUTORS.md), versioned release notes and actual published artifacts must agree. Record exact release SHA, evidence and explicit exceptions; acknowledge verified contributors before publication. Source version alone does not prove binary availability.

1. Confirm `main` is the intended source snapshot and record its commit.
2. Confirm Android `versionName` and Apple `MARKETING_VERSION` agree.
3. Prepare `docs/releases/vX.Y.Z.md` with valid YAML front matter and localized in-app title strings.
4. Run **Actions → Release build (fork)** on `main`, selecting the intended bump or explicit version.
5. Confirm the bump job generated the changelog in both platform source files and updated both app version constants.
6. Verify the Android, macOS, iOS and AltStore jobs. A missing IPA, missing manifest update or failed manifest push is a release failure.
7. Verify the published release is not a prerelease and contains:
   - `NOOP-android-vX.Y.Z.apk`
   - `NOOP-macos-vX.Y.Z.zip`
   - `NOOP-ios-unsigned-vX.Y.Z.ipa`
8. Verify the AltStore source points to the fork and its newest version points to the fork's IPA asset.
9. Verify the tag, source version, release notes, changelog entries and manifest agree.
10. Smoke-test installation and update discovery on suitable hardware before describing a platform as device-verified. Back up iOS app data before replacing an existing production-bundle installation.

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
