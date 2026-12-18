package top.app.market.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.jetbrains.compose.resources.stringResource
import top.app.market.resources.Res
import top.app.market.resources.*
import top.app.market.domain.model.download.DownloadPhase
import top.app.market.domain.model.download.DownloadState
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.profile.ProfileSource
import top.app.market.viewmodel.DeviceProfileViewModel
import top.app.market.viewmodel.DownloadingAppsViewModel
import top.app.market.viewmodel.HistoricalVersionsViewModel
import top.app.market.viewmodel.IgnoredAppsViewModel
import top.app.market.viewmodel.InstalledAppsViewModel
import top.app.market.viewmodel.ManualUpdateViewModel
import top.app.market.viewmodel.SavedPackagesViewModel
import top.app.market.viewmodel.UpdateHistoryViewModel

@Composable
private fun LibraryScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        MarketTopBar(title = title, onBack = onBack)
        content()
    }
}

@Composable
fun InstalledAppsScreen(
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
) {
    val vm = koinViewModel<InstalledAppsViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val openFailedMessage = stringResource(Res.string.open_failed)
    val copiedMessage = stringResource(Res.string.package_name_copied)
    LaunchedEffect(Unit) { vm.reload() }

    LibraryScaffold(stringResource(Res.string.installed_apps), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = vm::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    placeholder = { Text(stringResource(Res.string.installed_apps_search_hint)) },
                    singleLine = true,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(Res.string.show_system_apps), modifier = Modifier.weight(1f))
                    Switch(
                        checked = state.showSystemApps,
                        onCheckedChange = vm::setShowSystemApps,
                    )
                }
            }
            when {
                state.loading -> item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                state.appListPermissionRequired -> item { Text(stringResource(Res.string.installed_permission_required)) }
                state.loadFailed -> item { Text(stringResource(Res.string.installed_load_failed)) }
                state.apps.isEmpty() -> item { Text(stringResource(Res.string.installed_apps_empty)) }
                else -> items(state.apps, key = { it.packageName }) { pkg ->
                    MarketCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = pkg.displayName.ifBlank { pkg.packageName },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${pkg.packageName} · ${pkg.versionName} (${pkg.versionCode})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    if (!vm.openApp(pkg)) {
                                        Toast.makeText(context, openFailedMessage, Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text(stringResource(Res.string.open)) }
                                OutlinedButton(onClick = {
                                    vm.copyPackageName(pkg, copiedMessage)
                                    Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
                                }) { Text(stringResource(Res.string.copy_package_name)) }
                                OutlinedButton(onClick = {
                                    onOpenApp(
                                        MarketAppInfo(
                                            appId = 0L,
                                            packageName = pkg.packageName,
                                            displayName = pkg.displayName.ifBlank { pkg.packageName },
                                            publisherName = "",
                                            versionName = pkg.versionName,
                                            versionCode = pkg.versionCode,
                                            icon = "",
                                            apkSize = 0L,
                                            ratingScore = 0.0,
                                            source = state.preferredSource,
                                        ),
                                    )
                                }) { Text(stringResource(Res.string.app_detail)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DownloadingAppsScreen(onBack: () -> Unit) {
    val vm = koinViewModel<DownloadingAppsViewModel>()
    val states by vm.downloadStates.collectAsStateWithLifecycle()
    val list = states.values.sortedBy { it.displayName }

    LibraryScaffold(stringResource(Res.string.downloading_apps), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (list.isEmpty()) {
                item { Text(stringResource(Res.string.downloading_apps_empty)) }
            }
            items(list, key = { it.packageName }) { state ->
                MarketCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIcon(state.icon, state.displayName, size = 46.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(state.displayName, fontWeight = FontWeight.Bold)
                                Text(
                                    state.phase.label(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        when (state.phase) {
                            DownloadPhase.DOWNLOADING, DownloadPhase.QUEUED -> {
                                val progress = state.progress ?: 0
                                Text("$progress%")
                                OutlinedButton(onClick = { vm.pause(state.packageName) }) { Text(stringResource(Res.string.download_pause)) }
                            }
                            DownloadPhase.PAUSED -> Button(onClick = { vm.resume(state) }) { Text(stringResource(Res.string.download_resume)) }
                            DownloadPhase.DOWNLOADED -> Button(onClick = { vm.installDownloaded(state.packageName) }) { Text(stringResource(Res.string.install)) }
                            DownloadPhase.FAILED -> Text(state.errorMessage.ifBlank { stringResource(Res.string.download_failed) })
                            else -> {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedPackagesScreen(onBack: () -> Unit) {
    val vm = koinViewModel<SavedPackagesViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refresh() }

    LibraryScaffold(stringResource(Res.string.saved_packages), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.loading) item { CircularProgressIndicator() }
            if (!state.loading && state.packages.isEmpty()) item { Text(stringResource(Res.string.no_saved_packages)) }
            items(state.packages, key = { it.id }) { pkg ->
                MarketCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(pkg.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "${pkg.packageName} · ${pkg.versionName} (${pkg.versionCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { vm.install(pkg) }) { Text(stringResource(Res.string.install)) }
                            OutlinedButton(onClick = { vm.delete(pkg) }) { Text(stringResource(Res.string.delete)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManualUpdateScreen(
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
) {
    val vm = koinViewModel<ManualUpdateViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val downloads by vm.downloadStates.collectAsStateWithLifecycle()

    LibraryScaffold(stringResource(Res.string.manual_update), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedTextField(
                    value = state.packageName,
                    onValueChange = vm::setPackageName,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    label = { Text(stringResource(Res.string.manual_update_package)) },
                    singleLine = true,
                )
            }
            item {
                OutlinedTextField(
                    value = state.versionCode,
                    onValueChange = vm::setVersionCode,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    label = { Text(stringResource(Res.string.manual_update_version_code)) },
                    singleLine = true,
                )
            }
            item {
                Button(
                    onClick = vm::check,
                    enabled = !state.loading,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(if (state.loading) stringResource(Res.string.querying) else stringResource(Res.string.manual_update_check)) }
            }
            if (state.errorMessage.isNotBlank()) {
                item { Text(state.errorMessage, color = MaterialTheme.colorScheme.error) }
            }
            if (state.noApk) {
                item { Text(stringResource(Res.string.manual_update_no_apk)) }
            }
            state.result?.let { app ->
                item {
                    val download = downloads[app.packageName]
                    MarketCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIcon(app.icon, app.displayName, size = 48.dp)
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(app.displayName, fontWeight = FontWeight.Bold)
                                    Text("${app.versionName} (${app.versionCode})")
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (download?.phase == DownloadPhase.DOWNLOADED) {
                                            vm.installDownloaded(app.packageName)
                                        } else {
                                            vm.download(app)
                                        }
                                    },
                                ) {
                                    Text(
                                        when (download?.phase) {
                                            DownloadPhase.DOWNLOADED -> stringResource(Res.string.install)
                                            DownloadPhase.DOWNLOADING -> stringResource(Res.string.downloading_short)
                                            DownloadPhase.PAUSED -> stringResource(Res.string.download_resume)
                                            else -> stringResource(Res.string.download)
                                        },
                                    )
                                }
                                OutlinedButton(onClick = { onOpenApp(app) }) { Text(stringResource(Res.string.app_detail)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IgnoredAppsScreen(onBack: () -> Unit) {
    val vm = koinViewModel<IgnoredAppsViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()

    LibraryScaffold(stringResource(Res.string.ignored_apps), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.once.isEmpty() && state.permanent.isEmpty()) {
                item { Text(stringResource(Res.string.no_ignored)) }
            }
            if (state.once.isNotEmpty()) {
                item { Text(stringResource(Res.string.ignored_once), style = MaterialTheme.typography.titleMedium) }
                items(state.once, key = { "once-${it.packageName}" }) { item ->
                    IgnoredRow(
                        name = item.displayName,
                        version = item.versionName,
                        onRestore = { vm.removeOnce(item.packageName) },
                    )
                }
            }
            if (state.permanent.isNotEmpty()) {
                item { Text(stringResource(Res.string.ignored_permanent), style = MaterialTheme.typography.titleMedium) }
                items(state.permanent, key = { "permanent-${it.packageName}" }) { item ->
                    IgnoredRow(
                        name = item.displayName,
                        version = item.versionName,
                        onRestore = { vm.removePermanent(item.packageName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun IgnoredRow(name: String, version: String, onRestore: () -> Unit) {
    MarketCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(version, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = onRestore) { Text(stringResource(Res.string.restore)) }
        }
    }
}

@Composable
fun UpdateHistoryScreen(onBack: () -> Unit) {
    val vm = koinViewModel<UpdateHistoryViewModel>()
    val entries by vm.entries.collectAsStateWithLifecycle()

    LibraryScaffold(stringResource(Res.string.update_history), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (entries.isNotEmpty()) {
                item {
                    OutlinedButton(onClick = vm::clear, modifier = Modifier.fillMaxWidth()) { Text(stringResource(Res.string.update_history_clear)) }
                }
            }
            if (entries.isEmpty()) item { Text(stringResource(Res.string.no_update_history)) }
            items(entries, key = { "${it.packageName}-${it.installedAt}" }) { entry ->
                MarketCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(entry.displayName, fontWeight = FontWeight.Bold)
                        Text(
                            if (entry.previousVersionName.isBlank()) {
                                stringResource(Res.string.update_history_first_install, entry.versionName)
                            } else {
                                "${entry.previousVersionName} → ${entry.versionName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (entry.changeLog.isNotBlank()) {
                            Text(
                                entry.changeLog,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoricalVersionsScreen(
    app: MarketAppInfo,
    onBack: () -> Unit,
) {
    val vm = koinViewModel<HistoricalVersionsViewModel>(
        key = "history-${app.source.name}-${app.packageName}-${app.appId}",
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(app.appId, app.packageName) {
        vm.load(app.appId, app.packageName)
    }

    LibraryScaffold(stringResource(Res.string.historical_versions), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    "${app.displayName} · ${app.versionName}",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (state.loading) item { CircularProgressIndicator() }
            if (state.errorMessage.isNotBlank()) {
                item {
                    Text(state.errorMessage, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { vm.retry(app.appId, app.packageName) }) { Text(stringResource(Res.string.retry)) }
                }
            }
            items(state.items, key = { it.versionId }) { version ->
                MarketCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(version.versionName, fontWeight = FontWeight.Bold)
                            Text(
                                "versionCode ${version.versionCode} · ${formatSize(version.size)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Button(onClick = { vm.download(version) }) { Text(stringResource(Res.string.download)) }
                    }
                }
            }
            if (state.items.isNotEmpty() && state.hasMore && !state.loadingMore) {
                item {
                    OutlinedButton(
                        onClick = { vm.loadMore(app.appId, app.packageName) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(stringResource(Res.string.load_more)) }
                }
            }
            if (state.loadingMore) item { CircularProgressIndicator() }
        }
    }
}

@Composable
fun DeviceProfileScreen(onBack: () -> Unit) {
    val vm = koinViewModel<DeviceProfileViewModel>()
    val sources by vm.sources.collectAsStateWithLifecycle()
    val profiles by vm.profiles.collectAsStateWithLifecycle()

    LibraryScaffold(stringResource(Res.string.device_profile), onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    stringResource(Res.string.device_profile_summary),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items(DeviceProfileViewModel.EDITABLE_SOURCES, key = { it.name }) { source ->
                val selected = sources[source] ?: ProfileSource.PRESET
                val profile = profiles[source]
                MarketCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(sourceLabel(source), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (profile != null) {
                            Text(
                                "${profile.model} · Android ${profile.androidVersion} · ${profile.resolution}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = selected == ProfileSource.PRESET,
                                onClick = { vm.setSource(ProfileSource.PRESET, source) },
                                label = { Text(stringResource(Res.string.profile_source_preset)) },
                            )
                            FilterChip(
                                selected = selected == ProfileSource.DEVICE,
                                onClick = { vm.setSource(ProfileSource.DEVICE, source) },
                                label = { Text(stringResource(Res.string.profile_source_current_device)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val versionName = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "0.0.0"

    LibraryScaffold(stringResource(Res.string.about), onBack) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MarketLauncherIcon(size = 88.dp)
            Text(stringResource(Res.string.app_name), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text(stringResource(Res.string.version_number, versionName), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(Res.string.about_material_description),
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                stringResource(Res.string.about_upstream),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DownloadPhase.label(): String = when (this) {
    DownloadPhase.QUEUED -> stringResource(Res.string.download_queued)
    DownloadPhase.DOWNLOADING -> stringResource(Res.string.downloading_short)
    DownloadPhase.PAUSED -> stringResource(Res.string.download_paused)
    DownloadPhase.INSTALLING -> stringResource(Res.string.installing_short)
    DownloadPhase.AWAITING_USER_ACTION -> stringResource(Res.string.waiting_install_confirmation)
    DownloadPhase.DOWNLOADED -> stringResource(Res.string.download_finished)
    DownloadPhase.FAILED -> stringResource(Res.string.download_failed)
}
