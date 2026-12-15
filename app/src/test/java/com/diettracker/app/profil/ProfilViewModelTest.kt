package com.diettracker.app.profil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfilViewModelTest {

    @Test
    fun passerEnModeInscriptionEffaceLeMotDePasse() {
        val modele = ProfilViewModel()
        modele.modifierMotDePasse("exemple")

        modele.changerMode()

        assertTrue(modele.uiState.modeInscription)
        assertEquals("", modele.uiState.motDePasse)
    }

    @Test
    fun refuseUnMotDePasseTropCourtPourInscription() {
        val modele = ProfilViewModel()
        modele.changerMode()
        modele.modifierPrenom("Camille")
        modele.modifierNom("Martin")
        modele.modifierAdresseMail("camille@example.com")
        modele.modifierMotDePasse("12345")

        modele.validerFormulaire()

        assertTrue(modele.uiState.afficherMessage)
        assertEquals("Mot de passe trop court", modele.uiState.titreMessage)
        assertFalse(modele.uiState.chargement)
    }
}
