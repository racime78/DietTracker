package com.diettracker.app.profil

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.diettracker.app.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.jsonPrimitive

class ProfilViewModel : ViewModel() {

    var uiState by mutableStateOf(ProfilUiState())
        private set

    private var observationSession: Job? = null

    fun modifierPrenom(prenom: String) {
        uiState = uiState.copy(prenom = prenom)
    }

    fun modifierNom(nom: String) {
        uiState = uiState.copy(nom = nom)
    }

    fun modifierAdresseMail(adresseMail: String) {
        uiState = uiState.copy(adresseMail = adresseMail)
    }

    fun modifierMotDePasse(motDePasse: String) {
        uiState = uiState.copy(motDePasse = motDePasse)
    }

    fun changerMode() {
        uiState = uiState.copy(
            modeInscription = !uiState.modeInscription,
            motDePasse = ""
        )
    }

    fun afficherMessage(titre: String, message: String) {
        uiState = uiState.copy(
            titreMessage = titre,
            message = message,
            afficherMessage = true
        )
    }

    fun fermerMessage() {
        uiState = uiState.copy(
            titreMessage = "",
            message = "",
            afficherMessage = false
        )
    }

    fun ouvrirModification() {
        uiState = uiState.copy(
            nouveauPrenom = uiState.prenomUtilisateur,
            nouveauNom = uiState.nomUtilisateur,
            afficherModification = true
        )
    }

    fun fermerModification() {
        uiState = uiState.copy(
            afficherModification = false,
            nouveauPrenom = "",
            nouveauNom = ""
        )
    }

    fun modifierNouveauPrenom(prenom: String) {
        uiState = uiState.copy(nouveauPrenom = prenom)
    }

    fun modifierNouveauNom(nom: String) {
        uiState = uiState.copy(nouveauNom = nom)
    }

    fun reinitialiserFormulaire() {
        uiState = uiState.copy(
            prenom = "",
            nom = "",
            adresseMail = "",
            motDePasse = "",
            modeInscription = false
        )
    }

    fun observerSession() {

        if (observationSession?.isActive == true) {
            return
        }

        observationSession = viewModelScope.launch {

            supabase.auth.sessionStatus.collect { statut ->

                val utilisateur =
                    if (statut is SessionStatus.Authenticated) {
                        supabase.auth.currentUserOrNull()
                    } else {
                        null
                    }

                if (utilisateur != null) {

                    val changementUtilisateur =
                        uiState.identifiantUtilisateur != utilisateur.id

                    uiState = uiState.copy(
                        chargementSession = false,
                        utilisateurConnecte = true,
                        identifiantUtilisateur = utilisateur.id,
                        prenomUtilisateur =
                            utilisateur.userMetadata
                                ?.get("prenom")
                                ?.jsonPrimitive
                                ?.content ?: "Non renseigné",
                        nomUtilisateur =
                            utilisateur.userMetadata
                                ?.get("nom")
                                ?.jsonPrimitive
                                ?.content ?: "Non renseigné",
                        mailUtilisateur = utilisateur.email ?: "",
                        motDePasse = "",
                        photoTelechargee =
                            if (changementUtilisateur) null
                            else uiState.photoTelechargee,
                        chargementPhoto =
                            if (changementUtilisateur) false
                            else uiState.chargementPhoto
                    )

                } else {

                    uiState = uiState.copy(
                        chargementSession =
                            statut is SessionStatus.Initializing,
                        utilisateurConnecte = false,
                        identifiantUtilisateur = null,
                        prenomUtilisateur = "",
                        nomUtilisateur = "",
                        mailUtilisateur = "",
                        photoTelechargee = null,
                        chargementPhoto = false,
                        afficherModification = false
                    )
                }
            }
        }
    }

    fun validerFormulaire() {

        if (uiState.chargement) {
            return
        }

        if (
            uiState.adresseMail.isBlank() ||
            uiState.motDePasse.isBlank() ||
            (uiState.modeInscription &&
                    (uiState.prenom.isBlank() ||
                            uiState.nom.isBlank()))
        ) {

            afficherMessage(
                "Champs incomplets",
                "Veuillez remplir tous les champs."
            )

            return
        }

        if (uiState.modeInscription &&
            uiState.motDePasse.length < 6
        ) {

            afficherMessage(
                "Mot de passe trop court",
                "Le mot de passe doit contenir au moins 6 caractères."
            )

            return
        }

        if (uiState.modeInscription) {
            inscription()
        } else {
            connexion()
        }
    }

