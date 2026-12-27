package com.pocketdnd.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pocketdnd.ui.theme.Ash
import com.pocketdnd.ui.theme.Chalk
import com.pocketdnd.ui.theme.Hairline
import com.pocketdnd.ui.theme.HairlineStrong
import com.pocketdnd.ui.theme.InstrumentType
import com.pocketdnd.ui.theme.Obsidian
import com.pocketdnd.ui.theme.Recessed
import com.pocketdnd.ui.theme.Stone

/**
 * Flat structural section band matching a silk-screened hardware faceplate legend.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = InstrumentType.IndexLabel
            )
        }
        HorizontalDivider(thickness = 1.dp, color = Hairline)
    }
}

/**
 * Flat cell for the split telemetry panel (no outer card border or shadow).
 */
@Composable
fun TelemetryCell(
    label: String,
    value: String,
    subtitle: String,
    indicatorColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(
        targetValue = indicatorColor,
        animationSpec = tween(220),
        label = "telemetryIndicator"
    )

    Column(
        modifier = modifier
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label.uppercase(),
                style = InstrumentType.MicroLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(animatedColor)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = value.uppercase(),
            style = InstrumentType.TelemetryMd,
            color = Chalk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Stone,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Flat diagnostic row separated by a crisp 1dp bottom hairline divider.
 */
@Composable
fun StatusRow(
    label: String,
    value: String,
    statusColor: Color,
    modifier: Modifier = Modifier,
    showBottomDivider: Boolean = true
) {
    val animatedColor by animateColorAsState(
        targetValue = statusColor,
        animationSpec = tween(220),
        label = "rowStatusColor"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = Chalk,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(animatedColor)
                )
                Text(
                    text = value.uppercase(),
                    style = InstrumentType.DataValue,
                    color = Chalk
                )
            }
        }

        if (showBottomDivider) {
            HorizontalDivider(thickness = 1.dp, color = Hairline)
        }
    }
}

/**
 * Minimalist rectangular hardware-style toggle switch inspired by Braun / Nothing OS.
 * Active state inverts to solid warm Chalk with an Obsidian square thumb.
 */
@Composable
fun HardwareToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) Chalk else Recessed,
        animationSpec = tween(150),
        label = "toggleTrack"
    )
    val thumbColor by animateColorAsState(
        targetValue = if (checked) Obsidian else Ash,
        animationSpec = tween(150),
        label = "toggleThumb"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 4.dp,
        animationSpec = tween(150),
        label = "toggleThumbOffset"
    )

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.4f)
            .size(width = 50.dp, height = 28.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(trackColor)
            .border(
                width = 1.dp,
                color = if (checked) Chalk else HairlineStrong,
                shape = RoundedCornerShape(5.dp)
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(width = 20.dp, height = 20.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(thumbColor)
        )
    }
}
