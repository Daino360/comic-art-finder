# PROGRESS.md — resume point for any session

## Status (2026-12-23)
- Step 1 (research) **approved** by owner: tiers as in SOURCES.md, eBay licence consequences accepted, public repo, safety filter defaults (feedback ≥ 50, ≥ 98 %) OK.
- **Milestone 1 in progress**: code written (model, sample flavour, list screen, CI, keystore workflow). Not yet built — waiting for the GitHub repo + token from the owner, then iterate on CI until green, then tag `v0.1.0-m1`.
- No local JDK/Android SDK on this PC by design: all builds and tests run in GitHub Actions.

## Standing rules
- GitHub account: **Daino360**, repo `Daino360/comic-art-finder` (public). Never use the default `gh` login on this PC (`stefano-dainelli-ext_kering`, a work account).
- Token: fine-grained PAT, only this repo, saved by the owner at `/home/stedaisdg/daino360-token.txt` (outside the repo). Use it per command (`GH_TOKEN=$(tr -d '\r\n' < ~/daino360-token.txt)` and a git credential helper reading that file). Never print it.
- Owner can't install anything on the PC; owner tests on Android phone only.
- No secrets in the repo; signing key and API keys in GitHub/Cloudflare secrets.
- Never claim a screen works until the owner confirms on the phone.

## Owner to-dos
- [ ] Create repo + token (instructions given 2026-12-23).
- [ ] Signing key: KEYSTORE_PASSWORD secret → run "Create signing key" → KEYSTORE_BASE64 secret → backup (README).
- [ ] Phone checklist for each milestone (docs/releases/*.md).

## Milestones
- [ ] 1 Data model & sample data — code written, CI pending
- [ ] 2 Search & filters
- [ ] 3 Detail page
- [ ] 4 Favourites & collections
- [ ] 5 Live sources (backend, eBay)
- [ ] 6 Notifications
- [ ] 7 Release APK + README + final report
