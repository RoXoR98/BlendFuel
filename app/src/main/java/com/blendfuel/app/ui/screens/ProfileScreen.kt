package com.blendfuel.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.blendfuel.app.data.BikeProfile
import com.blendfuel.app.data.BlendTarget
import com.blendfuel.app.data.PriceService
import com.blendfuel.app.ui.components.FlatCard
import com.blendfuel.app.ui.components.OutlineIcons
import com.blendfuel.app.ui.components.PrimaryCtaButton
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing

@Composable
fun ProfileScreen(
    profile: BikeProfile,
    onSaveProfile: (BikeProfile) -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type

    var riderName by remember(profile) { mutableStateOf(profile.riderName) }
    var bikeMake by remember(profile) { mutableStateOf(profile.bikeMake) }
    var bikeModel by remember(profile) { mutableStateOf(profile.bikeModel) }
    var bikeYearText by remember(profile) { mutableStateOf(profile.bikeYear.toString()) }
    var tankCapText by remember(profile) { mutableStateOf("%.1f".format(profile.tankCapacityLitres)) }
    var mileageText by remember(profile) { mutableStateOf("%.1f".format(profile.expectedMileageKmpl)) }
    var photoUri by remember(profile) { mutableStateOf(profile.photoUri) }
    var preferredBlend by remember(profile) { mutableStateOf(profile.preferredBlend) }
    var defaultCity by remember(profile) { mutableStateOf(profile.defaultCity) }
    var savedToast by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    val yearInt = bikeYearText.toIntOrNull() ?: profile.bikeYear
    val compatibilityHint = BikeProfile(bikeYear = yearInt).isE20NativeHint

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.s2)
            .padding(top = Spacing.s1, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(Spacing.s2)
    ) {
        // Profile Avatar + Name
        FlatCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(c.surfaceMuted)
                        .border(1.dp, c.border, CircleShape)
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = OutlineIcons.Camera,
                            contentDescription = "Add profile photo",
                            tint = c.textSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(Spacing.s2))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = riderName.ifBlank { "Rider Profile" },
                        style = t.headline,
                        color = c.textPrimary
                    )
                    Text(
                        text = BikeProfile(
                            bikeMake = bikeMake,
                            bikeModel = bikeModel,
                            bikeYear = yearInt
                        ).displayBikeName,
                        style = t.caption,
                        color = c.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap photo to update",
                        style = t.caption,
                        color = c.accent
                    )
                }
            }

            Spacer(modifier = Modifier.height(Spacing.s2))
            CompactField(
                label = "Your name",
                value = riderName,
                onValueChange = { riderName = it; savedToast = false },
                placeholder = "e.g. Rohan"
            )
        }

        // Bike Details (set once, kept out of main screen)
        FlatCard {
            Text(
                text = "Motorcycle details",
                style = t.headline,
                color = c.textPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.s2))

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                CompactField(
                    label = "Make",
                    value = bikeMake,
                    onValueChange = { bikeMake = it; savedToast = false },
                    placeholder = "Royal Enfield",
                    modifier = Modifier.weight(1f)
                )
                CompactField(
                    label = "Model",
                    value = bikeModel,
                    onValueChange = { bikeModel = it; savedToast = false },
                    placeholder = "Classic 350",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s2))

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                CompactField(
                    label = "Year",
                    value = bikeYearText,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) bikeYearText = it; savedToast = false },
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                CompactField(
                    label = "Tank (L)",
                    value = tankCapText,
                    onValueChange = { tankCapText = it; savedToast = false },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                CompactField(
                    label = "Avg km/L",
                    value = mileageText,
                    onValueChange = { mileageText = it; savedToast = false },
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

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
                    text = compatibilityHint,
                    style = t.caption,
                    color = c.textPrimary
                )
            }

            Spacer(modifier = Modifier.height(Spacing.s2))
            Text("Preferred blend", style = t.caption, color = c.textSecondary)
            Spacer(modifier = Modifier.height(Spacing.s1))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
            ) {
                BlendTarget.entries.forEach { target ->
                    val active = target == preferredBlend
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(Radii.control))
                            .background(if (active) c.accent else c.surfaceMuted)
                            .clickable { preferredBlend = target; savedToast = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = target.label,
                            style = t.body,
                            color = if (active) c.onAccent else c.textSecondary
                        )
                    }
                }
            }
        }

        // Default City for Daily Prices & Station Map
        FlatCard {
            Text(
                text = "Default city",
                style = t.headline,
                color = c.textPrimary
            )
            Spacer(modifier = Modifier.height(Spacing.s1))
            Text(
                text = "Used to fetch daily fuel prices on app boot and center the station map.",
                style = t.caption,
                color = c.textSecondary
            )
            Spacer(modifier = Modifier.height(Spacing.s2))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
            ) {
                PriceService.cityPresets.keys.forEach { city ->
                    val active = city == defaultCity
                    Box(
                        modifier = Modifier
                            .heightIn(min = 44.dp)
                            .clip(RoundedCornerShape(Radii.pill))
                            .background(if (active) c.accent else c.surfaceMuted)
                            .border(
                                1.dp,
                                if (active) c.accent else c.border,
                                RoundedCornerShape(Radii.pill)
                            )
                            .clickable { defaultCity = city; savedToast = false }
                            .padding(horizontal = Spacing.s2),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = city,
                            style = t.caption,
                            color = if (active) c.onAccent else c.textPrimary
                        )
                    }
                }
            }
        }

        PrimaryCtaButton(
            text = if (savedToast) "Profile saved" else "Save Profile",
            icon = OutlineIcons.Check,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onSaveProfile(
                    BikeProfile(
                        riderName = riderName.trim(),
                        bikeMake = bikeMake.trim(),
                        bikeModel = bikeModel.trim(),
                        bikeYear = bikeYearText.toIntOrNull() ?: 2022,
                        tankCapacityLitres = tankCapText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 12.0,
                        expectedMileageKmpl = mileageText.toDoubleOrNull()?.coerceAtLeast(5.0) ?: 38.0,
                        photoUri = photoUri,
                        preferredBlend = preferredBlend,
                        defaultCity = defaultCity
                    )
                )
                savedToast = true
            }
        )
    }
}
