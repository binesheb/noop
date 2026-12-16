# Independent maintenance of NOOP

This repository is an independently maintained distribution of [NOOP](https://github.com/ryanbr/noop), maintained at [binesheb/noop](https://github.com/binesheb/noop).

## Relationship to upstream

- The upstream project and its original ownership remain with the upstream maintainers.
- This repository is a fork, not a successor by transfer, and does not speak for the upstream project.
- The first independent release is based on the upstream `main` snapshot at commit `2a1de7609843b095505274ad6fc811757210be80`.
- The application source, product behavior, design, platform implementations, and existing attribution are retained as supplied by upstream. No product-code changes are included in the initial distribution.
- All original copyright, attribution, trademark, disclaimer, and license notices must remain intact. Contributions and distribution must comply with [LICENSE](../LICENSE).

## Initial distribution

The initial independent distribution uses the source tree's existing version, **12.1.0**. It is not represented as a new upstream release or as an endorsement by the original maintainers.

Release assets must be produced by the repository's `Release build (fork)` GitHub Actions workflow. That workflow is responsible for building the platform packages, attaching them to the fork's GitHub Release, and publishing the AltStore manifest when its workflow jobs complete.

Do not announce downloadable binaries until the workflow has completed successfully and the release contains the expected artifacts for each supported platform. A source snapshot or GitHub tag alone is not a tested binary release.

## Release checklist

1. Confirm `main` is the intended upstream snapshot and record its commit.
2. Review the version in `project.yml` and `android/app/build.gradle.kts`; they must agree.
3. Prepare `docs/releases/vX.Y.Z.md` before dispatching the release workflow.
4. Run **Actions → Release build (fork)** with the intended version. For the initial 12.1.0 distribution, select `none` and set the explicit version to `12.1.0`.
5. Verify the workflow's bump, Android, macOS, iOS, and AltStore jobs; do not treat a partially successful run as a release.
6. Verify the published release is not a prerelease and contains the expected platform assets and checksums where supplied.
7. Install and smoke-test each platform package on suitable hardware before describing it as verified.
8. Keep release notes, source version, tag, assets, and AltStore manifest aligned.

## Collaboration

Contributions are welcome through issues and pull requests in this repository. Coordinate changes with upstream where appropriate, preserve contributor credits, and avoid presenting this fork's roadmap or decisions as upstream decisions.

## Project links

- Independent repository and releases: https://github.com/binesheb/noop
- Upstream project: https://github.com/ryanbr/noop
- Upstream community: https://www.reddit.com/r/NoopBand/
