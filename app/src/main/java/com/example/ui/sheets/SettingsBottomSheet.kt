package com.example.ui.sheets

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.AppleSheetHandle
import com.example.ui.components.appleCard
import com.example.ui.components.appleClickable
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.theme.HahoTheme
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
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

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
        scrimColor = Color.Black.copy(alpha = if (colors.isDark) 0.65f else 0.36f),
        dragHandle = { AppleSheetHandle() },
        modifier = Modifier.testTag("settings_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // 1. Check for updates now + Last checked
            AppleSettingsSection {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(colors.accent)
                            .appleClickable(
                                enabled = !uiState.isRefreshing,
                                role = Role.Button,
                                onClick = onCheckNow
                            )
                            .testTag("settings_check_now_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (uiState.isRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.onAccent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.isRefreshing) {
                                    stringResource(R.string.cta_checking)
                                } else {
                                    stringResource(R.string.settings_check_updates)
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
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
                        text = lastCheckedLabel,
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = colors.textMuted,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 2. Updates Section (Background check frequency + Wi-Fi only)
            AppleSettingsSection(header = "UPDATES") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.settings_frequency_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary
                    )
                    AppleSegmentedControl(
                        options = CheckFrequency.entries.map { it to it.label },
                        selected = uiState.settings.checkFrequency,
                        onSelect = ::handleFrequencySelection,
                        tagPrefix = "freq"
                    )
                }

                HorizontalDivider(
                    color = colors.cardBorder,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = 14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = colors.accent,
                        modifier = Modifier.size(20.dp)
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
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.success,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = colors.strongBorder,
                            uncheckedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("settings_wifi_only_switch")
                    )
                }
            }

            // 3. System Install Capabilities
            AppleSettingsSection(header = "INSTALLS") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (uiState.supportsSilentUpdates) colors.success else colors.textMuted,
                        modifier = Modifier.size(20.dp)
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
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = 14.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Security,
                        contentDescription = null,
                        tint = if (uiState.canInstallUnknownApps) colors.success else colors.betaAmber,
                        modifier = Modifier.size(20.dp)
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
                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(percent = 50))
                            .background(colors.elevatedSurface)
                            .appleClickable(role = Role.Button, onClick = ::openUnknownSourcesSettings)
                            .padding(horizontal = 14.dp)
                            .testTag("settings_unknown_apps_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.settings_unknown_action),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.accent
                        )
                    }
                }
            }

            // 4. Appearance (System / Dark / Light)
            AppleSettingsSection(header = "APPEARANCE") {
                AppleSegmentedControl(
                    options = ThemeMode.entries.map { it to it.label },
                    selected = uiState.settings.themeMode,
                    onSelect = onThemeModeChange,
                    tagPrefix = "theme"
                )
            }

            // 5. Demo Mode
            AppleSettingsSection(header = "TESTING") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Science,
                        contentDescription = null,
                        tint = colors.betaAmber,
                        modifier = Modifier.size(20.dp)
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
                            checkedThumbColor = Color.White,
                            checkedTrackColor = colors.success,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = colors.strongBorder,
                            uncheckedBorderColor = Color.Transparent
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
                ),
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = colors.textMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            )
        }
    }
}

@Composable
private fun AppleSettingsSection(
    header: String? = null,
    content: @Composable () -> Unit
) {
    val colors = HahoTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (header != null) {
            Text(
                text = header,
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.6.sp
                ),
                color = colors.textMuted,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .appleCard(cornerRadius = 16.dp, elevation = 0.dp)
                .padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun <T> AppleSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    val colors = HahoTheme.colors
    val haptics = rememberHahoHaptics()
    val trackShape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(if (colors.isDark) colors.recessedWell else colors.elevatedSurface)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { idx, (value, label) ->
            val isSelected = value == selected
            val thumbShape = RoundedCornerShape(8.dp)
            val thumbBg = when {
                !isSelected -> Color.Transparent
                colors.isDark -> colors.elevatedSurface
                else -> Color.White
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .then(
                        if (isSelected && !colors.isDark) {
                            Modifier.shadow(
                                elevation = 2.dp,
                                shape = thumbShape,
                                ambientColor = Color.Black.copy(alpha = 0.10f),
                                spotColor = Color.Black.copy(alpha = 0.10f)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clip(thumbShape)
                    .background(thumbBg)
                    .appleClickable(
                        pressedScale = 0.96f,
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
                    text = label,
                    style = MaterialTheme.typography.labelMedium.tabular().copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) colors.textPrimary else colors.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
