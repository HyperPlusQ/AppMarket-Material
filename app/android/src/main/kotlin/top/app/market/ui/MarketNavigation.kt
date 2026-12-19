@file:OptIn(
    androidx.compose.animation.ExperimentalSharedTransitionApi::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package top.app.market.ui

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import top.app.market.domain.model.market.AppCategory
import top.app.market.domain.model.today.TodayFeaturedItem

/**
 * 通用页面栈，直接以 [SeekableTransitionState] 作为动画的唯一事实来源。
 *
 * 返回手势只改变过渡进度，不修改页面状态；手势提交后从当前进度继续播放到 1，
 * 手势取消则从当前进度反向播放回 0，因此不会再出现“先跳回 0 再出栈”的闪烁。
 */
@Stable
class MarketNavState<T>(
    initialBackStack: List<T>,
    private val scope: CoroutineScope,
) {
    var backStack by mutableStateOf(initialBackStack)
        private set

    internal val transitionState = SeekableTransitionState(initialBackStack)

    var swipeEdge by mutableIntStateOf(BackEventCompat.EDGE_NONE)
        private set

    val current: T get() = backStack.last()
    val canGoBack: Boolean get() = backStack.size > 1
    private val backTarget: List<T> get() = backStack.dropLast(1)

    fun push(route: T) {
        if (backStack.lastOrNull() == route) return
        val next = backStack + route
        backStack = next
        scope.launch { transitionState.animateTo(next) }
    }

    fun pop() {
        if (!canGoBack) return
        val next = backStack.dropLast(1)
        backStack = next
        scope.launch { transitionState.animateTo(next) }
    }

    /** 用于 Tab 切换/外部深链跳转：直接切换页面栈，不做预测式返回动画。 */
    fun reset(stack: List<T>) {
        if (stack.isEmpty()) return
        backStack = stack
        swipeEdge = BackEventCompat.EDGE_NONE
        scope.launch { transitionState.snapTo(stack) }
    }

    internal suspend fun seekBack(progress: Float, edge: Int) {
        swipeEdge = edge
        transitionState.seekTo(progress, backTarget)
    }

    internal suspend fun commitBack() {
        val next = backTarget
        backStack = next
        swipeEdge = BackEventCompat.EDGE_NONE
        // 目标状态与 seek 阶段一致，animateTo 会从当前 fraction 继续，而不是重置进度。
        transitionState.animateTo(next)
    }

    internal fun cancelBack() {
        swipeEdge = BackEventCompat.EDGE_NONE
        scope.launch { transitionState.animateTo(backStack) }
    }
}

@Composable
fun <T> rememberMarketNavState(initialBackStack: List<T>): MarketNavState<T> {
    val scope = rememberCoroutineScope()
    return remember { MarketNavState(initialBackStack, scope) }
}

data class MarketNavScene(
    val sharedTransitionScope: SharedTransitionScope,
    val visibilityScope: AnimatedVisibilityScope,
)

val LocalMarketNavScene = compositionLocalOf<MarketNavScene?> { null }

/**
 * 原生 Compose 导航宿主：Activity 返回手势 + Transition AnimatedContent + SharedTransitionLayout。
 *
 * 禁止在调用方再用 BackHandler/onBackPressed 自行处理页面返回，否则会绕过预测式返回。
 */
@Composable
fun <T> MarketNavHost(
    state: MarketNavState<T>,
    modifier: Modifier = Modifier,
    opaqueBackground: Boolean = true,
    content: @Composable (T) -> Unit,
) {
    PredictiveBackHandler(enabled = state.canGoBack) { events ->
        try {
            events.collect { event ->
                state.seekBack(event.progress, event.swipeEdge)
            }
            state.commitBack()
        } catch (cancelled: CancellationException) {
            state.cancelBack()
            throw cancelled
        }
    }

    val transition = rememberTransition(state.transitionState, label = "MarketNav")
    SharedTransitionLayout(modifier = modifier) {
        val sharedScope = this
        transition.AnimatedContent(
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                val popping = targetState.size < initialState.size
                val transform: ContentTransform = if (popping) {
                    (
                        EnterTransition.None
                    ) togetherWith (
                        scaleOut(tween(280), targetScale = 0.92f) +
                            slideOutHorizontally(tween(280)) { it / 7 }
                    )
                } else {
                    (
                        fadeIn(tween(200)) + slideInHorizontally(tween(280)) { it / 6 }
                    ) togetherWith (
                        fadeOut(tween(160)) + scaleOut(tween(240), targetScale = 0.98f)
                    )
                }
                if (popping) {
                    // 返回时让下层页面留在当前页面下面，由当前页面缩小/滑出露出下层。
                    transform.targetContentZIndex = -1f
                }
                transform.using(SizeTransform(clip = false))
            },
            contentAlignment = Alignment.Center,
            contentKey = { it.lastOrNull() },
        ) { snapshot ->
            val scene = remember(sharedScope, this) {
                MarketNavScene(sharedScope, this)
            }
            CompositionLocalProvider(LocalMarketNavScene provides scene) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (opaqueBackground) {
                                Modifier.background(MaterialTheme.colorScheme.background)
                            } else {
                                Modifier
                            },
                        ),
                ) {
                    content(snapshot.last())
                }
            }
        }
    }
}

/**
 * 在页面内声明共享边界。配合 [MarketNavHost] 中的 AnimatedContent 使用，
 * 两端使用同一个 key 即自动获得原生 shared bounds 过渡。
 */
@Composable
fun Modifier.marketSharedBounds(
    key: String,
    clipShape: Shape = RectangleShape,
    zIndexInOverlay: Float = 0f,
): Modifier {
    val scene = LocalMarketNavScene.current ?: return this
    return with(scene.sharedTransitionScope) {
        sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = scene.visibilityScope,
            zIndexInOverlay = zIndexInOverlay,
            clipInOverlayDuringTransition = OverlayClip(clipShape),
        )
    }
}

/** 同一篇文章在列表与正文页之间的稳定标识；缺少标识时返回 null，不做共享过渡。 */
fun todayItemKey(item: TodayFeaturedItem): String? =
    item.rId.ifBlank { item.articleLink }.ifBlank { null }

fun todayPageKey(item: TodayFeaturedItem): String? =
    todayItemKey(item)?.let { "today-page-$it" }

/** 应用页 Hub 卡片到分类页的共享容器 key；从“查看更多”进入分类页时不使用该 key。 */
fun categoryHubKey(category: AppCategory): String = "category-hub-${category.name}"
