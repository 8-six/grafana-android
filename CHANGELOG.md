# Changelog

All notable changes to Graft. Versions follow [semantic versioning](https://semver.org); the git tag
`vX.Y.Z` is the version.

## Unreleased

### Added

- Project skeleton: start screen, Material 3 theme, OkHttp client, Metro graph.
- Launcher icon with the Grafana logo and a monochrome layer for themed icons and icon packs.

### Technical

- Convention plugins, ktlint, detekt, Android Lint, dprint, shellcheck, shfmt and bats checks.
- CI on `main` and `develop`, rolling nightly prerelease from `main`, tag-driven releases with
  `Graft-<abi>-vX.Y.Z.apk` assets and `scripts/release.sh`.
