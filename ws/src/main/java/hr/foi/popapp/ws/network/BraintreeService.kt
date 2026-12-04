package hr.foi.popapp.ws.network

import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.NewTransactionBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface BraintreeService {
    // The backend's route name; despite it, this call creates a transaction.
    @POST("braintree/client-token")
    fun createTransaction(
        @Header("Authorization") authHeader: String,
        @Body body: NewTransactionBody
    ): Call<SuccessfulResponseBody<Any?>>
}
