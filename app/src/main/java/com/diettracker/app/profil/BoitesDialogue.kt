
package com.diettracker.app.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Boîte de dialogue pour les messages

@Composable
fun DialogueMessage(
    titre: String,
    message: String,
    fermer: () -> Unit
) {

    val vertPrincipal = Color(0xFF206B47)
    val rouge = Color(0xFFB84040)
    val gris = Color(0xFF6B7280)

    val erreur = titre.contains("Échec", ignoreCase = true) ||
            titre.contains("incomplets", ignoreCase = true) ||
            titre.contains("trop", ignoreCase = true)

    val succes = titre.contains("réussie", ignoreCase = true) ||
            titre.contains("enregistrée", ignoreCase = true)

    val couleur = if (erreur) {
        rouge
    } else {
        vertPrincipal
    }

    AlertDialog(
        onDismissRequest = fermer,
        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),

        icon = {

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        couleur.copy(alpha = 0.12f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = if (erreur) {
                        "!"
                    } else if (succes) {
                        "✓"
                    } else {
                        "i"
                    },
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = couleur
                )
            }
        },

        title = {

            Text(
                text = titre,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = couleur,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },

        text = {

            Text(
                text = message,
                fontSize = 15.sp,
                color = gris,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },

        confirmButton = {

            Button(
                onClick = fermer,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = couleur,
                    contentColor = Color.White
                )
            ) {
                Text("OK")
            }
        }
    )
}

// 2. Boîte de dialogue pour modifier les informations

@Composable
fun DialogueModificationProfil(
    prenom: String,
    nom: String,
    modifierPrenom: (String) -> Unit,
    modifierNom: (String) -> Unit,
    chargement: Boolean,
    enregistrer: () -> Unit,
    fermer: () -> Unit
) {

    val vertPrincipal = Color(0xFF206B47)
    val gris = Color(0xFF6B7280)
    val textePrincipal = Color(0xFF202820)

    val couleursChamps = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = vertPrincipal,
        unfocusedBorderColor = Color(0xFFD5DDD7),
        focusedLabelColor = vertPrincipal,
        unfocusedLabelColor = gris,
        focusedTextColor = textePrincipal,
        unfocusedTextColor = textePrincipal,
        cursorColor = vertPrincipal
    )

    AlertDialog(
        onDismissRequest = {
            if (!chargement) {
                fermer()
            }
        },

        containerColor = Color.White,
        shape = RoundedCornerShape(24.dp),

        title = {

            Text(
                text = "Modifier mes informations",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = vertPrincipal
            )
        },

        text = {

            Column {

                Text(
                    text = "Mettez à jour vos informations personnelles.",
                    fontSize = 14.sp,
                    color = gris
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = prenom,
                    onValueChange = modifierPrenom,
                    label = { Text("Prénom") },
                    enabled = !chargement,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = couleursChamps
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nom,
                    onValueChange = modifierNom,
                    label = { Text("Nom") },
                    enabled = !chargement,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = couleursChamps
                )
            }
        },

        confirmButton = {

            Button(
                enabled = prenom.isNotBlank() &&
                        nom.isNotBlank() &&
                        !chargement,

                onClick = enregistrer,

                shape = RoundedCornerShape(12.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = vertPrincipal,
                    contentColor = Color.White
                )
            ) {

                if (chargement) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = vertPrincipal,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text("Enregistrer")
                }
            }
        },

        dismissButton = {

            TextButton(
                enabled = !chargement,
                onClick = fermer
            ) {

                Text(
                    text = "Annuler",
                    color = gris
                )
            }
        }
    )
}