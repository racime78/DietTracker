package com.diettracker.app.progression

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun GalerieProgression(listePhotos: List<File>, selectionnerPhoto: (File) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(listePhotos, key = { it.absolutePath }) { fichier ->
            Card(onClick = { selectionnerPhoto(fichier) }) {
                PhotoProgression(
                    fichier = fichier,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    echelle = ContentScale.Crop
                )
                Text(
                    text = obtenirDatePhoto(fichier),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

@Composable
fun PhotoProgression(fichier: File, modifier: Modifier, echelle: ContentScale) {
    var photo by remember(fichier) { mutableStateOf<Bitmap?>(null) }
    var chargement by remember(fichier) { mutableStateOf(true) }

    LaunchedEffect(fichier) {
        photo = withContext(Dispatchers.IO) {
            try {
                chargerPhotoProgression(fichier)
            } catch (e: Exception) {
                null
            }
        }
        chargement = false
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        val image = photo
        when {
            chargement -> CircularProgressIndicator()
            image == null -> Text("Image non disponible")
            else -> Image(
                bitmap = image.asImageBitmap(),
                contentDescription = "Photo de progression",
                contentScale = echelle,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
