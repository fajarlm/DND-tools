package com.pocketdnd.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pocketdnd.R
import com.pocketdnd.data.MonitoringState
import com.pocketdnd.data.PocketState
import com.pocketdnd.ui.components.AutomationToggleCard
import com.pocketdnd.ui.components.SectionHeader
import com.pocketdnd.ui.components.StatusRow
import com.pocketdnd.ui.components.TelemetryCell
import com.pocketdnd.ui.theme.Ash
import com.pocketdnd.ui.theme.Chalk
import com.pocketdnd.ui.theme.Hairline
import com.pocketdnd.ui.theme.HairlineStrong
import com.pocketdnd.ui.theme.InstrumentType
import com.pocketdnd.ui.theme.Obsidian
import com.pocketdnd.ui.theme.Recessed
import com.pocketdnd.ui.theme.SignalAmber
import com.pocketdnd.ui.theme.SignalOrange
import com.pocketdnd.ui.theme.SignalSage
import com.pocketdnd.ui.theme.Stone
import java.util.Locale

@Composable
fun HomeScreen(
    monitoringState: MonitoringState,
    sensorTestValue: Float?,
    sensorTestNear: Boolean,
    isSensorTesting: Boolean,
    onToggleAutomation: (Boolean) -> Unit,
    onOpenDndSettings: () -> Unit,
    onStartSensorTest: () -> Unit,
    onStopSensorTest: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Recessed)
                        .border(width = 1.dp, color = Hairline, shape = RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_pocketdnd_mark),
                        contentDescription = "Logo PocketDND",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Text(
                        text = "PocketDND",
                        style = InstrumentType.Wordmark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "DND OTOMATIS · v1.1.2",
                        style = InstrumentType.MicroLabel
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Obsidian)
                    .border(
                        width = 1.dp,
                        color = Hairline,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onNavigateToSettings),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Pengaturan",
                    tint = Chalk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)

        // 01 / Main hardware power zone
        AutomationToggleCard(
            isEnabled = monitoringState.isAutomationEnabled,
            canEnable = monitoringState.isDndAccessGranted && monitoringState.isProximitySensorAvailable,
            onToggle = onToggleAutomation
        )

        // Permission notice (only visible when DND access is missing)
        AnimatedVisibility(
            visible = !monitoringState.isDndAccessGranted,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NoticeStrip(
                title = "AKSES DND DIPERLUKAN",
                body = "Berikan izin Do Not Disturb di pengaturan sistem agar otomasi dapat berjalan.",
                accentColor = SignalOrange,
                actionLabel = "BUKA PENGATURAN DND",
                onAction = onOpenDndSettings
            )
        }

        // Sensor unavailable notice
        AnimatedVisibility(
            visible = !monitoringState.isProximitySensorAvailable,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NoticeStrip(
                title = "SENSOR TIDAK TERSEDIA",
                body = "Perangkat ini tidak memiliki sensor proximity. Deteksi saku otomatis tidak dapat digunakan.",
                accentColor = SignalAmber
            )
        }

        // Live Telemetry 2-column split panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            TelemetryCell(
                label = "STATUS DND",
                value = if (monitoringState.isDndActive) "AKTIF" else "NONAKTIF",
                subtitle = if (monitoringState.isDndActive) "Mode Prioritas" else "Filter: Semua",
                indicatorColor = if (monitoringState.isDndActive) SignalOrange else Ash,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(Hairline)
            )

            val pocketLabel = when (monitoringState.pocketState) {
                PocketState.IDLE -> "SIAGA"
                PocketState.POSSIBLY_IN_POCKET -> "KONFIRMASI"
                PocketState.IN_POCKET -> "DI SAKU"
                PocketState.POSSIBLY_OUT_OF_POCKET -> "KELUAR…"
                PocketState.DEVICE_IN_USE -> "DIGUNAKAN"
            }
            val pocketSubtitle = when (monitoringState.pocketState) {
                PocketState.IDLE -> "Menunggu kondisi"
                PocketState.POSSIBLY_IN_POCKET -> "Sensor tertutup"
                PocketState.IN_POCKET -> "DND dipicu"
                PocketState.POSSIBLY_OUT_OF_POCKET -> "Membuka mode"
                PocketState.DEVICE_IN_USE -> "Layar aktif"
            }
            val pocketIndicator = when (monitoringState.pocketState) {
                PocketState.IDLE -> Ash
                PocketState.POSSIBLY_IN_POCKET -> SignalAmber
                PocketState.IN_POCKET -> SignalOrange
                PocketState.POSSIBLY_OUT_OF_POCKET -> SignalAmber
                PocketState.DEVICE_IN_USE -> SignalSage
            }

            TelemetryCell(
                label = "DETEKSI SAKU",
                value = pocketLabel,
                subtitle = pocketSubtitle,
                indicatorColor = pocketIndicator,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)

        // 02 / System & Sensor diagnostics table
        SectionHeader(title = "02 / SISTEM & SENSOR")

        StatusRow(
            label = "Akses DND",
            value = if (monitoringState.isDndAccessGranted) "Diberikan" else "Belum ada",
            statusColor = if (monitoringState.isDndAccessGranted) SignalSage else SignalOrange
        )
        StatusRow(
            label = "Sensor Proximity",
            value = if (monitoringState.isProximitySensorAvailable) "Tersedia" else "Tidak ada",
            statusColor = if (monitoringState.isProximitySensorAvailable) SignalSage else SignalOrange
        )
        StatusRow(
            label = "Status Layar",
            value = if (monitoringState.isScreenOn) "Menyala" else "Mati",
            statusColor = if (monitoringState.isScreenOn) Chalk else Ash
        )
        StatusRow(
            label = "Layanan Pemantauan",
            value = if (monitoringState.isServiceRunning) "Berjalan" else "Berhenti",
            statusColor = if (monitoringState.isServiceRunning) SignalSage else Ash
        )

        // 03 / Live Sensor Test instrument strip
        if (monitoringState.isProximitySensorAvailable) {
            SectionHeader(title = "03 / UJI SENSOR PROXIMITY")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                SensorInstrumentPanel(
                    maxRange = monitoringState.proximityMaxRange,
                    sensorValue = sensorTestValue,
                    isNear = sensorTestNear,
                    isTesting = isSensorTesting,
                    onToggleTest = {
                        if (isSensorTesting) onStopSensorTest() else onStartSensorTest()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun NoticeStrip(
    title: String,
    body: String,
    accentColor: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(Recessed)
        ) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 17.dp, vertical = 16.dp)
            ) {
                Text(
                    text = title,
                    style = InstrumentType.IndexLabel,
                    color = accentColor
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Stone
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor)
                            .clickable(onClick = onAction)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = actionLabel,
                            style = InstrumentType.ButtonLabel,
                            color = Obsidian
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = Hairline)
    }
}

