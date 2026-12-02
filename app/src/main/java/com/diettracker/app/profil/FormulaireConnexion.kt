
package com.diettracker.app.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FormulaireConnexion(
    prenom: String,
    nom: String,
    adresseMail: String,
    motDePasse: String,
    modeInscription: Boolean,
    chargement: Boolean,
    modifierPrenom: (String) -> Unit,
    modifierNom: (String) -> Unit,
    modifierAdresseMail: (String) -> Unit,
    modifierMotDePasse: (String) -> Unit,
    valider: () -> Unit,
    changerMode: () -> Unit
) {

    // 1. Couleurs

    val vertPrincipal = Color(0xFF206B47)
    val vertSecondaire = Color(0xFFE0EEE4)
    val fond = Color(0xFFF5F7F5)
    val gris = Color(0xFF6B7280)
    val textePrincipal = Color(0xFF202820)

    var motDePasseVisible by remember {
        mutableStateOf(false)
    }

    val couleursChamps = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = vertPrincipal,
        unfocusedBorderColor = Color(0xFFD5DDD7),
        focusedLabelColor = vertPrincipal,
        unfocusedLabelColor = gris,
        focusedTextColor = textePrincipal,
        unfocusedTextColor = textePrincipal,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        cursorColor = vertPrincipal
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(fond, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 2. Logo et nom de l'application

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(80.dp)
                .background(vertSecondaire, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🌿",
                fontSize = 38.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "DietTracker",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = vertPrincipal
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Titre du formulaire

        Text(
            text = if (modeInscription) {
                "Créer un compte"
            } else {
                "Bienvenue !"
            },
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textePrincipal
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (modeInscription) {
                "Commencez à suivre votre alimentation."
            } else {
                "Connectez-vous pour accéder à votre profil."
            },
            fontSize = 14.sp,
            color = gris,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Informations personnelles

        if (modeInscription) {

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

            Spacer(modifier = Modifier.height(12.dp))
        }

        // 5. Adresse e-mail

        OutlinedTextField(
            value = adresseMail,
            onValueChange = modifierAdresseMail,
            label = { Text("Adresse e-mail") },
            enabled = !chargement,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = couleursChamps,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 6. Mot de passe

        OutlinedTextField(
            value = motDePasse,
            onValueChange = modifierMotDePasse,
            label = { Text("Mot de passe") },
            enabled = !chargement,
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = couleursChamps,

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            ),

            visualTransformation = if (motDePasseVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },

            trailingIcon = {
                TextButton(
                    onClick = {
                        motDePasseVisible = !motDePasseVisible
                    }
                ) {
                    Text(
                        text = if (motDePasseVisible) {
                            "Masquer"
                        } else {
                            "Voir"
                        },
                        color = vertPrincipal,
                        fontSize = 12.sp
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 7. Bouton de validation

        Button(
            enabled = !chargement,
            onClick = valider,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = vertPrincipal,
                contentColor = Color.White
            )
        ) {

            if (chargement) {

                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = vertPrincipal,
                    strokeWidth = 2.dp
                )

            } else {

                Text(
                    text = if (modeInscription) {
                        "S'inscrire"
                    } else {
                        "Se connecter"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider(
            color = Color(0xFFD5DDD7)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 8. Changement de mode

        Text(
            text = if (modeInscription) {
                "Vous possédez déjà un compte ?"
            } else {
                "Vous n'avez pas encore de compte ?"
            },
            fontSize = 14.sp,
            color = gris
        )

        TextButton(
            enabled = !chargement,
            onClick = {
                motDePasseVisible = false
                changerMode()
            }
        ) {
            Text(
                text = if (modeInscription) {
                    "Se connecter"
                } else {
                    "Créer un compte"
                },
                color = vertPrincipal,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 9. Pied de page

        Text(
            text = "DietTracker · Version 1.0",
            fontSize = 12.sp,
            color = gris
        )
    }
}