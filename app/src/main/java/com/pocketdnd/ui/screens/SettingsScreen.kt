package com.pocketdnd.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketdnd.data.AppSettings
import com.pocketdnd.ui.components.HardwareToggle
import com.pocketdnd.ui.components.SectionHeader
import com.pocketdnd.ui.theme.Ash
import com.pocketdnd.ui.theme.Chalk
import com.pocketdnd.ui.theme.Hairline
import com.pocketdnd.ui.theme.HairlineStrong
import com.pocketdnd.ui.theme.InstrumentType
import com.pocketdnd.ui.theme.JetBrainsMono
import com.pocketdnd.ui.theme.Obsidian
import com.pocketdnd.ui.theme.Recessed
import com.pocketdnd.ui.theme.SignalOrange
import com.pocketdnd.ui.theme.Stone
import java.util.Locale

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onAutomationChanged: (Boolean) -> Unit,
    onConfirmationDurationChanged: (Int) -> Unit,
    onRequireScreenOffChanged: (Boolean) -> Unit,
    onShowNotificationChanged: (Boolean) -> Unit,
    isDndAccessGranted: Boolean,
    modifier: Modifier = Modifier
) {
    var showGuide by remember { mutableStateOf(false) }
    var showLimitations by remember { mutableStateOf(false) }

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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Chalk,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = "Pengaturan",
                        style = InstrumentType.Wordmark
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "KONFIGURASI",
                        style = InstrumentType.MicroLabel
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (settings.isAutomationEnabled) SignalOrange else Ash)
                )
                Text(
                    text = if (settings.isAutomationEnabled) "AKTIF" else "NONAKTIF",
                    style = InstrumentType.MicroLabel,
                    color = if (settings.isAutomationEnabled) Chalk else Ash
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)

        // 01 / Automation
        SectionHeader(title = "01 / OTOMATISASI")

        SettingsToggleRow(
            title = "Otomatisasi DND",
            description = "Aktifkan pemantauan otomatis sensor",
            checked = settings.isAutomationEnabled,
            onCheckedChange = onAutomationChanged,
            enabled = isDndAccessGranted
        )

        // Confirmation Duration stepper + accurate tick scale
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "Durasi Konfirmasi",
                style = MaterialTheme.typography.titleMedium,
                color = Chalk
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Jeda sebelum DND diaktifkan saat kondisi saku terpenuhi",
                style = MaterialTheme.typography.bodySmall,
                color = Stone
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Recessed stepper strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Recessed)
                    .border(width = 1.dp, color = Hairline, shape = RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StepperButton(
                    icon = Icons.Default.Remove,
                    contentDescription = "Kurangi durasi",
                    enabled = settings.confirmationDurationSeconds > 1,
                    onClick = {
                        onConfirmationDurationChanged(settings.confirmationDurationSeconds - 1)
                    }
                )

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.US, "%02d", settings.confirmationDurationSeconds),
                        style = InstrumentType.TelemetryLg.copy(
                            fontSize = 26.sp,
                            fontFamily = JetBrainsMono
                        ),
                        color = Chalk
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DETIK",
                        style = InstrumentType.MicroLabel,
                        color = Ash,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                StepperButton(
                    icon = Icons.Default.Add,
                    contentDescription = "Tambah durasi",
                    enabled = settings.confirmationDurationSeconds < 30,
                    onClick = {
                        onConfirmationDurationChanged(settings.confirmationDurationSeconds + 1)
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Accurate 1..30s tick-mark scale with live SignalOrange marker
            DurationTickScale(
                valueSeconds = settings.confirmationDurationSeconds,
                onSelect = onConfirmationDurationChanged
            )
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)

        // 02 / Detection & Notification
        SectionHeader(title = "02 / DETEKSI & NOTIFIKASI")

        SettingsToggleRow(
            title = "Wajibkan Layar Mati",
            description = "Layar harus mati sebagai syarat deteksi saku",
            checked = settings.requireScreenOff,
            onCheckedChange = onRequireScreenOffChanged
        )

        SettingsToggleRow(
            title = "Notifikasi Layanan",
            description = "Tampilkan notifikasi permanen saat pemantauan aktif",
            checked = settings.showServiceNotification,
            onCheckedChange = onShowNotificationChanged
        )

        // 03 / Reference accordions
        SectionHeader(title = "03 / REFERENSI")

        AccordionRow(
            title = "Petunjuk Penggunaan",
            isExpanded = showGuide,
            onToggle = { showGuide = !showGuide }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GuideItem("01", "Berikan akses Do Not Disturb melalui pengaturan sistem.")
                GuideItem("02", "Aktifkan otomatisasi dengan tombol utama di layar awal.")
                GuideItem("03", "PocketDND memantau sensor proximity dan status layar secara berkala.")
                GuideItem("04", "Saat HP di saku (layar mati + sensor dekat), DND aktif setelah jeda konfirmasi.")
                GuideItem("05", "Saat HP dikeluarkan (layar menyala + sensor jauh), DND dinonaktifkan kembali.")
                GuideItem("06", "Perubahan DND manual Anda tidak akan ditimpa oleh aplikasi.")
            }
        }

        AccordionRow(
            title = "Keterbatasan Perangkat",
            isExpanded = showLimitations,
            onToggle = { showLimitations = !showLimitations }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LimitationItem("Sensor proximity hanya mendeteksi dekat/jauh, bukan konteks saku secara mutlak.")
                LimitationItem("Beberapa perangkat memakai sensor virtual dengan jangkauan terbatas.")
                LimitationItem("Optimasi baterai agresif (Xiaomi, OPPO, Vivo, Samsung) dapat menghentikan layanan.")
                LimitationItem("Nonaktifkan pembatasan baterai untuk PocketDND jika layanan berhenti sendiri.")
                LimitationItem("Saat CPU masuk deep sleep, laporan sensor bisa tertunda beberapa detik.")
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Footer metadata
        Text(
            text = "POCKETDND · v1.0.1 · KONTROL DND OTOMATIS",
            style = InstrumentType.MicroLabel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            color = Ash
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) Chalk else Ash
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Stone
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            HardwareToggle(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        }
        HorizontalDivider(thickness = 1.dp, color = Hairline)
    }
}

