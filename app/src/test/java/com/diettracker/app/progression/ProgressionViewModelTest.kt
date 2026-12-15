package com.diettracker.app.progression

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import java.io.File
import org.junit.Test

class ProgressionViewModelTest {

    @Test
    fun selectionnerUnePhotoRemplaceLaPrecedente() {
        val modele = ProgressionViewModel()
        val nouvellePhoto = File("nouvelle.jpg")
        modele.selectionnerPhoto(File("ancienne.jpg"))

        modele.selectionnerPhoto(nouvellePhoto)

        assertEquals(nouvellePhoto, modele.uiState.photoSelectionnee)
    }

    @Test
    fun fermerLaPhotoEffaceLaSelection() {
        val modele = ProgressionViewModel()
        modele.selectionnerPhoto(File("photo.jpg"))

        modele.fermerPhoto()

        assertNull(modele.uiState.photoSelectionnee)
    }
}
