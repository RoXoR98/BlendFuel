package com.blendfuel.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.blendfuel.app.ui.theme.BlendTheme
import com.blendfuel.app.ui.theme.Radii
import com.blendfuel.app.ui.theme.Spacing

/**
 * Liquid Glass container reserved strictly for the floating layer:
 * navigation bar, search, filter pills, bottom sheets, and floating controls.
 *
 * Uses translucent frosted fill, specular edge refraction highlight (1 dp),
 * concentric corner radii, and ZERO drop shadows.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Radii.sheet,
    content: @Composable BoxScope.() -> Unit
) {
    val c = BlendTheme.colors
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(c.glassFill)
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(c.glassEdgeTop, c.glassEdgeBottom)
                    )
                ),
                shape = shape
            ),
        content = content
    )
}

/**
 * Solid neutral card for content layer (zero drop shadow, clean 1 dp hairline border).
 */
@Composable
fun FlatCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = Radii.card,
    contentPadding: Dp = Spacing.s2,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = BlendTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = c.surfaceCard,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, c.border)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Solid primary CTA button. High-contrast accent background, white text (WCAG AA >= 4.5:1),
 * minimum 48 dp touch target, no shadows or decorative gradients.
 */
@Composable
fun PrimaryCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val c = BlendTheme.colors
    val t = BlendTheme.type
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(Radii.control),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = c.accent,
            contentColor = c.onAccent,
            disabledContainerColor = c.surfaceMuted,
            disabledContentColor = c.textSecondary
        ),
        contentPadding = PaddingValues(horizontal = Spacing.s3, vertical = Spacing.s1)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(Spacing.s1))
        }
        Text(text = text, style = t.headline)
    }
}

/**
 * Minimum 48 dp touch-target icon button inheriting text color.
 */
@Composable
fun TouchIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = BlendTheme.colors.textPrimary
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(Radii.pill))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
    }
}

/**
 * Hairline horizontal divider using semantic border token.
 */
@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BlendTheme.colors.border)
    )
}
