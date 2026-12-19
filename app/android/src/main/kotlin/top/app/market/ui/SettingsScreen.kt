package top.app.market.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.theme.ThemeColorMode
import top.app.market.domain.model.theme.ThemeColorSource
import top.app.market.domain.model.theme.ThemePaletteStyle
import top.app.market.resources.Res
import top.app.market.resources.*
import top.app.market.resources.about
import top.app.market.resources.available_updates
import top.app.market.resources.check_for_updates
import top.app.market.resources.check_update_failed
import top.app.market.resources.clipboard_link_detect
import top.app.market.resources.downloading_apps
import top.app.market.resources.ignored_apps
import top.app.market.resources.installer_section
import top.app.market.resources.installed_apps
import top.app.market.resources.language
import top.app.market.resources.manual_update
import top.app.market.resources.nav_settings
import top.app.market.resources.prefetch_app_details
import top.app.market.resources.saved_packages
import top.app.market.resources.search_sources
import top.app.market.resources.settings_section_download_install
import top.app.market.resources.show_app_comments
import top.app.market.resources.show_promotions
import top.app.market.resources.show_same_developer
import top.app.market.resources.theme
import top.app.market.resources.theme_accent_default
import top.app.market.resources.theme_amoled
import top.app.market.resources.theme_color_source
import top.app.market.resources.theme_color_source_custom
import top.app.market.resources.theme_color_source_default
import top.app.market.resources.theme_color_source_monet
import top.app.market.resources.theme_dark_mode
import top.app.market.resources.theme_dark_mode_dark
import top.app.market.resources.theme_dark_mode_light
import top.app.market.resources.theme_dark_mode_system
import top.app.market.resources.theme_palette_neutral
import top.app.market.resources.theme_palette_tonal_spot
import top.app.market.resources.theme_palette_vibrant
import top.app.market.resources.theme_palette_expressive
import top.app.market.resources.theme_summary
import top.app.market.resources.today_source
import top.app.market.resources.update_history
import top.app.market.resources.update_source
import top.app.market.resources.category_source
import top.app.market.viewmodel.AppUpdateEvent
import top.app.market.viewmodel.AppUpdateViewModel
import top.app.market.viewmodel.InstallerSettingsViewModel
import top.app.market.viewmodel.ThemeSettingsViewModel
import top.app.market.viewmodel.UpdatesViewModel
import top.app.market.domain.model.installer.InstallerMode

