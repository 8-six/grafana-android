# Graft: agent and contributor rules

Graft is a native Android client for [Grafana](https://grafana.com) servers. Grafana is a trademark
of Grafana Labs; Graft is not affiliated with it. The repository is `8-six/grafana-android`; the
application id is `io.github.eightsix.graft`. `CLAUDE.md` is a symlink to this file. Edit this file
only.

The project is a skeleton: one start screen, the build, the rules and the release pipeline. Every
Grafana feature (servers, dashboards, explore, alerting) is still to come.

## Stack

| Area     | Choice                                                                                                                             |
| -------- | ---------------------------------------------------------------------------------------------------------------------------------- |
| Language | Kotlin 2.5 (K2), JDK 21 toolchain, Java 17 bytecode                                                                                |
| Build    | Gradle 9.9 wrapper, AGP 9.5 with built-in Kotlin, convention plugins in `build-logic`, version catalog `gradle/libs.versions.toml` |
| UI       | Jetpack Compose, Material 3, Navigation 3                                                                                          |
| DI       | Metro (compiler plugin)                                                                                                            |
| State    | AndroidX ViewModel, `StateFlow`, unidirectional data flow                                                                          |
| Tests    | JUnit Jupiter, Robolectric, Compose UI test, Roborazzi, Macrobenchmark                                                             |
| Quality  | ktlint (standard rules), detekt (strict, compose-rules), Android Lint (compose lint checks), dprint, shellcheck, shfmt, bats       |
| SDK      | minSdk 29, compileSdk 37 (minor 1), targetSdk 37                                                                                   |

Never use KSP or kapt. They slow every build. Pick libraries that work without them.

## Modules

| Path                | Gradle path          | Content                                                                |
| ------------------- | -------------------- | ---------------------------------------------------------------------- |
| `app`               | `:app`               | `App`, `MainActivity`, Metro graph, Navigation 3 display, start screen |
| `core/designsystem` | `:core:designsystem` | `GraftTheme`: dynamic color, typography, shapes                        |
| `core/network`      | `:core:network`      | OkHttp client factory and interceptors (JVM module)                    |
| `core/testing`      | `:core:testing`      | JUnit Jupiter main dispatcher extension for coroutine tests            |
| `benchmark`         | `:benchmark`         | Macrobenchmarks and the baseline profile generator (device only)       |
| `build-logic`       | included build       | Convention plugins                                                     |
| `scripts`           | none                 | `release.sh`, git hooks, and their bats tests                          |
| `.github/scripts`   | none                 | CI scripts (APK names, keystore, release notes), and their bats tests  |

Planned modules, created when they get code: `core/data`, `core/database`, `core/model`,
`feature/servers`, `feature/dashboards`, `feature/explore`, `feature/alerting`, `feature/settings`.

Rule: **add a module to `settings.gradle.kts` only when its folder has code.** An empty module still
costs configuration time in every build. Do not create empty folders for planned modules.

To add a module:

1. Create `build.gradle.kts` with one convention plugin: `graft.android.library` or
   `graft.kotlin.jvm`, plus `graft.android.compose` for Compose code.
2. Add it to `include(...)` in `settings.gradle.kts`, in alphabetical order.
3. Add its scope to `.pre-commit-config.yaml` and to the scope list in "Commits" below.
4. Update the table above in the same commit.

### Convention plugins

| Plugin                      | Applies                                                                                             |
| --------------------------- | --------------------------------------------------------------------------------------------------- |
| `graft.android.application` | AGP application, baseline profile consumer, lint, ktlint, detekt, APK size check                    |
| `graft.android.library`     | AGP library, lint, ktlint, detekt                                                                   |
| `graft.android.compose`     | Compose compiler, Compose BOM, Robolectric, Roborazzi, compose lint, compose-rules, stability check |
| `graft.android.benchmark`   | `com.android.test` module that targets `:app`, baseline profile producer                            |
| `graft.kotlin.jvm`          | Kotlin JVM, JUnit Jupiter, ktlint, detekt                                                           |

The root `build.gradle.kts` loads every Gradle plugin once (`apply false`). `build-logic` compiles
against them with `compileOnly`. Add a new Gradle plugin in both places.

## Feature module layout

Each feature module uses the same package layout. Until the first feature module exists,
`app/ui/start` is the template for a screen. Nested folders such as `feature/dashboards` become
Gradle paths such as `:feature:dashboards`.

```text
feature/<name>/src/main/kotlin/io/github/eightsix/graft/feature/<name>/
  screens/     XScreen (stateful) and XContent (stateless) for each screen
  components/  composables that the screens share
  overlays/    bottom sheets, dialogs, menus
  state/       ViewModels, UI state, events, reducers
```

## Code standards

### Kotlin style

- ktlint, `ktlint_official` code style, maximum line length 120. Run `./gradlew ktlintFormat`.
- Prefer `val`. Prefer expressions (`when`, `if`) to mutable temporaries.
- No `!!`. Handle null explicitly or use `checkNotNull` with a message.
- Kotlin warnings are errors. Do not suppress a warning without a comment that says why.
- Comments and KDoc follow the anti-slop policy below: explain why, never what.

### Naming

| Kind              | Pattern                     | Example                     |
| ----------------- | --------------------------- | --------------------------- |
| Stateful screen   | `XScreen`                   | `StartScreen`               |
| Stateless content | `XContent`                  | `StartContent`              |
| ViewModel         | `XViewModel`                | `StartViewModel`            |
| UI state          | `XUiState`                  | `StartUiState`              |
| Events            | `XEvent` (sealed interface) | `StartEvent.SectionClicked` |
| Navigation key    | `XRoute`                    | `StartRoute`                |
| Test tag          | `X_TAG` constant            | `START_LIST_TAG`            |

One top-level class per file. The file name matches the class name.

### State, UDF and ViewModels

- The UI state is one immutable `data class` per screen, annotated `@Immutable` when it holds
  collections.
- The UI sends events (`onEvent(XEvent)`). The ViewModel applies them with a pure reducer
  (`XUiState.reduce(event)`). Test the reducer with plain JUnit tests.
- The ViewModel exposes `StateFlow<XUiState>`, never a `MutableStateFlow`.
- `XScreen` reads the ViewModel with `collectAsStateWithLifecycle()` and calls `XContent(state,
  onEvent)`.
- `XContent` has no ViewModel, no flows and no side effects. Tests and previews call it directly.
- No business logic in composables. A ViewModel, use case or repository owns it.

### Compose

- Every public composable that emits UI takes `modifier: Modifier = Modifier` as its first optional
  parameter, and applies it to the root only.
- Add a `@Preview` for each `XContent`. Previews call `GraftTheme(dynamicColor = false)`.
- Screen-level composables (`*Screen`, `*Content`) take only stable parameters. CI checks this from
  the Compose compiler reports. Add a type to `config/compose-stability.conf` only when it is
  immutable.
- Touch targets are at least 48 dp. Every icon button and image has a content description, or
  `contentDescription = null` when it is decorative.
- Use Material 3 components and theme tokens. No hard-coded colors outside `core/designsystem`.
- Load the matching skill in `.agents/skills/` before you design or review UI.

### Dependency injection

- Metro. The graph is `AppGraph` in `:app`, scoped to `AppScope`.
- Constructor injection with `@Inject`. Feature modules contribute bindings with
  `@ContributesBinding(AppScope::class)` and similar annotations.
- No service locator calls inside classes. Pass dependencies through constructors.

### Database

- No database yet. When one is needed, decide the library in the pull request that adds it (no KSP
  or kapt, so not Room with KSP). Every schema change then needs a migration and a migration test.

### Secrets on the device

- Grafana API tokens and passwords MUST NOT be logged, put in a crash report, or stored in plain
  preferences. Store them with Android Keystore encryption, outside auto backup.

### Errors

- Model expected failures as values (a sealed result type or `Result`). Throw only for programmer
  errors.
- Never swallow an exception. Log it, or map it to an error state that the UI shows.
- Error messages say what failed and what the user can do.

### Coroutines

- `viewModelScope` in ViewModels. No `GlobalScope`.
- Inject dispatchers. Never hard-code `Dispatchers.IO` inside a class that tests need to control.
- Use `kotlinx-coroutines-test` (`runTest`) in tests.
- Never block the main thread. Disk and network work runs on an injected IO dispatcher.

### Strings and localization

- Every user-visible string goes in `res/values/strings.xml`. No literals in composables.
- Translators own the other locales. Do not edit them by hand.
- Use plurals and format arguments, never string concatenation.

### Accessibility

- Test with TalkBack, font scale 1.3 and 2.0, and both themes.
- Use semantic roles (`Role.Button`, `selectable`, `toggleable`) so the screen reader announces
  state.
- Contrast follows the Material 3 color roles. Do not lower it.

## Readability

Code must not be cramped. Add the blank lines that a human reader would add to separate ideas.

### Enforced by tools

| Rule                                                                          | Tool                                                                              |
| ----------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| Maximum line length 120                                                       | ktlint, `.editorconfig`                                                           |
| At most one consecutive blank line                                            | ktlint `no-consecutive-blank-lines`                                               |
| No blank line before `}`                                                      | ktlint `no-blank-line-before-rbrace`                                              |
| No blank line after `{` of a function or class body                           | ktlint `no-empty-first-line-in-method-block`, `no-empty-first-line-in-class-body` |
| JSON, YAML, TOML, Markdown layout, 2-space indent, no trailing commas in JSON | dprint                                                                            |
| Shell scripts: lint, 4-space layout                                           | shellcheck, shfmt (`-i 4`)                                                        |

### Blank line rules

No tool enforces rules 1 to 3: reviewers check them. Rule 4 comes from the standard ktlint rules,
except a blank line after `{` of a lambda, which reviewers check. Class members go in this order:
properties and `init`, secondary constructors, functions, companion object. Overloads of a function
stay next to each other.

1. A blank line before `if`, `when`, `for`, `while`, `do`, `try`, `return` and `throw` when the
   statement is not the first statement in its block.
2. A blank line after the closing `}` of a multi-line block when another statement follows in the
   same block.
3. A blank line between a group of `val`/`var` declarations and the logic that follows.
4. At most one consecutive blank line. No blank line right after `{` or right before `}`.

The rules apply to statements in function bodies, lambdas and blocks. They do not apply to class
members, to the first statement of a block, or to a one-line expression such as `if (x) return y`.
`else`, `else if`, `catch` and `finally` continue their statement: never put a blank line before
them.

Before:

```kotlin
fun healthyRatio(panels: List<Panel>): Float {

    val healthy = panels.count { it.healthy }
    val total = panels.size
    if (total == 0) {
        return 0f
    }
    panels.forEach {
        log(it)
    }
    return healthy.toFloat() / total
}
```

After:

```kotlin
fun healthyRatio(panels: List<Panel>): Float {
    val healthy = panels.count { it.healthy }
    val total = panels.size

    if (total == 0) {
        return 0f
    }

    panels.forEach {
        log(it)
    }

    return healthy.toFloat() / total
}
```

### YAML, JSON and TOML

- 2-space indent everywhere (dprint).
- YAML: a blank line between top-level keys, between jobs, and between steps. dprint keeps these
  blank lines but does not add them, so add them by hand.
- JSON: no trailing commas, 2 spaces (dprint).
- TOML: a blank line between tables. Group related keys and separate the groups with one blank line.

Before:

```yaml
on:
  push:
jobs:
  test:
    steps:
      - uses: actions/checkout@<sha> # v7.0.1
      - run: ./gradlew unitTest
```

After:

```yaml
on:
  push:

jobs:
  test:
    steps:
      - uses: actions/checkout@<sha> # v7.0.1

      - run: ./gradlew unitTest
```

### Shell scripts

Every `.sh` file follows the Bash standard: `#!/usr/bin/env bash`, `set -euo pipefail` and
`IFS=$'\n\t'`, a header comment with name, purpose and usage, `main` as the first function and `main
"$@"` as the last line, public functions before `_private` helpers (caller above callee), functions
of at most 40 lines, every variable quoted and `local`, `local` and command substitution on separate
lines, errors on stderr with what failed and what to do, no `eval`, 4-space indent. Every behavior
change has a bats test, written first. CI runs shellcheck, `shfmt -d -i 4` and bats.

## Anti-slop policy

Slop is content that looks finished but carries no information: filler comments, boilerplate docs,
speculative code, vague commit messages, inflated reports. It costs every future reader time. Remove
it on sight, in your own changes and in the code you touch.

### Code

- Write the smallest change that fully solves the task. No unrequested features, options, flags or
  abstractions "for later".
- No interface with one implementation, no wrapper that only forwards, no helper used once, unless a
  test or a module boundary needs it.
- No dead code, commented-out code, unused parameters or `TODO` without an issue link.
- No defensive checks for states that cannot happen. Fail loudly on programmer errors.
- Do not add a dependency for something a few lines of code or the standard library already do.

### Comments

- Default to no comment. Good names and small functions explain what the code does.
- A comment explains **why**: a constraint, a workaround, a non-obvious decision, a link to a bug.
  Never what the next line does, never the history of the change ("now uses", "changed to").
- No KDoc that repeats the signature (`/** The start screen. */` on `StartScreen`). Write KDoc only
  for a public API whose contract is not obvious from its name and types: units, threading,
  nullability, side effects, errors.
- No section-banner comments (`// Gradle`, `# IDE`) in config files. Blank lines group the content.
- No comment that repeats AGENTS.md. Link to the section when the rule is easy to break at that
  spot.

### Documentation and reports

- State facts. No marketing words ("robust", "seamless", "blazing fast", "powerful",
  "comprehensive").
- No filler openings or closings ("Great question", "In summary", "I hope this helps").
- Every number has a source: a command, a date and a machine. Never claim a test, a measurement or a
  speed-up that did not happen. Say what you did not verify.
- One fact in one place. Link to it instead of copying it.

### UI copy

- Short, concrete labels. No exclamation marks, emoji or decorative text in the UI.
- Error messages say what failed and what the user can do, not "Something went wrong".
- Load `.agents/skills/m3-content-design` before you write or review UI strings.

### Commits and pull requests

- The subject says what changed. No body. No "various fixes", "update files" or "WIP".
- No generated summaries that list every touched file. Reviewers read the diff.

### Review

Reviewers, human or agent, reject slop the same way they reject a bug. When you delete slop in a
file you touch, do it in a separate `style` or `refactor` commit if the change is large.

## Tests

| Kind                                   | Where                                           | Runs on                                | Example                      |
| -------------------------------------- | ----------------------------------------------- | -------------------------------------- | ---------------------------- |
| Unit (JUnit Jupiter)                   | `src/test`                                      | JVM, every push                        | `StartViewModelTest`         |
| Compose UI (Robolectric, JUnit 4 rule) | `src/test`                                      | JVM, every push                        | `StartContentTest`           |
| Screenshot (Roborazzi)                 | `src/test`, baselines in `src/test/screenshots` | JVM, every push                        | `StartContentScreenshotTest` |
| Macrobenchmark                         | `benchmark`                                     | Device, on demand and before a release | `StartupBenchmark`           |
| Shell (bats)                           | `scripts/test`, `.github/scripts/test`          | CI, every push                         | `release.bats`               |

Test pyramid: most tests are unit tests of reducers, use cases and repositories. Each `XContent`
gets UI tests for its interactions and screenshot tests for its visible states.

- JUnit Jupiter for plain tests. Robolectric and Compose UI tests use JUnit 4 rules; the vintage
  engine runs them on the JUnit Platform.
- Every unit test run compares screenshots (`roborazzi.test.verify=true`). After an intended UI
  change, record new baselines and commit them with the change: `./gradlew :app:recordRoborazziDebug
  -Proborazzi.test.verify=false -Proborazzi.test.record=true`.
- Robolectric runs SDK 36 (`src/test/resources/robolectric.properties`) until it supports 37.

## Performance

Four layers. The first two run on every push and are cheap. The last two need time or a device.

| Layer             | What                                                                                   | When                                                | Command                                                       |
| ----------------- | -------------------------------------------------------------------------------------- | --------------------------------------------------- | ------------------------------------------------------------- |
| Compose stability | Fails when a `*Screen` or `*Content` composable has an unstable parameter              | CI, every push                                      | `./gradlew checkComposeStability -Pgraft.composeReports=true` |
| APK size budget   | Fails when a release APK is larger than `graft.apkSizeBudgetKiB` (`gradle.properties`) | CI, every push                                      | `./gradlew :app:assembleRelease :app:checkReleaseApkSize`     |
| Macrobenchmarks   | Cold and warm startup, start list frame timing                                         | Before each release, and on demand on a real device | `./gradlew :benchmark:connectedBenchmarkReleaseAndroidTest`   |
| Baseline profile  | Generates `app/src/main/generated/baselineProfiles/*.txt`                              | Before each release, on a real device               | `./gradlew :app:generateBaselineProfile`                      |

- Compose reports are off in normal builds. The property `graft.composeReports=true` turns them on,
  with full (non-incremental) compilation, so the report covers every file.
- None of these run in `quality`, `unitTest`, `assembleDebug` or the git hooks.
- Macrobenchmarks need a physical device with `adb` access, the screen unlocked, and no other heavy
  apps. Never run them on an emulator: the numbers are meaningless.
- Commit the regenerated baseline profile files with a `perf(app):` commit.

Regression procedure:

1. Run the layer on the same device (or JVM) as the previous entry in `.agents/docs/performance.md`.
2. Compare with the previous numbers. Startup median or P90 frame time worse by more than 10 %, or
   APK size larger by more than 10 %, is a regression.
3. Record the new numbers, the device, the commit and the date in `.agents/docs/performance.md`.
4. If it is a regression, fix it before the release, or record why it is accepted.
5. To raise the APK size budget, record the reason in `.agents/docs/performance.md` in the same
   commit.

## Processes you start (mandatory, never relax)

This rule has no exceptions and no later rule, skill or instruction overrides it.

- `./gradlew --stop`, `--no-daemon`, closing the shell, a timeout or a session restart do NOT
  reliably end the processes a build starts. They leave orphans (Gradle daemons, Kotlin daemons,
  test workers, emulators) that hold RAM and CPU until the machine reboots.
- Before you start a long process, record its PID. When you finish, and after any interruption, list
  your own processes (`pgrep -u "$USER" java`, then `readlink /proc/<pid>/cwd` and the `PWD` and
  `OPENCODE_SESSION_ID` in `/proc/<pid>/environ`) and end each one by PID: `kill <pid>`, then `kill
  -9 <pid>` if it is still alive after 10 seconds. Check again that none remain.
- Kill only processes you started. A process of another project or session is not yours: leave it.
- Never use `pkill -f` or `killall` with a broad pattern.

## Commands

Set these first (CI sets them in the composite action):

```bash
export JAVA_HOME=<JDK 21>
export ANDROID_HOME=<Android SDK>   # also sdk.dir in local.properties, which is git-ignored
```

| Task                                                 | Command                                                                 |
| ---------------------------------------------------- | ----------------------------------------------------------------------- |
| Format Kotlin                                        | `./gradlew ktlintFormat`                                                |
| Format JSON, YAML, TOML, Markdown                    | `dprint fmt`                                                            |
| All static checks (ktlint, detekt, Android Lint)     | `./gradlew quality`                                                     |
| All JVM tests, with screenshot verification          | `./gradlew unitTest`                                                    |
| Debug APK                                            | `./gradlew :app:assembleDebug`                                          |
| Release APK (R8; unsigned without signing env vars)  | `./gradlew :app:assembleRelease`                                        |
| Nightly APK (R8; debug key without signing env vars) | `./gradlew :app:assembleNightly`                                        |
| Every hook on every file                             | `prek run --all-files`                                                  |
| Shell checks and tests                               | `shellcheck`, `shfmt -d -i 4`, `bats scripts/test .github/scripts/test` |
| Tag a release on `main`                              | `scripts/release.sh patch\|minor\|major\|X.Y.Z [--push]`                |

`quality` and `unitTest` are lifecycle tasks in every module. They avoid the slow all-variant
`check`. `quality` runs detekt with type resolution (`detektDebug` and `detektDebugUnitTest` in
Android modules, `detektMain` and `detektTest` in JVM modules). Do not replace it with the plain
`detekt` task: that task skips every rule that needs types, such as `InjectDispatcher` and
`SuspendFunSwallowedCancellation`.

Build speed rules:

- The configuration cache, build cache and parallel execution are on (`gradle.properties`). Keep
  every build script and task compatible with the configuration cache.
- Never use `--no-daemon`, `clean` or `--rerun-tasks` as a habit. Never delete `~/.gradle`.
- Disable every unused Android build feature. Keep the R class non-transitive. No Jetifier.
- Never add KSP or kapt.

## Build types and signing

| Build type | Application id                     | Launcher name          | Minify | Signing                                   |
| ---------- | ---------------------------------- | ---------------------- | ------ | ----------------------------------------- |
| `debug`    | `io.github.eightsix.graft.debug`   | Graft Debug (green)    | no     | debug key                                 |
| `nightly`  | `io.github.eightsix.graft.nightly` | Graft Nightly (purple) | R8     | release key from env vars, else debug key |
| `release`  | `io.github.eightsix.graft`         | Graft                  | R8     | release key from env vars, else unsigned  |

The three install side by side. The baseline profile plugin also creates `benchmarkRelease` and
`nonMinifiedRelease`, for benchmarks and profile generation only.

Signing env vars: `ANDROID_KEYSTORE_PATH`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`. Version env vars: `GRAFT_VERSION_CODE`, `GRAFT_VERSION_NAME` (local builds
default to code 1 and name `0.1.0`).

Each build makes one APK per ABI (`arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`) and one universal
APK.

### Launcher icon

- The icon is an adaptive icon (`mipmap-anydpi/ic_launcher.xml`): dark background color, the Grafana
  logo with its gradient as foreground, and a one-color `monochrome` layer. Android 13 and later
  tint the monochrome layer for themed (Material You) icons; keep it a single solid shape.
- Debug and nightly only change `ic_launcher_background` (green, purple) in their source sets.
- Icon packs match the component `io.github.eightsix.graft/.ui.main.MainActivity` (and the `.debug`
  and `.nightly` application ids). Never rename or move `MainActivity`.
- The logo is a trademark of Grafana Labs. Replace it before any store listing.

## Secrets

- Never commit a keystore, `keystore.properties`, `local.properties`, tokens or passwords.
- `.gitignore` excludes them. gitleaks scans every commit (pre-commit hook) and the history (CI).
- Never print a secret in a log, a test or a commit message.

## Git

### Branches

| Branch          | From      | Into                   | Merge                      | Purpose                                               |
| --------------- | --------- | ---------------------- | -------------------------- | ----------------------------------------------------- |
| `main`          | none      | none                   | none                       | Stable code. Every push builds the nightly; tags ship |
| `develop`       | `main`    | `main`                 | pull request, merge commit | Integration of finished work                          |
| `<type>/<name>` | `develop` | `develop`              | pull request, squash       | One topic: `feat/server-login`, `fix/token-refresh`   |
| `hotfix/<name>` | `main`    | `main`, then `develop` | pull request, squash       | An urgent fix for a released version                  |

- `<type>` is a Conventional Commits type from the table below. `<name>` is short kebab-case.
- Never commit to `main` or `develop` directly. `main` changes only through pull requests.
- Git cannot hold a branch `develop` and branches under `develop/` at the same time (a ref is a file
  or a folder, not both). Do not name branches `develop/...`.
- Delete a topic branch after its merge.
- To ship: open a pull request `develop` → `main` titled `chore(release): merge develop`. After the
  merge, tag the release (see "CI and release").
- After a hotfix merges into `main`, merge `main` back into `develop` with a pull request.

### Commits

Conventional Commits, checked by the `commit-msg` hook.

| Type       | Use for                                                              |
| ---------- | -------------------------------------------------------------------- |
| `feat`     | A new user-visible feature                                           |
| `fix`      | A bug fix                                                            |
| `perf`     | A performance change (with numbers in `.agents/docs/performance.md`) |
| `refactor` | A code change that does not change behavior                          |
| `test`     | Tests only                                                           |
| `docs`     | Documentation only                                                   |
| `build`    | Gradle, dependencies, build-logic                                    |
| `ci`       | GitHub Actions                                                       |
| `style`    | Formatting only                                                      |
| `chore`    | Other maintenance                                                    |
| `revert`   | A revert                                                             |

Scopes (optional, one per module or area): `app`, `designsystem`, `network`, `testing`, `benchmark`,
`build`, `ci`, `deps`, `docs`, `release`. Add a new scope to `.pre-commit-config.yaml` when you add
a module.

- Subject: imperative mood, lower case first letter, no final period, at most 72 characters.
- No body: the commit message is the subject line only. Put the why in the pull request description
  or the changelog.
- One coherent change per commit. Never mix formatting with logic in one commit.
- Commit when the change builds and its checks pass.
- Author and committer: `Mauricio Braz <165234226+8-six@users.noreply.github.com>` (the 8-six
  identity), set in the repository config.
- Commits are unsigned (`commit.gpgsign=false` in the repository config).
- Never add `Co-authored-by` trailers.
- Never push unless the user asks. Never force-push `main` or `develop`.

### Pull requests

- Topic branches target `develop`. Only `develop` and `hotfix/*` target `main`.
- One topic per pull request. The squash commit uses the pull request title, so the title follows
  Conventional Commits.
- The description says what changed, why, and how it was tested, with screenshots for UI changes.
- CI must pass. Update `CHANGELOG.md` in the same pull request.

## Git hooks

`prek` runs the hooks in `.pre-commit-config.yaml`. Install them once: `prek install`.

| Stage      | Hooks                                                                                                                                             |
| ---------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| pre-commit | trailing whitespace, end of file, merge conflict markers, gitleaks, shellcheck, shfmt, dprint (staged files), ktlint format (staged Kotlin files) |
| commit-msg | Conventional Commits                                                                                                                              |
| pre-push   | `./gradlew quality unitTest` (all modules)                                                                                                        |

A formatting hook that changes files fails the commit. Stage the changes and commit again.

## CI and release

Workflows in `.github/workflows`: actions pinned by commit SHA with a version comment, a composite
setup action, least-privilege `permissions`, `timeout-minutes` and concurrency groups.

| Workflow      | Trigger                                       | Jobs                                                                                        |
| ------------- | --------------------------------------------- | ------------------------------------------------------------------------------------------- |
| `ci.yml`      | push and pull request to `main` and `develop` | format and secrets, shell, static (detekt, lint, stability), test, assemble (with APK size) |
| `nightly.yml` | push to `main`                                | Nightly build, rolling `nightly` prerelease                                                 |
| `release.yml` | tag `vX.Y.Z` on `main`                        | Signed release, GitHub release                                                              |

Versioning: **the tag is the version.** No file holds it.

- `versionName` is the tag without `v` (`1.14.2`), or `nightly-<yyyymmdd>-<sha7>` for the nightly.
  `versionCode` is the commit count of `HEAD` (`git rev-list --count HEAD`), so it only grows on
  `main`.
- Semantic versioning: `major` for breaking changes (a dropped Android version, lost data), `minor`
  for features, `patch` for fixes.
- To release, on an up-to-date `main`: `scripts/release.sh patch|minor|major|X.Y.Z [--push]`. It
  checks the branch, the clean tree and `origin/main`, creates the annotated tag, and pushes it with
  `--push` (otherwise it prints the push command).

Release assets (`.github/scripts/collect-apks.sh` makes the names):

- Release: `Graft-arm64-v8a-v1.14.2.apk`, `Graft-armeabi-v7a-v1.14.2.apk`,
  `Graft-x86_64-v1.14.2.apk`, `Graft-x86-v1.14.2.apk`, `Graft-v1.14.2.apk` (universal) and
  `SHA256SUMS`.
- Nightly: `Graft-arm64-v8a-nightly-20261215-abc1234.apk` and so on,
  `Graft-nightly-20261215-abc1234.apk` (universal) and `SHA256SUMS`.
- Notes come from the Conventional Commits since the previous tag (`release-notes.sh`).

Other rules:

- The Gradle cache is read-only except on `main` and `develop`. The configuration cache is stored
  encrypted with the secret `GRADLE_ENCRYPTION_KEY`.
- Signing secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
  `ANDROID_KEY_PASSWORD`. Without them the nightly uses the debug key, and the release fails with
  the name of the missing secret. Going from a debug-key nightly to a release-key nightly needs an
  uninstall.

## Changelog

`CHANGELOG.md` has an `Unreleased` section with these groups: **Added**, **Changed**, **Fixed**,
**Removed**, **Technical** (build, CI, tests, migrations, backup format). Describe what changed and
why in plain words. Update it in the same commit as the change. Do not rewrite released sections.

## Skills

`.agents/skills/` holds the skills that agents load before they work on a topic. Load every skill
that matches the task before you write or review code.

| Skill                 | Load before you                                                        |
| --------------------- | ---------------------------------------------------------------------- |
| `kotlin`              | write or review any `.kt` or `.kts` file                               |
| `kotlin-coroutines`   | use `suspend`, `Flow`, `StateFlow`, `Channel` or a `CoroutineScope`    |
| `graft-architecture`  | add a screen, ViewModel, repository, use case, module or Metro binding |
| `compose-performance` | write a composable, a lazy list or a state-reading modifier            |
| `graft-testing`       | write tests in `src/test` or `src/androidTest`                         |
| `graft-benchmarking`  | touch `benchmark/`, regenerate profiles, or claim a performance change |
| `m3-*`                | design or review UI with Material 3                                    |

The `m3-*` skills come from an outside source. Do not edit them. Edit the other skills in the same
commit as the rule change they describe. dprint and the hooks skip `.agents/skills`.
