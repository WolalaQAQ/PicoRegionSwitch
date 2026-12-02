# Changelog

## [0.6.1] - 2026-12-02
### Features
- Redesign the headset panel in a warm-dark theme tailored for PICO 4 Pro 2D panels, with serif headings, monospace technical status fields, enlarged raycast-friendly controls (≥52dp), custom confirmation dialogs, and hover/focus visual feedback.
- Add an original geometric adaptive icon and 192×192 PNG fallbacks (globe with dual switching arcs) and compile `headset/res` resources automatically in `tools/build.py`.
- Clear the panel's PackageManager parse cache (`PicoRegionSwitch-*`) and PICO Dock `.APP_ICON` caches during Magisk installation so updated icons and metadata take effect on the next boot.
- Rewrite user and developer documentation with full English/Chinese parity and add community links.
### Design Rationale
- Because Magisk pins mounted system directory timestamps, clearing only the panel's parse cache entry and PICO's version-keyed `.APP_ICON` files ensures icon and UI updates reload cleanly without forcing a full-device package cache rebuild.
- Extend `tests/test_source_contract.py` to validate PNG chunks directly so image assets remain free of stray metadata while keeping full text checks across source files.
### Notes & Caveats
- Panel-side UI, icon, installer cache handling, and documentation update only; the switching engine, audited `services.jar` patch, eight-app profiles, data banks, and zero-permission panel contract remain unchanged from `v0.6.0`.
- Existing `v0.6.0` users can flash the `v0.6.1` ZIP directly in Magisk and reboot once; banks, active region, and account data are preserved.

## [0.6.0] - 2026-11-09
### Features
- Independent MIT-licensed source project for the eight-app offline CN/global switcher.
- Integrate first-install backup, identical-CN APK staging, interrupted-preparation recovery and first-boot verification into the single Magisk ZIP.
- Preserve each supported headset's original CN versions as its return profile; retain separate CN/global data banks and version-pinned switch recovery.
- Add portable builds, host fault tests, locked vendor inputs and tag-triggered CI/Release workflows.
- Set a PMS-readable SELinux label on retained APKs and wait up to 30 seconds for the observed persistent-process startup transition, retaining the full final health checks.
### Design Rationale
- Preserve existing CN code/data compatibility instead of forcing the maintainer's CN app versions onto every headset.
- Reinstall identical CN APKs before loading the Fitness overlay so the first reboot keeps CN code active; verify the new boot before enabling switches.
- Keep vendor originals outside Git and keep release signing credentials out of PR jobs and artifacts.
### Notes & Caveats
- Stable release for the audited PICO 4 Pro / CN OS 5.13.7 baseline. Root and Magisk are prerequisites; unsupported initial APK identities are rejected.
- First installation from an uninitialized tool state, pre-boot recovery, first-boot verification, both switching directions, post-resume rollback and overlay removal/startup have hardware acceptance on the supported CN update combination. Other stock APK combinations were not individually installed; a failed boot was not deliberately induced.
- Official APKs retain their signatures and copyright terms. The module does not upgrade the OS or change base regional properties.
