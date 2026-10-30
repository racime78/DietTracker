package com.diettracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.diettracker.app.ui.theme.DietTrackerTheme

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
fun CalorieCounter(modifier: Modifier = Modifier)
{
    val objectif = 2000
    var caloriesConsommees by rememberSaveable {
        mutableIntStateOf(750)
    }
    val caloriesRestantes = objectif - caloriesConsommees
    var caloriesSaisies by rememberSaveable {
        mutableStateOf("")
    }
    val caloriesConverties = caloriesSaisies.toIntOrNull()
    val progression = (caloriesConsommees /objectif.toFloat()).coerceIn(0f, 1f)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current


    Column (
        modifier = modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        TitreApplication(titre = "DietTracker")
        CarteCalories(objectif = objectif, consommees = caloriesConsommees, restantes = caloriesRestantes, progression = progression)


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

        OutlinedTextField(
            value = caloriesSaisies,
            label = { Text("Calorie à ajouter ou retirer") },
            placeholder = { Text("Ex : 250") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            supportingText = {
                Text("${caloriesSaisies.length} / 5", modifier = Modifier.fillMaxWidth(),textAlign = TextAlign.End)
            },
            onValueChange = { nouveauTexte ->

                if (nouveauTexte.all {it.isDigit()} && nouveauTexte.length <= 5) {
                    caloriesSaisies = nouveauTexte
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done

            ),
                    keyboardActions = KeyboardActions(
                    onDone = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                    ),

            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Calories"
                )
                    },


            trailingIcon = {

                if (caloriesSaisies.isNotEmpty()) {

                    IconButton(
                        onClick = {
                            caloriesSaisies = ""
                        }

                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Effacer la saisie"
                        )

                      }
                }
            }


        )

        Button(
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                disabledContentColor = MaterialTheme.colorScheme.onSurface
            ),
            modifier = Modifier.fillMaxWidth(),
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

        OutlinedButton(
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary,
                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),

            border = BorderStroke(
                width = 1.dp,
                 color = if(caloriesConverties != null && caloriesConverties > 0 && caloriesConsommees >= caloriesConverties){
                    MaterialTheme.colorScheme.primary
                } else{
                     MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                }
            ),

                onClick = {
                    if (caloriesConverties != null && caloriesConverties > 0 && caloriesConsommees >= caloriesConverties){
                        caloriesConsommees -= caloriesConverties
                        caloriesSaisies = ""

                    }
                },
                enabled = caloriesConverties != null && caloriesConverties > 0 && caloriesConsommees >= caloriesConverties,
                modifier = Modifier.fillMaxWidth()
                ) {
                Text("Retirer les calories Saisies")
            }





    }


}