package com.diettracker.app.progression

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.io.File

@Composable
fun DialoguePhotoProgression(
    fichier: File,
    fermer: () -> Unit,
    supprimer: () -> Unit
) {
    var confirmation by remember(fichier) { mutableStateOf(false) }

    if (confirmation) {
        AlertDialog(
            onDismissRequest = { confirmation = false },
            title = { Text("Supprimer cette photo ?") },
            text = { Text("Cette suppression est définitive.") },
            confirmButton = {
                TextButton(onClick = supprimer) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmation = false }) {
                    Text("Annuler")
                }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = fermer,
            title = { Text(obtenirDatePhoto(fichier)) },
            text = {
                PhotoProgression(
                    fichier = fichier,
                    modifier = Modifier.fillMaxWidth().height(360.dp),
                    echelle = ContentScale.Fit
                )
            },
            confirmButton = {
                TextButton(onClick = fermer) {
                    Text("Fermer")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmation = true }) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            }
        )
    }
}
