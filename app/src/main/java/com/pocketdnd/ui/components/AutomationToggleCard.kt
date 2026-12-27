package com.pocketdnd.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.pocketdnd.ui.theme.Ash
import com.pocketdnd.ui.theme.Chalk
import com.pocketdnd.ui.theme.Hairline
import com.pocketdnd.ui.theme.HairlineStrong
import com.pocketdnd.ui.theme.InstrumentType
import com.pocketdnd.ui.theme.Obsidian
import com.pocketdnd.ui.theme.Recessed
import com.pocketdnd.ui.theme.SignalOrange
import com.pocketdnd.ui.theme.Stone

/**
 * Primary hardware control zone placed flat on the obsidian canvas.
 * No gradients, no glow orbs, no pulsing scale — active state signals via
 * a crisp square indicator and high-contrast inverted control button.
 */
@Composable
fun AutomationToggleCard(
    isEnabled: Boolean,
    canEnable: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val indicatorColor by animateColorAsState(
        targetValue = when {
            isEnabled -> SignalOrange
            canEnable -> Ash
            else -> SignalOrange.copy(alpha = 0.65f)
        },
        animationSpec = tween(180),
        label = "powerIndicator"
    )

    val buttonContainer by animateColorAsState(
        targetValue = when {
            isEnabled -> Chalk
            canEnable -> SignalOrange
            else -> Recessed
        },
        animationSpec = tween(160),
        label = "buttonFill"
    )

    val buttonTextColor by animateColorAsState(
        targetValue = when {
            isEnabled || canEnable -> Obsidian
            else -> Ash
        },
        animationSpec = tween(160),
        label = "buttonInk"
    )

    val statusText = if (isEnabled) "AKTIF" else "NONAKTIF"
    val description = when {
        isEnabled -> "Memantau sensor proximity dan status layar."
        canEnable -> "Siap memantau. Aktifkan untuk deteksi saku otomatis."
        else -> "Selesaikan izin DND dan pastikan sensor tersedia."
    }
    val actionLabel = when {
        isEnabled -> "MATIKAN"
        canEnable -> "AKTIFKAN"
        else -> "IZIN DIPERLUKAN"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Obsidian)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                text = "01 / OTOMATISASI",
                style = InstrumentType.IndexLabel
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = statusText,
                    style = InstrumentType.HeroState,
                    color = if (isEnabled) Chalk else Stone
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(indicatorColor)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Stone
            )

            Spacer(modifier = Modifier.height(22.dp))

            val isInteractive = isEnabled || canEnable
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(buttonContainer)
                    .then(
                        if (!isInteractive) {
                            Modifier.border(
                                width = 1.dp,
                                color = HairlineStrong,
                                shape = RoundedCornerShape(6.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable(
                        enabled = isInteractive,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        onToggle(!isEnabled)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = InstrumentType.ButtonLabel,
                    color = buttonTextColor
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)
    }
}
