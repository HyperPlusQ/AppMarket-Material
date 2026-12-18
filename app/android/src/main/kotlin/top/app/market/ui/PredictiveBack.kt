package top.app.market.ui

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException

/**
 * 统一封装系统预测式返回事件，并把进度和滑动边缘交给调用方。
 * 只有 enabled 为 true 时才注册回调，根页面保持不拦截，让系统播放原生活动关闭动画。
 */
@Composable
fun MarketPredictiveBackHandler(
    enabled: Boolean,
    onProgress: (progress: Float, swipeEdge: Int) -> Unit,
    onBack: () -> Unit,
) {
    PredictiveBackHandler(enabled = enabled) { events ->
        try {
            events.collect { event -> onProgress(event.progress, event.swipeEdge) }
            onProgress(0f, BackEventCompat.EDGE_NONE)
            onBack()
        } catch (cancelled: CancellationException) {
            onProgress(0f, BackEventCompat.EDGE_NONE)
            throw cancelled
        }
    }
}

/**
 * 按系统返回进度缩小平移当前页面并显示圆角，模拟 Android 原生的预测式返回动画。
 * 调用方需要把上一个页面放在该层下面作为预览。
 */
@Composable
fun MarketPredictiveBackSurface(
    progress: Float,
    swipeEdge: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val radiusPx = with(density) { 24.dp.toPx() }
    val shadowPx = with(density) { 8.dp.toPx() }
    Box(
        modifier = modifier.graphicsLayer {
            val value = progress.coerceIn(0f, 1f)
            if (value <= 0f) {
                scaleX = 1f
                scaleY = 1f
                translationX = 0f
                shape = RectangleShape
                clip = false
                shadowElevation = 0f
            } else {
                val direction = if (swipeEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                scaleX = 1f - 0.10f * value
                scaleY = 1f - 0.10f * value
                translationX = direction * value * size.width * 0.12f
                shape = RoundedCornerShape(radiusPx * value)
                clip = true
                shadowElevation = shadowPx * value
            }
        }.background(MaterialTheme.colorScheme.background),
    ) {
        content()
    }
}
