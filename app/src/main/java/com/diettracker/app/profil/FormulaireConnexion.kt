package com.diettracker.app.profil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun FormulaireConnexion(
    etat: ProfilUiState,
    modifierPrenom: (String) -> Unit,
    modifierNom: (String) -> Unit,
    modifierAdresseMail: (String) -> Unit,
    modifierMotDePasse: (String) -> Unit,
    valider: () -> Unit,
    changerMode: () -> Unit
) {
    var motDePasseVisible by remember(etat.modeInscription) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("DietTracker", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = if (etat.modeInscription) "Créer un compte" else "Connexion",
            style = MaterialTheme.typography.titleLarge
        )

        if (etat.modeInscription) {
            ChampsIdentite(etat.prenom, etat.nom, modifierPrenom, modifierNom, etat.chargement)
        }

        OutlinedTextField(
            value = etat.adresseMail,
            onValueChange = modifierAdresseMail,
            label = { Text("Adresse e-mail") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            enabled = !etat.chargement,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = etat.motDePasse,
            onValueChange = modifierMotDePasse,
            label = { Text("Mot de passe") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = if (motDePasseVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(onClick = { motDePasseVisible = !motDePasseVisible }) {
                    Text(if (motDePasseVisible) "Masquer" else "Voir")
                }
            },
            enabled = !etat.chargement,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = valider,
            enabled = !etat.chargement,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF206B47),
                contentColor = Color.White
            )
        ) {
            when {
                etat.chargement -> Text("Chargement…")
                etat.modeInscription -> Text("S’inscrire")
                else -> Text("Se connecter")
            }
        }
        TextButton(onClick = changerMode, enabled = !etat.chargement) {
            Text(if (etat.modeInscription) "Se connecter" else "Créer un compte")
        }
    }
}
