package io.github.daino360.comicart.model.search

import io.github.daino360.comicart.model.ArtistCredit
import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.ColourMode
import io.github.daino360.comicart.model.ExchangeRates
import io.github.daino360.comicart.model.Listing
import io.github.daino360.comicart.model.Money
import io.github.daino360.comicart.model.SaleFormat
import io.github.daino360.comicart.model.SourceRef
import io.github.daino360.comicart.model.SourceTier
import io.github.daino360.comicart.model.TriState

/** Test-only listings (not real). */
object Fixtures {
    const val NOW = 1_800_000_000_000L
    const val HOUR = 3_600_000L

    val rates = ExchangeRates(date = "2026-12-22", rates = mapOf("USD" to "1.1", "GBP" to "0.85", "JPY" to "160"))

    fun listing(
        id: String,
        title: String = "Test $id",
        artists: List<String> = emptyList(),
        characters: List<String> = emptyList(),
        comic: String? = null,
        publisher: String? = null,
        price: Money? = null,
        type: ArtworkType = ArtworkType.UNKNOWN,
        colour: ColourMode = ColourMode.UNKNOWN,
        signed: TriState = TriState.UNKNOWN,
        certificate: TriState = TriState.UNKNOWN,
        sale: SaleFormat = SaleFormat.UNKNOWN,
        endsAt: Long? = null,
        year: Int? = null,
        language: String? = null,
        country: String? = null,
        source: String = "test",
        firstSeen: Long = NOW,
    ) = Listing(
        id = id, title = title, artists = artists.map { ArtistCredit(it) }, characters = characters,
        comicTitle = comic, publisher = publisher, price = price, artworkType = type, colour = colour,
        signed = signed, certificate = certificate, saleFormat = sale, auctionEndEpochMs = endsAt,
        publicationYear = year, language = language, country = country,
        source = SourceRef(source, source, SourceTier.SAMPLE), url = "https://example.com/$id",
        firstSeenEpochMs = firstSeen, lastCheckedEpochMs = firstSeen,
    )

    val aliases = AliasDictionary(
        listOf(
            AliasGroup("Moebius", NameKind.ARTIST, listOf("Jean Giraud", "Gir")),
            AliasGroup("Hergé", NameKind.ARTIST, listOf("Georges Remi")),
            AliasGroup("Mickey Mouse", NameKind.CHARACTER, listOf("Topolino", "Mickey")),
        ),
    )
}
