# ARCHITECTURE.md

## What is actually built (version 1.1)

The app runs entirely on the phone. **There is no backend and no server, and eBay is not integrated** (owner decision, 2026-12-23).

- **Data model and logic** (`core/model`, plain Kotlin, unit-tested on the JVM): listing model with "unknown" for unstated values, currency conversion, search with aliases and typo tolerance, filters, sorting, "similar pieces", alert matching, and the list of sellers with what we found out about each (`LinkOut.kt`).
- **App** (`app`, Jetpack Compose and Material 3): search screen, filter sheet, saved searches (Room database), detail page with zoomable images, favourites with notes and backup file (saved on the phone), settings (follow names, notification choices, hidden listings and sellers), **Sellers list**, local notifications checked about every 6 hours by Android's job scheduler.
- **Two flavours:** `sample` contains 12 invented, clearly labelled listings and test exchange rates; `live` contains no listings. CI fails the build if sample data appears in the real APK.
- **Where real listings could come from:** only from a seller that gives written permission or a feed (drafts in `docs/permission-emails.md`). That would need a small backend, which is described below as the original plan.
- **Privacy:** no account, no analytics, nothing leaves the phone except opening a seller's website in the browser.

- **Search:** in memory on the phone. Exact words and aliases first (also part of an alias name); only if nothing matches, spelling slips and sound-alikes (`Phonetic` key plus an edit-distance limit). `alternativeNames` gives the “Also try” names used for the sellers’ own sites.
- **Pictures:** `ImageLoader` loads app files (`asset:`) or web addresses, scaled down and cached; the list shows the first picture of each listing.

Known limits: no collections or report button yet, no price-drop alerts, backup excludes saved searches, followed names and notification choices, and favourites of a listing that disappears are not kept as a snapshot.

---

## Original plan (not built: backend, eBay, push) — kept for reference


## 1. Big picture

```
 eBay Browse API ──┐                                     ┌── Android app (Kotlin, Compose)
 ECB FX rates  ────┤  Cloudflare Worker (backend)        │   • downloads the catalogue (delta sync)
 Catawiki feed ────┘  • cron collectors (rate-limited)   │   • searches & filters LOCALLY (Room + FTS)
  (if approved)       • normalise, safety filter, dedup  │   • favourites, collections, notes (local only)
                      • D1 database (SQLite)  ───────────┤   • computes notifications locally
                      • GET /v1/sync?since=…  (JSON)     │   • link-out buttons for tier B sites
                      • eBay account-deletion endpoint   │
                      • FCM "catalogue updated" push ────┘
```

Key design choice: **the app holds the catalogue and does search, filtering and notification matching on the phone.**
- **Privacy:** the server never sees what you search, favourite or follow. No account, no device registry. Push uses one public FCM topic ("catalogue-updated"), so the server stores no device tokens.
- **Offline:** favourites, collections and the whole last-synced catalogue work offline.
- **Simple and cheap backend:** it only collects and serves a change feed.
- Expected size: a few thousand filtered eBay listings (well under 50k rows, a few MB compressed).

## 2. Android app

- Kotlin, Jetpack Compose, Material 3 (light/dark, dynamic colour on Android 12+), Room, WorkManager, Kotlin coroutines/Flow, Coil for images, OkHttp + kotlinx.serialization. Simple manual dependency container instead of Hilt (fewer build moving parts; decided in milestone 1).
- minSdk 28 (Android 9), compileSdk 37.2, targetSdk 36, AGP 9.5.3, Kotlin 2.5.0, Gradle 9.9.4 (versions checked against Google Maven / Maven Central on 2026-12-23).
- All UI text in `strings.xml` (English), plural resources, no hard-coded strings → ready for translation.
- Modules:
  - `:core:model` — pure Kotlin data model + logic (filters, sorting, aliases/fuzzy matching, currency conversion, safety-filter rules, notification triggering). Unit-tested on the JVM, no Android needed.
  - `:app` — Room database, sync client, repositories, backup export/import, Compose UI, WorkManager workers, notifications. (A separate `:core:data` module was dropped as unnecessary for an app this size.)
