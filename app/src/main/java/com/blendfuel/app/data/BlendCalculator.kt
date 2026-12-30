package com.blendfuel.app.data

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * Pure fuel-blending math engine.
 *
 * Assumptions:
 * - Pure petrol (E0 / XP100) has 0.00 ethanol fraction.
 * - Regular petrol (E20) has 0.20 ethanol fraction.
 * - All calculations are driven by currency budget (INR), NOT litres.
 */
object BlendCalculator {

    private const val E0_FRAC = 0.00
    private const val E20_FRAC = 0.20

    /**
     * Calculate exact ₹ and litre split for a given rupee budget.
     * Optionally accounts for existing fuel remaining in the tank (Tank Memory).
     */
    fun calculateByBudget(
        budgetInr: Double,
        targetEthanolFraction: Double,
        e0PricePerLitre: Double,
        e20PricePerLitre: Double,
        tankMemory: TankMemory? = null,
        useTankMemory: Boolean = false
    ): BlendResult {
        val safeBudget = max(0.0, budgetInr)
        val safeP0 = max(1.0, e0PricePerLitre)
        val safeP20 = max(1.0, e20PricePerLitre)
        val target = targetEthanolFraction.coerceIn(E0_FRAC, E20_FRAC)

        if (safeBudget <= 0.0) {
            return BlendResult(
                targetEthanolFraction = target,
                achievedEthanolFraction = target,
                totalBudgetInr = 0.0,
                totalAddedLitres = 0.0,
                e0Litres = 0.0,
                e0AmountInr = 0.0,
                e20Litres = 0.0,
                e20AmountInr = 0.0,
                blendedPricePerLitre = blendedUnitPrice(target, safeP0, safeP20),
                usedTankMemory = useTankMemory && tankMemory != null && tankMemory.remainingLitres > 0.05,
                tankStartingLitres = tankMemory?.remainingLitres ?: 0.0,
                tankStartingEthanolPct = tankMemory?.ethanolPercent ?: 0.0,
                totalTankAfterLitres = tankMemory?.remainingLitres ?: 0.0
            )
        }

        val vRem = if (useTankMemory && tankMemory != null) max(0.0, tankMemory.remainingLitres) else 0.0
        val eRem = if (useTankMemory && tankMemory != null) tankMemory.ethanolFraction.coerceIn(E0_FRAC, E20_FRAC) else 0.0

        val v0: Double
        val v20: Double
        var clampedNote: String? = null

        if (vRem <= 0.05) {
            // Fresh blend: solve volume fractions directly from target ethanol %
            val alpha20 = (target / E20_FRAC).coerceIn(0.0, 1.0)
            val alpha0 = 1.0 - alpha20
            val pBlend = alpha0 * safeP0 + alpha20 * safeP20
            val totalV = safeBudget / pBlend
            v0 = totalV * alpha0
            v20 = totalV * alpha20
        } else {
            // Solve 2x2 linear system with existing fuel in tank:
            //   (1) eRem * vRem + 0 * v0 + 0.20 * v20 = target * (vRem + v0 + v20)
            //   (2) P0 * v0 + P20 * v20 = budget
            val numerator = safeP0 * (target - eRem) * vRem + target * safeBudget
            val denominator = safeP0 * (E20_FRAC - target) + target * safeP20
            val rawV20 = if (abs(denominator) < 1e-9) 0.0 else numerator / denominator
            val maxV20 = safeBudget / safeP20

            when {
                rawV20 < 0.0 -> {
                    v20 = 0.0
                    v0 = safeBudget / safeP0
                    val achieved = (eRem * vRem) / (vRem + v0)
                    clampedNote = "Existing fuel has more ethanol than target. Spending all ₹${formatMoney(safeBudget)} on E0 gets closest (${formatPct(achieved)})."
                }
                rawV20 > maxV20 -> {
                    v20 = maxV20
                    v0 = 0.0
                    val achieved = (eRem * vRem + E20_FRAC * v20) / (vRem + v20)
                    clampedNote = "Existing fuel has less ethanol than target. Spending all ₹${formatMoney(safeBudget)} on E20 gets closest (${formatPct(achieved)})."
                }
                else -> {
                    v20 = rawV20
                    v0 = max(0.0, (safeBudget - safeP20 * v20) / safeP0)
                }
            }
        }

        val addedTotal = v0 + v20
        val tankAfter = vRem + addedTotal
        val achievedEthanol = if (tankAfter > 0.0) {
            (eRem * vRem + E20_FRAC * v20) / tankAfter
        } else {
            target
        }

        val a0 = v0 * safeP0
        val a20 = v20 * safeP20
        val effectivePrice = if (addedTotal > 0.0) safeBudget / addedTotal else blendedUnitPrice(target, safeP0, safeP20)

        return BlendResult(
            targetEthanolFraction = target,
            achievedEthanolFraction = achievedEthanol,
            totalBudgetInr = safeBudget,
            totalAddedLitres = addedTotal,
            e0Litres = v0,
            e0AmountInr = a0,
            e20Litres = v20,
            e20AmountInr = a20,
            blendedPricePerLitre = effectivePrice,
            usedTankMemory = vRem > 0.05,
            tankStartingLitres = vRem,
            tankStartingEthanolPct = eRem * 100.0,
            totalTankAfterLitres = tankAfter,
            clampedNote = clampedNote
        )
    }

