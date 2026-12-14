package com.diettracker.app.accueil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.diettracker.app.Aliment
import com.diettracker.app.TitreApplication

@Composable
fun EcranAccueil(
    viewModel: AccueilViewModel,
    modifier: Modifier = Modifier
) {

    // 1. Récupération des données du UiState

    val uiState = viewModel.uiState

    val aliments = uiState.aliments
    val objectif = uiState.objectif

    val caloriesConsommees = uiState.caloriesConsommees
    val caloriesRestantes = uiState.caloriesRestantes
    val progression = uiState.progression

    // 2. Saisie des nouveaux aliments

    var nomAlimentSaisi by rememberSaveable {
        mutableStateOf("")
    }

    var caloriesAlimentSaisies by rememberSaveable {
        mutableStateOf("")
    }

    val caloriesAlimentConverties =
        caloriesAlimentSaisies.toIntOrNull()

    // 3. Saisie manuelle des calories

    var caloriesManuellesSaisies by rememberSaveable {
        mutableStateOf("")
    }

    val caloriesManuellesConverties =
        caloriesManuellesSaisies.toIntOrNull()

    // 4. Modification de l'objectif

    var afficherDialogueObjectif by rememberSaveable {
        mutableStateOf(false)
    }

    var nouvelObjectifSaisi by rememberSaveable {
        mutableStateOf("")
    }

    val objectifConverti =
        nouvelObjectifSaisi.toIntOrNull()

    // 5. Réinitialisation du journal

    var afficherDialogueReset by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)

    ) {

        TitreApplication(titre = "DietTracker")

        CarteCalories(
            objectif = objectif,
            consommees = caloriesConsommees,
            restantes = caloriesRestantes,
            progression = progression
        )

        // Modification de l'objectif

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

                text = {

                    OutlinedTextField(
                        value = nouvelObjectifSaisi,

                        label = {
                            Text("Objectif quotidien (kcal)")
                        },

                        singleLine = true,

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),

                        onValueChange = { nouveauTexte ->

                            if (
                                nouveauTexte.all { it.isDigit() }
                                && nouveauTexte.length <= 5
                            ) {
                                nouvelObjectifSaisi = nouveauTexte
                            }
                        }
                    )
                },

                confirmButton = {

                    TextButton(
                        enabled = objectifConverti != null
                                && objectifConverti > 0,

                        onClick = {

                            if (
                                objectifConverti != null
                                && objectifConverti > 0
                            ) {

                                viewModel.modifierObjectif(
                                    objectifConverti
                                )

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
                    ) {
                        Text("Annuler")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Réinitialisation des calories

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
                    Text(
                        "Voulez-vous vraiment remettre les calories consommées à zéro ?"
                    )
                },

                confirmButton = {

                    TextButton(
                        onClick = {

                            viewModel.reinitialiserJournal()

                            afficherDialogueReset = false
                        }
                    ) {
                        Text("Réinitialiser")
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            afficherDialogueReset = false
                        }
                    ) {
                        Text("Annuler")
                    }
                }
            )
        }

        // Journal alimentaire

        Text("Journal Alimentaire")

        aliments.forEach { aliment ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text("${aliment.nom} : ${aliment.calories} kcal")

                Button(
                    onClick = {
                        viewModel.supprimerAliment(aliment)
                    }
                ) {
                    Text("Supprimer")
                }
            }
        }

        // Ajout d'une banane

        Button(
            modifier = Modifier.fillMaxWidth(),

            onClick = {
                viewModel.ajouterAliment(
                    Aliment("Banane", 105)
                )
            }

        ) {
            Text("Ajouter une Banane")
        }

        // Ajout d'un aliment personnalisé

        OutlinedTextField(
            value = nomAlimentSaisi,

            onValueChange = { nouveauTexte ->
                nomAlimentSaisi = nouveauTexte
            },

            label = {
                Text("Nom de l'aliment'")
            },

            singleLine = true,

            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = caloriesAlimentSaisies,

            onValueChange = { nouveauTexte ->

                if (
                    nouveauTexte.all { it.isDigit() }
                    && nouveauTexte.length <= 5
                ) {
                    caloriesAlimentSaisies = nouveauTexte
                }
            },

            label = {
                Text("Calorie (kcal)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            singleLine = true,

            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),

            onClick = {

                if (
                    nomAlimentSaisi.isNotBlank()
                    && caloriesAlimentConverties != null
                    && caloriesAlimentConverties > 0
                ) {

                    viewModel.ajouterAliment(
                        Aliment(
                            nomAlimentSaisi.trim(),
                            caloriesAlimentConverties
                        )
                    )

                    nomAlimentSaisi = ""
                    caloriesAlimentSaisies = ""
                }
            },

            enabled = nomAlimentSaisi.isNotBlank()
                    && caloriesAlimentConverties != null
                    && caloriesAlimentConverties > 0

        ) {
            Text("Enregistrer l'aliment")
        }

        // Ajout manuel des calories

        OutlinedTextField(
            value = caloriesManuellesSaisies,

            onValueChange = { nouveauTexte ->

                if (
                    nouveauTexte.all { it.isDigit() }
                    && nouveauTexte.length <= 5
                ) {
                    caloriesManuellesSaisies = nouveauTexte
                }
            },

            label = {
                Text("Ajout manuel (kcal)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            singleLine = true,

            modifier = Modifier.fillMaxWidth()
        )

        Button(
            modifier = Modifier.fillMaxWidth(),

            onClick = {

                if (
                    caloriesManuellesConverties != null
                    && caloriesManuellesConverties > 0
                ) {

                    viewModel.ajouterCaloriesManuelles(
                        caloriesManuellesConverties
                    )

                    caloriesManuellesSaisies = ""
                }
            },

            enabled = caloriesManuellesConverties != null
                    && caloriesManuellesConverties > 0

        ) {
            Text("Ajouter les calories")
        }
    }
}

class EcranAccueil {
}