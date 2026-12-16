package hr.foi.popapp.ws.request_handlers

import com.google.gson.Gson
import com.google.gson.JsonParseException
import hr.foi.popapp.core.network.RequestHandler
import hr.foi.popapp.core.network.ResponseListener
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

abstract class TemplateRequestHandler<T> : RequestHandler<T> {
    override fun sendRequest(responseListener: ResponseListener<T>) {
        val serviceCall = getServiceCall()

        serviceCall.enqueue(object : Callback<SuccessfulResponseBody<T>> {
            override fun onResponse(
                call: Call<SuccessfulResponseBody<T>>,
                response: Response<SuccessfulResponseBody<T>>
            ) {
                if (response.isSuccessful) {
                    responseListener.onSuccessfulResponse(response.body() as SuccessfulResponseBody<T>)
                } else {
                    responseListener.onErrorResponse(parseError(response))
                }
            }

            override fun onFailure(call: Call<SuccessfulResponseBody<T>>, t: Throwable) {
                responseListener.onNetworkFailure(t)
            }
        })
    }

    // A proxy or a crashed backend can answer with HTML or an empty body instead of our JSON.
    private fun parseError(response: Response<*>): ErrorResponseBody {
        val parsed = try {
            Gson().fromJson(response.errorBody()?.string(), ErrorResponseBody::class.java)
        } catch (e: JsonParseException) {
            null
        }
        return parsed ?: ErrorResponseBody(
            success = false,
            message = "Server error (${response.code()})",
            error_code = response.code(),
            error_message = response.message(),
        )
    }

    protected abstract fun getServiceCall(): Call<SuccessfulResponseBody<T>>
}
