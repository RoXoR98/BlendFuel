package com.blendfuel.app.data

enum class FuelProvider(
    val displayName: String,
    val shortName: String,
    val e0Name: String,
    val e20Name: String
) {
    INDIANOIL("IndianOil", "IOCL", "XP100 (E0)", "Petrol (E20)"),
    HPCL("Hindustan Petroleum", "HP", "poWer100 (E0)", "Petrol (E20)"),
    BPCL("Bharat Petroleum", "BPCL", "Speed 100 (E0)", "Petrol (E20)"),
    JIO_BP("Jio-bp", "Jio-bp", "High Octane (E0)", "Active (E20)"),
    SHELL("Shell", "Shell", "V-Power 100 (E0)", "Unleaded (E20)")
}

enum class BlendTarget(
    val label: String,
    val ethanolFraction: Double,
    val description: String
) {
    E0("E0", 0.00, "Pure petrol, zero ethanol"),
    E10("E10", 0.10, "10% ethanol, safe for older bikes"),
    E20("E20", 0.20, "20% ethanol, standard pump fuel")
}

data class FuelPriceQuote(
    val provider: FuelProvider,
    val e0PricePerLitre: Double,
    val e20PricePerLitre: Double,
    val city: String,
    val updatedAtMillis: Long,
    val source: String // "Live API", "City Reference", or "Manual"
)

data class BikeProfile(
    val riderName: String = "",
    val bikeMake: String = "",
    val bikeModel: String = "",
    val bikeYear: Int = 2022,
    val tankCapacityLitres: Double = 12.0,
    val expectedMileageKmpl: Double = 38.0,
    val photoUri: String? = null,
    val preferredBlend: BlendTarget = BlendTarget.E10,
    val defaultCity: String = "Bangalore"
) {
    val displayBikeName: String
        get() {
            val parts = listOf(bikeMake.trim(), bikeModel.trim()).filter { it.isNotEmpty() }
            return if (parts.isEmpty()) "Set up your bike in Profile" else "${parts.joinToString(" ")} ($bikeYear)"
        }

    val isE20NativeHint: String
        get() = when {
            bikeYear >= 2024 -> "Likely E20 compliant. Verify owner manual."
            bikeYear == 2023 -> "Transitional year. Check E20 badge on tank cap."
            else -> "Pre-2023 bike. E10 or E0 recommended to protect seals."
        }
}

data class FillEntry(
    val id: String,
    val timestampMillis: Long,
    val provider: FuelProvider,
    val stationName: String,
    val blendLabel: String,
    val targetEthanolPct: Int,
    val totalAmountInr: Double,
    val totalLitres: Double,
    val e0Litres: Double,
    val e0AmountInr: Double,
    val e20Litres: Double,
    val e20AmountInr: Double,
    val odometerKm: Double? = null
)

data class TankMemory(
    val remainingLitres: Double,
    val ethanolFraction: Double,
    val lastOdometerKm: Double?,
    val lastUpdatedMillis: Long
) {
    val ethanolPercent: Double get() = ethanolFraction * 100.0
}

data class BlendResult(
    val targetEthanolFraction: Double,
    val achievedEthanolFraction: Double,
    val totalBudgetInr: Double,
    val totalAddedLitres: Double,
    val e0Litres: Double,
    val e0AmountInr: Double,
    val e20Litres: Double,
    val e20AmountInr: Double,
    val blendedPricePerLitre: Double,
    val usedTankMemory: Boolean,
    val tankStartingLitres: Double,
    val tankStartingEthanolPct: Double,
    val totalTankAfterLitres: Double,
    val clampedNote: String? = null
) {
    val volumeE0Percent: Double
        get() = if (totalAddedLitres > 0.0) (e0Litres / totalAddedLitres) * 100.0 else 0.0
    val volumeE20Percent: Double
        get() = if (totalAddedLitres > 0.0) (e20Litres / totalAddedLitres) * 100.0 else 0.0
}

data class BlendComparisonRow(
    val label: String,
    val ethanolPct: Int,
    val pricePerLitre: Double,
    val extraVsE20PerLitre: Double,
    val litresForBudget: Double,
    val costFor10Litres: Double
)

data class BlendMileageStats(
    val blendLabel: String,
    val fillCount: Int,
    val totalDistanceKm: Double,
    val totalLitres: Double,
    val totalCostInr: Double,
    val avgKmpl: Double,
    val costPerKmInr: Double
)

data class PumpStation(
    val id: String,
    val name: String,
    val brand: String,
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val hasXp100: Boolean,
    val distanceKm: Double = 0.0,
    val isUserVerified: Boolean = false
)

enum class AppScreen(val title: String) {
    HOME("Blend"),
    HISTORY("History"),
    FINDER("Stations"),
    PROFILE("Profile")
}
