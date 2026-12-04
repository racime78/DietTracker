package com.diettracker.app.progression

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun creerFichierPhoto(context: Context): File {

    val dossier = File(context.filesDir, "progression")

    if (!dossier.exists()) {
        dossier.mkdirs()
    }

    return File.createTempFile(
        "photo_",
        ".jpg",
        dossier
    )
}

fun obtenirUriPhoto(context: Context, fichier: File): Uri {

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        fichier
    )
}


fun chargerPhotoProgression(fichier: File): Bitmap? {

    // 1. Charger la photo

    val options = BitmapFactory.Options()
    options.inSampleSize = 4

    val bitmap = BitmapFactory.decodeFile(
        fichier.absolutePath,
        options
    ) ?: return null

    // 2. Récupérer l'orientation de la photo

    val exif = ExifInterface(fichier.absolutePath)

    val orientation = exif.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL
    )

    // 3. Déterminer la rotation nécessaire

    val rotation = when (orientation) {

        ExifInterface.ORIENTATION_ROTATE_90 -> 90f

        ExifInterface.ORIENTATION_ROTATE_180 -> 180f

        ExifInterface.ORIENTATION_ROTATE_270 -> 270f

        else -> 0f
    }

    // 4. Corriger l'orientation

    if (rotation == 0f) {
        return bitmap
    }

    val matrice = Matrix()
    matrice.postRotate(rotation)

    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrice,
        true
    )
}

fun recupererPhotosProgression(context: Context): List<File> {

    val dossier = File(context.filesDir, "progression")

    if (!dossier.exists()) {
        return emptyList()
    }

    return dossier.listFiles()
        ?.filter {
            it.isFile &&
                    it.extension == "jpg" &&
                    it.length() > 0
        }
        ?.sortedByDescending {
            it.lastModified()
        }
        ?: emptyList()
}

fun obtenirDatePhoto(fichier: File): String {

    val date = Date(fichier.lastModified())

    val format = SimpleDateFormat(
        "dd/MM/yyyy 'à' HH:mm",
        Locale.FRANCE
    )

    return format.format(date)
}

fun supprimerPhotoProgression(fichier: File): Boolean {

    return fichier.delete()
}
