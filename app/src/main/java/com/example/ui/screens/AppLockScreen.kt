package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.AppStrings
import com.example.security.AppLockManager
import com.example.ui.theme.SalahRadius
import com.example.ui.theme.SalahSpacing
import com.example.ui.theme.SalahTheme

@Composable
fun AppLockScreen(
    useBiometricLock: Boolean,
    strings: AppStrings,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val extended = SalahTheme.colors

    var enteredPin by remember { mutableStateOf("") }
    var wrongPinError by remember { mutableStateOf(false) }

    // Prevent hardware back button from bypassing the app lock screen
    BackHandler(enabled = true) { }

    fun triggerBiometric() {
        AppLockManager.showBiometricPrompt(
            context = context,
            title = strings.appLockTitle,
            subtitle = strings.appLockUnlockWithBiometric,
            negativeLabel = strings.cancel,
            onSuccess = onUnlocked,
            onError = { /* User cancelled or hardware unavailable; PIN remains available */ }
        )
    }

    LaunchedEffect(useBiometricLock) {
        if (useBiometricLock) {
            triggerBiometric()
        }
    }

    fun onDigit(digit: String) {
        if (enteredPin.length >= 4) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        wrongPinError = false
        val next = enteredPin + digit
        enteredPin = next
        if (next.length == 4) {
            if (AppLockManager.verifyPin(context, next)) {
                onUnlocked()
            } else {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                wrongPinError = true
                enteredPin = ""
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(extended.heroGradientStart, extended.heroGradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(SalahSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(SalahSpacing.lg)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
                modifier = Modifier.size(68.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = strings.appLockTitle,
                        tint = extended.goldHighlight,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = strings.appName,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = strings.appLockEnterPin,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )

            // 4 PIN Dots
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                repeat(4) { index ->
                    val filled = index < enteredPin.length
                    Surface(
                        color = if (filled) extended.goldHighlight else Color.White.copy(alpha = 0.22f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        modifier = Modifier.size(18.dp)
                    ) {}
                }
            }

            if (wrongPinError) {
                Text(
                    text = strings.appLockWrongPin,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFB4AB),
                    fontWeight = FontWeight.SemiBold
                )
            } else {
                Spacer(Modifier.height(16.dp))
            }

            // Keypad 1..9
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        row.forEach { digit ->
                            PinKeyButton(
                                label = digit,
                                testTag = "pin_key_$digit",
                                onClick = { onDigit(digit) }
                            )
                        }
                    }
                }
                // Bottom Row: Biometric, 0, Backspace
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
                        if (useBiometricLock) {
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .clickable { triggerBiometric() }
                                    .testTag("pin_biometric_btn")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Fingerprint,
                                        contentDescription = strings.appLockUnlockWithBiometric,
                                        tint = extended.goldHighlight,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }
                    PinKeyButton(
                        label = "0",
                        testTag = "pin_key_0",
                        onClick = { onDigit("0") }
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (enteredPin.isNotEmpty()) {
                                    enteredPin = enteredPin.dropLast(1)
                                }
                            }
                            .testTag("pin_backspace_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = strings.delete,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            if (useBiometricLock) {
                TextButton(onClick = { triggerBiometric() }) {
                    Text(
                        text = strings.appLockUnlockWithBiometric,
                        color = extended.goldHighlight
                    )
                }
            }
        }
    }
}

@Composable
private fun PinKeyButton(
    label: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = CircleShape,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
        modifier = Modifier
            .size(70.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
