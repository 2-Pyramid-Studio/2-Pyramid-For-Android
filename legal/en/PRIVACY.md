# Privacy Policy

**Effective date:** 2026-12-20
**Applies to:** 2-Pyramid for Android (the Android app and officially built APKs)

2-Pyramid for Android is designed around one principle: **fully local processing, no account, no telemetry**.
Since v2.3.0 there are two builds: **pure** has **no network permission and never goes online**; **net** only
goes online when *you* manually check for updates. Since v2.5.0 the first launch (and any substantive legal
revision) shows a 5-step onboarding: you confirm the legal documents and pick one **fixed output directory**;
the onboarding and legal-acceptance records are **stored only on this device** — never uploaded, no network.
This document explains what is and is not collected.

---

## One-line summary

When converting resource packs, your files **never leave the device**. The **pure** build **does not declare
the `INTERNET` permission**, so at the OS level it cannot access the network. The **net** build contacts
GitHub only when **you manually tap "check for updates"** (version check → HTTPS APK download → local SHA-256
verification); it never uploads user data, has no telemetry and no automatic crash reporting, and performs no
background update checks. Onboarding and legal-acceptance records stay on this device only (no network, no
upload), and conversion output is written only to your **fixed output directory**. Both builds' Java-target
output contains a **no-personal-data** conversion parameter
record (`2pyr-gen.json`, section 2.1) that can be disabled in the conversion options.

---

## 1. What we do not collect

- Your imported resource packs, textures, shaders or conversion options are never uploaded;
- No automatic crash reporting, no analytics, no DAU / feature-usage tracking;
- No account registration; no passwords, e-mail addresses or phone numbers stored;
- No access to contacts, SMS, call logs, location, camera, microphone or other apps' data unrelated to the
  feature;
- No ad SDKs and no third-party analytics/tracking SDKs.

## 2. Permissions and their only purposes

The app declares only the following permissions (see `AndroidManifest.xml`; `INTERNET` and
`REQUEST_INSTALL_PACKAGES` are declared by the **net build only**):

