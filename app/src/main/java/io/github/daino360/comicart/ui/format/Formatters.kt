package io.github.daino360.comicart.ui.format

import android.content.Context
import io.github.daino360.comicart.R
import io.github.daino360.comicart.model.ArtworkType
import io.github.daino360.comicart.model.Money
import io.github.daino360.comicart.model.SaleFormat
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Currency
import java.util.Date

object Formatters {
    fun money(m: Money): String {
        val nf = NumberFormat.getCurrencyInstance()
        runCatching { nf.currency = Currency.getInstance(m.currency) }
        nf.maximumFractionDigits = Money.fractionDigits(m.currency)
        nf.minimumFractionDigits = Money.fractionDigits(m.currency)
        return nf.format(m.amount)
    }

    fun dateTime(epochMs: Long): String =
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMs))

    /** Returns null for UNKNOWN so the caller can omit it or show "unknown". */
    fun saleFormat(context: Context, f: SaleFormat): String? = when (f) {
        SaleFormat.FIXED_PRICE -> context.getString(R.string.sale_fixed_price)
        SaleFormat.AUCTION -> context.getString(R.string.sale_auction)
        SaleFormat.PRICE_ON_REQUEST -> context.getString(R.string.sale_price_on_request)
        SaleFormat.SOLD -> context.getString(R.string.sale_sold)
        SaleFormat.UNKNOWN -> null
    }

    fun artworkType(context: Context, t: ArtworkType): String? = when (t) {
        ArtworkType.INTERIOR_PAGE -> context.getString(R.string.type_interior_page)
        ArtworkType.COVER -> context.getString(R.string.type_cover)
        ArtworkType.SPLASH -> context.getString(R.string.type_splash)
        ArtworkType.DOUBLE_PAGE -> context.getString(R.string.type_double_page)
        ArtworkType.STRIP -> context.getString(R.string.type_strip)
        ArtworkType.SKETCH -> context.getString(R.string.type_sketch)
        ArtworkType.COMMISSION -> context.getString(R.string.type_commission)
        ArtworkType.ILLUSTRATION -> context.getString(R.string.type_illustration)
        ArtworkType.STORYBOARD -> context.getString(R.string.type_storyboard)
        ArtworkType.UNKNOWN -> null
    }
}
