package com.cropguard.ai.data.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fetches current conditions for Accra (Ghana) from Open-Meteo (no API key).
 */
@Singleton
class OpenMeteoAccraClient @Inject constructor() {

    suspend fun fetchCurrentSummary(): String? = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?" +
                    "latitude=5.6037&longitude=-0.1870&current_weather=true&timezone=Africa%2FAccra"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
            }
            conn.inputStream.bufferedReader().use { it.readText() }.let { body ->
                val root = JSONObject(body)
                val cw = root.getJSONObject("current_weather")
                val temp = cw.getDouble("temperature")
                val code = cw.getInt("weathercode")
                val label = weatherCodeLabel(code)
                "${temp.toInt()}°C · $label (Accra)"
            }
        }.getOrNull()
    }

    private fun weatherCodeLabel(code: Int): String = when (code) {
        0 -> "Clear"
        in 1..3 -> "Partly cloudy"
        in 45..48 -> "Foggy"
        in 51..57 -> "Drizzle"
        in 61..67 -> "Rain"
        in 71..77 -> "Snow"
        in 80..82 -> "Rain showers"
        in 95..99 -> "Thunderstorm"
        else -> "Variable"
    }
}
