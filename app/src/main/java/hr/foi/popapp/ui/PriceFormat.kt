package hr.foi.popapp.ui

import java.util.Locale

/**
 * Prices come from the backend as an integer number of cents (e.g. 170 -> €1.70).
 * Locale.ROOT keeps the decimal separator a dot regardless of device locale.
 */
fun formatPrice(priceInCents: Int?): String =
    priceInCents?.let { String.format(Locale.ROOT, "€%.2f", it / 100.0) } ?: "N/A"
