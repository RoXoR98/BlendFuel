package com.blendfuel.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches latest Indian petrol prices on app boot with graceful city reference fallback.
 *
 * Baseline reference prices (Bangalore):
 *   IndianOil XP100 (E0): ₹167.35 / L
 *   Regular Petrol (E20): ₹111.68 / L
 */
object PriceService {

    data class CityPrices(val e20Base: Double, val e0Base: Double)

    val cityPresets: Map<String, CityPrices> = mapOf(
        "Bangalore" to CityPrices(e20Base = 111.68, e0Base = 167.35),
        "Mumbai" to CityPrices(e20Base = 104.21, e0Base = 160.00),
        "Delhi" to CityPrices(e20Base = 94.77, e0Base = 160.00),
        "Chennai" to CityPrices(e20Base = 100.80, e0Base = 162.50),
        "Hyderabad" to CityPrices(e20Base = 107.46, e0Base = 164.80),
        "Pune" to CityPrices(e20Base = 104.88, e0Base = 160.00),
        "Kolkata" to CityPrices(e20Base = 105.01, e0Base = 161.20)
    )

    // Provider-specific micro-spreads relative to IOCL baseline in India
    private val providerOffsets: Map<FuelProvider, Pair<Double, Double>> = mapOf(
        FuelProvider.INDIANOIL to Pair(0.00, 0.00),
        FuelProvider.HPCL to Pair(0.00, 0.15),
        FuelProvider.BPCL to Pair(0.00, 0.25),
        FuelProvider.JIO_BP to Pair(0.95, 2.40),
        FuelProvider.SHELL to Pair(1.85, 6.20)
    )

    fun buildReferenceQuotes(city: String): Map<FuelProvider, FuelPriceQuote> {
        val base = cityPresets[city] ?: cityPresets["Bangalore"]!!
        val now = System.currentTimeMillis()
        return FuelProvider.entries.associateWith { provider ->
            val offset = providerOffsets[provider] ?: Pair(0.0, 0.0)
            FuelPriceQuote(
                provider = provider,
                e0PricePerLitre = base.e0Base + offset.second,
                e20PricePerLitre = base.e20Base + offset.first,
                city = city,
                updatedAtMillis = now,
                source = "City Reference"
            )
        }
    }

    /**
     * Attempts to fetch the latest public fuel price feed on app startup.
     * Falls back cleanly to city reference prices if offline or endpoint unreachable.
     */
    suspend fun fetchLatestPrices(city: String): Pair<Map<FuelProvider, FuelPriceQuote>, Boolean> =
        withContext(Dispatchers.IO) {
            val normalized = city.trim().ifEmpty { "Bangalore" }
            val fallback = buildReferenceQuotes(normalized)
            try {
                // Public community Indian petrol price endpoint (best-effort)
                val url = URL("https://daily-petrol-diesel-price.vercel.app/api/petrol/${normalized.lowercase()}")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val e20Price = json.optDouble("price", json.optDouble("petrol", Double.NaN))
                    if (!e20Price.isNaN() && e20Price in 70.0..200.0) {
                        val refBase = cityPresets[normalized] ?: cityPresets["Bangalore"]!!
                        val e0Price = json.optDouble("xp100", refBase.e0Base)
                        val now = System.currentTimeMillis()
                        val liveQuotes = FuelProvider.entries.associateWith { provider ->
                            val offset = providerOffsets[provider] ?: Pair(0.0, 0.0)
                            FuelPriceQuote(
                                provider = provider,
                                e0PricePerLitre = e0Price + offset.second,
                                e20PricePerLitre = e20Price + offset.first,
                                city = normalized,
                                updatedAtMillis = now,
                                source = "Live API"
                            )
                        }
                        return@withContext liveQuotes to true
                    }
                }
            } catch (_: Exception) {
                // Network unavailable or API changed; fall back silently to reference data
            }
            fallback to false
        }
}