    fun blendedUnitPrice(targetEthanolFraction: Double, e0Price: Double, e20Price: Double): Double {
        val alpha20 = (targetEthanolFraction / E20_FRAC).coerceIn(0.0, 1.0)
        val alpha0 = 1.0 - alpha20
        return alpha0 * e0Price + alpha20 * e20Price
    }

    fun buildComparison(
        budgetInr: Double,
        e0Price: Double,
        e20Price: Double
    ): List<BlendComparisonRow> {
        val safeBudget = max(0.0, budgetInr)
        return BlendTarget.entries.map { blend ->
            val p = blendedUnitPrice(blend.ethanolFraction, e0Price, e20Price)
            BlendComparisonRow(
                label = blend.label,
                ethanolPct = (blend.ethanolFraction * 100).toInt(),
                pricePerLitre = p,
                extraVsE20PerLitre = p - e20Price,
                litresForBudget = if (p > 0.0) safeBudget / p else 0.0,
                costFor10Litres = p * 10.0
            )
        }
    }

    /**
     * Estimate fuel remaining in tank using last saved entry, current odometer, and expected bike mileage.
     */
    fun estimateTankMemory(
        entries: List<FillEntry>,
        currentOdometerKm: Double?,
        expectedMileageKmpl: Double,
        tankCapacityLitres: Double
    ): TankMemory? {
        if (entries.isEmpty()) return null
        val sorted = entries.sortedBy { it.timestampMillis }
        var runningLitres = 0.0
        var runningEthanol = 0.0
        var prevOdo: Double? = null
        val safeMileage = max(5.0, expectedMileageKmpl)

        for (entry in sorted) {
            if (prevOdo != null && entry.odometerKm != null && entry.odometerKm > prevOdo) {
                val dist = entry.odometerKm - prevOdo
                val burned = dist / safeMileage
                runningLitres = max(0.0, runningLitres - burned)
            }
            val addedEthanol = entry.targetEthanolPct / 100.0
            val newTotal = runningLitres + entry.totalLitres
            runningEthanol = if (newTotal > 0.0) {
                (runningLitres * runningEthanol + entry.totalLitres * addedEthanol) / newTotal
            } else {
                addedEthanol
            }
            runningLitres = min(tankCapacityLitres, newTotal)
            if (entry.odometerKm != null) {
                prevOdo = entry.odometerKm
            }
        }

        if (prevOdo != null && currentOdometerKm != null && currentOdometerKm > prevOdo) {
            val burnedSinceLast = (currentOdometerKm - prevOdo) / safeMileage
            runningLitres = max(0.0, runningLitres - burnedSinceLast)
        }

        return TankMemory(
            remainingLitres = runningLitres,
            ethanolFraction = runningEthanol,
            lastOdometerKm = prevOdo,
            lastUpdatedMillis = sorted.last().timestampMillis
        )
    }

    /**
     * Compute mileage (km/L) and ₹/km grouped by blend from sequential fills with odometer readings.
     */
    fun computeMileageStats(entries: List<FillEntry>): List<BlendMileageStats> {
        val withOdo = entries
            .filter { it.odometerKm != null }
            .sortedBy { it.odometerKm }
        if (withOdo.size < 2) return emptyList()

        val accum = mutableMapOf<String, Triple<Double, Double, Double>>() // dist, litres, cost
        val counts = mutableMapOf<String, Int>()

        for (i in 1 until withOdo.size) {
            val prev = withOdo[i - 1]
            val curr = withOdo[i]
            val d = (curr.odometerKm ?: 0.0) - (prev.odometerKm ?: 0.0)
            if (d <= 0.0 || curr.totalLitres <= 0.0) continue

            val key = prev.blendLabel
            val old = accum[key] ?: Triple(0.0, 0.0, 0.0)
            accum[key] = Triple(
                old.first + d,
                old.second + curr.totalLitres,
                old.third + curr.totalAmountInr
            )
            counts[key] = (counts[key] ?: 0) + 1
        }

        return accum.map { (blend, triple) ->
            val (dist, litres, cost) = triple
            BlendMileageStats(
                blendLabel = blend,
                fillCount = counts[blend] ?: 1,
                totalDistanceKm = dist,
                totalLitres = litres,
                totalCostInr = cost,
                avgKmpl = if (litres > 0.0) dist / litres else 0.0,
                costPerKmInr = if (dist > 0.0) cost / dist else 0.0
            )
        }.sortedBy { it.costPerKmInr }
    }

    private fun formatMoney(value: Double): String = String.format("%.0f", value)
    private fun formatPct(frac: Double): String = String.format("E%.1f", frac * 100.0)
}
