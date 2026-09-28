package com.anandgaur.mindmateassistant.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anandgaur.mindmateassistant.ui.theme.BrandGradient
import com.anandgaur.mindmateassistant.ui.theme.GlowIndigo
import com.anandgaur.mindmateassistant.ui.theme.GlowMagenta
import com.anandgaur.mindmateassistant.ui.theme.GlowViolet

/**
 * The signature ambient background: a soft vertical wash plus two coloured "glow" blobs that give
 * the app its premium, glowing indigo-violet look. Everything else is drawn on top.
 */
@Composable
fun MindMateBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        scheme.background,
                        scheme.surfaceVariant.copy(alpha = 0.35f),
                        scheme.background
                    )
                )
            )
    ) {
        // Top-right violet glow
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 120.dp, y = (-120).dp)
                .size(340.dp)
                .background(Brush.radialGradient(listOf(GlowViolet, Color.Transparent)), RoundedCornerShape(50))
        )
        // Bottom-left indigo glow
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-120).dp, y = 120.dp)
                .size(360.dp)
                .background(Brush.radialGradient(listOf(GlowIndigo, Color.Transparent)), RoundedCornerShape(50))
        )
        // Center-right magenta whisper
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 160.dp)
                .size(280.dp)
                .background(Brush.radialGradient(listOf(GlowMagenta, Color.Transparent)), RoundedCornerShape(50))
        )
        content()
    }
}

/**
 * A crisp, near-solid white card with a hairline border and a soft violet-tinted shadow — the
 * premium surface used across lists and panels. (Kept opaque so it never reads grey over the
 * lavender background.)
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = shape,
                spotColor = scheme.primary.copy(alpha = 0.55f),
                ambientColor = scheme.primary.copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(scheme.surface)
            .border(BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.6f)), shape)
    ) {
        content()
    }
}

/** A rounded-square badge filled with the brand gradient, holding a white icon. Used in headers. */
@Composable
fun GradientIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    iconSize: Dp = 24.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(10.dp, RoundedCornerShape(15.dp), spotColor = MaterialTheme.colorScheme.primary)
            .clip(RoundedCornerShape(15.dp))
            .background(BrandGradient),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(iconSize))
    }
}
