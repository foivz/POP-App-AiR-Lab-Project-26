package hr.foi.popapp

import hr.foi.popapp.core.login.LoginHandler
import hr.foi.popapp.core.login.LoginOutcomeListener
import hr.foi.popapp.core.login.LoginToken

// Decides the outcome itself, so the UI test never waits on the real server.
class FakeLoginHandler(
    private val answer: (LoginOutcomeListener) -> Unit
) : LoginHandler {
    var receivedToken: LoginToken? = null

    override fun handleLogin(loginToken: LoginToken, loginListener: LoginOutcomeListener) {
        receivedToken = loginToken
        answer(loginListener)
    }
}
