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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.diettracker.app.ui.theme.DietTrackerTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DietTrackerTheme {
                ApplicationDietTracker()
            }
        }
    }
}

@Composable
fun ApplicationDietTracker() {

    var pageActuelle by rememberSaveable {
        mutableStateOf("Accueil")
    }

    val aliments = remember {
        mutableStateListOf(
            Aliment("Riz", 250),
            Aliment("Poulet", 180),
            Aliment("Pomme", 80)
        )
    }

    var objectif by rememberSaveable {
        mutableIntStateOf(2000)
    }

    var caloriesManuelles by rememberSaveable {
        mutableIntStateOf(0)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        bottomBar = {
            NavigationBar {

                listOf("Accueil", "Produits", "Progression", "Profil").forEach { page ->

                    NavigationBarItem(
                        selected = pageActuelle == page,
                        onClick = {
                            pageActuelle = page
                        },
                        icon = {
                            Text(
                                when (page) {
                                    "Accueil" -> "🏠"
                                    "Produits" -> "🔎"
                                    "Progression" -> "📷"
                                    else -> "👤"
                                }
                            )
                        },
                        label = {
                            Text(page)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        when (pageActuelle) {

            "Accueil" -> CalorieCounter(
                aliments = aliments,
                objectif = objectif,
                modifierObjectif = { nouvelleValeur ->
                    objectif = nouvelleValeur
                },
                caloriesManuelles = caloriesManuelles,
                modifierCaloriesManuelles = { nouvelleValeur ->
                    caloriesManuelles = nouvelleValeur
                },
                modifier = Modifier.padding(innerPadding)
            )

            "Produits" -> EcranProduits(
                ajouterAliment = { nouvelAliment ->
                    aliments.add(nouvelAliment)
                },
                modifier = Modifier.padding(innerPadding)
            )

            "Progression" -> EcranProgression(
                modifier = Modifier.padding(innerPadding)
            )

            "Profil" -> EcranProfil(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun CalorieCounter(
    aliments: MutableList<Aliment>,
    objectif: Int,
    modifierObjectif: (Int) -> Unit,
    caloriesManuelles: Int,
    modifierCaloriesManuelles: (Int) -> Unit,
    modifier: Modifier = Modifier
)
{
// Calcul automatique des calories

    val caloriesJournal = aliments.sumOf { aliment ->
        aliment.calories
    }

    val caloriesConsommees = caloriesJournal + caloriesManuelles

    val caloriesRestantes = objectif - caloriesConsommees

    val progression = (caloriesConsommees / objectif.toFloat())
        .coerceIn(0f, 1f)

// 4. Saisie des nouveaux aliments
    var nomAlimentSaisi by rememberSaveable {
        mutableStateOf("")
    }

    var caloriesAlimentSaisies by rememberSaveable {
        mutableStateOf("")
    }

    val caloriesAlimentConverties = caloriesAlimentSaisies.toIntOrNull()

    var caloriesManuellesSaisies by rememberSaveable {
        mutableStateOf("")
    }

    val caloriesManuellesConverties = caloriesManuellesSaisies.toIntOrNull()

// 5. Modification de l'objectif
    var afficherDialogueObjectif by rememberSaveable {
        mutableStateOf(false)
    }

    var nouvelObjectifSaisi by rememberSaveable {
        mutableStateOf("")
    }

    val objectifConverti = nouvelObjectifSaisi.toIntOrNull()

// 6. Réinitialisation du journal
    var afficherDialogueReset by rememberSaveable {
        mutableStateOf(false)
    }

    Column (
        modifier = modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        TitreApplication(titre = "DietTracker")
        CarteCalories(objectif = objectif, consommees = caloriesConsommees, restantes = caloriesRestantes, progression = progression)

        Button(
            onClick = {
                nouvelObjectifSaisi = objectif.toString()
                afficherDialogueObjectif = true
            },
            modifier = Modifier.fillMaxWidth()

        ) {
            Text("Modifier mon Objectif")
        }

        if (afficherDialogueObjectif) {
            AlertDialog(
                onDismissRequest = {
                    afficherDialogueObjectif = false
                },
                title = {
                    Text("Modifier mon objectif")
                },
                text ={ OutlinedTextField(
                    value = nouvelObjectifSaisi,
                    label = {Text("Objectif quotidien (kcal)")},
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    onValueChange = { nouveauTexte ->

                        if (nouveauTexte.all {it.isDigit()} && nouveauTexte.length <= 5) {
                            nouvelObjectifSaisi = nouveauTexte
                        }
                    },
                )
                },
                confirmButton = {
                    TextButton(
                        enabled = objectifConverti != null && objectifConverti > 0,
                        onClick = {
                            if (objectifConverti != null && objectifConverti > 0) {
                                modifierObjectif(objectifConverti)
                                afficherDialogueObjectif = false
                            }
                        }
                    ) {
                        Text("Valider")
                    }
                },

                        dismissButton = {
                    TextButton(
                        onClick = {
                                afficherDialogueObjectif = false
                        }
                    )
                    {
                        Text("Annuler")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))


        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                afficherDialogueReset = true
            },
            enabled = caloriesConsommees > 0
        ) {
            Text("Réinitialiser les Calories")
        }

        if (afficherDialogueReset) {
            AlertDialog(
                onDismissRequest = {
                    afficherDialogueReset = false
                },
                title = {
                    Text("Confirmer la réinitialisation")
                },
                text = {
                    Text("Voulez-vous vraiment remettre les calories consommées à zéro ?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            aliments.clear()
                            modifierCaloriesManuelles(0)
                            afficherDialogueReset = false
                        }
                    )
                    {
                        Text("Réinitialiser")
                    }
                },
                        dismissButton = {
                    TextButton(
                        onClick = {
                            afficherDialogueReset = false
                        }
                    )
                    {
                        Text("Annuler")
                    }
                }


            )
        }

        Text("Journal Alimentaire")
        aliments.forEach { aliment ->
            Row (
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            )
            {
                Text("${aliment.nom} : ${aliment.calories} kcal")
                Button(
                    onClick = {aliments.remove(aliment)}
                ) {
                  Text("Supprimer")
                }
            }
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                aliments.add(Aliment("Banane", 105))
            }
        )
        {
            Text("Ajouter une Banane")
        }

        OutlinedTextField(
            value = nomAlimentSaisi,
            onValueChange = { nouveauTexte ->
                nomAlimentSaisi = nouveauTexte
            },
            label = {Text("Nom de l'aliment'")},
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = caloriesAlimentSaisies,
            onValueChange = { nouveauTexte ->
                    if (nouveauTexte.all {it.isDigit()} && nouveauTexte.length <= 5) {
                        caloriesAlimentSaisies = nouveauTexte
                    }
                },
            label = {Text("Calorie (kcal)")},
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (nomAlimentSaisi.isNotBlank() && caloriesAlimentConverties != null && caloriesAlimentConverties > 0){
                    aliments.add(Aliment(nomAlimentSaisi.trim(), caloriesAlimentConverties))
                    nomAlimentSaisi = ""
                    caloriesAlimentSaisies = ""
                }
            },
            enabled = nomAlimentSaisi.isNotBlank() && caloriesAlimentConverties != null && caloriesAlimentConverties > 0

        )
        {
            Text("Enregistrer l'aliment")
        }

        OutlinedTextField(
            value = caloriesManuellesSaisies,
            onValueChange = { nouveauTexte ->

                if (nouveauTexte.all {it.isDigit()} && nouveauTexte.length <= 5) {
                    caloriesManuellesSaisies = nouveauTexte
                }
            },
            label = {Text("Ajout manuel (kcal)")},
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (caloriesManuellesConverties != null && caloriesManuellesConverties > 0) {
                    modifierCaloriesManuelles(caloriesManuelles + caloriesManuellesConverties)
                    caloriesManuellesSaisies = ""
                }
            },
            enabled = caloriesManuellesConverties != null && caloriesManuellesConverties > 0
        ) {
            Text("Ajouter les calories")
        }

    }


}