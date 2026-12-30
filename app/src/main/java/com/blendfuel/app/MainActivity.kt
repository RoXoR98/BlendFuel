package com.blendfuel.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.blendfuel.app.data.*
import com.blendfuel.app.ui.components.*
import com.blendfuel.app.ui.screens.FinderScreen
import com.blendfuel.app.ui.screens.HistoryScreen
import com.blendfuel.app.ui.screens.HomeScreen
import com.blendfuel.app.ui.screens.ProfileScreen
import com.blendfuel.app.ui.theme.BlendFuelTheme
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = Repository(applicationContext)
        setContent {
            BlendFuelTheme {
                BlendFuelApp(repository = repository)
            }
        }
    }
}

@Composable
private fun BlendFuelApp(repository: Repository) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var profile by remember { mutableStateOf(repository.loadProfile()) }
    var history by remember { mutableStateOf(repository.loadHistory()) }
    var verifiedPumpIds by remember { mutableStateOf(repository.loadVerifiedPumpIds()) }

    var selectedProvider by remember { mutableStateOf(FuelProvider.INDIANOIL) }
    var priceQuotes by remember { mutableStateOf(PriceService.buildReferenceQuotes(profile.defaultCity)) }
    var isRefreshingPrices by remember { mutableStateOf(false) }
    var prefilledStationName by remember { mutableStateOf<String?>(null) }

    fun refreshPrices() {
        isRefreshingPrices = true
        scope.launch {
            val (latest, _) = PriceService.fetchLatestPrices(profile.defaultCity)
            priceQuotes = latest
            isRefreshingPrices = false
        }
    }

    // Fetch latest fuel prices every time the app boots (or default city changes)
    LaunchedEffect(profile.defaultCity) {
        refreshPrices()
    }

    val tankMemory = remember(history, profile.expectedMileageKmpl, profile.tankCapacityLitres) {
        BlendCalculator.estimateTankMemory(
            entries = history,
            currentOdometerKm = null,
            expectedMileageKmpl = profile.expectedMileageKmpl,
            tankCapacityLitres = profile.tankCapacityLitres
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = c.surfaceCard,
                drawerContentColor = c.textPrimary,
                drawerShape = RoundedCornerShape(topEnd = Radii.sheet, bottomEnd = Radii.sheet),
                modifier = Modifier.width(296.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.systemBars)
                        .padding(Spacing.s2),
                    verticalArrangement = Arrangement.spacedBy(Spacing.s1)
                ) {
                    // Brand header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = Spacing.s1, vertical = Spacing.s1)
                    ) {
                        Icon(
                            imageVector = OutlineIcons.Droplet,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Spacing.s1))
                        Text("BlendFuel", style = t.headline, color = c.textPrimary)
                    }

                    Spacer(modifier = Modifier.height(Spacing.s1))

                    // Rider summary card linking to Profile
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Radii.card))
                            .background(c.surfaceMuted)
                            .border(1.dp, c.border, RoundedCornerShape(Radii.card))
                            .clickable {
                                currentScreen = AppScreen.PROFILE
                                scope.launch { drawerState.close() }
                            }
                            .padding(Spacing.s2),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(c.surfaceCard)
                                .border(1.dp, c.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (profile.photoUri != null) {
                                AsyncImage(
                                    model = profile.photoUri,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = OutlineIcons.User,
                                    contentDescription = null,
                                    tint = c.textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(Spacing.s2))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.riderName.ifBlank { "Set up Profile" },
                                style = t.headline,
                                color = c.textPrimary
                            )
                            Text(
                                text = profile.displayBikeName,
                                style = t.caption,
                                color = c.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Spacing.s2))
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(Spacing.s1))

                    // Sidebar Menu Items: 1st Profile, 2nd History, plus Blend & Stations
                    DrawerRow(
                        label = "Profile",
                        subtitle = "Photo, name & bike",
                        icon = OutlineIcons.User,
                        selected = currentScreen == AppScreen.PROFILE,
                        onClick = {
                            currentScreen = AppScreen.PROFILE
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerRow(
                        label = "History",
                        subtitle = "Fill-ups & mileage ₹/km",
                        icon = OutlineIcons.History,
                        selected = currentScreen == AppScreen.HISTORY,
                        onClick = {
                            currentScreen = AppScreen.HISTORY
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerRow(
                        label = "Blend Calculator",
                        subtitle = "Amount-based split",
                        icon = OutlineIcons.Droplet,
                        selected = currentScreen == AppScreen.HOME,
                        onClick = {
                            currentScreen = AppScreen.HOME
                            scope.launch { drawerState.close() }
                        }
                    )
                    DrawerRow(
                        label = "Station Finder",
                        subtitle = "XP100 & verified pumps",
                        icon = OutlineIcons.MapPin,
                        selected = currentScreen == AppScreen.FINDER,
                        onClick = {
                            currentScreen = AppScreen.FINDER
                            scope.launch { drawerState.close() }
                        }
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "BlendFuel v2.0 · 8 pt Design System",
                        style = t.caption,
                        color = c.textSecondary,
                        modifier = Modifier.padding(horizontal = Spacing.s1)
                    )
                }
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(c.surface)
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Minimal Top Header (1 clear title + top-left sidebar trigger)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.s1, vertical = Spacing.s1),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TouchIconButton(
                        icon = OutlineIcons.Menu,
                        contentDescription = "Open menu",
                        onClick = { scope.launch { drawerState.open() } }
                    )
                    Spacer(modifier = Modifier.width(Spacing.s1))
                    Text(
                        text = currentScreen.title,
                        style = t.title,
                        color = c.textPrimary
                    )
                }

                // Active screen content
                Box(modifier = Modifier.weight(1f)) {
                    when (currentScreen) {
                        AppScreen.HOME -> HomeScreen(
                            selectedProvider = selectedProvider,
                            priceQuotes = priceQuotes,
                            isRefreshingPrices = isRefreshingPrices,
                            tankMemory = tankMemory,
                            prefilledStationName = prefilledStationName,
                            onProviderChange = { selectedProvider = it },
                            onRefreshPrices = { refreshPrices() },
                            onManualPriceUpdate = { provider, e0, e20 ->
                                val updated = priceQuotes.toMutableMap()
                                val current = updated[provider]
                                updated[provider] = FuelPriceQuote(
                                    provider = provider,
                                    e0PricePerLitre = e0,
                                    e20PricePerLitre = e20,
                                    city = current?.city ?: profile.defaultCity,
                                    updatedAtMillis = System.currentTimeMillis(),
                                    source = "Manual"
                                )
                                priceQuotes = updated
                            },
                            onOpenFinder = { currentScreen = AppScreen.FINDER },
                            onSaveFill = { entry ->
                                val next = listOf(entry) + history
                                history = next
                                repository.saveHistory(next)
                            }
                        )

                        AppScreen.HISTORY -> HistoryScreen(
                            entries = history,
                            onDeleteEntry = { id ->
                                val next = history.filterNot { it.id == id }
                                history = next
                                repository.saveHistory(next)
                            }
                        )

                        AppScreen.FINDER -> FinderScreen(
                            verifiedPumpIds = verifiedPumpIds,
                            defaultCity = profile.defaultCity,
                            onToggleVerifiedPump = { id ->
                                val next = verifiedPumpIds.toMutableSet()
                                if (!next.add(id)) next.remove(id)
                                verifiedPumpIds = next
                                repository.saveVerifiedPumpIds(next)
                            },
                            onSelectStationForCalculator = { stationName, provider ->
                                selectedProvider = provider
                                prefilledStationName = stationName
                                currentScreen = AppScreen.HOME
                            }
                        )

                        AppScreen.PROFILE -> ProfileScreen(
                            profile = profile,
                            onSaveProfile = { updated ->
                                profile = updated
                                repository.saveProfile(updated)
                            }
                        )
                    }
                }
            }

            // Floating Liquid Glass Bottom Navigation Pill (floating layer ONLY)
            LiquidGlassSurface(
                cornerRadius = Radii.pill,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = Spacing.s3, vertical = Spacing.s2)
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 56.dp)
                        .padding(horizontal = Spacing.s1),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
                ) {
                    FloatingNavItem(
                        label = "Blend",
                        icon = OutlineIcons.Droplet,
                        selected = currentScreen == AppScreen.HOME,
                        onClick = { currentScreen = AppScreen.HOME }
                    )
                    FloatingNavItem(
                        label = "Stations",
                        icon = OutlineIcons.MapPin,
                        selected = currentScreen == AppScreen.FINDER,
                        onClick = { currentScreen = AppScreen.FINDER }
                    )
                    FloatingNavItem(
                        label = "History",
                        icon = OutlineIcons.History,
                        selected = currentScreen == AppScreen.HISTORY,
                        onClick = { currentScreen = AppScreen.HISTORY }
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerRow(
    label: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(Radii.control))
            .background(if (selected) c.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.s2, vertical = Spacing.s1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) c.accent else c.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(Spacing.s2))
        Column {
            Text(
                text = label,
                style = t.body,
                color = if (selected) c.accent else c.textPrimary
            )
            Text(
                text = subtitle,
                style = t.caption,
                color = c.textSecondary
            )
        }
    }
}

@Composable
private fun FloatingNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Row(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(Radii.pill))
            .background(if (selected) c.accentSoft else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.s2, vertical = Spacing.s1),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) c.accent else c.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        if (selected) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = t.caption,
                color = c.accent
            )
        }
    }
}
