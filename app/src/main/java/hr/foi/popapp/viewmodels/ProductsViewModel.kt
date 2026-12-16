package hr.foi.popapp.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import hr.foi.popapp.core.login.Auth
import hr.foi.popapp.core.network.RequestHandler
import hr.foi.popapp.core.network.ResponseListener
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.responses.Product
import hr.foi.popapp.ws.request_handlers.ProductsRequestHandler

// The default keeps viewModel() working in the app. Tests pass a fake handler instead.
class ProductsViewModel(
    productsRequestHandler: RequestHandler<Product> = ProductsRequestHandler(Auth.loggedInUserData!!.jwt)
) : ViewModel() {
    private val _products: MutableLiveData<List<Product>> = MutableLiveData(emptyList())
    val products: LiveData<List<Product>> = _products

    private val _errorMessage: MutableLiveData<String> = MutableLiveData("")
    val errorMessage: LiveData<String> = _errorMessage

    // Must stay below the properties: a fake answers at once, before later properties exist.
    init {
        productsRequestHandler.sendRequest(object : ResponseListener<Product> {
            override fun onSuccessfulResponse(response: SuccessfulResponseBody<Product>) {
                _products.value = response.data.toList()
            }

            override fun onErrorResponse(response: ErrorResponseBody) {
                _errorMessage.value = response.message
            }

            override fun onNetworkFailure(t: Throwable) {
                _errorMessage.value = "Network error"
            }
        })
    }
}