@Composable
private fun SensorInstrumentPanel(
    maxRange: Float,
    sensorValue: Float?,
    isNear: Boolean,
    isTesting: Boolean,
    onToggleTest: () -> Unit
) {
    val safeMax = maxRange.takeIf { it > 0f } ?: 5f
    val readingText = when {
        !isTesting -> "--.- cm"
        sensorValue == null -> "…. cm"
        else -> String.format(Locale.US, "%.1f cm", sensorValue)
    }
    val statusText = when {
        !isTesting -> "SIAGA"
        sensorValue == null -> "MENUNGGU DATA"
        isNear -> "DEKAT · OBJEK"
        else -> "JAUH · TERBUKA"
    }
    val statusColor = when {
        !isTesting -> Ash
        sensorValue == null -> SignalAmber
        isNear -> SignalOrange
        else -> Chalk
    }

    val totalSegments = 10
    val filledSegments = when {
        !isTesting || sensorValue == null -> 0
        isNear -> 2
        else -> {
            val ratio = (sensorValue / safeMax).coerceIn(0f, 1f)
            (ratio * totalSegments).toInt().coerceIn(1, totalSegments)
        }
    }
    val activeSegmentColor = if (isNear) SignalOrange else Chalk

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Recessed)
            .border(width = 1.dp, color = Hairline, shape = RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        // Readout header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = readingText,
                style = InstrumentType.TelemetryLg,
                color = if (isTesting && sensorValue != null) Chalk else Stone
            )
            Text(
                text = String.format(Locale.US, "MAKS %.1f cm", safeMax),
                style = InstrumentType.MicroLabel,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 10-segment flat range meter bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(totalSegments) { index ->
                val isFilled = index < filledSegments
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            if (isFilled) activeSegmentColor
                            else if (isTesting) Hairline
                            else Color(0xFF1D1D1C)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Footer: status label + action button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(statusColor)
                )
                Text(
                    text = statusText,
                    style = InstrumentType.MicroLabel,
                    color = if (isTesting && sensorValue != null && isNear) SignalOrange else Stone
                )
            }

            Box(
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isTesting) Obsidian else Chalk)
                    .then(
                        if (isTesting) {
                            Modifier.border(
                                width = 1.dp,
                                color = HairlineStrong,
                                shape = RoundedCornerShape(6.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable(onClick = onToggleTest)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isTesting) "HENTIKAN" else "MULAI UJI",
                    style = InstrumentType.ButtonLabel,
                    color = if (isTesting) Chalk else Obsidian
                )
            }
        }
    }
}
