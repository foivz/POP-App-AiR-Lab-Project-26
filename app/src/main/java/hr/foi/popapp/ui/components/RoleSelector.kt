package hr.foi.popapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import hr.foi.popapp.ui.models.displayName
import hr.foi.popapp.ui.models.icon
import hr.foi.popapp.ws.models.Role

@Composable
fun RoleSelector(
    roles: List<Role>,
    selected: Role,
    onRoleSelected: (Role) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        roles.forEach { role ->
            FilterChip(
                label = { Text(role.displayName) },
                leadingIcon = { Icon(role.icon, contentDescription = null) },
                onClick = { onRoleSelected(role) },
                selected = role == selected
            )
        }
    }
}