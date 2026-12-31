package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EssentialShortcut
import com.example.data.InstalledApp
import com.example.ui.components.AppIconImage
import com.example.ui.components.CopyrightFooter
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherHomeScreen(
    visibleApps: List<InstalledApp>,
    useSystemWallpaper: Boolean,
    isDefaultLauncher: Boolean,
    showDoubleTapHint: Boolean,
    showDefaultLauncherDialog: Boolean,
    showLauncherSettingsDialog: Boolean,
    showAppDrawer: Boolean,
    onDoubleTap: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLaunchShortcut: (EssentialShortcut) -> Unit,
    onSetAppDrawerVisible: (Boolean) -> Unit,
    onSetDefaultDialogVisible: (Boolean) -> Unit,
    onSetLauncherSettingsDialogVisible: (Boolean) -> Unit,
    onToggleDoubleTapHint: (Boolean) -> Unit,
    onOpenDefaultLauncherSettings: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current

    if (showAppDrawer) {
        BackHandler { onSetAppDrawerVisible(false) }
    }

    // Live clock state
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayToNextMinute = 60_000L - (nowMillis % 60_000L)
            delay(delayToNextMinute.coerceAtLeast(1_000L))
        }
    }

    val indonesianLocale = remember { Locale("id", "ID") }
    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", indonesianLocale).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEE, d MMMM", indonesianLocale).format(Date(nowMillis))
    }

    // Double-tap subtle pulse (only visible when showDoubleTapHint is enabled for stealth)
    var lastTapOffset by remember { mutableStateOf<Offset?>(null) }
    val pulseProgress = remember { Animatable(1f) }
    var pulseTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0 && showDoubleTapHint) {
            pulseProgress.snapTo(0f)
            pulseProgress.animateTo(1f, animationSpec = tween(durationMillis = 420))
        }
    }

    val textShadow = remember {
        Shadow(
            color = Color.Black.copy(alpha = 0.65f),
            offset = Offset(0f, 2f),
            blurRadius = 6f,
        )
    }

    val homeApps = remember(visibleApps) { visibleApps.take(12) }

    val previewWallpaper = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_launcher_wallpaper)
    } else {
        null
    }

    var accumulatedDragY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (useSystemWallpaper) Modifier else Modifier.background(ObsidianBg),
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        lastTapOffset = offset
                        pulseTrigger += 1
                        onDoubleTap()
                    },
                    onLongPress = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSetLauncherSettingsDialogVisible(true)
                    },
                )
            }
            .pointerInput(showAppDrawer) {
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDragY = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDragY += dragAmount
                        if (!showAppDrawer && accumulatedDragY < -95f) {
                            accumulatedDragY = 0f
                            onSetAppDrawerVisible(true)
                        }
                    },
                )
            }
            .testTag("launcher_home_surface"),
    ) {
        // Inside HomeActivity (useSystemWallpaper = true), Android renders the phone's exact real
        // wallpaper behind the transparent window with zero custom wallpaper replacement.
        if (!useSystemWallpaper) {
            AsyncImage(
                model = R.drawable.img_launcher_wallpaper,
                contentDescription = null,
                placeholder = previewWallpaper,
                error = previewWallpaper,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Very subtle vignette scrim for white text readability over bright or dark wallpapers
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.36f),
                        ),
                    ),
                ),
        )

        if (showDoubleTapHint) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = lastTapOffset
                val progress = pulseProgress.value
                if (center != null && progress < 1f) {
                    val radius = 20f + (progress * 120f)
                    val alpha = (1f - progress) * 0.7f
                    drawCircle(
                        color = Color.White.copy(alpha = alpha),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 3f),
                    )
                }
            }
        }

        // Clean, stock-Android-style Home Screen layout (NO Umpetin logo / NO red accents!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(34.dp))

            // Minimal stock clock & date widget
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 8.dp)
                    .testTag("launcher_clock_widget"),
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Normal,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-1.5).sp,
                        shadow = textShadow,
                    ),
                    color = Color.White,
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        shadow = textShadow,
                    ),
                    color = Color.White.copy(alpha = 0.92f),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Classic Home Screen Grid of visible apps only (hidden apps never appear here)
            if (homeApps.isNotEmpty()) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    userScrollEnabled = false,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .weight(1f),
                ) {
                    items(
                        items = homeApps,
                        key = { it.packageName },
                    ) { app ->
                        HomeScreenAppIcon(
                            app = app,
                            textShadow = textShadow,
                            onClick = { onLaunchApp(app.packageName) },
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            // Optional stealth hint (hidden by default so the phone looks totally untouched)
            if (showDoubleTapHint) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.launcher_double_tap_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Subtle swipe-up drawer indicator
            IconButton(
                onClick = { onSetAppDrawerVisible(true) },
                modifier = Modifier.testTag("launcher_drawer_chevron_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.launcher_drawer_label),
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Classic transparent glass dock (no red button giveaway)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.Black.copy(alpha = 0.34f),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(28.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DockShortcutItem(
                        icon = Icons.Rounded.Call,
                        label = stringResource(R.string.launcher_shortcut_phone),
                        testTag = "dock_shortcut_phone",
                        onClick = { onLaunchShortcut(EssentialShortcut.PHONE) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.PhotoCamera,
                        label = stringResource(R.string.launcher_shortcut_camera),
                        testTag = "dock_shortcut_camera",
                        onClick = { onLaunchShortcut(EssentialShortcut.CAMERA) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.Language,
                        label = stringResource(R.string.launcher_shortcut_browser),
                        testTag = "dock_shortcut_browser",
                        onClick = { onLaunchShortcut(EssentialShortcut.BROWSER) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.Apps,
                        label = "Aplikasi",
                        testTag = "dock_app_drawer_button",
                        onClick = { onSetAppDrawerVisible(true) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    // App Drawer Sheet (ONLY non-hidden apps + subtle Settings trigger)
    if (showAppDrawer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { onSetAppDrawerVisible(false) },
            sheetState = sheetState,
            containerColor = ObsidianSurface,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.testTag("launcher_app_drawer_sheet"),
        ) {
            AppDrawerSheetContent(
                visibleApps = visibleApps,
                onLaunchApp = { pkg ->
                    onSetAppDrawerVisible(false)
                    onLaunchApp(pkg)
                },
                onOpenSettings = {
                    onSetAppDrawerVisible(false)
                    onSetLauncherSettingsDialogVisible(true)
                },
            )
        }
    }

    // One-time / Triggered Default Home Launcher Dialog
    if (showDefaultLauncherDialog) {
        AlertDialog(
            onDismissRequest = { onSetDefaultDialogVisible(false) },
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = null,
                    tint = CrimsonPrimary,
                )
            },
            title = {
                Text(
                    text = if (isDefaultLauncher) {
                        stringResource(R.string.launcher_default_active)
                    } else {
                        stringResource(R.string.launcher_set_default_title)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Text(
                    text = "Pilih Umpetin sebagai Aplikasi Layar Utama default agar tampilan menggunakan wallpaper asli HP Anda dan aplikasi tersembunyi tidak tampil di App Drawer ini. Tekan lama area kosong kapan saja untuk membuka pengaturan.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = onOpenDefaultLauncherSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("dialog_open_home_settings_button"),
                ) {
                    Text(stringResource(R.string.launcher_set_default_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onSetDefaultDialogVisible(false) },
                    modifier = Modifier.testTag("dialog_dismiss_home_settings_button"),
                ) {
                    Text(
                        text = stringResource(R.string.launcher_dismiss),
                        color = TextSecondary,
                    )
                }
            },
        )
    }

    // Stealth Launcher Settings Dialog (opened via long-press on empty home space or gear in drawer)
    if (showLauncherSettingsDialog) {
        AlertDialog(
            onDismissRequest = { onSetLauncherSettingsDialogVisible(false) },
            containerColor = ObsidianSurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = stringResource(R.string.launcher_settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Petunjuk Ketuk 2×",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Biarkan nonaktif agar layar utama terlihat seperti HP biasa.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = showDoubleTapHint,
                            onCheckedChange = onToggleDoubleTapHint,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CrimsonPrimary,
                                uncheckedThumbColor = TextSecondary,
                                uncheckedTrackColor = ObsidianSurfaceElevated,
                            ),
                            modifier = Modifier.testTag("settings_toggle_hint_switch"),
                        )
                    }

                    HorizontalDivider(color = ObsidianBorder)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isDefaultLauncher) {
                                Icons.Rounded.VerifiedUser
                            } else {
                                Icons.Rounded.Home
                            },
                            contentDescription = null,
                            tint = if (isDefaultLauncher) EmeraldActive else CrimsonBright,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isDefaultLauncher) {
                                "Status: Launcher Default Aktif"
                            } else {
                                "Status: Belum dijadikan Launcher Default"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isDefaultLauncher) EmeraldActive else TextPrimary,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianBg,
                        modifier = Modifier.border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = TextTertiary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Catatan Android: Aplikasi biasa tidak diizinkan menyembunyikan ikon dari launcher lain (seperti Go Launcher atau bawaan HP). Gunakan Umpetin sebagai launcher aktif agar aplikasi tersembunyi tetap hilang dari layar utama.",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = TextSecondary,
                            )
                        }
                    }

                    CopyrightFooter(modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = onOpenDefaultLauncherSettings,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonPrimary,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier.testTag("settings_open_home_button"),
                ) {
                    Text(stringResource(R.string.launcher_set_default_button))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onSetLauncherSettingsDialogVisible(false) },
                ) {
                    Text("Tutup", color = TextSecondary)
                }
            },
        )
    }
}

@Composable
private fun HomeScreenAppIcon(
    app: InstalledApp,
    textShadow: Shadow,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .testTag("home_app_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIconImage(
            drawable = app.icon,
            contentDescription = app.label,
            size = 54.dp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.labelMedium.copy(
                shadow = textShadow,
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DockShortcutItem(
    icon: ImageVector,
    label: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppDrawerSheetContent(
    visibleApps: List<InstalledApp>,
    onLaunchApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filteredApps by remember(visibleApps, query) {
        derivedStateOf {
            if (query.isBlank()) visibleApps
            else visibleApps.filter { it.label.contains(query, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.80f)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Semua Aplikasi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                )
                Text(
                    text = "${visibleApps.size} Aplikasi",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary,
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("drawer_settings_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.launcher_settings_title),
                    tint = TextSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = {
                Text(
                    text = stringResource(R.string.launcher_drawer_search),
                    color = TextTertiary,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = TextSecondary,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus",
                            tint = TextSecondary,
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ObsidianBg,
                unfocusedContainerColor = ObsidianBg,
                focusedBorderColor = CrimsonPrimary,
                unfocusedBorderColor = ObsidianBorder,
                cursorColor = CrimsonPrimary,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("drawer_search_input"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.launcher_no_visible_apps),
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 78.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(
                    items = filteredApps,
                    key = { it.packageName },
                ) { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("drawer_app_${app.packageName}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AppIconImage(
                            drawable = app.icon,
                            contentDescription = app.label,
                            size = 52.dp,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        CopyrightFooter()
        Spacer(modifier = Modifier.height(6.dp))
    }
}
