
package com.diettracker.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun EcranProduits(
    ajouterAliment: (Aliment) -> Unit,
    modifier: Modifier = Modifier
) {

    // 1. Variables
    var codeBarres by remember {
        mutableStateOf("")
    }

    var resultat by remember {
        mutableStateOf("")
    }

    var chargement by remember {
        mutableStateOf(false)
    }

    var quantiteSaisie by remember {
        mutableStateOf("")
    }

    var caloriesPour100g by remember {
        mutableStateOf(-1.0)
    }

    var nomProduit by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    // 2. Interface
    Column(
        modifier = modifier.padding(16.dp)
    ) {

        Text("Recherche de produits - Open Food Facts")

        OutlinedTextField(
            value = codeBarres,
            onValueChange = { nouveauTexte ->
                if (nouveauTexte.all { it.isDigit() }) {
                    codeBarres = nouveauTexte
                }
            },
            label = { Text("Code-barres du produit") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        Button(
            enabled = codeBarres.isNotBlank() && !chargement,
            onClick = {
                scope.launch {
                    chargement = true
                    resultat = "Recherche en cours..."

                    // Réinitialisation de l'ancien produit
                    caloriesPour100g = -1.0
                    nomProduit = ""
                    quantiteSaisie = ""

                    try {
                        val reponse = withContext(Dispatchers.IO) {
                            rechercherProduit(codeBarres.trim())
                        }

                        val json = JSONObject(reponse)

                        if (json.optInt("status") == 1) {

                            val produit = json.getJSONObject("product")

                            val nom = produit.optString(
                                "product_name",
                                "Nom inconnu"
                            )

                            nomProduit = nom

                            val nutriments = produit.optJSONObject("nutriments")

                            if (
                                nutriments != null &&
                                nutriments.has("energy-kcal_100g") &&
                                !nutriments.isNull("energy-kcal_100g")
                            ) {

                                val calories = nutriments.optDouble(
                                    "energy-kcal_100g",
                                    -1.0
                                )

                                if (
                                    !calories.isNaN() &&
                                    !calories.isInfinite() &&
                                    calories >= 0
                                ) {
                                    caloriesPour100g = calories
                                    resultat = "$nom\nCalories : $calories kcal / 100 g"
                                } else {
                                    resultat = "$nom\nCalories non disponibles"
                                }

                            } else {
                                resultat = "$nom\nCalories non disponibles"
                            }

                        } else {
                            resultat = "Produit introuvable"
                        }

                    } catch (e: Exception) {
                        resultat = "Erreur lors de la recherche : ${e.message}"
                    } finally {
                        chargement = false
                    }
                }
            }
        ) {
            Text("Rechercher")
        }

        Text(resultat)

        // 3. Quantité consommée
        OutlinedTextField(
            value = quantiteSaisie,
            onValueChange = { nouveauTexte ->
                if (nouveauTexte.all { it.isDigit() } && nouveauTexte.length <= 5) {
                    quantiteSaisie = nouveauTexte
                }
            },
            label = { Text("Quantité consommée (g)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true
        )

        // 4. Calcul des calories
        val quantite = quantiteSaisie.toIntOrNull()

        if (
            quantite != null &&
            quantite > 0 &&
            caloriesPour100g >= 0 &&
            !chargement
        ) {

            val caloriesCalculees = caloriesPour100g * quantite / 100

            Text(
                "Calories consommées : %.1f kcal".format(caloriesCalculees)
            )

            // 5. Ajout au journal alimentaire
            Button(
                onClick = {
                    val caloriesArrondies = kotlin.math.round(caloriesCalculees).toInt()

                    ajouterAliment(
                        Aliment(nomProduit, caloriesArrondies)
                    )

                    quantiteSaisie = ""
                }
            ) {
                Text("Ajouter au journal alimentaire")
            }
        }
    }
}

// 6. Connexion à l'API Open Food Facts
fun rechercherProduit(codeBarres: String): String {

    val adresse =
        "https://world.openfoodfacts.org/api/v2/product/$codeBarres.json"

    val connexion = URL(adresse).openConnection() as HttpURLConnection

    try {
        connexion.requestMethod = "GET"
        connexion.connectTimeout = 10000
        connexion.readTimeout = 10000

        connexion.setRequestProperty(
            "User-Agent",
            "DietTracker/1.0 (application Android étudiante)"
        )

        return connexion.inputStream.bufferedReader().use { lecteur ->
            lecteur.readText()
        }

    } finally {
        connexion.disconnect()
    }
}