package com.diettracker.app.progression

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun GalerieProgression(
    listePhotos: List<File>,
    selectionnerPhoto: (File) -> Unit,
    modifier: Modifier = Modifier
) {

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {

        items(
            items = listePhotos,
            key = { it.absolutePath }
        ) { fichier ->

            CartePhotoProgression(
                fichier = fichier,
                selectionnerPhoto = {
                    selectionnerPhoto(fichier)
                }
            )
        }
    }
}

@Composable
fun CartePhotoProgression(
    fichier: File,
    selectionnerPhoto: () -> Unit
) {

    var chargement by remember(fichier.absolutePath) {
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                selectionnerPhoto()
            },

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column {

            val image = photo

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(Color(0xFFE0EEE4)),
                contentAlignment = Alignment.Center
            ) {

                if (image != null) {

                    Image(
                        bitmap = image.asImageBitmap(),
                        contentDescription = "Photo de progression",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                } else if (chargement) {

                    CircularProgressIndicator(
                        color = Color(0xFF206B47),
                        modifier = Modifier.size(26.dp)
                    )

                } else {

                    Text(
                        text = "Image non disponible",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }

            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color(0xFF206B47),
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = obtenirDatePhoto(fichier),
                    fontSize = 11.sp,
                    color = Color(0xFF202820)
                )
            }
        }
    }
}