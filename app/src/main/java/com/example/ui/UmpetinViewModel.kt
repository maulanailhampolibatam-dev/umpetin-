package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.EssentialShortcut
import com.example.data.InstalledApp
import com.example.data.UmpetinPreferences
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UmpetinDestination {
    data object Loading : UmpetinDestination
    data class PinSetup(val isChangingPin: Boolean = false) : UmpetinDestination
    data class AppSelector(val fromVault: Boolean = false) : UmpetinDestination
    data object LauncherHome : UmpetinDestination
    data object HiddenVault : UmpetinDestination
}

data class PinDialogState(
    val visible: Boolean = false,
    val enteredPin: String = "",
    val errorText: String? = null,
    val failedAttempts: Int = 0,
    val shakeTrigger: Int = 0,
    val lockoutSecondsRemaining: Int = 0,
)

data class UmpetinUiState(
    val destination: UmpetinDestination = UmpetinDestination.Loading,
    val hasPin: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val installedApps: List<InstalledApp> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val draftHiddenPackages: Set<String> = emptySet(),
    val isLoadingApps: Boolean = true,
    val isDefaultLauncher: Boolean = false,
    val defaultBannerDismissed: Boolean = false,
    val showDoubleTapHint: Boolean = false,
    val showDefaultLauncherDialog: Boolean = false,
    val showLauncherSettingsDialog: Boolean = false,
    val showAppDrawer: Boolean = false,
    val pinDialog: PinDialogState = PinDialogState(),
    val doubleTapPulseTrigger: Int = 0,
) {
    val visibleApps: List<InstalledApp>
        get() = installedApps.filterNot { hiddenPackages.contains(it.packageName) }

    val hiddenApps: List<InstalledApp>
        get() = installedApps.filter { hiddenPackages.contains(it.packageName) }
}

sealed interface UiMessage {
    data class Toast(val text: String) : UiMessage
}

class UmpetinViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = UmpetinPreferences(application)
    private val appRepository = AppRepository(application)

    private val _uiState = MutableStateFlow(UmpetinUiState())
    val uiState: StateFlow<UmpetinUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>()
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    private var lockoutJob: Job? = null

    init {
        bootstrap()
        observeSettings()
    }

    private fun bootstrap() {
        viewModelScope.launch {
            val initial = preferences.settingsFlow.first()
            val isDefault = appRepository.isDefaultLauncher()
            val nextDestination = when {
                !initial.hasPin -> UmpetinDestination.PinSetup(isChangingPin = false)
                !initial.onboardingCompleted -> UmpetinDestination.AppSelector(fromVault = false)
                else -> UmpetinDestination.LauncherHome
            }
            _uiState.update {
                it.copy(
                    destination = nextDestination,
                    hasPin = initial.hasPin,
                    onboardingCompleted = initial.onboardingCompleted,
                    hiddenPackages = initial.hiddenPackages,
                    draftHiddenPackages = initial.hiddenPackages,
                    isDefaultLauncher = isDefault,
                    defaultBannerDismissed = initial.defaultLauncherBannerDismissed,
                    showDoubleTapHint = initial.showDoubleTapHint,
                )
            }
            loadInstalledApps()
        }
    }

    private fun observeSettings() {
        viewModelScope.launch {
            preferences.settingsFlow.collect { stored ->
                _uiState.update { state ->
                    state.copy(
                        hasPin = stored.hasPin,
                        onboardingCompleted = stored.onboardingCompleted,
                        hiddenPackages = stored.hiddenPackages,
                        defaultBannerDismissed = stored.defaultLauncherBannerDismissed,
                        showDoubleTapHint = stored.showDoubleTapHint,
                    )
                }
            }
        }
    }

    fun refreshAppsAndLauncherRole() {
        val isDefault = appRepository.isDefaultLauncher()
        _uiState.update { it.copy(isDefaultLauncher = isDefault) }
        loadInstalledApps()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = appRepository.loadInstalledApps()
            _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
        }
    }

    fun savePin(pin: String, isChangingPin: Boolean) {
        viewModelScope.launch {
            preferences.savePin(pin)
            if (isChangingPin) {
                _uiState.update {
                    it.copy(destination = UmpetinDestination.HiddenVault)
                }
                _messages.emit(UiMessage.Toast("PIN Umpetin berhasil diperbarui"))
            } else {
                _uiState.update {
                    it.copy(
                        hasPin = true,
                        draftHiddenPackages = it.hiddenPackages,
                        destination = UmpetinDestination.AppSelector(fromVault = false),
                    )
                }
            }
        }
    }

    fun toggleDraftHiddenApp(packageName: String) {
        _uiState.update { state ->
            val updated = state.draftHiddenPackages.toMutableSet()
            if (!updated.add(packageName)) {
                updated.remove(packageName)
            }
            state.copy(draftHiddenPackages = updated)
        }
    }

    fun clearDraftSelection() {
        _uiState.update { it.copy(draftHiddenPackages = emptySet()) }
    }

    fun saveHiddenApps(fromVault: Boolean) {
        viewModelScope.launch {
            val selected = _uiState.value.draftHiddenPackages
            preferences.saveHiddenPackages(
                packages = selected,
                markOnboardingComplete = true,
            )
            val isDefault = appRepository.isDefaultLauncher()
            _uiState.update {
                it.copy(
                    hiddenPackages = selected,
                    onboardingCompleted = true,
                    isDefaultLauncher = isDefault,
                    showDefaultLauncherDialog = !fromVault && !isDefault,
                    destination = if (fromVault) {
                        UmpetinDestination.HiddenVault
                    } else {
                        UmpetinDestination.LauncherHome
                    },
                )
            }
            val msg = if (selected.isEmpty()) {
                "Tidak ada aplikasi yang disembunyikan"
            } else {
                "${selected.size} aplikasi disimpan di Ruang Rahasia"
            }
            _messages.emit(UiMessage.Toast(msg))
        }
    }

    fun openAppSelectorFromVault() {
        _uiState.update {
            it.copy(
                draftHiddenPackages = it.hiddenPackages,
                destination = UmpetinDestination.AppSelector(fromVault = true),
            )
        }
    }

    fun navigateBack() {
        val current = _uiState.value.destination
        when (current) {
            is UmpetinDestination.PinSetup -> {
                if (current.isChangingPin) {
                    _uiState.update { it.copy(destination = UmpetinDestination.HiddenVault) }
                }
            }
            is UmpetinDestination.AppSelector -> {
                if (current.fromVault) {
                    _uiState.update {
                        it.copy(
                            draftHiddenPackages = it.hiddenPackages,
                            destination = UmpetinDestination.HiddenVault,
                        )
                    }
                }
            }
            UmpetinDestination.HiddenVault -> lockVault()
            UmpetinDestination.LauncherHome -> {
                if (_uiState.value.showAppDrawer) {
                    setAppDrawerVisible(false)
                }
            }
            UmpetinDestination.Loading -> Unit
        }
    }

    fun onHomePressed() {
        // Returning via system Home button always closes drawer and locks the vault
        _uiState.update { state ->
            if (state.onboardingCompleted && state.hasPin) {
                state.copy(
                    destination = UmpetinDestination.LauncherHome,
                    showAppDrawer = false,
                    pinDialog = PinDialogState(),
                )
            } else {
                state
            }
        }
    }

    fun onHomeDoubleTap() {
        _uiState.update { state ->
            state.copy(
                doubleTapPulseTrigger = state.doubleTapPulseTrigger + 1,
                pinDialog = state.pinDialog.copy(
                    visible = true,
                    enteredPin = "",
                    errorText = null,
                ),
            )
        }
    }

    fun dismissPinDialog() {
        _uiState.update {
            it.copy(
                pinDialog = it.pinDialog.copy(
                    visible = false,
                    enteredPin = "",
                    errorText = null,
                ),
            )
        }
    }

    fun onPinDigitEntered(digit: String) {
        val currentDialog = _uiState.value.pinDialog
        if (currentDialog.lockoutSecondsRemaining > 0) return
        if (currentDialog.enteredPin.length >= 4) return

        val nextPin = currentDialog.enteredPin + digit
        _uiState.update {
            it.copy(
                pinDialog = it.pinDialog.copy(
                    enteredPin = nextPin,
                    errorText = null,
                ),
            )
        }
        if (nextPin.length == 4) {
            verifyEnteredPin(nextPin)
        }
    }

    fun onPinBackspace() {
        val currentDialog = _uiState.value.pinDialog
        if (currentDialog.enteredPin.isEmpty()) return
        _uiState.update {
            it.copy(
                pinDialog = it.pinDialog.copy(
                    enteredPin = currentDialog.enteredPin.dropLast(1),
                    errorText = null,
                ),
            )
        }
    }

    private fun verifyEnteredPin(candidatePin: String) {
        viewModelScope.launch {
            val isValid = preferences.verifyPin(candidatePin)
            if (isValid) {
                lockoutJob?.cancel()
                _uiState.update {
                    it.copy(
                        destination = UmpetinDestination.HiddenVault,
                        showAppDrawer = false,
                        pinDialog = PinDialogState(),
                    )
                }
            } else {
                val failures = _uiState.value.pinDialog.failedAttempts + 1
                if (failures >= 5) {
                    startLockoutCooldown(failures)
                } else {
                    _uiState.update {
                        it.copy(
                            pinDialog = it.pinDialog.copy(
                                enteredPin = "",
                                failedAttempts = failures,
                                shakeTrigger = it.pinDialog.shakeTrigger + 1,
                                errorText = "PIN salah ($failures/5). Silakan coba lagi.",
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun startLockoutCooldown(failures: Int) {
        lockoutJob?.cancel()
        lockoutJob = viewModelScope.launch {
            for (remaining in 15 downTo 1) {
                _uiState.update {
                    it.copy(
                        pinDialog = it.pinDialog.copy(
                            enteredPin = "",
                            failedAttempts = failures,
                            shakeTrigger = if (remaining == 15) {
                                it.pinDialog.shakeTrigger + 1
                            } else {
                                it.pinDialog.shakeTrigger
                            },
                            lockoutSecondsRemaining = remaining,
                            errorText = "Terlalu banyak percobaan. Tunggu $remaining detik.",
                        ),
                    )
                }
                delay(1_000L)
            }
            _uiState.update {
                it.copy(
                    pinDialog = it.pinDialog.copy(
                        failedAttempts = 0,
                        lockoutSecondsRemaining = 0,
                        errorText = null,
                    ),
                )
            }
        }
    }

    fun lockVault() {
        _uiState.update {
            it.copy(
                destination = UmpetinDestination.LauncherHome,
                showAppDrawer = false,
                pinDialog = PinDialogState(),
            )
        }
    }

    fun startChangePin() {
        _uiState.update {
            it.copy(destination = UmpetinDestination.PinSetup(isChangingPin = true))
        }
    }

    fun setAppDrawerVisible(visible: Boolean) {
        _uiState.update { it.copy(showAppDrawer = visible) }
    }

    fun setDefaultLauncherDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showDefaultLauncherDialog = visible) }
    }

    fun setLauncherSettingsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showLauncherSettingsDialog = visible) }
    }

    fun setShowDoubleTapHint(show: Boolean) {
        viewModelScope.launch {
            preferences.setShowDoubleTapHint(show)
            _uiState.update { it.copy(showDoubleTapHint = show) }
        }
    }

    fun dismissDefaultLauncherBanner() {
        viewModelScope.launch {
            preferences.setBannerDismissed(true)
            _uiState.update { it.copy(defaultBannerDismissed = true) }
        }
    }

    fun openDefaultLauncherSettings(): Boolean {
        _uiState.update {
            it.copy(
                showDefaultLauncherDialog = false,
                showLauncherSettingsDialog = false,
            )
        }
        return appRepository.openDefaultLauncherSettings()
    }

    fun getHomeSettingsIntent(): Intent = appRepository.createHomeSettingsIntent()

    fun launchApp(packageName: String) {
        val launched = appRepository.launchApp(packageName)
        if (!launched) {
            viewModelScope.launch {
                _messages.emit(UiMessage.Toast("Tidak dapat membuka aplikasi ini."))
            }
        }
    }

    fun launchEssentialShortcut(shortcut: EssentialShortcut) {
        val launched = appRepository.launchEssentialShortcut(shortcut)
        if (!launched) {
            viewModelScope.launch {
                _messages.emit(UiMessage.Toast("Aplikasi pintasan tidak tersedia di perangkat ini."))
            }
        }
    }
}
