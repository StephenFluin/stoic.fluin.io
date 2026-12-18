package io.fluin.stoic.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.time.Duration
import java.time.LocalDate

/**
 * Loads meditations from the stoic.fluin.io API and keeps a copy of each day on disk,
 * so the app and the daily notification still work offline.
 */
class MeditationRepository private constructor(context: Context) {

    private val cacheDir = File(context.filesDir, "meditations").apply { mkdirs() }

    /** Returns the meditation for [date], or null when it is neither cached nor reachable. */
    suspend fun get(date: LocalDate): Meditation? = withContext(Dispatchers.IO) {
        val file = cacheFile(date)
        val cached = file.takeIf { it.exists() }?.let { runCatching { parse(date, it.readText()) }.getOrNull() }
        if (cached != null && file.age() < CACHE_TTL) return@withContext cached

        val fresh = runCatching { download(date) }
            .onFailure { Log.w(TAG, "Could not download meditation for $date", it) }
            .getOrNull()
        if (fresh != null) {
            file.writeText(fresh)
            parse(date, fresh)
        } else {
            cached
        }
    }

    /** Fills the cache for the next [days] days so notifications have content offline. */
    suspend fun prefetch(from: LocalDate, days: Int = 7) {
        for (offset in 0 until days) get(from.plusDays(offset.toLong()))
    }

    private fun cacheFile(date: LocalDate) = File(cacheDir, "$date.json")

    private fun File.age(): Duration = Duration.ofMillis(System.currentTimeMillis() - lastModified())

    private fun download(date: LocalDate): String {
        val connection = URL("$API_BASE/api/meditation?date=$date").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 8_000
            connection.readTimeout = 8_000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("HTTP ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(date, body) // Validate before it reaches the cache.
            return body
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(date: LocalDate, json: String): Meditation {
        val obj = JSONObject(json)
        return Meditation(
            date = date,
            title = obj.getString("meditation"),
            description = obj.getString("description"),
            theme = obj.optString("theme").ifBlank { null },
        )
    }

    companion object {
        private const val TAG = "MeditationRepository"
        const val API_BASE = "https://stoic.fluin.io"
        private val CACHE_TTL: Duration = Duration.ofDays(7)

        @Volatile private var instance: MeditationRepository? = null

        fun get(context: Context): MeditationRepository =
            instance ?: synchronized(this) {
                instance ?: MeditationRepository(context.applicationContext).also { instance = it }
            }
    }
}