    private fun connexion() {

        val adresseMail = uiState.adresseMail
        val motDePasse = uiState.motDePasse

        uiState = uiState.copy(chargement = true)

        viewModelScope.launch {

            try {

                connecterUtilisateur(
                    adresseMail,
                    motDePasse
                )

                reinitialiserFormulaire()

                afficherMessage(
                    "Connexion réussie",
                    "Vous êtes maintenant connecté à DietTracker."
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                afficherMessage(
                    "Échec de la connexion",
                    obtenirMessageErreurAuthentification(
                        e.message ?: "",
                        false
                    )
                )

            } finally {

                uiState = uiState.copy(
                    chargement = false,
                    motDePasse = ""
                )
            }
        }
    }

    private fun inscription() {

        val prenom = uiState.prenom
        val nom = uiState.nom
        val adresseMail = uiState.adresseMail
        val motDePasse = uiState.motDePasse

        uiState = uiState.copy(chargement = true)

        viewModelScope.launch {

            try {

                inscrireUtilisateur(
                    prenom,
                    nom,
                    adresseMail,
                    motDePasse
                )

                reinitialiserFormulaire()

                if (supabase.auth.currentUserOrNull() != null) {

                    afficherMessage(
                        "Inscription réussie",
                        "Votre compte a été créé. Vous êtes connecté."
                    )

                } else {

                    afficherMessage(
                        "Demande d'inscription",
                        "Si cette adresse n'est pas déjà utilisée, " +
                                "vous recevrez un e-mail de confirmation. " +
                                "Si vous possédez déjà un compte, veuillez vous connecter."
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                afficherMessage(
                    "Échec de l'inscription",
                    obtenirMessageErreurAuthentification(
                        e.message ?: "",
                        true
                    )
                )

            } finally {

                uiState = uiState.copy(
                    chargement = false,
                    motDePasse = ""
                )
            }
        }
    }

    fun deconnexion() {

        if (uiState.chargement) {
            return
        }

        uiState = uiState.copy(chargement = true)

        viewModelScope.launch {

            try {

                deconnecterUtilisateur()

                uiState = ProfilUiState(
                    chargementSession = false
                )

                afficherMessage(
                    "Déconnexion réussie",
                    "Vous êtes maintenant déconnecté."
                )

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                afficherMessage(
                    "Échec de la déconnexion",
                    "Impossible de se déconnecter. Veuillez réessayer."
                )

            } finally {

                uiState = uiState.copy(
                    chargement = false
                )
            }
        }
    }

    fun enregistrerModification() {

        if (uiState.chargement ||
            !uiState.utilisateurConnecte ||
            !uiState.modificationValide
        ) {
            return
        }

        val prenom = uiState.nouveauPrenom.trim()
        val nom = uiState.nouveauNom.trim()
        val identifiant = uiState.identifiantUtilisateur

        uiState = uiState.copy(chargement = true)

        viewModelScope.launch {

            try {

                modifierInformationsUtilisateur(
                    prenom,
                    nom
                )

                if (uiState.identifiantUtilisateur == identifiant) {

                    uiState = uiState.copy(
                        prenomUtilisateur = prenom,
                        nomUtilisateur = nom
                    )

                    fermerModification()

                    afficherMessage(
                        "Modification réussie",
                        "Vos informations ont été mises à jour."
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (uiState.identifiantUtilisateur == identifiant) {

                    fermerModification()

                    afficherMessage(
                        "Échec de la modification",
                        "Impossible de modifier vos informations."
                    )
                }

            } finally {

                uiState = uiState.copy(
                    chargement = false
                )
            }
        }
    }

    fun chargerPhotoProfil() {

        val identifiant = uiState.identifiantUtilisateur ?: return

        if (uiState.chargementPhoto || uiState.chargement) {
            return
        }

        uiState = uiState.copy(chargementPhoto = true)

        viewModelScope.launch {

            try {

                val photo = recupererPhotoProfil(identifiant)

                if (uiState.identifiantUtilisateur == identifiant) {

                    uiState = uiState.copy(
                        photoTelechargee = photo
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (uiState.identifiantUtilisateur == identifiant) {

                    uiState = uiState.copy(
                        photoTelechargee = null
                    )
                }

            } finally {

                if (uiState.identifiantUtilisateur == identifiant) {

                    uiState = uiState.copy(
                        chargementPhoto = false
                    )
                }
            }
        }
    }

    fun modifierPhoto(context: Context, uri: Uri) {

        val identifiant = uiState.identifiantUtilisateur ?: return

        if (uiState.chargement || uiState.chargementPhoto) {
            return
        }

        val contexteApplication = context.applicationContext

        uiState = uiState.copy(chargement = true)

        viewModelScope.launch {

            try {

                val image = compresserPhoto(
                    contexteApplication,
                    uri
                )

                if (uiState.identifiantUtilisateur != identifiant) {
                    return@launch
                }

                if (image.size > 5 * 1024 * 1024) {

                    afficherMessage(
                        "Photo trop volumineuse",
                        "La photo ne doit pas dépasser 5 Mo."
                    )

                    return@launch
                }

                enregistrerPhotoProfil(
                    identifiant,
                    image
                )

                val photo = convertirPhoto(image)

                if (uiState.identifiantUtilisateur == identifiant) {

                    uiState = uiState.copy(
                        photoTelechargee = photo
                    )

                    afficherMessage(
                        "Photo enregistrée",
                        "Votre photo de profil a été mise à jour."
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                if (uiState.identifiantUtilisateur == identifiant) {

                    afficherMessage(
                        "Échec de la modification",
                        "Impossible de modifier votre photo de profil."
                    )
                }

            } finally {

                uiState = uiState.copy(
                    chargement = false
                )
            }
        }
    }
}