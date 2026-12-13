package com.example.ui.sheets

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.BottomSheetDefaults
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
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppEntry
import com.example.data.model.CatalogFormatters
import com.example.data.model.DesktopDownload
import com.example.data.model.StoreAppItem
import com.example.data.model.UrlSafety
import com.example.ui.components.AppActionButton
import com.example.ui.components.AppIconBadge
import com.example.ui.components.BetaPill
import com.example.ui.theme.HahoTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.parseAccentHex
import com.example.ui.theme.tabular
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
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
    val localSnackbarHostState = remember { SnackbarHostState() }
    val app = item.entry
    val androidRelease = app.android
    val desktopRelease = app.desktop
    val shaCopiedMsg = stringResource(R.string.detail_sha_copied)
    val linkCopiedMsg = stringResource(R.string.detail_link_copied)

    fun copyAndNotify(label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardSurface,
        contentColor = colors.textPrimary,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = colors.cardBorder)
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
                // 1. HEADER: 64dp icon, Name, category badge, version + size + release date, full-width primary CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIconBadge(
                            app = app,
                            size = 64.dp,
                            cornerRadius = 18.dp
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = app.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CategoryBadge(category = app.category)
                                if (app.isPrerelease) {
                                    BetaPill()
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metadata strip (version + size + release date + min Android version, tabular numbers)
                    val minSdkText = androidRelease?.let {
                        stringResource(
                            R.string.detail_min_sdk,
                            CatalogFormatters.formatMinAndroidVersion(it.minSdk)
                        )
                    }
                    val metaParts = buildList {
                        if (app.displayVersion.isNotBlank()) add(app.displayVersion)
                        if (androidRelease != null) {
                            add(CatalogFormatters.formatBytes(androidRelease.sizeBytes))
                            val date = CatalogFormatters.formatReleaseDate(androidRelease.releasedAt)
                            if (date.isNotBlank()) add(date)
                            if (!minSdkText.isNullOrBlank()) add(minSdkText)
                        } else if (desktopRelease != null) {
                            val platformsText = app.platforms
                                .map { CatalogFormatters.formatPlatformLabel(it) }
                                .distinct()
                                .joinToString(" • ")
                            if (platformsText.isNotBlank()) add(platformsText)
                        }
                    }

                    Text(
                        text = metaParts.joinToString("  •  "),
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = colors.textSecondary
                    )

                    if (item.isInstalled && item.installed != null && androidRelease != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val statusText = if (item.hasUpdate) {
                            "${stringResource(R.string.detail_installed_version, item.installed.versionName)}  →  v${androidRelease.versionName}"
                        } else {
                            "${stringResource(R.string.detail_installed_version, item.installed.versionName)}  •  ${stringResource(R.string.section_up_to_date)}"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = if (item.hasUpdate) colors.accent else colors.success
                        )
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
                    } else if (desktopRelease != null && desktopRelease.downloads.isNotEmpty()) {
                        val webDownload = desktopRelease.downloads.firstOrNull {
                            it.platform.equals("web", ignoreCase = true)
                        }
                        val primaryDownload = webDownload ?: desktopRelease.downloads.first()
                        val isWeb = primaryDownload.platform.equals("web", ignoreCase = true)
                        val buttonShape = RoundedCornerShape(percent = 50)

                        Surface(
                            shape = buttonShape,
                            color = colors.accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(buttonShape)
                                .clickable(role = Role.Button) {
                                    if (isWeb) {
                                        openWebUrl(primaryDownload.url)
                                    } else {
                                        copyAndNotify(primaryDownload.label, primaryDownload.url, linkCopiedMsg)
                                    }
                                }
                                .testTag("detail_primary_desktop_cta")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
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
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                    color = colors.onAccent
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. HORIZONTAL SCREENSHOT CAROUSEL
                ScreenshotCarousel(
                    app = app,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 3. FULL DESCRIPTION + BORDERED WHAT'S NEW CARD
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.detail_about),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.textPrimary
                        )
                        Text(
                            text = app.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary
                        )
                    }

                    if (androidRelease != null && androidRelease.changelog.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.elevatedSurface.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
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
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.section_whats_new),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.textPrimary
                                        )
                                    }
                                    Text(
                                        text = "v${androidRelease.versionName}",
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
                    }

                    // 4. SHA-256 VERIFICATION ROW (Android apps)
                    if (androidRelease != null && androidRelease.sha256.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.background.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = colors.success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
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
                                val copyShape = RoundedCornerShape(percent = 50)
                                Surface(
                                    shape = copyShape,
                                    color = colors.elevatedSurface,
                                    border = BorderStroke(1.dp, colors.cardBorder),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(copyShape)
                                        .clickable(role = Role.Button) {
                                            copyAndNotify("SHA-256", androidRelease.sha256, shaCopiedMsg)
                                        }
                                        .testTag("detail_copy_sha256")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_sha),
                                            tint = colors.textPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.detail_copy),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = colors.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. "ALSO ON DESKTOP" / "AVAILABLE ON DESKTOP & WEB" CARD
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

                    // 6. SUBTLE OUTLINED RED UNINSTALL BUTTON (installed non-self Android apps)
                    if (app.isAndroidInstallable && item.isInstalled && !app.isSelf) {
                        Spacer(modifier = Modifier.height(4.dp))
                        val uninstallShape = RoundedCornerShape(14.dp)
                        Surface(
                            shape = uninstallShape,
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, colors.danger.copy(alpha = 0.50f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(uninstallShape)
                                .clickable(role = Role.Button) {
                                    onUninstall()
                                }
                                .testTag("detail_uninstall_button")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = colors.danger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.cta_uninstall),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.danger
                                )
                            }
                        }
                    }
                }
            }

            // Sheet-scoped SnackbarHost so copy confirmations appear right above the sheet
            SnackbarHost(
                hostState = localSnackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.elevatedSurface,
                    contentColor = colors.textPrimary,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryBadge(category: String) {
    val colors = HahoTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.elevatedSurface)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = category,
            style = MaterialTheme.typography.labelSmall,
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
    val placeholders = listOf("Overview", "Workspace", "Controls")

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (app.screenshots.isNotEmpty()) {
            itemsIndexed(app.screenshots) { idx, url ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HahoTheme.colors.background,
                    border = BorderStroke(1.dp, HahoTheme.colors.cardBorder),
                    modifier = Modifier
                        .width(220.dp)
                        .height(148.dp)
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
            itemsIndexed(placeholders) { idx, caption ->
                DevicePreviewPlaceholderCard(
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
private fun DevicePreviewPlaceholderCard(
    app: AppEntry,
    accent: Color,
    caption: String,
    variantIndex: Int
) {
    val cardShape = RoundedCornerShape(16.dp)
    val deepSurface = lerp(accent, Color(0xFF0A0E16), 0.86f)
    val midSurface = lerp(accent, Color(0xFF131A28), 0.78f)
    val isDesktopPreview = app.isDesktopOnly

    Surface(
        shape = cardShape,
        color = deepSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = Modifier
            .width(if (isDesktopPreview) 224.dp else 188.dp)
            .height(142.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(midSurface, deepSurface)
                    )
                )
                .drawBehind {
                    val glowX = when (variantIndex) {
                        0 -> size.width * 0.2f
                        1 -> size.width * 0.8f
                        else -> size.width * 0.5f
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.26f), Color.Transparent),
                            center = Offset(glowX, size.height * 0.25f),
                            radius = size.width * 0.75f
                        ),
                        radius = size.width * 0.75f,
                        center = Offset(glowX, size.height * 0.25f)
                    )
                }
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Miniature top chrome
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(3) { dotIdx ->
                            Box(
                                modifier = Modifier
                                    .size(if (isDesktopPreview) 6.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (dotIdx == 0) accent.copy(alpha = 0.85f)
                                        else Color.White.copy(alpha = 0.22f)
                                    )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accent.copy(alpha = 0.20f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = caption,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = lerp(accent, Color.White, 0.45f)
                        )
                    }
                }

                // Stylized UI wireframe preview blocks
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (variantIndex == 1) 0.55f else 0.72f)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White.copy(alpha = 0.20f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = if (variantIndex == 0) 0.24f else 0.14f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(if (variantIndex == 2) 1.3f else 0.8f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                        )
                    }
                }

                // Footer label
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.72f),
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.elevatedSurface.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("desktop_links_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.textPrimary
            )

            downloads.forEachIndexed { index, dl ->
                if (index > 0) {
                    HorizontalDivider(color = colors.cardBorder, thickness = 1.dp)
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
                                style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.5.sp),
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
                        Surface(
                            shape = pillShape,
                            color = colors.cardSurface,
                            border = BorderStroke(1.dp, colors.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp)
                                .clip(pillShape)
                                .clickable(role = Role.Button) { onCopyLink(dl) }
                                .testTag("copy_link_${dl.platform}_$index")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.detail_copy_download_link),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (isWeb) {
                            Surface(
                                shape = pillShape,
                                color = colors.accentContainer,
                                border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(pillShape)
                                    .clickable(role = Role.Button) { onOpenWeb(dl) }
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
                                        tint = colors.onAccentContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.detail_open_web_app),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = colors.onAccentContainer,
                                        maxLines = 1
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
    "macos" -> Icons.Rounded.LaptopMac
    "windows" -> Icons.Rounded.DesktopWindows
    "linux" -> Icons.Rounded.Terminal
    "web" -> Icons.Rounded.Language
    else -> Icons.Rounded.Computer
}
