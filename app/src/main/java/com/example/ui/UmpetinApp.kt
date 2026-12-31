package com.example.ui

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.PinVerifyDialog
import com.example.ui.components.UmpetinLogoBadge
import com.example.ui.screens.AppSelectorScreen
import com.example.ui.screens.HiddenVaultScreen
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.PinSetupScreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.UmpetinTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp

@Composable
fun UmpetinApp(
    viewModel: UmpetinViewModel,
    isHomeLauncher: Boolean = false,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            when (message) {
                is UiMessage.Toast -> {
                    Toast.makeText(context, message.text, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    UmpetinTheme {
        Crossfade(
            targetState = state.destination,
            animationSpec = tween(durationMillis = 220),
            label = "umpetin_destination",
        ) { destination ->
            when (destination) {
                UmpetinDestination.Loading -> {
                    LoadingSplashScreen()
                }

                is UmpetinDestination.PinSetup -> {
                    PinSetupScreen(
                        isChangingPin = destination.isChangingPin,
                        onPinConfirmed = { pin ->
                            viewModel.savePin(pin, isChangingPin = destination.isChangingPin)
                        },
                        onNavigateBack = viewModel::navigateBack,
                    )
                }

                is UmpetinDestination.AppSelector -> {
                    AppSelectorScreen(
                        installedApps = state.installedApps,
                        selectedPackages = state.draftHiddenPackages,
                        isLoading = state.isLoadingApps,
                        fromVault = destination.fromVault,
                        onTogglePackage = viewModel::toggleDraftHiddenApp,
                        onClearSelection = viewModel::clearDraftSelection,
                        onSave = { viewModel.saveHiddenApps(fromVault = destination.fromVault) },
                        onNavigateBack = viewModel::navigateBack,
                    )
                }

                UmpetinDestination.LauncherHome -> {
                    LauncherHomeScreen(
                        visibleApps = state.visibleApps,
                        useSystemWallpaper = isHomeLauncher,
                        isDefaultLauncher = state.isDefaultLauncher,
                        showDoubleTapHint = state.showDoubleTapHint,
                        showDefaultLauncherDialog = state.showDefaultLauncherDialog,
                        showLauncherSettingsDialog = state.showLauncherSettingsDialog,
                        showAppDrawer = state.showAppDrawer,
                        onDoubleTap = viewModel::onHomeDoubleTap,
                        onLaunchApp = viewModel::launchApp,
                        onLaunchShortcut = viewModel::launchEssentialShortcut,
                        onSetAppDrawerVisible = viewModel::setAppDrawerVisible,
                        onSetDefaultDialogVisible = viewModel::setDefaultLauncherDialogVisible,
                        onSetLauncherSettingsDialogVisible = viewModel::setLauncherSettingsDialogVisible,
                        onToggleDoubleTapHint = viewModel::setShowDoubleTapHint,
                        onOpenDefaultLauncherSettings = { viewModel.openDefaultLauncherSettings() },
                    )
                }

                UmpetinDestination.HiddenVault -> {
                    HiddenVaultScreen(
                        hiddenApps = state.hiddenApps,
                        onLaunchApp = viewModel::launchApp,
                        onManageHiddenApps = viewModel::openAppSelectorFromVault,
                        onChangePin = viewModel::startChangePin,
                        onLockVault = viewModel::lockVault,
                    )
                }
            }
        }

        // Global Double-Tap PIN Verification Overlay
        PinVerifyDialog(
            state = state.pinDialog,
            onDigitClick = viewModel::onPinDigitEntered,
            onBackspaceClick = viewModel::onPinBackspace,
            onDismiss = viewModel::dismissPinDialog,
        )
    }
}

@Composable
private fun LoadingSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            UmpetinLogoBadge(size = 84.dp)
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = CrimsonPrimary,
                strokeWidth = 2.5.dp,
            )
        }
    }
}
