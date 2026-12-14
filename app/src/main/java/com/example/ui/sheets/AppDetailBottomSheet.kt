package com.example.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppEntry
import com.example.data.model.AppInstallState
import com.example.data.model.CatalogFormatters
import com.example.data.model.DesktopDownload
import com.example.data.model.StoreAppItem
import com.example.data.model.UrlSafety
import com.example.ui.components.AppActionButton
import com.example.ui.components.AppIconBadge
import com.example.ui.components.BetaPill
import com.example.ui.components.HardwareLedDot
import com.example.ui.components.HardwareSheetGrip
import com.example.ui.components.InlineInstallErrorBanner
import com.example.ui.components.NewReleasePill
import com.example.ui.components.TactileKeycap
import com.example.ui.components.hardwareModule
import com.example.ui.components.recessedWell
import com.example.ui.components.rememberHahoHaptics
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.parseAccentHex
import com.example.ui.theme.tabular
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppDetailBottomSheet(
    item: StoreAppItem,
    onDismiss: () -> Unit,
    onInstallOrUpdate: () -> Unit,
    onOpenApp: () -> Unit,
    onCancelInstall: () -> Unit,
    onUninstall: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = HahoTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHahoHaptics()
    val localSnackbarHostState = remember { SnackbarHostState() }
    val app = item.entry
    val accent = remember(app.accentHex) { parseAccentHex(app.accentHex) }
    val androidRelease = app.android
    val desktopRelease = app.desktop
    val shaCopiedMsg = stringResource(R.string.detail_sha_copied)
    val linkCopiedMsg = stringResource(R.string.detail_link_copied)
    val sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)

    fun copyAndNotify(label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        haptics.tap()
        scope.launch {
            localSnackbarHostState.currentSnackbarData?.dismiss()
            localSnackbarHostState.showSnackbar(
                message = toastMessage,
                duration = SnackbarDuration.Short
            )
        }
    }

    fun openWebUrl(url: String) {
        if (!UrlSafety.isSafeHttpsUrl(url)) return
        val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun shareApp() {
        val url = app.shareUrl
        if (url.isBlank()) return
        val message = context.getString(R.string.share_app_message, app.name, app.tagline, url)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, app.name)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(
            sendIntent,
            context.getString(R.string.share_app_chooser, app.name)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(chooser) }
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
        modifier = Modifier.testTag("app_detail_sheet")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
            ) {
                // 1. HEADER: 64dp cartridge icon, Name, badges, physical Share keycap, spec strip, primary keycap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        AppIconBadge(
                            app = app,
                            size = 62.dp,
                            cornerRadius = 12.dp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                CategoryStamp(category = app.category)
                                if (app.isPrerelease) {
                                    BetaPill()
                                } else if (app.isNewRelease) {
                                    NewReleasePill()
                                }
                            }
                        }

                        if (app.shareUrl.isNotBlank()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            TactileKeycap(
                                onClick = ::shareApp,
                                containerColor = colors.cardSurface,
                                borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.8f else 0.5f),
                                lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                                cornerRadius = 9.dp,
                                lipDepth = 2.5.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.cd_share_app),
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Recessed technical specification readout strip
                    val minSdkText = androidRelease?.let {
                        stringResource(
                            R.string.detail_min_sdk,
                            CatalogFormatters.formatMinAndroidVersion(it.minSdk)
                        )
                    }
                    val metaParts = buildList {
                        if (app.displayVersion.isNotBlank()) add(app.displayVersion.uppercase())
                        if (androidRelease != null) {
                            add(CatalogFormatters.formatBytes(androidRelease.sizeBytes).uppercase())
                            val date = CatalogFormatters.formatReleaseDate(androidRelease.releasedAt)
                            if (date.isNotBlank()) add(date.uppercase())
                            if (!minSdkText.isNullOrBlank()) add(minSdkText.uppercase())
                        } else if (desktopRelease != null) {
                            val platformsText = app.platforms
                                .map { CatalogFormatters.formatPlatformLabel(it).uppercase() }
                                .distinct()
                                .joinToString(" · ")
                            if (platformsText.isNotBlank()) add(platformsText)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .recessedWell(cornerRadius = 8.dp)
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = metaParts.joinToString("  /  "),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = colors.textSecondary
                            )
                            if (item.isInstalled && item.installed != null && androidRelease != null) {
                                val statusText = if (item.hasUpdate) {
                                    "${stringResource(R.string.detail_installed_version, item.installed.versionName)}  →  v${androidRelease.versionName}"
                                } else {
                                    "${stringResource(R.string.detail_installed_version, item.installed.versionName)}  ·  ${stringResource(R.string.section_up_to_date)}"
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    HardwareLedDot(
                                        color = if (item.hasUpdate) colors.accent else colors.success,
                                        size = 6.dp
                                    )
                                    Text(
                                        text = statusText.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.tabular().copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (item.hasUpdate) colors.accent else colors.success
                                    )
                                }
                            }
                        }
                    }

                    // Silent updates status badge on Android 12+ for Android installable apps
                    if (androidRelease != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val isSilentReady = item.installed?.isInstalledByStore == true
                        SilentUpdateStatusBadge(silentReady = isSilentReady)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Full-width Primary Hardware Keycap CTA
                    if (app.isAndroidInstallable) {
                        AppActionButton(
                            item = item,
                            onInstallOrUpdate = onInstallOrUpdate,
                            onOpen = onOpenApp,
                            onCancel = onCancelInstall,
                            onOpenLinks = {},
                            fullWidth = true
                        )
                        val errorState = item.installState as? AppInstallState.Error
                        if (errorState != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            InlineInstallErrorBanner(message = errorState.message)
                        }
                    } else if (desktopRelease != null && desktopRelease.downloads.isNotEmpty()) {
                        val webDownload = desktopRelease.downloads.firstOrNull {
                            it.platform.equals("web", ignoreCase = true)
                        }
                        val primaryDownload = webDownload ?: desktopRelease.downloads.first()
                        val isWeb = primaryDownload.platform.equals("web", ignoreCase = true)

                        TactileKeycap(
                            onClick = {
                                if (isWeb) {
                                    openWebUrl(primaryDownload.url)
                                } else {
                                    copyAndNotify(primaryDownload.label, primaryDownload.url, linkCopiedMsg)
                                }
                            },
                            containerColor = colors.accent,
                            borderColor = lerp(colors.accent, Color.Black, 0.25f),
                            lipColor = lerp(colors.accent, Color.Black, 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detail_primary_desktop_cta")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isWeb) {
                                        Icons.AutoMirrored.Rounded.OpenInNew
                                    } else {
                                        Icons.Rounded.ContentCopy
                                    },
                                    contentDescription = null,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isWeb) {
                                        stringResource(R.string.detail_open_web_app).uppercase()
                                    } else {
                                        stringResource(R.string.detail_copy_download_link).uppercase()
                                    },
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = colors.onAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 2. HORIZONTAL SCREENSHOT / HARDWARE SCHEMATIC CAROUSEL
                ScreenshotCarousel(
                    app = app,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 3. DESCRIPTION + WHAT'S NEW + SHA-256 + DESKTOP + UNINSTALL
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // ABOUT MODULE
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .hardwareModule(cornerRadius = 12.dp, lipDepth = 2.dp)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "01 · ${stringResource(R.string.detail_about).uppercase()}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.8.sp,
                                color = colors.textMuted
                            )
                            Text(
                                text = app.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                        }
                    }

                    // WHAT'S NEW MODULE
                    if (androidRelease != null && androidRelease.changelog.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .hardwareModule(
                                    cornerRadius = 12.dp,
                                    surfaceColor = colors.cardSurface,
                                    borderColor = colors.cardBorder,
                                    lipDepth = 2.dp
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NewReleases,
                                            contentDescription = null,
                                            tint = colors.accent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "02 · ${stringResource(R.string.section_whats_new).uppercase()}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            letterSpacing = 0.8.sp,
                                            color = colors.textPrimary
                                        )
                                    }
                                    Text(
                                        text = "V${androidRelease.versionName}",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = colors.accent
                                    )
                                }
                                Text(
                                    text = androidRelease.changelog,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                        }
                    }

                    // 4. "Verified by Haho Studio · SHA-256" PLATE WITH RECESSED HEX LCD + COPY KEYCAP
                    if (androidRelease != null && androidRelease.sha256.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .hardwareModule(
                                    cornerRadius = 12.dp,
                                    surfaceColor = colors.cardSurface,
                                    borderColor = colors.cardBorder,
                                    lipDepth = 2.dp
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VerifiedUser,
                                            contentDescription = null,
                                            tint = colors.success,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.detail_sha256_label).uppercase(),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            letterSpacing = 0.6.sp,
                                            color = colors.textPrimary
                                        )
                                    }
                                    HardwareLedDot(color = colors.success, size = 6.dp)
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .recessedWell(cornerRadius = 7.dp)
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Text(
                                            text = androidRelease.sha256,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 11.sp,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    TactileKeycap(
                                        onClick = {
                                            copyAndNotify("SHA-256", androidRelease.sha256, shaCopiedMsg)
                                        },
                                        containerColor = colors.elevatedSurface,
                                        borderColor = colors.strongBorder.copy(alpha = if (colors.isDark) 0.8f else 0.5f),
                                        lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                                        cornerRadius = 7.dp,
                                        lipDepth = 2.dp,
                                        modifier = Modifier
                                            .height(38.dp)
                                            .testTag("detail_copy_sha256")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = stringResource(R.string.cd_copy_sha),
                                                tint = colors.textPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = stringResource(R.string.detail_copy).uppercase(),
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                color = colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. "ALSO ON DESKTOP" / "AVAILABLE ON DESKTOP & WEB" PLATE
                    if (desktopRelease != null && desktopRelease.downloads.isNotEmpty()) {
                        DesktopLinksCard(
                            title = if (app.isAndroidInstallable) {
                                stringResource(R.string.detail_also_on_desktop)
                            } else {
                                stringResource(R.string.detail_available_desktop_web)
                            },
                            downloads = desktopRelease.downloads,
                            onCopyLink = { dl ->
                                copyAndNotify(dl.label, dl.url, linkCopiedMsg)
                            },
                            onOpenWeb = { dl -> openWebUrl(dl.url) }
                        )
                    }

                    // 6. EMERGENCY-STOP VERMILION UNINSTALL KEYCAP
                    if (app.isAndroidInstallable && item.isInstalled && !app.isSelf) {
                        Spacer(modifier = Modifier.height(2.dp))
                        TactileKeycap(
                            onClick = onUninstall,
                            containerColor = colors.dangerContainer,
                            borderColor = colors.danger,
                            lipColor = lerp(colors.danger, Color.Black, 0.5f),
                            cornerRadius = 9.dp,
                            lipDepth = 2.5.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("detail_uninstall_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = colors.danger,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.cta_uninstall).uppercase(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.6.sp,
                                    color = colors.danger
                                )
                            }
                        }
                    }
                }
            }

            // Sheet-scoped SnackbarHost
            SnackbarHost(
                hostState = localSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.highContrastButton,
                    contentColor = colors.onHighContrastButton,
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }
    }
}

