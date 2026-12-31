package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.UmpetinLogoBadge
import com.example.ui.theme.CrimsonBright
import com.example.ui.theme.CrimsonGlow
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
    isDefaultLauncher: Boolean,
    showDefaultLauncherDialog: Boolean,
    showAppDrawer: Boolean,
    onDoubleTap: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onLaunchShortcut: (EssentialShortcut) -> Unit,
    onSetAppDrawerVisible: (Boolean) -> Unit,
    onSetDefaultDialogVisible: (Boolean) -> Unit,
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
        SimpleDateFormat("EEEE, d MMMM yyyy", indonesianLocale).format(Date(nowMillis))
    }

    // Double-tap visual pulse ring
    var lastTapOffset by remember { mutableStateOf<Offset?>(null) }
    val pulseProgress = remember { Animatable(1f) }
    var pulseTrigger by remember { mutableStateOf(0) }

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger > 0) {
            pulseProgress.snapTo(0f)
            pulseProgress.animateTo(1f, animationSpec = tween(durationMillis = 480))
        }
    }

    val previewWallpaper = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_launcher_wallpaper)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        lastTapOffset = offset
                        pulseTrigger += 1
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDoubleTap()
                    },
                )
            }
            .testTag("launcher_home_surface"),
    ) {
        // Minimalist Crimson-Obsidian Wallpaper
        AsyncImage(
            model = R.drawable.img_launcher_wallpaper,
            contentDescription = null,
            placeholder = previewWallpaper,
            error = previewWallpaper,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle dark gradient scrim for crisp clock legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBg.copy(alpha = 0.55f),
                            Color.Transparent,
                            ObsidianBg.copy(alpha = 0.72f),
                        ),
                    ),
                ),
        )

        // Double-tap ripple pulse ring feedback
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = lastTapOffset
            val progress = pulseProgress.value
            if (center != null && progress < 1f) {
                val radius = 24f + (progress * 150f)
                val alpha = (1f - progress) * 0.8f
                drawCircle(
                    color = CrimsonBright.copy(alpha = alpha),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 4f * (1f - progress) + 1.5f),
                )
                drawCircle(
                    color = CrimsonPrimary.copy(alpha = alpha * 0.2f),
                    radius = radius * 0.7f,
                    center = center,
                )
            }
        }

        // Foreground Launcher Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Top status row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    UmpetinLogoBadge(size = 34.dp)
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                    )
                }

                // Default Launcher status / trigger chip
                Surface(
                    onClick = { onSetDefaultDialogVisible(true) },
                    shape = RoundedCornerShape(50),
                    color = if (isDefaultLauncher) {
                        EmeraldActive.copy(alpha = 0.14f)
                    } else {
                        ObsidianSurfaceElevated.copy(alpha = 0.85f)
                    },
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = if (isDefaultLauncher) {
                                EmeraldActive.copy(alpha = 0.45f)
                            } else {
                                ObsidianBorder
                            },
                            shape = RoundedCornerShape(50),
                        )
                        .testTag("launcher_default_home_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = if (isDefaultLauncher) {
                                Icons.Rounded.VerifiedUser
                            } else {
                                Icons.Rounded.Home
                            },
                            contentDescription = null,
                            tint = if (isDefaultLauncher) EmeraldActive else CrimsonBright,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (isDefaultLauncher) "Default" else "Set Default",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDefaultLauncher) EmeraldActive else TextPrimary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(52.dp))

            // Minimalist Clock & Date Widget
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.testTag("launcher_clock_widget"),
            ) {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-2).sp,
                    ),
                    color = TextPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(CrimsonPrimary),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }

            // Open double-tap canvas area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = ObsidianSurface.copy(alpha = 0.65f),
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .border(1.dp, ObsidianBorder.copy(alpha = 0.7f), RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = CrimsonBright,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.launcher_double_tap_hint),
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Essential Dock Shortcuts + App Drawer Button
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = ObsidianSurface.copy(alpha = 0.88f),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .border(1.dp, ObsidianBorder.copy(alpha = 0.9f), RoundedCornerShape(28.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DockShortcutItem(
                        icon = Icons.Rounded.Call,
                        label = stringResource(R.string.launcher_shortcut_phone),
                        tint = TextPrimary,
                        containerColor = ObsidianSurfaceElevated,
                        testTag = "dock_shortcut_phone",
                        onClick = { onLaunchShortcut(EssentialShortcut.PHONE) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.PhotoCamera,
                        label = stringResource(R.string.launcher_shortcut_camera),
                        tint = TextPrimary,
                        containerColor = ObsidianSurfaceElevated,
                        testTag = "dock_shortcut_camera",
                        onClick = { onLaunchShortcut(EssentialShortcut.CAMERA) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.Language,
                        label = stringResource(R.string.launcher_shortcut_browser),
                        tint = TextPrimary,
                        containerColor = ObsidianSurfaceElevated,
                        testTag = "dock_shortcut_browser",
                        onClick = { onLaunchShortcut(EssentialShortcut.BROWSER) },
                    )
                    DockShortcutItem(
                        icon = Icons.Rounded.Apps,
                        label = stringResource(R.string.launcher_drawer_label),
                        tint = Color.White,
                        containerColor = CrimsonPrimary,
                        testTag = "dock_app_drawer_button",
                        onClick = { onSetAppDrawerVisible(true) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CopyrightFooter(color = TextSecondary.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    // App Drawer Sheet (ONLY non-hidden apps)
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
            )
        }
    }

    // Default Launcher Prompt Dialog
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
                    text = stringResource(R.string.launcher_set_default_body),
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
}

@Composable
private fun DockShortcutItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    containerColor: Color,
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
                .size(52.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(
                    width = 1.dp,
                    color = if (containerColor == CrimsonPrimary) {
                        CrimsonBright.copy(alpha = 0.55f)
                    } else {
                        ObsidianBorder
                    },
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppDrawerSheetContent(
    visibleApps: List<InstalledApp>,
    onLaunchApp: (String) -> Unit,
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
            .fillMaxHeight(0.78f)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.launcher_drawer_label),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
            )
            Text(
                text = "${visibleApps.size} Aplikasi",
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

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

        Spacer(modifier = Modifier.height(14.dp))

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
        Spacer(modifier = Modifier.height(8.dp))
    }
}
