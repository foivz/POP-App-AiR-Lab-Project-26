package hr.foi.popapp.ui.models

import androidx.compose.ui.graphics.vector.ImageVector
import hr.foi.popapp.ws.models.Role

data class MenuOption(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val visibleTo: Set<Role> = Role.entries.toSet()
)
