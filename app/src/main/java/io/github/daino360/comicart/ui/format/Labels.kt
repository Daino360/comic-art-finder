package io.github.daino360.comicart.ui.format

import androidx.annotation.StringRes
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.ColourMode
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.search.LinkOutWarning
import io.github.daino360.comicart.model.search.NameKind
import io.github.daino360.comicart.model.search.Region
import io.github.daino360.comicart.model.search.SellerKind
import io.github.daino360.comicart.model.search.SortOrder
import java.util.Locale

/** String resources for enum values (so every label is translatable). */
object Labels {
    @StringRes fun sort(s: SortOrder): Int = when (s) {
        SortOrder.NEWEST -> R.string.sort_newest
        SortOrder.PRICE_LOW_HIGH -> R.string.sort_price_low_high
        SortOrder.PRICE_HIGH_LOW -> R.string.sort_price_high_low
        SortOrder.ENDING_SOON -> R.string.sort_ending_soon
    }

    @StringRes fun type(t: ArtworkType): Int? = when (t) {
        ArtworkType.INTERIOR_PAGE -> R.string.type_interior_page
        ArtworkType.COVER -> R.string.type_cover
        ArtworkType.SPLASH -> R.string.type_splash
        ArtworkType.DOUBLE_PAGE -> R.string.type_double_page
        ArtworkType.STRIP -> R.string.type_strip
        ArtworkType.SKETCH -> R.string.type_sketch
        ArtworkType.COMMISSION -> R.string.type_commission
        ArtworkType.ILLUSTRATION -> R.string.type_illustration
        ArtworkType.STORYBOARD -> R.string.type_storyboard
        ArtworkType.UNKNOWN -> null
    }

    @StringRes fun colour(c: ColourMode): Int? = when (c) {
        ColourMode.BLACK_AND_WHITE -> R.string.colour_bw
        ColourMode.COLOUR -> R.string.colour_colour
        ColourMode.MIXED -> R.string.colour_mixed
        ColourMode.UNKNOWN -> null
    }

    @StringRes fun sale(f: SaleFormat): Int? = when (f) {
        SaleFormat.FIXED_PRICE -> R.string.sale_fixed_price
        SaleFormat.AUCTION -> R.string.sale_auction
        SaleFormat.PRICE_ON_REQUEST -> R.string.sale_price_on_request
        SaleFormat.SOLD -> R.string.sale_sold
        SaleFormat.UNKNOWN -> null
    }

    @StringRes fun kind(k: NameKind): Int = when (k) {
        NameKind.ARTIST -> R.string.kind_artist
        NameKind.CHARACTER -> R.string.kind_character
        NameKind.COMIC -> R.string.kind_comic
    }

    @StringRes fun warning(w: LinkOutWarning): Int = when (w) {
        LinkOutWarning.PROVENANCE_RISK -> R.string.linkout_warning_provenance
        LinkOutWarning.FAKES_COMMON -> R.string.linkout_warning_fakes
        LinkOutWarning.PRINTS_MIXED_IN -> R.string.linkout_warning_prints
    }

    @StringRes fun kind(k: SellerKind): Int = when (k) {
        SellerKind.AUCTION_HOUSE -> R.string.kind_auction_house
        SellerKind.GALLERY -> R.string.kind_gallery
        SellerKind.DEALER -> R.string.kind_dealer
        SellerKind.MARKETPLACE -> R.string.kind_marketplace
    }

    @StringRes fun region(r: Region): Int = when (r) {
        Region.WORLDWIDE -> R.string.region_worldwide
        Region.FRANCE_BELGIUM -> R.string.region_france_belgium
        Region.ITALY -> R.string.region_italy
        Region.SPAIN -> R.string.region_spain
        Region.USA -> R.string.region_usa
        Region.JAPAN -> R.string.region_japan
    }

    /** "it" -> "Italian" (in the phone's language). */
    fun language(code: String): String =
        Locale.forLanguageTag(code).getDisplayLanguage(Locale.getDefault()).ifBlank { code }

    /** "IT" -> "Italy" (in the phone's language). */
    fun country(code: String): String =
        runCatching { Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.getDefault()) }
            .getOrNull()?.ifBlank { null } ?: code
}
