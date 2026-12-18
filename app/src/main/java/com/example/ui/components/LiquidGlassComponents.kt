package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BrassGold
import com.example.ui.theme.BrassGoldLight
import com.example.ui.theme.DamasceneEmerald
import com.example.ui.theme.JasmineMint
import com.example.ui.theme.NightEmerald
import com.example.ui.theme.NightGold
import com.example.ui.theme.PomegranateCrimson

@Composable
fun isDarkGlassTheme(): Boolean {
    return MaterialTheme.colorScheme.background.luminance() < 0.25f || isSystemInDarkTheme() && MaterialTheme.colorScheme.surface.luminance() < 0.25f
}

/**
 * Ambient Damascene atmospheric gradient & floating light orbs
 * providing depth behind translucent Liquid Glass surfaces with cached GPU brushes.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val bgTop = MaterialTheme.colorScheme.background
    val bgBottom = if (isDark) Color(0xFF0C1712) else Color(0xFFF0EDE2)

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val verticalBg = Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
                val emeraldOrbColor = if (isDark) NightEmerald.copy(alpha = 0.16f) else DamasceneEmerald.copy(alpha = 0.12f)
                val goldOrbColor = if (isDark) NightGold.copy(alpha = 0.13f) else BrassGold.copy(alpha = 0.14f)
                val mintOrbColor = if (isDark) NightEmerald.copy(alpha = 0.10f) else JasmineMint.copy(alpha = 0.35f)
                val crimsonOrbColor = if (isDark) PomegranateCrimson.copy(alpha = 0.10f) else BrassGoldLight.copy(alpha = 0.30f)

                val orb1Center = Offset(size.width * 0.22f, size.height * 0.16f)
                val orb1Radius = size.minDimension * 0.62f
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(emeraldOrbColor, Color.Transparent),
                    center = orb1Center,
                    radius = orb1Radius.coerceAtLeast(1f)
                )

                val orb2Center = Offset(size.width * 0.80f, size.height * 0.38f)
                val orb2Radius = size.minDimension * 0.56f
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(goldOrbColor, Color.Transparent),
                    center = orb2Center,
                    radius = orb2Radius.coerceAtLeast(1f)
                )

                val orb3Center = Offset(size.width * 0.32f, size.height * 0.78f)
                val orb3Radius = size.minDimension * 0.58f
                val orb3Brush = Brush.radialGradient(
                    colors = listOf(mintOrbColor, Color.Transparent),
                    center = orb3Center,
                    radius = orb3Radius.coerceAtLeast(1f)
                )

                val orb4Center = Offset(size.width * 0.76f, size.height * 0.85f)
                val orb4Radius = size.minDimension * 0.44f
                val orb4Brush = Brush.radialGradient(
                    colors = listOf(crimsonOrbColor, Color.Transparent),
                    center = orb4Center,
                    radius = orb4Radius.coerceAtLeast(1f)
                )

                onDrawBehind {
                    drawRect(brush = verticalBg)
                    drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
                    drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
                    drawCircle(brush = orb3Brush, radius = orb3Radius, center = orb3Center)
                    drawCircle(brush = orb4Brush, radius = orb4Radius, center = orb4Center)
                }
            }
    ) {
        content()
    }
}

/**
 * Translucent Liquid Glass card featuring frosted tint, diagonal specular rim,
 * and subtle top sheen highlighting.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    elevation: Dp = 8.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val baseFill = tintColor ?: if (isDark) {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.64f)
    } else {
        Color.White.copy(alpha = 0.70f)
    }

    val specularBorder = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                Color.White.copy(alpha = 0.26f),
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.24f),
                Color.White.copy(alpha = 0.07f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.92f),
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f),
                Color.White.copy(alpha = 0.45f)
            )
        }
    )

    val topSheen = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.09f), Color.Transparent)
        } else {
            listOf(Color.White.copy(alpha = 0.42f), Color.Transparent)
        }
    )

    val clickableModifier = if (onClick != null) {
        Modifier
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.35f else 0.14f),
                spotColor = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.30f else 0.16f)
            )
            .then(clickableModifier)
            .background(baseFill, shape)
            .background(topSheen, shape)
            .border(BorderStroke(1.2.dp, specularBorder), shape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

data class GlassNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

/**
 * Floating translucent Liquid Glass bottom navigation capsule.
 */
@Composable
fun LiquidGlassNavBar(
    tabs: List<GlassNavTab>,
    selectedRoute: String?,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.25f
    val glassBg = if (isDark) {
        Color(0xD919231E)
    } else {
        Color(0xE0FFFDF9)
    }
    val rimBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(Color.White.copy(alpha = 0.24f), NightGold.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f))
        } else {
            listOf(Color.White, BrassGold.copy(alpha = 0.35f), Color.White.copy(alpha = 0.7f))
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = glassBg,
            shadowElevation = 12.dp,
            border = BorderStroke(1.2.dp, rimBrush),
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = selectedRoute == tab.route
                    val pillColor = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.75f else 0.85f)
                    } else {
                        Color.Transparent
                    }
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(pillColor)
                            .testTag(tab.testTag)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectRoute(tab.route) }
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
