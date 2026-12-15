# Performance

Measurements and budgets. Each entry names the command, the device or machine, the commit and the
date. See AGENTS.md, section "Performance".

## APK size budget

`graft.apkSizeBudgetKiB` in `gradle.properties`.

| Date       | Commit         | Command                                                                  | Universal | arm64-v8a | Budget   |
| ---------- | -------------- | ------------------------------------------------------------------------ | --------- | --------- | -------- |
| 2026-12-15 | initial commit | `./gradlew :app:assembleRelease :app:checkReleaseApkSize` (Linux x86_64) | 1981 KiB  | 1933 KiB  | 2176 KiB |
