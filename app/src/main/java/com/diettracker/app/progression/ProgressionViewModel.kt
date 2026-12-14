package com.diettracker.app.progression

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import java.io.File
import android.content.Context
import androidx.lifecycle.viewModelScope
import com.diettracker.app.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

class ProgressionViewModel : ViewModel() {

    var uiState by mutableStateOf(ProgressionUiState())
        private set

    init {
        observerSession()
    }

    fun modifierListePhotos(photos: List<File>) {

        uiState = uiState.copy(
            listePhotos = photos
        )
    }

    fun selectionnerPhoto(photo: File) {

        uiState = uiState.copy(
            photoSelectionnee = photo
        )
    }

    fun fermerPhoto() {

        uiState = uiState.copy(
            photoSelectionnee = null
        )
    }

    fun afficherMessage(message: String) {

        uiState = uiState.copy(
            message = message,
            erreur = ""
        )
    }

    fun afficherErreur(erreur: String) {

        uiState = uiState.copy(
            erreur = erreur,
            message = ""
        )
    }

    fun effacerMessages() {

        uiState = uiState.copy(
            message = "",
            erreur = ""
        )
    }

    fun observerSession() {

        viewModelScope.launch {

            supabase.auth.sessionStatus.collect { statut ->

                val utilisateurConnecte =
                    statut is SessionStatus.Authenticated

                uiState = uiState.copy(
                    chargementSession =
                        statut is SessionStatus.Initializing,

                    utilisateurConnecte = utilisateurConnecte
                )

                if (!utilisateurConnecte) {

                    uiState = uiState.copy(
                        listePhotos = emptyList(),
                        photoSelectionnee = null,
                        message = "",
                        erreur = "",
                        chargement = false
                    )
                }
            }
        }
    }

    fun chargerPhotos(context: Context) {

        if (!uiState.utilisateurConnecte) {
            return
        }

        val contexteApplication = context.applicationContext

        viewModelScope.launch {

            uiState = uiState.copy(
                chargement = true,
                erreur = ""
            )

            try {

                val photos = withContext(Dispatchers.IO) {
                    recupererPhotosProgression(contexteApplication)
                }

                if (uiState.utilisateurConnecte) {
                    modifierListePhotos(photos)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (uiState.utilisateurConnecte) {
                    afficherErreur(
                        "Impossible de charger les photos"
                    )
                }

            } finally {

                uiState = uiState.copy(
                    chargement = false
                )
            }
        }
    }

    fun traiterResultatCamera(
        context: Context,
        fichier: File,
        resultat: Boolean
    ) {

        if (resultat && fichier.length() > 0) {

            if (uiState.utilisateurConnecte) {

                chargerPhotos(context)

                afficherMessage("Photo enregistrée")
            }

        } else {

            fichier.delete()

            if (uiState.utilisateurConnecte) {

                chargerPhotos(context)

                afficherErreur(
                    "Prise de photo annulée ou échouée"
                )
            }
        }
    }

    fun supprimerPhoto(context: Context, fichier: File) {

        if (!uiState.utilisateurConnecte) {
            return
        }

        try {

            if (supprimerPhotoProgression(fichier)) {

                fermerPhoto()

                chargerPhotos(context)

                afficherMessage("Photo supprimée")

            } else {

                fermerPhoto()

                afficherErreur(
                    "Impossible de supprimer la photo"
                )
            }

        } catch (e: Exception) {

            fermerPhoto()

            afficherErreur(
                "Impossible de supprimer la photo"
            )
        }
    }
}