package com.diettracker.app.produits

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.diettracker.app.Aliment

@Composable
fun EcranProduits(
    ajouterAliment: (Aliment) -> Unit,
    modifier: Modifier = Modifier
) {
    val modele: ProduitsViewModel = viewModel()
    val etat = modele.uiState
    val clavierNumerique = KeyboardOptions(keyboardType = KeyboardType.Number)
    val couleursBoutons = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF206B47),
        contentColor = Color.White
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Produits", style = MaterialTheme.typography.headlineMedium)
        Text("Saisissez un code-barres pour rechercher un produit sur Open Food Facts.")

        OutlinedTextField(
            value = etat.codeBarres,
            onValueChange = modele::modifierCodeBarres,
            label = { Text("Code-barres") },
            supportingText = {
                Text("Pour tester la recherche, saisissez le code-barres du Nutella 400 g : 3017620422003")
            },
            keyboardOptions = clavierNumerique,
            singleLine = true,
            enabled = !etat.chargement,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = modele::lancerRecherche,
            enabled = etat.codeBarres.isNotBlank() && !etat.chargement,
            colors = couleursBoutons,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (etat.chargement) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.Search, contentDescription = null)
            }
            Spacer(Modifier.width(8.dp))
            Text(if (etat.chargement) "Recherche en cours…" else "Rechercher")
        }

        if (etat.erreur.isNotBlank()) {
            Text(etat.erreur, color = MaterialTheme.colorScheme.error)
        } else if (etat.caloriesPour100g >= 0) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(etat.nomProduit, style = MaterialTheme.typography.titleLarge)
                    Text("${etat.caloriesPour100g} kcal pour 100 g")

                    OutlinedTextField(
                        value = etat.quantiteSaisie,
                        onValueChange = modele::modifierQuantite,
                        label = { Text("Quantité consommée (g)") },
                        keyboardOptions = clavierNumerique,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (etat.quantite > 0) {
                        Text(
                            text = "%.1f kcal pour cette portion".format(etat.caloriesCalculees),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = {
                                val aliment = modele.creerAliment()
                                if (aliment != null) {
                                    ajouterAliment(aliment)
                                }
                            },
                            colors = couleursBoutons,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Ajouter au journal")
                        }
                    }
                }
            }
        } else if (etat.resultat.isNotBlank()) {
            Text(etat.resultat, style = MaterialTheme.typography.titleMedium)
        }
    }
}
