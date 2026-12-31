package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CopyrightFooter
import com.example.ui.components.PinDotsIndicator
import com.example.ui.components.PinKeypad
import com.example.ui.components.UmpetinLogoBadge
import com.example.ui.theme.CrimsonGlow
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PinSetupScreen(
    isChangingPin: Boolean,
    onPinConfirmed: (String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    if (isChangingPin) {
        BackHandler(onBack = onNavigateBack)
    }

    var firstPin by remember { mutableStateOf<String?>(null) }
    var currentInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }

    val mismatchError = stringResource(R.string.pin_setup_error_mismatch)
    val isConfirmStep = firstPin != null

    val stepLabel = if (isConfirmStep) {
        stringResource(R.string.pin_setup_step_two)
    } else {
        stringResource(R.string.pin_setup_step_one)
    }

    val title = when {
        isConfirmStep -> stringResource(R.string.pin_setup_title_confirm)
        isChangingPin -> stringResource(R.string.pin_change_title)
        else -> stringResource(R.string.pin_setup_title_create)
    }

    val subtitle = when {
        isConfirmStep -> stringResource(R.string.pin_setup_subtitle_confirm)
        isChangingPin -> stringResource(R.string.pin_change_subtitle)
        else -> stringResource(R.string.pin_setup_subtitle_create)
    }

    fun handleDigit(digit: String) {
        if (currentInput.length >= 4) return
        errorText = null
        val updated = currentInput + digit
        currentInput = updated

        if (updated.length == 4) {
            if (firstPin == null) {
                firstPin = updated
                currentInput = ""
            } else if (firstPin == updated) {
                onPinConfirmed(updated)
            } else {
                errorText = mismatchError
                shakeTrigger += 1
                firstPin = null
                currentInput = ""
            }
        }
    }

    fun handleBackspace() {
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            errorText = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        CrimsonGlow,
                        Color.Transparent,
                    ),
                    radius = 750f,
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        if (isChangingPin) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("pin_setup_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                UmpetinLogoBadge(size = 76.dp)

                Spacer(modifier = Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(CrimsonGlow)
                        .border(1.dp, CrimsonPrimary.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = stepLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CrimsonPrimary,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedContent(
                    targetState = title to subtitle,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "pin_setup_header",
                ) { (t, s) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = t,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = s,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                PinDotsIndicator(
                    pinLength = currentInput.length,
                    isError = errorText != null,
                    shakeTrigger = shakeTrigger,
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (errorText != null) {
                        Text(
                            text = errorText.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorRose,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("pin_setup_error_text"),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PinKeypad(
                onDigitClick = ::handleDigit,
                onBackspaceClick = ::handleBackspace,
                onSecondaryAction = if (isConfirmStep) {
                    {
                        firstPin = null
                        currentInput = ""
                        errorText = null
                    }
                } else {
                    null
                },
                secondaryIcon = if (isConfirmStep) {
                    {
                        Text(
                            text = "Ulang",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                } else {
                    null
                },
                secondaryTestTag = "pin_setup_reset_button",
            )

            Spacer(modifier = Modifier.height(16.dp))

            CopyrightFooter()
        }
    }
}
