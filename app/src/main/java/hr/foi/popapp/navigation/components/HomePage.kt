package hr.foi.popapp.navigation.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.google.android.gms.ads.AdSize
import hr.foi.popapp.ads.AdUnits
import hr.foi.popapp.ads.AdmobBanner
import hr.foi.popapp.core.login.Auth
import hr.foi.popapp.ui.components.MenuItem
import hr.foi.popapp.ui.models.MenuOption
import hr.foi.popapp.ui.models.ShopItem
import hr.foi.popapp.ui.models.sampleShopItems
import hr.foi.popapp.ui.theme.POPAppTheme
import hr.foi.popapp.ws.models.Role
import kotlinx.coroutines.launch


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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    role: Role? = Role.fromApiValue(Auth.loggedInUserData?.role),
    shopItems: List<ShopItem> = sampleShopItems,
    onMenuOptionSelected: (route: String) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    // Without this, Back with the drawer open leaves HomePage instead of closing the drawer.
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Box(modifier = Modifier.padding(16.dp)) {
                    ShopList(items = shopItems)
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Welcome, ${Auth.loggedInUserData?.firstName ?: "[Unknown name]"}") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Shop")
                        }
                    },
                    // MainActivity's Scaffold already pads for the status bar.
                    windowInsets = WindowInsets(0),
                )
            },
            contentWindowInsets = WindowInsets(0),
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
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
    }
}

@Composable
private fun ShopList(items: List<ShopItem>) {
    Column {
        Text("Shop", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        items.forEach { item ->
            ListItem(
                headlineContent = { Text(item.name) },
                supportingContent = { Text(item.description) },
                trailingContent = { Text(item.price) },
            )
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