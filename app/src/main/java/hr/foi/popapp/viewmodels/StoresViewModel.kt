package hr.foi.popapp.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import hr.foi.popapp.core.login.Auth
import hr.foi.popapp.core.network.ResponseListener
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.responses.Store
import hr.foi.popapp.ws.request_handlers.AssignStoreRequestHandler
import hr.foi.popapp.ws.request_handlers.GetStoresRequestHandler

class StoresViewModel : ViewModel() {
    private val _stores: MutableLiveData<List<Store>> = MutableLiveData<List<Store>>()
    val stores: LiveData<List<Store>> = _stores

    private val _selectedStoreName: MutableLiveData<String> = MutableLiveData<String>()
    val selectedStoreName: LiveData<String> = _selectedStoreName

    private val _errorMessage: MutableLiveData<String> = MutableLiveData("")
    val errorMessage: LiveData<String> = _errorMessage

    fun fetchStores() {
        val requestHandler = GetStoresRequestHandler(Auth.loggedInUserData!!.jwt)
        requestHandler.sendRequest(
            object : ResponseListener<Store> {
                override fun onSuccessfulResponse(response: SuccessfulResponseBody<Store>) {
                    _stores.value = response.data.toList()
                }

                override fun onErrorResponse(response: ErrorResponseBody) {
                    _errorMessage.value = response.message
                }

                override fun onNetworkFailure(t: Throwable) {
                    _errorMessage.value = "Network error"
                }
            }
        )
    }

    fun setSelectedStoreName(selectedStoreName: String) {
        _selectedStoreName.value = selectedStoreName
    }

    fun assignStore() {
        val requestHandler = AssignStoreRequestHandler(
            Auth.loggedInUserData!!.jwt,
            Auth.loggedInUserData!!.userId,
            storeName = selectedStoreName.value!!
        )

        requestHandler.sendRequest(
            object : ResponseListener<Any?> {
                override fun onSuccessfulResponse(response: SuccessfulResponseBody<Any?>) {

                }

                override fun onErrorResponse(response: ErrorResponseBody) {
                }

                override fun onNetworkFailure(t: Throwable) {
                }
            }
        )
    }
}