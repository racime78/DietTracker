package com.diettracker.app.produits

import org.junit.Assert.assertEquals
import org.junit.Test

class ProduitsViewModelTest {

    @Test
    fun refuseLesLettresDansLeCodeBarres() {
        val modele = ProduitsViewModel()
        modele.modifierCodeBarres("012345")

        modele.modifierCodeBarres("012345A")

        assertEquals("012345", modele.uiState.codeBarres)
    }

    @Test
    fun limiteLaQuantiteACinqChiffres() {
        val modele = ProduitsViewModel()
        modele.modifierQuantite("12345")

        modele.modifierQuantite("123456")

        assertEquals(12345, modele.uiState.quantite)
    }
}
