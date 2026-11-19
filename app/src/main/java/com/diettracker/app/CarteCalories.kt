package com.diettracker.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diettracker.app.ui.theme.DietTrackerTheme
import androidx.compose.foundation.layout.padding

@Composable
fun CarteCalories ( objectif : Int, consommees : Int, restantes : Int, progression : Float, modifier : Modifier = Modifier)
{
    val pourcentage = (progression *100).toInt()

    Card(border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary), shape = RoundedCornerShape(20.dp), modifier = modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 6.dp))
    {

        Column(modifier = Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Objectif : $objectif kcal", color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign=TextAlign.Center)

            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.primary
            )

            Row (modifier = Modifier.fillMaxWidth(),verticalAlignment = Alignment.CenterVertically) {

                Column(modifier = Modifier.weight(1f),horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text= "Consommées :", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Normal, )
                    Text( text = "$consommees kcal", color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                VerticalDivider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.height(48.dp)
                )

                Column(modifier = Modifier.weight(1f),horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text="Restantes :", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Normal)
                    Text( text = "$restantes kcal", color = MaterialTheme.colorScheme.onSurface, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            LinearProgressIndicator(progress = {progression},modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceContainerHighest, gapSize = 0.dp)
            Text("Progression : $pourcentage %", color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth() ,textAlign = TextAlign.End, fontWeight = FontWeight.Medium)

        }

    }

}

@Preview(
    name = "Carte Calories - Clair",
    showBackground = true
)
@Composable
fun PreviewCarteCaloriesClair() {
    DietTrackerTheme(darkTheme = false) {
        CarteCalories(
            objectif = 2000,
            consommees = 750,
            restantes = 1250,
            progression = 0.375f
        )
    }
}

@Preview(
    name = "Carte Calories - Sombre",
    showBackground = true,
    backgroundColor = 0xFF121C17
)
@Composable
fun PreviewCarteCaloriesSombre() {
    DietTrackerTheme(darkTheme = true) {
        CarteCalories(
            objectif = 2000,
            consommees = 750,
            restantes = 1250,
            progression = 0.375f
        )
    }
}
