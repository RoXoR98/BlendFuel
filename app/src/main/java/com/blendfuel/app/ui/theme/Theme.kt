package com.blendfuel.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 8-point spacing tokens. Every margin, padding, and gap uses these values.
 */
object Spacing {
    val s1: Dp = 8.dp
    val s2: Dp = 16.dp   // Standard screen margin
    val s3: Dp = 24.dp
    val s4: Dp = 32.dp
    val s6: Dp = 48.dp   // Minimum touch target & large section gap
}

/**
 * Concentric corner radii (outer - padding = inner).
 */
object Radii {
    val sheet: Dp = 24.dp
    val card: Dp = 16.dp
    val control: Dp = 12.dp
    val pill: Dp = 999.dp
}

/**
 * Semantic color tokens following the 60-30-10 rule:
 * - 60% Neutral base surface
 * - 30% Elevated neutral cards & borders
 * - 10% Single brand accent (Electric Cobalt) reserved for primary CTA, active states & key data
 * No decorative gradients.
 */
@Immutable
data class SemanticColors(
    val surface: Color,
    val surfaceCard: Color,
    val surfaceMuted: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    // Liquid Glass floating layer tokens ONLY
    val glassFill: Color,
    val glassEdgeTop: Color,
    val glassEdgeBottom: Color,
    val isDark: Boolean
)

private val LightSemanticColors = SemanticColors(
    surface = Color(0xFFF6F7F9),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFECEEF2),
    textPrimary = Color(0xFF111318),      // >15:1 on surface
    textSecondary = Color(0xFF525866),    // 6.4:1 on surface (WCAG AA)
    border = Color(0xFFDDE1E8),
    accent = Color(0xFF1D4ED8),           // 6.7:1 with white text (WCAG AA+)
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFFE8EEFC),
    glassFill = Color(0xCCF8F9FB),
    glassEdgeTop = Color(0xFFFFFFFF),
    glassEdgeBottom = Color(0x66CBD2DC),
    isDark = false
)

private val DarkSemanticColors = SemanticColors(
    surface = Color(0xFF0E1014),
    surfaceCard = Color(0xFF161920),
    surfaceMuted = Color(0xFF1E222B),
    textPrimary = Color(0xFFF3F4F6),      // >15:1 on surface
    textSecondary = Color(0xFF9BA1AE),    // 7.1:1 on surface (WCAG AA+)
    border = Color(0xFF282D38),
    accent = Color(0xFF2563EB),           // 5.17:1 with white text (WCAG AA)
    onAccent = Color(0xFFFFFFFF),
    accentSoft = Color(0xFF172544),
    glassFill = Color(0xC2181B23),
    glassEdgeTop = Color(0x40FFFFFF),
    glassEdgeBottom = Color(0x14FFFFFF),
    isDark = true
)

/**
 * Strict 4-style Type Scale:
 * One typeface (SansSerif), two weights (Normal 400, SemiBold 600), line-height 1.2 - 1.5.
 */
@Immutable
data class TypeScale(
    val title: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp, // 1.21x
        letterSpacing = (-0.5).sp
    ),
    val headline: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp, // 1.33x
        letterSpacing = (-0.2).sp
    ),
    val body: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp, // 1.47x
        letterSpacing = 0.sp
    ),
    val caption: TextStyle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp, // 1.33x
        letterSpacing = 0.1.sp
    )
)

val LocalSemanticColors = staticCompositionLocalOf { DarkSemanticColors }
val LocalTypeScale = staticCompositionLocalOf { TypeScale() }

object BlendTheme {
    val colors: SemanticColors
        @Composable get() = LocalSemanticColors.current
    val type: TypeScale
        @Composable get() = LocalTypeScale.current
}

@Composable
fun BlendFuelTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val semantic = if (darkTheme) DarkSemanticColors else LightSemanticColors
    val scale = TypeScale()

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = semantic.accent,
            onPrimary = semantic.onAccent,
            background = semantic.surface,
            surface = semantic.surfaceCard,
            onBackground = semantic.textPrimary,
            onSurface = semantic.textPrimary,
            onSurfaceVariant = semantic.textSecondary,
            outline = semantic.border
        )
    } else {
        lightColorScheme(
            primary = semantic.accent,
            onPrimary = semantic.onAccent,
            background = semantic.surface,
            surface = semantic.surfaceCard,
            onBackground = semantic.textPrimary,
            onSurface = semantic.textPrimary,
            onSurfaceVariant = semantic.textSecondary,
            outline = semantic.border
        )
    }

    val materialType = Typography(
        headlineMedium = scale.title,
        titleMedium = scale.headline,
        bodyMedium = scale.body,
        bodySmall = scale.caption,
        labelMedium = scale.caption
    )

    CompositionLocalProvider(
        LocalSemanticColors provides semantic,
        LocalTypeScale provides scale
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = materialType,
            content = content
        )
    }
}