@Composable
private fun SilentUpdateStatusBadge(
    silentReady: Boolean
) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(6.dp)
    val tint = if (silentReady) colors.success else colors.textSecondary
    val bg = if (silentReady) colors.successContainer else colors.elevatedSurface
    val borderColor = if (silentReady) colors.success else colors.cardBorder

    Row(
        modifier = Modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("detail_silent_update_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        HardwareLedDot(color = tint, size = 6.dp)
        Icon(
            imageVector = if (silentReady) Icons.Rounded.AutoAwesome else Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = if (silentReady) {
                stringResource(R.string.detail_silent_updates_ready).uppercase()
            } else {
                stringResource(R.string.detail_confirm_on_update).uppercase()
            },
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.4.sp,
            color = tint
        )
    }
}

@Composable
private fun CategoryStamp(category: String) {
    val colors = HahoTheme.colors
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(colors.elevatedSurface)
            .border(1.dp, colors.cardBorder, shape)
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = category.uppercase(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
            color = colors.textSecondary
        )
    }
}

@Composable
private fun ScreenshotCarousel(
    app: AppEntry,
    modifier: Modifier = Modifier
) {
    val accent = parseAccentHex(app.accentHex)
    val schematics = listOf("01 · OVERVIEW", "02 · WORKSPACE", "03 · CONTROLS")

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (app.screenshots.isNotEmpty()) {
            itemsIndexed(app.screenshots) { idx, url ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HahoTheme.colors.recessedWell,
                    border = BorderStroke(1.25.dp, HahoTheme.colors.cardBorder),
                    modifier = Modifier
                        .width(220.dp)
                        .height(144.dp)
                ) {
                    AsyncImage(
                        model = url,
                        contentDescription = "${app.name} screenshot ${idx + 1}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        } else {
            itemsIndexed(schematics) { idx, caption ->
                HardwareSchematicCard(
                    app = app,
                    accent = accent,
                    caption = caption,
                    variantIndex = idx
                )
            }
        }
    }
}

/**
 * Technical blueprint / LCD schematic preview card (zero blurry glass orbs).
 */
@Composable
private fun HardwareSchematicCard(
    app: AppEntry,
    accent: Color,
    caption: String,
    variantIndex: Int
) {
    val colors = HahoTheme.colors
    val cardShape = RoundedCornerShape(10.dp)
    val screenBg = if (colors.isDark) Color(0xFF0D0F12) else Color(0xFF1A1C20)
    val gridLine = Color.White.copy(alpha = 0.06f)
    val isDesktopPreview = app.isDesktopOnly

    Surface(
        shape = cardShape,
        color = screenBg,
        border = BorderStroke(1.25.dp, colors.strongBorder),
        modifier = Modifier
            .width(if (isDesktopPreview) 224.dp else 190.dp)
            .height(136.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    val step = 18.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(gridLine, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(gridLine, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                }
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent, RoundedCornerShape(3.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = caption,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            color = lerp(accent, Color.White, 0.45f)
                        )
                    }
                    HardwareLedDot(color = accent, size = 6.dp)
                }

                // Wireframe technical layout blocks
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (variantIndex == 1) 0.55f else 0.78f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent.copy(alpha = if (variantIndex == 0) 0.25f else 0.12f))
                                .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (variantIndex == 2) 1.3f else 0.8f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(4.dp))
                        )
                    }
                }

                Text(
                    text = app.name.uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    color = Color.White.copy(alpha = 0.70f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DesktopLinksCard(
    title: String,
    downloads: List<DesktopDownload>,
    onCopyLink: (DesktopDownload) -> Unit,
    onOpenWeb: (DesktopDownload) -> Unit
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
            .testTag("desktop_links_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                letterSpacing = 0.8.sp,
                color = colors.textMuted
            )

            downloads.forEachIndexed { index, dl ->
                if (index > 0) {
                    HorizontalDivider(
                        color = colors.cardBorder,
                        thickness = 1.dp
                    )
                }

                val isWeb = dl.platform.equals("web", ignoreCase = true)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = iconForPlatform(dl.platform),
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dl.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            val sizeFormatted = dl.sizeBytes?.let { CatalogFormatters.formatBytes(it) }
                            if (sizeFormatted != null) {
                                Text(
                                    text = sizeFormatted.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = colors.textMuted
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TactileKeycap(
                            onClick = { onCopyLink(dl) },
                            containerColor = colors.elevatedSurface,
                            borderColor = colors.cardBorder,
                            lipColor = if (colors.isDark) Color(0xFF0A0B0D) else colors.cardBorder,
                            cornerRadius = 7.dp,
                            lipDepth = 2.dp,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("copy_link_${dl.platform}_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.detail_copy_download_link).uppercase(),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (isWeb) {
                            TactileKeycap(
                                onClick = { onOpenWeb(dl) },
                                containerColor = colors.accent,
                                borderColor = lerp(colors.accent, Color.Black, 0.25f),
                                lipColor = lerp(colors.accent, Color.Black, 0.45f),
                                cornerRadius = 7.dp,
                                lipDepth = 2.dp,
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("open_web_${dl.platform}_$index")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        tint = colors.onAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = stringResource(R.string.cta_open).uppercase(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = colors.onAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun iconForPlatform(platform: String): ImageVector = when (platform.lowercase()) {
    "windows" -> Icons.Rounded.DesktopWindows
    "macos" -> Icons.Rounded.LaptopMac
    "linux" -> Icons.Rounded.Terminal
    "web" -> Icons.Rounded.Language
    else -> Icons.Rounded.Computer
}
