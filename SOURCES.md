# SOURCES.md — how we may legally get each source's data

Research date: **2026-12-23**. Status: **approved by the owner on 2026-12-23. Updated for version 1.1: the owner decided not to integrate eBay, so eBay is now link-out (tier B) and no source is integrated (tier A is empty).**

Evidence labels: **[read]** = the page was fetched and read directly; **[search]** = taken from search-result summaries, not the page itself; **[unverified]** = could not be confirmed (often because the site blocks automated reading — please open it on your phone and check).

## Tiers

- **A — integrated:** official API, data feed, or written permission. Listings appear inside the app.
- **B — link-out:** no permission to collect data. The app shows a button that opens *that site's own search* (or its comic-art section) in the browser. The app and backend never download, parse or store anything from the site.
- **C — excluded:** unsafe, untrustworthy, closed, or not actually a seller of original comic art.

Why link-out is legal: the user's own browser opens a public page the user chose to visit, exactly like typing the URL. Nothing is copied or automated.

## Summary

| Tier | Sources |
|---|---|
| **A** | None at present. (eBay was planned here; the owner decided on 2026-12-23 not to integrate it. Catawiki could become tier A only if its Partner Network approves us and provides a product feed.) |
| **B** | eBay (link only), Heritage, ComicConnect, ComicLink, Hake's, ComicArtFans, 2DGalleries, Catawiki (until feed approved), Invaluable, LiveAuctioneers, Proxibid, Drouot, Artcurial, Millon (incl. Banque Dessinée), Christie's, Daniel Maghen (gallery + auctions), Huberty & Breyne, BD Enchères, Galerie Champaka, Galerie Glénat, Galerie du 9e Art, Tajan, Coutau-Bégarie, Little Nemo, Urania Casa d'Aste, Cambi, Albert Moy, Romitaman, Splash Page Comic Art, Felix Comic Art, Anthony's Comic Book Art, Coollines Artwork, Catskill Comics, El Arte del Cómic (if still open), Mandarake (with warning) |
| **C** | Yahoo! Auctions Japan, general unvetted marketplaces (Etsy, todocoleccion, Facebook groups), Comic Art Collective (domain unreachable), Arludik (closed), Bertolami / Lo Scarabeo / Setdart / Norma (no original-comic-art sales found) |

**Honest consequence:** no source supplies listings, so the real app has no listings of its own. What it offers instead is search buttons for every tier B site and a **Sellers list** (version 1.1) with what we found out about each seller. Real listings can only come from sources that give written permission or a feed. See `docs/permission-emails.md`.

**Note — an existing competitor:** ComicArtTracker.com already aggregates about 400 sites (incl. eBay, Catawiki, ComicArtFans classifieds, Drouot) [read: comicarttracker.com/a-propos-de]. It shows such aggregation is commercially viable via partnerships and affiliate links; it is not a data source for us (no API, and we will not copy it).

---

## Tier A

**Empty at present.** The eBay research below is kept in case the owner changes their mind; none of it is used by the app.

