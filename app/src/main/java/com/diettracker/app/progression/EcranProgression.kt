package com.diettracker.app.progression

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diettracker.app.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import java.io.File

@Composable
fun EcranProgression(
    allerAuProfil: () -> Unit,
    modifier: Modifier = Modifier
) {

    val statutSession by supabase.auth.sessionStatus.collectAsState()

    val utilisateurConnecte =
        statutSession is SessionStatus.Authenticated

    val utilisateur = supabase.auth.currentUserOrNull()

    if (statutSession is SessionStatus.Initializing) {

        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7F5)),
            contentAlignment = Alignment.Center
        ) {

            CircularProgressIndicator(
                color = Color(0xFF206B47)
            )
        }

    } else if (utilisateurConnecte && utilisateur != null) {

        key(utilisateur.id) {

            ContenuProgression(
                modifier = modifier
            )
        }

    } else {

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFF5F7F5))
                .padding(16.dp)
        ) {

            Text(
                text = "Ma progression",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202820)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(
                                Color(0xFFE0EEE4),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF206B47),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Connexion nécessaire",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF202820)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Connectez-vous pour enregistrer et consulter vos photos de progression.",
                        color = Color(0xFF6B7280),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = allerAuProfil,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF206B47)
                        )
                    ) {

                        Text("Se connecter")
                    }
                }
            }
        }
    }
}

@Composable
fun ContenuProgression(
    modifier: Modifier = Modifier
) {

    // 1. Variables

    val context = LocalContext.current

    var listePhotos by remember {
        mutableStateOf(
            recupererPhotosProgression(context)
        )
    }

    var cheminPhoto by rememberSaveable {
        mutableStateOf("")
    }

    var message by remember {
        mutableStateOf("")
    }

    var photoSelectionnee by remember {
        mutableStateOf<File?>(null)
    }

    // 2. Récupération de la photo

    val ouvrirCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { resultat ->

        if (cheminPhoto.isNotEmpty()) {

            val fichier = File(cheminPhoto)

            if (resultat && fichier.length() > 0) {

                listePhotos = recupererPhotosProgression(context)

                message = "Photo enregistrée"

            } else {

                fichier.delete()

                listePhotos = recupererPhotosProgression(context)

                message = "Prise de photo annulée ou échouée"
            }

            cheminPhoto = ""
        }
    }

    // 3. Interface graphique

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7F5))
            .padding(16.dp)
    ) {

        Text(
            text = "Ma progression",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF202820)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Suivez votre évolution physique au fil du temps.",
            fontSize = 14.sp,
            color = Color(0xFF6B7280)
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Carte principale

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF206B47)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(
                                Color.White.copy(alpha = 0.15f),
                                RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {

                        Text(
                            text = "${listePhotos.size} photo" +
                                    if (listePhotos.size > 1) "s" else "",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "Votre évolution en images",
                            fontSize = 13.sp,
                            color = Color(0xFFE0EEE4)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {

                        try {

                            val fichier = creerFichierPhoto(context)

                            cheminPhoto = fichier.absolutePath

                            val uri = obtenirUriPhoto(
                                context,
                                fichier
                            )

                            ouvrirCamera.launch(uri)

                        } catch (e: Exception) {

                            if (cheminPhoto.isNotEmpty()) {
                                File(cheminPhoto).delete()
                            }

                            cheminPhoto = ""

                            message = "Impossible d'ouvrir la caméra"
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF206B47)
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Prendre une photo",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (message.isNotEmpty()) {

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = message,
                fontSize = 13.sp,
                color = if (
                    message == "Photo enregistrée" ||
                    message == "Photo supprimée"
                ) {
                    Color(0xFF206B47)
                } else {
                    Color(0xFFB84040)
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 5. Historique

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Mon historique",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF202820)
            )

            Text(
                text = "Plus récentes",
                fontSize = 12.sp,
                color = Color(0xFF6B7280)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (listePhotos.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = Color(0xFF206B47),
                        modifier = Modifier.size(42.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Aucune photo pour le moment",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF202820)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Prenez votre première photo pour commencer à suivre votre évolution.",
                        color = Color(0xFF6B7280),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {

            GalerieProgression(
                listePhotos = listePhotos,

                selectionnerPhoto = { fichier ->
                    photoSelectionnee = fichier
                },

                modifier = Modifier.weight(1f)
            )
        }
    }

    // 6. Consultation et suppression

    val fichierSelectionne = photoSelectionnee

    if (fichierSelectionne != null) {

        DialoguePhotoProgression(

            fichier = fichierSelectionne,

            fermer = {
                photoSelectionnee = null
            },

            supprimer = {

                if (supprimerPhotoProgression(fichierSelectionne)) {

                    listePhotos = recupererPhotosProgression(context)

                    photoSelectionnee = null

                    message = "Photo supprimée"

                } else {

                    photoSelectionnee = null

                    message = "Impossible de supprimer la photo"
                }
            }
        )
    }
}