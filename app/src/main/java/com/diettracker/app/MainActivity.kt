package com.diettracker.app

import android.R.attr.enabled
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.diettracker.app.ui.theme.DietTrackerTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.Button
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TextField
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietTrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalorieCounter(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun CalorieCounter(modifier: Modifier = Modifier) {
    // Nos variables seront ici
    val objectif = 2000
    var caloriesConsommees by remember {
        mutableStateOf(750)
    }
    val caloriesRestantes = objectif - caloriesConsommees
    var caloriesSaisies by remember {
        mutableStateOf("")
    }
    val caloriesConverties = caloriesSaisies.toIntOrNull()


    Column (
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Nos textes seront ici
        Text("Objectif : $objectif kcal")
        Text("Consommées : $caloriesConsommees kcal")
        Text("Restantes : $caloriesRestantes kcal")

        Spacer(modifier = Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()) {

            Button(
                onClick = {
                    caloriesConsommees += 200
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Ajouter 200 kcal")
            }

            Button(
                onClick = {
                    if (caloriesConsommees >= 200){
                        caloriesConsommees -= 200
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = caloriesConsommees >= 200
            ) {
                Text("Retirer 200 kcal")
            }
        }

        TextField(
            value = caloriesSaisies,
            onValueChange = { nouveauTexte ->
                caloriesSaisies = nouveauTexte
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )

        )

        Button(
            onClick = {
                if (caloriesConverties != null && caloriesConverties > 0){
                    caloriesConsommees = caloriesConsommees + caloriesConverties
                    caloriesSaisies = ""
                }
            },
            enabled = caloriesConverties != null && caloriesConverties > 0
        ) {
            Text("Ajouter les calories Saisies")
        }
            Button(
                onClick = {
                    if (caloriesConverties != null && caloriesConverties > 0 && caloriesConsommees >= caloriesConverties){
                        caloriesConsommees -= caloriesConverties
                        caloriesSaisies = ""

                    }
                },
                enabled = caloriesConverties != null && caloriesConverties > 0 && caloriesConsommees >= caloriesConverties
            ) {
                Text("Retirer les calories Saisies")
            }

    }


}

@Preview(showBackground = true)
@Composable
fun CalorieCounterPreview() {
    DietTrackerTheme {
        CalorieCounter()
    }
}