package com.diettracker.app.accueil

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.diettracker.app.Aliment

class AccueilViewModel : ViewModel() {

    var uiState by mutableStateOf(AccueilUiState())
        private set

    fun ajouterAliment(aliment: Aliment) {

        uiState = uiState.copy(
            aliments = uiState.aliments + aliment
        )
    }

    fun supprimerAliment(aliment: Aliment) {

        uiState = uiState.copy(
            aliments = uiState.aliments - aliment
        )
    }

    fun modifierObjectif(nouvelObjectif: Int) {

        if (nouvelObjectif > 0) {

            uiState = uiState.copy(
                objectif = nouvelObjectif
            )
        }
    }

    fun ajouterCaloriesManuelles(calories: Int) {

        if (calories > 0) {

            uiState = uiState.copy(
                caloriesManuelles = uiState.caloriesManuelles + calories
            )
        }
    }


    fun reinitialiserJournal() {

        uiState = uiState.copy(
            aliments = emptyList(),
            caloriesManuelles = 0
        )
    }
}