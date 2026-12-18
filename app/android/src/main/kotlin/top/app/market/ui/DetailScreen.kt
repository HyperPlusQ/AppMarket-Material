package top.app.market.ui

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import top.app.market.domain.model.download.DownloadPhase
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppDetail
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.market.ScreenshotOrientation
import top.app.market.domain.model.today.TodayArticle
import top.app.market.domain.model.today.TodayArticleBlock
import top.app.market.resources.Res
import top.app.market.resources.age_rating
import top.app.market.resources.anonymous_user
import top.app.market.resources.app_detail
import top.app.market.resources.app_info
import top.app.market.resources.app_size
import top.app.market.resources.app_update_time
import top.app.market.resources.app_version
import top.app.market.resources.back
import top.app.market.resources.cancel_download
import top.app.market.resources.category
import top.app.market.resources.change_log
import top.app.market.resources.comments_and_scores
import top.app.market.resources.copy_package_name
import top.app.market.resources.detail_failed
import top.app.market.resources.download_count
import top.app.market.resources.featured
import top.app.market.resources.historical_versions
import top.app.market.resources.install
import top.app.market.resources.introduction
import top.app.market.resources.no_change_log
import top.app.market.resources.num_comments
import top.app.market.resources.open
import top.app.market.resources.package_name
import top.app.market.resources.privacy_policy
import top.app.market.resources.read
import top.app.market.resources.registration_num
import top.app.market.resources.reinstall
import top.app.market.resources.reserve
import top.app.market.resources.retry
import top.app.market.resources.same_developer
import top.app.market.resources.today_article
import top.app.market.resources.today_article_empty
import top.app.market.resources.update
import top.app.market.ui.model.AppActionKind
import top.app.market.ui.model.actionKind
import top.app.market.viewmodel.AppDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AppDetailScreen(
    appId: Long,
    packageName: String,
    source: AppSource,
    externalQuery: String? = null,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    onOpenHistory: (MarketAppInfo) -> Unit,
) {
    val vm = koinViewModel<AppDetailViewModel>(key = "detail-$source-$packageName")
    val state by vm.uiState.collectAsStateWithLifecycle()
    val downloads by vm.downloadStates.collectAsStateWithLifecycle()
    val showComments by vm.showComments.collectAsStateWithLifecycle()
    val showSameDeveloper by vm.showSameDeveloper.collectAsStateWithLifecycle()
    val showPromotions by vm.showPromotions.collectAsStateWithLifecycle()
    LaunchedEffect(appId, packageName, source, externalQuery) {
        vm.load(appId, packageName, externalQuery = externalQuery, source = source)
    }
    val detail = state.detail
    Column(Modifier.fillMaxSize()) {
        MarketTopBar(
            title = "",
            onBack = onBack,
        )
        if (state.loading && detail == null) {
            LoadingView()
        } else if (state.errorMessage.isNotBlank() && detail == null) {
            ErrorView(
                message = state.errorMessage,
                onRetry = { vm.load(appId, packageName, externalQuery = externalQuery, source = source) },
            )
        } else if (detail != null) {
            AppDetailContent(
                detail = detail,
                action = state.actionKind,
                download = downloads[packageName],
                isPlaceholder = state.isPlaceholder,
                showComments = showComments,
                showSameDeveloper = showSameDeveloper,
                showPromotions = showPromotions,
                onInstall = { vm.install(detail.app) },
                onOpen = { vm.openApp(detail.app) },
                onCancel = { vm.cancelDownload(packageName) },
                onInstallDownloaded = { vm.installDownloaded(packageName) },
                onOpenApp = onOpenApp,
                onOpenHistory = { onOpenHistory(detail.app) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AppDetailContent(
    detail: AppDetail,
    action: AppActionKind?,
    download: top.app.market.domain.model.download.DownloadState?,
    isPlaceholder: Boolean,
    showComments: Boolean,
    showSameDeveloper: Boolean,
    showPromotions: Boolean,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onInstallDownloaded: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    onOpenHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val app = detail.app
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    app.publisherName.ifBlank { app.packageName },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    app.displayName,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app.icon, app.displayName, size = 88.dp)
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RatingBadge(app.ratingScore)
                            if (detail.commentCount > 0) {
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    stringResource(Res.string.num_comments, detail.commentCount.toInt()),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (detail.downloadCount > 0) {
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "${formatCount(detail.downloadCount)} ${stringResource(Res.string.download_count)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (app.versionName.isNotBlank()) {
                                Text(
                                    "v${app.versionName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (app.apkSize > 0) {
                                if (app.versionName.isNotBlank()) Spacer(Modifier.width(8.dp))
                                Text(
                                    formatSize(app.apkSize),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                DetailActionArea(
                    app = app,
                    action = action,
                    download = download,
                    onInstall = onInstall,
                    onOpen = onOpen,
                    onCancel = onCancel,
                    onInstallDownloaded = onInstallDownloaded,
                )
            }
        }
        if (detail.brief.isNotBlank()) {
            item {
                Text(
                    detail.brief,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (detail.screenshots.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(detail.screenshots) { shot ->
                        val landscape = shot.orientation == ScreenshotOrientation.LANDSCAPE
                        AsyncImage(
                            model = shot.url,
                            contentDescription = null,
                            modifier = Modifier
                                .height(if (landscape) 200.dp else 320.dp)
                                .width(if (landscape) 356.dp else 180.dp)
                                .clip(MaterialTheme.shapes.large),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
        if (detail.introduction.isNotBlank()) {
            item {
                DetailSection(stringResource(Res.string.introduction)) {
                    Text(detail.introduction, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (detail.changeLog.isNotBlank()) {
            item {
                DetailSection(stringResource(Res.string.change_log)) {
                    Text(detail.changeLog, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        if (showPromotions && detail.promotions.isNotEmpty()) {
            item {
                DetailSection(stringResource(Res.string.featured)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        detail.promotions.forEach { promotion ->
                            MarketCard(modifier = Modifier.fillMaxWidth()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = promotion.previewImageUrl,
                                        contentDescription = promotion.title,
                                        modifier = Modifier.size(76.dp),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Column(Modifier.padding(12.dp)) {
                                        Text(
                                            promotion.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (promotion.description.isNotBlank()) {
                                            Text(
                                                promotion.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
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
        item {
            DetailSection(stringResource(Res.string.app_info)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detail.category.isNotBlank()) InfoLine(stringResource(Res.string.category), detail.category)
                    if (detail.ageClassification.isNotBlank()) InfoLine(stringResource(Res.string.age_rating), detail.ageClassification)
                    if (detail.downloadCount > 0) InfoLine(stringResource(Res.string.download_count), formatCount(detail.downloadCount))
                    if (app.apkSize > 0) InfoLine(stringResource(Res.string.app_size), formatSize(app.apkSize))
                    if (detail.updateTime > 0) {
                        InfoLine(stringResource(Res.string.app_update_time), formatTimestamp(detail.updateTime))
                    }
                    if (app.versionName.isNotBlank()) InfoLine(stringResource(Res.string.app_version), app.versionName)
                    InfoLine(stringResource(Res.string.package_name), app.packageName)
                    if (detail.registrationNum.isNotBlank()) {
                        InfoLine(stringResource(Res.string.registration_num), detail.registrationNum)
                    }
                    if (detail.privacyUrl.isNotBlank()) {
                        InfoLine(stringResource(Res.string.privacy_policy), detail.privacyUrl)
                    }
                    TextButton(onClick = onOpenHistory) {
                        Icon(
                            Icons.Rounded.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(Res.string.historical_versions))
                    }
                }
            }
        }
        if (showSameDeveloper && detail.sameDeveloperApps.isNotEmpty()) {
            item {
                DetailSection(stringResource(Res.string.same_developer)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        detail.sameDeveloperApps.forEach { item ->
                            MarketCard(onClick = { onOpenApp(item) }, modifier = Modifier.fillMaxWidth()) {
                                AppListRow(
                                    app = item,
                                    action = AppActionKind.INSTALL,
                                    download = null,
                                    onClick = { onOpenApp(item) },
                                    onAction = { onOpenApp(item) },
                                    showDescription = true,
                                )
                            }
                        }
                    }
                }
            }
        }
        if (showComments && detail.comments.isNotEmpty()) {
            item {
                DetailSection(stringResource(Res.string.comments_and_scores)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        detail.comments.take(8).forEach { comment ->
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        comment.userName.ifBlank { stringResource(Res.string.anonymous_user) },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        "%.1f".format(comment.score),
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                }
                                Text(comment.content, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun DetailActionArea(
    app: MarketAppInfo,
    action: AppActionKind?,
    download: top.app.market.domain.model.download.DownloadState?,
    onInstall: () -> Unit,
    onOpen: () -> Unit,
    onCancel: () -> Unit,
    onInstallDownloaded: () -> Unit,
) {
    val phase = download?.phase
    val active = phase == DownloadPhase.QUEUED || phase == DownloadPhase.DOWNLOADING ||
        phase == DownloadPhase.INSTALLING || phase == DownloadPhase.AWAITING_USER_ACTION
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = {
                when {
                    active -> onCancel()
                    phase == DownloadPhase.DOWNLOADED -> onInstallDownloaded()
                    phase == DownloadPhase.FAILED -> onInstall()
                    action == AppActionKind.OPEN -> onOpen()
                    action == AppActionKind.RESERVE -> Unit
                    else -> onInstall()
                }
            },
            modifier = Modifier.height(48.dp).widthIn(min = 140.dp),
            enabled = action != AppActionKind.RESERVE || active,
            shape = androidx.compose.foundation.shape.CircleShape,
            contentPadding = PaddingValues(horizontal = 24.dp),
        ) {
            when {
                active -> {
                    Icon(Icons.Rounded.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (phase == DownloadPhase.DOWNLOADING && download?.progress != null) {
                            "${download.progress}%"
                        } else {
                            stringResource(Res.string.cancel_download)
                        }
                    )
                }
                action == AppActionKind.OPEN -> {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.open))
                }
                action == AppActionKind.UPDATE -> {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(Res.string.update))
                }
                else -> {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (phase) {
                            DownloadPhase.DOWNLOADED -> stringResource(Res.string.install)
                            DownloadPhase.FAILED -> stringResource(Res.string.retry)
                            else -> if (action == AppActionKind.RESERVE) stringResource(Res.string.reserve) else stringResource(Res.string.install)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.6f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatTimestamp(seconds: Long): String {
    val millis = if (seconds < 100_000_000_000L) seconds * 1000L else seconds
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(millis))
}

@Composable
fun TodayArticleScreen(
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
) {
    val vm = koinViewModel<top.app.market.viewmodel.TodayViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val article = state.article
    Column(Modifier.fillMaxSize()) {
        MarketTopBar(
            title = stringResource(Res.string.today_article),
            onBack = onBack,
        )
        when {
            state.articleLoading -> LoadingView()
            state.articleError.isNotBlank() -> ErrorView(state.articleError)
            article == null -> EmptyView(title = stringResource(Res.string.today_article_empty))
            else -> ArticleContent(article, onOpenApp)
        }
    }
}

@Composable
private fun ArticleContent(article: TodayArticle, onOpenApp: (MarketAppInfo) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text(
                article.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
            )
            if (article.awardName.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    article.awardName,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        items(article.blocks.size) { index ->
            when (val block = article.blocks[index]) {
                is TodayArticleBlock.Banner -> {
                    AsyncImage(
                        model = block.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop,
                    )
                }
                is TodayArticleBlock.Image -> {
                    AsyncImage(
                        model = block.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.large),
                        contentScale = ContentScale.Crop,
                    )
                }
                is TodayArticleBlock.RichText -> {
                    Text(
                        text = block.html.stripHtml(),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
                is TodayArticleBlock.App -> {
                    MarketCard(onClick = { onOpenApp(block.value) }, modifier = Modifier.fillMaxWidth()) {
                        AppListRow(
                            app = block.value,
                            action = block.value.actionKind(),
                            download = null,
                            onClick = { onOpenApp(block.value) },
                            onAction = { onOpenApp(block.value) },
                        )
                    }
                }
            }
        }
    }
}

private fun String.stripHtml(): String = this
    .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
    .replace(Regex("</p>", RegexOption.IGNORE_CASE), "\n")
    .replace(Regex("<[^>]+>"), "")
    .replace("&nbsp;", " ")
    .replace("&amp;", "&")
    .replace("&lt;", "<")
    .replace("&gt;", ">")
    .replace(Regex("\\n{3,}"), "\n\n")
    .trim()
