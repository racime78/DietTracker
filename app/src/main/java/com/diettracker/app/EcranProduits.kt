package com.diettracker.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EcranProduits(modifier: Modifier = Modifier) {
    Text(
        text = "Recherche de produits - Open Food Facts",
        modifier = modifier.padding(16.dp)
    )
}