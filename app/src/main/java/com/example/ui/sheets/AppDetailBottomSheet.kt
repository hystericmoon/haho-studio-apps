package com.example.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import com.example.ui.components.AppleSheetHandle
import com.example.ui.components.BetaPill
import com.example.ui.components.InlineInstallErrorBanner
import com.example.ui.components.NewReleasePill
import com.example.ui.components.appleCard
import com.example.ui.components.appleClickable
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
    val androidRelease = app.android
    val desktopRelease = app.desktop
    val shaCopiedMsg = stringResource(R.string.detail_sha_copied)
    val linkCopiedMsg = stringResource(R.string.detail_link_copied)
    val sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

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
        scrimColor = Color.Black.copy(alpha = if (colors.isDark) 0.65f else 0.36f),
        dragHandle = { AppleSheetHandle() },
        modifier = Modifier.testTag("app_detail_sheet")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
            ) {
                // 1. HEADER: 68dp squircle icon, Title, category, circular Share icon, CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        AppIconBadge(
                            app = app,
                            size = 68.dp,
                            cornerRadius = 16.dp
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = app.category,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                                if (app.isPrerelease) {
                                    BetaPill()
                                } else if (app.isNewRelease) {
                                    NewReleasePill()
                                }
                            }
                        }

                        if (app.shareUrl.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .appleClickable(
                                        pressedScale = 0.92f,
                                        role = Role.Button,
                                        onClick = ::shareApp
                                    )
                                    .testTag("detail_share_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.cardSurface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_app),
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Full-width Primary CTA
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

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(colors.accent)
                                .appleClickable(role = Role.Button) {
                                    if (isWeb) {
                                        openWebUrl(primaryDownload.url)
                                    } else {
                                        copyAndNotify(primaryDownload.label, primaryDownload.url, linkCopiedMsg)
                                    }
                                }
                                .testTag("detail_primary_desktop_cta"),
                            contentAlignment = Alignment.Center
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
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isWeb) {
                                        stringResource(R.string.detail_open_web_app)
                                    } else {
                                        stringResource(R.string.detail_copy_download_link)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                                    color = colors.onAccent
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Apple App Store Horizontal Spec Strip
                    val minSdkText = androidRelease?.let {
                        stringResource(
                            R.string.detail_min_sdk,
                            CatalogFormatters.formatMinAndroidVersion(it.minSdk)
                        )
                    }
                    val specColumns = buildList {
                        if (app.displayVersion.isNotBlank()) add("VERSION" to app.displayVersion)
                        if (androidRelease != null) {
                            add("SIZE" to CatalogFormatters.formatBytes(androidRelease.sizeBytes))
                            if (!minSdkText.isNullOrBlank()) add("REQUIRES" to minSdkText)
                            val date = CatalogFormatters.formatReleaseDate(androidRelease.releasedAt)
                            if (date.isNotBlank()) add("RELEASED" to date)
                        } else if (desktopRelease != null) {
                            val platformsText = app.platforms
                                .map { CatalogFormatters.formatPlatformLabel(it) }
                                .distinct()
                                .joinToString(", ")
                            if (platformsText.isNotBlank()) add("PLATFORMS" to platformsText)
                        }
                    }

                    if (specColumns.isNotEmpty()) {
                        HorizontalDivider(color = colors.cardBorder, thickness = 0.5.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            specColumns.forEachIndexed { idx, (label, value) ->
                                if (idx > 0) {
                                    VerticalDivider(
                                        color = colors.cardBorder,
                                        thickness = 0.5.dp,
                                        modifier = Modifier.height(26.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = colors.textMuted,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.labelMedium.tabular().copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = colors.cardBorder, thickness = 0.5.dp)
                    }

                    // Installed version + Silent updates status row
                    if ((item.isInstalled && item.installed != null && androidRelease != null) ||
                        (androidRelease != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (item.isInstalled && item.installed != null && androidRelease != null) {
                                val statusText = if (item.hasUpdate) {
                                    "${stringResource(R.string.detail_installed_version, item.installed.versionName)} → v${androidRelease.versionName}"
                                } else {
                                    "${stringResource(R.string.detail_installed_version, item.installed.versionName)} · ${stringResource(R.string.section_up_to_date)}"
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = if (item.hasUpdate) colors.accent else colors.success
                                )
                            }
                            if (androidRelease != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val isSilentReady = item.installed?.isInstalledByStore == true
                                SilentUpdateStatusBadge(silentReady = isSilentReady)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 2. SCREENSHOT / MINIMAL PREVIEW CAROUSEL
                ScreenshotCarousel(
                    app = app,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 3. GROUPED CONTENT CARDS (About, What's New, SHA-256, Desktop Links, Uninstall)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // About
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .appleCard(cornerRadius = 18.dp, elevation = 0.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.detail_about),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = app.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                    }

                    // What's New
                    if (androidRelease != null && androidRelease.changelog.isNotBlank()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .appleCard(cornerRadius = 18.dp, elevation = 0.dp)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.section_whats_new),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "Version ${androidRelease.versionName}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = colors.textMuted
                                )
                            }
                            Text(
                                text = androidRelease.changelog,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Verified SHA-256 Checksum
                    if (androidRelease != null && androidRelease.sha256.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .appleCard(cornerRadius = 18.dp, elevation = 0.dp)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_sha256_label),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = androidRelease.sha256,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.5.sp,
                                    color = colors.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(colors.elevatedSurface)
                                    .appleClickable(role = Role.Button) {
                                        copyAndNotify("SHA-256", androidRelease.sha256, shaCopiedMsg)
                                    }
                                    .padding(horizontal = 12.dp)
                                    .testTag("detail_copy_sha256"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_copy),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.accent
                                )
                            }
                        }
                    }

                    // Also on Desktop / Web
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

                    // Calm Apple-Red Uninstall Action
                    if (app.isAndroidInstallable && item.isInstalled && !app.isSelf) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .appleCard(
                                    cornerRadius = 16.dp,
                                    surfaceColor = colors.cardSurface,
                                    elevation = 0.dp
                                )
                                .appleClickable(role = Role.Button, onClick = onUninstall)
                                .testTag("detail_uninstall_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = colors.danger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.cta_uninstall),
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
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
                    containerColor = if (colors.isDark) colors.elevatedSurface else colors.textPrimary,
                    contentColor = if (colors.isDark) colors.textPrimary else Color.White,
                    shape = RoundedCornerShape(14.dp)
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
    val tint = if (silentReady) colors.success else colors.textSecondary
    val bg = if (silentReady) colors.successContainer else colors.elevatedSurface

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("detail_silent_update_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = if (silentReady) Icons.Rounded.AutoAwesome else Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = if (silentReady) {
                stringResource(R.string.detail_silent_updates_ready)
            } else {
                stringResource(R.string.detail_confirm_on_update)
            },
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint
        )
    }
}

@Composable
private fun ScreenshotCarousel(
    app: AppEntry,
    modifier: Modifier = Modifier
) {
    val accent = parseAccentHex(app.accentHex)
    val captions = listOf("Overview", "Workspace", "Controls")

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (app.screenshots.isNotEmpty()) {
            itemsIndexed(app.screenshots) { idx, url ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = HahoTheme.colors.cardSurface,
                    border = BorderStroke(0.5.dp, HahoTheme.colors.cardBorder),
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
            itemsIndexed(captions) { idx, caption ->
                MinimalDevicePreviewCard(
                    app = app,
                    accent = accent,
                    caption = caption,
                    variantIndex = idx
                )
            }
        }
    }
}

@Composable
private fun MinimalDevicePreviewCard(
    app: AppEntry,
    accent: Color,
    caption: String,
    variantIndex: Int
) {
    val colors = HahoTheme.colors
    val cardShape = RoundedCornerShape(18.dp)
    val topBg = if (colors.isDark) {
        lerp(accent, Color(0xFF1C1C1E), 0.82f)
    } else {
        lerp(accent, Color.White, 0.88f)
    }
    val bottomBg = if (colors.isDark) {
        Color(0xFF1C1C1E)
    } else {
        Color.White
    }
    val barTint = if (colors.isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }

    Surface(
        shape = cardShape,
        color = bottomBg,
        border = BorderStroke(0.5.dp, colors.cardBorder),
        modifier = Modifier
            .width(if (app.isDesktopOnly) 220.dp else 184.dp)
            .height(132.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(topBg, bottomBg)))
                .padding(14.dp)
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
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (colors.isDark) lerp(accent, Color.White, 0.35f) else accent
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.7f))
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (variantIndex == 1) 0.56f else 0.74f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(barTint)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.14f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (variantIndex == 2) 1.3f else 0.8f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(barTint)
                        )
                    }
                }

                Text(
                    text = app.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted,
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .appleCard(cornerRadius = 18.dp, elevation = 0.dp)
            .padding(16.dp)
            .testTag("desktop_links_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )

        downloads.forEachIndexed { index, dl ->
            if (index > 0) {
                HorizontalDivider(color = colors.cardBorder, thickness = 0.5.dp)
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
                                text = sizeFormatted,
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
                    val pillShape = RoundedCornerShape(percent = 50)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(pillShape)
                            .background(colors.elevatedSurface)
                            .appleClickable(role = Role.Button) { onCopyLink(dl) }
                            .padding(horizontal = 12.dp)
                            .testTag("copy_link_${dl.platform}_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = colors.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.detail_copy_download_link),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (isWeb) {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(pillShape)
                                .background(colors.accent)
                                .appleClickable(role = Role.Button) { onOpenWeb(dl) }
                                .padding(horizontal = 16.dp)
                                .testTag("open_web_${dl.platform}_$index"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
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
                                    text = stringResource(R.string.cta_open),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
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

private fun iconForPlatform(platform: String): ImageVector = when (platform.lowercase()) {
    "windows" -> Icons.Rounded.DesktopWindows
    "macos" -> Icons.Rounded.LaptopMac
    "linux" -> Icons.Rounded.Terminal
    "web" -> Icons.Rounded.Language
    else -> Icons.Rounded.Computer
}
