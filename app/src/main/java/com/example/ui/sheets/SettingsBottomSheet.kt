package com.example.ui.sheets

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.BuildConfig
import com.example.R
import com.example.data.model.CatalogFormatters
import com.example.data.model.CheckFrequency
import com.example.data.model.ThemeMode
import com.example.ui.StoreUiState
import com.example.ui.components.HardwareSheetGrip
import com.example.ui.components.TactileKeycap
import com.example.ui.components.hardwareModule
import com.example.ui.components.recessedWell
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.components.tactilePress
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.tabular

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: StoreUiState,
    onDismiss: () -> Unit,
    onCheckNow: () -> Unit,
    onFrequencyChange: (CheckFrequency) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDemoModeChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = HahoTheme.colors
    val context = LocalContext.current
    val haptics = rememberHahoHaptics()
    val sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Graceful no-op whether granted or denied; preference already saved */ }

    fun handleFrequencySelection(frequency: CheckFrequency) {
        onFrequencyChange(frequency)
        if (frequency != CheckFrequency.MANUAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    fun openUnknownSourcesSettings() {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                "package:${context.packageName}".toUri()
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = colors.background,
        contentColor = colors.textPrimary,
        scrimColor = Color.Black.copy(alpha = if (colors.isDark) 0.72f else 0.45f),
        dragHandle = {
            HardwareSheetGrip(accentColor = colors.accent)
        },
        modifier = Modifier.testTag("settings_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "SYSTEM CONFIGURATION",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = colors.accent
                )
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary
                )
            }

            // 01. CATALOG SYNC
            SettingsModulePlate(sectionCode = "01 · CATALOG SYNC") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TactileKeycap(
                        onClick = onCheckNow,
                        enabled = !uiState.isRefreshing,
                        containerColor = colors.accent,
                        borderColor = lerp(colors.accent, Color.Black, 0.25f),
                        lipColor = lerp(colors.accent, Color.Black, 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("settings_check_now_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.onAccent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isRefreshing) {
                                    stringResource(R.string.cta_checking).uppercase()
                                } else {
                                    stringResource(R.string.settings_check_updates).uppercase()
                                },
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.6.sp,
                                color = colors.onAccent
                            )
                        }
                    }

                    val lastCheckedLabel = uiState.settings.lastCheckedEpochMs?.let { epoch ->
                        stringResource(
                            R.string.settings_last_checked,
                            CatalogFormatters.formatCheckedTimestamp(epoch)
                        )
                    } ?: stringResource(R.string.settings_last_checked_never)

                    Text(
                        text = lastCheckedLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = colors.textMuted,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 02. BACKGROUND CHECKS + WI-FI ONLY
            SettingsModulePlate(sectionCode = "02 · SCHEDULER") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.settings_frequency_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    HardwareRockerSelectorRow(
                        options = CheckFrequency.entries.map { it to it.label },
                        selected = uiState.settings.checkFrequency,
                        onSelect = ::handleFrequencySelection,
                        tagPrefix = "freq"
                    )
                }

                HorizontalDivider(
                    color = colors.cardBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_wifi_only),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_wifi_only_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = uiState.settings.wifiOnly,
                        onCheckedChange = {
                            haptics.selection()
                            onWifiOnlyChange(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.recessedWell,
                            uncheckedBorderColor = colors.cardBorder
                        ),
                        modifier = Modifier.testTag("settings_wifi_only_switch")
                    )
                }
            }

            // 03. SYSTEM CAPABILITIES
            SettingsModulePlate(sectionCode = "03 · INSTALL ENGINE") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (uiState.supportsSilentUpdates) colors.success else colors.textMuted,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_silent_updates),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (uiState.supportsSilentUpdates) {
                                stringResource(R.string.settings_silent_supported)
                            } else {
                                stringResource(R.string.settings_silent_unsupported)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.supportsSilentUpdates) colors.success else colors.textMuted
                        )
                    }
                    Icon(
                        imageVector = if (uiState.supportsSilentUpdates) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.Info
                        },
                        contentDescription = null,
                        tint = if (uiState.supportsSilentUpdates) colors.success else colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                HorizontalDivider(
                    color = colors.cardBorder,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (uiState.canInstallUnknownApps) colors.success else colors.betaAmber,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_unknown_apps),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (uiState.canInstallUnknownApps) {
                                stringResource(R.string.settings_unknown_allowed)
                            } else {
                                stringResource(R.string.settings_unknown_needed)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (uiState.canInstallUnknownApps) colors.success else colors.betaAmber
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TactileKeycap(
                        onClick = ::openUnknownSourcesSettings,
                        containerColor = colors.elevatedSurface,
                        borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.8f else 0.5f),
                        lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                        cornerRadius = 7.dp,
                        lipDepth = 2.dp,
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("settings_unknown_apps_button")
                    ) {
                        Text(
                            text = stringResource(R.string.settings_unknown_action).uppercase(),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                    }
                }
            }

            // 04. CHASSIS THEME
            SettingsModulePlate(sectionCode = "04 · CHASSIS FINISH") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DarkMode,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = stringResource(R.string.settings_appearance),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                HardwareRockerSelectorRow(
                    options = ThemeMode.entries.map { it to it.label },
                    selected = uiState.settings.themeMode,
                    onSelect = onThemeModeChange,
                    tagPrefix = "theme"
                )
            }

            // 05. DEMO MODE
            SettingsModulePlate(sectionCode = "05 · SIMULATION") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = colors.betaAmber,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_demo_mode),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = stringResource(R.string.settings_demo_mode_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = uiState.effectiveDemoMode,
                        onCheckedChange = {
                            haptics.selection()
                            onDemoModeChange(it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent,
                            uncheckedThumbColor = colors.textSecondary,
                            uncheckedTrackColor = colors.recessedWell,
                            uncheckedBorderColor = colors.cardBorder
                        ),
                        modifier = Modifier.testTag("settings_demo_mode_switch")
                    )
                }
            }

            Text(
                text = stringResource(
                    R.string.settings_version_footer,
                    BuildConfig.VERSION_NAME,
                    BuildConfig.VERSION_CODE
                ).uppercase(),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun SettingsModulePlate(
    sectionCode: String,
    content: @Composable () -> Unit
) {
    val colors = HahoTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .hardwareModule(
                cornerRadius = 12.dp,
                surfaceColor = colors.cardSurface,
                borderColor = colors.cardBorder,
                lipDepth = 2.dp
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Text(
                text = sectionCode,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = colors.textMuted
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun <T> HardwareRockerSelectorRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    val colors = HahoTheme.colors
    val haptics = rememberHahoHaptics()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .recessedWell(cornerRadius = 9.dp)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, (value, label) ->
            val isSelected = value == selected
            val itemShape = RoundedCornerShape(6.dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(itemShape)
                    .background(if (isSelected) colors.highContrastButton else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(1.dp, colors.highContrastButton, itemShape)
                        } else {
                            Modifier
                        }
                    )
                    .tactilePress(
                        travelDp = 1.dp,
                        role = Role.RadioButton,
                        hapticOnClick = false
                    ) {
                        if (!isSelected) {
                            haptics.selection()
                            onSelect(value)
                        }
                    }
                    .testTag("${tagPrefix}_option_$idx"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label.uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = if (isSelected) colors.onHighContrastButton else colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