| Permission | Build | Purpose | Behaviour |
|---|---|---|---|
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` | pure / net | Keep conversions running in a background queue (foreground service, type `dataSync`) | A progress notification is shown while converting; leaving the screen does not abort the conversion |
| `POST_NOTIFICATIONS` (Android 13+) | pure / net | Show the foreground-service notification and queue progress | If denied, conversion still works; only the notification is missing |
| `INTERNET` | **net only** | Only for the "Settings → About → Check for updates" version query and APK download | Goes online only when the user explicitly triggers a check; the pure build has no such permission and is blocked from networking at OS level |
| `REQUEST_INSTALL_PACKAGES` | **net only** | Hand the verified update APK to the Android system installer | Installation still requires the system "install unknown apps" setting and user confirmation in the system installer |

Neither build requests broad storage permissions such as `READ/WRITE_EXTERNAL_STORAGE` or
`MANAGE_EXTERNAL_STORAGE`.

File access goes exclusively through the Android **Storage Access Framework (SAF)**: you pick one input pack
file and **one fixed output directory**, and the system picker grants the app access to exactly those locations
(the persisted grant covers only what you selected). The app reads **only** the pack you chose and writes
**only** to that fixed output directory; without that grant it cannot touch other files.

- **Fixed output directory (since 2.5.0)**: there is no "follow source file" output mode any more; the app
  **never** writes into the source-pack directory and **never** modifies or deletes your source pack. Output
  goes only to the directory you picked in the onboarding or in "Settings → Convert (CONVERT) → Fixed output
  directory". If none is
  set, if the grant is revoked, or the directory is deleted/renamed, the app blocks conversion and asks you to
  re-select — it **never** silently writes elsewhere.
- **SAF grant and revocation**: directory access is granted by the system file picker and persisted; you can
  revoke it in system settings or re-pick a directory in the app. After revocation/removal the app cannot write
  to that directory and explicitly asks for a new choice.

## 2.2 On-device storage (all inside app-private directories)

| Content | Actual location | Notes |
|---|---|---|
| Settings (conversion toggles, fixed output directory (SAF tree URI + persisted grant), naming preset, theme, accent color, animation mode (on / follow system / off) and animation speed (slow / standard / fast), last target version, developer mode) | App-private `SharedPreferences` | Local only; removed on uninstall |
| Onboarding and legal-acceptance records (`onboarding_completed` / `legal_accepted_version` / `legal_accepted_at`) | App-private `SharedPreferences` | Local only; decides whether onboarding / re-confirmation is shown; never uploaded or networked; removed on uninstall |
| Conversion history | App-private `SharedPreferences` | Local only; clearable from the History screen |
| Runtime logs | App-private `filesDir/logs/2_pyramid_<date>.log` | Date-rolled; release builds log Warn/Error only, Info after enabling developer mode; recent logs viewable in Settings |
| `UImage` reference assets | App-private `filesDir/UImage` | Shipped inside the APK, extracted on first launch (section 4) |
| Temporary files | App-private `cacheDir` (including SAF input copies under `cacheDir/zips`) | Conversion scratch space; removed when the OS clears the cache or the app is uninstalled |
| Downloaded update APK (net only) | App-private `cacheDir/updates/` | Written only when you confirm an update download; handed to the system installer after verification; cleaned up on cancel/after install, removed on uninstall |
| Conversion output | **The fixed output directory you choose via SAF** | The only output location; its location is up to you; the app keeps no additional copy and never writes into the source-pack directory |

- Android system backup: the app declares `android:allowBackup="false"`, so it is **excluded from** cloud
  backup / device transfer; data is never synced to a Google account or another device.
- Uninstalling removes **all** of the app-private data above (settings / history / logs / assets / cache).
  Conversion output you saved through SAF into your own folder is **unaffected** and remains yours to manage.
- **Package rename (2.3.0)**: the new app's private data directory is fully independent of the old package
  `com.twopyramid.twofa`; the old version's settings / history / logs are neither read nor migrated by 2.3.0
  (both can coexist; uninstalling one does not affect the other).
- **Legal texts ship inside the APK**: the six legal documents (Chinese / English) are bundled under
  `assets/legal/` and read offline — no network, no collection; updates are distributed only with a new APK.
- **Fixed output directory and grants**: the directory's SAF tree URI and persisted grant live in on-device
  settings; revoking the grant only affects writing to that directory, not app-private data; the app never
  uploads or copies directory contents elsewhere.
- **Interface animations (since 2.6.0)**: the "Interface animations" setting (on / follow system / off) and
  "Animation speed" (slow / standard / fast) are stored only in on-device `SharedPreferences` — no network, no
  upload, **no new permissions, no new collection**. The default is "follow system"; on/off only affects
  decorative motion on this device (state feedback such as loading, progress and press feedback is kept).

Logs may contain **pack file names and output paths** to aid debugging. Logs stay in app-private storage and
are never sent automatically. If you copy log text into a public issue, those paths/names become public
too — please review before sharing.

## 2.1 Metadata file in conversion output (2pyr-gen)

After a successful **Java Edition** conversion, the output pack root gains `2pyr-gen.json` (**on by default**,
can be disabled in the conversion options; when disabled the file is not produced). It belongs to the **local
output only**: it is never uploaded and never sent anywhere; it is distributed only if you share the converted
pack.

It records **conversion parameters only**:

- generator name, version and build number (BUILD);
- generation time (UTC, RFC 3339, second precision);
- source and target `pack_format`, target version label (when reliably available);
- the seven conversion switches used (layer fix, shader adaptation, delete shaders, content generation, item
  definitions, OptiFine CIT conversion, delete CIT).

It contains **no** file paths, usernames, device names, hardware IDs, UUIDs, IP addresses or network
information. It also contains a **neutral note** (telling recipients the file was generated by 2-Pyramid, that
Minecraft does not read it, and that it can be disabled) that is not personal data. Its purpose is
traceability and support. The Minecraft client **does not read** it and it plays no part in loading the pack.

If you do not want to share these conversion parameters, disable "write conversion metadata" in the conversion
options or delete the file afterwards (deleting it does not affect the pack).

## 3. Network access

### 3.1 pure build: no network access at all

- It does **not** declare the `INTERNET` permission and cannot open network connections;
- It contains **no update component**: upgrading means manually downloading the APK from GitHub Releases and
  installing it over the old version;
- No remote configuration, no online asset downloads, no third-party API calls.

### 3.2 net build: online only for a manual "check for updates"

The net build declares the `INTERNET` permission, but it only makes network requests when **you explicitly tap
"Settings → About → Check for updates"**. It never checks automatically, never checks in the background, never
downloads silently and never installs automatically. Concretely:

- **Version check**: `GET https://api.github.com/repos/2-Pyramid-Studio/2-Pyramid-For-Android/releases/latest`
  (public GitHub Releases API; only public Release metadata such as the version and asset list is read);
