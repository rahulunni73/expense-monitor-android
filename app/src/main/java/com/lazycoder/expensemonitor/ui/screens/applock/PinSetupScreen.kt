package com.lazycoder.expensemonitor.ui.screens.applock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.ui.components.CancelHeader
import com.lazycoder.expensemonitor.ui.components.PinDots
import com.lazycoder.expensemonitor.ui.components.PinPad
import com.lazycoder.expensemonitor.ui.theme.ExpenseRed

private enum class PinSetupStage { ENTER, CONFIRM }

@Composable
fun PinSetupScreen(
    onDone: () -> Unit,
    onCancel: () -> Unit,
    viewModel: PinSetupViewModel = hiltViewModel()
) {
    var stage by remember { mutableStateOf(PinSetupStage.ENTER) }
    var firstPin by remember { mutableStateOf("") }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            CancelHeader(
                title = if (stage == PinSetupStage.ENTER) "Create PIN" else "Confirm PIN",
                onCancel = onCancel
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    if (stage == PinSetupStage.ENTER) "Enter a 4-digit PIN" else "Re-enter your PIN to confirm",
                    style = MaterialTheme.typography.bodyLarge
                )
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
                                when (stage) {
                                    PinSetupStage.ENTER -> {
                                        firstPin = updated
                                        enteredPin = ""
                                        errorMessage = null
                                        stage = PinSetupStage.CONFIRM
                                    }
                                    PinSetupStage.CONFIRM -> {
                                        if (updated == firstPin) {
                                            viewModel.savePinAndEnable(updated, onDone)
                                        } else {
                                            errorMessage = "PINs didn't match. Try again."
                                            firstPin = ""
                                            enteredPin = ""
                                            stage = PinSetupStage.ENTER
                                        }
                                    }
                                }
                            }
                        }
                    },
                    onBackspace = { if (enteredPin.isNotEmpty()) enteredPin = enteredPin.dropLast(1) }
                )
            }
        }
    }
}
