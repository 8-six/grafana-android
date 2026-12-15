# Graft

A native Android client for [Grafana](https://grafana.com), built with Kotlin, Jetpack Compose and
Material 3. Grafana is a trademark of Grafana Labs; this project is not affiliated with it.

Status: skeleton. The app opens a start screen; Grafana features are still to come.

## Download

- Stable: [Releases](https://github.com/8-six/grafana-android/releases/latest). Pick
  `Graft-arm64-v8a-vX.Y.Z.apk` for most phones, or `Graft-vX.Y.Z.apk` (universal) when unsure.
- Nightly: the
  [`nightly` prerelease](https://github.com/8-six/grafana-android/releases/tag/nightly), built from
  every push to `main`. It installs beside the stable app as Graft Nightly.

## Build

JDK 21 and the Android SDK (platform 37.1) are needed.

```bash
./gradlew :app:assembleDebug
```

Contributor and agent rules, branches and the release process are in [AGENTS.md](AGENTS.md).

## License

[Apache License 2.0](LICENSE).
