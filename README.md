# FocusPulse

A privacy-first Android app that tracks your daily screen time, per-app usage, categories and shows smart insights with a beautiful charts UI.

## Features
- Circular goal ring, bar chart, radar/polygon chart
- Per-app ranking with categories (study, work, social, reels, games)
- Smart insights: praises study, warns about reels and overuse
- Background foreground service with periodic collection
- Nightly summary notification
- Fully offline, all data stored in Room on-device
- Settings for daily limit, warning threshold, notifications

## Permissions
- Usage access (required)
- Notifications (Android 13+)

## Build
Use the GitHub Actions workflow **Build APK** (manual trigger). Download the `apk` artifact and install `app-debug.apk`.
