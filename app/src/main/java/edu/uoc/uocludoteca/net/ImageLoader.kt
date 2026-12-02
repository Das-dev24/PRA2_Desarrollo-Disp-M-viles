package edu.uoc.uocludoteca.net

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object ImageLoader {

    const val SERVER_BASE_URL = "http://10.0.2.2:8000/"

    private const val TIMEOUT_MS = 10_000

    private val cache = mutableMapOf<String, Bitmap>()

    fun coverUrl(gameId: String): String = SERVER_BASE_URL + "game_cover_" + gameId + ".png"

    suspend fun load(url: String): Bitmap? = withContext(Dispatchers.IO) {
        cache[url] ?: download(url)?.also { bitmap -> cache[url] = bitmap }
    }

    private fun download(url: String): Bitmap? {
        //BEGIN-CODE-UOC-4.3
        // Exercise 4: download the image with HttpURLConnection and return the Bitmap.
        // Remember to close the connection and to return null if anything goes wrong.
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.doInput = true
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { input -> BitmapFactory.decodeStream(input) }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
        //END-CODE-UOC-4.3
    }
}
