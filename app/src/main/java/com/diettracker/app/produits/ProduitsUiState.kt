package com.diettracker.app.produits

data class ProduitsUiState(

    val codeBarres: String = "",
    val resultat: String = "",
    val chargement: Boolean = false,
    val quantiteSaisie: String = "",
    val caloriesPour100g: Double = -1.0,
    val nomProduit: String = "",
    val erreur: String = ""

) {

    val quantite: Int
        get() = quantiteSaisie.toIntOrNull() ?: 0

    val caloriesCalculees: Double
        get() = if (caloriesPour100g >= 0 && quantite > 0) {
            caloriesPour100g * quantite / 100
        } else {
            0.0
        }
}