package com.diettracker.app.profil

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import com.diettracker.app.supabase

@Composable
fun EcranProfil(
    objectif: Int,
    modifier: Modifier = Modifier
) {

    // 1. Variables

    var prenom by remember { mutableStateOf("") }
    var nom by remember { mutableStateOf("") }
    var adresseMail by remember { mutableStateOf("") }
    var motDePasse by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var chargement by remember { mutableStateOf(false) }
    var modeInscription by remember { mutableStateOf(false) }
    var afficherMessage by remember { mutableStateOf(false) }
    var titreMessage by remember { mutableStateOf("") }
    var afficherModification by remember { mutableStateOf(false) }
    var nouveauPrenom by remember { mutableStateOf("") }
    var nouveauNom by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // 2. Informations de l'utilisateur connecté

    val statutSession by supabase.auth.sessionStatus.collectAsState()

    val utilisateurConnecte = statutSession is SessionStatus.Authenticated

    val utilisateur = supabase.auth.currentUserOrNull()

    val identifiantUtilisateur = if (utilisateurConnecte) {
        utilisateur?.id
    } else {
        null
    }

    val prenomUtilisateur = utilisateur?.userMetadata
        ?.get("prenom")?.jsonPrimitive?.content ?: "Non renseigné"

    val nomUtilisateur = utilisateur?.userMetadata
        ?.get("nom")?.jsonPrimitive?.content ?: "Non renseigné"

    var photoTelechargee by remember(identifiantUtilisateur) {
        mutableStateOf<ImageBitmap?>(null)
    }

    var chargementPhoto by remember(identifiantUtilisateur) {
        mutableStateOf(identifiantUtilisateur != null)
    }

    // 3. Récupération de la photo depuis Supabase

    LaunchedEffect(identifiantUtilisateur) {

        photoTelechargee = null

        if (identifiantUtilisateur != null) {

            chargementPhoto = true

            try {
                photoTelechargee = recupererPhotoProfil(
                    identifiantUtilisateur
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                photoTelechargee = null

            } finally {
                chargementPhoto = false
            }

        } else {
            chargementPhoto = false
        }
    }

    // 4. Sélection et enregistrement de la photo

    val selectionPhoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->

        if (uri != null) {

            scope.launch {

                chargement = true

                try {

                    val utilisateurActuel = supabase.auth.currentUserOrNull()

                    if (utilisateurActuel != null) {

                        val image = compresserPhoto(context, uri)

                        if (image.size > 5 * 1024 * 1024) {

                            titreMessage = "Photo trop volumineuse"
                            message = "La photo ne doit pas dépasser 5 Mo."

                        } else {

                            enregistrerPhotoProfil(
                                utilisateurActuel.id,
                                image
                            )

                            photoTelechargee = convertirPhoto(image)

                            titreMessage = "Photo enregistrée"
                            message = "Votre photo de profil a été enregistrée."
                        }

                    } else {
                        throw Exception("Utilisateur non connecté")
                    }

                } catch (e: CancellationException) {
                    throw e

                } catch (e: Exception) {

                    titreMessage = "Échec de l'enregistrement"
                    message = "Impossible d'enregistrer la photo."

                } finally {

                    chargement = false
                    afficherMessage = true
                }
            }
        }
    }

    // 5. Interface

    Column(
        modifier = modifier.padding(16.dp)
    ) {

        if (utilisateurConnecte) {

            ProfilUtilisateur(
                prenom = prenomUtilisateur,
                nom = nomUtilisateur,
                adresseMail = utilisateur?.email ?: "",
                objectif = objectif,
                photo = photoTelechargee,
                chargement = chargement,
                chargementPhoto = chargementPhoto,

                modifierPhoto = {
                    selectionPhoto.launch("image/*")
                },

                modifierInformations = {
                    nouveauPrenom = prenomUtilisateur
                    nouveauNom = nomUtilisateur
                    afficherModification = true
                },

                deconnecter = {

                    scope.launch {

                        chargement = true

                        try {

                            deconnecterUtilisateur()

                            photoTelechargee = null

                            prenom = ""
                            nom = ""
                            adresseMail = ""
                            motDePasse = ""
                            modeInscription = false

                            titreMessage = "Déconnexion réussie"
                            message = "Vous êtes maintenant déconnecté."

                        } catch (e: Exception) {

                            titreMessage = "Échec de la déconnexion"
                            message = "Impossible de se déconnecter. Veuillez réessayer."

                        } finally {

                            chargement = false
                            afficherMessage = true
                        }
                    }
                }
            )

        } else {

            // 6. Connexion et inscription

            FormulaireConnexion(
                prenom = prenom,
                nom = nom,
                adresseMail = adresseMail,
                motDePasse = motDePasse,
                modeInscription = modeInscription,
                chargement = chargement,

                modifierPrenom = { prenom = it },
                modifierNom = { nom = it },
                modifierAdresseMail = { adresseMail = it },
                modifierMotDePasse = { motDePasse = it },

                valider = {

                    if (
                        adresseMail.isBlank() ||
                        motDePasse.isBlank() ||
                        (modeInscription && (prenom.isBlank() || nom.isBlank()))
                    ) {

                        titreMessage = "Champs incomplets"
                        message = "Veuillez remplir tous les champs."
                        afficherMessage = true

                    } else if (modeInscription && motDePasse.length < 6) {

                        titreMessage = "Mot de passe trop court"
                        message = "Le mot de passe doit contenir au moins 6 caractères."
                        afficherMessage = true

                    } else {

                        scope.launch {

                            chargement = true

                            try {

                                if (modeInscription) {

                                    inscrireUtilisateur(
                                        prenom,
                                        nom,
                                        adresseMail,
                                        motDePasse
                                    )

                                    if (supabase.auth.currentUserOrNull() != null) {

                                        titreMessage = "Inscription réussie"
                                        message = "Votre compte a été créé. Vous êtes connecté."

                                    } else {

                                        titreMessage = "Demande d'inscription"

                                        message = "Si cette adresse n'est pas déjà utilisée, " +
                                                "vous recevrez un e-mail de confirmation. " +
                                                "Si vous possédez déjà un compte, veuillez vous connecter."
                                    }

                                } else {

                                    connecterUtilisateur(
                                        adresseMail,
                                        motDePasse
                                    )

                                    titreMessage = "Connexion réussie"
                                    message = "Vous êtes maintenant connecté à DietTracker."
                                }

                                motDePasse = ""

                            } catch (e: Exception) {

                                val erreur = e.message ?: ""

                                Log.e(
                                    "DietTrackerAuth",
                                    erreur.substringBefore("URL:")
                                )

                                titreMessage = if (modeInscription) {
                                    "Échec de l'inscription"
                                } else {
                                    "Échec de la connexion"
                                }

                                message = obtenirMessageErreurAuthentification(
                                    erreur,
                                    modeInscription
                                )

                            } finally {

                                chargement = false
                                afficherMessage = true
                            }
                        }
                    }
                },

                changerMode = {

                    modeInscription = !modeInscription
                    message = ""
                    motDePasse = ""
                }
            )
        }

        // 7. Modification des informations personnelles

        if (afficherModification) {

            DialogueModificationProfil(
                prenom = nouveauPrenom,
                nom = nouveauNom,

                modifierPrenom = { nouveauPrenom = it },
                modifierNom = { nouveauNom = it },

                chargement = chargement,

                enregistrer = {

                    scope.launch {

                        chargement = true

                        try {

                            modifierInformationsUtilisateur(
                                nouveauPrenom,
                                nouveauNom
                            )

                            afficherModification = false

                            titreMessage = "Modification réussie"
                            message = "Vos informations ont été mises à jour."

                        } catch (e: Exception) {

                            afficherModification = false

                            titreMessage = "Échec de la modification"
                            message = "Impossible de modifier vos informations."

                        } finally {

                            chargement = false
                            afficherMessage = true
                        }
                    }
                },

                fermer = {
                    afficherModification = false
                }
            )
        }

        // 8. Message de chargement

        if (chargement) {
            Text("Chargement en cours...")
        }

        // 9. Boîte de dialogue

        if (afficherMessage) {

            DialogueMessage(
                titre = titreMessage,
                message = message,
                fermer = {
                    afficherMessage = false
                }
            )
        }
    }
}
