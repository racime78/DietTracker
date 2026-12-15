package com.diettracker.app.accueil

import com.diettracker.app.Aliment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccueilViewModelTest {

    @Test
    fun additionneLesCaloriesDuJournalEtLesCaloriesManuelles() {
        val modele = AccueilViewModel()
        modele.reinitialiserJournal()
        modele.modifierObjectif(1800)

        modele.ajouterAliment(Aliment("Riz", 250))
        modele.ajouterCaloriesManuelles(100)

        assertEquals(350, modele.uiState.caloriesConsommees)
        assertEquals(1450, modele.uiState.caloriesRestantes)
    }

    @Test
    fun reinitialiserLeJournalConserveLeButCalorique() {
        val modele = AccueilViewModel()
        modele.modifierObjectif(2200)
        modele.ajouterAliment(Aliment("Poire", 80))
        modele.ajouterCaloriesManuelles(120)

        modele.reinitialiserJournal()

        assertTrue(modele.uiState.aliments.isEmpty())
        assertEquals(0, modele.uiState.caloriesConsommees)
        assertEquals(2200, modele.uiState.objectif)
    }
}
