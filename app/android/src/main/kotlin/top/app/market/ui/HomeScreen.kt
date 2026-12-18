package top.app.market.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import top.app.market.domain.model.download.DownloadPhase
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.today.TodayFeaturedItem
import top.app.market.resources.Res
import top.app.market.resources.*
import top.app.market.resources.available_updates
import top.app.market.resources.back
import top.app.market.resources.category_source
import top.app.market.resources.check_updates
import top.app.market.resources.clear_history
import top.app.market.resources.download_failed
import top.app.market.resources.game_category_all
import top.app.market.resources.game_category_action
import top.app.market.resources.game_category_card
import top.app.market.resources.game_category_casual
import top.app.market.resources.game_category_fighting
import top.app.market.resources.game_category_flight
import top.app.market.resources.game_category_kids
import top.app.market.resources.game_category_racing
import top.app.market.resources.game_category_rpg
import top.app.market.resources.game_category_runner
import top.app.market.resources.game_category_strategy
import top.app.market.resources.category_tools
import top.app.market.resources.category_media
import top.app.market.resources.category_social
import top.app.market.resources.category_office
import top.app.market.resources.category_education
import top.app.market.resources.category_shopping
import top.app.market.resources.category_sports
import top.app.market.resources.install
import top.app.market.resources.loading
import top.app.market.resources.nav_apps
import top.app.market.resources.nav_games
import top.app.market.resources.nav_search
import top.app.market.resources.nav_settings
import top.app.market.resources.nav_today
import top.app.market.resources.nav_updates
import top.app.market.resources.no_results
import top.app.market.resources.no_updates
import top.app.market.resources.open
import top.app.market.resources.ranking_hot
import top.app.market.resources.ranking_new
import top.app.market.resources.ranking_sell
import top.app.market.resources.recommended
import top.app.market.resources.retry
import top.app.market.resources.search_button
import top.app.market.resources.search_failed
import top.app.market.resources.search_hint
import top.app.market.resources.search_history
import top.app.market.resources.show_system_apps
import top.app.market.resources.update
import top.app.market.resources.update_all
import top.app.market.resources.update_check_failed
import top.app.market.resources.updates_title
import top.app.market.resources.view_more
import top.app.market.ui.model.AppActionKind
import top.app.market.viewmodel.CategoryViewModel
import top.app.market.viewmodel.SearchViewModel
import top.app.market.viewmodel.TodayViewModel
import top.app.market.viewmodel.UpdatesViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TodayTab(
    onOpenArticle: (TodayFeaturedItem) -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm = koinViewModel<TodayViewModel>()
    val updatesVm = koinViewModel<UpdatesViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val nearEnd by remember {
        androidx.compose.runtime.derivedStateOf {
            val last = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= gridState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(nearEnd, state.feed.items.size) {
        if (nearEnd && state.feed.items.isNotEmpty()) vm.loadMore()
    }
    MarketContentFrame(modifier = modifier) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 300.dp),
        modifier = Modifier.fillMaxSize(),
        state = gridState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            MarketPageHeader(
                title = stringResource(Res.string.nav_today),
                subtitle = stringResource(Res.string.home_today_subtitle),
            )
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(Res.string.content_source),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                items(AppSource.entries.filter { it.capabilities.supportsTodayFeed }) { source ->
                    AppChip(
                        text = sourceLabel(source),
                        selected = state.source == source,
                        onClick = { updatesVm.setTodaySource(source) },
                    )
                }
                }
            }
        }
        if (state.feedLoading && state.feed.items.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { LoadingView() }
        } else if (state.feedError.isNotBlank() && state.feed.items.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorView(state.feedError, onRetry = vm::retryFeed)
            }
        } else if (state.feed.items.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyView(stringResource(Res.string.no_results), icon = Icons.Rounded.Today)
            }
        }
        gridItemsIndexed(
            items = state.feed.items,
            key = { index, item -> "${item.rId.ifBlank { item.articleLink }}_$index" },
            span = { index, _ ->
                if (index == 0) GridItemSpan(maxLineSpan) else GridItemSpan(1)
            },
        ) { index, item ->
            TodayHeroCard(
                item = item,
                featured = index == 0,
                onClick = {
                    val app = item.app
                    if (app != null && item.articleLink.isBlank()) {
                        onOpenApp(app)
                    } else {
                        vm.loadArticle(item.rId.ifBlank { item.articleLink })
                        onOpenArticle(item)
                    }
                },
            )
        }
        if (state.feedLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) { LoadingView() }
        }
        if (state.feedError.isNotBlank() && state.feed.items.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorView(state.feedError, onRetry = vm::retryFeed)
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TodayHeroCard(
    item: TodayFeaturedItem,
    featured: Boolean,
    onClick: () -> Unit,
) {
    val hasCover = item.coverImage.isNotBlank()
    val contentColor = if (hasCover) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
    val cardHeight = if (featured) 300.dp else 210.dp
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(cardHeight)) {
            if (hasCover) {
                AsyncImage(
                    model = item.coverImage,
                    contentDescription = item.title,
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier.matchParentSize().background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f),
                            ),
                        ),
                    ),
                )
            } else {
                Box(
                    modifier = Modifier.matchParentSize().background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        ),
                    ),
                )
            }
            if (item.awardName.isNotBlank()) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = item.awardName,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Column(
                modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.title,
                    style = if (featured) {
                        MaterialTheme.typography.headlineMediumEmphasized
                    } else {
                        MaterialTheme.typography.titleLargeEmphasized
                    },
                    color = contentColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.summary.isNotBlank() && (featured || !hasCover)) {
                    Text(
                        text = item.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = contentColor.copy(alpha = 0.86f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val app = item.app
                if (app != null) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(app.icon, app.displayName, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                app.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                app.publisherName,
                                style = MaterialTheme.typography.bodySmall,
                                color = contentColor.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        RatingBadge(app.ratingScore)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsTab(
    onOpenCategory: (top.app.market.domain.model.market.AppCategory) -> Unit,
    onOpenUpdates: () -> Unit,
    onOpenInstalled: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenManualUpdate: () -> Unit,
    onOpenDeviceProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MarketContentFrame(modifier = modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            MarketPageHeader(
                title = stringResource(Res.string.nav_apps),
                subtitle = stringResource(Res.string.home_hub_apps_devices),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                HubCard(
                    title = stringResource(Res.string.nav_games),
                    subtitle = stringResource(Res.string.home_hub_games_subtitle),
                    icon = Icons.Rounded.Gamepad,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = { onOpenCategory(top.app.market.domain.model.market.AppCategory.GAMES) },
                    modifier = Modifier.weight(1f),
                )
                HubCard(
                    title = stringResource(Res.string.nav_apps),
                    subtitle = stringResource(Res.string.home_hub_apps_subtitle),
                    icon = Icons.Rounded.Apps,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = { onOpenCategory(top.app.market.domain.model.market.AppCategory.APPS) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            SectionHeader(stringResource(Res.string.nav_updates))
            Spacer(Modifier.height(8.dp))
            MarketCard(modifier = Modifier.fillMaxWidth()) {
                HubRow(
                    title = stringResource(Res.string.updates_title),
                    subtitle = stringResource(Res.string.available_updates),
                    icon = Icons.Rounded.SystemUpdate,
                    onClick = onOpenUpdates,
                )
            }
        }
        item {
            SectionHeader(stringResource(Res.string.home_hub_apps_devices))
            Spacer(Modifier.height(8.dp))
            MarketCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                HubRow(stringResource(Res.string.installed_apps), stringResource(Res.string.home_hub_installed_summary), Icons.Rounded.CheckCircle, onOpenInstalled)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                HubRow(stringResource(Res.string.downloading_apps), stringResource(Res.string.home_hub_downloading_summary), Icons.Rounded.Download, onOpenDownloads)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                HubRow(stringResource(Res.string.saved_packages), stringResource(Res.string.home_hub_saved_summary), Icons.Rounded.Download, onOpenSaved)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                HubRow(stringResource(Res.string.manual_update), stringResource(Res.string.home_hub_manual_update_summary), Icons.Rounded.Refresh, onOpenManualUpdate)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                HubRow(stringResource(Res.string.device_profile), stringResource(Res.string.home_hub_device_profile_summary), Icons.Rounded.Settings, onOpenDeviceProfile)
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HubCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(168.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = CircleShape,
                    color = contentColor.copy(alpha = 0.12f),
                    modifier = Modifier.size(52.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Icon(
                    Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = contentColor,
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun HubRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(42.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UpdatesTab(
    onOpenApp: (MarketAppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm = koinViewModel<UpdatesViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val downloads by vm.downloadStates.collectAsStateWithLifecycle()
    val showSystem by vm.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.startInitialCheck() }
    MarketContentFrame(modifier = modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            MarketPageHeader(
                title = stringResource(Res.string.nav_updates),
                subtitle = if (state.updates.isNotEmpty()) {
                    stringResource(Res.string.available_updates)
                } else {
                    stringResource(Res.string.updates_title)
                },
                trailing = {
                FilledTonalButton(onClick = vm::startInitialCheck, enabled = !state.loading) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.check_updates))
                }
                },
            )
        }
        item {
            MarketCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(Res.string.show_system_apps), style = MaterialTheme.typography.titleSmall)
                        Text(
                            stringResource(Res.string.show_system_apps_summary),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.showSystemUpdates,
                        onCheckedChange = vm::setShowSystemUpdates,
                    )
                }
            }
        }
        if (state.updates.isNotEmpty()) {
            item {
                Button(
                    onClick = { vm.downloadAll(state.updates) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.update_all))
                }
            }
        }
        if (state.loading) {
            item { LoadingView() }
        } else if (state.checkFailed) {
            item {
                ErrorView(
                    stringResource(Res.string.update_check_failed),
                    onRetry = vm::startInitialCheck,
                )
            }
        } else if (state.updates.isEmpty()) {
            item {
                EmptyView(
                    title = stringResource(Res.string.no_updates),
                    icon = Icons.Rounded.CheckCircle,
                )
            }
        }
        items(state.updates, key = { it.packageName }) { app ->
            MarketCard(onClick = { onOpenApp(app) }, modifier = Modifier.fillMaxWidth()) {
                AppListRow(
                    app = app,
                    action = AppActionKind.UPDATE,
                    download = downloads[app.packageName],
                    onClick = { onOpenApp(app) },
                    onAction = { vm.download(app) },
                    onCancel = { vm.cancelDownload(app.packageName) },
                )
            }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SearchTab(
    onOpenApp: (MarketAppInfo) -> Unit,
    initialQuery: String? = null,
    onInitialQueryConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val vm = koinViewModel<SearchViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val downloads by vm.downloadStates.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    LaunchedEffect(initialQuery) {
        if (initialQuery != null) {
            query = initialQuery
            vm.searchWith(initialQuery)
            onInitialQueryConsumed()
        }
    }
    MarketContentFrame(modifier = modifier) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            MarketPageHeader(
                title = stringResource(Res.string.nav_search),
                subtitle = stringResource(Res.string.search_hint),
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    vm.setKeyword(it)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                placeholder = { Text(stringResource(Res.string.search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotBlank()) {
                        IconButton(onClick = {
                            query = ""
                            vm.clearSearch()
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    vm.setKeyword(query)
                    vm.runSearch()
                }),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        vm.setKeyword(query)
                        vm.runSearch()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = query.isNotBlank() && !state.loading,
                ) {
                    Text(stringResource(Res.string.search_button))
                }
                if (state.results.isNotEmpty()) {
                    OutlinedButton(onClick = vm::clearSearch, modifier = Modifier.weight(1f)) {
                        Text(stringResource(Res.string.clear_history))
                    }
                }
            }
        }
        if (state.history.isNotEmpty() && state.results.isEmpty() && query.isBlank()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(Res.string.search_history),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.history) { keyword ->
                            AppChip(
                                text = keyword,
                                selected = false,
                                onClick = {
                                    query = keyword
                                    vm.searchWith(keyword)
                                },
                            )
                        }
                    }
                }
            }
        }
        if (state.loading) {
            item { LoadingView() }
        } else if (state.errorMessage.isNotBlank() && state.results.isEmpty()) {
            item { ErrorView(state.errorMessage, onRetry = vm::runSearch) }
        } else if (state.showNoResults) {
            item { EmptyView(stringResource(Res.string.no_results)) }
        }
        items(state.results, key = { it.app.packageName }) { item ->
            val app = item.app
            val download = downloads[app.packageName]
            MarketCard(onClick = { onOpenApp(app) }, modifier = Modifier.fillMaxWidth()) {
                AppListRow(
                    app = app,
                    action = item.actionKind,
                    download = download,
                    onClick = { onOpenApp(app) },
                    onAction = {
                        when {
                            download?.phase == DownloadPhase.DOWNLOADED -> vm.installDownloaded(app.packageName)
                            item.actionKind == AppActionKind.OPEN -> vm.onAction(item)
                            else -> vm.download(app, item.actionKind == AppActionKind.UPDATE)
                        }
                    },
                    onCancel = { vm.cancelDownload(app.packageName) },
                )
            }
        }
        if (state.results.isNotEmpty() && state.hasMore && !state.loading) {
            item {
                FilledTonalButton(
                    onClick = vm::loadMore,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.view_more))
                }
            }
        }
    }
    }
}

@Composable
fun sourceLabel(source: AppSource): String = when (source) {
    AppSource.XIAOMI -> stringResource(Res.string.source_xiaomi)
    AppSource.VIVO -> stringResource(Res.string.source_vivo)
    AppSource.WANDOUJIA -> stringResource(Res.string.source_wandoujia)
    AppSource.OPPO -> stringResource(Res.string.source_oppo)
    AppSource.SAMSUNG -> stringResource(Res.string.source_samsung)
    AppSource.HONOR -> stringResource(Res.string.source_honor)
    AppSource.HUAWEI -> stringResource(Res.string.source_huawei)
    AppSource.TAPTAP -> stringResource(Res.string.source_taptap)
    AppSource.BOX7723 -> stringResource(Res.string.source_box7723)
    AppSource.FDROID -> stringResource(Res.string.source_fdroid)
    AppSource.TENCENT -> stringResource(Res.string.source_tencent)
    AppSource.GOOGLE_PLAY -> stringResource(Res.string.source_google_play)
    AppSource.COOLAPK -> stringResource(Res.string.source_coolapk)
    else -> source.name
}
