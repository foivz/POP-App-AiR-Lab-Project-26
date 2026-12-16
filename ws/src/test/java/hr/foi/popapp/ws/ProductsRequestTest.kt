package hr.foi.popapp.ws

import hr.foi.popapp.core.network.ResponseListener
import hr.foi.popapp.core.network.models.ErrorResponseBody
import hr.foi.popapp.core.network.models.SuccessfulResponseBody
import hr.foi.popapp.ws.models.responses.Product
import hr.foi.popapp.ws.network.ProductsService
import hr.foi.popapp.ws.request_handlers.TemplateRequestHandler
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

class ProductsRequestTest {
    private lateinit var server: MockWebServer
    private lateinit var service: ProductsService

    @Before
    fun startServer() {
        server = MockWebServer()
        server.start()
        // Same Retrofit setup as NetworkService, only the base URL points at our fake server.
        service = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProductsService::class.java)
    }

    @After
    fun stopServer() {
        server.close()
    }

    @Test
    fun sendRequest_serverReturnsProducts_callsOnSuccess() {
        server.enqueue(
            MockResponse(
                code = 200,
                body = """
                    {"success": true, "message": "OK", "data": [
                      {"id": 1, "name": "Kava", "price": 170,
                       "store": {"id": 3, "store_name": "POP Varaždin"}}
                    ]}
                """.trimIndent(),
            )
        )

        val outcome = sendProductsRequest()

        val products = (outcome as Outcome.Success).products
        assertEquals(1, products.size)
        assertEquals(170, products[0].price)
        assertEquals("POP Varaždin", products[0].store?.name)
    }

    @Test
    fun sendRequest_always_sendsBearerToken() {
        server.enqueue(MockResponse(code = 200, body = """{"success": true, "message": "OK", "data": []}"""))

        sendProductsRequest()

        assertEquals("Bearer test-jwt", server.takeRequest().headers["Authorization"])
    }

    @Test
    fun sendRequest_serverReturnsErrorJson_callsOnErrorResponse() {
        server.enqueue(
            MockResponse(
                code = 401,
                body = """{"success": false, "message": "Token expired", "error_code": 401, "error_message": "Unauthorized"}""",
            )
        )

        val outcome = sendProductsRequest()

        val error = (outcome as Outcome.Error).body
        assertEquals("Token expired", error.message)
        assertEquals(401, error.error_code)
    }

    // A proxy in front of the backend answers with HTML, not with our JSON.
    @Test
    fun sendRequest_serverReturnsHtmlError_callsOnErrorResponse() {
        server.enqueue(MockResponse(code = 502, body = "<html><body>502 Bad Gateway</body></html>"))

        val outcome = sendProductsRequest()

        val error = (outcome as Outcome.Error).body
        assertEquals(502, error.error_code)
    }

    @Test
    fun sendRequest_serverUnreachable_callsOnNetworkFailure() {
        server.close()

        val outcome = sendProductsRequest()

        assertTrue(outcome is Outcome.Failure)
    }

    private fun sendProductsRequest(): Outcome {
        val handler = object : TemplateRequestHandler<Product>() {
            override fun getServiceCall(): Call<SuccessfulResponseBody<Product>> =
                service.getProducts("Bearer test-jwt")
        }

        // Retrofit answers on a background thread, so the test waits for whichever callback comes first.
        val outcome = CompletableFuture<Outcome>()
        handler.sendRequest(object : ResponseListener<Product> {
            override fun onSuccessfulResponse(response: SuccessfulResponseBody<Product>) {
                outcome.complete(Outcome.Success(response.data.toList()))
            }

            override fun onErrorResponse(response: ErrorResponseBody) {
                outcome.complete(Outcome.Error(response))
            }

            override fun onNetworkFailure(t: Throwable) {
                outcome.complete(Outcome.Failure(t))
            }
        })
        return outcome.get(5, TimeUnit.SECONDS)
    }

    private sealed interface Outcome {
        data class Success(val products: List<Product>) : Outcome
        data class Error(val body: ErrorResponseBody) : Outcome
        data class Failure(val t: Throwable) : Outcome
    }
}
