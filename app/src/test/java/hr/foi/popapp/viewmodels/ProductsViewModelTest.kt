package hr.foi.popapp.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.responses.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProductsViewModelTest {
    // LiveData checks that it's set on the main thread. This rule makes it accept the test thread.
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Test
    fun init_always_requestsProductsOnce() {
        val handler = FakeRequestHandler<Product> { }

        ProductsViewModel(handler)

        assertEquals(1, handler.requestCount)
    }

    @Test
    fun init_serverReturnsProducts_exposesProducts() {
        val handler = FakeRequestHandler<Product> { listener ->
            listener.onSuccessfulResponse(
                SuccessfulResponseBody(true, "OK", arrayOf(Product(id = 1, name = "Kava", price = 170)))
            )
        }

        val viewModel = ProductsViewModel(handler)

        assertEquals(listOf("Kava"), viewModel.products.value!!.map { it.name })
        assertEquals("", viewModel.errorMessage.value)
    }

    @Test
    fun init_serverReturnsError_exposesErrorMessage() {
        val handler = FakeRequestHandler<Product> { listener ->
            listener.onErrorResponse(ErrorResponseBody(false, "Token expired", 401, "Unauthorized"))
        }

        val viewModel = ProductsViewModel(handler)

        assertEquals("Token expired", viewModel.errorMessage.value)
        assertTrue(viewModel.products.value!!.isEmpty())
    }

    @Test
    fun init_networkFails_exposesNetworkError() {
        val handler = FakeRequestHandler<Product> { listener ->
            listener.onNetworkFailure(java.io.IOException("No route to host"))
        }

        val viewModel = ProductsViewModel(handler)

        assertEquals("Network error", viewModel.errorMessage.value)
    }
}
