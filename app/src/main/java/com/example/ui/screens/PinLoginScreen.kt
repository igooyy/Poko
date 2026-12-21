package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.R
import com.example.domain.MascotMood
import com.example.ui.components.AmountKeypad
import com.example.ui.components.MascotView
import com.example.ui.components.PinDots
import com.example.ui.components.PokoBackdrop
import com.example.ui.theme.LocalPokoColors
import com.example.util.BiometricHelper
import kotlinx.coroutines.delay

@Composable
fun PinLoginScreen(
    expectedPin: String,
    ownerName: String,
    onUnlocked: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val pokoColors = LocalPokoColors.current

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val canUseBiometric = remember(context) { BiometricHelper.canAuthenticate(context) }

    fun triggerBiometric() {
        if (activity != null && canUseBiometric) {
            BiometricHelper.showPrompt(
                activity = activity,
                onSuccess = onUnlocked,
                onError = { msg -> errorMessage = msg },
            )
        } else {
            errorMessage = "Biometrik belum tersedia di perangkat ini. Pakai PIN demo ya."
        }
    }

    LaunchedEffect(enteredPin) {
        if (enteredPin.length == 6) {
            if (enteredPin == expectedPin) {
                delay(120L)
                onUnlocked()
            } else {
                isError = true
                errorMessage = "PIN belum cocok. Demo PIN: $expectedPin"
                delay(550L)
                enteredPin = ""
                isError = false
            }
        }
    }

    PokoBackdrop(showFloatingOrnaments = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(20.dp))

            MascotView(
                mood = when {
                    isError -> MascotMood.SHOCKED
                    enteredPin.length == 6 -> MascotMood.PROUD
                    else -> MascotMood.HAPPY
                },
                size = 96.dp,
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Halo, ${ownerName.substringBefore(" ")}!",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Masukkan 6 digit PIN Poko untuk membuka dompet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .background(pokoColors.lime.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Mode Demo • PIN: $expectedPin",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = pokoColors.onLime,
                )
            }

            Spacer(Modifier.height(28.dp))

            PinDots(
                filledCount = enteredPin.length,
                totalCount = 6,
                isError = isError,
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = errorMessage ?: " ",
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.height(20.dp),
            )

            Spacer(Modifier.weight(1f))

            AmountKeypad(
                showTripleZero = false,
                onDigit = { digit ->
                    if (enteredPin.length < 6) {
                        errorMessage = null
                        enteredPin += digit.take(1)
                    }
                },
                onBackspace = {
                    if (enteredPin.isNotEmpty()) {
                        enteredPin = enteredPin.dropLast(1)
                        errorMessage = null
                    }
                },
                bottomLeftContent = {
                    IconButton(
                        onClick = { triggerBiometric() },
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("biometric_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fingerprint,
                            contentDescription = stringResource(R.string.cd_biometric),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                },
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
