package top.app.market.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.market.MarketLink
import top.app.market.domain.model.market.MarketLinkParser
import top.app.market.resources.Res
import top.app.market.resources.app_detail
import top.app.market.resources.nav_apps
import top.app.market.resources.nav_search
import top.app.market.resources.nav_settings
import top.app.market.resources.nav_today
import top.app.market.resources.nav_updates

private enum class MainTab(val key: String, val icon: ImageVector, val label: String) {
    TODAY("today", Icons.Rounded.Today, "nav_today"),
    APPS("apps", Icons.Rounded.Apps, "nav_apps"),
    UPDATES("updates", Icons.Rounded.SystemUpdate, "nav_updates"),
    SEARCH("search", Icons.Rounded.Search, "nav_search"),
    SETTINGS("settings", Icons.Rounded.Settings, "nav_settings"),
}

private sealed interface Screen {
    data class Detail(val app: MarketAppInfo) : Screen
    data class Category(val category: AppCategory) : Screen
    data object Article : Screen
    data class History(val app: MarketAppInfo) : Screen
    data object Installed : Screen
    data object Downloads : Screen
    data object Saved : Screen
    data object ManualUpdate : Screen
    data object Ignored : Screen
    data object UpdateHistory : Screen
    data object DeviceProfile : Screen
    data object About : Screen
}

