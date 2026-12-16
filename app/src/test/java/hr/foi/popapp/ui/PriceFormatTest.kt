package hr.foi.popapp.ui

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Locale

class PriceFormatTest {
    private lateinit var originalLocale: Locale

    // Croatian devices use a decimal comma, so every test here runs as if on one.
    @Before
    fun useCroatianLocale() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.forLanguageTag("hr-HR"))
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun formatPrice_cents_showsEuros() {
        assertEquals("€1.70", formatPrice(170))
    }

    @Test
    fun formatPrice_wholeEuros_showsTwoDecimals() {
        assertEquals("€2.00", formatPrice(200))
    }

    @Test
    fun formatPrice_lessThanOneEuro_showsLeadingZero() {
        assertEquals("€0.05", formatPrice(5))
    }

    @Test
    fun formatPrice_null_showsNotAvailable() {
        assertEquals("N/A", formatPrice(null))
    }
}
