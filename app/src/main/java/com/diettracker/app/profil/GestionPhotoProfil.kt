package com.diettracker.app.profil

import android.content.Context
import android.net.Uri
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.diettracker.app.supabase
import io.github.jan.supabase.storage.storage
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// 1. Compression de la photo

suspend fun compresserPhoto(
    context: Context,
    uri: Uri
): ByteArray {

    return withContext(Dispatchers.IO) {

        val bitmap = context.contentResolver
            .openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: throw Exception("Image illisible")

        val flux = ByteArrayOutputStream()

        val compressionReussie = bitmap.compress(
            Bitmap.CompressFormat.JPEG,
            80,
            flux
        )

        if (!compressionReussie) {
            throw Exception("Compression impossible")
        }

        flux.toByteArray()
    }
}

// 2. Enregistrement de la photo dans Supabase

suspend fun enregistrerPhotoProfil(
    identifiantUtilisateur: String,
    image: ByteArray
) {

    val chemin = "$identifiantUtilisateur/profil.jpg"

    supabase.storage
        .from("photos-profil")
        .upload(chemin, image) {
            upsert = true
        }
}

// 3. Conversion de la photo pour son affichage

suspend fun convertirPhoto(
    image: ByteArray
): ImageBitmap? {

    return withContext(Dispatchers.IO) {

        BitmapFactory.decodeByteArray(
            image,
            0,
            image.size
        )?.asImageBitmap()
    }
}

// 4. Récupération de la photo depuis Supabase

suspend fun recupererPhotoProfil(
    identifiantUtilisateur: String
): ImageBitmap? {

    val chemin = "$identifiantUtilisateur/profil.jpg"

    val image = supabase.storage
        .from("photos-profil")
        .downloadAuthenticated(chemin)

    return convertirPhoto(image)
}