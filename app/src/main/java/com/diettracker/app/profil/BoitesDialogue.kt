package com.diettracker.app.profil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DialogueMessage(titre: String, message: String, fermer: () -> Unit) {
    AlertDialog(
        onDismissRequest = fermer,
        title = { Text(titre) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = fermer) {
                Text("OK")
            }
        }
    )
}

@Composable
fun ChampsIdentite(
    prenom: String,
    nom: String,
    modifierPrenom: (String) -> Unit,
    modifierNom: (String) -> Unit,
    chargement: Boolean
) {
    OutlinedTextField(
        value = prenom,
        onValueChange = modifierPrenom,
        label = { Text("Prénom") },
        singleLine = true,
        enabled = !chargement,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = nom,
        onValueChange = modifierNom,
        label = { Text("Nom") },
        singleLine = true,
        enabled = !chargement,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun DialogueModificationProfil(
    etat: ProfilUiState,
    modifierPrenom: (String) -> Unit,
    modifierNom: (String) -> Unit,
    enregistrer: () -> Unit,
    fermer: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!etat.chargement) fermer() },
        title = { Text("Modifier mes informations") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChampsIdentite(
                    etat.nouveauPrenom,
                    etat.nouveauNom,
                    modifierPrenom,
                    modifierNom,
                    etat.chargement
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = enregistrer,
                enabled = etat.modificationValide && !etat.chargement
            ) {
                Text(if (etat.chargement) "Enregistrement…" else "Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = fermer, enabled = !etat.chargement) {
                Text("Annuler")
            }
        }
    )
}
