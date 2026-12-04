package hr.foi.popapp

import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import com.braintreepayments.api.DropInClient
import com.braintreepayments.api.DropInListener
import com.braintreepayments.api.DropInRequest
import com.braintreepayments.api.DropInResult
import com.braintreepayments.api.UserCanceledException
import hr.foi.popapp.core.login.Auth
import hr.foi.popapp.core.network.ResponseListener
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.databinding.ActivityPaymentBinding
import hr.foi.popapp.ws.request_handlers.BraintreeRequestHandler
import java.util.Locale

// FragmentActivity, not ComponentActivity: DropInClient's constructors only take a FragmentActivity or a Fragment.
class PaymentActivity : FragmentActivity(), DropInListener {
    private lateinit var binding: ActivityPaymentBinding
    private lateinit var dropInClient: DropInClient
    private var priceInCents = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPaymentBinding.inflate(layoutInflater)
        setContentView(binding.root)

        priceInCents = intent.getIntExtra(EXTRA_PRICE_IN_CENTS, 0)
        // The Sandbox merchant account charges in EUR.
        binding.priceText.text = String.format(Locale.ROOT, "€%.2f", priceInCents / 100.0)

        // Must happen in onCreate: Drop-in registers for an activity result, which Android
        // allows only before the activity is started.
        dropInClient = DropInClient(this, TOKENIZATION_KEY)
        dropInClient.setListener(this)

        binding.payButton.setOnClickListener {
            dropInClient.launchDropIn(DropInRequest())
        }
    }

    override fun onDropInSuccess(dropInResult: DropInResult) {
        val nonce = dropInResult.paymentMethodNonce?.string ?: return
        BraintreeRequestHandler(Auth.loggedInUserData!!.jwt, priceInCents, nonce)
            .sendRequest(object : ResponseListener<Any?> {
                override fun onSuccessfulResponse(response: SuccessfulResponseBody<Any?>) =
                    finishWith("Payment successful")

                override fun onErrorResponse(response: ErrorResponseBody) =
                    finishWith("Payment could not be made: ${response.error_message}")

                override fun onNetworkFailure(t: Throwable) =
                    finishWith("Could not reach the server")
            })
    }

    override fun onDropInFailure(error: Exception) {
        // Closing Drop-in also lands here. It isn't an error, so stay on the page.
        if (error is UserCanceledException) return
        Toast.makeText(this, error.message ?: error.toString(), Toast.LENGTH_LONG).show()
    }

    private fun finishWith(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_PRICE_IN_CENTS = "price_in_cents"

        // A shared course Sandbox key. Your own is in Sandbox → Settings → API → Tokenization Keys.
        private const val TOKENIZATION_KEY = "sandbox_bnr6gk5y_qvb7z2b79whqxrkr"
    }
}
