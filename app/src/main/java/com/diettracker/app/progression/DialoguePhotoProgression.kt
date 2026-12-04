package com.diettracker.app.progression

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun DialoguePhotoProgression(
    fichier: File,
    fermer: () -> Unit,
    supprimer: () -> Unit
) {

    var afficherConfirmation by remember {
        mutableStateOf(false)
    }

    var chargement by remember {
        mutableStateOf(true)
    }

    val photo by produceState<Bitmap?>(
        initialValue = null,
        key1 = fichier.absolutePath
    ) {

        value = withContext(Dispatchers.IO) {

            try {
                chargerPhotoProgression(fichier)
            } catch (e: Exception) {
                null
            }
        }

        chargement = false
    }

    // 1. Consultation de la photo

    if (!afficherConfirmation) {

        AlertDialog(
            onDismissRequest = fermer,

            containerColor = Color.White,

            shape = RoundedCornerShape(24.dp),

            title = {

                Text(
                    text = "Photo de progression",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202820)
                )
            },

            text = {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    val image = photo

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF5F7F5)),
                        contentAlignment = Alignment.Center
                    ) {

                        if (image != null) {

                            Image(
                                bitmap = image.asImageBitmap(),
                                contentDescription = "Photo de progression",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )

                        } else if (chargement) {

                            CircularProgressIndicator(
                                color = Color(0xFF206B47)
                            )

                        } else {

                            Text("Image non disponible")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = obtenirDatePhoto(fichier),
                        fontSize = 13.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = fermer,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF206B47)
                    )
                ) {

                    Text("Fermer")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        afficherConfirmation = true
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFB84040),
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "Supprimer",
                        color = Color(0xFFB84040)
                    )
                }
            }
        )

    } else {

        // 2. Confirmation de suppression

        AlertDialog(
            onDismissRequest = {
                afficherConfirmation = false
            },

            containerColor = Color.White,

            shape = RoundedCornerShape(24.dp),

            icon = {

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(
                            Color(0xFFFBE8E8),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        tint = Color(0xFFB84040),
                        modifier = Modifier.size(30.dp)
                    )
                }
            },

            title = {

                Text(
                    text = "Supprimer cette photo ?",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF202820),
                    textAlign = TextAlign.Center
                )
            },

            text = {

                Text(
                    text = "Cette photo sera définitivement supprimée.",
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        afficherConfirmation = false
                        supprimer()
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB84040)
                    )
                ) {

                    Text("Supprimer")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        afficherConfirmation = false
                    }
                ) {

                    Text(
                        text = "Annuler",
                        color = Color(0xFF6B7280)
                    )
                }
            }
        )
    }
}