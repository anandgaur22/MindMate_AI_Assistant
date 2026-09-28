package com.anandgaur.mindmateassistant.presentation.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.anandgaur.mindmateassistant.domain.model.AssistantMode
import com.anandgaur.mindmateassistant.ui.theme.BrandGradient

/**
 * Always-visible pill telling the user which brain is answering. Online uses the brand gradient
 * with a gently pulsing dot; on-device and offline use tinted glass pills.
 */
@Composable
fun ModeIndicator(mode: AssistantMode, modifier: Modifier = Modifier) {
    when (mode) {
        AssistantMode.FULL_ONLINE -> GradientPill(
            icon = Icons.Filled.Cloud,
            label = "Full AI",
            modifier = modifier
        )
        AssistantMode.ON_DEVICE -> TintPill(
            icon = Icons.Filled.PhoneAndroid,
            label = "On-device",
            tint = Color(0xFFB26A00),
            container = Color(0xFFFFE7BD),
            modifier = modifier
        )
        AssistantMode.OFFLINE -> TintPill(
            icon = Icons.Filled.CloudOff,
            label = "Offline",
            tint = MaterialTheme.colorScheme.error,
            container = MaterialTheme.colorScheme.errorContainer,
            modifier = modifier
        )
    }
}

@Composable
private fun GradientPill(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot"
    )
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(BrandGradient)
            .padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(7.dp)
                .alpha(dotAlpha)
                .clip(RoundedCornerShape(50))
                .background(Color.White)
        )
        androidx.compose.foundation.layout.Spacer(Modifier.size(6.dp))
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
        Text("  $label", style = MaterialTheme.typography.labelMedium, color = Color.White)
    }
}

@Composable
private fun TintPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
        Text("  $label", style = MaterialTheme.typography.labelMedium, color = tint)
    }
}
