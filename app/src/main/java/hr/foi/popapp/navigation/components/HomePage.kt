package hr.foi.popapp.navigation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdSize
import hr.foi.popapp.ads.AdUnits
import hr.foi.popapp.ads.AdmobBanner
import hr.foi.popapp.core.login.Auth
import hr.foi.popapp.ui.components.MenuItem
import hr.foi.popapp.ui.models.MenuOption
import hr.foi.popapp.ui.theme.POPAppTheme
import hr.foi.popapp.ws.models.Role


val menuOptions = listOf(
    MenuOption("balance", "Balance", Icons.Default.Star),
    MenuOption("invoices", "Invoices", Icons.AutoMirrored.Filled.List),
    MenuOption("buy", "Buy", Icons.Default.ShoppingCart, visibleTo = setOf(Role.BUYER)),
    MenuOption("products", "Products", Icons.Default.ShoppingCart, visibleTo = setOf(Role.SELLER)),
)

private fun menuOptionsFor(role: Role?): List<MenuOption> =
    role?.let { r -> menuOptions.filter { r in it.visibleTo } }.orEmpty()

// One type for everything the home list can show, so `when` below must handle every kind.
sealed interface HomeEntry {
    data class Menu(val option: MenuOption) : HomeEntry
    data object Ad : HomeEntry
}

private fun homeEntriesFor(role: Role?): List<HomeEntry> =
    menuOptionsFor(role).map(HomeEntry::Menu) + HomeEntry.Ad

@Composable
fun HomePage(
    role: Role? = Role.fromApiValue(Auth.loggedInUserData?.role),
    onMenuOptionSelected: (route: String) -> Unit
) {
    Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
        Text(
            text = "Welcome, ${Auth.loggedInUserData?.firstName ?: "[Unknown name]"}",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.inversePrimary,
            textAlign = TextAlign.Center
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        items(homeEntriesFor(role)) { entry ->
            when (entry) {
                is HomeEntry.Menu -> MenuItem(entry.option.label, entry.option.icon) {
                    onMenuOptionSelected(entry.option.route)
                }
                HomeEntry.Ad -> AdmobBanner(
                    unitId = AdUnits.BANNER_HOME,
                    adSize = AdSize.LARGE_BANNER,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview
@Composable
fun HomePagePreview() {
    POPAppTheme {
        HomePage(role = Role.SELLER) {}
    }
}