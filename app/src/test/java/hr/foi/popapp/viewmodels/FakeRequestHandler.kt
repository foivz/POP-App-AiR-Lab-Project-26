package hr.foi.popapp.viewmodels

import hr.foi.popapp.core.network.RequestHandler
import hr.foi.popapp.core.network.ResponseListener

// Answers at once on the test's own thread, so tests need no waiting and no network.
class FakeRequestHandler<T>(
    private val answer: (ResponseListener<T>) -> Unit
) : RequestHandler<T> {
    var requestCount = 0

    override fun sendRequest(responseListener: ResponseListener<T>) {
        requestCount++
        answer(responseListener)
    }
}
