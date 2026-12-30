package com.blendfuel.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.blendfuel.app.data.*
import com.blendfuel.app.ui.components.*
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    selectedProvider: FuelProvider,
    priceQuotes: Map<FuelProvider, FuelPriceQuote>,
    isRefreshingPrices: Boolean,
    tankMemory: TankMemory?,
    prefilledStationName: String?,
    onProviderChange: (FuelProvider) -> Unit,
    onRefreshPrices: () -> Unit,
    onManualPriceUpdate: (FuelProvider, Double, Double) -> Unit,
    onOpenFinder: () -> Unit,
    onSaveFill: (FillEntry) -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    val scrollState = rememberScrollState()

    val quote = priceQuotes[selectedProvider] ?: PriceService.buildReferenceQuotes("Bangalore")[selectedProvider]!!

    var budgetText by remember { mutableStateOf("500") }
    var selectedTarget by remember { mutableStateOf(BlendTarget.E10) }
    var useCustomBlend by remember { mutableStateOf(false) }
    var customEthanolPct by remember { mutableFloatStateOf(10f) }

    var useTankMemory by remember { mutableStateOf(false) }
    var showComparison by remember { mutableStateOf(false) }
    var showPriceEditor by remember { mutableStateOf(false) }
    var providerMenuExpanded by remember { mutableStateOf(false) }

    var odometerText by remember { mutableStateOf("") }
    var stationNameText by remember(prefilledStationName, selectedProvider) {
        mutableStateOf(prefilledStationName ?: selectedProvider.displayName)
    }

    var savedBannerMessage by remember { mutableStateOf<String?>(null) }

    val budgetValue = budgetText.toDoubleOrNull() ?: 0.0
    val targetFraction = if (useCustomBlend) (customEthanolPct / 100.0) else selectedTarget.ethanolFraction

    val result = remember(budgetValue, targetFraction, quote.e0PricePerLitre, quote.e20PricePerLitre, tankMemory, useTankMemory) {
        BlendCalculator.calculateByBudget(
            budgetInr = budgetValue,
            targetEthanolFraction = targetFraction,
            e0PricePerLitre = quote.e0PricePerLitre,
            e20PricePerLitre = quote.e20PricePerLitre,
            tankMemory = tankMemory,
            useTankMemory = useTankMemory
        )
    }

    val comparisonRows = remember(budgetValue, quote.e0PricePerLitre, quote.e20PricePerLitre) {
        BlendCalculator.buildComparison(
            budgetInr = budgetValue,
            e0Price = quote.e0PricePerLitre,
            e20Price = quote.e20PricePerLitre
        )
    }

    val updatedLabel = remember(quote.updatedAtMillis, quote.source) {
        val fmt = SimpleDateFormat("hh:mm a", Locale.getDefault())
        "${quote.city} · ${quote.source} · ${fmt.format(Date(quote.updatedAtMillis))}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = Spacing.s2)
            .padding(top = Spacing.s1, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.s2)
    ) {
        // 1. TOP: Fuel Provider Dropdown & Daily Fuel Prices
        FlatCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Radii.control))
                            .clickable { providerMenuExpanded = true }
                            .padding(vertical = Spacing.s1, horizontal = Spacing.s1),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = OutlineIcons.FuelPump,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.s1))
                        Text(
                            text = selectedProvider.displayName,
                            style = t.headline,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(Spacing.s1))
                        Icon(
                            imageVector = OutlineIcons.ChevronDown,
                            contentDescription = "Select fuel provider",
                            tint = c.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = providerMenuExpanded,
                        onDismissRequest = { providerMenuExpanded = false },
                        containerColor = c.surfaceCard
                    ) {
                        FuelProvider.entries.forEach { provider ->
                            val q = priceQuotes[provider]
                            DropdownMenuItem(
                                text = {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = provider.displayName,
                                            style = t.body,
                                            color = if (provider == selectedProvider) c.accent else c.textPrimary
                                        )
                                        if (q != null) {
                                            Spacer(modifier = Modifier.width(Spacing.s2))
                                            Text(
                                                text = "₹${"%.0f".format(q.e20PricePerLitre)} / ₹${"%.0f".format(q.e0PricePerLitre)}",
                                                style = t.caption,
                                                color = c.textSecondary
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    onProviderChange(provider)
                                    providerMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                TouchIconButton(
                    icon = OutlineIcons.Refresh,
                    contentDescription = "Refresh fuel prices",
                    onClick = onRefreshPrices,
                    tint = if (isRefreshingPrices) c.accent else c.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s1))
            HairlineDivider()
            Spacer(modifier = Modifier.height(Spacing.s2))

            // Daily Fuel Price Pair (individual prices clearly displayed)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s2)
            ) {
                PriceCell(
                    label = selectedProvider.e0Name,
                    price = quote.e0PricePerLitre,
                    modifier = Modifier.weight(1f),
                    onClick = { showPriceEditor = !showPriceEditor }
                )
                PriceCell(
                    label = selectedProvider.e20Name,
                    price = quote.e20PricePerLitre,
                    modifier = Modifier.weight(1f),
                    onClick = { showPriceEditor = !showPriceEditor }
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s1))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = updatedLabel,
                    style = t.caption,
                    color = c.textSecondary
                )
                Text(
                    text = if (showPriceEditor) "Hide edit" else "Edit prices",
                    style = t.caption,
                    color = c.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.control))
                        .clickable { showPriceEditor = !showPriceEditor }
                        .padding(horizontal = Spacing.s1, vertical = 4.dp)
                )
            }

            AnimatedVisibility(visible = showPriceEditor) {
                var e0Edit by remember(quote.e0PricePerLitre) { mutableStateOf("%.2f".format(quote.e0PricePerLitre)) }
                var e20Edit by remember(quote.e20PricePerLitre) { mutableStateOf("%.2f".format(quote.e20PricePerLitre)) }
                Column(modifier = Modifier.padding(top = Spacing.s2)) {
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(Spacing.s2))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                        CompactField(
                            label = "E0 / XP100 (₹/L)",
                            value = e0Edit,
                            onValueChange = { e0Edit = it },
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        CompactField(
                            label = "E20 Regular (₹/L)",
                            value = e20Edit,
                            onValueChange = { e20Edit = it },
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(Spacing.s1))
                    TextButton(
                        onClick = {
                            val p0 = e0Edit.toDoubleOrNull()
                            val p20 = e20Edit.toDoubleOrNull()
                            if (p0 != null && p20 != null && p0 > 0 && p20 > 0) {
                                onManualPriceUpdate(selectedProvider, p0, p20)
                                showPriceEditor = false
                            }
                        }
                    ) {
                        Text("Apply prices", style = t.body, color = c.accent)
                    }
                }
            }
        }

        // 2. PRIMARY TASK: Budget (₹) Input + Target Blend Selector
        FlatCard {
            Text(
                text = "Amount to spend",
                style = t.caption,
                color = c.textSecondary
            )
            Spacer(modifier = Modifier.height(Spacing.s1))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(Radii.control))
                    .background(c.surfaceMuted)
                    .border(1.dp, c.border, RoundedCornerShape(Radii.control))
                    .padding(horizontal = Spacing.s2),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹",
                    style = t.title,
                    color = c.textSecondary
                )
                Spacer(modifier = Modifier.width(Spacing.s1))
                BasicTextField(
                    value = budgetText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() || it == '.' } && input.count { it == '.' } <= 1) {
                            budgetText = input
                        }
                    },
                    textStyle = t.title.copy(color = c.textPrimary),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    cursorBrush = SolidColor(c.accent),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${"%.2f".format(result.totalAddedLitres)} L total",
                    style = t.caption,
                    color = c.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s1))

            // Quick amount chips (8 pt spacing)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
            ) {
                listOf("200", "500", "1000", "1500").forEach { preset ->
                    val active = budgetText == preset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(Radii.control))
                            .background(if (active) c.accentSoft else c.surface)
                            .border(
                                1.dp,
                                if (active) c.accent else c.border,
                                RoundedCornerShape(Radii.control)
                            )
                            .clickable { budgetText = preset },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "₹$preset",
                            style = t.caption,
                            color = if (active) c.accent else c.textPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.s3))

            // Target blend segmented control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Target blend",
                    style = t.caption,
                    color = c.textSecondary
                )
                Text(
                    text = if (useCustomBlend) "Use presets" else "Custom %",
                    style = t.caption,
                    color = c.accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(Radii.control))
                        .clickable { useCustomBlend = !useCustomBlend }
                        .padding(horizontal = Spacing.s1, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s1))

            if (!useCustomBlend) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radii.control))
                        .background(c.surfaceMuted)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BlendTarget.entries.forEach { target ->
                        val active = target == selectedTarget
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 44.dp)
                                .clip(RoundedCornerShape(Spacing.s1))
                                .background(if (active) c.accent else c.surfaceMuted)
                                .clickable { selectedTarget = target },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = target.label,
                                style = t.headline,
                                color = if (active) c.onAccent else c.textSecondary
                            )
                        }
                    }
                }
            } else {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "E${"%.0f".format(customEthanolPct)}",
                            style = t.headline,
                            color = c.accent
                        )
                        Text(
                            text = "${"%.0f".format(customEthanolPct)}% ethanol",
                            style = t.caption,
                            color = c.textSecondary
                        )
                    }
                    Slider(
                        value = customEthanolPct,
                        onValueChange = { customEthanolPct = it },
                        valueRange = 0f..20f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = c.accent,
                            activeTrackColor = c.accent,
                            inactiveTrackColor = c.border
                        )
                    )
                }
            }

            // Tank Memory Toggle (progressive disclosure)
            if (tankMemory != null) {
                Spacer(modifier = Modifier.height(Spacing.s2))
                HairlineDivider()
                Spacer(modifier = Modifier.height(Spacing.s1))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { useTankMemory = !useTankMemory }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tank memory",
                            style = t.body,
                            color = c.textPrimary
                        )
                        Text(
                            text = "Est. ${"%.2f".format(tankMemory.remainingLitres)} L left at E${"%.1f".format(tankMemory.ethanolPercent)}",
                            style = t.caption,
                            color = c.textSecondary
                        )
                    }
                    Switch(
                        checked = useTankMemory,
                        onCheckedChange = { useTankMemory = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = c.onAccent,
                            checkedTrackColor = c.accent
                        )
                    )
                }
            }
        }

        // 3. HERO RESULT CARD (highest visual contrast & space)
        FlatCard(
            contentPadding = Spacing.s3
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pay at pump for E${"%.0f".format(result.achievedEthanolFraction * 100)}",
                    style = t.headline,
                    color = c.textPrimary
                )
                Text(
                    text = "₹${"%.2f".format(result.blendedPricePerLitre)}/L",
                    style = t.caption,
                    color = c.accent
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s2))

            // Visual volume ratio bar (minimalist flat 2-tone bar, no gradient)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Spacing.s1)
                    .clip(RoundedCornerShape(Radii.pill))
                    .background(c.surfaceMuted)
            ) {
                val e0Weight = result.volumeE0Percent.toFloat().coerceAtLeast(0.01f)
                val e20Weight = result.volumeE20Percent.toFloat().coerceAtLeast(0.01f)
                if (result.e0Litres > 0.005) {
                    Box(
                        modifier = Modifier
                            .weight(e0Weight)
                            .fillMaxHeight()
                            .background(c.accent)
                    )
                }
                if (result.e20Litres > 0.005) {
                    Box(
                        modifier = Modifier
                            .weight(e20Weight)
                            .fillMaxHeight()
                            .background(c.textSecondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.s3))

            // Two-column exact split: ₹ and Litres
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s2)
            ) {
                SplitResultBox(
                    tag = selectedProvider.e0Name,
                    amountInr = result.e0AmountInr,
                    litres = result.e0Litres,
                    isAccent = true,
                    modifier = Modifier.weight(1f)
                )
                SplitResultBox(
                    tag = selectedProvider.e20Name,
                    amountInr = result.e20AmountInr,
                    litres = result.e20Litres,
                    isAccent = false,
                    modifier = Modifier.weight(1f)
                )
            }

            if (result.clampedNote != null) {
                Spacer(modifier = Modifier.height(Spacing.s2))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radii.control))
                        .background(c.accentSoft)
                        .padding(Spacing.s2),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = OutlineIcons.Info,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s1))
                    Text(
                        text = result.clampedNote,
                        style = t.caption,
                        color = c.textPrimary
                    )
                }
            } else if (targetFraction in 0.01..0.19) {
                Spacer(modifier = Modifier.height(Spacing.s2))
                Text(
                    text = "Volume is split ${"%.0f".format(result.volumeE0Percent)}% / ${"%.0f".format(result.volumeE20Percent)}%. Do not split money 50/50 — E0 costs more per litre.",
                    style = t.caption,
                    color = c.textSecondary
                )
            }
        }

        // 4. PROGRESSIVE DISCLOSURE: Blend Cost Comparison
        FlatCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showComparison = !showComparison }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = OutlineIcons.Layers,
                        contentDescription = null,
                        tint = c.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s1))
                    Text(
                        text = "Blend cost comparison",
                        style = t.headline,
                        color = c.textPrimary
                    )
                }
                Icon(
                    imageVector = if (showComparison) OutlineIcons.ChevronUp else OutlineIcons.ChevronDown,
                    contentDescription = "Toggle comparison",
                    tint = c.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Always show the key insight caption even when collapsed
            val e10Row = comparisonRows.firstOrNull { it.label == "E10" }
            if (e10Row != null) {
                Spacer(modifier = Modifier.height(Spacing.s1))
                Text(
                    text = "E10 costs +₹${"%.2f".format(e10Row.extraVsE20PerLitre)}/L more than E20 at current prices.",
                    style = t.caption,
                    color = c.textSecondary
                )
            }

            AnimatedVisibility(visible = showComparison) {
                Column(modifier = Modifier.padding(top = Spacing.s2)) {
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(Spacing.s1))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Blend", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(0.8f))
                        Text("₹/L", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(1f))
                        Text("vs E20", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(1f))
                        Text("For ₹${"%.0f".format(budgetValue)}", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(Spacing.s1))
                    comparisonRows.forEach { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                row.label,
                                style = t.body,
                                color = if (row.label == "E10") c.accent else c.textPrimary,
                                modifier = Modifier.weight(0.8f)
                            )
                            Text("₹${"%.2f".format(row.pricePerLitre)}", style = t.body, color = c.textPrimary, modifier = Modifier.weight(1f))
                            Text(
                                if (row.extraVsE20PerLitre <= 0.01) "Base" else "+₹${"%.2f".format(row.extraVsE20PerLitre)}",
                                style = t.caption,
                                color = c.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${"%.2f".format(row.litresForBudget)} L", style = t.body, color = c.textPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // 5. Fill-Up Metadata (Odometer + Station) for Save CTA
        FlatCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s2)
            ) {
                CompactField(
                    label = "Odometer (km)",
                    value = odometerText,
                    onValueChange = { s ->
                        if (s.all { it.isDigit() || it == '.' }) odometerText = s
                    },
                    placeholder = tankMemory?.lastOdometerKm?.let { "Last: ${"%.0f".format(it)}" } ?: "Optional",
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                CompactField(
                    label = "Fuel station",
                    value = stationNameText,
                    onValueChange = { stationNameText = it },
                    placeholder = selectedProvider.displayName,
                    modifier = Modifier.weight(1.3f)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s1))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radii.control))
                    .clickable(onClick = onOpenFinder)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = OutlineIcons.MapPin,
                    contentDescription = null,
                    tint = c.accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(Spacing.s1))
                Text(
                    text = "Pick nearby XP100 station on map",
                    style = t.caption,
                    color = c.accent
                )
            }
        }

        // 6. SOLID PRIMARY CTA AT BOTTOM (Save Entry to History)
        PrimaryCtaButton(
            text = "Save Fill-Up",
            icon = OutlineIcons.Check,
            enabled = budgetValue > 0.0,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val achievedPct = Math.round(result.achievedEthanolFraction * 100).toInt()
                val entry = FillEntry(
                    id = UUID.randomUUID().toString(),
                    timestampMillis = System.currentTimeMillis(),
                    provider = selectedProvider,
                    stationName = stationNameText.ifBlank { selectedProvider.displayName },
                    blendLabel = "E$achievedPct",
                    targetEthanolPct = achievedPct,
                    totalAmountInr = result.totalBudgetInr,
                    totalLitres = result.totalAddedLitres,
                    e0Litres = result.e0Litres,
                    e0AmountInr = result.e0AmountInr,
                    e20Litres = result.e20Litres,
                    e20AmountInr = result.e20AmountInr,
                    odometerKm = odometerText.toDoubleOrNull()
                )
                onSaveFill(entry)
                odometerText = ""
                savedBannerMessage = "Saved E$achievedPct fill-up (₹${"%.0f".format(entry.totalAmountInr)}) to History."
            }
        )

        AnimatedVisibility(visible = savedBannerMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(Radii.control))
                    .background(c.accentSoft)
                    .border(1.dp, c.accent, RoundedCornerShape(Radii.control))
                    .padding(Spacing.s2),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = OutlineIcons.CheckCircle,
                        contentDescription = null,
                        tint = c.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s1))
                    Text(
                        text = savedBannerMessage.orEmpty(),
                        style = t.caption,
                        color = c.textPrimary
                    )
                }
                Icon(
                    imageVector = OutlineIcons.Close,
                    contentDescription = "Dismiss",
                    tint = c.textSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { savedBannerMessage = null }
                )
            }
        }
    }
}

