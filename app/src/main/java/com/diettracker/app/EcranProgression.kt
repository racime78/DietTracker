package com.diettracker.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EcranProgression(modifier: Modifier = Modifier) {
    Text(
        text = "Mes photos de progression",
        modifier = modifier.padding(16.dp)
    )
}