package hr.foi.popapp.navigation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.foi.popapp.ads.AdUnits
import hr.foi.popapp.ads.CachedBanner
import hr.foi.popapp.ads.rememberAdViewCache
import hr.foi.popapp.ui.components.ProductCard
import hr.foi.popapp.ws.models.responses.Product
import hr.foi.popapp.viewmodels.ProductsViewModel

@Composable
fun ProductPage(viewModel: ProductsViewModel = viewModel()) {
    val products by viewModel.products.observeAsState(initial = emptyList())
    val errorMessage by viewModel.errorMessage.observeAsState(initial = "")

    // Checked first: without it a failed request leaves the spinner turning forever.
    if (errorMessage.isNotEmpty()) {
        Text(text = errorMessage, color = Color.Red, modifier = Modifier.padding(16.dp))
    } else if (products.isEmpty()) {
        CircularProgressIndicator(
            modifier = Modifier.fillMaxSize()
        )
    } else {
        val adViews = rememberAdViewCache(AdUnits.BANNER_PRODUCTS)
        val rows = remember(products) {
            products.withIndex().map { (index, product) ->
                ProductRow(product, adSlot = if ((index + 1) % AD_EVERY == 0) index / AD_EVERY else null)
            }
        }
        LazyColumn {
            items(rows) { row ->
                ProductCard(product = row.product)
                row.adSlot?.let { slot ->
                    CachedBanner(adViews.get(slot), Modifier.fillMaxWidth())
                }
            }
        }
    }
}

private const val AD_EVERY = 4

// adSlot numbers the ads (0, 1, 2...) so each one can keep its own AdView later.
private data class ProductRow(val product: Product, val adSlot: Int?)
