package top.app.market.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.compose.koinInject
import top.app.market.domain.model.download.DownloadPhase
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.AppSubCategory
import top.app.market.domain.model.market.GameRanking
import top.app.market.domain.model.market.GameSubCategory
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.repository.UpdatePreferencesRepository
import top.app.market.resources.Res
import top.app.market.resources.category_education
import top.app.market.resources.category_media
import top.app.market.resources.category_office
import top.app.market.resources.category_shopping
import top.app.market.resources.category_social
import top.app.market.resources.category_sports
import top.app.market.resources.category_tools
import top.app.market.resources.game_category_action
import top.app.market.resources.game_category_all
import top.app.market.resources.game_category_card
import top.app.market.resources.game_category_casual
import top.app.market.resources.game_category_fighting
import top.app.market.resources.game_category_flight
import top.app.market.resources.game_category_kids
import top.app.market.resources.game_category_racing
import top.app.market.resources.game_category_rpg
import top.app.market.resources.game_category_runner
import top.app.market.resources.game_category_strategy
import top.app.market.resources.nav_apps
import top.app.market.resources.nav_games
import top.app.market.resources.no_apps
import top.app.market.resources.ranking_hot
import top.app.market.resources.ranking_new
import top.app.market.resources.ranking_sell
import top.app.market.resources.retry
import top.app.market.resources.view_more
import top.app.market.ui.model.AppActionKind
import top.app.market.viewmodel.CategoryViewModel
import top.app.market.viewmodel.of

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CategoryScreen(
    category: AppCategory,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm = koinViewModel<CategoryViewModel>()
    val prefs = koinInject<UpdatePreferencesRepository>()
    val scope = rememberCoroutineScope()
    val state by vm.sectionStates.collectAsStateWithLifecycle()
    val selection by vm.selection.collectAsStateWithLifecycle()
    val options by vm.options.collectAsStateWithLifecycle()
    val source by vm.categorySource.collectAsStateWithLifecycle()
    val downloads by vm.downloadStates.collectAsStateWithLifecycle()
    val current = state.of(category, selection)
    val listState = rememberLazyListState()
    val nearEnd by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 3
        }
    }
    LaunchedEffect(category, selection, source) { vm.ensureLoaded(category) }
    LaunchedEffect(nearEnd, current.items.size) {
        if (nearEnd && current.items.isNotEmpty()) vm.loadMore(category)
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            MarketTopBar(
                title = stringResource(if (category == AppCategory.GAMES) Res.string.nav_games else Res.string.nav_apps),
                onBack = onBack,
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AppSource.CategorySources) { item ->
                    AppChip(
                        text = sourceLabel(item),
                        selected = source == item,
                        onClick = { scope.launch { prefs.setCategorySource(item) } },
                    )
                }
            }
        }
        if (category == AppCategory.APPS) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppSubCategory.entries) { sub ->
                        AppChip(
                            text = appSubCategoryLabel(sub),
                            selected = selection.appSubCategory == sub,
                            onClick = { vm.selectSubCategory(sub) },
                        )
                    }
                }
            }
            val dynamic = options[AppCategory.APPS].orEmpty()
            if (dynamic.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dynamic, key = { it.id }) { option ->
                            AppChip(
                                text = option.name,
                                selected = selection.appOption == option.id,
                                onClick = { vm.selectOption(AppCategory.APPS, option.id) },
                            )
                        }
                    }
                }
            }
        } else {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameRanking.entries) { ranking ->
                        AppChip(
                            text = gameRankingLabel(ranking),
                            selected = selection.gameRanking == ranking,
                            onClick = { vm.selectGameRanking(ranking) },
                        )
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameSubCategory.entries) { sub ->
                        AppChip(
                            text = gameSubCategoryLabel(sub),
                            selected = selection.gameSubCategory == sub,
                            onClick = { vm.selectGameSubCategory(sub) },
                        )
                    }
                }
            }
            val dynamic = options[AppCategory.GAMES].orEmpty()
            if (dynamic.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dynamic, key = { it.id }) { option ->
                            AppChip(
                                text = option.name,
                                selected = selection.gameOption == option.id,
                                onClick = { vm.selectOption(AppCategory.GAMES, option.id) },
                            )
                        }
                    }
                }
            }
        }
        if (current.loading && current.items.isEmpty()) {
            item { LoadingView() }
        } else if (current.errorMessage.isNotBlank() && current.items.isEmpty()) {
            item { ErrorView(current.errorMessage, onRetry = { vm.refresh(category) }) }
        } else if (current.items.isEmpty() && !current.loading) {
            item { EmptyView(stringResource(Res.string.no_apps)) }
        }
        items(current.items, key = { it.app.packageName }) { item ->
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
        if (current.loadingMore) {
            item { LoadingView() }
        }
        if (current.errorMessage.isNotBlank() && current.items.isNotEmpty()) {
            item { ErrorView(current.errorMessage, onRetry = { vm.refresh(category) }) }
        }
        if (current.hasMore && current.items.isNotEmpty() && !current.loading) {
            item {
                androidx.compose.material3.FilledTonalButton(
                    onClick = { vm.loadMore(category) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(Res.string.view_more))
                }
            }
        }
    }
}

@Composable
private fun appSubCategoryLabel(sub: AppSubCategory): String = when (sub) {
    AppSubCategory.TOOLS -> stringResource(Res.string.category_tools)
    AppSubCategory.MEDIA -> stringResource(Res.string.category_media)
    AppSubCategory.SOCIAL -> stringResource(Res.string.category_social)
    AppSubCategory.OFFICE -> stringResource(Res.string.category_office)
    AppSubCategory.EDUCATION -> stringResource(Res.string.category_education)
    AppSubCategory.SHOPPING -> stringResource(Res.string.category_shopping)
    AppSubCategory.SPORTS -> stringResource(Res.string.category_sports)
    else -> sub.name
}

@Composable
private fun gameRankingLabel(ranking: GameRanking): String = when (ranking) {
    GameRanking.HOT -> stringResource(Res.string.ranking_hot)
    GameRanking.NEW -> stringResource(Res.string.ranking_new)
    GameRanking.SELL -> stringResource(Res.string.ranking_sell)
}

@Composable
private fun gameSubCategoryLabel(sub: GameSubCategory): String = when (sub) {
    GameSubCategory.ALL -> stringResource(Res.string.game_category_all)
    GameSubCategory.STRATEGY -> stringResource(Res.string.game_category_strategy)
    GameSubCategory.ACTION -> stringResource(Res.string.game_category_action)
    GameSubCategory.RACING -> stringResource(Res.string.game_category_racing)
    GameSubCategory.RPG -> stringResource(Res.string.game_category_rpg)
    GameSubCategory.CARD -> stringResource(Res.string.game_category_card)
    GameSubCategory.FIGHTING -> stringResource(Res.string.game_category_fighting)
    GameSubCategory.KIDS -> stringResource(Res.string.game_category_kids)
    GameSubCategory.CASUAL -> stringResource(Res.string.game_category_casual)
    GameSubCategory.FLIGHT -> stringResource(Res.string.game_category_flight)
    GameSubCategory.RUNNER -> stringResource(Res.string.game_category_runner)
    else -> sub.name
}
