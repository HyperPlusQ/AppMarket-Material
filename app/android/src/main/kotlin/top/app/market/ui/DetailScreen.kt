package top.app.market.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import top.app.market.domain.model.download.DownloadPhase
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.market.AppDetail
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.today.TodayFeaturedItem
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
    preview: TodayFeaturedItem?,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
) {
    val vm = koinViewModel<top.app.market.viewmodel.TodayViewModel>()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val article = state.article
    val title = article?.title?.takeIf { it.isNotBlank() } ?: preview?.title.orEmpty()
    val award = article?.awardName.orEmpty().ifBlank { preview?.awardName.orEmpty() }
    val loadedHeader = article?.headerImage.orEmpty()
    val coverUrl = loadedHeader.ifBlank { preview?.coverImage.orEmpty() }
    val coverPreviewUrl = if (loadedHeader.isNotBlank()) {
        article?.headerImagePreview?.ifBlank { preview?.coverImage.orEmpty() }.orEmpty()
    } else {
        ""
    }
    Column(Modifier.fillMaxSize()) {
        MarketTopBar(
            title = stringResource(Res.string.today_article),
            onBack = onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 头图在首帧就用 preview 渲染，保证共享元素与目标容器同时组合。
            if (coverUrl.isNotBlank()) {
                ArticleImage(
                    url = coverUrl,
                    previewUrl = coverPreviewUrl,
                    contentDescription = title,
                    maxHeight = 360.dp,
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                )
                if (award.isNotBlank()) {
                    Text(
                        text = award,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            when {
                article != null -> {
                    val hideLeadingBanner = coverUrl.isNotBlank() &&
                        article.blocks.firstOrNull() is TodayArticleBlock.Banner
                    article.blocks.forEachIndexed { index, block ->
                        when (block) {
                            is TodayArticleBlock.Banner -> if (!(index == 0 && hideLeadingBanner)) {
                                ArticleImage(
                                    url = block.imageUrl,
                                    previewUrl = block.previewImageUrl,
                                    contentDescription = null,
                                    width = block.width,
                                    height = block.height,
                                )
                            }
                            is TodayArticleBlock.Image -> ArticleImage(
                                url = block.imageUrl,
                                contentDescription = null,
                                width = block.width,
                                height = block.height,
                            )
                            is TodayArticleBlock.RichText -> ArticleRichText(block.html)
                            is TodayArticleBlock.App -> MarketCard(
                                modifier = Modifier.fillMaxWidth(),
                            ) {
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
                state.articleLoading -> LoadingView()
                state.articleError.isNotBlank() -> ErrorView(
                    message = state.articleError,
                    onRetry = {
                        preview?.let { vm.loadArticle(it.rId.ifBlank { it.articleLink }) }
                    },
                )
                else -> EmptyView(title = stringResource(Res.string.today_article_empty))
            }
        }
    }
}

@Composable
private fun ArticleImage(
    url: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    previewUrl: String = "",
    width: Int = 0,
    height: Int = 0,
    maxHeight: Dp = 460.dp,
) {
    if (url.isBlank()) return
    val shape = MaterialTheme.shapes.large
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        val ratio = if (width > 0 && height > 0) {
            (width.toFloat() / height.toFloat()).coerceIn(0.25f, 4f)
        } else {
            16f / 9f
        }
        val targetHeight = minOf(maxWidth / ratio, maxHeight).coerceAtLeast(160.dp)
        val targetWidth = (targetHeight * ratio).coerceAtMost(maxWidth)
        Box(
            modifier = Modifier
                .width(targetWidth)
                .height(targetHeight)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            if (previewUrl.isNotBlank() && previewUrl != url) {
                AsyncImage(
                    model = previewUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            }
            AsyncImage(
                model = url,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
private fun ArticleRichText(html: String) {
    val parts = remember(html) { parseArticleHtml(html) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        parts.forEach { part ->
            when (part) {
                is ArticleRichPart.TextPart -> if (part.text.isNotBlank()) {
                    Text(
                        text = part.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        lineHeight = 26.sp,
                    )
                }
                is ArticleRichPart.ImagePart -> ArticleImage(
                    url = part.url,
                    contentDescription = null,
                )
            }
        }
    }
}

private sealed interface ArticleRichPart {
    data class TextPart(val text: AnnotatedString) : ArticleRichPart
    data class ImagePart(val url: String) : ArticleRichPart
}

private val htmlImageTag = Regex("(?is)<img\\b[^>]*>")
private val htmlImageSrc = Regex("(?is)\\bsrc\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))")
private val htmlImageDataSrc = Regex("(?is)\\bdata-src\\s*=\\s*(?:\"([^\"]*)\"|'([^']*)'|([^\\s>]+))")
private val htmlTag = Regex("<[^>]+>")
private val htmlScriptStyle = Regex("(?is)<(script|style)\\b[^>]*>.*?</\\1>")
private val htmlComment = Regex("(?s)<!--.*?-->")
private val htmlWhitespace = Regex("[\\s\\u00A0]+")
private val htmlEntity = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z]+);")
private val namedEntities = mapOf(
    "amp" to "&",
    "lt" to "<",
    "gt" to ">",
    "quot" to "\"",
    "apos" to "'",
    "nbsp" to " ",
    "ensp" to " ",
    "emsp" to " ",
    "thinsp" to " ",
    "mdash" to "—",
    "ndash" to "–",
    "hellip" to "…",
    "lsquo" to "‘",
    "rsquo" to "’",
    "ldquo" to "“",
    "rdquo" to "”",
    "middot" to "·",
    "bull" to "•",
    "copy" to "©",
    "reg" to "®",
    "trade" to "™",
    "times" to "×",
    "divide" to "÷",
    "deg" to "°",
    "laquo" to "«",
    "raquo" to "»",
    "yen" to "¥",
    "euro" to "€",
    "pound" to "£",
)

private fun parseArticleHtml(html: String): List<ArticleRichPart> {
    val cleaned = html
        .replace(htmlComment, "")
        .replace(htmlScriptStyle, "")
    val parts = mutableListOf<ArticleRichPart>()
    var cursor = 0
    for (match in htmlImageTag.findAll(cleaned)) {
        if (match.range.first > cursor) {
            val text = htmlFragmentToAnnotated(cleaned.substring(cursor, match.range.first))
            if (text.isNotBlank()) parts += ArticleRichPart.TextPart(text)
        }
        val url = extractImageUrl(match.value)
        if (url.isNotBlank()) parts += ArticleRichPart.ImagePart(url)
        cursor = match.range.last + 1
    }
    if (cursor < cleaned.length) {
        val text = htmlFragmentToAnnotated(cleaned.substring(cursor))
        if (text.isNotBlank()) parts += ArticleRichPart.TextPart(text)
    }
    return parts
}

private fun extractImageUrl(tag: String): String {
    fun value(regex: Regex): String {
        val match = regex.find(tag) ?: return ""
        return match.groupValues.drop(1).firstOrNull { it.isNotBlank() }.orEmpty()
    }
    return value(htmlImageSrc).ifBlank { value(htmlImageDataSrc) }.trim()
}

private fun decodeHtmlEntities(input: String): String =
    htmlEntity.replace(input) { match ->
        val token = match.groupValues[1]
        val decoded = when {
            token.startsWith("#x", ignoreCase = true) ->
                token.drop(2).toIntOrNull(16)?.let(::codePointToString)
            token.startsWith("#") ->
                token.drop(1).toIntOrNull()?.let(::codePointToString)
            else -> namedEntities[token.lowercase()]
        }
        decoded ?: match.value
    }

private fun codePointToString(codePoint: Int): String =
    if (Character.isValidCodePoint(codePoint)) {
        String(Character.toChars(codePoint))
    } else {
        ""
    }

private fun htmlFragmentToAnnotated(fragment: String): AnnotatedString = buildAnnotatedString {
    var bold = 0
    var italic = 0
    var underline = 0
    var strike = 0
    var heading = 0
    var pendingNewlines = 0
    var pendingBullet = false
    var cursor = 0

    for (match in htmlTag.findAll(fragment)) {
        if (match.range.first > cursor) {
            val raw = fragment.substring(cursor, match.range.first)
            var text = decodeHtmlEntities(raw)
                .replace('\u00A0', ' ')
                .replace(htmlWhitespace, " ")
            if ((length == 0 || pendingNewlines > 0) && text.isNotEmpty()) {
                text = text.trimStart()
            }
            if (text.isNotBlank()) {
                if (length > 0 && pendingNewlines > 0) {
                    append("\n".repeat(pendingNewlines.coerceAtMost(4)))
                }
                pendingNewlines = 0
                if (pendingBullet) {
                    append("• ")
                    pendingBullet = false
                }
                val decorations = buildList {
                    if (underline > 0) add(TextDecoration.Underline)
                    if (strike > 0) add(TextDecoration.LineThrough)
                }
                val style = SpanStyle(
                    fontWeight = if (bold > 0 || heading > 0) FontWeight.Bold else null,
                    fontStyle = if (italic > 0) FontStyle.Italic else null,
                    textDecoration = decorations.takeIf { it.isNotEmpty() }?.let(TextDecoration::combine),
                    fontSize = when (heading) {
                        1 -> 1.6.em
                        2 -> 1.45.em
                        3 -> 1.3.em
                        4 -> 1.15.em
                        in 5..6 -> 1.1.em
                        else -> TextUnit.Unspecified
                    },
                )
                withStyle(style) { append(text) }
            }
        }
        cursor = match.range.last + 1

        val rawTag = match.value
        val inner = rawTag.substring(1, rawTag.length - 1).trim()
        if (inner.isEmpty() || inner.startsWith("!")) continue
        val closing = inner.startsWith("/")
        val body = if (closing) inner.substring(1).trim() else inner
        val name = body.takeWhile { !it.isWhitespace() }.trimEnd('/').lowercase()
        if (!closing) {
            when {
                name == "br" -> pendingNewlines = (pendingNewlines + 1).coerceAtMost(4)
                name == "p" || name == "div" || name == "section" || name == "blockquote" ->
                    pendingNewlines = maxOf(pendingNewlines, 2)
                name == "h1" || name == "h2" || name == "h3" || name == "h4" || name == "h5" || name == "h6" -> {
                    pendingNewlines = maxOf(pendingNewlines, 2)
                    heading = name.removePrefix("h").toIntOrNull() ?: 3
                }
                name == "li" -> {
                    pendingNewlines = maxOf(pendingNewlines, 1)
                    pendingBullet = true
                }
                name == "b" || name == "strong" -> bold++
                name == "i" || name == "em" -> italic++
                name == "u" -> underline++
                name == "s" || name == "strike" || name == "del" -> strike++
            }
        } else {
            when (name) {
                "p", "div", "section", "blockquote" ->
                    pendingNewlines = maxOf(pendingNewlines, 2)
                "h1", "h2", "h3", "h4", "h5", "h6" -> {
                    pendingNewlines = maxOf(pendingNewlines, 2)
                    heading = 0
                }
                "li" -> pendingNewlines = maxOf(pendingNewlines, 1)
                "b", "strong" -> bold = (bold - 1).coerceAtLeast(0)
                "i", "em" -> italic = (italic - 1).coerceAtLeast(0)
                "u" -> underline = (underline - 1).coerceAtLeast(0)
                "s", "strike", "del" -> strike = (strike - 1).coerceAtLeast(0)
            }
        }
    }
    if (cursor < fragment.length) {
        var text = decodeHtmlEntities(fragment.substring(cursor))
            .replace('\u00A0', ' ')
            .replace(htmlWhitespace, " ")
        if ((length == 0 || pendingNewlines > 0) && text.isNotEmpty()) {
            text = text.trimStart()
        }
        if (text.isNotBlank()) {
            if (length > 0 && pendingNewlines > 0) {
                append("\n".repeat(pendingNewlines.coerceAtMost(4)))
            }
            if (pendingBullet) append("• ")
            val decorations = buildList {
                if (underline > 0) add(TextDecoration.Underline)
                if (strike > 0) add(TextDecoration.LineThrough)
            }
            val style = SpanStyle(
                fontWeight = if (bold > 0 || heading > 0) FontWeight.Bold else null,
                fontStyle = if (italic > 0) FontStyle.Italic else null,
                textDecoration = decorations.takeIf { it.isNotEmpty() }?.let(TextDecoration::combine),
                fontSize = when (heading) {
                    1 -> 1.6.em
                    2 -> 1.45.em
                    3 -> 1.3.em
                    4 -> 1.15.em
                    in 5..6 -> 1.1.em
                    else -> TextUnit.Unspecified
                },
            )
            withStyle(style) { append(text) }
        }
    }
}