### eBay — Browse API (research only; decided against on 2026-12-23)
- **Access.** Many Buy APIs are "Limited Release", production use for eBay partners only, approved via the eBay Partner Network (EPN) [read: developer.ebay.com/api-docs/buy/static/buy-requirements.html]. On the Buy overview page, **Browse is not marked Limited Release** (Deal, Feed, Offer, Order are) [read: …/buy-overview.html]. Likely a standard production keyset can call Browse; **we will confirm in writing with eBay Developer Support** before relying on it.
- **Rate limit.** 5,000 Browse calls/day by default; can be raised through eBay's "Application Growth Check" [read: developer.ebay.com/develop/api/buy/api_call_limits].
- **Auth.** OAuth client-credentials token (valid 2 h), requested by the backend only. App ID / Cert ID stay in backend secrets, never in the APK.
- **Category.** Original Comic Art = **3984** [search; to confirm via eBay Taxonomy API]. Sub-types (Cover, Interior Page, Splash, Sketch, Strip, *Print*…) are a "Type" item aspect inside 3984. We exclude Type = Print.
- **Seller data available.** `username`, `feedbackScore`, `feedbackPercentage`, `sellerAccountType` [search: SDK docs generated from eBay's spec]. **No account-age field** found in Browse [unverified] — so "account history" is limited to what feedback shows.
- **Licence rules that shape the app** [read: eBay API License Agreement, developer.ebay.com/join/api-license-agreement, version archived 2026-08-16]:
  1. eBay content "may not be co-mingled or combined with non-eBay Content… must be visually isolated from third-party listings." → **eBay results are shown in their own tab/section, and eBay items are never merged with duplicates from other sources.**
  2. Listing data shown must be **no more than 6 hours old**; otherwise the app must say how old it is. → backend re-checks every eBay item at least every 6 h; the app shows "checked X ago" and hides items older than 6 h when offline-labelled.
  3. Content must be deleted once it is no longer public on eBay. → **sold/removed eBay favourites keep only your private notes, the link and the fact that it ended — not eBay's title, images or price.** (This narrows the "snapshot of sold listings" feature for eBay items.)
  4. No price suggestion/modelling, no aggregated seller-performance statistics, no framing eBay pages. → the "suspiciously low price" flag will use **only thresholds you set per artist**, never statistics computed from eBay data. We will ask eBay Support to confirm this is acceptable.
  - Images: shown hot-linked from eBay with the eBay name and a link to the listing (Public Display rules).
- **Marketplace Account Deletion.** Mandatory for every keyset: an HTTPS endpoint answering eBay's challenge and accepting deletion notifications [read: developer.ebay.com/develop/guides-v2/marketplace-user-account-deletion/…]. The backend implements it. (We store seller usernames, so we subscribe rather than opt out.)
- **Sandbox.** Exists, but has little realistic data. Development uses sandbox + clearly labelled sample data.
- **Affiliate tracking.** EPN members can pass a campaign ID so outbound clicks earn commission; optional.

**Getting production access — steps for you (all in a browser):**
1. Create an eBay developer account at developer.ebay.com (free) → create an application → you get Sandbox and Production keysets.
2. Production keyset activation requires the account-deletion endpoint URL — I'll give you the backend URL once deployed.
3. Join the eBay Partner Network (partnernetwork.ebay.com, free).
4. Send eBay Developer Support the questions in `docs/permission-emails.md` (§ eBay) — whether Browse needs the Buy API application for this use, and whether our price-flag design is acceptable.
5. If they say the Buy API application is needed: submit it via EPN (reply with screenshots and a data-flow description I'll prepare; EPN answers within ~10 business days), then open the "Buy API Production Access" support ticket.

### Catawiki — via Partner Network feed (pending)
- No public API [search: apis.io/providers/catawiki]. Unofficial scrapers exist; we won't use them.
- Terms of use: **[unverified]** (site blocks automated reading — please check catawiki.com/en/help/terms on your phone).
- robots.txt (archived copy 2025-07-01, live copy blocked) disallows lot-id and facet URLs for all bots [read, possibly stale].
- **Catawiki Partner Network** (run on Partnerize) offers banners, links and **product data feeds** in several languages; Catawiki approves each publisher [search: catawiki.com/…/partner-network, affilitizer.com].
- → **Tier B now; becomes A if the partner application is approved and the feed licence allows display in an app.**
- Caution: Catawiki's "original comic art" category also contains lithographs/silkscreens [search], so the print/reproduction filter applies to it too.

## Tier B — auction houses and marketplaces

Search URLs marked *tested* returned results without login when fetched once by the researcher; all still need checking on the phone.

| Source | Key evidence | Link-out URL (`{q}` = URL-encoded search term) | Permission contact |
|---|---|---|---|
| **Heritage Auctions** (USA, market leader; Frazetta record $13.5M, 2025) | Auction terms §39: "All images, descriptions, sales data, and archival records are the exclusive property of Auctioneer" [read: ha.com/c/s/d/terms-and-conditions.pdf]. Sued Christie's/Collectrium over scraping in 2016 [search]. Website ToS blocked [unverified]. robots.txt: Crawl-delay 15. | `https://comics.ha.com/c/search-results.zx?N=0&Ntt={q}` [unverified pattern] | Unverified (contact page blocked) |
| **ComicConnect** (USA) | User Agreement (ix): no "robot, spider, scraper, or other automated means… without express written permission" [read] | `https://www.comicconnect.com/browse/category/original-art?search={q}` [tested] | support@comicconnect.com |
| **ComicLink** (USA) | Buying terms forbid "screen scraping… database scraping" and "any collection or use of any product listings, descriptions or prices" [read] | `https://www.comiclink.com/Auctions/search.asp?where=auctions&artist={q}&ItemType=CA` [tested] | support@comiclink.com |
| **Hake's** (USA) | No scraping clause found; robots.txt disallows `/search` for bots (fine for a human click) [read] | `https://www.hakes.com/search?search={q}` [tested] | hakes@hakes.com |
| **ComicArtFans** (USA, main collectors' community) | ToS: "No part of the ComicArtFans.com website can be copied, scraped, crawled, or repurposed without the express written consent…" — also covers hosted dealer sites [read] | For sale: `https://www.comicartfans.com/forsalesearchresult.asp?txtSearch={q}` [tested] | comicartfans.com/contact.asp |
| **2DGalleries** (France) | No anti-scraping clause; claims database rights (French/EU law); robots allows search bots [read] — best candidate for permission | `https://www.2dgalleries.com/browse/forsale?q={q}` [tested] | admin@2dgalleries.com |
| **Catawiki** | see Tier A section | category page `https://www.catawiki.com/en/c/1569` [search] | Partner Network |
| **Invaluable** | ToS §5.2 bans robots/spiders and "manual process to monitor or copy" [read] | `https://www.invaluable.com/search?keyword={q}` [tested] | — |
| **LiveAuctioneers** | Terms ban automated access without written permission [read] | `https://www.liveauctioneers.com/search/?keyword={q}` [tested, JS page] | — |
| **Proxibid** | Terms PDF unreadable [unverified] | `https://www.proxibid.com/asp/SearchAdvanced_i.asp?search={q}` [tested] | discover.proxibid.com/contact-us |
| **Drouot / DrouotOnline** (France, platform for many regulated houses) | BD category ~4,000 lots [read] | `https://drouot.com/fr/c/27/bandes-dessinees` (no keyword URL found) | — |

## Tier B — dealers and galleries (proposed list with reputation evidence)

No dealer offers an API or feed. All are link-out. "Search" = keyword URL found; otherwise the button opens the original-art section.

**France / Belgium**
| Name | Reputation evidence | Link |
|---|---|---|
| Artcurial (Paris, auction) | Dedicated BD department; Hergé records €3.2M (2021), €2.16M (2023) [read: artcurial.com/specialites/bandes-dessinees] | specialty page |
| Millon (Paris/Brussels, auction, since 1928) | BD department ~18 years; absorbed Banque Dessinée [read: millon.com/nos-specialites/bandes-dessinees] | specialty page |
| Christie's Paris (auction) | Comics department since 2014, Hergé €607,500 (2018) [read] | department page |
| Daniel Maghen (Paris, gallery since 2003 + auctions since 2019) | Sale 28 Nov 2026 totalled €4.1M [read: actualitte.com; danielmaghen-encheres.com] | danielmaghen.com |
| Huberty & Breyne (Brussels/Paris, since 1985) | Regular BRAFA exhibitor; experts for Christie's & Millon [read: brafa.art] | hubertybreyne.com |
| BD Enchères (Liège, auction) | Uderzo cover €1,474,500, Sep 2026 (Le Monde, Le Figaro) [read] | bdencheres.be |
| Galerie Champaka (Brussels) | Active, exhibition Dec 2026 [read] | champaka.com |
| Galerie Glénat (Boulogne-Billancourt) | Publisher's gallery since 2013, online shop [read] | galerie-glenat.com/oeuvres/ |
| Galerie du 9e Art (Paris) | Large priced stock with sold/available status [read] | galerie9art.fr |
| Tajan (Paris, auction) | BD sales 20+ years, first manga sale 2025 [read] | tajan.com/fr/specialites/bandes-dessinees/ |
| Coutau-Bégarie (Drouot, auction) | Regular BD/manga sales — mixed lots, many prints [read] | coutaubegarie.com |

**Italy**
| Little Nemo (Turin, auction + gallery) | ~94 auctions since 2006 [read: littlenemo.it] | littlenemo.it |
|---|---|---|
| Urania Casa d'Aste (Parma) | Auction house dedicated to original comic art since 2013 [read: uraniaaste.com, Fumettologica] | uraniaaste.com |
| Cambi (Milan, auction) | "I Maestri del Fumetto e dell'Illustrazione" department [read] | cambiaste.com department page |

**Spain** — thin market (most Spanish originals sell in Paris/Brussels).
| El Arte del Cómic (Madrid gallery, est. 2014) | Reported as Spain's first comic-originals gallery; Manara show 2018 [read: RTVE] — **still open in 2026 unverified** | — |
|---|---|---|

**USA**
| Albert Moy | In the hobby since 1984; represents Jim Lee, Bruce Timm, Cooke estate [read] | albertmoy.com |
|---|---|---|
| Romitaman (Mike Burkey) | Dealer since 1996; collection exhibited at Society of Illustrators 2023 [read] | romitaman.com |
| Splash Page Comic Art (Mark Hay) | Artist rep since 2002 [read] | splashpageart.com |
| Felix Comic Art | Exclusive rep for Chiang, Pope, James Jean [read] | felixcomicart.com |
| Anthony's Comic Book Art (Anthony Snyder) | Long-standing dealer (moved from anthonysnyder.com) [read] | anthonyscomicbookart.com |
| Coollines Artwork | 20+ years, 100% eBay feedback [read] | coollinesartwork.com |
| Catskill Comics (Scott Kress) | Dealer/rep since 2001 [read] | catskillcomics.com |

*Domain names for Romitaman, Splash Page, Felix, Catskill, Champaka and Glénat were not individually confirmed; I will verify each link before it goes into the app.*

**Latin America** — no reputable specialist found. Warning: 900+ Alberto Breccia originals were stolen in the mid-2000s and 36 series are still missing [read: serargentino.com] — Breccia listings get a provenance note.

**Japan**
| Mandarake | Keyword search `https://order.mandarake.co.jp/order/listPage/list?keyword={q}&lang=en` [read]. **Warning shown in app:** sold improperly acquired Hirokane manuscripts (2003, returned after a lawsuit) and a reportedly stolen *Ai to Makoto* page (2018) [read: Wikipedia, Anime News Network]. | Tier B with warning |
|---|---|---|

Background: in Japan, manga pages normally belong to the artist (publishers only borrow them), so many genga on the market lack clean provenance. Owning a drawing does not include the right to publish its image online [read: en.genga.net].

## Tier C — excluded

| Source | Reason |
|---|---|
| Yahoo! Auctions Japan | Reported outlet for stolen manga manuscripts (e.g. a publisher's "lost" Gundam illustration, 2023) [search/blog reports, not primary press] |
| Etsy, todocoleccion, Facebook groups, generic marketplaces | Unvetted; prints sold as originals are common |
| Comic Art Collective | Domain did not resolve; cannot verify |
| Arludik (Paris) | Appears closed (no activity after ~2017) |
| Bertolami, Lo Scarabeo, Setdart, Norma Comics | No original-comic-art sales found (not dealers in this field) |

eBay is *not* excluded but carries real risk: collector forums document many fakes there (traced copies of ComicArtFans scans, fake "production art") [read: boards.cgccomics.com topics 339004, 468603]. Hence the strict safety filter below.

## eBay safety filter (NOT implemented — only needed if eBay is ever integrated)

An eBay listing is shown only if **all** pass:
1. Category 3984 and item aspect Type ≠ Print.
2. Seller feedback score ≥ 50 **and** positive feedback ≥ 98.0 % (configurable).
3. No exclusion word in title or short description, in EN/FR/IT/ES/DE/JA/PT: print, reprint, reproduction, repro, giclée/giclee, copy, facsimile, "after", "in the style of", "inspired by", lithograph, poster, AI-generated, "AI art", Stable Diffusion, Midjourney… (e.g. FR *reproduction, tirage, sérigraphie, d'après, dans le style de*; IT *riproduzione, stampa, copia, alla maniera di*; ES *reproducción, lámina, copia, al estilo de*; DE *Druck, Kunstdruck, Nachdruck, Kopie*; JA 複製, 印刷, プリント, レプリカ, 複製原画).
4. Not reported/hidden by you (listing or seller).

A listing is **flagged** (shown with a warning, not hidden) if its price is below a threshold you set for a well-known artist. The app never says "authentic" or "certified"; it shows which checks passed and a buyer-safety note.

## Things you need to check on your phone (sites blocked our research)
1. Heritage website terms (ha.com → footer → Terms of Use) and whether the search link above works.
2. Catawiki terms (catawiki.com → Terms) and catawiki.com/robots.txt.
3. Whether El Arte del Cómic (Madrid) is still open.
4. Each link-out button, on the phone (part of the manual checklist). Automated checks of sites that block automated visitors (eBay, Heritage, ComicLink, Catawiki, Tajan) were deliberately not attempted, so their addresses are untested.
