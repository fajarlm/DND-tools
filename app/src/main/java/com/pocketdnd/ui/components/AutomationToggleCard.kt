package com.pocketdnd.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pocketdnd.ui.theme.*

/**
 * Hero section with the main automation toggle.
 * Features a pulsing glow effect when automation is active.
 */
@Composable
fun AutomationToggleCard(
    isEnabled: Boolean,
    canEnable: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isEnabled) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = if (isEnabled) 0.5f else 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val gradientColors = if (isEnabled) {
        listOf(GradientSuccessStart.copy(alpha = 0.15f), GradientSuccessEnd.copy(alpha = 0.05f))
    } else {
        listOf(DarkCard.copy(alpha = 0.8f), DarkCardElevated.copy(alpha = 0.6f))
    }

    val borderColor = if (isEnabled) {
        StatusGreen.copy(alpha = glowAlpha)
    } else {
        DarkSurfaceVariant.copy(alpha = 0.5f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .scale(pulseScale)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(gradientColors))
            .border(
                width = 1.5.dp,
                color = borderColor,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Glowing status indicator
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        if (isEnabled) {
                            Brush.radialGradient(
                                colors = listOf(
                                    StatusGreen.copy(alpha = 0.8f),
                                    StatusGreen.copy(alpha = 0.2f),
                                    Color.Transparent
                                )
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(
                                    TextMuted.copy(alpha = 0.4f),
                                    TextMuted.copy(alpha = 0.1f),
                                    Color.Transparent
                                )
                            )
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (isEnabled) StatusGreen else TextMuted)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isEnabled) "Otomatisasi Aktif" else "Otomatisasi Nonaktif",
                style = MaterialTheme.typography.headlineMedium,
                color = if (isEnabled) StatusGreen else TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isEnabled) {
                    "PocketDND sedang memantau kondisi perangkat"
                } else {
                    "Aktifkan untuk memulai deteksi saku otomatis"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Switch(
                checked = isEnabled,
                onCheckedChange = { newValue ->
                    if (!newValue || canEnable) {
                        onToggle(newValue)
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = StatusGreen,
                    checkedTrackColor = StatusGreen.copy(alpha = 0.3f),
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = DarkSurfaceVariant,
                    uncheckedBorderColor = DarkSurfaceVariant
                )
            )
        }
    }
}
