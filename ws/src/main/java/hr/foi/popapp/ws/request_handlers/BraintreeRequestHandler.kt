package hr.foi.popapp.ws.request_handlers

import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.NewTransactionBody
import hr.foi.popapp.ws.network.NetworkService
import retrofit2.Call

class BraintreeRequestHandler(
    private val jwt: String,
    private val priceInCents: Int,
    private val nonce: String,
) : TemplateRequestHandler<Any?>() {
    override fun getServiceCall(): Call<SuccessfulResponseBody<Any?>> {
        return NetworkService.braintreeService.createTransaction(
            "Bearer $jwt",
            NewTransactionBody(priceInCents, nonce)
        )
    }
}
