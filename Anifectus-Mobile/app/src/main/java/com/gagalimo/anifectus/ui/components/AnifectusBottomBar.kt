package com.gagalimo.anifectus.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Beranda", Icons.Default.Home)
    object Catalog : BottomNavItem("catalog", "Katalog", Icons.Default.Search)
    object Spk : BottomNavItem("spk", "SPK Cocok", Icons.Default.AutoAwesome)
    object Adoptions : BottomNavItem("adoptions", "Adopsi", Icons.Default.Assignment)
    object MyAnimals : BottomNavItem("my_animals", "Hewan Saya", Icons.Default.Pets)
    object Chat : BottomNavItem("conversations", "Chat", Icons.Default.Chat)
    object Profile : BottomNavItem("profile", "Profil", Icons.Default.Person)
}

@Composable
fun AnifectusBottomBar(
    currentRoute: String?,
    userRole: String?,
    onNavigate: (String) -> Unit
) {
    val items = if (userRole == "pet_owner") {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.MyAnimals,
            BottomNavItem.Adoptions,
            BottomNavItem.Chat,
            BottomNavItem.Profile
        )
    } else {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.Catalog,
            BottomNavItem.Spk,
            BottomNavItem.Adoptions,
            BottomNavItem.Profile
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = NavigationBarDefaults.Elevation
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.title) },
                label = { Text(item.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
