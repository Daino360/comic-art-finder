# Comic Art Finder

An Android app that brings listings of **original** comic art (never prints or reproductions) from many sources into one searchable catalogue, with price and a link to the seller. The app sells nothing.

- Which sources are integrated and which are link-out only: [SOURCES.md](SOURCES.md)
- How it is built: [ARCHITECTURE.md](ARCHITECTURE.md)
- Where the work stands: [PROGRESS.md](PROGRESS.md)

> Version 1.2. eBay is a link button only, with no integration. **No seller shares its listings with the app**, so the normal app has no listings of its own: it offers search, a **Sellers list** (what we found out about 35 sellers, with buttons to their websites), favourites and settings. The SAMPLE app shows every feature with invented data. Real listings need permission from the sellers (see `docs/permission-emails.md`).

## Features

- Search that forgives other spellings and sound-alikes (Mobius finds Moebius), understands pen names and part of a name, and suggests “Also try” names. Filters, sorting, saved searches and buttons to sellers’ websites (under the results).
- A picture for every listing in the results list, and zoomable pictures on the detail page (only for listings whose source allows showing them).
- **Sellers list:** 35 auction houses, galleries, dealers and platforms, grouped by region, with what we found out about each, warnings where needed, and buttons to open their site or search it.
- Detail page with images, zoom, all stated fields, similar pieces and hiding.
- Favourites with notes, and backup of favourites, notes and hidden items.
- Following, and notifications for matches and auctions ending within 24 hours (checked about every 6 hours).

## Install the app on your phone

1. On the phone, open **github.com/Daino360/comic-art-finder/releases**.
2. Under the newest release, tap **Assets** and download:
   - `comic-art-finder-<version>-SAMPLE.apk` — test build with invented sample listings (red banner), or
   - `comic-art-finder-<version>.apk` — the real app (no listings until a source supplies them).
   Both can be installed side by side.
3. Open the downloaded file. The first time, Android asks you to allow installs from your browser: tap **Settings → Allow from this source**, go back, tap **Install**.
4. If Play Protect warns about an unknown app, choose **More details → Install anyway**. (The app is not on the Play Store.)

Updates: download the newer APK and install it over the old one. Your data is kept because every build is signed with the same key.

## One-time setup: the signing key (no software needed)

Android only installs an update if it is signed with the same key as the installed app. The key is created once, inside GitHub, and stored in GitHub secrets.

1. **Choose a password** of at least 16 characters (e.g. let your password manager generate one). Save it in your password manager now.
2. On github.com open the repo → **Settings → Secrets and variables → Actions → New repository secret**.
   Name: `KEYSTORE_PASSWORD`, Secret: the password → **Add secret**.
3. Open the **Actions** tab → **Create signing key (run once)** → **Run workflow**. Wait ~1 minute until it is green.
4. Open that run, scroll to **Artifacts**, download **signing-key-backup** (a zip). It contains:
   - `comic-art-finder-signing-key.p12` — the key,
   - `KEYSTORE_BASE64.txt` — the same key as text,
   - `README.txt` — fingerprint and reminders.
5. Open `KEYSTORE_BASE64.txt` (Notepad), select all, copy. Create another secret: Name `KEYSTORE_BASE64`, Secret: paste → **Add secret**.
6. **Back up** the zip to a private place you control (personal cloud drive, or attach it to the password-manager entry). Then delete the downloaded copy from the PC's Downloads folder and, on the run page, delete the artifact (bin icon). It also expires by itself after 1 day.

Security notes: the repo is public, so for that one day anyone signed in to GitHub could download the artifact — but the key file is encrypted with your password, which never leaves GitHub secrets and your password manager. If you lose the key or password, a new key means uninstalling the app once (losing local favourites unless you exported a backup). The workflow refuses to run a second time once `KEYSTORE_BASE64` exists.

## Repository layout

| Path | What |
|---|---|
| `core/model` | Pure Kotlin data model and logic (currency conversion, later filters, safety filter…). JVM unit tests. |
| `app` | Android app (Compose UI, Room cache). Flavour `sample` = invented test data; flavour `live` = real data only. |
| `app/src/sample` | Everything sample-only. Not part of the release build; CI checks this on every build. |
| `.github/workflows` | `android.yml` (tests, lint, APKs, GitHub Releases on `v*` tags), `make-keystore.yml` (one-time key). |
| `docs/permission-emails.md` | Draft emails to ask sources for permission. |

## Building

Everything builds in GitHub Actions: each push runs the unit tests and lint and builds both APKs (downloadable from the run page under *Artifacts* for 14 days). Pushing a tag such as `v0.1.0-m1` publishes a GitHub Release.
