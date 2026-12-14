package com.diettracker.app.produits

import java.net.HttpURLConnection
import java.net.URL

fun rechercherProduit(codeBarres: String): String {

    val url = URL(
        "https://world.openfoodfacts.org/api/v2/product/$codeBarres.json"
    )

    val connexion = url.openConnection() as HttpURLConnection

    connexion.requestMethod = "GET"
    connexion.connectTimeout = 10000
    connexion.readTimeout = 10000

    connexion.setRequestProperty(
        "User-Agent",
        "DietTracker/1.0 (application Android étudiante)"
    )

    try {

        return connexion.inputStream.bufferedReader().use {
            it.readText()
        }

    } finally {

        connexion.disconnect()
    }
}