package top.app.market.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.android.material.color.utilities.DynamicScheme
import com.google.android.material.color.utilities.Hct
import com.google.android.material.color.utilities.SchemeContent
import com.google.android.material.color.utilities.SchemeExpressive
import com.google.android.material.color.utilities.SchemeFidelity
import com.google.android.material.color.utilities.SchemeFruitSalad
import com.google.android.material.color.utilities.SchemeMonochrome
import com.google.android.material.color.utilities.SchemeNeutral
import com.google.android.material.color.utilities.SchemeRainbow
import com.google.android.material.color.utilities.SchemeTonalSpot
import com.google.android.material.color.utilities.SchemeVibrant
import top.app.market.domain.model.theme.ThemeColorMode
import top.app.market.domain.model.theme.ThemeColorSource
import top.app.market.domain.model.theme.ThemePaletteStyle
import top.app.market.viewmodel.ThemeSettingsUiState

/** Brand seed used when the user has not picked a custom accent. */
val DefaultSeedColor: Long = 0xFF5B7CFFL

private val MarketShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

private val MarketTypography: Typography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontWeight = FontWeight.ExtraBold),
        displayMedium = base.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MarketTheme(
    state: ThemeSettingsUiState,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (state.colorMode) {
        ThemeColorMode.LIGHT -> false
        ThemeColorMode.DARK -> true
        ThemeColorMode.SYSTEM -> systemDark
    }
    val context = LocalContext.current
    val scheme = remember(
        dark,
        state.colorSource,
        state.seedColor,
        state.paletteStyle,
        state.colorSpec,
        state.amoledDark,
    ) {
        buildColorScheme(context, state, dark)
    }
    MaterialExpressiveTheme(
        colorScheme = scheme,
        motionScheme = MotionScheme.expressive(),
        shapes = MarketShapes,
        typography = MarketTypography,
        content = content,
    )
}

private fun buildColorScheme(
    context: android.content.Context,
    state: ThemeSettingsUiState,
    dark: Boolean,
): ColorScheme {
    val base = when {
        state.colorSource == ThemeColorSource.MONET && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val seed = if (state.colorSource == ThemeColorSource.CUSTOM) {
                state.seedColor ?: DefaultSeedColor
            } else {
                DefaultSeedColor
            }
            val dynamic = createDynamicScheme(
                seed = seed.toInt(),
                dark = dark,
                style = state.paletteStyle,
                contrast = if (state.colorSpec.key == "spec_2025") 0.0 else 0.0,
            )
            dynamic.toColorScheme(dark)
        }
    }
    if (!state.amoledDark || !dark) return base
    // AMOLED: keep the Material tonal foreground hierarchy while deepening the canvas.
    return base.copy(
        background = Color.Black,
        surface = Color.Black,
        surfaceContainerLowest = Color.Black,
        surfaceContainerLow = Color(0xFF0A0A0A),
        surfaceDim = Color.Black,
    )
}

private fun createDynamicScheme(
    seed: Int,
    dark: Boolean,
    style: ThemePaletteStyle,
    contrast: Double,
): DynamicScheme {
    val hct = Hct.fromInt(seed)
    return when (style) {
        ThemePaletteStyle.TONAL_SPOT -> SchemeTonalSpot(hct, dark, contrast)
        ThemePaletteStyle.NEUTRAL -> SchemeNeutral(hct, dark, contrast)
        ThemePaletteStyle.VIBRANT -> SchemeVibrant(hct, dark, contrast)
        ThemePaletteStyle.EXPRESSIVE -> SchemeExpressive(hct, dark, contrast)
        ThemePaletteStyle.RAINBOW -> SchemeRainbow(hct, dark, contrast)
        ThemePaletteStyle.FRUIT_SALAD -> SchemeFruitSalad(hct, dark, contrast)
        ThemePaletteStyle.MONOCHROME -> SchemeMonochrome(hct, dark, contrast)
        ThemePaletteStyle.FIDELITY -> SchemeFidelity(hct, dark, contrast)
        ThemePaletteStyle.CONTENT -> SchemeContent(hct, dark, contrast)
    }
}

private fun DynamicScheme.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = Color(primary),
        onPrimary = Color(onPrimary),
        primaryContainer = Color(primaryContainer),
        onPrimaryContainer = Color(onPrimaryContainer),
        inversePrimary = Color(inversePrimary),
        secondary = Color(secondary),
        onSecondary = Color(onSecondary),
        secondaryContainer = Color(secondaryContainer),
        onSecondaryContainer = Color(onSecondaryContainer),
        tertiary = Color(tertiary),
        onTertiary = Color(onTertiary),
        tertiaryContainer = Color(tertiaryContainer),
        onTertiaryContainer = Color(onTertiaryContainer),
        background = Color(background),
        onBackground = Color(onBackground),
        surface = Color(surface),
        onSurface = Color(onSurface),
        surfaceVariant = Color(surfaceVariant),
        onSurfaceVariant = Color(onSurfaceVariant),
        surfaceTint = Color(surfaceTint),
        inverseSurface = Color(inverseSurface),
        inverseOnSurface = Color(inverseOnSurface),
        error = Color(error),
        onError = Color(onError),
        errorContainer = Color(errorContainer),
        onErrorContainer = Color(onErrorContainer),
        outline = Color(outline),
        outlineVariant = Color(outlineVariant),
        scrim = Color(scrim),
        surfaceBright = Color(surfaceBright),
        surfaceContainer = Color(surfaceContainer),
        surfaceContainerHigh = Color(surfaceContainerHigh),
        surfaceContainerHighest = Color(surfaceContainerHighest),
        surfaceContainerLow = Color(surfaceContainerLow),
        surfaceContainerLowest = Color(surfaceContainerLowest),
        surfaceDim = Color(surfaceDim),
    )
}
