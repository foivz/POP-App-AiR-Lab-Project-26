package hr.foi.popapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.foi.popapp.core.login.LoginUserData
import hr.foi.popapp.navigation.components.LoginPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginPageTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginClicked_wrongCredentials_showsReason() {
        val handler = FakeLoginHandler { it.onFailedLogin("Please check your credentials!") }
        composeTestRule.setContent {
            LoginPage(onSuccessfulLogin = {}, loginHandler = handler)
        }

        // The fields start filled with a demo account, so replace the text instead of appending.
        composeTestRule.onNodeWithText("Username").performTextReplacement("invalidUser")
        composeTestRule.onNodeWithText("Password").performTextReplacement("invalidPassword")
        composeTestRule.onNodeWithText("Login").performClick()

        composeTestRule.onNodeWithText("Please check your credentials!").assertIsDisplayed()
        assertEquals("invalidUser", handler.receivedToken?.getAuthorizers()?.get("username"))
    }

    @Test
    fun loginClicked_correctCredentials_callsOnSuccessfulLogin() {
        var loggedIn = false
        val handler = FakeLoginHandler { it.onSuccessfulLogin(sampleUser) }
        composeTestRule.setContent {
            LoginPage(onSuccessfulLogin = { loggedIn = true }, loginHandler = handler)
        }

        composeTestRule.onNodeWithText("Login").performClick()

        assertTrue(loggedIn)
    }

    // A real server answers too fast or too slow to test this reliably. A fake that never answers can.
    @Test
    fun loginClicked_waitingForServer_disablesButton() {
        val handler = FakeLoginHandler { }
        composeTestRule.setContent {
            LoginPage(onSuccessfulLogin = {}, loginHandler = handler)
        }

        composeTestRule.onNodeWithText("Login").performClick()

        composeTestRule.onNodeWithText("Login").assertIsNotEnabled()
    }

    private val sampleUser = LoginUserData(
        userId = 1,
        username = "nalvarez",
        firstName = "Nora",
        lastName = "Alvarez",
        role = "buyer",
        isAccepted = true,
        storeId = null,
        storeName = null,
        jwt = "fake-jwt",
        refreshToken = "fake-refresh",
    )
}
