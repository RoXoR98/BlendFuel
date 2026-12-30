package com.blendfuel.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Repository(context: Context) {
    private val prefs = context.getSharedPreferences("blendfuel_prefs_v2", Context.MODE_PRIVATE)

    fun loadProfile(): BikeProfile {
        val raw = prefs.getString("profile", null) ?: return BikeProfile()
        return try {
            val j = JSONObject(raw)
            BikeProfile(
                riderName = j.optString("riderName", ""),
                bikeMake = j.optString("bikeMake", ""),
                bikeModel = j.optString("bikeModel", ""),
                bikeYear = j.optInt("bikeYear", 2022),
                tankCapacityLitres = j.optDouble("tankCapacityLitres", 12.0),
                expectedMileageKmpl = j.optDouble("expectedMileageKmpl", 38.0),
                photoUri = j.optString("photoUri", "").ifBlank { null },
                preferredBlend = BlendTarget.entries.firstOrNull { it.name == j.optString("preferredBlend") }
                    ?: BlendTarget.E10,
                defaultCity = j.optString("defaultCity", "Bangalore")
            )
        } catch (_: Exception) {
            BikeProfile()
        }
    }

    fun saveProfile(profile: BikeProfile) {
        val j = JSONObject().apply {
            put("riderName", profile.riderName)
            put("bikeMake", profile.bikeMake)
            put("bikeModel", profile.bikeModel)
            put("bikeYear", profile.bikeYear)
            put("tankCapacityLitres", profile.tankCapacityLitres)
            put("expectedMileageKmpl", profile.expectedMileageKmpl)
            put("photoUri", profile.photoUri ?: "")
            put("preferredBlend", profile.preferredBlend.name)
            put("defaultCity", profile.defaultCity)
        }
        prefs.edit().putString("profile", j.toString()).apply()
    }

    fun loadHistory(): List<FillEntry> {
        val raw = prefs.getString("history", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val j = arr.getJSONObject(i)
                    val provider = FuelProvider.entries.firstOrNull { it.name == j.optString("provider") }
                        ?: FuelProvider.INDIANOIL
                    add(
                        FillEntry(
                            id = j.optString("id"),
                            timestampMillis = j.optLong("timestampMillis"),
                            provider = provider,
                            stationName = j.optString("stationName", provider.displayName),
                            blendLabel = j.optString("blendLabel", "E10"),
                            targetEthanolPct = j.optInt("targetEthanolPct", 10),
                            totalAmountInr = j.optDouble("totalAmountInr", 0.0),
                            totalLitres = j.optDouble("totalLitres", 0.0),
                            e0Litres = j.optDouble("e0Litres", 0.0),
                            e0AmountInr = j.optDouble("e0AmountInr", 0.0),
                            e20Litres = j.optDouble("e20Litres", 0.0),
                            e20AmountInr = j.optDouble("e20AmountInr", 0.0),
                            odometerKm = if (j.has("odometerKm") && !j.isNull("odometerKm")) j.optDouble("odometerKm") else null
                        )
                    )
                }
            }.sortedByDescending { it.timestampMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(entries: List<FillEntry>) {
        val arr = JSONArray()
        for (e in entries) {
            val j = JSONObject().apply {
                put("id", e.id)
                put("timestampMillis", e.timestampMillis)
                put("provider", e.provider.name)
                put("stationName", e.stationName)
                put("blendLabel", e.blendLabel)
                put("targetEthanolPct", e.targetEthanolPct)
                put("totalAmountInr", e.totalAmountInr)
                put("totalLitres", e.totalLitres)
                put("e0Litres", e.e0Litres)
                put("e0AmountInr", e.e0AmountInr)
                put("e20Litres", e.e20Litres)
                put("e20AmountInr", e.e20AmountInr)
                if (e.odometerKm != null) put("odometerKm", e.odometerKm) else put("odometerKm", JSONObject.NULL)
            }
            arr.put(j)
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    fun loadVerifiedPumpIds(): Set<String> {
        return prefs.getStringSet("verified_pumps", emptySet())?.toSet() ?: emptySet()
    }

    fun saveVerifiedPumpIds(ids: Set<String>) {
        prefs.edit().putStringSet("verified_pumps", ids).apply()
    }
}
