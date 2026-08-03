package com.lazycoder.expensemonitor.ui.screens.applock

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.ui.components.PinDots
import com.lazycoder.expensemonitor.ui.components.PinPad
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed

/** A pure overlay, not a nav destination — rendered on top of AppNavHost by MainActivity
 * whenever AppLockViewModel.shouldShowLockScreen is true, so it can sit above whatever
 * the current back stack is showing without disturbing it. */
@Composable
fun LockScreen(viewModel: LockScreenViewModel = hiltViewModel()) {
    BackHandler(enabled = true) {
        // Consumed — the lock screen can't be dismissed via the system back button.
    }

    val context = LocalContext.current
    val biometricAvailable = remember { hasBiometricCapability(context) }
    var showPinEntry by remember { mutableStateOf(!biometricAvailable) }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val biometricPrompt = remember(context) {
        BiometricPrompt(
            context as FragmentActivity,
            ContextCompat.getMainExecutor(context),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    viewModel.markUnlocked()
                }

                // Any failure/cancel/timeout falls through to PIN automatically — the
                // screen behind the prompt otherwise looked confusingly inert, since
                // nothing indicated the attempt had ended.
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    showPinEntry = true
                }
            }
        )
    }
    val promptInfo = remember {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock ExpenseMonitor")
            .setNegativeButtonText("Cancel")
            .build()
    }

    LaunchedEffect(showPinEntry) {
        if (!showPinEntry && biometricAvailable) {
            biometricPrompt.authenticate(promptInfo)
        }
    }

    Scaffold { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (showPinEntry) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Enter your PIN", style = MaterialTheme.typography.titleLarge)
                    errorMessage?.let {
                        Text(it, color = ExpenseRed, modifier = Modifier.padding(top = 8.dp))
                    }
                    PinDots(filledCount = enteredPin.length, modifier = Modifier.padding(vertical = 32.dp))
                    PinPad(
                        onDigitEntered = { digit ->
                            if (enteredPin.length < 4) {
                                val updated = enteredPin + digit
                                enteredPin = updated
                                if (updated.length == 4) {
                                    errorMessage = if (viewModel.verifyPin(updated)) null else "Incorrect PIN"
                                    enteredPin = ""
                                }
                            }
                        },
                        onBackspace = { if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1) }
                    )
                    if (biometricAvailable) {
                        TextButton(
                            onClick = { showPinEntry = false },
                            modifier = Modifier.padding(top = 16.dp)
                        ) { Text("Use Biometrics Instead") }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Fingerprint, contentDescription = null, modifier = Modifier.size(48.dp))
                    Text(
                        "Unlock ExpenseMonitor",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
                    )
                    Text(
                        "Use your fingerprint or face to continue",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 32.dp)
                    )
                    Button(
                        onClick = { biometricPrompt.authenticate(promptInfo) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Unlock with Biometrics") }
                    TextButton(onClick = { showPinEntry = true }) { Text("Use PIN Instead") }
                }
            }
        }
    }
}

private fun hasBiometricCapability(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(BIOMETRIC_STRONG or BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS
