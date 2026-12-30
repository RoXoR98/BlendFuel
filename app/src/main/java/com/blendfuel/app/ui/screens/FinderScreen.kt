package com.blendfuel.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.blendfuel.app.data.FuelProvider
import com.blendfuel.app.data.PumpStation
import com.blendfuel.app.data.StationService
import com.blendfuel.app.ui.components.*
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private enum class StationFilter(val label: String) {
    ALL("All pumps"),
    XP100("XP100 / E0"),
    VERIFIED("Verified")
}

@Composable
fun FinderScreen(
    verifiedPumpIds: Set<String>,
    defaultCity: String,
    onToggleVerifiedPump: (String) -> Unit,
    onSelectStationForCalculator: (stationName: String, provider: FuelProvider) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val c = BlendTheme.colors
    val t = BlendTheme.type

    // Initialize osmdroid configuration once
    remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
        }
        true
    }

    val initialCity = remember(defaultCity) {
        StationService.quickCities.firstOrNull { it.name.equals(defaultCity, ignoreCase = true) }
            ?: StationService.quickCities.first()
    }

    var centerPoint by remember { mutableStateOf(GeoPoint(initialCity.latitude, initialCity.longitude)) }
    var locationLabel by remember { mutableStateOf(initialCity.name) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var stations by remember { mutableStateOf<List<PumpStation>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf(StationFilter.ALL) }
    var selectedStation by remember { mutableStateOf<PumpStation?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    fun loadStationsAt(lat: Double, lng: Double, label: String) {
        centerPoint = GeoPoint(lat, lng)
        locationLabel = label
        isLoading = true
        statusMessage = null
        scope.launch {
            val fetched = StationService.fetchNearbyStations(
                centerLat = lat,
                centerLng = lng,
                radiusMeters = 7000,
                verifiedIds = verifiedPumpIds
            )
            stations = fetched
            isLoading = false
            statusMessage = "${fetched.size} pumps near $label"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        val hasLoc = granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (hasLoc) {
            val gps = getLastKnownLocation(context)
            if (gps != null) {
                loadStationsAt(gps.first, gps.second, "Current location")
            } else {
                statusMessage = "GPS unavailable. Search a city or pick one below."
                loadStationsAt(initialCity.latitude, initialCity.longitude, initialCity.name)
            }
        } else {
            statusMessage = "Location denied. Search your area or pick a city."
            loadStationsAt(initialCity.latitude, initialCity.longitude, initialCity.name)
        }
    }

    // Trigger initial detection or fallback immediately so map ALWAYS renders pins!
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            val gps = getLastKnownLocation(context)
            if (gps != null) {
                loadStationsAt(gps.first, gps.second, "Current location")
            } else {
                loadStationsAt(initialCity.latitude, initialCity.longitude, initialCity.name)
            }
        } else {
            loadStationsAt(initialCity.latitude, initialCity.longitude, initialCity.name)
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // Update verified badges live when toggled
    val syncedStations = remember(stations, verifiedPumpIds) {
        stations.map { s ->
            val v = verifiedPumpIds.contains(s.id)
            s.copy(isUserVerified = v, hasXp100 = s.hasXp100 || v)
        }
    }

    val filteredStations = remember(syncedStations, selectedFilter) {
        when (selectedFilter) {
            StationFilter.ALL -> syncedStations
            StationFilter.XP100 -> syncedStations.filter { it.hasXp100 }
            StationFilter.VERIFIED -> syncedStations.filter { it.isUserVerified }
        }
    }

    fun runSearch() {
        val q = searchQuery.trim()
        if (q.isEmpty()) return
        isLoading = true
        scope.launch {
            val geo = StationService.geocodeLocation(q)
            if (geo != null) {
                selectedStation = null
                loadStationsAt(geo.latitude, geo.longitude, geo.name)
            } else {
                isLoading = false
                statusMessage = "Location not found. Try a city or locality name."
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // FULL-BLEED INTERACTIVE MAP WITH LIVE PINS
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(13.2)
                    controller.setCenter(centerPoint)
                }
            },
            update = { mapView ->
                mapView.controller.animateTo(centerPoint)
                mapView.overlays.clear()

                // User / search center marker
                val centerMarker = Marker(mapView).apply {
                    position = centerPoint
                    title = locationLabel
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    icon = createCircleMarkerDrawable(
                        context = mapView.context,
                        fillHex = 0xFF111318.toInt(),
                        ringHex = 0xFFFFFFFF.toInt(),
                        radiusPx = 18f
                    )
                }
                mapView.overlays.add(centerMarker)

                // Petrol pump markers
                filteredStations.forEach { pump ->
                    val markerColor = when {
                        pump.isUserVerified -> 0xFF059669.toInt() // Verified emerald
                        pump.hasXp100 -> 0xFF2563EB.toInt()       // XP100 Cobalt accent
                        else -> 0xFF525866.toInt()                 // Regular neutral
                    }
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(pump.latitude, pump.longitude)
                        title = pump.name
                        snippet = "${pump.brand} · ${"%.1f".format(pump.distanceKm)} km"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = createCircleMarkerDrawable(
                            context = mapView.context,
                            fillHex = markerColor,
                            ringHex = 0xFFFFFFFF.toInt(),
                            radiusPx = if (pump.hasXp100 || pump.isUserVerified) 24f else 19f
                        )
                        setOnMarkerClickListener { _, _ ->
                            selectedStation = pump
                            true
                        }
                    }
                    mapView.overlays.add(marker)
                }
                mapView.invalidate()
            }
        )

        // FLOATING LIQUID GLASS SEARCH & FILTER BAR (top)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = Spacing.s2, vertical = Spacing.s1),
            verticalArrangement = Arrangement.spacedBy(Spacing.s1)
        ) {
            LiquidGlassSurface(cornerRadius = Radii.card) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(horizontal = Spacing.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = OutlineIcons.Search,
                        contentDescription = null,
                        tint = c.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Spacing.s1))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search area or city...",
                                style = t.body,
                                color = c.textSecondary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = t.body.copy(color = c.textPrimary),
                            singleLine = true,
                            cursorBrush = SolidColor(c.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { runSearch() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = c.accent
                        )
                    } else {
                        TouchIconButton(
                            icon = OutlineIcons.Crosshair,
                            contentDescription = "Use my GPS location",
                            tint = c.accent,
                            onClick = {
                                val gps = getLastKnownLocation(context)
                                if (gps != null) {
                                    selectedStation = null
                                    loadStationsAt(gps.first, gps.second, "Current location")
                                } else {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Filter Pills + Quick Cities row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
            ) {
                StationFilter.entries.forEach { filter ->
                    val active = filter == selectedFilter
                    LiquidGlassSurface(
                        cornerRadius = Radii.pill,
                        modifier = Modifier.clickable { selectedFilter = filter }
                    ) {
                        Box(
                            modifier = Modifier
                                .background(if (active) c.accent else androidx.compose.ui.graphics.Color.Transparent)
                                .padding(horizontal = Spacing.s2, vertical = Spacing.s1)
                        ) {
                            Text(
                                text = filter.label,
                                style = t.caption,
                                color = if (active) c.onAccent else c.textPrimary
                            )
                        }
                    }
                }

                StationService.quickCities.take(4).forEach { city ->
                    LiquidGlassSurface(
                        cornerRadius = Radii.pill,
                        modifier = Modifier.clickable {
                            selectedStation = null
                            loadStationsAt(city.latitude, city.longitude, city.name)
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = Spacing.s2, vertical = Spacing.s1)
                        ) {
                            Text(
                                text = city.name,
                                style = t.caption,
                                color = c.textPrimary
                            )
                        }
                    }
                }
            }

            if (statusMessage != null && selectedStation == null) {
                LiquidGlassSurface(cornerRadius = Radii.pill) {
                    Text(
                        text = statusMessage.orEmpty(),
                        style = t.caption,
                        color = c.textPrimary,
                        modifier = Modifier.padding(horizontal = Spacing.s2, vertical = 6.dp)
                    )
                }
            }
        }

        // FLOATING LIQUID GLASS STATION DETAIL SHEET (when pin tapped)
        AnimatedVisibility(
            visible = selectedStation != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = Spacing.s2)
                .padding(bottom = 92.dp)
        ) {
            val pump = selectedStation?.let { s ->
                val v = verifiedPumpIds.contains(s.id)
                s.copy(isUserVerified = v, hasXp100 = s.hasXp100 || v)
            }
            if (pump != null) {
                LiquidGlassSurface(cornerRadius = Radii.sheet) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Spacing.s2),
                        verticalArrangement = Arrangement.spacedBy(Spacing.s1)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pump.name,
                                    style = t.headline,
                                    color = c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pump.brand} · ${"%.1f".format(pump.distanceKm)} km · ${pump.address}",
                                    style = t.caption,
                                    color = c.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TouchIconButton(
                                icon = OutlineIcons.Close,
                                contentDescription = "Close station details",
                                onClick = { selectedStation = null }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s1)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(Radii.control))
                                    .background(if (pump.hasXp100) c.accentSoft else c.surfaceMuted)
                                    .padding(horizontal = Spacing.s1, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (pump.hasXp100) "XP100 / E0 likely" else "Standard petrol",
                                    style = t.caption,
                                    color = if (pump.hasXp100) c.accent else c.textSecondary
                                )
                            }
                            if (pump.isUserVerified) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(Radii.control))
                                        .background(c.accentSoft)
                                        .padding(horizontal = Spacing.s1, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Verified by you",
                                        style = t.caption,
                                        color = c.accent
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(Radii.control))
                                    .border(
                                        1.dp,
                                        if (pump.isUserVerified) c.accent else c.border,
                                        RoundedCornerShape(Radii.control)
                                    )
                                    .clickable { onToggleVerifiedPump(pump.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = OutlineIcons.CheckCircle,
                                        contentDescription = null,
                                        tint = if (pump.isUserVerified) c.accent else c.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (pump.isUserVerified) "Verified" else "Verify XP100",
                                        style = t.caption,
                                        color = if (pump.isUserVerified) c.accent else c.textPrimary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(Radii.control))
                                    .border(1.dp, c.border, RoundedCornerShape(Radii.control))
                                    .clickable {
                                        val provider = mapBrandToProvider(pump.brand)
                                        onSelectStationForCalculator(pump.name, provider)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Use in blend",
                                    style = t.caption,
                                    color = c.textPrimary
                                )
                            }
                        }

                        PrimaryCtaButton(
                            text = "Navigate in Google Maps",
                            icon = OutlineIcons.Navigation,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val uri = Uri.parse("google.navigation:q=${pump.latitude},${pump.longitude}&mode=d")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                try {
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    val fallback = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://www.google.com/maps/search/?api=1&query=${pump.latitude},${pump.longitude}")
                                    )
                                    context.startActivity(fallback)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun mapBrandToProvider(brand: String): FuelProvider {
    val l = brand.lowercase()
    return when {
        "indian" in l || "iocl" in l -> FuelProvider.INDIANOIL
        "hp" in l || "hindustan" in l -> FuelProvider.HPCL
        "bpcl" in l || "bharat" in l -> FuelProvider.BPCL
        "jio" in l -> FuelProvider.JIO_BP
        "shell" in l -> FuelProvider.SHELL
        else -> FuelProvider.INDIANOIL
    }
}

@SuppressLint("MissingPermission")
private fun getLastKnownLocation(context: Context): Pair<Double, Double>? {
    return try {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        for (p in providers) {
            val loc = lm.getLastKnownLocation(p)
            if (loc != null) return loc.latitude to loc.longitude
        }
        null
    } catch (_: Exception) {
        null
    }
}

private fun createCircleMarkerDrawable(
    context: Context,
    fillHex: Int,
    ringHex: Int,
    radiusPx: Float
): BitmapDrawable {
    val size = ((radiusPx + 6f) * 2).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val center = size / 2f

    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ringHex
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, radiusPx + 4f, ringPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillHex
        style = Paint.Style.FILL
    }
    canvas.drawCircle(center, center, radiusPx, fillPaint)

    return BitmapDrawable(context.resources, bitmap)
}
