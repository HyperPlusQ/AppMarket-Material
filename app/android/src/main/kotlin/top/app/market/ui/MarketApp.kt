package top.app.market.ui

import androidx.activity.BackEventCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.stringResource
import top.app.market.AppDetailActivity
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.market.MarketLink
import top.app.market.resources.Res
import top.app.market.resources.nav_apps
import top.app.market.resources.nav_search
import top.app.market.resources.nav_settings
import top.app.market.resources.nav_today
import top.app.market.resources.nav_updates

private enum class MainTab(val key: String, val icon: ImageVector) {
    TODAY("today", Icons.Rounded.Today),
    APPS("apps", Icons.Rounded.Apps),
    UPDATES("updates", Icons.Rounded.SystemUpdate),
    SEARCH("search", Icons.Rounded.Search),
    SETTINGS("settings", Icons.Rounded.Settings),
}

private sealed interface Screen {
    data class Category(val category: AppCategory) : Screen
    data object Article : Screen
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
    val context = LocalContext.current
    val stack = remember { mutableStateListOf<Screen>() }
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY.key) }
    var pendingSearch by remember { mutableStateOf<String?>(null) }
    var backProgress by remember { mutableFloatStateOf(0f) }
    var backEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_NONE) }

    fun resetBack() {
        backProgress = 0f
        backEdge = BackEventCompat.EDGE_NONE
    }

    fun push(screen: Screen) {
        stack.add(screen)
    }

    fun openApp(app: MarketAppInfo) {
        context.startActivity(AppDetailActivity.intent(context, app))
    }

    fun goBack() {
        if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
    }

    MarketPredictiveBackHandler(
        enabled = stack.isNotEmpty(),
        onProgress = { progress, edge ->
            backProgress = progress
            backEdge = edge
        },
        onBack = ::goBack,
    )

    LaunchedEffect(externalDetailLink, externalDetailQuery) {
        val link = externalDetailLink ?: return@LaunchedEffect
        if (link.packageName.isNotBlank() || link.storeAppId > 0L) {
            context.startActivity(
                AppDetailActivity.intent(
                    context = context,
                    appId = link.storeAppId,
                    packageName = link.packageName,
                    source = link.source ?: AppSource.XIAOMI,
                    query = externalDetailQuery,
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
        resetBack()
    }

    LaunchedEffect(externalOpenDownloads) {
        if (!externalOpenDownloads) return@LaunchedEffect
        stack.clear()
        push(Screen.Downloads)
        onExternalDownloadsConsumed()
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        val top = stack.lastOrNull()
        val progress = if (top != null) backProgress else 0f
        Box(modifier = Modifier.fillMaxSize()) {
            if (top != null && progress > 0f) {
                val previous = stack.getOrNull(stack.lastIndex - 1)
                Box(modifier = Modifier.fillMaxSize()) {
                    if (previous != null) {
                        ScreenContent(screen = previous, onBack = {}, onOpenApp = {})
                    } else {
                        MainShell(
                            selectedTab = selectedTab,
                            onSelectTab = { tab ->
                                selectedTab = tab
                                stack.clear()
                                resetBack()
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
            Box(modifier = Modifier.fillMaxSize()) {
                if (top != null) {
                    MarketPredictiveBackSurface(
                        progress = progress,
                        swipeEdge = backEdge,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        ScreenContent(screen = top, onBack = ::goBack, onOpenApp = ::openApp)
                    }
                } else {
                    MainShell(
                        selectedTab = selectedTab,
                        onSelectTab = { tab ->
                            selectedTab = tab
                            stack.clear()
                            resetBack()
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
    }
}

@Composable
private fun ScreenContent(
    screen: Screen,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        when (screen) {
            is Screen.Category -> CategoryScreen(
                category = screen.category,
                onBack = onBack,
                onOpenApp = onOpenApp,
            )
            Screen.Article -> TodayArticleScreen(
                onBack = onBack,
                onOpenApp = onOpenApp,
            )
            Screen.Installed -> InstalledAppsScreen(
                onBack = onBack,
                onOpenApp = onOpenApp,
            )
            Screen.Downloads -> DownloadingAppsScreen(
                onBack = onBack,
            )
            Screen.Saved -> SavedPackagesScreen(
                onBack = onBack,
            )
            Screen.ManualUpdate -> ManualUpdateScreen(
                onBack = onBack,
                onOpenApp = onOpenApp,
            )
            Screen.Ignored -> IgnoredAppsScreen(
                onBack = onBack,
            )
            Screen.UpdateHistory -> UpdateHistoryScreen(
                onBack = onBack,
            )
            Screen.DeviceProfile -> DeviceProfileScreen(
                onBack = onBack,
            )
            Screen.About -> AboutScreen(onBack = onBack)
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
    val wide = LocalConfiguration.current.screenWidthDp >= 600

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
                onOpenApp = onOpenApp,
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
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { inner ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .consumeWindowInsets(inner),
            ) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab.key,
                            onClick = { onSelectTab(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tabLabel(tab), maxLines = 1) },
                            alwaysShowLabel = true,
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxSize()) { content() }
            }
        }
    } else {
        Scaffold(
            bottomBar = {
                ShortNavigationBar {
                    MainTab.entries.forEach { tab ->
                        ShortNavigationBarItem(
                            selected = selectedTab == tab.key,
                            onClick = { onSelectTab(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tabLabel(tab), maxLines = 1) },
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { inner ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(inner)
                    .consumeWindowInsets(inner),
            ) { content() }
        }
    }
}
