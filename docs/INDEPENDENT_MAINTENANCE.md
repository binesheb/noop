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

The source currently identifies as **12.1.0**. The **12.1.1** independent-update-source patch is prepared in `docs/releases/v12.1.1.md`, but it is not a published release until the release workflow completes and all required assets are present.

Do not announce downloadable binaries until the workflow has completed successfully and the release contains the expected artifacts for each supported platform. A source snapshot or GitHub tag alone is not a tested binary release.

## Release checklist

1. Confirm `main` is the intended source snapshot and record its commit.
2. Confirm Android `versionName` and Apple `MARKETING_VERSION` agree.
3. Prepare `docs/releases/vX.Y.Z.md` with valid YAML front matter and localized in-app title strings.
4. Run **Actions → Release build (fork)** on `main`, selecting the intended bump. For the prepared 12.1.1 patch, select `patch` and leave the explicit version blank.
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
