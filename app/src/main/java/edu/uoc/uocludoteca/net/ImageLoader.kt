package edu.uoc.uocludoteca.net

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

object ImageLoader {

    const val SERVER_BASE_URL = "http://10.0.2.2:8000/"

    private const val TAG = "ImageLoader"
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
        // download() is a plain blocking function (not suspend): it runs inside the
        // withContext(Dispatchers.IO) block of load(), so no CancellationException can be
        // thrown here. Only the expected I/O and URL errors are caught, and they are logged.
        var connection: HttpURLConnection? = null
        return try {
            connection = URI(url).toURL().openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS

            // responseCode opens the connection itself: no explicit connect() needed.
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { input -> BitmapFactory.decodeStream(input) }
            } else {
                Log.w(TAG, "HTTP ${connection.responseCode} downloading $url")
                null
            }
        } catch (e: IOException) {
            Log.w(TAG, "Error downloading $url", e)
            null
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Invalid URL $url", e)
            null
        } finally {
            connection?.disconnect()
        }
        //END-CODE-UOC-4.3
    }
}
