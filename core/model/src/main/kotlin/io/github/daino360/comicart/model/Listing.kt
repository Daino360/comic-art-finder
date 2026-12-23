package io.github.daino360.comicart.model

import kotlinx.serialization.Serializable

/**
 * One piece of original comic art offered for sale by one or more sources.
 *
 * Convention for "unknown": a nullable field that is `null`, an empty list, or an enum value
 * `UNKNOWN` means the source did not state it. Values are never guessed or inferred.
 */
@Serializable
data class Listing(
    /** Stable id: "<sourceId>:<id at the source>". */
    val id: String,
    val title: String,
    val artists: List<ArtistCredit> = emptyList(),
    val characters: List<String> = emptyList(),
    val comicTitle: String? = null,
    val series: String? = null,
    val issue: String? = null,
    val pageNumber: String? = null,
    val publisher: String? = null,
    /** ISO 3166-1 alpha-2 country of the comic (not of the seller). */
    val country: String? = null,
    /** ISO 639-1 language of the comic. */
    val language: String? = null,
    val publicationYear: Int? = null,
    val artworkYear: Int? = null,
    val artworkType: ArtworkType = ArtworkType.UNKNOWN,
    val colour: ColourMode = ColourMode.UNKNOWN,
    val technique: String? = null,
    val dimensions: Dimensions? = null,
    val signed: TriState = TriState.UNKNOWN,
    val certificate: TriState = TriState.UNKNOWN,
    /** Price in the original currency; null when the source states none (e.g. price on request). */
    val price: Money? = null,
    val saleFormat: SaleFormat = SaleFormat.UNKNOWN,
    /** Auction end, epoch milliseconds UTC; null when not an auction or not stated. */
    val auctionEndEpochMs: Long? = null,
    val source: SourceRef,
    /** Link to the original listing on the seller's site. */
    val url: String,
    val images: List<ListingImage> = emptyList(),
    val firstSeenEpochMs: Long,
    val lastCheckedEpochMs: Long,
    /** All source links for this piece after de-duplication (includes [url]). */
    val links: List<SourceLink> = emptyList(),
    val safety: SafetyReport? = null,
    /** True only for clearly labelled sample data, which never ships in the release build. */
    val isSample: Boolean = false,
)

@Serializable
data class ArtistCredit(val name: String, val role: ArtistRole = ArtistRole.UNKNOWN)

@Serializable
enum class ArtistRole { PENCILLER, INKER, COLOURIST, COVER_ARTIST, UNKNOWN }

@Serializable
enum class ArtworkType {
    INTERIOR_PAGE, COVER, SPLASH, DOUBLE_PAGE, STRIP, SKETCH, COMMISSION, ILLUSTRATION, STORYBOARD, UNKNOWN
}

@Serializable
enum class ColourMode { BLACK_AND_WHITE, COLOUR, MIXED, UNKNOWN }

@Serializable
enum class TriState { YES, NO, UNKNOWN }

@Serializable
enum class SaleFormat { FIXED_PRICE, AUCTION, PRICE_ON_REQUEST, SOLD, UNKNOWN }

@Serializable
enum class LengthUnit { CM, MM, INCH }

/** Dimensions exactly as the source states them (no unit conversion is stored). */
@Serializable
data class Dimensions(val width: Double, val height: Double, val unit: LengthUnit)

@Serializable
enum class SourceTier { A_INTEGRATED, B_LINK_OUT, SAMPLE }

@Serializable
data class SourceRef(val id: String, val name: String, val tier: SourceTier)

@Serializable
data class SourceLink(val source: SourceRef, val url: String)

@Serializable
data class ListingImage(val url: String, val credit: String)

/** Which safety checks a listing passed, and any warnings. Never a claim of authenticity. */
@Serializable
data class SafetyReport(val checksPassed: List<String> = emptyList(), val warnings: List<String> = emptyList())
