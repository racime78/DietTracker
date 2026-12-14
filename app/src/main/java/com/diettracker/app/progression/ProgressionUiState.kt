package com.diettracker.app.progression

import java.io.File

data class ProgressionUiState(

    val listePhotos: List<File> = emptyList(),
    val photoSelectionnee: File? = null,
    val message: String = "",
    val erreur: String = "",
    val chargement: Boolean = false,
    val chargementSession: Boolean = true,
    val utilisateurConnecte: Boolean = false

) {

    val nombrePhotos: Int
        get() = listePhotos.size

    val galerieVide: Boolean
        get() = listePhotos.isEmpty()
}