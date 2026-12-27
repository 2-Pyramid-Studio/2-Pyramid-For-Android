# Security Policy

**Effective date:** 2026-12-20
**Applies to:** the 2-Pyramid for Android app and APKs from official release channels.

---

## 1. Supported versions

| Version line | Support status |
|---|---|
| Current line (**2.9.x**, latest Stable tag) | Security fixes prioritized |
| Previous line (**2.8.x**) | Security fixes (as needed) |
| **2.7.x** | Security fixes (as needed) |
| **2.6.x** | Security fixes (as needed) |
| **2.5.x** | Security fixes (as needed) |
| Latest Beta / UnStable | Best effort, no SLA |
| Older versions (**2.4.x and earlier**) | Upgrade recommended; generally no further patches |

> Note: since 2.3.0 the `applicationId` is `com.two.pyramid.converter`, a different app from the 2.2.x
> and earlier `com.twopyramid.twofa`; the old version **cannot be upgraded in place** to 2.3.0 (they can
> coexist; a clean switch requires uninstalling the old version).

## 2. Reporting a vulnerability

**Do not** post directly exploitable details in a public issue.

Recommended path:

1. Open [Security Advisories](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/security/advisories)
   and file a **Private vulnerability report**. If that entry point is unavailable, open an issue prefixed
   `[SECURITY]` and the maintainer will move it to a private channel.
2. Include: affected version and BUILD (Settings → About), Android version, device model, reproduction steps,
   expected vs. actual behaviour, and a PoC or sample pack (privately if needed).

We aim to acknowledge within **7 business days**; for confirmed vulnerabilities we coordinate the fix and
disclosure timeline.

## 3. Security design notes (for your risk assessment)

- **Network capability (pure / net)**: the **pure** build does not declare the `INTERNET` permission, so it
  cannot open network connections — there is no data-exfiltration channel and no remote-update surface (see
  [`PRIVACY.md`](./PRIVACY.md)). The **net** build declares `INTERNET` but exposes only an **optional,
  manually triggered** updater: it contacts GitHub Releases (HTTPS) only when you tap "check for updates"; the
  downloaded APK is **re-hashed locally** against the Release `.sha256` and deleted on mismatch — there is
  **no "skip verification" path**, no background checks, no silent downloads and no automatic installs; after
  verification the APK is handed to the Android system installer for user confirmation.
- **Update integrity**: update-package integrity = **HTTPS** + Release `.sha256` recomputed locally + user
  confirmation in the system installer. Download failures/timeouts only show a readable error with retry (no
  background retries). The update source is fixed to the repository's GitHub Releases
  (`api.github.com` / `github.com` / `objects.githubusercontent.com`) and the app never sends user data to it.
- **Least-privilege file access**: no broad storage permission; the input pack is picked via SAF and output goes
  **only** to the **fixed output directory** you choose in the onboarding or Settings (SAF tree URI + persisted
  grant); the grant is scoped to what you selected, and the app never writes into the source-pack directory.
- **OOBE and legal confirmation (on-device only)**: the first-run onboarding asks you to confirm the legal
  documents and pick the fixed output directory; onboarding completion, accepted legal version and time are
  stored only in app-private `SharedPreferences` (`onboarding_completed` / `legal_accepted_version` /
  `legal_accepted_at`) — never uploaded, no network. The six legal texts ship inside the APK under
  `assets/legal/` and are read offline; the legal reader is a self-developed Compose renderer — no WebView and
  no third-party Markdown library.
- **No root / no system privileges**: the app runs in the ordinary app sandbox and never requests root,
  accessibility, device-admin or similar sensitive permissions.
- **Input parsing boundaries**: the conversion engine parses arbitrary user-provided zips / PNGs / JSON /
  text, with bounds on Zip Slip, decompression bombs, entry counts and extracted sizes (inherited from the
  desktop 2.207.0 engine). Malformed input normally results in a failed conversion rather than executing
  pack content.
- **No untrusted binaries executed**: shader files are handled as text / JSON only (since 2.8.0 Java
  conversion no longer rewrites or deletes them — they are preserved as-is; Bedrock conversion still strips
  Java-only directories); nothing is compiled or executed on the GPU from untrusted binaries. The app loads
  no external code or plugins.
- **Rust panic boundary**: the conversion core is built with `panic = "unwind"`, so UniFFI's `catch_unwind`
  turns Rust panics into Kotlin exceptions instead of crashing the foreground service process.
- **Release integrity**: each Release ships two APKs (`2-Pyramid-Android-<version>-pure.apk` / `-net.apk`),
  each with a same-named `.apk.sha256`. Verify the hashes (the net build's built-in updater also re-hashes the
  download locally before installing).
- **Signing (important)**: official APKs are signed with the repository's public **debug keystore**
  (`tools/ci/debug.keystore`; CI and local builds share the same key, so signatures stay stable across
  versions and overwrite-installs keep working). The Android debug keystore is the standard, publicly known
  debug key (its passwords are public), so **anyone can produce an identically signed package**; a matching
  signature therefore does **not** prove provenance or integrity. Integrity comes only from the official
  Release page plus the published `.sha256`. If you need stronger guarantees, build from source (see the README).

## 4. Known boundaries (not vulnerabilities, but worth knowing)

- Converting arbitrary user-provided zips parses many PNGs / JSON files / text; very large packs
  (256x / 512x) may be slow or fail on low-memory devices — a resource limit, not a security issue;
- **Not fully validated on physical devices**: builds and differential checks were done on a PC; UImage
  first-launch extraction, SAF input/output and cross-thread JNA progress callbacks still need more device
  coverage. Report anomalies via section 2;
- **OOBE / SAF / fixed output directory not fully validated on a device**: the 5-step onboarding interaction,
  system back handling, SAF directory picking and persisted grant/revocation, and fixed-directory writing and
  failure paths still need on-device testing; the system directory picker may look different across vendor file
  managers. Report anomalies via section 2;
- **Debug-keystore signing** (above) means "signature mismatch" cannot be the sole reason to refuse an
  install — overwrite-install convenience takes priority over signature consistency, so always verify the
  checksum;
- **Update flow not fully validated on a device**: the net build's API check, HTTPS download, SHA-256
  verification, system-installer confirmation and "install unknown apps" permission guide still need
  on-device testing; report suspected updater-chain issues via section 2;
- APKs from unofficial channels may be re-signed or tampered with, bypassing the SHA chain; trust only this
  repository's GitHub Releases.

## 5. Acknowledgements

Valid security reports are acknowledged in Release Notes or in this file (anonymity available on request).

---

**English summary:** Report vulnerabilities privately via GitHub Security Advisories or a `[SECURITY]` issue
without exploit details; we aim to reply within 7 business days. The **pure** build has no `INTERNET` permission;
the **net** build adds only an optional, manual-only updater (HTTPS download, locally recomputed `.sha256`,
system-installer confirmation — no background checks, no auto-install, no skip-verification path). Since 2.5.0
file access is limited to the picked input file and **one fixed SAF output directory** (no follow-source
output; never writes into the source-pack directory; an unavailable/revoked directory blocks conversion instead
of falling back elsewhere). Onboarding and legal-acceptance records stay on-device; the six legal documents
ship in the APK and are rendered by a self-developed Compose renderer (no WebView, no third-party Markdown
library). Official APKs use the standard public debug keystore, which does **not** prove origin — integrity
comes only from the official release page plus the published checksums; build from source for stronger
guarantees.

**中文版：** [legal/SECURITY.md](../SECURITY.md)
