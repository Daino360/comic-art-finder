package io.github.daino360.comicart.model.search

import java.net.URLEncoder

enum class Region { WORLDWIDE, FRANCE_BELGIUM, ITALY, SPAIN, USA, JAPAN }

enum class SellerKind { AUCTION_HOUSE, GALLERY, DEALER, MARKETPLACE }

enum class LinkOutWarning {
    /** Original manga pages sold here have been reported as stolen or improperly acquired. */
    PROVENANCE_RISK,

    /** Many fakes, traced copies and prints are reported; check every seller and listing. */
    FAKES_COMMON,

    /** Lots mix original art with prints; check each lot. */
    PRINTS_MIXED_IN,
}

/**
 * A seller or platform we list in the app. None of them shares its listings with this app (tier B in
 * SOURCES.md): the app never downloads or copies their data. A button opens the site's own search (when
 * it has a search URL) or its original-art section, in the phone's browser.
 */
data class LinkOutSource(
    val id: String,
    val name: String,
    val region: Region,
    val kind: SellerKind,
    /** ISO 3166-1 country of the seller, if it is tied to one country. */
    val country: String?,
    /** What we found out about this seller (English; every statement comes from the research in SOURCES.md). */
    val about: String,
    /** Search URL with `{q}` where the URL-encoded query goes; null if the site has no usable search URL. */
    val searchUrl: String?,
    /** Page opened when there is no search URL (or no query). */
    val sectionUrl: String,
    val warning: LinkOutWarning? = null,
) {
    fun urlFor(query: String): String {
        val q = query.trim()
        if (searchUrl == null || q.isEmpty()) return sectionUrl
        return searchUrl.replace("{q}", URLEncoder.encode(q, "UTF-8"))
    }

    val supportsSearch: Boolean get() = searchUrl != null
}

/**
 * The sellers from SOURCES.md (tier B). Domains were checked on 2026-12-23. Search addresses of sites that
 * block automated visitors could not be tested by us and must be checked on a phone.
 * "Reported" means the figure comes from press coverage, which we did not verify independently.
 */
object LinkOutSources {
    val all: List<LinkOutSource> = listOf(
        // ---- Marketplaces and auction platforms
        LinkOutSource(
            "ebay-web", "eBay", Region.WORLDWIDE, SellerKind.MARKETPLACE, null,
            "The biggest marketplace; has an “Original Comic Art” category. Collector forums document many fakes, " +
                "including traced copies of pages from ComicArtFans. Prints are sold in the same category.",
            "https://www.ebay.com/sch/3984/i.html?_nkw={q}", "https://www.ebay.com/b/Original-Comic-Art/3984/bn_2310945",
            warning = LinkOutWarning.FAKES_COMMON,
        ),
        LinkOutSource(
            "comicartfans", "ComicArtFans", Region.WORLDWIDE, SellerKind.MARKETPLACE, "US",
            "The main collectors’ community and gallery (over 1.2 million images), with a for-sale section and dealer pages.",
            "https://www.comicartfans.com/forsalesearchresult.asp?txtSearch={q}", "https://www.comicartfans.com/mainartforsale.asp",
        ),
        LinkOutSource(
            "2dgalleries", "2DGalleries", Region.WORLDWIDE, SellerKind.MARKETPLACE, "FR",
            "French platform where galleries and dealers list original art for sale; Huberty & Breyne is listed there.",
            "https://www.2dgalleries.com/browse/forsale?q={q}", "https://www.2dgalleries.com/browse/forsale",
        ),
        LinkOutSource(
            "catawiki", "Catawiki", Region.WORLDWIDE, SellerKind.MARKETPLACE, "NL",
            "Online auction platform with expert-reviewed lots and rules against fakes. Its original comic art " +
                "category also contains lithographs and silkscreen prints.",
            null, "https://www.catawiki.com/en/c/1569",
            warning = LinkOutWarning.PRINTS_MIXED_IN,
        ),
        LinkOutSource(
            "drouot", "Drouot", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "France’s main platform for auction-house sales; its comics category lists about 4,000 lots from many auction houses.",
            null, "https://drouot.com/fr/c/27/bandes-dessinees",
        ),
        LinkOutSource(
            "invaluable", "Invaluable", Region.WORLDWIDE, SellerKind.MARKETPLACE, null,
            "Large auction platform with lots from many houses, including some comic art.",
            "https://www.invaluable.com/search?keyword={q}", "https://www.invaluable.com/",
        ),
        LinkOutSource(
            "liveauctioneers", "LiveAuctioneers", Region.WORLDWIDE, SellerKind.MARKETPLACE, null,
            "Large auction platform with lots from many houses, including some comic art. Its search page needs JavaScript.",
            "https://www.liveauctioneers.com/search/?keyword={q}", "https://www.liveauctioneers.com/",
        ),
        LinkOutSource(
            "proxibid", "Proxibid", Region.USA, SellerKind.MARKETPLACE, null,
            "Auction platform with lots from many auction houses.",
            "https://www.proxibid.com/asp/SearchAdvanced_i.asp?search={q}", "https://www.proxibid.com/",
        ),

        // ---- United States
        LinkOutSource(
            "heritage", "Heritage Auctions", Region.USA, SellerKind.AUCTION_HOUSE, "US",
            "Dallas auction house and the market leader. Reported: Frazetta’s “Man Ape” sold for $13.5 million in September 2025, a world record.",
            "https://comics.ha.com/c/search-results.zx?N=0&Ntt={q}", "https://comics.ha.com/",
        ),
        LinkOutSource(
            "comicconnect", "ComicConnect", Region.USA, SellerKind.AUCTION_HOUSE, "US",
            "New York auction house with regular event auctions that include an original-art session.",
            "https://www.comicconnect.com/browse/category/original-art?search={q}", "https://www.comicconnect.com/browse/category/original-art",
        ),
        LinkOutSource(
            "comiclink", "ComicLink", Region.USA, SellerKind.AUCTION_HOUSE, "US",
            "Auction house with comic-art sessions in its regular featured auctions.",
            "https://www.comiclink.com/Auctions/search.asp?where=auctions&artist={q}&ItemType=CA", "https://www.comiclink.com/",
        ),
        LinkOutSource(
            "hakes", "Hake’s", Region.USA, SellerKind.AUCTION_HOUSE, "US",
            "Pennsylvania collectibles auction house; held the 2026 Lawrence Klein original-art sales.",
            "https://www.hakes.com/search?search={q}", "https://www.hakes.com/",
        ),
        LinkOutSource(
            "albertmoy", "Albert Moy", Region.USA, SellerKind.DEALER, "US",
            "Dealer in the hobby since 1984; represents Jim Lee, Bruce Timm and the Cooke estate. About 3,000 pieces on his ComicArtFans page.",
            null, "https://www.albertmoy.com/",
        ),
        LinkOutSource(
            "romitaman", "Romitaman", Region.USA, SellerKind.DEALER, "US",
            "Mike Burkey’s dealership, open since 1996; his collection was shown at the Society of Illustrators in 2023.",
            null, "https://www.romitaman.com/",
        ),
        LinkOutSource(
            "splashpage", "Splash Page Comic Art", Region.USA, SellerKind.DEALER, "US",
            "Mark Hay’s artist-representation business, since 2002; exhibited at the Original Art Expo in February 2026.",
            null, "https://www.splashpageart.com/",
        ),
        LinkOutSource(
            "felix", "Felix Comic Art", Region.USA, SellerKind.DEALER, "US",
            "Exclusive representative of artists such as Chiang, Pope and James Jean.",
            null, "https://www.felixcomicart.com/",
        ),
        LinkOutSource(
            "anthonys", "Anthony’s Comic Book Art", Region.USA, SellerKind.DEALER, "US",
            "Anthony Snyder’s long-standing dealership, well known on ComicArtFans.",
            null, "https://www.anthonyscomicbookart.com/",
        ),
        LinkOutSource(
            "coollines", "Coollines Artwork", Region.USA, SellerKind.DEALER, "US",
            "Dealer for over 20 years, with 100% positive feedback on its eBay store.",
            null, "https://www.coollinesartwork.com/",
        ),
        LinkOutSource(
            "catskill", "Catskill Comics", Region.USA, SellerKind.DEALER, "US",
            "Scott Kress’s dealership and artist representation, since 2001.",
            null, "https://www.catskillcomics.com/",
        ),

        // ---- France and Belgium
        LinkOutSource(
            "artcurial", "Artcurial", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Paris auction house with a dedicated comics department. Reported records: a Hergé “Le Lotus bleu” cover study at €3.2 million (2021) " +
                "and the “Tintin en Amérique” cover project at €2.16 million (2023).",
            null, "https://www.artcurial.com/specialites/bandes-dessinees",
        ),
        LinkOutSource(
            "millon", "Millon", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Auction house founded in 1928, with a comics department of about 18 years. It has taken over the Brussels house Banque Dessinée.",
            null, "https://www.millon.com/nos-specialites/bandes-dessinees",
        ),
        LinkOutSource(
            "christies", "Christie’s Paris", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Comics department in Paris since 2014 (first sale about €4 million). A Hergé “Le Petit Vingtième” cover sold for €607,500 in 2018.",
            null, "https://www.christies.com/en/departments/comic-strips-bande-dessinee-and-illustrations",
        ),
        LinkOutSource(
            "maghen", "Galerie Daniel Maghen", Region.FRANCE_BELGIUM, SellerKind.GALLERY, "FR",
            "Paris gallery since 2003 (36 rue du Louvre), with a fixed-price online shop.",
            null, "https://www.danielmaghen.com/fr",
        ),
        LinkOutSource(
            "maghen-encheres", "Daniel Maghen Enchères", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Auction arm of the gallery since 2019. Reported: its sale of 28 November 2026 made €4.1 million.",
            null, "https://www.danielmaghen-encheres.com/",
        ),
        LinkOutSource(
            "huberty-breyne", "Huberty & Breyne", Region.FRANCE_BELGIUM, SellerKind.GALLERY, "BE",
            "Gallery since 1985 (formerly Petits Papiers). A regular exhibitor at the BRAFA art fair and an expert for Christie’s and Millon.",
            null, "https://hubertybreyne.com/",
        ),
        LinkOutSource(
            "bdencheres", "BD Enchères", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "BE",
            "Auction house in Liège. Reported: an Uderzo “Astérix chez les Bretons” cover sold for €1,474,500 in September 2026.",
            null, "https://www.bdencheres.be/",
        ),
        LinkOutSource(
            "champaka", "Galerie Champaka", Region.FRANCE_BELGIUM, SellerKind.GALLERY, "BE",
            "Brussels gallery, active in December 2026 (Daniel Torres exhibition). Its website does not use a secure (https) connection.",
            null, "http://www.champaka.com/",
        ),
        LinkOutSource(
            "glenat", "Galerie Glénat", Region.FRANCE_BELGIUM, SellerKind.GALLERY, "FR",
            "Gallery of the publisher Glénat, opened in 2013; online shop. Visits by appointment only.",
            null, "https://www.galerie-glenat.com/oeuvres/",
        ),
        LinkOutSource(
            "9art", "Galerie du 9e Art", Region.FRANCE_BELGIUM, SellerKind.GALLERY, "FR",
            "Paris gallery with a large stock of Franco-Belgian and American work; each piece shows its price and whether it is available, reserved or sold.",
            null, "https://galerie9art.fr/",
        ),
        LinkOutSource(
            "tajan", "Tajan", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Paris auction house with comics sales for over 20 years; its first manga sale was in March 2025.",
            null, "https://www.tajan.com/fr/specialites/bandes-dessinees/",
        ),
        LinkOutSource(
            "coutau-begarie", "Coutau-Bégarie", Region.FRANCE_BELGIUM, SellerKind.AUCTION_HOUSE, "FR",
            "Paris auction house at Drouot with regular comics, manga and illustration sales. Many lots are prints.",
            null, "https://coutaubegarie.com/",
            warning = LinkOutWarning.PRINTS_MIXED_IN,
        ),

        // ---- Italy
        LinkOutSource(
            "littlenemo", "Little Nemo", Region.ITALY, SellerKind.AUCTION_HOUSE, "IT",
            "Turin auction house and gallery, running comic auctions since 2006 (about its 94th).",
            null, "https://littlenemo.it/",
        ),
        LinkOutSource(
            "urania", "Urania Casa d’Aste", Region.ITALY, SellerKind.AUCTION_HOUSE, "IT",
            "Parma auction house dedicated to original comic art, founded in 2013; sales in Lucca, Milan and Rome.",
            null, "https://uraniaaste.com/",
        ),
        LinkOutSource(
            "cambi", "Cambi", Region.ITALY, SellerKind.AUCTION_HOUSE, "IT",
            "Milan auction house with a department for comics and illustration masters (“Fumetti d’Autore” sales).",
            null, "https://www.cambiaste.com/it/dipartimenti/i-maestri-del-fumetto-e-dellillustrazione.asp",
        ),

        // ---- Japan
        LinkOutSource(
            "mandarake", "Mandarake", Region.JAPAN, SellerKind.DEALER, "JP",
            "Large chain of second-hand collectibles. Its original manga art appears mainly in its “Big Web” auctions.",
            "https://order.mandarake.co.jp/order/listPage/list?keyword={q}&lang=en", "https://order.mandarake.co.jp/",
            warning = LinkOutWarning.PROVENANCE_RISK,
        ),
    )
}
