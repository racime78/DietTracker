package com.diettracker.app.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EcranProfil(objectif: Int, modifier: Modifier = Modifier) {
    val modele: ProfilViewModel = viewModel()
    val etat = modele.uiState
    val contexte = LocalContext.current

    LaunchedEffect(Unit) {
        modele.observerSession()
    }

    LaunchedEffect(etat.identifiantUtilisateur, etat.chargement) {
        if (etat.utilisateurConnecte && !etat.chargement && etat.photoTelechargee == null) {
            modele.chargerPhotoProfil()
        }
    }

    val selectionPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            modele.modifierPhoto(contexte, uri)
        }
    }

    Box(modifier.fillMaxSize().padding(16.dp)) {
        when {
            etat.chargementSession -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            etat.utilisateurConnecte -> ProfilUtilisateur(
                etat = etat,
                objectif = objectif,
                modifierPhoto = { selectionPhoto.launch("image/*") },
                modifierInformations = modele::ouvrirModification,
                deconnecter = modele::deconnexion
            )
            else -> FormulaireConnexion(
                etat = etat,
                modifierPrenom = modele::modifierPrenom,
                modifierNom = modele::modifierNom,
                modifierAdresseMail = modele::modifierAdresseMail,
                modifierMotDePasse = modele::modifierMotDePasse,
                valider = modele::validerFormulaire,
                changerMode = modele::changerMode
            )
        }
    }

    if (etat.afficherModification) {
        DialogueModificationProfil(
            etat = etat,
            modifierPrenom = modele::modifierNouveauPrenom,
            modifierNom = modele::modifierNouveauNom,
            enregistrer = modele::enregistrerModification,
            fermer = modele::fermerModification
        )
    }

    if (etat.afficherMessage) {
        DialogueMessage(etat.titreMessage, etat.message, modele::fermerMessage)
    }
}