- Build variants:
  - `debug` + flavour `sample`: includes clearly labelled **SAMPLE DATA** (every title starts "SAMPLE –", source "Sample data (not real)", links to example.com). Lives in `src/sample/` so it is physically absent from the release build; a CI test fails the build if the release APK contains sample strings.
  - `release`: real backend only, signed with your key.

### Screens
1. **Search** — single box (artist, character, comic), autocomplete from the alias dictionary, typo tolerance. Results in two clearly separated sections: *eBay* and *Other sources* (eBay licence requires isolation). Under the results: *Search on other sites* — link-out buttons for every tier B source.
2. **Filters** (bottom sheet, combinable): price range + currency, type, colour, publication-year range, language, country, publisher, signed, certificate, sale format, auction ending within N hours, source. Sort: newest, price ↑/↓, ending soonest. Save as a named saved search.
3. **Detail** — image gallery with pinch-zoom, every field ("unknown" shown as such), source + trust panel (which safety checks passed, buyer-safety note, any warnings), "View on seller's site", last-checked time, similar pieces (same artist/series/character), report/hide listing or seller.
4. **Favourites & collections** — save any listing; create/rename/delete collections; a piece can be in several; private notes; ended/removed listings kept and marked (for eBay only your notes + link, see SOURCES.md); export/import a JSON backup file via Android's file picker.
5. **Following & notifications settings** — follow artist / character / comic / saved search; switches for each notification type; list of hidden listings/sellers.

### Search, aliases, typo tolerance
- Implemented in `:core:model` (`model/search/`), in memory over the Room-cached catalogue (decided in milestone 2: simpler than SQLite FTS, one code path that is fully unit-tested, fast enough for tens of thousands of listings).
- Searched fields: artists, characters, comic title, series, publisher, title. Text is normalised (lower case, accents removed).
- `aliases.json` (in `core/model/src/main/resources`) maps canonical names to variants (Moebius ↔ Jean Giraud ↔ Gir; Topolino ↔ Mickey Mouse; Tintin ↔ Kuifje…). A query equal to any name of a group also searches all the group's names. Later updatable from the backend.
- Every word must match a word of the listing; the last word may be a prefix (search-as-you-type).
- Typo tolerance only if nothing matches exactly: optimal-string-alignment distance ≤ 1 for 4–7 letters, ≤ 2 for 8+, none for ≤ 3; "Did you mean …?" from the alias dictionary.
- Filters treat "unknown" as not matching a set filter (no guessing). Price filter/sort convert with the exchange rates; listings without a price or without a rate are excluded from price filters and sorted last.

### Notifications (all computed on the phone)
- Triggers: (a) new listing matches something followed or a saved search; (b) favourite's price drops (compared in the listing's original currency); (c) followed/favourite auction ends within the chosen lead time (default 3 h).
- WorkManager periodic sync (every 1–3 h, battery-friendly); the FCM "catalogue-updated" push just wakes a sync sooner. Auction reminders are one-shot WorkManager jobs scheduled for end-time minus lead time.
- **Never twice:** a `notified(listingId, type)` table; a price-drop alert fires again only if the price drops below the previously notified price.
- **Grouping:** one summary notification per type per sync ("5 new pieces by Moebius, Hergé…"), using Android notification groups.
- Each type has its own Android notification channel and in-app switch.

## 3. Backend — Cloudflare Workers + D1 + Cron Triggers