@Composable
fun SettingsScreen(
    onOpenInstalled: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenManualUpdate: () -> Unit,
    onOpenIgnored: () -> Unit,
    onOpenUpdateHistory: () -> Unit,
    onOpenDeviceProfile: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeVm = koinViewModel<ThemeSettingsViewModel>()
    val updateVm = koinViewModel<UpdatesViewModel>()
    val installerVm = koinViewModel<InstallerSettingsViewModel>()
    val appUpdateVm = koinViewModel<AppUpdateViewModel>()
    val theme by themeVm.uiState.collectAsStateWithLifecycle()
    val todaySource by updateVm.todaySource.collectAsStateWithLifecycle()
    val categorySource by updateVm.categorySource.collectAsStateWithLifecycle()
    val updateSource by updateVm.updateSource.collectAsStateWithLifecycle()
    val installer by installerVm.uiState.collectAsStateWithLifecycle()
    val checking by appUpdateVm.isChecking.collectAsStateWithLifecycle()
    val newRelease by appUpdateVm.newRelease.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "0.0.0"
    }

    LaunchedEffect(Unit) {
        appUpdateVm.events.collect { event ->
            val message = when (event) {
                is AppUpdateEvent.AlreadyLatest -> getString(Res.string.already_latest_version)
                is AppUpdateEvent.CheckFailed -> event.message ?: getString(Res.string.check_update_failed)
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    val updateSources = AppSource.entries.filter { it.capabilities.supportsUpdates }
    val todaySources = AppSource.entries.filter { it.capabilities.supportsTodayFeed }

    MarketContentFrame(modifier = modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            MarketPageHeader(
                title = stringResource(Res.string.nav_settings),
                subtitle = stringResource(Res.string.theme_summary),
            )
        }
        item {
            SettingsCard(title = stringResource(Res.string.theme)) {
                Text(stringResource(Res.string.theme_section_appearance), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = theme.colorMode == ThemeColorMode.SYSTEM,
                        onClick = { themeVm.setColorMode(ThemeColorMode.SYSTEM) },
                        label = { Text(stringResource(Res.string.theme_dark_mode_system)) },
                    )
                    FilterChip(
                        selected = theme.colorMode == ThemeColorMode.LIGHT,
                        onClick = { themeVm.setColorMode(ThemeColorMode.LIGHT) },
                        label = { Text(stringResource(Res.string.theme_dark_mode_light)) },
                    )
                    FilterChip(
                        selected = theme.colorMode == ThemeColorMode.DARK,
                        onClick = { themeVm.setColorMode(ThemeColorMode.DARK) },
                        label = { Text(stringResource(Res.string.theme_dark_mode_dark)) },
                    )
                }
                Text(stringResource(Res.string.theme_color_source), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = theme.colorSource == ThemeColorSource.DEFAULT,
                        onClick = { themeVm.setColorSource(ThemeColorSource.DEFAULT) },
                        label = { Text(stringResource(Res.string.theme_color_source_default)) },
                    )
                    FilterChip(
                        selected = theme.colorSource == ThemeColorSource.MONET,
                        onClick = { themeVm.setColorSource(ThemeColorSource.MONET) },
                        label = { Text(stringResource(Res.string.theme_color_source_monet)) },
                    )
                    FilterChip(
                        selected = theme.colorSource == ThemeColorSource.CUSTOM,
                        onClick = { themeVm.setColorSource(ThemeColorSource.CUSTOM) },
                        label = { Text(stringResource(Res.string.theme_color_source_custom)) },
                    )
                }
                if (theme.colorSource == ThemeColorSource.CUSTOM) {
                    SeedColorRow(selected = theme.seedColor) { themeVm.setSeedColor(it) }
                }
                Text(stringResource(Res.string.theme_palette_style), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaletteChip(theme.paletteStyle, ThemePaletteStyle.TONAL_SPOT, stringResource(Res.string.theme_palette_tonal_spot)) { themeVm.setPaletteStyle(it) }
                    PaletteChip(theme.paletteStyle, ThemePaletteStyle.VIBRANT, stringResource(Res.string.theme_palette_vibrant)) { themeVm.setPaletteStyle(it) }
                    PaletteChip(theme.paletteStyle, ThemePaletteStyle.EXPRESSIVE, stringResource(Res.string.theme_palette_expressive)) { themeVm.setPaletteStyle(it) }
                    PaletteChip(theme.paletteStyle, ThemePaletteStyle.NEUTRAL, stringResource(Res.string.theme_palette_neutral)) { themeVm.setPaletteStyle(it) }
                }
                SwitchRow(
                    title = stringResource(Res.string.theme_amoled),
                    subtitle = stringResource(Res.string.theme_amoled_summary),
                    checked = theme.amoledDark,
                    onCheckedChange = themeVm::setAmoledDark,
                )
            }
        }
        item {
            SettingsCard(title = stringResource(Res.string.content_source)) {
                SourceChips(
                    label = stringResource(Res.string.today_source),
                    sources = todaySources,
                    selected = todaySource,
                    onSelect = updateVm::setTodaySource,
                )
                SourceChips(
                    label = stringResource(Res.string.category_source),
                    sources = AppSource.CategorySources,
                    selected = categorySource,
                    onSelect = updateVm::setCategorySource,
                )
                SourceChips(
                    label = stringResource(Res.string.update_source),
                    sources = updateSources,
                    selected = updateSource,
                    onSelect = updateVm::setUpdateSource,
                )
                SourceChips(
                    label = stringResource(Res.string.search_sources),
                    sources = AppSource.entries,
                    selected = updateVm.searchSources.collectAsStateWithLifecycle().value.firstOrNull(),
                    onSelect = updateVm::setSearchSource,
                )
            }
        }
        item {
            SettingsCard(title = stringResource(Res.string.settings_section_details)) {
                SwitchRow(
                    title = stringResource(Res.string.show_app_comments),
                    checked = updateVm.showAppComments.collectAsStateWithLifecycle().value,
                    onCheckedChange = updateVm::setShowAppComments,
                )
                SwitchRow(
                    title = stringResource(Res.string.show_same_developer),
                    checked = updateVm.showSameDeveloper.collectAsStateWithLifecycle().value,
                    onCheckedChange = updateVm::setShowSameDeveloper,
                )
                SwitchRow(
                    title = stringResource(Res.string.show_promotions),
                    checked = updateVm.showPromotions.collectAsStateWithLifecycle().value,
                    onCheckedChange = updateVm::setShowPromotions,
                )
                SwitchRow(
                    title = stringResource(Res.string.prefetch_app_details),
                    checked = updateVm.prefetchAppDetails.collectAsStateWithLifecycle().value,
                    onCheckedChange = updateVm::setPrefetchAppDetails,
                )
                SwitchRow(
                    title = stringResource(Res.string.clipboard_link_detect),
                    checked = updateVm.detectClipboardLinks.collectAsStateWithLifecycle().value,
                    onCheckedChange = updateVm::setDetectClipboardLinks,
                )
            }
        }
        item {
            SettingsCard(title = stringResource(Res.string.settings_section_download_install)) {
                Text(stringResource(Res.string.installer_section), style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    InstallerMode.entries.forEach { mode ->
                        FilterChip(
                            selected = installer.mode == mode,
                            enabled = mode != InstallerMode.PRIVILEGED ||
                                installer.privilegedInstallerAvailable,
                            onClick = { installerVm.setMode(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        InstallerMode.STANDARD -> stringResource(Res.string.installer_mode_default)
                                        InstallerMode.ROOT -> "Root"
                                        InstallerMode.SHIZUKU -> "Shizuku"
                                        InstallerMode.THIRD_PARTY -> stringResource(Res.string.installer_mode_third_party)
                                        InstallerMode.PRIVILEGED -> stringResource(Res.string.installer_mode_privileged)
                                    },
                                )
                            },
                        )
                    }
                }
                if (!installer.privilegedInstallerAvailable) {
                    Text(
                        text = stringResource(Res.string.installer_mode_privileged_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                SwitchRow(
                    title = stringResource(Res.string.installer_save_to_downloads),
                    checked = installer.saveToDownloads,
                    onCheckedChange = installerVm::setSaveToDownloads,
                )
                SwitchRow(
                    title = stringResource(Res.string.installer_auto_launch_confirm),
                    checked = installer.autoLaunchConfirmUi,
                    onCheckedChange = installerVm::setAutoLaunchConfirmUi,
                )
            }
        }
        item {
            SettingsCard(title = stringResource(Res.string.settings_section_apps_data)) {
                SettingsRow(stringResource(Res.string.installed_apps), Icons.Rounded.CheckCircle, onOpenInstalled)
                SettingsRow(stringResource(Res.string.downloading_apps), Icons.Rounded.Download, onOpenDownloads)
                SettingsRow(stringResource(Res.string.saved_packages), Icons.Rounded.CheckCircle, onOpenSaved)
                SettingsRow(stringResource(Res.string.manual_update), Icons.Rounded.Refresh, onOpenManualUpdate)
                SettingsRow(stringResource(Res.string.ignored_apps), Icons.Rounded.Settings, onOpenIgnored)
                SettingsRow(stringResource(Res.string.update_history), Icons.Rounded.SystemUpdate, onOpenUpdateHistory)
                SettingsRow(stringResource(Res.string.device_profile), Icons.Rounded.Settings, onOpenDeviceProfile)
            }
        }
        item {
            SettingsCard(title = stringResource(Res.string.about)) {
                SettingsRow(
                    title = stringResource(Res.string.check_for_updates),
                    subtitle = if (checking) {
                        stringResource(Res.string.checking_for_updates)
                    } else {
                        stringResource(Res.string.current_version, versionName)
                    },
                    icon = Icons.Rounded.SystemUpdate,
                    onClick = {
                        appUpdateVm.checkForUpdate(versionName, manual = true)
                    },
                )
                SettingsRow(
                    title = stringResource(Res.string.about),
                    subtitle = stringResource(Res.string.app_name),
                    icon = Icons.Rounded.Info,
                    onClick = onOpenAbout,
                )
            }
        }
    }
    }

    if (newRelease != null) {
        val release = newRelease!!
        AlertDialog(
            onDismissRequest = appUpdateVm::dismissUpdate,
            title = { Text(stringResource(Res.string.update_dialog_title, release.versionName)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (release.releaseNotes.isNotBlank()) {
                        Text(release.releaseNotes, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val url = release.downloadUrl.ifBlank { release.htmlUrl }
                        if (url.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        }
                        appUpdateVm.dismissUpdate()
                    },
                ) { Text(stringResource(Res.string.download)) }
            },
            dismissButton = {
                TextButton(onClick = appUpdateVm::dismissUpdate) { Text(stringResource(Res.string.update_later)) }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    MarketCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    visible: Boolean = true,
) {
    if (!visible) return
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SourceChips(
    label: String,
    sources: List<AppSource>,
    selected: AppSource?,
    onSelect: (AppSource) -> Unit,
) {
    Text(label, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        sources.forEach { source ->
            FilterChip(
                selected = selected == source,
                onClick = { onSelect(source) },
                label = { Text(sourceLabel(source)) },
            )
        }
    }
}

@Composable
private fun PaletteChip(
    current: ThemePaletteStyle,
    value: ThemePaletteStyle,
    label: String,
    onSelect: (ThemePaletteStyle) -> Unit,
) {
    FilterChip(
        selected = current == value,
        onClick = { onSelect(value) },
        label = { Text(label) },
    )
}

@Composable
private fun SeedColorRow(selected: Long?, onSelect: (Long?) -> Unit) {
    val colors = listOf(
        0xFF5B7CFF,
        0xFFFF6B6B,
        0xFF10B981,
        0xFFF59E0B,
        0xFF8B5CF6,
        0xFFEC4899,
    )
    Text(stringResource(Res.string.theme_custom_color), style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        colors.forEach { color ->
            val argb = color.toInt()
            FilterChip(
                selected = selected == color,
                onClick = { onSelect(color) },
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("●", color = Color(argb))
                        Spacer(Modifier.height(4.dp))
                        Text(
                            when (color) {
                                0xFF5B7CFF -> stringResource(Res.string.seed_color_blue)
                                0xFFFF6B6B -> stringResource(Res.string.seed_color_red)
                                0xFF10B981 -> stringResource(Res.string.seed_color_green)
                                0xFFF59E0B -> stringResource(Res.string.seed_color_orange)
                                0xFF8B5CF6 -> stringResource(Res.string.seed_color_purple)
                                else -> stringResource(Res.string.seed_color_pink)
                            },
                        )
                    }
                },
            )
        }
    }
}
