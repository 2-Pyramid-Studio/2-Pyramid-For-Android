# Contributing

Thanks for your interest in **2-Pyramid for Android**! Issues and pull requests are welcome.

This repository is the Android-native port of the desktop [2-Pyramid](https://github.com/2-Pyramid-Studio/2-Pyramid):
the conversion core (`convert-core/`, Rust) is shared with desktop 2.207.0, and the Android side is Kotlin +
Jetpack Compose.

---

## 1. Before you start

- Search [Issues](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues) first to avoid duplicates.
- For larger features or UI changes, open an issue to align on the approach before writing code.
- Code of conduct: be respectful and stay technical; no personal attacks or unrelated political arguments.

## 2. Development environment

| Dependency | Version / notes |
|---|---|
| Rust | stable (`rustup`; Android target `aarch64-linux-android`) |
| Android NDK | **27.3.13750724** (must match `android.ndkVersion` in `2fa-android/gradle.properties`) |
| JDK | 17 |
| Android SDK | `compileSdk = 37` / `targetSdk = 37` / `minSdk = 31` (Android 12+) |
| Python | 3.8+ (for `tools/set_version.py` and `tools/sync-legal-assets.py`; no third-party packages) |
| Helper tools | `cargo-ndk`, `uniffi-bindgen` (`cargo install uniffi --features=cli --locked`) |

First build:

```bash
# 1) SDK path: 2fa-android/local.properties (template: local.properties.example)
cp 2fa-android/local.properties.example 2fa-android/local.properties
# edit sdk.dir

# 2) Rust -> .so + UniFFI Kotlin binding (only when Rust changes)
tools/build-rust-android.bat arm64-v8a      # Windows
bash tools/build-rust-android.sh arm64-v8a  # Linux / macOS / CI

# 3) Build the APKs (product flavors: pure = fully offline / net = optional updater)
cd 2fa-android
./gradlew :app:assemblePureDebug :app:assembleNetDebug   # release: assemblePureRelease / assembleNetRelease
```

> `.so`, UniFFI bindings, `target/`, `app/build/` and `jniLibs/` are gitignored — **do not commit them**.
> On Windows, Gradle resolves the SDK/NDK from `local.properties` and injects them into the cargo-ndk child
> process, so you do not need machine-level `ANDROID_HOME` / `ANDROID_NDK_HOME`.

## 3. Run before opening a PR

```bash
# Rust (host; Windows / Linux / macOS)
cd convert-core
cargo test --lib                  # 279 passed / 6 ignored (real-pack E2E needs AROM_REAL_PACK)
cargo test --test android_smoke   # 5 passed

# In-app legal assets must match legal/ (since 2.5.0; regenerate after editing legal/)
cd ..
python tools/sync-legal-assets.py --check

# Kotlin / APK (reuse the existing .so and binding; no Rust rebuild needed for Kotlin-only changes)
cd 2fa-android
SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
```

If you changed **Rust (convert-core)**, you must regenerate the `.so` + binding and run
`:app:compilePureDebugKotlin` / `:app:compileNetDebugKotlin` again. A stale generated binding usually
surfaces as inscrutable JNA symbol errors. With flavors in place `assembleDebug` / `assembleRelease` no longer
exist — always pass the flavor name. Updater code must live only in the `app/src/net/` source set
(`app/src/pure/` keeps a same-signature no-op implementation).

**Optional: differential check against desktop 2.207.0** (strongly recommended when conversion behaviour
changes):

```bash
cd convert-core
cargo run --release --example convert_cli -- \
  --convert <your-pack.zip> --to 55 --out /tmp/out55
# compare against desktop: 2-pyramid.exe --convert <same pack> --to 55 --out <other dir>
# comparison basis: entry set + per-entry SHA-256 of decompressed bytes + compression method +
# pack.mcmeta semantics; timestamps/order are ignored.
```

## 4. Where code goes

| Content | Location |
|---|---|
| Conversion task implementations (grouped by role) | `convert-core/src/natives/{eraser,architect,surgeon,reverse}/` |
| Task metadata (name / type / phase) | `convert-core/src/task_registry.rs` |
| Object model and engine (BFS scheduler / version edges) | `convert-core/src/arom/` (scheduler in `arom/engine/`) |
| Pack I/O, production orchestration, analysis, output diff | `convert-core/src/pack/` |
| Bedrock ↔ Java conversion | `convert-core/src/bedrock_convert/` |
| UniFFI facade / progress / Android adapters | `convert-core/src/{lib.rs,progress.rs,runtime.rs,logger.rs,image_utils.rs,commands/}` |
| Queue / foreground service / UniFFI bridge | `2fa-android/app/src/main/kotlin/com/two/pyramid/converter/{native,service,queue}/` |
| Compose screens / components / design tokens | `.../ui/{screens,components,theme}/` |
| Settings / history persistence | `.../settings/`, `.../history/` |
| OOBE / legal reader | `.../ui/screens/{OobeScreen,LegalScreen}.kt`, `.../ui/legal/`, `.../ui/components/MarkdownText.kt` (self-developed, zero dependencies) |
| Legal texts (Chinese / English) | `legal/*.md` (zh), `legal/en/*.md` → in-app assets under `2fa-android/app/src/main/assets/legal/{zh,en}/` (generated by `tools/sync-legal-assets.py`) |
| Brand vector sources + generator | `brand/` + `tools/generate-android-brand.mjs` |
| Rust → `.so` + binding build | `tools/build-rust-android.{bat,ps1,sh}` |
| Version / release | root `BUILD`, `tools/set_version.py`, `.github/workflows/` |

## 5. Conventions

### Rust (convert-core)

- Keep the core **in sync with desktop 2.207.0**: prefer directory-level diffs against the desktop tree over
  ad-hoc rewrites;
- **No conversion-time shader adaptation / deletion since 2.8.0 (desktop 2.207.0)**: Java conversion preserves
  `shaders/` / `post_effect/` as-is (Bedrock conversion still strips Java-only directories), and version edges
  are kept without shader tasks. Do not reintroduce the `adapt_java_shaders` / `delete_shaders_folder` tasks or
  the `adapt_shaders` / `delete_shaders` switches; old config keys are no longer read (stale values are not
  migrated);
- Stay UI-framework free: **no Tauri / Windows dependencies** (`grep -ri tauri convert-core/src` must be empty);
- Access paths through `runtime::*_dir()` (Android has no standard HOME); do not hardcode `dirs` system paths;
- Avoid new `unwrap()` / `expect()` outside tests;
- Add `#[cfg(test)]` tests for image/path/structure logic; every new `#[ignore]` test needs a stated reason;
- **Never write a `/*` sequence inside comments or doc comments**: UniFFI copies Rust doc comments verbatim
  into the generated Kotlin KDoc, and Kotlin supports nested block comments — one `/*` breaks the generated
  `convert_core.kt`. Use forms like `items/<name>.json` for directory globs.

### Kotlin / Jetpack Compose

- Material 3 + Compose only; do not introduce XML View dependencies. Design tokens live in `ui/theme/`
  (color / type / radius / motion) — **do not hardcode colors or durations in screens**;
- Maximum font weight is 600 (the brand name is the only exception); CJK titles use zero letter-spacing;
  no default shadows — hierarchy comes from type scale and whitespace;
- Dialogs / bottom sheets share a single shell component, not per-screen implementations;
- Background conversion runs in `service/ZipQueueService` (foreground service type fixed to `dataSync`).
  Progress flows to the UI only through `ProgressRepository`; **callbacks arrive off the UI thread — never
  touch Compose state from them**;
- Conversion options are snapshotted into `QueueItem.options` at enqueue time; later settings changes must not
  affect queued tasks;
- Access user files only through SAF (`DocumentFile`); do not request broad storage permissions; **output goes
  only to the fixed output directory** (there is no "follow source file" output mode) and never into the
  source-pack directory;
- **Motion / reduced motion (since 2.6.0)**: durations and easings come from the tokens in
  `ui/theme/Motion.kt` (page 240/260, blur 10/4/160, stagger 460/42/40/22, dialog 340/160, …); reuse
  `ui/motion/{InkReveal,PageMotion,Press}.kt` and the `BrandDialog` / segmented-control primitives instead of
  hard-coding timings in screens; new decorative motion must respect the three "Interface animations" modes
  (on / follow system / off) and the system animator scale — decorative motion is removed while state feedback
  (loading / progress / press) is kept; see `docs/motion-2.6.md`;
- **Kotlin source/comments must also avoid the `/*` sequence** (KDoc nested comments cause
  `Unclosed comment`).

### Assets and brand

- `brand/` is the **single vector source**: `res/drawable/brand_*.xml`, launcher icons and splash icons are
  generated by `node tools/generate-android-brand.mjs` (idempotent, self-checking). **Do not hand-edit
  generated files**;
- When updating brand assets, change `brand/*.svg` and re-run the generator; the output must have no diff.

### Editorial typography and visuals (since 2.7.0)

- **New type tiers are for editorial use only**: besides the existing 8-step body scale, `AppText` adds
  `display` (32/600), `numeral` (34/600, tnum), `subheading` (16/600) and `reading` (14/27); they are used only
  for hero titles, large numerals, section headings and legal long-form body text — other body copy keeps the
  existing tiers.
- **New colors only add layering**: `Paper.colors` adds `accentWash` / `accentWashStrong` / `accentLine` /
  `deco` (light / dark); the accent color is used only for anchors, selected fills and the ink stage block
  (`InkStage`), never to flood a page; **no blue**, **no default shadows**, weight ≤600 (brand name 700 is the
  exception).
- **Reuse primitives, never hard-code**: `ui/components/Editorial.kt` (`Kicker` / `RulerLine` / `StairMark` /
  `CrosshairMark` / `IconTile` / `LabelTile` / `MetaChip` / `MetricTile` / `InkStage`), the shared
  `StageBackdrop` (warm paper + stepped terraces + fine diagonals + vignette; pages no longer paint their own
  background) and `BrandHeader(compact, trailing)`; cards use `TwoFAShapes.dialog` (12dp) and pages keep 20dp
  side margins; do not hard-code colors / sizes / durations and do not add a third-party UI library.
- **Content and behaviour invariants**: the legal body text, OOBE constraints (legal confirmation, fixed output
  directory, replay), link routing / asset loading and the existing motion (2.6.0) are unchanged; see
  `docs/ui-2.7.md` for per-page layout.

### Decorative labels and copy (since 2.9.0)

- **Trim decorative English kickers**: decorative kickers, group headings and local labels in Home, OOBE, the legal
  reader and Settings are Chinese (e.g. status strip 「输出 / 队列 / 引擎」, OOBE 「初次使用 / 开始之前 / 输出位置 /
  偏好 / 完成」, Settings 「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」). Do not reintroduce low-information
  English decoration such as `WORKBENCH / 01`, `ARCHIVE`, `PREFERENCES`, `ONBOARDING`, `FLOW`, `LEGAL /`, `NEXT /`
  or `READY`;
- **Keep structure and technical identifiers**: `01`–`05` numbering, the stage block, three metrics, status values,
  cards, ruler, layout sizes, motion and interactions stay unchanged; technical identifiers such as `PURE` / `NET`,
  `core` version and `BUILD` remain as established.

### OOBE, legal assets and the fixed output directory

- **Legal texts are the single source**: `legal/*.md` (Chinese) and `legal/en/*.md` (English); the in-app
  assets under `2fa-android/app/src/main/assets/legal/{zh,en}/` are generated by
  `python tools/sync-legal-assets.py` and committed. After editing `legal/`, re-run the generator; **never edit
  the generated assets by hand**; run `--check` before committing (drift / missing / extra files exit 1;
  comparison normalises CRLF and writes LF).
- When the legal texts (EULA / PRIVACY / DISCLAIMER) get **substantive revisions**: update the effective dates
  and bump `SettingsRepository.LEGAL_REVISION` (currently `2026-12-20`) so the onboarding asks for renewed
  confirmation; pure copy-editing does not require it.
- **OOBE**: 5 steps (Welcome / Usage notice & legal confirmation / Fixed output directory / Preferences /
  Done); legal confirmation requires an explicit tick; acceptance records stay on the device
  (`onboarding_completed` / `legal_accepted_version` / `legal_accepted_at`); onboarding can be replayed without
  resetting settings / history / the acceptance record.
- **Fixed output directory (the only output mode since 2.5.0)**: all output goes only to the single SAF
  directory the user picks (persisted grant); **no "follow source file" / output into the source-pack directory
  any more**; if unset or the grant is invalid, block conversion and ask for a re-pick — the service must never
  silently fall back elsewhere. The source pack is read-only.
- **No new runtime dependencies**: the legal reader is a self-developed Compose Markdown renderer — **no
  WebView, no third-party Markdown library**; no broad storage permissions. If a new dependency is truly
  needed, open an issue first and update `THIRD-PARTY-NOTICES.md`;
- **Full-page motion (since 2.6.0)**: page transitions / stagger / blur, ink reveals, dialog enter/exit and
  press scaling are implemented centrally by `ui/motion/*` and the `BrandDialog` / control primitives; screens
  only compose those primitives. Non-decorative feedback (loading, progress, press) stays under reduced motion;
  no third-party animation library is added (see `docs/motion-2.6.md`).

### Version and build number

- Version: `versionName` in `2fa-android/app/build.gradle.kts`; build number: repository-root `BUILD`;
- Current line: **2.9.0 / BUILD 29000** (engine still synced with desktop 2.207.0, conversion behaviour unchanged:
  28 targets / 6 conversion switches / 5 `2pyr-gen.json` records; 2.9.0 is an app-wide decorative-label cleanup with
  no layout / motion / interaction / feature changes; 2.8.0 removed conversion-time shader adaptation / deletion;
  2.6.0 was a motion/UI-only release, 2.7.0 a UI/typography-only release);
- **Builds are read-only**: never `+1` the build number, and there is no `version.properties` (that mechanism
  was removed);
- Before a release: `python tools/set_version.py --set <ver> [--build <n>]`, then
  `python tools/set_version.py --check --version Stable-<ver>`; also run
  `python tools/sync-legal-assets.py --check` and `node tools/generate-android-brand.mjs --check`;
- Release notes live in `docs/news-<version>.md` and are used verbatim as the Release body.

## 6. Pull requests

1. Fork and branch from `main` (e.g. `feat/xxx`);
2. Make sure the commands in section 3 pass; for UI changes, explain how you verified them (screenshots/clips
   are fine, but don't commit large binaries);
3. Describe: motivation, changes, test results, related issues;
4. Keep the diff readable; explain the provenance of generated or large files, and avoid committing them when
   possible.

## 7. Commit messages

English imperative + conventional commits, for example:

```
fix(ui): keep dialog scrim warm on dark theme
feat(convert): expose CIT toggle in conversion options
docs: sync legal documents with Android distribution facts
```

One PR, one concern; unrelated formatting goes in a separate commit.

## 8. Reporting bugs

Please include:

- App version and BUILD (Settings → About);
- Android version and device model;
- Whether the first-run onboarding is complete and whether the fixed output directory is usable
  (Settings → Convert (CONVERT) → Fixed output directory);
- Source / target version (Java `pack_format` or Bedrock);
- The conversion options (six toggles + naming template) you used;
- Reproduction steps and expected result; recent logs are available in Settings → Developer mode (copyable).

A **small, publicly shareable sample pack** makes conversion bugs much faster to fix.

## 9. Feature requests

Explain the use case, why the current flow falls short, and the interaction you expect. Screenshots or
sketches help.

## 10. Licensing of contributions

This project operates equivalently to a Developer Certificate of Origin (DCO). No extra CLA is required, but
you must have the right to submit your contribution under MIT. Unless agreed otherwise in writing, your
contribution is licensed to the public under the **MIT License**, allowing 2-Pyramid Studio **and all
downstream recipients** to use, modify and redistribute it. Submitting means you have the right to grant this
(e.g. no conflict with an employment agreement or third-party copyright).

**Please do not submit:**

- Unauthorized official Minecraft assets, other people's resource packs, or cracked content (exception: the
  maintainer-owned `UImage/` reference assets — open an issue before changing them);
- Oversized binaries (compress screenshots; synthesize test textures, or keep them in `_sync/` locally);
- Paths, logs or account data containing personal information.

---

**中文版：** [legal/CONTRIBUTING.md](../CONTRIBUTING.md)
