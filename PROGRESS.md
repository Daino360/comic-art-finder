# PROGRESS.md — resume point for any session

## Status (2026-12-23)
- Step 1 (research) **approved** by owner: tiers as in SOURCES.md, eBay licence consequences accepted, public repo, safety filter defaults (feedback ≥ 50, ≥ 98 %) OK.
- **Milestone 1 in progress**: code written (model, sample flavour, list screen, CI, keystore workflow). Not yet built — waiting for the GitHub repo + token from the owner, then iterate on CI until green, then tag `v0.1.0-m1`.
- 2026-12-23: owner asked for the code to test on another PC → exported `C:\Users\dainellis\Downloads\comic-art-finder.zip` (git archive of HEAD, no secrets). Owner may upload it to GitHub from that PC or build with Android Studio there; waiting for build results/errors.
- No local JDK/Android SDK on this PC by design: all builds and tests run in GitHub Actions.

## Standing rules
- GitHub account: **Daino360**, repo `Daino360/comic-art-finder` (public). Never use the default `gh` login on this PC (`stefano-dainelli-ext_kering`, a work account).
- Token: fine-grained PAT, only this repo, saved by the owner at `/home/stedaisdg/daino360-token.txt` (outside the repo). Use it per command (`GH_TOKEN=$(tr -d '\r\n' < ~/daino360-token.txt)` and a git credential helper reading that file). Never print it.
- Owner can't install anything on the PC; owner tests on Android phone only.
- No secrets in the repo; signing key and API keys in GitHub/Cloudflare secrets.
- Never claim a screen works until the owner confirms on the phone.

## Owner to-dos
- [ ] Create repo + token (instructions given 2026-12-23).
- [x] Signing key created 2026-12-23 (run 51336930246); owner to confirm backup kept + artifact deleted.
- [ ] Phone checklist for each milestone (docs/releases/*.md).

## Milestones
- [x] 1 Data model & sample data — v0.1.0-m1, owner confirmed on phone 2026-12-23 ("all works")
- [ ] 2 Search & filters — code written locally 2026-12-23 (core search/filters/aliases/link-out + tests; SearchScreen, FilterSheet, saved searches, Room v2 migration). Not yet built in CI.
- [ ] 3 Detail page
- [ ] 4 Favourites & collections
- [ ] 5 Live sources (backend, eBay)
- [ ] 6 Notifications
- [ ] 7 Release APK + README + final report

## How code reaches GitHub (current)
- Owner declined/has not yet set up the token; owner uploads/edits files via the GitHub website and pastes CI errors. Logs need login, so ask the owner for the `* What went wrong:` block.
- Public API (no login) works for checking runs/steps/annotations and raw files: https://api.github.com/repos/Daino360/comic-art-finder
- Pasting into GitHub's editor at an indented line adds extra indentation → for YAML, give whole-file replacements (copied to C:\Users\dainellis\Downloads) rather than snippets.
- GitHub android.yml == local (verified 2026-12-23). Local-only: doc updates (ARCHITECTURE.md, PROGRESS.md).
- The company PC proxy (Zscaler) blocks APK downloads here; do not try to bypass. Phone downloads are unaffected.
