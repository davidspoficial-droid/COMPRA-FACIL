package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

/**
 * Custom Modifier that draws a real glowing shadow behind a component.
 * Combines native layer drawing with custom colored ambient shadows.
 */
fun Modifier.glowShadow(
    color: Color = NeonCyan.copy(alpha = 0.25f),
    borderRadius: Dp = 16.dp,
    blurRadius: Dp = 12.dp,
    offsetY: Dp = 6.dp,
    offsetX: Dp = 0.dp
) = this.drawBehind {
    val paint = Paint().asFrameworkPaint().apply {
        this.color = Color.Transparent.toArgb()
        // Use setShadowLayer on Android native Paint
        setShadowLayer(
            blurRadius.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            color.toArgb()
        )
    }
    drawContext.canvas.nativeCanvas.drawRoundRect(
        0f,
        0f,
        size.width,
        size.height,
        borderRadius.toPx(),
        borderRadius.toPx(),
        paint
    )
}

/**
 * A Premium glass-card with:
 * - Ambient backdrop radial glow.
 * - Deep shadow (via offset and colored glowShadow).
 * - Multi-layered gradient border for high-end depth.
 * - Glossy gradient background.
 */
@Composable
fun PremiumGlowCard(
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    borderColor: Color = HighlightBorder,
    cornerRadius: Dp = 20.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .padding(vertical = 8.dp)
            // 3D Shadow layer
            .glowShadow(
                color = glowColor.copy(alpha = 0.18f),
                borderRadius = cornerRadius,
                blurRadius = 14.dp,
                offsetY = 8.dp
            )
            // Gradient outline border for depth
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.6f),
                        borderColor.copy(alpha = 0.2f),
                        glowColor.copy(alpha = 0.1f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
            // Glossy/glassy interior background
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepSpaceCard,
                        ObsidianBackground
                    )
                )
            )
            .padding(16.dp)
    ) {
        // Decorative internal top-left glow spot
        Box(
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.TopStart)
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor.copy(alpha = 0.12f), Color.Transparent),
                            radius = size.width
                        ),
                        radius = size.width
                    )
                }
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * Premium Clickable List Item Container with light ripples and custom glow effects.
 */
@Composable
fun PremiumInteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonPurple,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .glowShadow(
                color = glowColor.copy(alpha = 0.12f),
                borderRadius = cornerRadius,
                blurRadius = 10.dp,
                offsetY = 5.dp
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.4f),
                        MetallicBorder.copy(alpha = 0.5f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(DeepSpaceCard)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = glowColor),
                onClick = onClick
            )
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

/**
 * Premium Glowing Gradient Button.
 */
@Composable
fun GlowingButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan,
    colors: List<Color> = listOf(NeonBlue, NeonPurple)
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .glowShadow(
                color = glowColor.copy(alpha = 0.35f),
                borderRadius = 26.dp,
                blurRadius = 12.dp,
                offsetY = 4.dp
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = colors,
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            style = Typography.titleMedium,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

/**
 * Category styling map helper
 */
data class CategoryStyle(
    val name: String,
    val glowColor: Color,
    val iconName: String,
    val gradientColors: List<Color>
)

object CategoryRegistry {
    val categories = listOf(
        CategoryStyle("Alimentos", NeonGreen, "shopping_basket", listOf(Color(0xFF00FF87), Color(0xFF60EFFF))),
        CategoryStyle("Higiene", NeonCyan, "soap", listOf(Color(0xFF00F2FE), Color(0xFF4FACFE))),
        CategoryStyle("Limpeza", NeonBlue, "clean_hands", listOf(Color(0xFF2575FC), Color(0xFF6A11CB))),
        CategoryStyle("Bebidas", NeonPink, "local_bar", listOf(Color(0xFFF857A6), Color(0xFFFF5858))),
        CategoryStyle("Outros", NeonGold, "redeem", listOf(Color(0xFFFF9900), Color(0xFFFF5E62)))
    )

    fun getStyle(name: String): CategoryStyle {
        return categories.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: categories.last()
    }
}
