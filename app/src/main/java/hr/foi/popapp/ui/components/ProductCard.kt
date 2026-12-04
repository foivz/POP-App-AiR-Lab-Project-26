package hr.foi.popapp.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import hr.foi.popapp.PaymentActivity
import hr.foi.popapp.ws.models.responses.Product
import java.util.Locale

@Composable
fun ProductCard(product: Product) {
    val context = LocalContext.current
    OutlinedCard(
        onClick = {
            val intent = Intent(context, PaymentActivity::class.java)
                .putExtra(PaymentActivity.EXTRA_PRICE_IN_CENTS, product.price ?: 0)
            context.startActivity(intent)
        },
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
        ) {
            Text(
                text = "Product ID: ${product.id}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.name!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.description!!,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Price: ${formatPrice(product.price)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Quantity: ${product.quantity}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Preview
@Composable
fun ProductCardPreview() {
    ProductCard(
        product = Product(
            id = 0,
            name = "Preview Product",
            description = "Lorem ipsum dolor sit amet",
            price = 10,
            quantity = 2
        )
    )
}

/**
 * Prices come from the backend as an integer number of cents (e.g. 170 -> $1.70).
 * Locale.ROOT keeps the decimal separator a dot regardless of device locale.
 */
private fun formatPrice(priceInCents: Int?): String =
    priceInCents?.let { String.format(Locale.ROOT, "$%.2f", it / 100.0) } ?: "N/A"
