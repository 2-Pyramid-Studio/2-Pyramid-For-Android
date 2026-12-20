# 2-Pyramid for Android End User Agreement

**Effective date:** 2026-12-20
**Applies to:** individuals or organizations obtaining and using the 2-Pyramid for Android APK.

---

## 0. Relationship to the open-source license (read this first)

The project's **source code and official build artifacts (the APK)** are provided under the **MIT License**;
see [`LICENSE`](../../LICENSE).

- Under MIT you already have the rights to use, copy, modify, merge, publish, redistribute, sublicense and
  sell copies. **This agreement does not revoke or reduce those rights**, nor does it impose restrictions
  beyond MIT. That includes reverse engineering and research to the extent permitted by applicable law;
  the project contains no closed-source "proprietary parts", so no such restriction is added.
- Where MIT and this agreement differ, **MIT controls**.
- This agreement exists only to:
  1. remind you to comply with the **Minecraft EULA** and other third-party rules;
  2. ask you to read and acknowledge this notice, [`DISCLAIMER.md`](./DISCLAIMER.md) and
     [`PRIVACY.md`](./PRIVACY.md) (the first-launch 5-step onboarding asks for an explicit confirmation — see
     section 1);
  3. explain the correct use of the **trademarks**, the **distribution channel**, and the "unofficial" status.

You are encouraged to read those documents before use. **This agreement adds no license conditions beyond
MIT** — exercising your MIT rights does not require accepting it. (If you build from source yourself, this
agreement does not apply to you either.) The onboarding confirmation (section 1) and the fixed output directory
(section 2) do not add conditions beyond MIT either.

---

## 1. First-run onboarding (OOBE) and legal confirmation

On first install, after upgrading to 2.5.0 or later, and after substantive revisions of the legal texts, the app
shows a 5-step onboarding before the main UI: Welcome → Usage notice & legal confirmation → Choose the fixed
output directory → Preferences → Done.

- Step 2 summarises this notice, [`PRIVACY.md`](./PRIVACY.md) and [`DISCLAIMER.md`](./DISCLAIMER.md), and lets
  you open the full text of these three documents; the in-app legal reader covers all six legal documents
  (Chinese / English switchable);
- You must **explicitly tick** "I have read and agree" to continue. The tick only confirms that you have read and
  agreed to those documents; it **adds no conditions beyond MIT** (see section 0). If you disagree you may exit
  or uninstall the app; your rights under MIT are unaffected;
- The acceptance record (onboarding completed, accepted legal version, acceptance time) is **stored only in
  app-private storage on this device** — never uploaded, no network;
- Substantive revisions of this notice / the privacy policy / the disclaimer require a renewed confirmation;
  pure copy-editing does not;
- The onboarding can be replayed from "Settings → Guide & Legal (GUIDE & LEGAL) → Replay onboarding"; replaying
  does not reset settings or history and does not change the original acceptance record.

## 2. Fixed output directory

Since 2.5.0 the app writes conversion output **only** to the **one fixed directory** you pick in the onboarding
or in "Settings → Convert (CONVERT) → Fixed output directory" (a directory chosen through the Android Storage
Access Framework, with a persisted grant):

- the app **never** writes back into the source-pack directory and **never** modifies or deletes your source pack;
- there is no "follow source file" output mode. If no fixed directory is set, or its grant is revoked, or the
  directory was deleted/renamed, the app **blocks** starting a conversion and asks you to re-select — it never
  silently writes somewhere else;
- you can change the fixed directory in Settings; the change only affects later conversions — existing output
  stays as it is;
- name collisions inside the fixed directory are resolved by the system file API by appending `(1)`, `(2)`, …
  rather than overwriting existing files;
- write failures (no space, revoked grant, unavailable directory, …) fail explicitly and keep the reason — they
  are never reported as a misleading "success".

---

## 3. Your responsibilities when using the software

1. **Minecraft terms.** When converting, using or distributing resource packs you must ensure compliance with
   the Mojang Studios / Microsoft EULA and Terms of Service, and with the original pack authors' licenses.
   This software does not judge legality for you.
2. **Lawful use.** Do not use the software to infringe the rights of others or for any illegal activity.
3. **Back up and verify.** Conversion is heuristic and may fail or damage files. Back up the originals and
   verify results in a test environment. Bedrock conversion is experimental and OptiFine CIT conversion is
   off by default (see [`DISCLAIMER.md`](./DISCLAIMER.md)).

## 4. Metadata file in conversion output (2pyr-gen)

A successful **Java Edition** conversion writes a `2pyr-gen.json` at the **pack root** recording the
parameters of that conversion. This behaviour:

