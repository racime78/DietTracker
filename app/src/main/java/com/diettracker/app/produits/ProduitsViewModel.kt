package com.diettracker.app.produits

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.diettracker.app.Aliment
import kotlin.math.round
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

class ProduitsViewModel : ViewModel() {

    var uiState by mutableStateOf(ProduitsUiState())
        private set

    // 1. Modifier le code-barres

    fun modifierCodeBarres(nouveauTexte: String) {

        if (nouveauTexte.all { it.isDigit() }) {

            uiState = uiState.copy(
                codeBarres = nouveauTexte
            )
        }
    }

    // 2. Modifier la quantité

    fun modifierQuantite(nouveauTexte: String) {

        if (nouveauTexte.all { it.isDigit() }
            && nouveauTexte.length <= 5) {

            uiState = uiState.copy(
                quantiteSaisie = nouveauTexte
            )
        }
    }

    // 3. Créer un aliment à ajouter au journal

    fun creerAliment(): Aliment? {

        if (uiState.quantite > 0
            && uiState.caloriesPour100g >= 0
            && uiState.nomProduit.isNotBlank()
            && !uiState.chargement) {

            val aliment = Aliment(
                uiState.nomProduit,
                round(uiState.caloriesCalculees).toInt()
            )

            uiState = uiState.copy(
                quantiteSaisie = ""
            )

            return aliment
        }

        return null
    }

    fun lancerRecherche() {

        if (uiState.codeBarres.isBlank() || uiState.chargement) {
            return
        }

        val codeBarres = uiState.codeBarres.trim()

        uiState = uiState.copy(
            chargement = true,
            resultat = "",
            erreur = "",
            nomProduit = "",
            caloriesPour100g = -1.0,
            quantiteSaisie = ""
        )

        viewModelScope.launch {

            try {

                val reponse = withContext(Dispatchers.IO) {
                    rechercherProduit(codeBarres)
                }

                val json = JSONObject(reponse)

                if (json.optInt("status") == 1) {

                    val produit = json.getJSONObject("product")

                    val nom = produit.optString(
                        "product_name",
                        "Produit sans nom"
                    ).ifBlank { "Produit sans nom" }

                    val nutriments = produit.optJSONObject("nutriments")

                    val calories = nutriments?.optDouble(
                        "energy-kcal_100g",
                        -1.0
                    ) ?: -1.0

                    if (calories.isFinite() && calories >= 0) {

                        uiState = uiState.copy(
                            nomProduit = nom,
                            caloriesPour100g = calories,
                            resultat = "$nom : $calories kcal / 100 g"
                        )

                    } else {

                        uiState = uiState.copy(
                            nomProduit = nom,
                            resultat = "Calories non disponibles"
                        )
                    }

                } else {

                    uiState = uiState.copy(
                        resultat = "Produit introuvable"
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                uiState = uiState.copy(
                    erreur = "Impossible de rechercher le produit"
                )

            } finally {

                uiState = uiState.copy(
                    chargement = false
                )
            }
        }
    }
}