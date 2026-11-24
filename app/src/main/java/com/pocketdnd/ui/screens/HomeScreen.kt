package com.pocketdnd.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdnd.data.MonitoringState
import com.pocketdnd.data.PocketState
import com.pocketdnd.ui.components.AutomationToggleCard
import com.pocketdnd.ui.components.SectionHeader
import com.pocketdnd.ui.components.StatusCard
import com.pocketdnd.ui.components.StatusRow
import com.pocketdnd.ui.theme.*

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
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 48.dp, bottom = 24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "PocketDND",
                    style = MaterialTheme.typography.displayMedium.copy(
                        brush = Brush.horizontalGradient(
                            colors = listOf(GradientStart, GradientEnd)
                        )
                    ),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Kontrol DND Otomatis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            }

            IconButton(
                onClick = onNavigateToSettings,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Pengaturan",
                    tint = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Main toggle
        AutomationToggleCard(
            isEnabled = monitoringState.isAutomationEnabled,
            canEnable = monitoringState.isDndAccessGranted && monitoringState.isProximitySensorAvailable,
            onToggle = onToggleAutomation
        )

        Spacer(modifier = Modifier.height(24.dp))

        // DND Access Warning
        AnimatedVisibility(
            visible = !monitoringState.isDndAccessGranted,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                GradientDangerStart.copy(alpha = 0.15f),
                                GradientDangerEnd.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = StatusRed.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = StatusRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Akses DND Diperlukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusRed
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aplikasi memerlukan akses Do Not Disturb untuk mengubah mode DND secara otomatis. Silakan berikan akses melalui pengaturan sistem.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onOpenDndSettings,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusRed.copy(alpha = 0.2f),
                            contentColor = StatusRed
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Buka Pengaturan DND")
                    }
                }
            }
        }

        // No sensor warning
        AnimatedVisibility(
            visible = !monitoringState.isProximitySensorAvailable,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (!monitoringState.isDndAccessGranted) 12.dp else 0.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                StatusYellow.copy(alpha = 0.1f),
                                StatusOrange.copy(alpha = 0.05f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = StatusYellow.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = StatusYellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sensor Tidak Tersedia",
                            style = MaterialTheme.typography.titleMedium,
                            color = StatusYellow
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Perangkat ini tidak memiliki sensor proximity. Deteksi saku otomatis tidak dapat berfungsi tanpa sensor ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Status section
        SectionHeader(title = "STATUS PERANGKAT")
        Spacer(modifier = Modifier.height(12.dp))

        StatusCard(
            label = "Status DND",
            value = if (monitoringState.isDndActive) "DND Aktif" else "DND Nonaktif",
            statusColor = if (monitoringState.isDndActive) StatusBlue else TextMuted
        )

        Spacer(modifier = Modifier.height(8.dp))

        StatusCard(
            label = "Deteksi Saku",
            value = when (monitoringState.pocketState) {
                PocketState.IDLE -> "Tidak Terdeteksi"
                PocketState.POSSIBLY_IN_POCKET -> "Kemungkinan di Saku"
                PocketState.IN_POCKET -> "Di Saku"
                PocketState.POSSIBLY_OUT_OF_POCKET -> "Keluar dari Saku…"
                PocketState.DEVICE_IN_USE -> "HP Digunakan"
            },
            statusColor = when (monitoringState.pocketState) {
                PocketState.IDLE -> TextMuted
                PocketState.POSSIBLY_IN_POCKET -> StatusYellow
                PocketState.IN_POCKET -> StatusBlue
                PocketState.POSSIBLY_OUT_OF_POCKET -> StatusOrange
                PocketState.DEVICE_IN_USE -> StatusGreen
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionHeader(title = "INFORMASI SENSOR & IZIN")
        Spacer(modifier = Modifier.height(12.dp))

        // Detailed statuses
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DarkCard.copy(alpha = 0.6f))
                .border(
                    width = 1.dp,
                    color = DarkSurfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column {
                StatusRow(
                    label = "Akses DND",
                    value = if (monitoringState.isDndAccessGranted) "Diberikan" else "Belum Diberikan",
                    statusColor = if (monitoringState.isDndAccessGranted) StatusGreen else StatusRed
                )
                StatusRow(
                    label = "Sensor Proximity",
                    value = if (monitoringState.isProximitySensorAvailable) "Tersedia" else "Tidak Tersedia",
                    statusColor = if (monitoringState.isProximitySensorAvailable) StatusGreen else StatusRed
                )
                StatusRow(
                    label = "Status Layar",
                    value = if (monitoringState.isScreenOn) "Menyala" else "Mati",
                    statusColor = if (monitoringState.isScreenOn) StatusGreen else TextMuted
                )
                StatusRow(
                    label = "Layanan Pemantauan",
                    value = if (monitoringState.isServiceRunning) "Berjalan" else "Berhenti",
                    statusColor = if (monitoringState.isServiceRunning) StatusGreen else TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action buttons
        SectionHeader(title = "AKSI")
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sensor Test button
            if (monitoringState.isProximitySensorAvailable) {
                FilledTonalButton(
                    onClick = {
                        if (isSensorTesting) onStopSensorTest() else onStartSensorTest()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Purple40.copy(alpha = 0.2f),
                        contentColor = Purple40
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Sensors,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isSensorTesting) "Hentikan Uji" else "Uji Sensor")
                }
            }

            // DND Settings button
            if (!monitoringState.isDndAccessGranted) {
                OutlinedButton(
                    onClick = onOpenDndSettings,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Teal40
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Akses DND")
                }
            }
        }

        // Sensor test results
        AnimatedVisibility(
            visible = isSensorTesting,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Purple40.copy(alpha = 0.1f),
                                DarkCard.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = Purple40.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "Uji Sensor Proximity",
                        style = MaterialTheme.typography.titleMedium,
                        color = Purple40
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tutup bagian atas HP untuk menguji sensor.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (sensorTestValue != null) {
                        StatusRow(
                            label = "Nilai Sensor",
                            value = String.format("%.1f cm", sensorTestValue),
                            statusColor = if (sensorTestNear) StatusRed else StatusGreen
                        )
                        StatusRow(
                            label = "Jangkauan Maks",
                            value = String.format("%.1f cm", monitoringState.proximityMaxRange),
                            statusColor = StatusBlue
                        )
                        StatusRow(
                            label = "Status",
                            value = if (sensorTestNear) "Dekat (objek terdeteksi)" else "Jauh (tidak ada objek)",
                            statusColor = if (sensorTestNear) StatusOrange else StatusGreen
                        )
                    } else {
                        Text(
                            text = "Menunggu data sensor…",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
