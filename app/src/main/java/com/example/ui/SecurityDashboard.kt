package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.BorderStroke
import com.example.data.*
import kotlin.math.*

// Voice Dictation & Speech SDK imports
import kotlinx.coroutines.launch
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.content.Intent
import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityDashboard(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val assessments by viewModel.assessments.collectAsStateWithLifecycle()
    val selectedReport by viewModel.selectedReport.collectAsStateWithLifecycle()
    val encryptionKey by viewModel.encryptionKey.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val syncSuccessEvent by viewModel.syncSuccessEvent.collectAsStateWithLifecycle()
    val mapCenter by viewModel.mapViewportCenter.collectAsStateWithLifecycle()
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val isCachingActive by viewModel.isCachingActive.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val isNetworkOnline by viewModel.isNetworkOnline.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(0) }
    val tabTitles = listOf("INTELLIGENCE MAP", "ENCRYPTED COMM", "RISK PREDICTOR", "AMHARIC AI")

    // Handle sync alerts
    LaunchedEffect(syncSuccessEvent) {
        syncSuccessEvent?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearSyncEvent()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: profile & sector info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFF0061A4)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JS",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Column {
                            Text(
                                text = Localization.translate("OPERATIONAL SECTOR", currentLanguage),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = Localization.translate("Addis Ababa • North-01", currentLanguage),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Right: Encrypted indicator, offline toggle & sync action & theme toggle
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Language Switcher Component
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                .clickable { viewModel.toggleLanguage() }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("language_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = "Switch Language",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (currentLanguage == "EN") "EN" else "አማ",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Unified Global Theme Toggle (high-contrast dark mode vs daytime light mode)
                        IconButton(
                            onClick = { viewModel.toggleTheme() },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("theme_toggle"),
                        ) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = if (isDarkMode) Color(0xFFFFD54F) else Color(0xFF0061A4),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        val unsyncedCount = reports.count { !it.isSynced } + messages.count { !it.isSynced }
                        if (unsyncedCount > 0 && !isOfflineMode) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$unsyncedCount OFFLINE LOGS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // State-managed Offline Mode dynamic toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isOfflineMode) Color(0xFFFFF3E0) else Color(0xFFE8F0FE))
                                .border(1.dp, if (isOfflineMode) Color(0xFFFFB74D) else Color(0xFFADC6FF), RoundedCornerShape(16.dp))
                                .clickable { viewModel.setOfflineMode(!isOfflineMode) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("offline_toggle_header")
                        ) {
                            if (isCachingActive) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(12.dp),
                                    strokeWidth = 1.5.dp,
                                    color = Color(0xFFE65100)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isOfflineMode) Icons.Default.WifiOff else Icons.Default.Wifi,
                                    contentDescription = "Offline Mode Toggle",
                                    tint = if (isOfflineMode) Color(0xFFE65100) else Color(0xFF0061A4),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = if (isCachingActive) "CACHING..." else if (isOfflineMode) "OFFLINE" else "ONLINE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isOfflineMode) Color(0xFFE65100) else Color(0xFF0061A4),
                                fontSize = 9.sp
                            )
                        }

                        // Real-time network sync connectivity status representing device navigator.onLine equivalent
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isNetworkOnline) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                .border(1.dp, if (isNetworkOnline) Color(0xFFA5D6A7) else Color(0xFFEF9A9A), RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .testTag("network_online_status_indicator")
                        ) {
                            Icon(
                                imageVector = if (isNetworkOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                                contentDescription = if (isNetworkOnline) "Network status compiled: Online" else "Network status compiled: Offline",
                                tint = if (isNetworkOnline) Color(0xFF2E7D32) else Color(0xFFC62828),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isNetworkOnline) "ONLINE" else "OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isNetworkOnline) Color(0xFF2E7D32) else Color(0xFFC62828),
                                fontSize = 9.sp
                            )
                        }

                        // Encrypted status pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFE2F1E4))
                                .border(1.dp, Color(0xFFC8E6C9), RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFF2E7D32))
                                )
                                Text(
                                    text = "ENCRYPTED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32),
                                    fontSize = 9.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.triggerSecureSync() },
                            enabled = !isSyncing,
                            modifier = Modifier.size(36.dp).testTag("action_sync")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF0061A4)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = "Sync",
                                    tint = if (unsyncedCount > 0 && !isOfflineMode) Color(0xFF0061A4) else Color(0xFF44474E),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier
                    .border(width = 1.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                    .height(80.dp)
            ) {
                tabTitles.forEachIndexed { index, title ->
                    val selected = activeTab == index
                    val icon = when (index) {
                        0 -> Icons.Default.Map
                        1 -> Icons.Default.Lock
                        2 -> Icons.Default.Analytics
                        else -> Icons.Default.Translate
                    }
                    val labelText = when (index) {
                        0 -> "Analyst"
                        1 -> "Secure"
                        2 -> "Missions"
                        else -> "Assets"
                    }.let { Localization.translate(it, currentLanguage) }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { activeTab = index },
                        icon = { Icon(icon, contentDescription = Localization.translate(title, currentLanguage)) },
                        label = {
                            Text(
                                labelText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = androidx.compose.ui.text.TextStyle(
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001C3B),
                            selectedTextColor = Color(0xFF001C3B),
                            indicatorColor = Color(0xFFD3E4FF),
                            unselectedTextColor = Color(0xFF44474E),
                            unselectedIconColor = Color(0xFF44474E).copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("nav_tab_$index")
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Live sync system loader anim
            AnimatedVisibility(
                visible = isSyncing,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                val localizedReports = remember(reports, currentLanguage) {
                    reports.map { Localization.localizeReport(it, currentLanguage) }
                }
                val localizedMessages = remember(messages, currentLanguage) {
                    messages.map { Localization.localizeMessage(it, currentLanguage) }
                }
                val localizedAssessments = remember(assessments, currentLanguage) {
                    assessments.map { Localization.localizeAssessment(it, currentLanguage) }
                }

                when (activeTab) {
                    0 -> GeospatialMapScreen(
                        viewModel = viewModel,
                        reports = localizedReports,
                        selectedReport = selectedReport?.let { Localization.localizeReport(it, currentLanguage) },
                        mapCenter = mapCenter
                    )
                    1 -> EncryptedCommunicatorScreen(
                        viewModel = viewModel,
                        messages = localizedMessages,
                        encryptionKey = encryptionKey
                    )
                    2 -> PredictiveRiskScreen(
                        viewModel = viewModel,
                        reports = localizedReports,
                        assessments = localizedAssessments
                    )
                    3 -> AmharicTranslatorScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

// ==========================================
// SCREEN 1: GEOSPATIAL MAP SCREEN
// ==========================================
@Composable
fun GeospatialMapScreen(
    viewModel: SecurityViewModel,
    reports: List<GeospatialReport>,
    selectedReport: GeospatialReport?,
    mapCenter: Pair<Double, Double>
) {
    val isOfflineMode by viewModel.isOfflineMode.collectAsStateWithLifecycle()
    val isCachingActive by viewModel.isCachingActive.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

    var targetZoomLevel by remember { mutableStateOf(1.0f) }
    val zoomLevel by animateFloatAsState(
        targetValue = targetZoomLevel,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "map_zoom_level_animation"
    )

    var title by remember { mutableStateOf("") }
    var locationName by remember { mutableStateOf("") }
    var selectedThreat by remember { mutableStateOf("MEDIUM") }
    var description by remember { mutableStateOf("") }

    // Clicked coordinate placeholder
    var clickLat by remember { mutableStateOf(mapCenter.first) }
    var clickLng by remember { mutableStateOf(mapCenter.second) }

    var isAddingReport by remember { mutableStateOf(false) }
    var mapViewType by remember { mutableStateOf("TACTICAL") } // TERRAIN, TACTICAL, HEATMAP

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "INTEGRATED GEOSPATIAL MAP OVERLAY",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF001C3B)
                    )
                    AnimatedVisibility(
                        visible = isOfflineMode,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Surface(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WifiOff,
                                    contentDescription = "Offline Mode Active",
                                    tint = Color(0xFFE65100),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "OFFLINE TACTICAL ARCHITECTURE INSTALLED • Serving critical base layers and cached incident points locally. Pre-loaded coordinate metrics locked.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE65100),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Text(
                        text = "Customize the visual backdrop below to analyze terrain features, target parameters, or density hotspots.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF001D36).copy(alpha = 0.8f),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Material 3 Style Segmented Layer Toggle Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val options = listOf(
                            Triple("TERRAIN", Icons.Default.Terrain, "Terrain"),
                            Triple("TACTICAL", Icons.Default.GpsFixed, "Tactical Grid"),
                            Triple("HEATMAP", Icons.Default.Whatshot, "Heat Map")
                        )
                        options.forEach { (type, icon, label) ->
                            val active = mapViewType == type
                            Button(
                                onClick = {
                                    mapViewType = type
                                    targetZoomLevel = when (type) {
                                        "TERRAIN" -> 1.5f
                                        "HEATMAP" -> 2.2f
                                        else -> 1.0f
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_map_view_type_$type"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = "$label layer selector",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = label.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val mapBgColor by animateColorAsState(
                        targetValue = when (mapViewType) {
                            "TERRAIN" -> Color(0xFF111E15) // Deep topo forest moss
                            "HEATMAP" -> Color(0xFF070B0E) // Obsidian heat map backdrop
                            else -> Color(0xFF0F151B)       // Tactical radar night
                        },
                        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
                        label = "map_bg_color"
                    )

                    // CUSTOM VECTOR INTERACTIVE CANVAS MAP
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                1.5.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                RoundedCornerShape(12.dp)
                            )
                            .background(mapBgColor)
                    ) {
                        CanvasMap(
                            reports = reports,
                            selectedReport = selectedReport,
                            mapCenter = mapCenter,
                            mapViewType = mapViewType,
                            zoomLevel = zoomLevel,
                            onGridTapped = { lat, lng ->
                                clickLat = lat
                                clickLng = lng
                                isAddingReport = true
                            },
                            onNodeTapped = { report ->
                                viewModel.selectReport(report)
                            }
                        )

                        // ZOOM ACTION FLOATING CONTROLS PANEL
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                .padding(4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            IconButton(
                                onClick = { targetZoomLevel = (targetZoomLevel + 0.5f).coerceAtMost(3.0f) },
                                modifier = Modifier.size(32.dp).testTag("btn_zoom_in")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Zoom In",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${"%.1f".format(zoomLevel)}x",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = { targetZoomLevel = (targetZoomLevel - 0.5f).coerceAtLeast(1.0f) },
                                modifier = Modifier.size(32.dp).testTag("btn_zoom_out")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Zoom Out",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Info indicator showing active intelligence layer
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (mapViewType) {
                                    "TERRAIN" -> "LAYER: TOPOGRAPHIC TERRAIN (VECTOR CONT_v4)"
                                    "HEATMAP" -> "LAYER: RISK DENSITY GLOW HEATMAP"
                                    else -> "LAYER: RADAR TACTICAL GRID (AA COORD)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when (mapViewType) {
                                    "TERRAIN" -> Color(0xFF81C784)
                                    "HEATMAP" -> Color(0xFFFF8A65)
                                    else -> Color(0xFF64B5F6)
                                },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Hotspot Coordinate telemetry overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "LAT: %.4f // LNG: %.4f".format(clickLat, clickLng),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // SERVICE WORKER & OFFLINE CACHE INTERCEPTION CONTROLLER
        item {
            val isAutoCaching by viewModel.isAutoCachingPackets.collectAsStateWithLifecycle()
            val cacheStatus by viewModel.cacheStatusText.collectAsStateWithLifecycle()
            val isPreHeating by viewModel.isPreHeatingCaches.collectAsStateWithLifecycle()
            val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).testTag("service_worker_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sync,
                                contentDescription = "Active Interception Engine",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = Localization.translate("ACTIVE INTERCEPTION ENGINE (Service Worker Local Proxy)", currentLanguage).uppercase(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = Localization.translate("Simulated network crawler daemon serving client-side assets & report caches locally.", currentLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Grid details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Status Card
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = Localization.translate("STATUS", currentLanguage),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(if (isPreHeating) Color(0xFFFFB300) else Color(0xFF2E7D32))
                                    )
                                    Text(
                                        text = Localization.translate(cacheStatus, currentLanguage),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPreHeating) Color(0xFFFFB300) else Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }

                        // Size Card
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = Localization.translate("CACHE SIZE", currentLanguage),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "3.44 MB",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Auto Cache toggle and Preheat button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = isAutoCaching,
                                onCheckedChange = { viewModel.setAutoCachingPackets(it) },
                                modifier = Modifier.size(24.dp).testTag("service_worker_autocache_chk")
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = Localization.translate("AUTO-CACHE TACTICAL PACKETS", currentLanguage),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { viewModel.preheatAllCaches() },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(36.dp).testTag("service_worker_preheat_btn"),
                            enabled = !isPreHeating
                        ) {
                            if (isPreHeating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Cached,
                                    contentDescription = "Preheat",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = Localization.translate("PRE-HEAT OFFLINE DATA", currentLanguage),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Cache registry listings
                    Text(
                        text = Localization.translate("CACHED ASSETS REGISTRY", currentLanguage).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Cached patterns list
                    val registries = listOf(
                        "Map tiles (Addis Ababa Sector-01 Vector Data)" to "1.42 MB",
                        "Topographical Elev. Curves Map Layer" to "840 KB",
                        "Geopolitical Threat Heatmap Matrices" to "1.12 MB",
                        "Report Blueprints & XML Templates" to "12 KB"
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        registries.forEach { (asset, size) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Cached",
                                        tint = Color(0xFF2E7D32),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = Localization.translate(asset, currentLanguage),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = size,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected incident briefing panel
        if (selectedReport != null) {
            item {
                AnimatedVisibility(visible = true) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ThreatLevelBadge(threatLevel = selectedReport.threatLevel)
                                    Text(
                                        text = selectedReport.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth(0.7f)
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.selectReport(null) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Unselect",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("LOCATION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(selectedReport.locationName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("COORDINATES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("%.4f, %.4f".format(selectedReport.latitude, selectedReport.longitude), style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("BRIEF ASSESSMENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                selectedReport.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                modifier = Modifier.padding(top = 2.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedReport.isSynced) Icons.Default.CheckCircle else Icons.Default.History,
                                        contentDescription = "Sync state",
                                        tint = if (selectedReport.isSynced) Color.Green else Color(0xFFFFB300),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (selectedReport.isSynced) "HQ TELEMETRY SYNCED" else "OFFLINE LOCAL CACHE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedReport.isSynced) Color.Green else Color(0xFFFFB300),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                TextButton(
                                    onClick = { viewModel.deleteTacticalReport(selectedReport) },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.testTag("delete_report")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete report", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PURGE LOG")
                                }
                            }
                        }
                    }
                }
            }
        }

        // New Incident Report reporting module
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "NEW GEOSPATIAL INCIDENT REPORT",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selected coordinates: [LAT: %.4f // LNG: %.4f]".format(clickLat, clickLng),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // CACHED OFFLINE REPORT BLUEPRINTS SELECTOR
                    Text(
                        text = Localization.translate("USE CACHED REPORT TEMPLATE", currentLanguage).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ReportTemplates.templates.forEach { template ->
                            val isSelected = title == template.title
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        title = template.title
                                        locationName = template.locationName
                                        selectedThreat = template.threatLevel
                                        description = template.description
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .testTag("template_chip_${template.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (template.id) {
                                        1 -> "Logistics"
                                        2 -> "Cyber"
                                        3 -> "Outpost"
                                        else -> "SCADA"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Report Title / Event Indicator") },
                        modifier = Modifier.fillMaxWidth().testTag("report_title"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = locationName,
                            onValueChange = { locationName = it },
                            label = { Text("Operational Sector Name") },
                            modifier = Modifier.weight(1f).testTag("report_sector"),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            singleLine = true
                        )

                        // Threat selection spinner approximation
                        var expanded by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.weight(0.8f).padding(top = 4.dp)) {
                            OutlinedButton(
                                onClick = { expanded = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    selectedThreat,
                                    color = when (selectedThreat) {
                                        "CRITICAL" -> Color.Red
                                        "HIGH" -> Color(0xFFFF6F00)
                                        "MEDIUM" -> Color(0xFFFFB300)
                                        else -> Color.Green
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                listOf("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { threat ->
                                    DropdownMenuItem(
                                        text = { Text(threat, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            selectedThreat = threat
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Threat Assessment & Mission Impact Brief") },
                        modifier = Modifier.fillMaxWidth().testTag("report_desc"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        minLines = 2,
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank() && locationName.isNotBlank() && description.isNotBlank()) {
                                viewModel.createGeospatialReport(
                                    title = title,
                                    threatLevel = selectedThreat,
                                    locationName = locationName,
                                    latitude = clickLat,
                                    longitude = clickLng,
                                    description = description
                                )
                                // Reset fields securely
                                title = ""
                                locationName = ""
                                description = ""
                                isAddingReport = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_save_report"),
                        enabled = title.isNotBlank() && locationName.isNotBlank() && description.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LOG SECURE INCIDENT LOG")
                    }
                }
            }
        }
    }
}

// Custom interactive Canvas drawing engine for geospatial reporting with dynamic map types
@Composable
fun CanvasMap(
    reports: List<GeospatialReport>,
    selectedReport: GeospatialReport?,
    mapCenter: Pair<Double, Double>,
    mapViewType: String = "TACTICAL",
    zoomLevel: Float = 1.0f,
    onGridTapped: (latitude: Double, longitude: Double) -> Unit,
    onNodeTapped: (GeospatialReport) -> Unit
) {
    // Dynamic coordinate-to-screen scaling math
    val centerLat = mapCenter.first
    val centerLng = mapCenter.second
    val latDegreesSpan = 0.2 / zoomLevel.toDouble()
    val lngDegreesSpan = 0.2 / zoomLevel.toDouble()

    // Smooth layer transition animations
    val terrainAlpha by animateFloatAsState(
        targetValue = if (mapViewType == "TERRAIN") 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "terrain_alpha"
    )
    val heatmapAlpha by animateFloatAsState(
        targetValue = if (mapViewType == "HEATMAP") 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "heatmap_alpha"
    )
    val tacticalAlpha by animateFloatAsState(
        targetValue = if (mapViewType == "TACTICAL") 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "tactical_alpha"
    )

    // Animated scan sweep helper
    val infiniteTransition = rememberInfiniteTransition(label = "map_radar_sweep")
    val radarSweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_sweep_angle"
    )

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(reports, selectedReport) {
                detectTapGestures { offset ->
                    // Reverse translation from pixel to LAT/LNG
                    val widthPxl = size.width.toFloat()
                    val heightPxl = size.height.toFloat()

                    val fractionX = offset.x / widthPxl
                    val fractionY = offset.y / heightPxl

                    val tappedLng = centerLng - (lngDegreesSpan / 2.0) + (fractionX * lngDegreesSpan)
                    val tappedLat = centerLat + (latDegreesSpan / 2.0) - (fractionY * latDegreesSpan)

                    // Find if taped near of any report node
                    val clickedNode = reports.firstOrNull { r ->
                        val nodeX = widthPxl * ((r.longitude - (centerLng - lngDegreesSpan / 2.0)) / lngDegreesSpan).toFloat()
                        val nodeY = heightPxl * (((centerLat + latDegreesSpan / 2.0) - r.latitude) / latDegreesSpan).toFloat()
                        val distance = sqrt((offset.x - nodeX).pow(2) + (offset.y - nodeY).pow(2))
                        distance < 24f // Node radius threshold
                    }

                    if (clickedNode != null) {
                        onNodeTapped(clickedNode)
                    } else {
                        onGridTapped(tappedLat, tappedLng)
                    }
                }
            }
    ) {
        val w = size.width
        val h = size.height

        // 1. --- TERRAIN OVERLAY DRAWINGS ---
        if (terrainAlpha > 0.01f) {
            val contourColor = Color(0xFF2E4E36).copy(alpha = terrainAlpha)
            val contourAccentColor = Color(0xFF426E4D).copy(alpha = terrainAlpha)

            // Topographical organic elevations curves
            val path1 = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.25f)
                quadraticTo(w * 0.35f, h * 0.1f, w * 0.7f, h * 0.4f)
                quadraticTo(w * 0.85f, h * 0.55f, w, h * 0.35f)
            }
            drawPath(path = path1, color = contourColor, style = Stroke(width = 1.2f))

            val path2 = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, h * 0.65f)
                cubicTo(w * 0.25f, h * 0.8f, w * 0.65f, h * 0.5f, w, h * 0.75f)
            }
            drawPath(path = path2, color = contourAccentColor, style = Stroke(width = 1.5f))

            // Winding teal/blue river route through sector
            val riverPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(w * 0.15f, 0f)
                cubicTo(w * 0.25f, h * 0.4f, w * 0.45f, h * 0.45f, w * 0.55f, h * 0.8f)
                quadraticTo(w * 0.6f, h * 0.95f, w * 0.85f, h)
            }
            drawPath(
                path = riverPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF00E5FF).copy(alpha = 0.5f * terrainAlpha),
                        Color(0xFF00B0FF).copy(alpha = 0.5f * terrainAlpha)
                    )
                ),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // Mountain peak markers matching Addis/Entoto sector ranges
            val peaks = listOf(
                Offset(w * 0.22f, h * 0.35f) to "MT. ENTO_P1",
                Offset(w * 0.75f, h * 0.62f) to "MT. YERE_P2"
            )

            peaks.forEach { (peak, _) ->
                val triangle = androidx.compose.ui.graphics.Path().apply {
                    moveTo(peak.x, peak.y - 8f)
                    lineTo(peak.x - 7f, peak.y + 6f)
                    lineTo(peak.x + 7f, peak.y + 6f)
                    close()
                }
                drawPath(path = triangle, color = Color(0xFFFFD54F).copy(alpha = terrainAlpha))
                drawCircle(color = Color(0xFFFFD54F).copy(alpha = 0.2f * terrainAlpha), center = peak, radius = 12f)
            }
        }

        // 2. --- HEAT MAP VIEW DRAWINGS ---
        if (heatmapAlpha > 0.01f) {
            val densityGridColor = Color(0xFF1E293B).copy(alpha = 0.4f * heatmapAlpha)
            val gridSpacing = 40f
            
            var cx = 0f
            while (cx < w) {
                drawLine(color = densityGridColor, start = Offset(cx, 0f), end = Offset(cx, h), strokeWidth = 0.5f)
                cx += gridSpacing
            }
            var cy = 0f
            while (cy < h) {
                drawLine(color = densityGridColor, start = Offset(0f, cy), end = Offset(w, cy), strokeWidth = 0.5f)
                cy += gridSpacing
            }

            // Draw overlapping radial density glow clusters at incident coordinates
            reports.forEach { r ->
                val x = w * ((r.longitude - (centerLng - lngDegreesSpan / 2.0)) / lngDegreesSpan).toFloat()
                val y = h * (((centerLat + latDegreesSpan / 2.0) - r.latitude) / latDegreesSpan).toFloat()

                if (x in 0f..w && y in 0f..h) {
                    val heatColor = when (r.threatLevel.uppercase()) {
                        "CRITICAL" -> Color(0xFFEF5350)
                        "HIGH" -> Color(0xFFFF7043)
                        "MEDIUM" -> Color(0xFFFFCA28)
                        else -> Color(0xFF66BB6A)
                    }

                    // Multi-tiered blurred circles for high-quality glow blending
                    val clusterGlow = Brush.radialGradient(
                        colors = listOf(
                            heatColor.copy(alpha = 0.42f * heatmapAlpha),
                            heatColor.copy(alpha = 0.15f * heatmapAlpha),
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = 80f
                    )
                    drawCircle(brush = clusterGlow, center = Offset(x, y), radius = 80f)

                    val coreGlow = Brush.radialGradient(
                        colors = listOf(
                            heatColor.copy(alpha = 0.6f * heatmapAlpha),
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = 35f
                    )
                    drawCircle(brush = coreGlow, center = Offset(x, y), radius = 35f)
                }
            }
        }

        // 3. --- TACTICAL RADAR GRID VIEW DRAWINGS (DEFAULT) ---
        if (tacticalAlpha > 0.01f) {
            val gridLinesX = 8
            val gridLinesY = 6
            val gridColor = Color(0xFF192530).copy(alpha = tacticalAlpha)
            val gridAccentColor = Color(0xFF2C3E50).copy(alpha = tacticalAlpha)

            for (i in 1 until gridLinesX) {
                val x = w * (i.toFloat() / gridLinesX)
                drawLine(
                    color = if (i == gridLinesX / 2) gridAccentColor else gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = if (i == gridLinesX / 2) 1.5f else 0.8f
                )
            }
            for (i in 1 until gridLinesY) {
                val y = h * (i.toFloat() / gridLinesY)
                drawLine(
                    color = if (i == gridLinesY / 2) gridAccentColor else gridColor,
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = if (i == gridLinesY / 2) 1.5f else 0.8f
                )
            }

            // Radar topographical coordinates
            drawCircle(
                color = Color(0xFF00FF66).copy(alpha = 0.05f * tacticalAlpha),
                center = Offset(w / 2, h / 2),
                radius = min(w, h) * 0.4f,
                style = Stroke(width = 1f)
            )
            drawCircle(
                color = Color(0xFF00FF66).copy(alpha = 0.02f * tacticalAlpha),
                center = Offset(w / 2, h / 2),
                radius = min(w, h) * 0.2f,
                style = Stroke(width = 1f)
            )

            // Radar Sweep Line
            val sweepRad = radarSweepAngle * PI / 180.0
            val lineEnd = Offset(
                x = (w / 2) + cos(sweepRad).toFloat() * w,
                y = (h / 2) + sin(sweepRad).toFloat() * h
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF00FF66).copy(alpha = 0.4f * tacticalAlpha),
                        Color.Transparent
                    ),
                    start = Offset(w / 2, h / 2),
                    end = lineEnd
                ),
                start = Offset(w / 2, h / 2),
                end = lineEnd,
                strokeWidth = 2.5f,
                cap = StrokeCap.Round
            )
        }

        // Plot Incident Nodes (rendered above map layers to locate target events)
        reports.forEach { report ->
            // Map lat/lng coordinates to Canvas pixels
            val x = w * ((report.longitude - (centerLng - lngDegreesSpan / 2.0)) / lngDegreesSpan).toFloat()
            val y = h * (((centerLat + latDegreesSpan / 2.0) - report.latitude) / latDegreesSpan).toFloat()

            // Skip offscreen nodes gracefully
            if (x in 0f..w && y in 0f..h) {
                val nodeColor = when (report.threatLevel) {
                    "CRITICAL" -> Color.Red
                    "HIGH" -> Color(0xFFFF6F00)
                    "MEDIUM" -> Color(0xFFFFB300)
                    else -> Color.Green
                }

                // Check selection status to draw pulse halo
                val isSelected = selectedReport?.id == report.id
                if (isSelected) {
                    drawCircle(
                        color = nodeColor.copy(alpha = 0.25f),
                        center = Offset(x, y),
                        radius = 22f
                    )
                    drawCircle(
                        color = nodeColor.copy(alpha = 0.5f),
                        center = Offset(x, y),
                        radius = 14f,
                        style = Stroke(width = 2f)
                    )
                } else {
                    drawCircle(
                        color = nodeColor.copy(alpha = 0.15f),
                        center = Offset(x, y),
                        radius = 15f
                    )
                }

                // Draw solid primary core node
                drawCircle(
                    color = nodeColor,
                    center = Offset(x, y),
                    radius = 7f
                )

                // Optional crosshairs on selected node to emphasize high precision
                if (isSelected) {
                    drawLine(color = nodeColor, start = Offset(x - 25, y), end = Offset(x + 25, y), strokeWidth = 1f)
                    drawLine(color = nodeColor, start = Offset(x, y - 25), end = Offset(x, y + 25), strokeWidth = 1f)
                }
            }
        }

        // Plot Adaptive Tactical Labels & Icons based on Current Zoom Level
        val indicators = listOf(
            Triple("ADDIS ABABA CENTER HUB", Pair(9.0300, 38.7400), Pair(1.0f, "HUB")),
            Triple("BOLE AIRFIELD GATE OUTPOST", Pair(9.0178, 38.7997), Pair(1.0f, "HUB")),
            Triple("MT. ENTOTO TACTICAL RADAR", Pair(9.0790, 38.7210), Pair(1.0f, "FORT")),
            
            // Tier 2: Sector details visible at zoom level >= 1.5x
            Triple("EAST PATROL SECURITY CORRIDOR", Pair(9.0295, 38.7890), Pair(1.5f, "FORT")),
            Triple("WEST END LOGISTICS JUNCTION", Pair(9.0120, 38.7150), Pair(1.5f, "HUB")),
            Triple("NORTHERN ESCARP SHIELD outpost", Pair(9.0550, 38.7180), Pair(1.5f, "FORT")),
            
            // Tier 3: Tactical stations visible at zoom level >= 2.0x
            Triple("RADAR STATION S-7 SECURE", Pair(9.0415, 38.7562), Pair(2.0f, "RADAR")),
            Triple("SATELLITE DOWNLINK BEACON G3", Pair(9.0280, 38.8150), Pair(2.0f, "RADAR")),
            Triple("EAST COMP WATER RESERVOIR GRID", Pair(9.0510, 38.8350), Pair(2.0f, "HUB")),
            
            // Tier 4: Fine close-up trackers visible at zoom level >= 2.5x
            Triple("MICROWAVE BEACON SECURE AXION-2", Pair(9.0340, 38.7305), Pair(2.5f, "RADAR")),
            Triple("FUEL STORAGE CLASSIFIED DEPOT", Pair(9.0680, 38.7915), Pair(2.5f, "HUB"))
        )

        indicators.forEach { (label, coords, config) ->
            val minZoom = config.first
            val type = config.second
            
            if (zoomLevel >= minZoom) {
                // Project coordinates
                val indX = (w * ((coords.second - (centerLng - lngDegreesSpan / 2.0)) / lngDegreesSpan)).toFloat()
                val indY = (h * (((centerLat + latDegreesSpan / 2.0) - coords.first) / latDegreesSpan)).toFloat()
                
                if (indX in 0f..w && indY in 0f..h) {
                    val glyphColor = when (type) {
                        "HUB" -> Color(0xFF00FF66).copy(alpha = 0.55f)
                        "FORT" -> Color(0xFFFFB300).copy(alpha = 0.55f)
                        else -> Color(0xFF00E5FF).copy(alpha = 0.55f)
                    }
                    
                    // Draw mini high precision geometric framework for indicators
                    when (type) {
                        "HUB" -> {
                            drawRect(
                                color = glyphColor,
                                topLeft = Offset(indX - 4f, indY - 4f),
                                size = androidx.compose.ui.geometry.Size(8f, 8f),
                                style = Stroke(width = 1f)
                            )
                        }
                        "FORT" -> {
                            drawCircle(
                                color = glyphColor,
                                center = Offset(indX, indY),
                                radius = 4f,
                                style = Stroke(width = 1f)
                            )
                        }
                        else -> {
                            // Crosshairs
                            drawLine(color = glyphColor, start = Offset(indX - 5f, indY), end = Offset(indX + 5f, indY), strokeWidth = 0.8f)
                            drawLine(color = glyphColor, start = Offset(indX, indY - 5f), end = Offset(indX, indY + 5f), strokeWidth = 0.8f)
                        }
                    }
                    
                    // Draw monospaced small label in native canvas
                    drawIntoCanvas { canvas ->
                        val textPaint = android.graphics.Paint().apply {
                            color = when (type) {
                                "HUB" -> 0xFF00FF66.toInt()
                                "FORT" -> 0xFFFFB300.toInt()
                                else -> 0xFF00E5FF.toInt()
                            }
                            textSize = 16f
                            typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
                            isAntiAlias = true
                            alpha = 180
                        }
                        canvas.nativeCanvas.drawText(label, indX + 8f, indY + 4f, textPaint)
                    }
                }
            }
        }
    }
}

@Composable
fun ThreatLevelBadge(threatLevel: String) {
    val color = when (threatLevel.uppercase()) {
        "CRITICAL" -> Color.Red
        "HIGH" -> Color(0xFFFF6F00)
        "MEDIUM" -> Color(0xFFFFB300)
        else -> Color.Green
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Text(
            text = threatLevel,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

// ==========================================
// SCREEN 2: ENCRYPTED COMMUNICATOR
// ==========================================
@Composable
fun EncryptedCommunicatorScreen(
    viewModel: SecurityViewModel,
    messages: List<FieldMessage>,
    encryptionKey: String
) {
    var rawText by remember { mutableStateOf("") }
    var keyVisible by remember { mutableStateOf(false) }

    // State management for Voice-to-Text & Translation Dictation
    var isVoiceDialogOpen by remember { mutableStateOf(false) }
    var voiceInputText by remember { mutableStateOf("") }
    var selectedTargetLanguage by remember { mutableStateOf("AMHARIC") } // AMHARIC, ENGLISH, RAW
    var isRecordingAudio by remember { mutableStateOf(false) }
    var voiceTranslationStatus by remember { mutableStateOf("READY") } // READY, RECORDING, TRANSLATING, ERROR
    var statusMessage by remember { mutableStateOf("Ready for operational voice dictation.") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Create the SpeechRecognizer on the main thread safely
    val speechRecognizer = remember {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                speechRecognizer?.destroy()
            } catch (e: Exception) {
                // Ignore silent failure
            }
        }
    }

    // Dynamic Permission & Dictation launch controller
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRecordingAudio = true
            voiceInputText = ""
            voiceTranslationStatus = "RECORDING"
            statusMessage = "Microphone interface linked. Initializing decoder..."
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Report mission update now...")
            }
            try {
                speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        statusMessage = "Microphone active. System listening..."
                    }
                    override fun onBeginningOfSpeech() {
                        statusMessage = "Capturing voice signals..."
                    }
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        isRecordingAudio = false
                        statusMessage = "Voice carrier ended. Processing..."
                    }
                    override fun onError(error: Int) {
                        isRecordingAudio = false
                        voiceTranslationStatus = "ERROR"
                        statusMessage = when (error) {
                            SpeechRecognizer.ERROR_AUDIO -> "Hardware audio failure."
                            SpeechRecognizer.ERROR_CLIENT -> "SST client binding error."
                            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permission error."
                            SpeechRecognizer.ERROR_NETWORK -> "Network carrier timeout."
                            SpeechRecognizer.ERROR_NO_MATCH -> "No vocal patterns matched. Tap button or try presets."
                            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Transcriber hardware busy."
                            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech segments captured (Timeout)."
                            else -> "Hardware mic offline."
                        }
                    }
                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            voiceInputText = matches[0]
                            voiceTranslationStatus = "READY"
                            statusMessage = "Signal successfully transcribed."
                        } else {
                            voiceTranslationStatus = "READY"
                            statusMessage = "Carrier resolved empty."
                        }
                    }
                    override fun onPartialResults(partialResults: Bundle?) {
                        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            voiceInputText = matches[0]
                        }
                    }
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                speechRecognizer?.startListening(intent)
            } catch (e: Exception) {
                isRecordingAudio = false
                voiceTranslationStatus = "ERROR"
                statusMessage = "SST failure: ${e.localizedMessage}"
            }
        } else {
            voiceTranslationStatus = "ERROR"
            statusMessage = "RECORD_AUDIO Permission rejected by terminal analyst."
        }
    }

    val presetTacticalSpeech = listOf(
        "Observation: Ground patrol units detected Western borders shift.",
        "Operational server segments blocked cyber security incident report.",
        "Critical congestion: Overland supply convoy delayed at boundary checkpoint.",
        "Operational sector North-01 checks complete: Terminal status green."
    )

    // Voice Dictation AlertDialog Overlay
    if (isVoiceDialogOpen) {
        Dialog(
            onDismissRequest = {
                if (voiceTranslationStatus != "TRANSLATING") {
                    isVoiceDialogOpen = false
                    try { speechRecognizer?.stopListening() } catch(e: Exception) {}
                    isRecordingAudio = false
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF1E1F22), // Deep tactical slate background
                border = BorderStroke(1.dp, Color(0xFF44474E))
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Title Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Mic Icon",
                                tint = if (isRecordingAudio) Color(0xFFFF5252) else Color(0xFF5393FF),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "TACTICAL VOICE DICTATION",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        
                        IconButton(
                            onClick = {
                                isVoiceDialogOpen = false
                                try { speechRecognizer?.stopListening() } catch(e: Exception) {}
                                isRecordingAudio = false
                            },
                            enabled = voiceTranslationStatus != "TRANSLATING"
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.LightGray)
                        }
                    }

                    Divider(color = Color(0xFF44474E))

                    // Audio Recording Action Panel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF2A2B2F))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bouncing/Pulse circle button
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(
                                    if (isRecordingAudio) Color(0xFFFF5252) else Color(0xFF0061A4)
                                )
                                .clickable {
                                    if (isRecordingAudio) {
                                        try {
                                            speechRecognizer?.stopListening()
                                        } catch (e: Exception) {}
                                        isRecordingAudio = false
                                        voiceTranslationStatus = "READY"
                                        statusMessage = "Voice transmission stopped manually."
                                    } else {
                                        // Request permission and start recording
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPermission) {
                                            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        } else {
                                            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                }
                                .testTag("btn_toggle_recording"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Record Toggle Button",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRecordingAudio) "TRANSMITTING SONIC STREAM..." else "TAP MIC TO DICATE OPERATIONAL UPDATES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isRecordingAudio) Color(0xFFFF5252) else Color(0xFF9EA3AF)
                            )
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    // Transcription Output Field
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "TRANSCRIBED TARGET STATEMENT (EDITABLE)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9EA3AF)
                        )
                        OutlinedTextField(
                            value = voiceInputText,
                            onValueChange = { voiceInputText = it },
                            placeholder = { Text("Speak into mic or type to edit field transcripts...", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .testTag("voice_to_text_input_editor"),
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF5393FF),
                                unfocusedBorderColor = Color(0xFF44474E),
                                focusedContainerColor = Color(0xFF141517),
                                unfocusedContainerColor = Color(0xFF141517)
                            ),
                            maxLines = 3
                        )
                    }

                    // Target Language Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "AUTOMATIC CRYPTO TRANSLATION LANGUAGE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9EA3AF)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("AMHARIC", "የአማርኛ - AMHARIC", "🌐"),
                                Triple("ENGLISH", "ENGLISH", "🇺🇸"),
                                Triple("RAW", "ORIGINAL VOICE RAW", "📝")
                            ).forEach { item ->
                                val lang = item.first
                                val label = item.second
                                val icon = item.third
                                val selected = selectedTargetLanguage == lang
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedTargetLanguage = lang }
                                        .testTag("lang_select_$lang"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) Color(0xFF00335C) else Color(0xFF2A2B2F),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (selected) Color(0xFF5393FF) else Color(0xFF44474E)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(text = icon, fontSize = 20.sp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else Color(0xFFBEC2CE),
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick-Test Tactical Presets (Crucial for test injection / headless emulation)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "SIMULATED FIELD DICTATION SOUNDBITES (TAP TO TEST)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF9EA3AF)
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presetTacticalSpeech.forEachIndexed { i, preset ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            voiceInputText = preset
                                            voiceTranslationStatus = "READY"
                                            statusMessage = "Injected pre-recorded tactical audio."
                                        }
                                        .testTag("soundbite_preset_$i"),
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF252629),
                                    border = BorderStroke(1.dp, Color(0xFF323438))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = "Audio Play",
                                            tint = Color(0xFF5393FF),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = preset,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Dialog Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                isVoiceDialogOpen = false
                                isRecordingAudio = false
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.LightGray
                            ),
                            border = BorderStroke(1.dp, Color(0xFF44474E)),
                            enabled = voiceTranslationStatus != "TRANSLATING"
                        ) {
                            Text("ABORT DISPATCH")
                        }

                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    voiceTranslationStatus = "TRANSLATING"
                                    statusMessage = "Securing link and encrypting payload..."
                                    
                                    try {
                                        val postText = if (selectedTargetLanguage == "AMHARIC") {
                                            viewModel.translateDirect(voiceInputText, "TO_AMHARIC")
                                        } else if (selectedTargetLanguage == "ENGLISH") {
                                            viewModel.translateDirect(voiceInputText, "TO_ENGLISH")
                                        } else {
                                            voiceInputText
                                        }
                                        
                                        if (postText.isNotBlank()) {
                                            viewModel.sendEncryptedMessage("FIELD_ANALYST", postText)
                                        }
                                        isVoiceDialogOpen = false
                                        voiceInputText = ""
                                    } catch (e: Exception) {
                                        voiceTranslationStatus = "ERROR"
                                        statusMessage = "Dispatch translation exception: ${e.localizedMessage}"
                                    } finally {
                                        voiceTranslationStatus = "READY"
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("btn_post_voice_update"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0061A4),
                                contentColor = Color.White
                            ),
                            enabled = voiceInputText.isNotBlank() && voiceTranslationStatus != "TRANSLATING"
                        ) {
                            if (voiceTranslationStatus == "TRANSLATING") {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Text("TRANSLATING...", style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(16.dp))
                                    Text("ENCRYPT & SEND CHAT")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Warning Banner
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2E3036)
            ),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            border = BorderStroke(1.dp, Color(0xFF44474E))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Lock",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "MIL-GRADE CRYPTO COMM CHANNEL\nMessages are encrypted client-side using industry-proven AES CBC 256-bit protocols. Only devices holding matching tactical key variables can decode payloads.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Encryption Key Field Configuration
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = encryptionKey,
                    onValueChange = { viewModel.setEncryptionKey(it) },
                    label = { Text("AES-256 Symmetric Cipher Key") },
                    singleLine = true,
                    visualTransformation = if (keyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { keyVisible = !keyVisible }) {
                            Icon(
                                imageVector = if (keyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle key"
                            )
                        }
                    },
                    modifier = Modifier.weight(1f).testTag("cipher_key_input"),
                    textStyle = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Live Chat Logs list
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, Color(0xFFC4C6D0), RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp)),
            color = Color.White
        ) {
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Empty Lock",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "NO ENCRYPTED TRANSCRIPTS CACHED",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Text(
                            "Log an encrypted field upload to begin communication.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        val decrypted = viewModel.decryptMessage(message)
                        val isDecryptionSuccessful = !decrypted.contains("DECRYPT_FAILURE")

                        ChatBubble(
                            message = message,
                            decryptedText = decrypted,
                            isSecure = isDecryptionSuccessful
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message Compose Controls
        Row(
            modifier = Modifier.fillMaxWidth().testTag("msg_composer"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { isVoiceDialogOpen = true },
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF2E3036))
                    .testTag("btn_mic_dictate"),
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Voice Dictation",
                    tint = Color.White
                )
            }

            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = { Text("Compose secure field update...") },
                modifier = Modifier.weight(1f).testTag("field_update_input"),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                textStyle = MaterialTheme.typography.bodyMedium,
                singleLine = true
            )

            Button(
                onClick = {
                    if (rawText.isNotBlank()) {
                        viewModel.sendEncryptedMessage("FIELD_ANALYST", rawText)
                        rawText = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(56.dp)
                    .testTag("btn_encrypt_send"),
                enabled = rawText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Sends message"
                )
            }
        }
    }
}

