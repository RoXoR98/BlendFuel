package com.blendfuel.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.blendfuel.app.data.BlendCalculator
import com.blendfuel.app.data.FillEntry
import com.blendfuel.app.ui.components.FlatCard
import com.blendfuel.app.ui.components.HairlineDivider
import com.blendfuel.app.ui.components.OutlineIcons
import com.blendfuel.app.ui.components.TouchIconButton
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    entries: List<FillEntry>,
    onDeleteEntry: (String) -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    val mileageStats = remember(entries) { BlendCalculator.computeMileageStats(entries) }
    val totalSpent = remember(entries) { entries.sumOf { it.totalAmountInr } }
    val totalLitres = remember(entries) { entries.sumOf { it.totalLitres } }
    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.s2),
        contentPadding = PaddingValues(top = Spacing.s1, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.s2)
    ) {
        // Mileage & Cost-per-km summary card
        item {
            FlatCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = OutlineIcons.Gauge,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.s1))
                        Text(
                            text = "Mileage & cost per km",
                            style = t.headline,
                            color = c.textPrimary
                        )
                    }
                    Text(
                        text = "${entries.size} fills",
                        style = t.caption,
                        color = c.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(Spacing.s2))

                if (mileageStats.isEmpty()) {
                    Text(
                        text = "Log odometer readings on at least 2 fill-ups to compare real-world km/L and ₹/km across blends.",
                        style = t.body,
                        color = c.textSecondary
                    )
                } else {
                    val cheapest = mileageStats.first()
                    Text(
                        text = "Lowest cost: ${cheapest.blendLabel} at ₹${"%.2f".format(cheapest.costPerKmInr)}/km",
                        style = t.caption,
                        color = c.accent
                    )
                    Spacer(modifier = Modifier.height(Spacing.s2))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text("Blend", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(0.9f))
                        Text("Avg km/L", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(1f))
                        Text("Cost/km", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(1f))
                        Text("Dist", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(0.9f))
                    }
                    Spacer(modifier = Modifier.height(Spacing.s1))
                    mileageStats.forEachIndexed { idx, stat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                stat.blendLabel,
                                style = t.body,
                                color = if (idx == 0) c.accent else c.textPrimary,
                                modifier = Modifier.weight(0.9f)
                            )
                            Text("${"%.1f".format(stat.avgKmpl)}", style = t.body, color = c.textPrimary, modifier = Modifier.weight(1f))
                            Text(
                                "₹${"%.2f".format(stat.costPerKmInr)}",
                                style = t.body,
                                color = if (idx == 0) c.accent else c.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Text("${"%.0f".format(stat.totalDistanceKm)} km", style = t.caption, color = c.textSecondary, modifier = Modifier.weight(0.9f))
                        }
                    }
                }

                if (entries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(Spacing.s2))
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(Spacing.s2))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total spent", style = t.caption, color = c.textSecondary)
                            Text("₹${"%.0f".format(totalSpent)}", style = t.headline, color = c.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total fuel", style = t.caption, color = c.textSecondary)
                            Text("${"%.2f".format(totalLitres)} L", style = t.headline, color = c.textPrimary)
                        }
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            item {
                FlatCard(contentPadding = Spacing.s4) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = OutlineIcons.History,
                            contentDescription = null,
                            tint = c.textSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(Spacing.s2))
                        Text(
                            text = "No fill-ups saved yet",
                            style = t.headline,
                            color = c.textPrimary
                        )
                        Spacer(modifier = Modifier.height(Spacing.s1))
                        Text(
                            text = "Use the Save Fill-Up button on the Blend tab to track fuel stations, blends, and mileage.",
                            style = t.caption,
                            color = c.textSecondary
                        )
                    }
                }
            }
        } else {
            items(entries, key = { it.id }) { entry ->
                FlatCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Radii.control))
                                    .background(c.accentSoft)
                                    .padding(horizontal = Spacing.s1, vertical = 6.dp)
                            ) {
                                Text(
                                    text = entry.blendLabel,
                                    style = t.caption,
                                    color = c.accent
                                )
                            }
                            Spacer(modifier = Modifier.width(Spacing.s1))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.stationName,
                                    style = t.headline,
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dateFmt.format(Date(entry.timestampMillis)),
                                    style = t.caption,
                                    color = c.textSecondary
                                )
                            }
                        }

                        TouchIconButton(
                            icon = OutlineIcons.Trash,
                            contentDescription = "Delete entry",
                            tint = c.textSecondary,
                            onClick = { onDeleteEntry(entry.id) }
                        )
                    }

                    Spacer(modifier = Modifier.height(Spacing.s1))
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(Spacing.s1))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Amount", style = t.caption, color = c.textSecondary)
                            Text("₹${"%.0f".format(entry.totalAmountInr)}", style = t.body, color = c.textPrimary)
                        }
                        Column {
                            Text("Volume", style = t.caption, color = c.textSecondary)
                            Text("${"%.2f".format(entry.totalLitres)} L", style = t.body, color = c.textPrimary)
                        }
                        Column {
                            Text("Split", style = t.caption, color = c.textSecondary)
                            Text(
                                "E0 ${"%.1f".format(entry.e0Litres)}L · E20 ${"%.1f".format(entry.e20Litres)}L",
                                style = t.caption,
                                color = c.textPrimary
                            )
                        }
                        if (entry.odometerKm != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Odo", style = t.caption, color = c.textSecondary)
                                Text("${"%.0f".format(entry.odometerKm)}", style = t.body, color = c.textPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}
