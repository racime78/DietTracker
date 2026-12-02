
package com.diettracker.app.profil

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfilUtilisateur(
    prenom: String,
    nom: String,
    adresseMail: String,
    objectif: Int,
    photo: ImageBitmap?,
    chargement: Boolean,
    chargementPhoto: Boolean,
    modifierPhoto: () -> Unit,
    modifierInformations: () -> Unit,
    deconnecter: () -> Unit
) {

    // 1. Couleurs

    val vertPrincipal = Color(0xFF206B47)
    val vertSecondaire = Color(0xFFE0EEE4)
    val fond = Color(0xFFF5F7F5)
    val gris = Color(0xFF6B7280)
    val textePrincipal = Color(0xFF202820)
    val rouge = Color(0xFFB84040)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(fond, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        // 2. Titre

        Text(
            text = "Mon profil",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = vertPrincipal
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Photo et identité

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(vertSecondaire),
                contentAlignment = Alignment.Center
            ) {

                if (photo != null) {

                    Image(
                        bitmap = photo,
                        contentDescription = "Photo de profil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                } else if (chargementPhoto) {

                    CircularProgressIndicator(
                        color = vertPrincipal,
                        modifier = Modifier.size(30.dp)
                    )

                } else {

                    Text(
                        text = "👤",
                        fontSize = 44.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "$prenom $nom",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = textePrincipal
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = adresseMail,
                fontSize = 14.sp,
                color = gris
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                enabled = !chargement && !chargementPhoto,
                onClick = modifierPhoto,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, vertPrincipal),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = vertPrincipal
                )
            ) {
                Text("Modifier la photo")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Informations personnelles

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "Informations personnelles",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = textePrincipal
                )

                Spacer(modifier = Modifier.height(12.dp))

                HorizontalDivider(
                    color = Color(0xFFE0E5E1)
                )

                Spacer(modifier = Modifier.height(16.dp))

                InformationProfil(
                    titre = "Prénom",
                    valeur = prenom
                )

                Spacer(modifier = Modifier.height(12.dp))

                InformationProfil(
                    titre = "Nom",
                    valeur = nom
                )

                Spacer(modifier = Modifier.height(12.dp))

                InformationProfil(
                    titre = "Adresse e-mail",
                    valeur = adresseMail
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    color = Color(0xFFE0E5E1)
                )

                TextButton(
                    enabled = !chargement,
                    onClick = modifierInformations,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Modifier mes informations",
                        color = vertPrincipal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Objectif calorique

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = vertSecondaire
            )
        ) {

            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "🎯",
                    fontSize = 32.sp
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {

                    Text(
                        text = "Mon objectif quotidien",
                        fontSize = 14.sp,
                        color = vertPrincipal
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "$objectif kcal",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = vertPrincipal
                    )

                    Text(
                        text = "par jour",
                        fontSize = 13.sp,
                        color = gris
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 6. Déconnexion

        OutlinedButton(
            enabled = !chargement,
            onClick = deconnecter,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, rouge),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = rouge
            )
        ) {

            Text(
                text = "Se déconnecter",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 7. Pied de page

        Text(
            text = "DietTracker · Version 1.0",
            fontSize = 12.sp,
            color = gris,
            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        )

        Spacer(modifier = Modifier.height(8.dp))
    }
}

// 8. Composant réutilisable pour les informations

@Composable
fun InformationProfil(
    titre: String,
    valeur: String
) {

    Column {

        Text(
            text = titre,
            fontSize = 12.sp,
            color = Color(0xFF6B7280)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = valeur,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF202820)
        )
    }
}