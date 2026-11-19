package com.diettracker.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.diettracker.app.ui.theme.DietTrackerTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TitreApplication(titre : String)
{
    Text(text = titre, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}

@Preview(showBackground = true)
@Composable
fun PreviewTitreClair() {
    DietTrackerTheme(darkTheme = false) {
        TitreApplication(titre = "DietTracker")
    }
}

@Preview(showBackground = true,backgroundColor = 0xFF121C17)
@Composable
fun PreviewTitreSombre() {
    DietTrackerTheme(darkTheme = true) {
        TitreApplication(titre = "DietTracker")
    }
}