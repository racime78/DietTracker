package com.diettracker.app.profil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EcranProfil(
    objectif: Int,
    modifier: Modifier = Modifier
) {

    val profilViewModel: ProfilViewModel = viewModel()
    val uiState = profilViewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        profilViewModel.observerSession()
    }

    LaunchedEffect(uiState.identifiantUtilisateur) {
        if (uiState.identifiantUtilisateur != null) {
            profilViewModel.chargerPhotoProfil()
        }
    }

    val selectionPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            profilViewModel.modifierPhoto(context, uri)
        }
    }

    Column(
        modifier = modifier.padding(16.dp)
    ) {

        if (uiState.chargementSession) {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = Color(0xFF206B47)
                )
            }

        } else if (uiState.utilisateurConnecte) {

            ProfilUtilisateur(
                prenom = uiState.prenomUtilisateur,
                nom = uiState.nomUtilisateur,
                adresseMail = uiState.mailUtilisateur,
                objectif = objectif,
                photo = uiState.photoTelechargee,
                chargement = uiState.chargement,
                chargementPhoto = uiState.chargementPhoto,

                modifierPhoto = {
                    selectionPhoto.launch("image/*")
                },

                modifierInformations = {
                    profilViewModel.ouvrirModification()
                },

                deconnecter = {
                    profilViewModel.deconnexion()
                }
            )

        } else {

            FormulaireConnexion(
                prenom = uiState.prenom,
                nom = uiState.nom,
                adresseMail = uiState.adresseMail,
                motDePasse = uiState.motDePasse,
                modeInscription = uiState.modeInscription,
                chargement = uiState.chargement,

                modifierPrenom = {
                    profilViewModel.modifierPrenom(it)
                },

                modifierNom = {
                    profilViewModel.modifierNom(it)
                },

                modifierAdresseMail = {
                    profilViewModel.modifierAdresseMail(it)
                },

                modifierMotDePasse = {
                    profilViewModel.modifierMotDePasse(it)
                },

                valider = {
                    profilViewModel.validerFormulaire()
                },

                changerMode = {
                    profilViewModel.changerMode()
                }
            )
        }

        if (uiState.afficherModification) {

            DialogueModificationProfil(
                prenom = uiState.nouveauPrenom,
                nom = uiState.nouveauNom,

                modifierPrenom = {
                    profilViewModel.modifierNouveauPrenom(it)
                },

                modifierNom = {
                    profilViewModel.modifierNouveauNom(it)
                },

                chargement = uiState.chargement,

                enregistrer = {
                    profilViewModel.enregistrerModification()
                },

                fermer = {
                    profilViewModel.fermerModification()
                }
            )
        }

        if (uiState.chargement) {
            Text("Chargement en cours...")
        }

        if (uiState.afficherMessage) {

            DialogueMessage(
                titre = uiState.titreMessage,
                message = uiState.message,

                fermer = {
                    profilViewModel.fermerMessage()
                }
            )
        }
    }
}