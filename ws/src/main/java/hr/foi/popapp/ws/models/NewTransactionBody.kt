package hr.foi.popapp.ws.models

import com.google.gson.annotations.SerializedName
import java.util.Locale

class NewTransactionBody(
    priceInCents: Int,
    @SerializedName("nonce_from_the_client") val nonceFromTheClient: String,
) {
    // The backend wants "12.50". ROOT keeps the dot on a phone set to Croatian.
    @SerializedName("amount")
    val amount: String = String.format(Locale.ROOT, "%.2f", priceInCents / 100.0)
}
