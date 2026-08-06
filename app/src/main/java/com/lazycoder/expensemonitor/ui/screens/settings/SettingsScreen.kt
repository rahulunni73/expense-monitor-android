package com.lazycoder.expensemonitor.ui.screens.settings

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lazycoder.expensemonitor.notifications.hasNotificationPermission
import com.lazycoder.expensemonitor.ui.screens.settings.components.LeadTimePickerDialog
import com.lazycoder.expensemonitor.ui.screens.settings.components.ReminderTimePickerDialog
import com.lazycoder.expensemonitor.ui.theme.AppThemePreset
import com.lazycoder.expensemonitor.ui.theme.DuskAccentLight
import com.lazycoder.expensemonitor.ui.theme.LagoonAccent
import com.lazycoder.expensemonitor.ui.theme.MidnightAccentLight
import com.lazycoder.expensemonitor.ui.theme.NoirAccentLight
import com.lazycoder.expensemonitor.ui.theme.OnyxAccentDark
import com.lazycoder.expensemonitor.ui.theme.SageAccentLight
import com.lazycoder.expensemonitor.ui.theme.SlateAccentLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenPinSetup: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showLeadTimeDialog by remember { mutableStateOf(false) }
    var showReminderTimeDialog by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.setEmiRemindersEnabled(true) }

    LaunchedEffect(Unit) {
        viewModel.onScreenEntered(hasNotificationPermission(context))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            SectionHeader("Appearance", topPadding = 16.dp)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    ThemePresetRow(
                        label = "Midnight",
                        swatch = MidnightAccentLight,
                        selected = state.themePreset == AppThemePreset.MIDNIGHT,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.MIDNIGHT) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Noir",
                        swatch = NoirAccentLight,
                        selected = state.themePreset == AppThemePreset.NOIR,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.NOIR) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Dusk",
                        swatch = DuskAccentLight,
                        selected = state.themePreset == AppThemePreset.DUSK,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.DUSK) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Slate",
                        swatch = SlateAccentLight,
                        selected = state.themePreset == AppThemePreset.SLATE,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.SLATE) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Sage",
                        swatch = SageAccentLight,
                        selected = state.themePreset == AppThemePreset.SAGE,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.SAGE) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Lagoon",
                        swatch = LagoonAccent,
                        selected = state.themePreset == AppThemePreset.LAGOON,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.LAGOON) }
                    )
                    HorizontalDivider()
                    ThemePresetRow(
                        label = "Onyx",
                        swatch = OnyxAccentDark,
                        selected = state.themePreset == AppThemePreset.ONYX,
                        onClick = { viewModel.onThemeSelected(AppThemePreset.ONYX) }
                    )
                }
            }

            SectionHeader("Preferences")
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(label = "Currency") {
                    Text("INR (₹)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionHeader("Features")
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(label = "Debts Tab") {
                    Switch(checked = state.debtsTabEnabled, onCheckedChange = viewModel::onDebtsTabToggled)
                }
            }

            SectionHeader("Home Screen Cards")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(label = "Net Balance") {
                        Switch(checked = state.homeCardNetBalanceEnabled, onCheckedChange = viewModel::onHomeCardNetBalanceToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Spent Today") {
                        Switch(checked = state.homeCardSpentTodayEnabled, onCheckedChange = viewModel::onHomeCardSpentTodayToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "EMI & Chit Funds") {
                        Switch(checked = state.homeCardEmiChitEnabled, onCheckedChange = viewModel::onHomeCardEmiChitToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Debts") {
                        Switch(checked = state.homeCardDebtsEnabled, onCheckedChange = viewModel::onHomeCardDebtsToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Today vs. Average") {
                        Switch(checked = state.homeCardTodayVsAverageEnabled, onCheckedChange = viewModel::onHomeCardTodayVsAverageToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Top Category") {
                        Switch(checked = state.homeCardTopCategoryEnabled, onCheckedChange = viewModel::onHomeCardTopCategoryToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Upcoming Due") {
                        Switch(checked = state.homeCardUpcomingDueEnabled, onCheckedChange = viewModel::onHomeCardUpcomingDueToggled)
                    }
                    HorizontalDivider()
                    SettingsRow(label = "Budget Pace") {
                        Switch(checked = state.homeCardBudgetPaceEnabled, onCheckedChange = viewModel::onHomeCardBudgetPaceToggled)
                    }
                }
            }

            SectionHeader("Notifications")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(label = "EMI Reminders") {
                        Switch(
                            checked = state.emiRemindersEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    if (hasNotificationPermission(context)) {
                                        viewModel.setEmiRemindersEnabled(true)
                                    } else {
                                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    viewModel.setEmiRemindersEnabled(false)
                                }
                            }
                        )
                    }
                    if (state.emiRemindersEnabled) {
                        HorizontalDivider()
                        SettingsRow(label = "Loans") {
                            Switch(checked = state.loansEnabled, onCheckedChange = viewModel::onLoansReminderToggled)
                        }
                        HorizontalDivider()
                        SettingsRow(label = "Credit Cards") {
                            Switch(checked = state.creditCardsEnabled, onCheckedChange = viewModel::onCreditCardsReminderToggled)
                        }
                        HorizontalDivider()
                        SettingsRow(label = "Chit Funds") {
                            Switch(checked = state.chitFundsEnabled, onCheckedChange = viewModel::onChitFundsReminderToggled)
                        }
                        HorizontalDivider()
                        SettingsRow(label = "Remind Me", onClick = { showLeadTimeDialog = true }) {
                            Text(leadDaysLabel(state.leadDays), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        HorizontalDivider()
                        SettingsRow(label = "Reminder Time", onClick = { showReminderTimeDialog = true }) {
                            Text(reminderTimeLabel(state.reminderHour, state.reminderMinute), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            SectionHeader("Security")
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(label = "App Lock") {
                    Switch(
                        checked = state.appLockEnabled,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (viewModel.hasExistingPin()) {
                                    viewModel.enableAppLock()
                                } else {
                                    onOpenPinSetup()
                                }
                            } else {
                                viewModel.disableAppLock()
                            }
                        }
                    )
                }
            }

            SectionHeader("Premium")
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(label = "Cloud Sync") {
                    Text("Locked", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            SectionHeader("About")
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                SettingsRow(label = "Version") {
                    Text(state.appVersion, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }

    if (showLeadTimeDialog) {
        LeadTimePickerDialog(
            selectedDays = state.leadDays,
            onDismiss = { showLeadTimeDialog = false },
            onSelect = viewModel::onLeadDaysSelected
        )
    }

    if (showReminderTimeDialog) {
        ReminderTimePickerDialog(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onDismiss = { showReminderTimeDialog = false },
            onConfirm = { hour, minute ->
                viewModel.onReminderTimeSelected(hour, minute)
                showReminderTimeDialog = false
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, topPadding: Dp = 24.dp) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = topPadding, bottom = 8.dp)
    )
}

@Composable
private fun SettingsRow(
    label: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label)
        trailing()
    }
}

@Composable
private fun ThemePresetRow(
    label: String,
    swatch: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, modifier = Modifier.padding(start = 4.dp).weight(1f))
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(swatch, CircleShape)
        )
    }
}

private fun leadDaysLabel(days: Int): String = when (days) {
    0 -> "Same day"
    1 -> "1 day before"
    else -> "$days days before"
}

private fun reminderTimeLabel(hour: Int, minute: Int): String {
    val period = if (hour < 12) "AM" else "PM"
    val hour12 = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "%d:%02d %s".format(hour12, minute, period)
}
