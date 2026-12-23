# Progress

## Status
Version 1.1 prepared 2026-12-23 (not yet built in CI or tested on a phone): Sellers list, eBay code removed, translatable notification channel names, docs brought up to date.

Version 1.0 (milestones 1–7) is built and released; its limits are below.

## Not done
- Integrated eBay and the backend (dropped by the owner on 2026-12-23). The app therefore has **no real listings**: no seller gives a feed or permission yet.
- Report button (only hiding), collections, price-drop alerts, server push.
- Saved searches, followed names and notification choices are not in the backup.
- Favourites of a listing that disappears are not kept as a snapshot.
- Link-out addresses of sites that block automated visitors (eBay, Heritage, ComicLink, Catawiki, Tajan) were never tested; check them on a phone.

## Ideas for the next version
- "Add a piece I found": share a link from the browser to the app and fill in title, artist, price by hand, so favourites, notes and alerts work with real pieces without copying anything from a seller.
- Ask sellers for permission (drafts in `docs/permission-emails.md`); 2DGalleries is the best first candidate.

## Working method
Files are uploaded through the GitHub website; GitHub Actions builds and tests. The next release tag should be `v1.1.0` (the tag `v.0.1.0-m7` has a typo and produced APK names starting with a dot).