- **APK download**: the update package is downloaded over **HTTPS** from GitHub's Release asset hosts
  (`github.com` / `objects.githubusercontent.com`) into app-private cache; the Release `.sha256` is then read
  and the file is **re-hashed locally** — a mismatch deletes it immediately;
- **No user data is sent**: no packs, conversion results, settings, history, logs, device identifiers or
  account information are uploaded;
- **No telemetry**: no analytics/statistics/crash-reporting SDKs and no remote configuration;
- **Request metadata visible to GitHub**: as with any HTTPS request, GitHub sees your IP address and
  User-Agent and similar connection metadata, governed by GitHub's own privacy policy; this does not include
  your packs or in-app data;
- On network failure, timeout or no connection, the app only shows a readable error with a retry option — it
  never retries in the background or polls in a loop.

There is no other network access: conversion is fully local and output is never uploaded.

## 4. Assets shipped with the app (UImage)

The APK bundles 80 `UImage` reference assets (~0.56 MB) used by conversion tasks that generate/overlay
vanilla-style textures (tipped arrow, smithing overlay, snow bucket, and others). They come from the
maintainer's desktop **2-Pyramid** project, ship inside the APK, and are extracted once into app-private
storage on first launch:

- they are **reference material**, not your data, and are never uploaded;
- the underlying Minecraft-related content belongs to its rights holders; this project claims no ownership
  and uses it only as conversion reference;
- if a rights holder objects to the distribution, contact the maintainer via Issues and we will evaluate
  removal.

See the [`brand/`](../../brand/) directory and [`THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md) for details.

## 5. Third-party processors

- **pure build**: none (it has no network capability).
- **net build**: only when you manually check for/download an update does it make HTTPS requests to
  **GitHub** (Release metadata and APK download); GitHub processes the usual request metadata under its own
  privacy policy. The app **sends no** packs, conversion data or in-app personal information to GitHub. There
  are no third-party processors other than GitHub.
- In both builds, GitHub as the hosting and distribution platform processes metadata for Issues / PRs /
  Release downloads under GitHub's own privacy policy — that is **platform behaviour**, not the app's.

## 6. Children

The app is not directed at children under 13 and does not knowingly collect personal information from
children (in fact it collects no personal information at all).

## 7. Your rights

- Clear conversion history / reset settings in the app at any time; clear the app cache in system settings;
- Uninstall the app to delete all app-private data;
- Change the **fixed output directory** in Settings, or revoke its grant in system settings;
- Conversion output written through SAF lives in your own folder and is fully under your control;
- Privacy questions: open an issue in the repository.

## 8. Changes

Policy updates change the effective date above and are announced in the repository. Significant changes are
highlighted in Release Notes and `CHANGELOG.md`; substantive legal revisions trigger a renewed confirmation in
the first-run onboarding (see `EULA.md` section 1).

---

**中文版：** [legal/PRIVACY.md](../PRIVACY.md)

**Contact:** GitHub Issues — https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues
