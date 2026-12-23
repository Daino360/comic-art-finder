package io.github.daino360.comicart.model.search

import java.net.URLEncoder

enum class Region { WORLDWIDE, FRANCE_BELGIUM, ITALY, SPAIN, USA, JAPAN }

/**
 * A tier B source: the app never downloads its data. The button opens the site's own search
 * (when it has a search URL) or its original-art section, in the phone's browser.
 */
data class LinkOutSource(
    val id: String,
    val name: String,
    val region: Region,
    /** Search URL with `{q}` where the URL-encoded query goes; null if the site has no usable search URL. */
    val searchUrl: String?,
    /** Page opened when there is no search URL (or no query). */
    val sectionUrl: String,
    /** Shown next to the button (e.g. provenance warnings). */
    val warning: LinkOutWarning? = null,
) {
    fun urlFor(query: String): String {
        val q = query.trim()
        if (searchUrl == null || q.isEmpty()) return sectionUrl
        return searchUrl.replace("{q}", URLEncoder.encode(q, "UTF-8"))
    }

    val supportsSearch: Boolean get() = searchUrl != null
}

enum class LinkOutWarning { PROVENANCE_RISK }

/** Tier B sources from SOURCES.md. Domains checked 2026-12-23. */
object LinkOutSources {
    val all: List<LinkOutSource> = listOf(
        // Marketplaces / auction platforms
        LinkOutSource("ebay-web", "eBay (website)", Region.WORLDWIDE,
            "https://www.ebay.com/sch/3984/i.html?_nkw={q}", "https://www.ebay.com/b/Original-Comic-Art/3984/bn_2310945"),
        LinkOutSource("heritage", "Heritage Auctions", Region.USA,
            "https://comics.ha.com/c/search-results.zx?N=0&Ntt={q}", "https://comics.ha.com/"),
        LinkOutSource("comicconnect", "ComicConnect", Region.USA,
            "https://www.comicconnect.com/browse/category/original-art?search={q}", "https://www.comicconnect.com/browse/category/original-art"),
        LinkOutSource("comiclink", "ComicLink", Region.USA,
            "https://www.comiclink.com/Auctions/search.asp?where=auctions&artist={q}&ItemType=CA", "https://www.comiclink.com/"),
        LinkOutSource("hakes", "Hake's", Region.USA,
            "https://www.hakes.com/search?search={q}", "https://www.hakes.com/"),
        LinkOutSource("comicartfans", "ComicArtFans (for sale)", Region.WORLDWIDE,
            "https://www.comicartfans.com/forsalesearchresult.asp?txtSearch={q}", "https://www.comicartfans.com/mainartforsale.asp"),
        LinkOutSource("2dgalleries", "2DGalleries", Region.FRANCE_BELGIUM,
            "https://www.2dgalleries.com/browse/forsale?q={q}", "https://www.2dgalleries.com/browse/forsale"),
        LinkOutSource("catawiki", "Catawiki", Region.WORLDWIDE,
            null, "https://www.catawiki.com/en/c/1569"),
        LinkOutSource("invaluable", "Invaluable", Region.WORLDWIDE,
            "https://www.invaluable.com/search?keyword={q}", "https://www.invaluable.com/"),
        LinkOutSource("liveauctioneers", "LiveAuctioneers", Region.WORLDWIDE,
            "https://www.liveauctioneers.com/search/?keyword={q}", "https://www.liveauctioneers.com/"),
        LinkOutSource("proxibid", "Proxibid", Region.USA,
            "https://www.proxibid.com/asp/SearchAdvanced_i.asp?search={q}", "https://www.proxibid.com/"),
        LinkOutSource("drouot", "Drouot", Region.FRANCE_BELGIUM,
            null, "https://drouot.com/fr/c/27/bandes-dessinees"),
        // France / Belgium
        LinkOutSource("artcurial", "Artcurial", Region.FRANCE_BELGIUM, null, "https://www.artcurial.com/specialites/bandes-dessinees"),
        LinkOutSource("millon", "Millon", Region.FRANCE_BELGIUM, null, "https://www.millon.com/nos-specialites/bandes-dessinees"),
        LinkOutSource("christies", "Christie's", Region.FRANCE_BELGIUM, null,
            "https://www.christies.com/en/departments/comic-strips-bande-dessinee-and-illustrations"),
        LinkOutSource("maghen", "Galerie Daniel Maghen", Region.FRANCE_BELGIUM, null, "https://www.danielmaghen.com/fr"),
        LinkOutSource("maghen-encheres", "Daniel Maghen Enchères", Region.FRANCE_BELGIUM, null, "https://www.danielmaghen-encheres.com/"),
        LinkOutSource("huberty-breyne", "Huberty & Breyne", Region.FRANCE_BELGIUM, null, "https://hubertybreyne.com/"),
        LinkOutSource("bdencheres", "BD Enchères", Region.FRANCE_BELGIUM, null, "https://www.bdencheres.be/"),
        LinkOutSource("champaka", "Galerie Champaka", Region.FRANCE_BELGIUM, null, "http://www.champaka.com/"),
        LinkOutSource("glenat", "Galerie Glénat", Region.FRANCE_BELGIUM, null, "https://www.galerie-glenat.com/oeuvres/"),
        LinkOutSource("9art", "Galerie du 9e Art", Region.FRANCE_BELGIUM, null, "https://galerie9art.fr/"),
        LinkOutSource("tajan", "Tajan", Region.FRANCE_BELGIUM, null, "https://www.tajan.com/fr/specialites/bandes-dessinees/"),
        LinkOutSource("coutau-begarie", "Coutau-Bégarie", Region.FRANCE_BELGIUM, null, "https://coutaubegarie.com/"),
        // Italy
        LinkOutSource("littlenemo", "Little Nemo", Region.ITALY, null, "https://littlenemo.it/"),
        LinkOutSource("urania", "Urania Casa d'Aste", Region.ITALY, null, "https://uraniaaste.com/"),
        LinkOutSource("cambi", "Cambi", Region.ITALY, null,
            "https://www.cambiaste.com/it/dipartimenti/i-maestri-del-fumetto-e-dellillustrazione.asp"),
        // USA dealers
        LinkOutSource("albertmoy", "Albert Moy", Region.USA, null, "https://www.albertmoy.com/"),
        LinkOutSource("romitaman", "Romitaman", Region.USA, null, "https://www.romitaman.com/"),
        LinkOutSource("splashpage", "Splash Page Comic Art", Region.USA, null, "https://www.splashpageart.com/"),
        LinkOutSource("felix", "Felix Comic Art", Region.USA, null, "https://www.felixcomicart.com/"),
        LinkOutSource("anthonys", "Anthony's Comic Book Art", Region.USA, null, "https://www.anthonyscomicbookart.com/"),
        LinkOutSource("coollines", "Coollines Artwork", Region.USA, null, "https://www.coollinesartwork.com/"),
        LinkOutSource("catskill", "Catskill Comics", Region.USA, null, "https://www.catskillcomics.com/"),
        // Japan
        LinkOutSource("mandarake", "Mandarake", Region.JAPAN,
            "https://order.mandarake.co.jp/order/listPage/list?keyword={q}&lang=en", "https://order.mandarake.co.jp/",
            warning = LinkOutWarning.PROVENANCE_RISK),
    )
}
