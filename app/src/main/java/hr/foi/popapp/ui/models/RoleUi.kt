package hr.foi.popapp.ui.models

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import hr.foi.popapp.ws.models.Role

val Role.displayName: String
    get() = when (this) {
        Role.BUYER -> "Buyer"
        Role.SELLER -> "Seller"
    }

val Role.icon: ImageVector
    get() = when (this) {
        Role.BUYER -> Icons.Default.ShoppingCart
        Role.SELLER -> Icons.Default.Person
    }