- **Cost: $0/month** on the free plan (100k requests/day, 5 cron triggers, D1 500 MB per database; no card needed). If limits are hit, Workers Paid is $5/month — I will tell you before anything requires it.
- TypeScript, deployed from GitHub Actions with `wrangler` and a Cloudflare API token stored in GitHub secrets.
- Secrets (Cloudflare Worker secrets, set from GitHub Actions): eBay App ID / Cert ID, eBay verification token, FCM service-account JSON. **Nothing secret in the APK.**
- Cron jobs:
  - every 30 min: eBay search for new items in category 3984 (paged), normalise, safety filter, upsert;
  - every 2 h: re-check all stored eBay items with `getItems` (20 per call) → keeps everything < 6 h old; delete ended/removed items' eBay content;
  - daily: ECB reference rates → `fx_rates` table (ECB credited in the app's About screen).
- Budget check: ~48 searches × ~5 pages + 12 refreshes × ~150 calls ≈ 2,000 eBay calls/day, under the 5,000 limit. A hard counter stops collection at 4,500/day.
- Endpoints: `GET /v1/sync?since=<cursor>` (changed + deleted listing IDs, gzip), `GET /v1/aliases`, `GET /v1/fx`, `GET|POST /ebay/account-deletion`.
- Normalisation: map eBay fields + item aspects (Type, Artist, Character, Publisher, Year, Signed, COA…) into the data model; anything not stated → `unknown`. Never inferred from images or guessed.
- **De-duplication** (for non-eBay integrated sources, e.g. Catawiki once approved): same piece if normalised artist + comic/series + issue + page number match, or near-identical title + same dimensions; merged record keeps every source link. eBay records are never merged with non-eBay ones (licence).

## 4. Data model (one `Listing` record)

title · artists[{name, role: penciller|inker|colourist|cover artist|unknown}] · characters[] · comicTitle · series · issue · pageNumber · publisher · country · language · publicationYear · artworkYear · type (interior page|cover|splash|double page|strip|sketch|commission|illustration|storyboard|unknown) · colour (b&w|colour|mixed|unknown) · technique · dimensions · signed (yes|no|unknown) · certificate (yes|no|unknown) · price {amount, currency} · convertedPrice {amount, currency, rateDate} · saleFormat (fixed price|auction|price on request|sold) · auctionEndTime · source · sourceTier · url · images[] · firstSeen · lastChecked · safety {checksPassed[], warnings[]} · links[] (all sources after merge).

Every optional field is a sealed `Known(value) | Unknown` type, so "unknown" cannot be confused with a real value.

## 5. CI/CD (GitHub Actions)

- `android.yml` — on every push: unit tests, lint, build debug-sample APK. On tag `v*`: build signed release APK and publish it to **GitHub Releases** (milestone test APKs are published as pre-releases).
- `backend.yml` — tests (vitest) and deploy to Cloudflare on main.
- `make-keystore.yml` — run **once**, manually: generates the signing key inside the runner, and uploads it as an encrypted, 1-day artifact for you to download as the backup. You then paste it into secrets and delete the artifact. (Detailed steps in README.) Same key for every build so updates install over old versions.
- Repo public → GitHub Actions is free and unlimited; private → ~2,000 free minutes/month (enough).
- Android 2027 change: Google is rolling out "developer verification" for sideloaded apps from 2027; the free limited-distribution registration (no ID, up to 50 devices) should cover you. README will include steps.

## 6. Milestones (each ends with tests green + an installable APK on GitHub Releases)

1. **Data model & sample data** — project skeleton, CI, keystore, data model, sample flavour, list screen.
2. **Search & filters** — FTS, aliases, typo tolerance, all filters, sort, saved searches, link-out buttons.
3. **Detail page** — gallery + zoom, trust panel, similar pieces, report/hide.
4. **Favourites & collections** — collections, notes, ended-listing snapshots, backup export/import.
5. **Live sources** — Cloudflare backend, eBay sandbox → production when approved, ECB FX, sync.
6. **Notifications** — follows, triggers, grouping, FCM wake-up.
7. **Release APK** — final hardening, README, final report.

Unit tests required by "done": filtering, de-duplication, currency conversion, eBay safety filter, notification triggering (Kotlin JVM tests + backend vitest).

## 7. What you will need to do (all in a browser or on the phone)
- Create the GitHub repo on **Daino360** + a fine-grained token for that one repo (I'll guide you).
- Run the "make keystore" workflow once and keep the backup file safe.
- Create free accounts: Cloudflare, Firebase (Spark plan, no billing), eBay developer + EPN.
- Send the permission emails you choose.
- Install each test APK and go through the short phone checklist.

## 8. Decisions I need from you
1. Approve tiers in SOURCES.md (or move sources around).
2. Accept the eBay licence consequences: separate eBay section, no cross-merging with eBay, reduced snapshots for ended eBay favourites, manual price thresholds.
3. Public or private repository.
4. Safety filter defaults: feedback ≥ 50 and ≥ 98 % OK?
