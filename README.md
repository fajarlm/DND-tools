# PocketDND — Automatic Do Not Disturb Controller

Aplikasi Android yang secara otomatis mengaktifkan dan menonaktifkan mode Do Not Disturb (DND) berdasarkan deteksi saku menggunakan sensor proximity dan status layar.

## Persyaratan

- **Android Studio**: Hedgehog (2023.1.1) atau yang lebih baru
- **JDK**: 17
- **Android SDK**: API 26 (Android 8.0) minimum, API 34 (Android 14) target
- **Perangkat fisik**: Diperlukan untuk pengujian — sensor proximity tidak tersedia di emulator

## Cara Build

1. Buka project di Android Studio
2. Tunggu Gradle sync selesai
3. Pilih perangkat target (perangkat fisik disarankan)
4. Klik **Run** atau tekan `Shift+F10`

Atau melalui terminal:

```bash
# Debug build
./gradlew assembleDebug

# APK tersedia di: app/build/outputs/apk/debug/app-debug.apk
```

## Instalasi

1. Transfer APK ke perangkat Android
2. Aktifkan "Install from unknown sources" jika diperlukan
3. Install APK
4. Buka aplikasi PocketDND

## Konfigurasi Izin

### 1. Akses Do Not Disturb (Wajib)

Aplikasi memerlukan akses khusus untuk mengubah mode DND:

1. Buka PocketDND
2. Tekan tombol **"Buka Pengaturan DND"** atau navigasi manual ke:
   - **Settings > Apps > Special app access > Do Not Disturb access**
3. Temukan **PocketDND** dan aktifkan toggle

### 2. Izin Notifikasi (Android 13+)

Diperlukan untuk menampilkan notifikasi status layanan pemantauan:
- Akan diminta secara otomatis saat pertama kali membuka aplikasi

### 3. Optimasi Baterai (Disarankan)

Untuk memastikan layanan pemantauan tidak dihentikan oleh sistem:

1. Buka **Settings > Battery > Battery Optimization**
2. Temukan **PocketDND**
3. Pilih **"Don't optimize"** atau **"Unrestricted"**

> **Catatan untuk perangkat tertentu:**
> - **Xiaomi/MIUI**: Settings > Apps > Manage Apps > PocketDND > Battery Saver > No restrictions
> - **Samsung**: Settings > Battery > Background usage limits > tambahkan PocketDND ke "Never sleeping apps"
> - **OPPO/ColorOS**: Settings > Battery > More battery settings > Optimize battery use > PocketDND > Don't optimize
> - **Vivo/Funtouch**: Settings > Battery > Background app management > PocketDND > Allow

## Cara Penggunaan

1. **Berikan akses DND** melalui pengaturan sistem
2. **Aktifkan otomatisasi** dengan toggle utama di halaman beranda
3. PocketDND akan mulai memantau kondisi perangkat:
   - Ketika HP dimasukkan ke saku (layar mati + sensor tertutup), DND akan aktif setelah durasi konfirmasi (default: 5 detik)
   - Ketika HP dikeluarkan (layar menyala + sensor terbuka), DND akan dinonaktifkan
4. **Uji sensor** untuk memastikan sensor proximity berfungsi dengan benar
5. Sesuaikan **durasi konfirmasi** di Pengaturan sesuai kebutuhan

### Pengaturan yang Tersedia

| Pengaturan | Deskripsi | Default |
|---|---|---|
| Otomatisasi DND | Aktifkan/nonaktifkan deteksi otomatis | Nonaktif |
| Durasi Konfirmasi | Durasi kondisi harus konsisten sebelum DND berubah | 5 detik |
| Wajibkan Layar Mati | Layar harus mati untuk menganggap HP di saku | Aktif |
| Notifikasi Layanan | Tampilkan notifikasi permanen saat pemantauan aktif | Aktif |

## Arsitektur

```
com.pocketdnd/
├── MainActivity.kt              # Entry point, Navigation Compose
├── PocketDndApplication.kt      # Application class, notification channel
├── data/
│   ├── Models.kt                # Data classes (PocketState, AppSettings, etc.)
│   └── SettingsRepository.kt    # DataStore Preferences persistence
├── sensor/
│   └── ProximitySensorManager.kt # Proximity sensor lifecycle management
├── dnd/
│   └── DndController.kt         # DND read/write with state tracking
├── detection/
│   └── PocketDetectionManager.kt # State machine for pocket detection
├── service/
│   └── PocketMonitoringService.kt # Foreground service with wake lock
├── receiver/
│   ├── ScreenStateReceiver.kt    # Screen on/off broadcast receiver
│   └── BootReceiver.kt          # Restart service after device boot
└── ui/
    ├── theme/                    # Material3 dark theme
    ├── components/               # Reusable Compose components
    ├── screens/                  # HomeScreen, SettingsScreen
    └── viewmodel/                # MainViewModel
```

