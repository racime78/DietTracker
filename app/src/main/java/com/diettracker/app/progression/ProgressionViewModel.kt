package com.diettracker.app.progression

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class ProgressionViewModel : ViewModel() {

    var uiState by mutableStateOf(ProgressionUiState())
        private set

    fun selectionnerPhoto(photo: File) {
        uiState = uiState.copy(photoSelectionnee = photo)
    }

    fun fermerPhoto() {
        uiState = uiState.copy(photoSelectionnee = null)
    }

    fun afficherErreur(erreur: String) {
        uiState = uiState.copy(erreur = erreur, message = "")
    }

    fun chargerPhotos(contexte: Context) {
        val application = contexte.applicationContext
        uiState = uiState.copy(
            chargement = true,
            echecChargement = false,
            message = "",
            erreur = ""
        )

        viewModelScope.launch {
            try {
                val photos = withContext(Dispatchers.IO) {
                    recupererPhotosProgression(application)
                }
                uiState = uiState.copy(listePhotos = photos)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(
                    echecChargement = true,
                    erreur = "Impossible de charger les photos",
                    message = ""
                )
            } finally {
                uiState = uiState.copy(chargement = false)
            }
        }
    }

    fun traiterResultatCamera(contexte: Context, fichier: File, resultat: Boolean) {
        val enregistree = resultat && fichier.length() > 0
        if (!enregistree) {
            fichier.delete()
        }

        chargerPhotos(contexte)
        if (enregistree) {
            uiState = uiState.copy(message = "Photo enregistrée")
        } else {
            afficherErreur("Prise de photo annulée ou échouée")
        }
    }

    fun supprimerPhoto(contexte: Context, fichier: File) {
        fermerPhoto()
        val supprimee = try {
            supprimerPhotoProgression(fichier)
        } catch (e: SecurityException) {
            false
        }

        if (supprimee) {
            chargerPhotos(contexte)
            uiState = uiState.copy(message = "Photo supprimée")
        } else {
            afficherErreur("Impossible de supprimer la photo")
        }
    }
}
