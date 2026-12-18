package top.app.market

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.BackEventCompat
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import top.app.market.domain.model.market.AppSource
import top.app.market.domain.model.market.MarketAppInfo
import top.app.market.domain.model.theme.ThemeColorMode
import top.app.market.resources.Res
import top.app.market.resources.app_detail
import top.app.market.ui.AppDetailScreen
import top.app.market.ui.HistoricalVersionsScreen
import top.app.market.ui.MarketTheme
import top.app.market.ui.MarketPredictiveBackHandler
import top.app.market.ui.MarketPredictiveBackSurface
import top.app.market.viewmodel.ThemeSettingsViewModel
import org.jetbrains.compose.resources.stringResource

class AppDetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val request = parseDetailRequest(intent)
        if (request == null) {
            finish()
            return
        }
        setContent {
            val themeVm = koinViewModel<ThemeSettingsViewModel>()
            val theme by themeVm.uiState.collectAsStateWithLifecycle()
            val darkMode = when (theme.colorMode) {
                ThemeColorMode.LIGHT -> false
                ThemeColorMode.DARK -> true
                ThemeColorMode.SYSTEM -> isSystemInDarkTheme()
            }
            DisposableEffect(darkMode) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkMode },
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
                onDispose {}
            }
            MarketTheme(state = theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    DetailHost(initial = request, onFinish = ::finish)
                }
            }
        }
    }

    private fun parseDetailRequest(intent: Intent?): DetailRequest? {
        val appId = intent?.getLongExtra(EXTRA_APP_ID, 0L) ?: 0L
        val packageName = intent?.getStringExtra(EXTRA_PACKAGE).orEmpty()
        if (appId <= 0L && packageName.isBlank()) return null
        val source = runCatching {
            AppSource.valueOf(intent?.getStringExtra(EXTRA_SOURCE) ?: AppSource.XIAOMI.name)
        }.getOrDefault(AppSource.XIAOMI)
        return DetailRequest(
            appId = appId,
            packageName = packageName,
            source = source,
            query = intent?.getStringExtra(EXTRA_QUERY),
        )
    }

    companion object {
        private const val EXTRA_APP_ID = "top.app.market.extra.APP_ID"
        private const val EXTRA_PACKAGE = "top.app.market.extra.PACKAGE"
        private const val EXTRA_SOURCE = "top.app.market.extra.SOURCE"
        private const val EXTRA_QUERY = "top.app.market.extra.QUERY"

        fun intent(context: Context, app: MarketAppInfo, query: String? = null): Intent =
            intent(context, app.appId, app.packageName, app.source, query)

        fun intent(
            context: Context,
            appId: Long,
            packageName: String,
            source: AppSource,
            query: String? = null,
        ): Intent {
            val intent = Intent(context, AppDetailActivity::class.java).apply {
                putExtra(EXTRA_APP_ID, appId)
                putExtra(EXTRA_PACKAGE, packageName)
                putExtra(EXTRA_SOURCE, source.name)
                if (query != null) putExtra(EXTRA_QUERY, query)
            }
            if (context !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            return intent
        }
    }
}

private data class DetailRequest(
    val appId: Long,
    val packageName: String,
    val source: AppSource,
    val query: String?,
)

private sealed interface DetailEntry {
    data class Detail(val request: DetailRequest) : DetailEntry
    data class History(val app: MarketAppInfo) : DetailEntry
}

@Composable
private fun DetailHost(
    initial: DetailRequest,
    onFinish: () -> Unit,
) {
    val stack = remember { mutableStateListOf<DetailEntry>(DetailEntry.Detail(initial)) }
    var progress by remember { mutableFloatStateOf(0f) }
    var swipeEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_NONE) }

    fun goBack() {
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else onFinish()
    }

    fun pushDetail(app: MarketAppInfo) {
        stack.add(
            DetailEntry.Detail(
                DetailRequest(
                    appId = app.appId,
                    packageName = app.packageName,
                    source = app.source,
                    query = null,
                ),
            ),
        )
    }

    fun pushHistory(app: MarketAppInfo) {
        stack.add(DetailEntry.History(app))
    }

    MarketPredictiveBackHandler(
        enabled = stack.size > 1,
        onProgress = { value, edge ->
            progress = value
            swipeEdge = edge
        },
        onBack = ::goBack,
    )

    val top = stack.last()
    val activeProgress = if (stack.size > 1) progress else 0f
    Box(modifier = Modifier.fillMaxSize()) {
        if (activeProgress > 0f && stack.size > 1) {
            Box(modifier = Modifier.fillMaxSize()) {
                DetailEntryContent(
                    entry = stack[stack.lastIndex - 1],
                    onBack = {},
                    onOpenApp = {},
                    onOpenHistory = {},
                )
            }
        }
        MarketPredictiveBackSurface(
            progress = activeProgress,
            swipeEdge = swipeEdge,
            modifier = Modifier.fillMaxSize(),
        ) {
            DetailEntryContent(
                entry = top,
                onBack = ::goBack,
                onOpenApp = ::pushDetail,
                onOpenHistory = ::pushHistory,
            )
        }
    }
}

@Composable
private fun DetailEntryContent(
    entry: DetailEntry,
    onBack: () -> Unit,
    onOpenApp: (MarketAppInfo) -> Unit,
    onOpenHistory: (MarketAppInfo) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
        when (entry) {
            is DetailEntry.Detail -> AppDetailScreen(
                appId = entry.request.appId,
                packageName = entry.request.packageName,
                source = entry.request.source,
                externalQuery = entry.request.query,
                onBack = onBack,
                onOpenApp = onOpenApp,
                onOpenHistory = onOpenHistory,
            )
            is DetailEntry.History -> HistoricalVersionsScreen(
                app = entry.app,
                onBack = onBack,
            )
        }
    }
}