- is **on by default** and can be disabled in the conversion options (persisted with your settings); when
  disabled the file is not produced;
- **records**: generator name and version, build number (BUILD), generation time (UTC, RFC 3339, second
  precision), source and target `pack_format`, target version label (when reliably available), and the seven
  conversion switches used (layer fix, shader adaptation, delete shaders, content generation, item definitions,
  OptiFine CIT conversion, delete CIT). It also contains a **neutral note** telling recipients that the file was generated
  by 2-Pyramid, that Minecraft does not read it, and that it can be disabled in the conversion options;
- **contains no personal information**: no file paths, usernames, device names, hardware IDs, UUIDs, IP
  addresses or network information — it describes conversion parameters only;
- exists to make output traceable (which build, with which options) and to provide context for support;
- **is not read by the Minecraft client** and plays no part in loading the pack: it sits at the pack root and
  clients ignore unknown root files;
- **is distributed with the pack**: recipients can see the same conversion parameters (no personal data). If
  that matters, disable the toggle in the conversion options or delete the file afterwards.

## 5. Distribution channel, signing and updates

- The app is distributed as a **sideloaded APK on GitHub Releases**. Every release ships two builds:
  **pure** (fully offline, no network permission) and **net** (includes the optional updater). They are
  feature-identical, share the same signature, and can be installed over each other.
- The **net** build offers an optional, **manually triggered** update check (Settings → About): the update is
  downloaded over HTTPS, re-hashed locally against the Release `.sha256`, and then installed through the
  system installer with user confirmation — **no automatic installs and no background checks**. The **pure**
  build is fully offline; upgrade by manually downloading a new APK and installing it over the old one.
- **Package name**: since 2.3.0 the application ID is `com.two.pyramid.converter`, a **different app**
  from the 2.2.0-and-earlier `com.twopyramid.twofa`; the two cannot be upgraded over each other (they can
  coexist).
- Official APKs are signed with the project's **debug keystore** (this keeps overwrite-installs and
  self-built packages interoperable). That keystore is the standard public debug key shipped with Android
  development tools: **anyone can produce an identically signed package**, so the signature **does not
  prove** provenance or integrity. Download only from this repository's Releases and verify the published
  `.sha256`.
- Building from source does not change this agreement; MIT still controls.
- APKs obtained from unofficial channels are your own responsibility in terms of provenance, integrity and
  safety.

## 6. Trademarks and "unofficial" status

- You may redistribute the software under MIT; keep `LICENSE` and the copyright notice (MIT's only hard
  requirement).
- The "2-Pyramid" name and marks identify this project. Do not imply that a redistribution is officially
  endorsed by 2-Pyramid Studio unless it is an official release.
- The MIT License **grants no trademark rights** in the "2-Pyramid" name or marks; redistributors may use them
  only for reasonable identification.
- This software is **not affiliated with, sponsored by, or endorsed by Mojang Studios / Microsoft**. Do not
  use their trademarks to imply a partnership; refer to Minecraft descriptively only.
- The bundled `UImage` reference assets relate to content owned by Mojang Studios / Microsoft; this project
  claims no ownership and uses them only as conversion reference material (see
  [`THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md)).

## 7. Disclaimer (summary)

The software is provided "as is" without warranty; the authors are not liable for damages arising from use.
The full text is in [`DISCLAIMER.md`](./DISCLAIMER.md). This summary neither replaces the AS IS clause in MIT
nor adds obligations.

## 8. Privacy

**Fully local processing, no account, no telemetry**: your packs never leave the device. The app reads only the
input pack you pick through the system file picker (SAF) and writes only to the **fixed output directory** you
pick in the onboarding or Settings (see section 2); it never writes into the source-pack directory. The
**pure** build has no network permission and never goes online; the **net** build contacts GitHub only when
you manually check for updates, and it uploads no user data (see [`PRIVACY.md`](./PRIVACY.md)). Java-target
output contains a conversion-parameter record by default (`2pyr-gen.json`, no personal data, see section 4,
can be disabled).

## 9. Third-party components

Dependencies are provided under their respective licenses; see
[`THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md).

## 10. Changes and contact

Updates to this agreement are announced in the repository. After **substantive revisions** (e.g. this notice,
the privacy policy or the disclaimer), the first-run onboarding asks for a renewed confirmation (see section 1).
Updates **do not affect** rights you already have
under MIT and add no obligations beyond it. Questions: open an
[Issue](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues).

---

**中文版：** [legal/EULA.md](../EULA.md)
