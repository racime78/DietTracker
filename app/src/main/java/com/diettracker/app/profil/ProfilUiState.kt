package com.diettracker.app.profil

import androidx.compose.ui.graphics.ImageBitmap

data class ProfilUiState(

    val prenom: String = "",
    val nom: String = "",
    val adresseMail: String = "",
    val motDePasse: String = "",
    val modeInscription: Boolean = false,

    val utilisateurConnecte: Boolean = false,
    val identifiantUtilisateur: String? = null,
    val prenomUtilisateur: String = "",
    val nomUtilisateur: String = "",
    val mailUtilisateur: String = "",

    val chargement: Boolean = false,
    val chargementSession: Boolean = true,
    val chargementPhoto: Boolean = false,

    val photoTelechargee: ImageBitmap? = null,

    val message: String = "",
    val titreMessage: String = "",
    val afficherMessage: Boolean = false,

    val afficherModification: Boolean = false,
    val nouveauPrenom: String = "",
    val nouveauNom: String = ""

) {

    val formulaireValide: Boolean
        get() = adresseMail.isNotBlank() &&
                motDePasse.length >= 6 &&
                (!modeInscription ||
                        (prenom.isNotBlank() && nom.isNotBlank()))

    val modificationValide: Boolean
        get() = nouveauPrenom.isNotBlank() &&
                nouveauNom.isNotBlank()
}