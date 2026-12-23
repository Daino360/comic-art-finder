package io.github.daino360.comicart.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ExchangeRatesTest {
    // Fixed test rates (not real market data).
    private val rates = ExchangeRates(
        base = "EUR",
        date = "2026-12-22",
        rates = mapOf("USD" to "1.1000", "JPY" to "160.00", "GBP" to "0.8500", "CHF" to "0.9400"),
    )

    @Test fun sameCurrencyIsUnchanged() {
        val m = Money.of("1234.56", "EUR")
        assertEquals(m, rates.convert(m, "EUR"))
    }

    @Test fun eurToUsd() {
        assertEquals(Money.of("1100.00", "USD"), rates.convert(Money.of("1000", "EUR"), "USD"))
    }

    @Test fun usdToEurCrossesViaBase() {
        assertEquals(Money.of("1000.00", "EUR"), rates.convert(Money.of("1100", "USD"), "EUR"))
    }

    @Test fun usdToJpyHasNoDecimals() {
        // 100 USD -> 90.909… EUR -> 14545.45… JPY -> rounds to 14545
        val result = rates.convert(Money.of("100", "USD"), "JPY")
        assertEquals(Money(14545, "JPY"), result)
    }

    @Test fun jpyToGbp() {
        // 16000 JPY -> 100 EUR -> 85.00 GBP
        assertEquals(Money.of("85.00", "GBP"), rates.convert(Money(16000, "JPY"), "GBP"))
    }

    @Test fun halfEvenRounding() {
        // 0.05 EUR * 1.1 = 0.055 USD -> half-even -> 0.06 ; 0.15 * 1.1 = 0.165 -> 0.16
        assertEquals(Money.of("0.06", "USD"), rates.convert(Money.of("0.05", "EUR"), "USD"))
        assertEquals(Money.of("0.16", "USD"), rates.convert(Money.of("0.15", "EUR"), "USD"))
    }

    @Test fun missingRateReturnsNullInsteadOfGuessing() {
        assertNull(rates.convert(Money.of("10", "SEK"), "EUR"))
        assertNull(rates.convert(Money.of("10", "EUR"), "SEK"))
    }

    @Test fun zeroOrNegativeRateIsTreatedAsMissing() {
        val bad = ExchangeRates(date = "2026-12-22", rates = mapOf("USD" to "0"))
        assertNull(bad.convert(Money.of("10", "EUR"), "USD"))
    }

    @Test fun moneyMinorUnits() {
        assertEquals(123456L, Money.of("1234.56", "EUR").amountMinor)
        assertEquals(1500L, Money.of("1500", "JPY").amountMinor)
    }
}
