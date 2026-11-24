package com.pocketdnd.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketdnd.data.AppSettings
import com.pocketdnd.ui.components.SectionHeader
import com.pocketdnd.ui.theme.*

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
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 48.dp, bottom = 24.dp)
    ) {
        // Header with back button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkCard)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Automation Settings
        SectionHeader(title = "OTOMATISASI")
        Spacer(modifier = Modifier.height(16.dp))

        SettingsSwitch(
            title = "Otomatisasi DND",
            description = "Aktifkan pemantauan otomatis untuk mengatur DND",
            checked = settings.isAutomationEnabled,
            onCheckedChange = onAutomationChanged,
            enabled = isDndAccessGranted
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirmation duration
        SettingsCard {
            Column {
                Text(
                    text = "Durasi Konfirmasi Deteksi",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Berapa lama kondisi saku harus konsisten sebelum DND diaktifkan",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            if (settings.confirmationDurationSeconds > 1) {
                                onConfirmationDurationChanged(settings.confirmationDurationSeconds - 1)
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Kurangi",
                            tint = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp))

                    Text(
                        text = "${settings.confirmationDurationSeconds}",
                        style = MaterialTheme.typography.displayMedium.copy(
                            brush = Brush.horizontalGradient(
                                colors = listOf(GradientStart, GradientEnd)
                            )
                        ),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "detik",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.width(24.dp))

                    IconButton(
                        onClick = {
                            if (settings.confirmationDurationSeconds < 30) {
                                onConfirmationDurationChanged(settings.confirmationDurationSeconds + 1)
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Tambah",
                            tint = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Detection Settings
        SectionHeader(title = "DETEKSI")
        Spacer(modifier = Modifier.height(16.dp))

        SettingsSwitch(
            title = "Wajibkan Layar Mati",
            description = "Layar harus mati sebagai syarat tambahan deteksi saku",
            checked = settings.requireScreenOff,
            onCheckedChange = onRequireScreenOffChanged
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Notification Settings
        SectionHeader(title = "NOTIFIKASI")
        Spacer(modifier = Modifier.height(16.dp))

        SettingsSwitch(
            title = "Tampilkan Notifikasi Layanan",
            description = "Notifikasi permanen saat layanan pemantauan aktif",
            checked = settings.showServiceNotification,
            onCheckedChange = onShowNotificationChanged
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Info section
        SectionHeader(title = "INFORMASI")
        Spacer(modifier = Modifier.height(16.dp))

        // Guide
        SettingsExpandable(
            title = "Petunjuk Penggunaan",
            icon = Icons.Default.HelpOutline,
            isExpanded = showGuide,
            onToggle = { showGuide = !showGuide }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GuideStep("1. Berikan akses Do Not Disturb melalui pengaturan.")
                GuideStep("2. Aktifkan otomatisasi dengan toggle utama.")
                GuideStep("3. PocketDND akan memantau sensor proximity dan status layar.")
                GuideStep("4. Ketika HP dimasukkan ke saku (layar mati + sensor tertutup), DND akan aktif setelah durasi konfirmasi.")
                GuideStep("5. Ketika HP dikeluarkan (layar menyala + sensor terbuka), DND akan dinonaktifkan jika diaktifkan oleh aplikasi.")
                GuideStep("6. Perubahan DND manual Anda tidak akan ditimpa oleh aplikasi.")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Limitations
        SettingsExpandable(
            title = "Keterbatasan Perangkat",
            icon = Icons.Default.Warning,
            isExpanded = showLimitations,
            onToggle = { showLimitations = !showLimitations }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LimitationItem("Sensor proximity hanya mendeteksi dekat/jauh, bukan apakah HP benar-benar di saku.")
                LimitationItem("Beberapa perangkat memiliki sensor proximity dengan jangkauan terbatas.")
                LimitationItem("Sistem operasi mungkin menghentikan layanan latar belakang pada perangkat tertentu.")
                LimitationItem("Saat CPU tertidur, callback sensor mungkin tertunda.")
                LimitationItem("Aplikasi tidak dapat membedakan secara sempurna antara perubahan DND oleh pengguna dan oleh sistem.")
                LimitationItem("Pada beberapa produsen (Xiaomi, OPPO, Vivo, Samsung), perlu menonaktifkan optimasi baterai untuk PocketDND agar layanan tetap berjalan.")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // App info
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "PocketDND v1.0.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Text(
                    text = "Kontrol DND Otomatis untuk Android",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkCard.copy(alpha = 0.8f),
                        DarkCardElevated.copy(alpha = 0.6f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = DarkSurfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(20.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true
) {
    SettingsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) TextPrimary else TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Switch(
                checked = checked,
                onCheckedChange = { if (enabled) onCheckedChange(it) },
                enabled = enabled,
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

@Composable
private fun SettingsExpandable(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    SettingsCard(
        modifier = Modifier.clickable { onToggle() }
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Purple40,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = DarkSurfaceVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))
                content()
            }
        }
    }
}

@Composable
private fun GuideStep(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
}

@Composable
private fun LimitationItem(text: String) {
    Row {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = StatusYellow
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}
