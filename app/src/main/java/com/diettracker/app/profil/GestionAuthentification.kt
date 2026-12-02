package com.diettracker.app.profil

import com.diettracker.app.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// 1. Connexion

suspend fun connecterUtilisateur(
    adresseMail: String,
    motDePasse: String
) {
    supabase.auth.signInWith(Email) {
        email = adresseMail.trim()
        password = motDePasse
    }
}

// 2. Inscription

suspend fun inscrireUtilisateur(
    prenom: String,
    nom: String,
    adresseMail: String,
    motDePasse: String
) {
    supabase.auth.signUpWith(
        Email,
        redirectUrl = "diettracker://confirmation"
    ) {
        email = adresseMail.trim()
        password = motDePasse

        data = buildJsonObject {
            put("prenom", prenom.trim())
            put("nom", nom.trim())
        }
    }
}

// 3. Déconnexion

suspend fun deconnecterUtilisateur() {

    supabase.auth.signOut()
}

// 4. Modification des informations

suspend fun modifierInformationsUtilisateur(
    prenom: String,
    nom: String
) {
    supabase.auth.updateUser {

        data = buildJsonObject {
            put("prenom", prenom.trim())
            put("nom", nom.trim())
        }
    }
}

fun obtenirMessageErreurAuthentification(
    erreur: String,
    modeInscription: Boolean
): String {

    if (modeInscription) {

        if (erreur.contains("over_email_send_rate_limit", ignoreCase = true)) {

            return "Trop de demandes d'inscription. Veuillez réessayer plus tard."

        } else if (
            erreur.contains("already registered", ignoreCase = true) ||
            erreur.contains("user_already_exists", ignoreCase = true)
        ) {

            return "Un compte existe déjà avec cette adresse e-mail."
        }

    } else {

        if (erreur.contains("Invalid login credentials", ignoreCase = true)) {

            return "Adresse e-mail ou mot de passe incorrect."
        }
    }

    return "Une erreur est survenue. Vérifiez vos informations et réessayez."
}