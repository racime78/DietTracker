package com.diettracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.diettracker.app.ui.theme.DietTrackerTheme
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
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
        mutableIntStateOf(750)
    }
    val caloriesRestantes = objectif - caloriesConsommees
    var caloriesSaisies by remember {
        mutableStateOf("")
    }
    val caloriesConverties = caloriesSaisies.toIntOrNull()
    val vertFonce = Color(0xFF174D3A)
    val vertSauge = Color(0xFFA9BFA8)


    Column (
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Card(
            border = BorderStroke(1.dp, vertFonce),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = vertSauge)
        ) {
            Column(modifier = Modifier.padding(16.dp),verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Objectif : $objectif kcal", color = vertFonce, fontSize = 20.sp, fontWeight = FontWeight.Bold)

                Row (modifier = Modifier.fillMaxWidth()) {

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text= "Consommées :", color = vertFonce, fontSize = 14.sp, fontWeight = FontWeight.Normal)
                        Text( text = "$caloriesConsommees kcal", color = vertFonce, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text="Restantes :", color = vertFonce, fontSize = 14.sp, fontWeight = FontWeight.Normal)
                        Text( text = "$caloriesRestantes kcal", color = vertFonce, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                }

        }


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
                    caloriesConsommees += caloriesConverties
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