@Composable
fun ChatBubble(
    message: FieldMessage,
    decryptedText: String,
    isSecure: Boolean
) {
    val isAnalyst = message.sender == "FIELD_ANALYST"
    val cardColor = if (isAnalyst) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
    }

    val bubbleAlignment = if (isAnalyst) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = bubbleAlignment
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAnalyst) "FIELD_AGENT [MD-9]" else "COMMAND_CENTRAL [HQ]",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (message.isSynced) Color.Green else Color(0xFFFFB300))
            )
            Text(
                text = if (message.isSynced) "SECURE SYNCED" else "OFFLINE LOCAL",
                style = MaterialTheme.typography.labelSmall,
                color = if (message.isSynced) Color.Green else Color(0xFFFFB300),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isAnalyst) 12.dp else 0.dp,
                bottomEnd = if (isAnalyst) 0.dp else 12.dp
            ),
            modifier = Modifier.fillMaxWidth(0.85f),
            border = BorderStroke(
                width = 1.dp,
                color = if (isSecure) Color.Transparent else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Ciphertext visual hex block
                Text(
                    text = "CIPHER: ${message.encryptedPayload.take(28)}... [HEX-256]",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Plaintext decryption box
                Text(
                    text = decryptedText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSecure) FontWeight.Normal else FontWeight.Bold,
                    color = if (isSecure) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// ==========================================
// SCREEN 3: PREDICTIVE RISK MODELING
// ==========================================
@Composable
fun PredictiveRiskScreen(
    viewModel: SecurityViewModel,
    reports: List<GeospatialReport>,
    assessments: List<SecurityAssessment>
) {
    var operationalZone by remember { mutableStateOf("Addis Ababa Corridor Central") }
    val isPredicting by viewModel.isPredicting.collectAsStateWithLifecycle()
    val predictionOutput by viewModel.predictionOutput.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    // --- PDF Export States ---
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var generatedPdfFile by remember { mutableStateOf<java.io.File?>(null) }
    var showPdfSuccessDialog by remember { mutableStateOf(false) }

    // --- Interactive Chart Customization States ---
    var selectedChartType by remember { mutableStateOf("DONUT") } // DONUT, BAR, TREND
    var dataDimension by remember { mutableStateOf("COUNT") } // COUNT, WEIGHT
    var selectedSegmentIndex by remember { mutableStateOf(-1) } // index to highlight on tap

    // --- Geopolitical Heatmap States ---
    var heatmapColorScheme by remember { mutableStateOf("THERMAL") } // THERMAL, CYBER, FOREST
    var gridResolution by remember { mutableStateOf("STANDARD") } // STANDARD, HIGH_DEF
    var selectedGridX by remember { mutableStateOf(-1) }
    var selectedGridY by remember { mutableStateOf(-1) }

    // --- Policy Response Simulator States ---
    var patrolCoverageSlider by remember { mutableStateOf(0.6f) }
    var sensorIntegrationSlider by remember { mutableStateOf(0.4f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI PREDICTIVE THREAT MODELING",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Select an operational theater and query local indicators. Our AI predictive models synthesize localized telemetry inputs to calculate risk indices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = operationalZone,
                        onValueChange = { operationalZone = it },
                        label = { Text("Target Operational Zone") },
                        modifier = Modifier.fillMaxWidth().testTag("prediction_zone_input"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.runPredictiveAssessment(operationalZone) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_trigger_prediction"),
                        enabled = !isPredicting && operationalZone.isNotBlank()
                    ) {
                        if (isPredicting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("SYNTHESIZING TELEMETRY MODELS...")
                        } else {
                            Icon(Icons.Default.Analytics, contentDescription = "Compute")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN TARGET THREAT PROJECTION")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = {
                            val file = ReportPdfExporter.exportReport(context, predictionOutput, reports)
                            if (file != null) {
                                generatedPdfFile = file
                                showPdfSuccessDialog = true
                            } else {
                                android.widget.Toast.makeText(context, "Failed to compile offline intelligence report.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("btn_download_report"),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Description, contentDescription = "Download Report")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("DOWNLOAD INTEL BRIEFING (PDF)")
                    }
                }
            }
        }

        // AI-POWERED GEOPOLITICAL & GEOPOLICY TREND REPORT GENERATOR
        item {
            val isGeneratingReport by viewModel.isGeneratingGeopoliticalReport.collectAsStateWithLifecycle()
            val reportOutput by viewModel.geopoliticalReportOutput.collectAsStateWithLifecycle()
            val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val clipboard = LocalClipboardManager.current

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("geopolitical_report_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Geopolitical Trend Report",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Localization.translate("AI GEOPOLITICAL & GEOPOLICY TREND ANALYST", currentLanguage).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = Localization.translate(
                            "Extracts real-time indicators directly from active geospatial logs and queries the Gemini API to formulate executive-level intelligence trends, policy compliance guidelines, and border risk forecasts.",
                            currentLanguage
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Button(
                        onClick = { viewModel.runGeopoliticalTrendReport() },
                        modifier = Modifier.fillMaxWidth().testTag("btn_trigger_geopolitical_report"),
                        enabled = !isGeneratingReport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isGeneratingReport) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = Localization.translate("COMPILING TREND MODELS...", currentLanguage).uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                        } else {
                            Icon(Icons.Default.Assessment, contentDescription = "Generate Geopolitical Report")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Localization.translate("GENERATE GEOPOLITICAL INTELLIGENCE REPORT", currentLanguage).uppercase(),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (reportOutput != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Localization.translate("GEOPOLITICAL INTELLIGENCE COMPILATION", currentLanguage).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                            
                            IconButton(
                                onClick = {
                                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(reportOutput ?: ""))
                                    android.widget.Toast.makeText(
                                        context,
                                        Localization.translate("Report copied to clipboard", currentLanguage),
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                },
                                modifier = Modifier.size(24.dp).testTag("btn_copy_geopolitical_report")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Report Content",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = reportOutput ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 20.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                    } else if (!isGeneratingReport) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Localization.translate("No geopolitical report generated yet.", currentLanguage),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }
            }
        }

        // GEOPOLITICAL FUTURE SCENARIOS PROJECTOR PANEL
        item {
            val rawScenarios by viewModel.projectedScenarios.collectAsStateWithLifecycle()
            val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
            val projectedScenarios = remember(rawScenarios, currentLanguage) {
                rawScenarios.map { Localization.localizeScenario(it, currentLanguage) }
            }
            val isProjectingScenarios by viewModel.isProjectingScenarios.collectAsStateWithLifecycle()
            var selectedScenarioIndex by remember { mutableStateOf(0) }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Scenario Projection",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GEMINI FUTURE SCENARIO PROJECTOR",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = "Build actionable, prospective scenarios by examining active tactical indicators and trend parameters. The Gemini API maps threat vectors to output high-fidelity field guides.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    Button(
                        onClick = { viewModel.runFutureScenarioProjection(operationalZone) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_trigger_scenarios"),
                        enabled = !isProjectingScenarios && operationalZone.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        if (isProjectingScenarios) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("PROJECTING TRAJECTORIES...", fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontSize = 11.sp)
                        } else {
                            Icon(Icons.Default.TrendingUp, contentDescription = "Compute Scenarios")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RUN SCENARIO PROJECTION", fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (projectedScenarios.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "PROJECTED GEOPOLITICAL SCENARIOS // SELECT TO DECONSTRUCT",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            projectedScenarios.forEachIndexed { sIdx, scenario ->
                                val isActive = selectedScenarioIndex == sIdx
                                val severityColor = when (scenario.likelihood.uppercase()) {
                                    "CRITICAL" -> Color(0xFFEF4444)
                                    "HIGH" -> Color(0xFFF97316)
                                    "MEDIUM" -> Color(0xFFF59E0B)
                                    else -> Color(0xFF10B981)
                                }

                                OutlinedButton(
                                    onClick = { selectedScenarioIndex = sIdx },
                                    modifier = Modifier.weight(1f).testTag("tab_scenario_$sIdx"),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                        contentColor = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    border = BorderStroke(
                                        width = if (isActive) 1.5.dp else 1.dp,
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "SCENARIO ${'A' + sIdx}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Surface(
                                            color = severityColor.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "${scenario.probability}% ${scenario.likelihood}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 8.sp,
                                                color = severityColor,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val activeScenario = projectedScenarios.getOrNull(selectedScenarioIndex)
                        if (activeScenario != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = activeScenario.title.uppercase(),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Time Horizon",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = activeScenario.timeline,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = activeScenario.narrative,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 18.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = "SYSTEM / CORRIDOR RADAR IMPACTS //",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error,
                                        letterSpacing = 1.sp
                                    )

                                    Column(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        activeScenario.securityImplications.forEach { imp ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Text(
                                                    text = "⚠️ ",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(top = 1.dp)
                                                )
                                                Text(
                                                    text = imp,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "ACTIONABLE ANALYST COUNTERMEASURES //",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981),
                                        letterSpacing = 1.sp
                                    )

                                    Column(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        activeScenario.riskMitigations.forEach { action ->
                                            Row(verticalAlignment = Alignment.Top) {
                                                Text(
                                                    text = "🛡️ ",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.padding(top = 1.dp)
                                                )
                                                Text(
                                                    text = action,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "[NO FUTURE TRAJECTORIES CURRENTLY PROJECTED]",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Geopolitical Raw Intel Text Ingestion & Analyzer Panel
        item {
            var rawTextInput by remember { mutableStateOf("") }
            val isAnalyzingText by viewModel.isAnalyzingText.collectAsStateWithLifecycle()

            val presets = listOf(
                Triple(
                    "Border", 
                    "🚨 BORDER BUILD-UP",
                    "Satellite signals indicate a 35% increase in tactical troop transports deployed near Sector West border markers. Intercepted radio logs show troop movements coordinated with targeted cyber reconnaissance scans."
                ),
                Triple(
                    "Maritime", 
                    "⚓ NAVAL JAMMING",
                    "A non-allied patrol group initiated unscheduled military drills inside maritime trade corridors. Three cargo ships reported total GPS degradation, concurrent with high-frequency radio interference."
                ),
                Triple(
                    "SCADA Strike", 
                    "⚡ WATER GRID STRIKE",
                    "Concurrently styled cyber intrusions triggered automated safety valve shutdowns at the Eastern Water Reservoir. Adversary indicators pointing to spear-phishing campaigns aimed at SCADA operator hosts."
                )
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = "Text Ingestion",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GEOPOLITICAL TEXT INGESTION",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Ingest raw translation briefs, local news flashes, or intelligence logs. Gemini API analyzes this data to extract drivers and risk probabilities.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = rawTextInput,
                        onValueChange = { rawTextInput = it },
                        label = { Text("Ingested Raw Geopolitical Intel") },
                        placeholder = { Text("Paste reports, cables, news briefs, or local telemetry feeds...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                            .testTag("ingested_text_input"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "PRESET INTEL FEEDS (QUICK INGESTION)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { (label, icon, brief) ->
                            Button(
                                onClick = { rawTextInput = brief },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.runGeopoliticalTextAnalysis(rawTextInput) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_analyze_ingested_text"),
                        enabled = !isAnalyzingText && rawTextInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isAnalyzingText) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("COMPILING INTELLIGENCE VECTORS...")
                        } else {
                            Icon(Icons.Default.Upload, contentDescription = "Ingest")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("INGEST & DECONSTRUCT TELEMETRY")
                        }
                    }
                }
            }
        }

        // Active output panel
        predictionOutput?.let { assessment ->
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "LATEST THREAT ASSESSMENT",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.62f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "LIVE // GEMINI API",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Green,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Prediction Speedometer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Dial Gauge Canvas
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val percentage = assessment.threatProbability
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = Color.Gray.copy(alpha = 0.2f),
                                        startAngle = 135f,
                                        sweepAngle = 270f,
                                        useCenter = false,
                                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                                    )

                                    val sweepColor = when {
                                        percentage > 0.75f -> Color.Red
                                        percentage > 0.45f -> Color(0xFFFFB300)
                                        else -> Color.Green
                                    }

                                    drawArc(
                                        color = sweepColor,
                                        startAngle = 135f,
                                        sweepAngle = 270f * percentage,
                                        useCenter = false,
                                        style = Stroke(width = 10f, cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "${(percentage * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        "RISK INDEX",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = "PRIMARY DRIVER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = assessment.mainRiskFactor,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "PROJECTION AREA: ${assessment.areaName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Complete overview text block
                        HorizontalDivider(color = MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "AI MODEL SYNTHESIS BRIEFING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = assessment.assessmentOverview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "TELEMETRY STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = assessment.aiInsightDetails,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }

        // Active telemetry breakdown graphics list (Dynamic Customizable Data Visualizers)
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❶ DYNAMIC CHART SYSTEM",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001C3B)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFD3E4FF))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "INTERACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001B3E),
                                fontSize = 8.sp
                            )
                        }
                    }
                    
                    Text(
                        text = "Customize chart representation style and dimension variable logic to dissect live tactical reports.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Customization Row 1: Chart Style Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF0F0F7), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("DONUT" to "Donut Chart", "BAR" to "Bar Graph", "TREND" to "Trend Line").forEach { (type, label) ->
                            val active = selectedChartType == type
                            Button(
                                onClick = { 
                                    selectedChartType = type
                                    selectedSegmentIndex = -1 // Reset selection on switch
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (active) Color(0xFF0061A4) else Color.Transparent,
                                    contentColor = if (active) Color.White else Color(0xFF44474E)
                                )
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Customization Row 2: Variable Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Analyze Dimension:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF44474E)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("COUNT" to "Vol Volume", "WEIGHT" to "Weighted Score").forEach { (dim, label) ->
                                val selected = dataDimension == dim
                                FilterChip(
                                    selected = selected,
                                    onClick = { dataDimension = dim },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFD9E2FF),
                                        selectedLabelColor = Color(0xFF001C3B)
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calculations
                    val totalCount = reports.size
                    val criticalCount = reports.count { it.threatLevel == "CRITICAL" }
                    val highCount = reports.count { it.threatLevel == "HIGH" }
                    val mediumCount = reports.count { it.threatLevel == "MEDIUM" }
                    val lowCount = reports.count { it.threatLevel == "LOW" }

                    // Maps values according to the selected weight mode or count mode
                    val lowVal = if (dataDimension == "COUNT") lowCount.toFloat() else lowCount * 1.0f
                    val medVal = if (dataDimension == "COUNT") mediumCount.toFloat() else mediumCount * 2.0f
                    val highVal = if (dataDimension == "COUNT") highCount.toFloat() else highCount * 3.0f
                    val critVal = if (dataDimension == "COUNT") criticalCount.toFloat() else criticalCount * 4.0f
                    val overallValSum = lowVal + medVal + highVal + critVal

                    // Visual Area for the selected Chart
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color(0xFFF7F9FC), RoundedCornerShape(16.dp))
                            .border(1.dp, Color(0xFFE1E2EC), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        when (selectedChartType) {
                            "DONUT" -> {
                                Box(
                                    modifier = Modifier.size(150.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize().clickable {
                                        // Circular sequence trigger helper
                                        selectedSegmentIndex = (selectedSegmentIndex + 1) % 4
                                    }) {
                                        if (overallValSum == 0f) {
                                            drawCircle(Color.LightGray.copy(alpha = 0.4f), style = Stroke(width = 16f))
                                        } else {
                                            val sweepLow = 360f * (lowVal / overallValSum)
                                            val sweepMed = 360f * (medVal / overallValSum)
                                            val sweepHigh = 360f * (highVal / overallValSum)
                                            val sweepCrit = 360f * (critVal / overallValSum)

                                            var currentStart = -90f
                                            
                                            // Low: Green
                                            if (lowVal > 0) {
                                                val highlighted = selectedSegmentIndex == 0
                                                drawArc(
                                                    color = Color(0xFF2E7D32),
                                                    startAngle = currentStart,
                                                    sweepAngle = sweepLow,
                                                    useCenter = false,
                                                    style = Stroke(width = if (highlighted) 24f else 14f, cap = StrokeCap.Round)
                                                )
                                                currentStart += sweepLow
                                            }
                                            // Medium: Orange/Amber
                                            if (medVal > 0) {
                                                val highlighted = selectedSegmentIndex == 1
                                                drawArc(
                                                    color = Color(0xFFFFB300),
                                                    startAngle = currentStart,
                                                    sweepAngle = sweepMed,
                                                    useCenter = false,
                                                    style = Stroke(width = if (highlighted) 24f else 14f, cap = StrokeCap.Round)
                                                )
                                                currentStart += sweepMed
                                            }
                                            // High: Deep Orange
                                            if (highVal > 0) {
                                                val highlighted = selectedSegmentIndex == 2
                                                drawArc(
                                                    color = Color(0xFFFF6F00),
                                                    startAngle = currentStart,
                                                    sweepAngle = sweepHigh,
                                                    useCenter = false,
                                                    style = Stroke(width = if (highlighted) 24f else 14f, cap = StrokeCap.Round)
                                                )
                                                currentStart += sweepHigh
                                            }
                                            // Critical: Red
                                            if (critVal > 0) {
                                                val highlighted = selectedSegmentIndex == 3
                                                drawArc(
                                                    color = Color.Red,
                                                    startAngle = currentStart,
                                                    sweepAngle = sweepCrit,
                                                    useCenter = false,
                                                    style = Stroke(width = if (highlighted) 24f else 14f, cap = StrokeCap.Round)
                                                )
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (dataDimension == "COUNT") "$totalCount" else "${overallValSum.toInt()}",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1A1C1E)
                                        )
                                        Text(
                                            text = if (dataDimension == "COUNT") "REPORTS" else "SEV INDEX",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF44474E),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            
                            "BAR" -> {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(overallValSum) {
                                            detectTapGestures { offset ->
                                                val barWidth = size.width / 4f
                                                val clickedBar = (offset.x / barWidth).toInt().coerceIn(0, 3)
                                                selectedSegmentIndex = clickedBar
                                            }
                                        }
                                ) {
                                    val leftMargin = 30f
                                    val rightMargin = 30f
                                    val topMargin = 30f
                                    val bottomMargin = 50f
                                    
                                    val contentWidth = size.width - leftMargin - rightMargin
                                    val contentHeight = size.height - topMargin - bottomMargin
                                    
                                    // Draw coordinate floor line
                                    drawLine(
                                        color = Color(0xFFC4C6D0),
                                        start = Offset(leftMargin, size.height - bottomMargin),
                                        end = Offset(size.width - rightMargin, size.height - bottomMargin),
                                        strokeWidth = 2f
                                    )
                                    
                                    val vals = listOf(lowVal, medVal, highVal, critVal)
                                    val colors = listOf(Color(0xFF2E7D32), Color(0xFFFFB300), Color(0xFFFF6F00), Color.Red)
                                    val maxScale = max(vals.maxOrNull() ?: 1.0f, 1.0f)
                                    
                                    val barSpacing = 40f
                                    val totalBars = 4
                                    val singleBarWidth = (contentWidth - (barSpacing * (totalBars - 1))) / totalBars
                                    
                                    for (i in 0 until totalBars) {
                                        val v = vals[i]
                                        val active = selectedSegmentIndex == i
                                        val pctOfMax = if (maxScale > 0) v / maxScale else 0f
                                        val barHeight = contentHeight * pctOfMax
                                        
                                        val xStart = leftMargin + i * (singleBarWidth + barSpacing)
                                        val yStart = size.height - bottomMargin - barHeight
                                        
                                        // Draw bar rectangle
                                        drawRect(
                                            color = colors[i].copy(alpha = if (active || selectedSegmentIndex == -1) 1f else 0.4f),
                                            topLeft = Offset(xStart, yStart),
                                            size = Size(singleBarWidth, max(barHeight, 4f)),
                                        )
                                        
                                        // Draw highlighted border
                                        if (active) {
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(xStart - 2f, yStart - 2f),
                                                size = Size(singleBarWidth + 4f, max(barHeight + 4f, 8f)),
                                                style = Stroke(width = 3f)
                                            )
                                        }
                                    }
                                }
                            }
                            
                            "TREND" -> {
                                // Draw a customizable trend volatility line graph
                                Canvas(modifier = Modifier.fillMaxSize().clickable {
                                    // Cycle selected peak coordinates
                                    selectedSegmentIndex = (selectedSegmentIndex + 1) % 5
                                }) {
                                    val leftMargin = 30f
                                    val rightMargin = 30f
                                    val topMargin = 40f
                                    val bottomMargin = 40f
                                    
                                    val gridW = size.width - leftMargin - rightMargin
                                    val gridH = size.height - topMargin - bottomMargin

                                    // Guide indicators
                                    for (gridLine in 1..3) {
                                        val progress = gridLine / 4f
                                        val yL = topMargin + gridH * progress
                                        drawLine(
                                            color = Color(0xFFC4C6D0).copy(alpha = 0.3f),
                                            start = Offset(leftMargin, yL),
                                            end = Offset(size.width - rightMargin, yL),
                                            strokeWidth = 1.5f
                                        )
                                    }

                                    // Dynamic points mapping the reports flow intensity
                                    val trendPcts = if (overallValSum > 0) {
                                        listOf(0.2f, 0.4f, 0.25f + 0.1f * critVal, 0.45f + 0.08f * highVal, 0.15f + 0.2f * lowVal)
                                    } else {
                                        listOf(0.35f, 0.55f, 0.40f, 0.72f, 0.30f)
                                    }

                                    val colCount = trendPcts.size
                                    val ptsSpacing = gridW / (colCount - 1)
                                    val pointCoords = trendPcts.mapIndexed { idx, pct ->
                                        Offset(
                                            x = leftMargin + idx * ptsSpacing,
                                            y = size.height - bottomMargin - (gridH * pct)
                                        )
                                    }

                                    // Build smooth Bezier path
                                    val connectionPath = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(pointCoords[0].x, pointCoords[0].y)
                                        for (i in 1 until pointCoords.size) {
                                            val prev = pointCoords[i - 1]
                                            val curr = pointCoords[i]
                                            val cX = (prev.x + curr.x) / 2f
                                            cubicTo(cX, prev.y, cX, curr.y, curr.x, curr.y)
                                        }
                                    }

                                    // Draw background gradient zone under path
                                    val fillPath = androidx.compose.ui.graphics.Path().apply {
                                        addPath(connectionPath)
                                        lineTo(pointCoords.last().x, size.height - bottomMargin)
                                        lineTo(pointCoords.first().x, size.height - bottomMargin)
                                        close()
                                    }

                                    drawPath(
                                        path = fillPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0xFF0061A4).copy(alpha = 0.15f), Color.Transparent)
                                        )
                                    )

                                    drawPath(
                                        path = connectionPath,
                                        color = Color(0xFF0061A4),
                                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                                    )

                                    // Draw glowing point circles
                                    pointCoords.forEachIndexed { idx, pt ->
                                        val active = selectedSegmentIndex == idx
                                        drawCircle(
                                            color = if (active) Color.Red else Color(0xFF0061A4),
                                            radius = if (active) 10f else 6f,
                                            center = pt
                                        )
                                        if (active) {
                                            drawCircle(
                                                color = Color.Red.copy(alpha = 0.3f),
                                                radius = 18f,
                                                center = pt
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Legends & Click Interaction Feedback
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LegendRow("CRIT ($criticalCount)", Color.Red, selectedSegmentIndex == 3) { selectedSegmentIndex = 3 }
                            LegendRow("HIGH ($highCount)", Color(0xFFFF6F00), selectedSegmentIndex == 2) { selectedSegmentIndex = 2 }
                            LegendRow("MED ($mediumCount)", Color(0xFFFFB300), selectedSegmentIndex == 1) { selectedSegmentIndex = 1 }
                            LegendRow("LOW ($lowCount)", Color(0xFF2E7D32), selectedSegmentIndex == 0) { selectedSegmentIndex = 0 }
                        }
                        
                        if (selectedSegmentIndex != -1) {
                            TextButton(onClick = { selectedSegmentIndex = -1 }) {
                                Text("Clear Selection", fontSize = 10.sp, color = Color(0xFF0061A4))
                            }
                        }
                    }

                    // Dynamic breakdown feedback message
                    AnimatedVisibility(
                        visible = selectedSegmentIndex != -1,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        val descriptionString = when (selectedSegmentIndex) {
                            3 -> "🚨 CRITICAL threats signal high-priority emergencies requiring armored response or drone perimeter scans immediately. Check coordinates to prevent escalation."
                            2 -> "⚠️ HIGH risk shifts are emerging localized protests or power failure events. Dispatch containment resources promptly."
                            1 -> "⚡ MEDIUM warnings represent logistics anomalies or telemetry dropouts. Maintain perimeter observation."
                            0 -> "✓ LOW index represents normal civilian activities. Normal operational threshold is met."
                            else -> ""
                        }
                        Surface(
                            color = Color(0xFFF0F2F5),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Text(
                                text = descriptionString,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1A1C1E),
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dedicated Recharts-style Historical Threat Risk Analytics Area Graphic
        item {
            RechartsRiskTrendsVisualizer(
                assessments = assessments,
                isDarkMode = isDarkMode
            )
        }

        // Bento Card 3: Interactive Coordinates Density Heatmap
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❸ 2D COORDINATES HEATMAP",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001C3B)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2F1E4))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "GEOSPATIAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                fontSize = 8.sp
                            )
                        }
                    }

                    Text(
                        text = "Map database points directly onto coordinate grids. Customize resolution and color spectra to trace density hotspots.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Controls 1: Spectrum Scheme & Resolution
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Color Spectrum:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF44474E))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("THERMAL" to "Thermal", "CYBER" to "Cyber", "FOREST" to "Forest").forEach { (sc, lbl) ->
                                    val active = heatmapColorScheme == sc
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (active) Color(0xFF0061A4) else Color(0xFFF0F0F7))
                                            .clickable { heatmapColorScheme = sc }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = if (active) Color.White else Color(0xFF44474E), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(0.8f)) {
                            Text("Resolution:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF44474E))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("STANDARD" to "4x4 Grid", "HIGH_DEF" to "6x6 Fine").forEach { (res, lbl) ->
                                    val active = gridResolution == res
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (active) Color(0xFF0061A4) else Color(0xFFF0F0F7))
                                            .clickable { 
                                                gridResolution = res
                                                selectedGridX = -1
                                                selectedGridY = -1
                                            }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, fontSize = 9.sp, color = if (active) Color.White else Color(0xFF44474E), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Compute heatmap metrics based on resolution
                    val gridDim = if (gridResolution == "STANDARD") 4 else 6
                    val gridCellsCount = Array(gridDim) { IntArray(gridDim) }
                    val gridCellsWeight = Array(gridDim) { FloatArray(gridDim) }

                    // Baseline Sensor nodes to enrich heatmap visuals if zero database records are active
                    val baselineNodes = listOf(
                        Triple(1, 1, 3f), // col, row, score
                        Triple(gridDim - 2, 2, 5f),
                        Triple(2, gridDim - 2, 2f),
                        Triple(0, gridDim - 1, 4.5f)
                    )
                    baselineNodes.forEach { (c, r, w) ->
                        if (c < gridDim && r < gridDim) {
                            gridCellsWeight[r][c] += w
                            gridCellsCount[r][c]++
                        }
                    }

                    // Map actual Room Database locations: Lat bounds [8.9 to 9.1], Lng bounds [38.6 to 38.9]
                    reports.forEach { report ->
                        val latPct = ((report.latitude - 8.9) / 0.2).coerceIn(0.0, 1.0)
                        val lngPct = ((report.longitude - 38.6) / 0.3).coerceIn(0.0, 1.0)
                        
                        val rowIdx = (latPct * (gridDim - 1)).toInt().coerceIn(0, gridDim - 1)
                        val colIdx = (lngPct * (gridDim - 1)).toInt().coerceIn(0, gridDim - 1)
                        
                        gridCellsCount[rowIdx][colIdx]++
                        val weight = when (report.threatLevel) {
                            "CRITICAL" -> 5f
                            "HIGH" -> 4f
                            "MEDIUM" -> 2f
                            else -> 1f
                        }
                        gridCellsWeight[rowIdx][colIdx] += weight
                    }

                    // Map bounds text label
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Sector West [38.60°E, 9.10°N]", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 8.sp)
                        Text("Sector East [38.90°E, 8.90°N]", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 8.sp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Interactive Heatmap Grid Canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color(0xFF0F1217), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, Color(0xFFC4C6D0), RoundedCornerShape(12.dp))
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(gridResolution) {
                                    detectTapGestures { offset ->
                                        val cellWidth = size.width / gridDim
                                        val cellHeight = size.height / gridDim
                                        val col = (offset.x / cellWidth).toInt().coerceIn(0, gridDim - 1)
                                        val row = (offset.y / cellHeight).toInt().coerceIn(0, gridDim - 1)
                                        selectedGridX = col
                                        selectedGridY = row
                                    }
                                }
                        ) {
                            val cellW = size.width / gridDim
                             val cellH = size.height / gridDim

                            // Compute high intensity for color scaling
                            var maxW = 1.0f
                            for (r in 0 until gridDim) {
                                for (c in 0 until gridDim) {
                                    if (gridCellsWeight[r][c] > maxW) maxW = gridCellsWeight[r][c]
                                }
                            }

                            // Draw each cell
                            for (r in 0 until gridDim) {
                                for (c in 0 until gridDim) {
                                    val cellWVal = gridCellsWeight[r][c]
                                    val count = gridCellsCount[r][c]
                                    val intensityPct = if (maxW > 0) cellWVal / maxW else 0f

                                    // Determine fill color by color scheme profile
                                    val cellColor = when (heatmapColorScheme) {
                                        "THERMAL" -> {
                                            // Scale from deep blue to crimson-red to yellow
                                            if (count == 0) {
                                                Color(0xFF131722)
                                            } else {
                                                Color(
                                                    red = (0.3f + intensityPct * 0.7f).coerceIn(0f, 1f),
                                                    green = (intensityPct * 0.5f).coerceIn(0f, 1f),
                                                    blue = (0.2f * (1f - intensityPct)).coerceIn(0f, 1f),
                                                    alpha = (0.4f + intensityPct * 0.6f).coerceIn(0f, 1f)
                                                )
                                            }
                                        }
                                        "CYBER" -> {
                                            // Scale Indigo -> Bright Blue -> Cyan Neon
                                            if (count == 0) {
                                                Color(0xFF0F111A)
                                            } else {
                                                Color(
                                                    red = (0.1f + intensityPct * 0.2f).coerceIn(0f, 1f),
                                                    green = (0.3f + intensityPct * 0.6f).coerceIn(0f, 1f),
                                                    blue = (0.6f + intensityPct * 0.4f).coerceIn(0f, 1f),
                                                    alpha = (0.4f + intensityPct * 0.6f).coerceIn(0f, 1f)
                                                )
                                            }
                                        }
                                        else -> {
                                            // Scale FOREST: Dark green -> Lime -> Gold
                                            if (count == 0) {
                                                Color(0xFF0E140F)
                                            } else {
                                                Color(
                                                    red = (intensityPct * 0.7f).coerceIn(0f, 1f),
                                                    green = (0.4f + intensityPct * 0.6f).coerceIn(0f, 1f),
                                                    blue = (0.1f + intensityPct * 0.2f).coerceIn(0f, 1f),
                                                    alpha = (0.4f + intensityPct * 0.6f).coerceIn(0f, 1f)
                                                )
                                            }
                                        }
                                    }

                                    // Draw the cell rect
                                    drawRect(
                                        color = cellColor,
                                        topLeft = Offset(c * cellW, r * cellH),
                                        size = Size(cellW - 1f, cellH - 1f)
                                    )

                                    // Draw subtle center sonar target inside cells holding reports
                                    if (count > 0) {
                                        drawCircle(
                                            color = Color.White.copy(alpha = 0.25f),
                                            radius = min(cellW, cellH) * 0.15f,
                                            center = Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                                        )
                                    }

                                    // Highlight box if cell is selected
                                    if (selectedGridX == c && selectedGridY == r) {
                                        drawRect(
                                            color = Color.White,
                                            topLeft = Offset(c * cellW + 1f, r * cellH + 1f),
                                            size = Size(cellW - 2f, cellH - 2f),
                                            style = Stroke(width = 3.5f)
                                        )
                                        
                                        // Outer crosshair sights
                                        val cx = c * cellW + cellW / 2
                                        val cy = r * cellH + cellH / 2
                                        drawLine(Color.White, Offset(cx - 15f, cy), Offset(cx + 15f, cy), 1.5f)
                                        drawLine(Color.White, Offset(cx, cy - 15f), Offset(cx, cy + 15f), 1.5f)
                                    }
                                }
                            }

                            // Draw light grid coordinate lines
                            for (xGrid in 1 until gridDim) {
                                val xL = xGrid * cellW
                                drawLine(Color.White.copy(alpha = 0.12f), Offset(xL, 0f), Offset(xL, size.height), 1f)
                            }
                            for (yGrid in 1 until gridDim) {
                                val yL = yGrid * cellH
                                drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, yL), Offset(size.width, yL), 1f)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Heatmap interactive readout statistics
                    if (selectedGridX != -1 && selectedGridY != -1) {
                        val matchingReportsCount = gridCellsCount[selectedGridY][selectedGridX]
                        val scoreWeightTotal = gridCellsWeight[selectedGridY][selectedGridX]
                        
                        // Local volatility estimate based on cell contents
                        val computedLocalShift = min(100f, (scoreWeightTotal * 16.5f) + 12f)
                        val recommendation = when {
                            computedLocalShift > 65f -> "CRITICAL VOLATILITY: Immediate strategic patrols deployed to cover coordinates."
                            computedLocalShift > 35f -> "ELEVATED RISKS: Tactical reinforcements advised."
                            else -> "STABLE SECTOR: Existing deployment levels are optimal."
                        }

                        Surface(
                            color = Color(0xFFF0F5FA),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFADC6FF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "GRID ZONE TARGETED [col $selectedGridX, row $selectedGridY]",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0061A4)
                                    )
                                    IconButton(
                                        onClick = { 
                                            selectedGridX = -1
                                            selectedGridY = -1
                                        },
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Deselect", modifier = Modifier.size(14.dp), tint = Color.Gray)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Active Nodes Detected", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Text("$matchingReportsCount (Base + Intel)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        Text("Geopolitical Volatility Rate", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Text("${String.format("%.1f", computedLocalShift)}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = if (computedLocalShift > 40) Color.Red else Color(0xFF2E7D32))
                                    }

                                    Column(modifier = Modifier.weight(1.3f)) {
                                        Text("Strategic Advisory Action", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        Text(recommendation, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Color(0xFF1A1C1E))
                                    }
                                }
                            }
                        }
                    } else {
                        // Prompt guide
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF7F9FC), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "💡 Interactive Tip: Tap on any grid cells inside the 2D coordinate map tracker to measure local risk density indices & read tactical recommendation reports.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF44474E),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Bento Card 3: Task Policy Response Effectiveness Simulator
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "❹ TACTICAL POLICY RESPONSE SIMULATOR",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001C3B)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFDAD6))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SIMULATOR",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF93000A),
                                fontSize = 8.sp
                            )
                        }
                    }

                    Text(
                        text = "Drag physical field control parameters to immediately recalculate simulated policy feedback and forecast geopolitical trend oscillations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF44474E),
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Simulator controls: sliders
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Slider A: Field Patrol Dispatch Rate
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Field Patrol Dispatch Rate:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                                Text(
                                    "${(patrolCoverageSlider * 100).toInt()}% Coverage",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0061A4)
                                )
                            }
                            Slider(
                                value = patrolCoverageSlider,
                                onValueChange = { patrolCoverageSlider = it },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF0061A4),
                                    activeTrackColor = Color(0xFF0061A4),
                                    inactiveTrackColor = Color(0xFFD3E4FF)
                                )
                            )
                        }

                        // Slider B: Local Sensor Density Trigger
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Tactical CCTV & Sensor Coverage Density:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                                Text(
                                    "${(sensorIntegrationSlider * 100).toInt()}% Density",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0061A4)
                                )
                            }
                            Slider(
                                value = sensorIntegrationSlider,
                                onValueChange = { sensorIntegrationSlider = it },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color(0xFF0061A4),
                                    activeTrackColor = Color(0xFF0061A4),
                                    inactiveTrackColor = Color(0xFFD3E4FF)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Compute dynamic simulation responses
                    val policyEffectivenessPct = (patrolCoverageSlider * 55f + sensorIntegrationSlider * 45f).coerceIn(5f, 100f)
                    val geopoliticalVolatilityPct = (105f - (patrolCoverageSlider * 65f + sensorIntegrationSlider * 35f)).coerceIn(0f, 100f)
                    
                    val simulationOutcomeLabel = when {
                        policyEffectivenessPct >= 75f -> "OPTIMAL AREA CONTROL: Stability projected to rise."
                        policyEffectivenessPct >= 45f -> "MARGINAL POLICY RESPONSE: Watch coordinate cells closely."
                        else -> "CRITICAL SAFETY DRIFT ENFORCED: Deploy reinforcements now!"
                    }

                    // Display computed simulation metrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFE2F1E4),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFC8E6C9))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Policy Effectiveness Index", style = MaterialTheme.typography.labelSmall, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Text("${policyEffectivenessPct.toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            color = Color(0xFFFFDAD6),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFB4AB))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Geopolitical Volatility", style = MaterialTheme.typography.labelSmall, color = Color(0xFF93000A), fontWeight = FontWeight.Bold)
                                Text("${geopoliticalVolatilityPct.toInt()}%", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF93000A))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated Real-Time Waveform (Moving Cosine Wave)
                    Text(
                        "Interactive Policy Stability Waveform Forecast:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF44474E),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    val infiniteTransition = rememberInfiniteTransition(label = "waveAnimation")
                    val phaseShift by infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = (2f * Math.PI).toFloat(),
                        animationSpec = infiniteRepeatable(
                            animation = tween(2200, easing = LinearEasing),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "waveShift"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(Color(0xFF1A1C22), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw horizontal centerline
                            drawLine(
                                color = Color.Gray.copy(alpha = 0.25f),
                                start = Offset(0f, h / 2f),
                                end = Offset(w, h / 2f),
                                strokeWidth = 1.5f
                            )

                            // Wave amplitude maps to tactical instability
                            val waveAmplitude = (h * 0.4f * (geopoliticalVolatilityPct / 100f)).coerceAtLeast(3f)
                            
                            // Wave period maps directly to CCTV rate variables
                            val frequencyCoefficient = 1f + 3f * sensorIntegrationSlider

                            val wavePath = androidx.compose.ui.graphics.Path().apply {
                                val steps = 100
                                for (step in 0..steps) {
                                    val progressX = step.toFloat() / steps
                                    val targetX = progressX * w
                                    
                                    // Math angle combining scroll animation and position
                                    val angle = (progressX * 2 * Math.PI * frequencyCoefficient) + phaseShift
                                    val targetY = (h / 2f) + sin(angle).toFloat() * waveAmplitude
                                    
                                    if (step == 0) {
                                        moveTo(targetX, targetY)
                                    } else {
                                        lineTo(targetX, targetY)
                                    }
                                }
                            }

                            // Dynamic color matching severity
                            val waveColor = when {
                                geopoliticalVolatilityPct > 70f -> Color.Red
                                geopoliticalVolatilityPct > 40f -> Color(0xFFFFB300)
                                else -> Color.Green
                            }

                            drawPath(
                                path = wavePath,
                                color = waveColor,
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "STATUS ADVISORY CORNER:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF44474E)
                    )
                    Text(
                        text = simulationOutcomeLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (policyEffectivenessPct >= 75) Color(0xFF2E7D32) else if (policyEffectivenessPct >= 45) Color(0xFFFF9100) else Color.Red
                    )
                }
            }
        }

        // Dynamic list showing historical threat projections saved to local SQLite Room DB
        if (assessments.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "HISTORICAL THREAT ASSESSMENTS (${assessments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.5.sp
                    )
                    TextButton(
                        onClick = { viewModel.clearAllAssessmentsHistory() },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = "Clear History", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("CLEAR LOGS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(assessments) { assessment ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = assessment.mainRiskFactor.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp
                                )
                                Text(
                                    text = assessment.areaName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Distinct threat index bubble
                            val pct = (assessment.threatProbability * 100).toInt()
                            val color = when {
                                assessment.threatProbability >= 0.75f -> Color.Red
                                assessment.threatProbability >= 0.45f -> Color(0xFFFFB300)
                                else -> Color.Green
                            }
                            Surface(
                                color = color.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "$pct% RISK",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = color,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = assessment.assessmentOverview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        val formattedDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(assessment.timestamp))
                        Text(
                            text = "Compiled at $formattedDate | ${assessment.aiInsightDetails}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }

    if (showPdfSuccessDialog && generatedPdfFile != null) {
        AlertDialog(
            onDismissRequest = { showPdfSuccessDialog = false },
            icon = { Icon(Icons.Default.Share, contentDescription = "Share Report Icon", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp)) },
            title = {
                Text(
                    text = "BRIEFING REPORT PACKAGED",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "The classified intelligence briefing has been fully serialized with active map coordinates and threat predictions.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "FILE STAGING PATH //",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = generatedPdfFile?.absolutePath ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(generatedPdfFile?.absolutePath ?: ""))
                                android.widget.Toast.makeText(context, "Copied file path to clipboard", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Path", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy Path", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPdfSuccessDialog = false
                        try {
                            val uri = androidx.core.content.FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.provider",
                                generatedPdfFile!!
                            )
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/pdf"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Classified PDF"))
                        } catch (e: Exception) {
                            try {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, android.net.Uri.fromFile(generatedPdfFile))
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Classified PDF"))
                            } catch (ex: Exception) {
                                android.widget.Toast.makeText(context, "Sharing unavailable, file saved under Stage path.", android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share Report", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("SHARE BRIEFING", style = MaterialTheme.typography.labelSmall)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showPdfSuccessDialog = false }) {
                    Text("DONE", style = MaterialTheme.typography.labelSmall)
                }
            }
        )
    }
}

@Composable
fun LegendRow(
    text: String,
    color: Color,
    isActive: Boolean = false,
    onClick: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isActive) color.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
                .border(
                    width = if (isActive) 1.dp else 0.dp,
                    color = if (isActive) Color.Black else Color.Transparent,
                    shape = RoundedCornerShape(2.dp)
                )
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) Color.Black else Color.Unspecified
        )
    }
}

