package top.app.market.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import org.jetbrains.compose.resources.stringResource
import top.app.market.AppDetailActivity
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.market.MarketLink
import top.app.market.domain.model.today.TodayFeaturedItem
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
    data object Main : Screen
    data class Category(val category: AppCategory, val sharedKey: String? = null) : Screen
    data class Article(val item: TodayFeaturedItem) : Screen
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
    val nav = rememberMarketNavState<Screen>(listOf(Screen.Main))
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY.key) }
    var pendingSearch by remember { mutableStateOf<String?>(null) }

    fun openApp(app: MarketAppInfo) {
        context.startActivity(AppDetailActivity.intent(context, app))
    }

    fun selectTab(tab: String) {
        selectedTab = tab
        nav.reset(listOf(Screen.Main))
    }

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
        selectTab(MainTab.SEARCH.key)
    }

    LaunchedEffect(externalOpenDownloads) {
        if (!externalOpenDownloads) return@LaunchedEffect
        selectedTab = MainTab.TODAY.key
        nav.reset(listOf(Screen.Main, Screen.Downloads))
        onExternalDownloadsConsumed()
    }

    MarketNavHost(
        state = nav,
        modifier = Modifier.fillMaxSize(),
        opaqueBackground = false,
    ) { screen ->
        when (screen) {
            Screen.Main -> MainShell(
                selectedTab = selectedTab,
                onSelectTab = ::selectTab,
                pendingSearch = pendingSearch,
                onPendingSearchConsumed = {
                    pendingSearch = null
                    externalSearchKeyword?.let(onExternalSearchConsumed)
                },
                onOpenApp = ::openApp,
                onOpenScreen = nav::push,
                onOpenArticle = { item -> nav.push(Screen.Article(item)) },
            )
            else -> ScreenContent(screen = screen, onBack = nav::pop, onOpenApp = ::openApp)
        }
    }
}

@Composable
private fun ScreenContent(
    screen: Screen,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    applySystemBarsPadding: Boolean = true,
) {
    val pageKey = when (screen) {
        is Screen.Category -> screen.sharedKey
        is Screen.Article -> todayPageKey(screen.item)
        else -> null
    }
    val sharedModifier = if (pageKey != null) {
        Modifier.marketSharedBounds(pageKey, RectangleShape)
    } else {
        Modifier
    }
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onBackground) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(sharedModifier)
                .background(MaterialTheme.colorScheme.background)
                .then(if (applySystemBarsPadding) Modifier.systemBarsPadding() else Modifier),
        ) {
            when (screen) {
                Screen.Main -> Unit
                is Screen.Category -> CategoryScreen(
                    category = screen.category,
                    onBack = onBack,
                    onOpenApp = onOpenApp,
                )
                is Screen.Article -> TodayArticleScreen(
                    preview = screen.item,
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
}

@Composable
private fun SettingsRoute(onOpenScreen: (Screen) -> Unit) {
    SettingsScreen(
        onOpenInstalled = { onOpenScreen(Screen.Installed) },
        onOpenDownloads = { onOpenScreen(Screen.Downloads) },
        onOpenSaved = { onOpenScreen(Screen.Saved) },
        onOpenManualUpdate = { onOpenScreen(Screen.ManualUpdate) },
        onOpenIgnored = { onOpenScreen(Screen.Ignored) },
        onOpenUpdateHistory = { onOpenScreen(Screen.UpdateHistory) },
        onOpenDeviceProfile = { onOpenScreen(Screen.DeviceProfile) },
        onOpenAbout = { onOpenScreen(Screen.About) },
    )
}

@Composable
private fun SettingsTabLayout(
    twoPane: Boolean,
    detail: Screen?,
    onDetailChange: (Screen?) -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    onOpenScreen: (Screen) -> Unit,
) {
    if (!twoPane) {
        SettingsRoute(onOpenScreen = onOpenScreen)
        return
    }
    BackHandler(enabled = detail != null) {
        onDetailChange(null)
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val leftWidth by animateDpAsState(
            targetValue = if (detail != null) maxWidth * 0.5f else maxWidth,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            label = "settings-left-pane-width",
        )
        Row(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.width(leftWidth).fillMaxHeight()) {
                SettingsRoute(onOpenScreen = onDetailChange)
            }
            if (detail != null) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    ScreenContent(
                        screen = detail,
                        onBack = { onDetailChange(null) },
                        onOpenApp = onOpenApp,
                        applySystemBarsPadding = false,
                    )
                }
            }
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
    onOpenArticle: (TodayFeaturedItem) -> Unit,
) {
    val configuration = LocalConfiguration.current
    val wide = configuration.screenWidthDp >= 600
    val twoPaneSettings = configuration.screenWidthDp >= 840
    var settingsDetail by remember { mutableStateOf<Screen?>(null) }

    LaunchedEffect(selectedTab) {
        if (selectedTab != MainTab.SETTINGS.key) {
            settingsDetail = null
        }
    }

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
                onOpenCategory = { category, fromHub ->
                    onOpenScreen(
                        Screen.Category(
                            category = category,
                            sharedKey = if (fromHub) categoryHubKey(category) else null,
                        ),
                    )
                },
                onOpenApp = onOpenApp,
            )
            MainTab.UPDATES.key -> UpdatesTab(onOpenApp = onOpenApp)
            MainTab.SEARCH.key -> SearchTab(
                onOpenApp = onOpenApp,
                initialQuery = pendingSearch,
                onInitialQueryConsumed = onPendingSearchConsumed,
            )
            MainTab.SETTINGS.key -> {
                SettingsTabLayout(
                    twoPane = twoPaneSettings,
                    detail = settingsDetail,
                    onDetailChange = { settingsDetail = it },
                    onOpenApp = onOpenApp,
                    onOpenScreen = onOpenScreen,
                )
            }
            else -> TodayTab(
                onOpenArticle = onOpenArticle,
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
                    Spacer(Modifier.weight(1f))
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab.key,
                            onClick = { onSelectTab(tab.key) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tabLabel(tab), maxLines = 1) },
                            alwaysShowLabel = true,
                        )
                    }
                    Spacer(Modifier.weight(1f))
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