@Composable
private fun StepperButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.35f)
            .size(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Obsidian)
            .border(width = 1.dp, color = HairlineStrong, shape = RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Chalk,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DurationTickScale(
    valueSeconds: Int,
    onSelect: (Int) -> Unit
) {
    val clamped = valueSeconds.coerceIn(1, 30)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            for (sec in 1..30) {
                val isSelected = sec == clamped
                val isMajor = sec == 1 || sec % 5 == 0
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(20.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(sec) },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 2.dp else 1.dp)
                            .height(
                                when {
                                    isSelected -> 16.dp
                                    isMajor -> 10.dp
                                    else -> 5.dp
                                }
                            )
                            .background(
                                when {
                                    isSelected -> SignalOrange
                                    isMajor -> Stone
                                    else -> HairlineStrong
                                }
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "01S", style = InstrumentType.MicroLabel)
            Text(
                text = String.format(Locale.US, "%02dS AKTIF", clamped),
                style = InstrumentType.MicroLabel,
                color = SignalOrange
            )
            Text(text = "30S", style = InstrumentType.MicroLabel)
        }
    }
}

@Composable
private fun AccordionRow(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Chalk
            )
            Icon(
                imageVector = if (isExpanded) Icons.Default.Remove else Icons.Default.Add,
                contentDescription = if (isExpanded) "Tutup" else "Buka",
                tint = if (isExpanded) SignalOrange else Stone,
                modifier = Modifier.size(18.dp)
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Recessed)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                content()
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Hairline)
    }
}

@Composable
private fun GuideItem(index: String, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = index,
            style = InstrumentType.MicroLabel,
            color = Ash,
            modifier = Modifier
                .width(28.dp)
                .padding(top = 3.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Stone,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LimitationItem(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 7.dp)
                .size(4.dp)
                .background(SignalOrange)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Stone,
            modifier = Modifier.weight(1f)
        )
    }
}