// ==========================================
// SCREEN 4: AMHARIC AI TRANSLATOR
// ==========================================
@Composable
fun AmharicTranslatorScreen(
    viewModel: SecurityViewModel
) {
    val input by viewModel.translationInputText.collectAsStateWithLifecycle()
    val result by viewModel.translatedText.collectAsStateWithLifecycle()
    val isTranslating by viewModel.isTranslating.collectAsStateWithLifecycle()

    var translationDirection by remember { mutableStateOf("TO_AMHARIC") } // TO_AMHARIC or FROM_AMHARIC

    val clipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AMHARIC INTELLIGENCE TRANSLATOR",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Saves trans-regional operation latency by instantly translating local coordination orders into Amharic, or decrypting field signals written in Amharic back to English.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                    )

                    // Direction selection layout
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Button(
                            onClick = { translationDirection = "TO_AMHARIC" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (translationDirection == "TO_AMHARIC") MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (translationDirection == "TO_AMHARIC") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("ENG ➜ AMHARIC (አማርኛ)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { translationDirection = "FROM_AMHARIC" },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (translationDirection == "FROM_AMHARIC") MaterialTheme.colorScheme.primary else Color.Transparent,
                                contentColor = if (translationDirection == "FROM_AMHARIC") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text("AMHARIC ➜ ENG", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = input,
                        onValueChange = { viewModel.updateTranslationInput(it) },
                        label = {
                            Text(
                                if (translationDirection == "TO_AMHARIC") "Enter English operational instructions..."
                                else "በአማርኛ የተመሰጠረውን መልእክት እዚህ ያስገቡ..."
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("translator_input"),
                        textStyle = MaterialTheme.typography.bodyMedium,
                        minLines = 3,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { viewModel.runTranslation(translationDirection) },
                        modifier = Modifier.fillMaxWidth().testTag("btn_trigger_translation"),
                        enabled = !isTranslating && input.isNotBlank()
                    ) {
                        if (isTranslating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("TRANSLATING...")
                        } else {
                            Icon(Icons.Default.Translate, contentDescription = "Translator")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("COMMENCE AI TRANSLATION")
                        }
                    }
                }
            }
        }

        // Output translation result card
        if (result.isNotBlank()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "AI TRANSLATION SYSTEM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp
                            )

                            IconButton(
                                onClick = { clipboardManager.setText(AnnotatedString(result)) },
                                modifier = Modifier.size(24.dp).testTag("copy_translation")
                            ) {
                                Icon(
                                    Icons.Default.ContentCopy,
                                    contentDescription = "Copy Translation Output",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RechartsRiskTrendsVisualizer(
    assessments: List<SecurityAssessment>,
    isDarkMode: Boolean
) {
    // Process or seed assessments
    val trendPoints = remember(assessments) {
        val sorted = assessments.sortedBy { it.timestamp }
        val points = mutableListOf<SecurityAssessment>()
        
        // Seed baseline data if we have too few points to render a rich dynamic trendline
        if (sorted.size < 5) {
            val baseTime = System.currentTimeMillis() - 7 * 24 * 3600 * 1000L
            val baselines = listOf(
                SecurityAssessment(
                    areaName = "Addis Ababa West",
                    threatProbability = 0.35f,
                    mainRiskFactor = "Border Shift Signs",
                    assessmentOverview = "Baseline risk calibration initiated. Local intelligence feeds suggest minor physical maneuvers near boundary post.",
                    aiInsightDetails = "System Calibration",
                    timestamp = baseTime
                ),
                SecurityAssessment(
                    areaName = "Mojo Dry Port Junction",
                    threatProbability = 0.52f,
                    mainRiskFactor = "Hub Logistic Jam",
                    assessmentOverview = "Logistics telemetry indicates emerging freight delay profiles around principal checkpoints.",
                    aiInsightDetails = "System Calibration",
                    timestamp = baseTime + 2 * 24 * 3600 * 1000L
                ),
                SecurityAssessment(
                    areaName = "Afar Regional Range",
                    threatProbability = 0.42f,
                    mainRiskFactor = "Localized Disputes",
                    assessmentOverview = "Inter-community borders show low-grade diplomatic friction over natural dry resources.",
                    aiInsightDetails = "System Calibration",
                    timestamp = baseTime + 4 * 24 * 3600 * 1000L
                ),
                SecurityAssessment(
                    areaName = "Ogaden Sector Gateway",
                    threatProbability = 0.68f,
                    mainRiskFactor = "Border Patrol Faint",
                    assessmentOverview = "Patrol signal reports suggest irregular physical tracking events along high-altitude passages.",
                    aiInsightDetails = "System Calibration",
                    timestamp = baseTime + 5 * 24 * 3600 * 1000L
                )
            )
            points.addAll(baselines)
        }
        
        points.addAll(sorted)
        points.takeLast(7)
    }

    var selectedIndex by remember { mutableStateOf(-1) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recharts_historical_trend_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timeline,
                        contentDescription = "Risk Probability Trend",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "HISTORICAL RISK TRENDS",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "RECHARTS ENGINE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 8.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Text(
                text = "Dynamic AreaChart modeling risk factors over time. Tap coordinates below to deconstruct primary threat drivers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isDarkMode) Color(0xFF0F172A) else Color(0xFFF8FAFC)
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .padding(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Y-Axis
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(32.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        listOf("100%", "75%", "50%", "25%", "0%").forEach { valPct ->
                            Text(
                                text = valPct,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 8.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Main Canvas
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        val primaryColor = MaterialTheme.colorScheme.primary
                        val gridColor = if (isDarkMode) Color(0xFF334155) else Color(0xFFE2E8F0)

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(trendPoints) {
                                    detectTapGestures { offset ->
                                        val width = size.width
                                        val height = size.height
                                        val ptsCount = trendPoints.size
                                        if (ptsCount > 1) {
                                            val xSpacing = width / (ptsCount - 1)
                                            var nearestIndex = -1
                                            var minDistance = Float.MAX_VALUE
                                            for (i in 0 until ptsCount) {
                                                val x = i * xSpacing
                                                val prob = trendPoints[i].threatProbability
                                                val y = height - (height * prob)
                                                val dist = (offset.x - x) * (offset.x - x) + (offset.y - y) * (offset.y - y)
                                                if (dist < minDistance && dist < 1200f) {
                                                    minDistance = dist
                                                    nearestIndex = i
                                                }
                                            }
                                            selectedIndex = if (selectedIndex == nearestIndex) -1 else nearestIndex
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val ptsCount = trendPoints.size

                            if (ptsCount > 1) {
                                // Dashed grid lines
                                val gridLines = 4
                                for (i in 0..gridLines) {
                                    val yVal = h * (i.toFloat() / gridLines.toFloat())
                                    drawLine(
                                        color = gridColor.copy(alpha = 0.4f),
                                        start = Offset(0f, yVal),
                                        end = Offset(w, yVal),
                                        strokeWidth = 1f,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                            floatArrayOf(10f, 10f), 0f
                                        )
                                    )
                                }

                                val xSpacing = w / (ptsCount - 1)
                                val pointCoords = trendPoints.mapIndexed { idx, p ->
                                    Offset(
                                        x = idx * xSpacing,
                                        y = h - (h * p.threatProbability)
                                    )
                                }

                                // Vertical guide tracks
                                pointCoords.forEach { pt ->
                                    drawLine(
                                        color = gridColor.copy(alpha = 0.2f),
                                        start = Offset(pt.x, 0f),
                                        end = Offset(pt.x, h),
                                        strokeWidth = 1f
                                    )
                                }

                                // Bezier path curve
                                val curvePath = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(pointCoords[0].x, pointCoords[0].y)
                                    for (i in 1 until pointCoords.size) {
                                        val prev = pointCoords[i - 1]
                                        val curr = pointCoords[i]
                                        val cX = (prev.x + curr.x) / 2f
                                        cubicTo(cX, prev.y, cX, curr.y, curr.x, curr.y)
                                    }
                                }

                                // Area Gradient Fill
                                val fillPath = androidx.compose.ui.graphics.Path().apply {
                                    addPath(curvePath)
                                    lineTo(pointCoords.last().x, h)
                                    lineTo(pointCoords.first().x, h)
                                    close()
                                }

                                drawPath(
                                    path = fillPath,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            primaryColor.copy(alpha = 0.2f),
                                            primaryColor.copy(alpha = 0.005f)
                                        )
                                    )
                                )

                                // Connection Line
                                drawPath(
                                    path = curvePath,
                                    color = primaryColor,
                                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                                )

                                // Selected coordinate snap trace
                                if (selectedIndex in 0 until ptsCount) {
                                    val activePt = pointCoords[selectedIndex]
                                    drawLine(
                                        color = primaryColor.copy(alpha = 0.4f),
                                        start = Offset(activePt.x, 0f),
                                        end = Offset(activePt.x, h),
                                        strokeWidth = 1.5f,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                            floatArrayOf(6f, 6f), 0f
                                        )
                                    )
                                }

                                // Interactive dots
                                pointCoords.forEachIndexed { idx, pt ->
                                    val active = selectedIndex == idx
                                    drawCircle(
                                        color = if (active) Color.Red else primaryColor,
                                        radius = if (active) 8f else 5f,
                                        center = pt
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = if (active) 3.5f else 2f,
                                        center = pt
                                    )
                                    if (active) {
                                        drawCircle(
                                            color = Color.Red.copy(alpha = 0.25f),
                                            radius = 15f,
                                            center = pt
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real X-axis label rows
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 38.dp, top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                trendPoints.forEachIndexed { idx, p ->
                    val norm = if (p.areaName.length > 9) p.areaName.take(7) + ".." else p.areaName
                    Text(
                        text = norm.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 7.5.sp,
                        fontWeight = if (selectedIndex == idx) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (selectedIndex == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { selectedIndex = idx }
                    )
                }
            }

            // Recharts hover card equivalent output
            AnimatedVisibility(
                visible = selectedIndex in 0 until trendPoints.size,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                if (selectedIndex in 0 until trendPoints.size) {
                    val p = trendPoints[selectedIndex]
                    val pct = (p.threatProbability * 100).toInt()
                    val color = when {
                        p.threatProbability >= 0.75f -> Color(0xFFC62828)
                        p.threatProbability >= 0.45f -> Color(0xFFEF6C00)
                        else -> Color(0xFF2E7D32)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "RECHARTS COORDINATE TOOLTIP",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 8.sp,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = p.areaName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Surface(
                                    color = color.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, color.copy(alpha = 0.3f))
                                ) {
                                    Text(
                                        text = "$pct% RISK",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = color,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                        fontSize = 8.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "DRIVER: ${p.mainRiskFactor}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = p.assessmentOverview,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Legend indicators
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Risk Probability Index", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.Red)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Active Focal Point", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f))
                }
            }
        }
    }
}
