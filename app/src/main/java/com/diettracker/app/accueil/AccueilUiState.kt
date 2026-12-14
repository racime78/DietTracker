package com.diettracker.app.accueil

import com.diettracker.app.Aliment

data class AccueilUiState(

    val aliments: List<Aliment> = listOf(
        Aliment("Riz", 250),
        Aliment("Poulet", 180),
        Aliment("Pomme", 80)
    ),

    val objectif: Int = 2000,

    val caloriesManuelles: Int = 0

) {

    val caloriesJournal: Int
        get() = aliments.sumOf { it.calories }

    val caloriesConsommees: Int
        get() = caloriesJournal + caloriesManuelles

    val caloriesRestantes: Int
        get() = objectif - caloriesConsommees

    val progression: Float
        get() = (caloriesConsommees / objectif.toFloat())
            .coerceIn(0f, 1f)
}