@Composable
fun MarketApp(
    externalDetailLink: MarketLink?,
    externalDetailQuery: String?,
    onExternalDetailConsumed: (MarketLink?) -> Unit,
    externalSearchKeyword: String?,
    onExternalSearchConsumed: (String) -> Unit,
    externalOpenDownloads: Boolean,
    onExternalDownloadsConsumed: () -> Unit,
) {
    val stack = remember { mutableStateListOf<Screen>() }
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY.key) }
    var pendingSearch by remember { mutableStateOf<String?>(null) }

    fun push(screen: Screen) {
        stack.add(screen)
    }

    fun openApp(app: MarketAppInfo) {
        push(Screen.Detail(app))
    }

    val appDetailFallback = stringResource(Res.string.app_detail)

    BackHandler(enabled = stack.isNotEmpty()) {
        stack.removeAt(stack.lastIndex)
    }

    LaunchedEffect(externalDetailLink, externalDetailQuery) {
        if (externalDetailLink == null && externalDetailQuery == null) return@LaunchedEffect
        val link = externalDetailLink
        val fallbackSource = link?.source ?: AppSource.XIAOMI
        if (link != null && (link.packageName.isNotBlank() || link.storeAppId > 0L)) {
            push(
                Screen.Detail(
                    MarketAppInfo(
                        appId = link.storeAppId,
                        packageName = link.packageName,
                        displayName = link.packageName.ifBlank { appDetailFallback },
                        publisherName = "",
                        versionName = "",
                        versionCode = 0L,
                        icon = "",
                        apkSize = 0L,
                        ratingScore = 0.0,
                        source = fallbackSource,
                    ),
                ),
            )
            onExternalDetailConsumed(link)
        }
    }

    LaunchedEffect(externalSearchKeyword) {
        val keyword = externalSearchKeyword ?: return@LaunchedEffect
        pendingSearch = keyword
        selectedTab = MainTab.SEARCH.key
        stack.clear()
    }

    LaunchedEffect(externalOpenDownloads) {
        if (!externalOpenDownloads) return@LaunchedEffect
        stack.clear()
        push(Screen.Downloads)
        onExternalDownloadsConsumed()
    }

    val top = stack.lastOrNull()
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (top != null) {
            when (top) {
                is Screen.Detail -> AppDetailScreen(
                    appId = top.app.appId,
                    packageName = top.app.packageName,
                    source = top.app.source,
                    onBack = { stack.removeAt(stack.lastIndex) },
                    onOpenApp = ::openApp,
                    onOpenHistory = { push(Screen.History(top.app)) },
                )
                is Screen.Category -> CategoryScreen(
                    category = top.category,
                    onBack = { stack.removeAt(stack.lastIndex) },
                    onOpenApp = ::openApp,
                )
                Screen.Article -> TodayArticleScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                    onOpenApp = ::openApp,
                )
                is Screen.History -> HistoricalVersionsScreen(
                    app = top.app,
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.Installed -> InstalledAppsScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                    onOpenApp = ::openApp,
                )
                Screen.Downloads -> DownloadingAppsScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.Saved -> SavedPackagesScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.ManualUpdate -> ManualUpdateScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                    onOpenApp = ::openApp,
                )
                Screen.Ignored -> IgnoredAppsScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.UpdateHistory -> UpdateHistoryScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.DeviceProfile -> DeviceProfileScreen(
                    onBack = { stack.removeAt(stack.lastIndex) },
                )
                Screen.About -> AboutScreen(onBack = { stack.removeAt(stack.lastIndex) })
            }
        } else {
            MainShell(
                selectedTab = selectedTab,
                onSelectTab = {
                    selectedTab = it
                    stack.clear()
                },
                pendingSearch = pendingSearch,
                onPendingSearchConsumed = {
                    pendingSearch = null
                    externalSearchKeyword?.let(onExternalSearchConsumed)
                },
                onOpenApp = ::openApp,
                onOpenScreen = ::push,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MainShell(
    selectedTab: String,
    onSelectTab: (String) -> Unit,
    pendingSearch: String?,
    onPendingSearchConsumed: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    onOpenScreen: (Screen) -> Unit,
) {
    val wide = LocalConfiguration.current.screenWidthDp >= 720

    @Composable
    fun tabLabel(tab: MainTab): String = when (tab) {
        MainTab.TODAY -> stringResource(Res.string.nav_today)
        MainTab.APPS -> stringResource(Res.string.nav_apps)
        MainTab.UPDATES -> stringResource(Res.string.nav_updates)
        MainTab.SEARCH -> stringResource(Res.string.nav_search)
        MainTab.SETTINGS -> stringResource(Res.string.nav_settings)
    }

    val content: @Composable () -> Unit = {
        when (selectedTab) {
            MainTab.APPS.key -> AppsTab(
                onOpenCategory = { onOpenScreen(Screen.Category(it)) },
                onOpenUpdates = { onSelectTab(MainTab.UPDATES.key) },
                onOpenInstalled = { onOpenScreen(Screen.Installed) },
                onOpenDownloads = { onOpenScreen(Screen.Downloads) },
                onOpenSaved = { onOpenScreen(Screen.Saved) },
                onOpenManualUpdate = { onOpenScreen(Screen.ManualUpdate) },
                onOpenDeviceProfile = { onOpenScreen(Screen.DeviceProfile) },
            )
            MainTab.UPDATES.key -> UpdatesTab(onOpenApp = onOpenApp)
            MainTab.SEARCH.key -> SearchTab(
                onOpenApp = onOpenApp,
                initialQuery = pendingSearch,
                onInitialQueryConsumed = onPendingSearchConsumed,
            )
            MainTab.SETTINGS.key -> SettingsScreen(
                onOpenInstalled = { onOpenScreen(Screen.Installed) },
                onOpenDownloads = { onOpenScreen(Screen.Downloads) },
                onOpenSaved = { onOpenScreen(Screen.Saved) },
                onOpenManualUpdate = { onOpenScreen(Screen.ManualUpdate) },
                onOpenIgnored = { onOpenScreen(Screen.Ignored) },
                onOpenUpdateHistory = { onOpenScreen(Screen.UpdateHistory) },
                onOpenDeviceProfile = { onOpenScreen(Screen.DeviceProfile) },
                onOpenAbout = { onOpenScreen(Screen.About) },
            )
            else -> TodayTab(
                onOpenArticle = { _ -> onOpenScreen(Screen.Article) },
                onOpenApp = onOpenApp,
            )
        }
    }

    if (wide) {
        Row(modifier = Modifier.fillMaxSize()) {
            val railState = rememberWideNavigationRailState(WideNavigationRailValue.Expanded)
            WideNavigationRail(
                state = railState,
                header = { AppBrandHeader() },
            ) {
                MainTab.entries.forEach { tab ->
                    WideNavigationRailItem(
                        selected = selectedTab == tab.key,
                        onClick = { onSelectTab(tab.key) },
                        icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                        label = { Text(tabLabel(tab)) },
                        railExpanded = railState.currentValue == WideNavigationRailValue.Expanded,
                    )
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxSize()) { content() }
        }
    } else {
        Scaffold(
            bottomBar = {
                ShortNavigationBar {
                    MainTab.entries.forEach { tab ->
                        ShortNavigationBarItem(
                            selected = selectedTab == tab.key,
                            onClick = { onSelectTab(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = tabLabel(tab)) },
                            label = { Text(tabLabel(tab), maxLines = 1) },
                        )
                    }
                }
            },
        ) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner)) { content() }
        }
    }
}

@Composable
private fun AppBrandHeader() {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = "AppMarket",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Material",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
