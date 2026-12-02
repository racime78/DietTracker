
package com.diettracker.app

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BarreNavigation(
    pageActuelle: String,
    changerPage: (String) -> Unit
) {

    // 1. Couleurs

    val vertPrincipal = Color(0xFF206B47)
    val vertSecondaire = Color(0xFFE0EEE4)
    val fond = Color(0xFFF5F7F5)
    val gris = Color(0xFF6B7280)

    // 2. Liste des pages

    val pages = listOf(
        "Accueil",
        "Produits",
        "Progression",
        "Profil"
    )

    // 3. Barre de navigation

    NavigationBar(
        containerColor = fond,
        tonalElevation = 0.dp
    ) {

        pages.forEach { page ->

            NavigationBarItem(
                selected = pageActuelle == page,

                onClick = {
                    changerPage(page)
                },

                icon = {

                    Icon(
                        imageVector = when (page) {
                            "Accueil" -> Icons.Filled.Home
                            "Produits" -> Icons.Filled.Search
                            "Progression" -> Icons.Filled.PhotoCamera
                            else -> Icons.Filled.Person
                        },
                        contentDescription = page
                    )
                },

                label = {
                    Text(page)
                },

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = vertPrincipal,
                    selectedTextColor = vertPrincipal,
                    indicatorColor = vertSecondaire,
                    unselectedIconColor = gris,
                    unselectedTextColor = gris
                )
            )
        }
    }
}