### Alur Deteksi

```
IDLE / DEVICE_IN_USE
  ↓ (layar mati + proximity dekat)
POSSIBLY_IN_POCKET
  ↓ (kondisi konsisten selama N detik)
  ↓ (jika kondisi berubah → kembali ke IDLE)
IN_POCKET (DND diaktifkan)
  ↓ (layar menyala + proximity jauh)
POSSIBLY_OUT_OF_POCKET
  ↓ (kondisi konsisten selama 2 detik)
  ↓ (jika kondisi berubah → kembali ke IN_POCKET)
DEVICE_IN_USE (DND dinonaktifkan jika diaktifkan oleh app)
```

### Proteksi DND

- Status DND sebelum perubahan otomatis disimpan
- Hanya menonaktifkan DND jika aplikasi yang mengaktifkannya
- Perubahan DND manual oleh pengguna tidak ditimpa
- Ketika otomatisasi dinonaktifkan, DND dipulihkan jika masih dalam tanggung jawab aplikasi

## Keterbatasan

### Sensor Proximity
- Hanya mendeteksi dekat/jauh, bukan apakah HP benar-benar di saku
- Beberapa perangkat memiliki jangkauan sangat pendek (< 1cm)
- Penutup HP atau screen protector dapat mengganggu pembacaan
- Saat digunakan untuk panggilan telepon, sensor juga aktif

### Background Execution
- Android membatasi eksekusi background secara agresif
- Foreground service dengan wake lock digunakan untuk menjaga pemantauan
- Beberapa OEM (Xiaomi, OPPO, Vivo, Samsung, Huawei) menerapkan pembatasan tambahan yang dapat menghentikan layanan
- Setelah reboot, layanan akan otomatis dimulai ulang jika otomatisasi aktif

### DND Tracking
- Android tidak menyediakan API untuk mengetahui siapa yang terakhir mengubah DND
- Tracking dilakukan secara internal (best-effort)
- Jika aplikasi lain mengubah DND, PocketDND mungkin tidak mendeteksinya

### Wake Lock & Baterai
- Partial wake lock diperlukan agar sensor tetap memberikan callback saat layar mati
- Wake lock memiliki timeout 8 jam sebagai safety net
- Konsumsi baterai meningkat sedikit karena CPU tidak sepenuhnya tidur
- Sensor proximity sendiri menggunakan daya sangat rendah (IR-based)

## Pengujian

### Unit Test

```bash
./gradlew test
```

Test yang tersedia:
- `PocketDetectionManagerTest` — State machine transitions
- `DndTrackerTest` — DND state tracking logic
- `ModelsTest` — Data model defaults and copy semantics

### Pengujian Perangkat Fisik

1. **Install** aplikasi pada perangkat dengan sensor proximity
2. **Berikan akses DND**
3. **Aktifkan otomatisasi**
4. **Uji deteksi saku:**
   - Tutup sensor proximity (bagian atas HP) dengan tangan
   - Matikan layar
   - Tunggu durasi konfirmasi
   - Periksa apakah DND aktif
5. **Uji keluar dari saku:**
   - Nyalakan layar
   - Buka sensor proximity
   - Periksa apakah DND dinonaktifkan
6. **Uji proteksi DND manual:**
   - Saat otomatisasi aktif dan HP di saku, aktifkan DND manual
   - Keluarkan HP — DND seharusnya tetap aktif (perubahan manual tidak ditimpa)
7. **Uji tanpa sensor:**
   - Pada emulator (tanpa sensor proximity), periksa pesan peringatan

### Edge Cases untuk Diuji

- [ ] HP di meja dengan sensor tertutup buku (layar mati) — seharusnya terdeteksi
- [ ] HP telungkup di meja (layar mati, sensor menyentuh meja) — akan terdeteksi sebagai saku (keterbatasan)
- [ ] Panggilan telepon (sensor aktif, layar mati) — akan terdeteksi sebagai saku jika otomatisasi aktif
- [ ] Reboot perangkat dengan otomatisasi aktif — layanan harus restart
- [ ] Force stop aplikasi — layanan akan berhenti, perlu buka ulang aplikasi
- [ ] Cabut akses DND saat otomatisasi aktif — aplikasi tidak crash

## Teknologi

- **Kotlin** 1.9.22
- **Jetpack Compose** (BOM 2024.02.00)
- **Material3** untuk UI
- **DataStore Preferences** untuk penyimpanan pengaturan
- **Foreground Service** dengan `specialUse` type untuk pemantauan sensor
- **Navigation Compose** untuk navigasi antar halaman
- **Android Sensor API** untuk pembacaan proximity

## Lisensi

MIT License