@Composable
private fun PriceCell(
    label: String,
    price: Double,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radii.control))
            .background(c.surfaceMuted)
            .clickable(onClick = onClick)
            .padding(Spacing.s2)
    ) {
        Text(
            text = label,
            style = t.caption,
            color = c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "₹${"%.2f".format(price)}",
            style = t.headline,
            color = c.textPrimary
        )
    }
}

@Composable
private fun SplitResultBox(
    tag: String,
    amountInr: Double,
    litres: Double,
    isAccent: Boolean,
    modifier: Modifier = Modifier
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radii.control))
            .background(if (isAccent) c.accentSoft else c.surfaceMuted)
            .border(
                BorderStroke(1.dp, if (isAccent) c.accent else c.border),
                RoundedCornerShape(Radii.control)
            )
            .padding(Spacing.s2)
    ) {
        Text(
            text = tag,
            style = t.caption,
            color = if (isAccent) c.accent else c.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(Spacing.s1))
        Text(
            text = "₹${"%.0f".format(amountInr)}",
            style = t.title,
            color = c.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "${"%.2f".format(litres)} L",
            style = t.body,
            color = if (isAccent) c.accent else c.textSecondary
        )
    }
}

@Composable
fun CompactField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Column(modifier = modifier) {
        Text(
            text = label,
            style = t.caption,
            color = c.textSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(Radii.control))
                .background(c.surfaceMuted)
                .border(1.dp, c.border, RoundedCornerShape(Radii.control))
                .padding(horizontal = Spacing.s2),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = t.body,
                    color = c.textSecondary
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = t.body.copy(color = c.textPrimary),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                cursorBrush = SolidColor(c.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
