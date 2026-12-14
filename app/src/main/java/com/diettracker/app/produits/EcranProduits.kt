package com.diettracker.app.produits

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.diettracker.app.Aliment

@Composable
fun EcranProduits(
    ajouterAliment: (Aliment) -> Unit,
    modifier: Modifier = Modifier
) {

    // 1. Récupération du ViewModel et du UiState

    val produitsViewModel: ProduitsViewModel = viewModel()

    val uiState = produitsViewModel.uiState

    // 2. Interface

    Column(
        modifier = modifier.padding(16.dp)
    ) {

        Text("Recherche de produits - Open Food Facts")

        OutlinedTextField(
            value = uiState.codeBarres,

            onValueChange = { nouveauTexte ->
                produitsViewModel.modifierCodeBarres(nouveauTexte)
            },

            label = {
                Text("Code-barres du produit")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            singleLine = true,

            enabled = !uiState.chargement
        )

        Button(
            enabled = uiState.codeBarres.isNotBlank()
                    && !uiState.chargement,

            onClick = {
                produitsViewModel.lancerRecherche()
            }
        ) {
            Text("Rechercher")
        }

        // 3. Affichage des différents états

        if (uiState.chargement) {

            CircularProgressIndicator()

            Text("Recherche en cours...")

        } else if (uiState.erreur.isNotBlank()) {

            Text(
                text = uiState.erreur,
                color = MaterialTheme.colorScheme.error
            )

        } else if (uiState.resultat.isNotBlank()) {

            Text(uiState.resultat)

        } else {

            Text("Saisissez un code-barres pour rechercher un produit.")
        }

        // 4. Quantité consommée

        OutlinedTextField(
            value = uiState.quantiteSaisie,

            onValueChange = { nouveauTexte ->
                produitsViewModel.modifierQuantite(nouveauTexte)
            },

            label = {
                Text("Quantité consommée (g)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),

            singleLine = true,

            enabled = !uiState.chargement
        )

        // 5. Affichage des calories

        if (
            uiState.quantite > 0 &&
            uiState.caloriesPour100g >= 0 &&
            !uiState.chargement
        ) {

            Text(
                "Calories consommées : %.1f kcal"
                    .format(uiState.caloriesCalculees)
            )

            // 6. Ajout au journal alimentaire

            Button(
                onClick = {

                    val aliment = produitsViewModel.creerAliment()

                    if (aliment != null) {
                        ajouterAliment(aliment)
                    }
                }
            ) {
                Text("Ajouter au journal alimentaire")
            }
        }
    }
}