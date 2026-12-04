package hr.foi.popapp.ui.models

// Stands in for Play Billing's ProductDetails, which needs a Play Console setup we skip in class.
data class ShopItem(
    val name: String,
    val description: String,
    val price: String,
)

val sampleShopItems = listOf(
    ShopItem("Remove ads", "No more banners, forever", "€1.99"),
    ShopItem("100 POP coins", "Spend them in any POP store", "€0.99"),
)
