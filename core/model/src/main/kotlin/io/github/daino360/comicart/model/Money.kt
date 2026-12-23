package io.github.daino360.comicart.model

import kotlinx.serialization.Serializable
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.util.Currency

/** An amount in minor units (e.g. cents) of an ISO 4217 currency. */
@Serializable
data class Money(val amountMinor: Long, val currency: String) {
    val amount: BigDecimal get() = BigDecimal.valueOf(amountMinor, fractionDigits(currency))

    companion object {
        fun of(amount: BigDecimal, currency: String): Money {
            val digits = fractionDigits(currency)
            return Money(amount.setScale(digits, RoundingMode.HALF_EVEN).unscaledValue().longValueExact(), currency)
        }

        fun of(amount: String, currency: String): Money = of(BigDecimal(amount), currency)

        /** Minor-unit digits of a currency (JPY 0, EUR 2…). Throws for unknown codes. */
        fun fractionDigits(currency: String): Int =
            Currency.getInstance(currency).defaultFractionDigits.let { if (it < 0) 2 else it }
    }
}

/**
 * Exchange rates expressed like the ECB reference rates: 1 unit of [base] = rate units of each currency.
 * [date] is the rates' publication date (ISO yyyy-mm-dd), shown in the app next to converted prices.
 */
@Serializable
data class ExchangeRates(
    val base: String = "EUR",
    val date: String,
    val rates: Map<String, String>,
) {
    private fun rate(code: String): BigDecimal? =
        if (code == base) BigDecimal.ONE else rates[code]?.let(::BigDecimal)?.takeIf { it.signum() > 0 }

    /** Converts [money] into [target]. Returns null if either currency has no rate (never guesses). */
    fun convert(money: Money, target: String): Money? {
        if (money.currency == target) return money
        val from = rate(money.currency) ?: return null
        val to = rate(target) ?: return null
        val targetDigits = runCatching { Money.fractionDigits(target) }.getOrNull() ?: return null
        val inBase = money.amount.divide(from, MathContext.DECIMAL128)
        val converted = inBase.multiply(to, MathContext.DECIMAL128).setScale(targetDigits, RoundingMode.HALF_EVEN)
        return Money(converted.unscaledValue().longValueExact(), target)
    }
}
