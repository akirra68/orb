# Arsitektur proyek Orb

Dokumen ini menjelaskan gambaran teknis aplikasi Orb, daftar teknologi yang dipakai, penyimpanan data, serta pengaturan yang perlu diperhatikan agar aplikasi berjalan lancar di Windows.

## 1. Apa itu Orb

Orb adalah aplikasi utilitas desktop untuk Windows berbentuk tombol bulat yang selalu melayang di atas jendela lain (always-on-top). Tujuannya memudahkan akses alat harian yang biasanya butuh kombinasi tombol keyboard panjang.

Dalam versi proyek UAS ini, Orb memiliki empat fitur utama:
- Floating Orb, Solid Pill Dock, Toast, dan Settings untuk kontrol utama (`Appearance`, `Storage`, `Utility`), tema Solid Light atau Dark, ukuran Orb, idle opacity, dan batas tiap fitur.
- Capture (Screenshot + Markup) untuk mengambil tangkapan layar mode `Fullscreen`, `Rectangle`, atau `Freeform`, memberi anotasi (`Brush`, `Highlight`, `Text`), menyimpan PNG, dan menyalin ke clipboard.
- Clipboard Manager dengan 5 tab (`Favorites`, `History`, `Emojis`, `Symbols`, `Kaomoji`), layout kronologis campuran (maks 3 tile non-teks + baris teks full-width), menu titik tiga, edit teks (`Edit Text`), dan Quick Preview.
- Dropper untuk menyimpan file sementara lewat tombol `Browse`/`Add` atau drag-and-drop ke grid tile kotak 3 kolom, dengan menu titik tiga (`Preview`, `Copy`, `Save`, `Remove`) dan modal `Quick Preview` bersama.

## 2. Alur arsitektur dan struktur layer

Orb memisahkan folder UI (`com.orb.ui.*`) sepenuhnya dari modul logika (`com.orb.features.*`) agar keempat anggota kelompok tidak saling menimpa file:

1. `Main` memuat pengaturan dari `SettingsService`, menerapkan tema lewat `ThemeManager`, mendaftarkan seluruh fitur ke `FeatureRegistry`, lalu membuka `OrbWindow`.
2. `OrbWindow` merender tombol radial mist yang morph menjadi Solid Pill Dock (`336 x 64`) berdasarkan daftar fitur aktif dari `FeatureRegistry` lewat interface `FeatureModule`.
3. Saat salah satu item dock diklik, `OrbWindow` memanggil `feature.createContentPanel()` dan menampilkannya di dalam `ModalWindow` solid (`r = 16`, header `40 px`).

Struktur layer kode:
- `com.orb.core.*`: kontrak (`FeatureModule`, `AbstractFeatureModule`, `Clearable`, `Persistable`), exception dasar, registry, settings (`AppSettings`, `SettingsService`), dan helper sistem.
- `com.orb.ui.*`: seluruh tampilan UI terpisah dalam `theme/`, `components/`, `shell/`, dan `panels/`. Event handler di layer UI dibuat tipis (aturan soal 3b) dan hanya memanggil method di `service`.
- `com.orb.features.*`: murni logika OOP per fitur (`model/`, `service/`, `exception/`, `*Feature.java`, `*TestRunner.java`) tanpa folder `ui/` di dalamnya.

## 3. Framework dan library eksternal

Seluruh dependency dikelola lewat `pom.xml` (Apache Maven):

| Komponen | Versi | Fungsi di proyek |
| :--- | :--- | :--- |
| Java (JDK) | 17 atau lebih baru | Bahasa pemrograman utama (`maven.compiler.release` diset ke 17 agar jalan di JDK 17 sampai 27) |
| Java Swing & AWT | Bawaan JDK | Framework antarmuka desktop (`JWindow`, `JDialog`, `JPanel`), `Robot` screenshot, clipboard sistem, dan drag-and-drop |
| Apache Maven | 3.8 atau lebih baru | Build tool, pengunduh library otomatis, dan runner via `exec-maven-plugin` |
| FlatLaf (`com.formdev:flatlaf`) | 3.5.4 | Tema antarmuka Swing modern (mode gelap `FlatDarkLaf` dan mode terang `FlatLightLaf`) |
| Gson (`com.google.code.gson:gson`) | 2.11.0 | Mengubah objek `AppSettings` menjadi file JSON dan membacanya kembali saat aplikasi dibuka |

Aplikasi ini sengaja memakai Swing daripada JavaFX agar tidak memunculkan masalah `JavaFX runtime components are missing` saat dijalankan di laptop anggota lain atau laptop dosen.

## 4. Database, service, dan tools eksternal

Orb dirancang agar ringan dan langsung jalan begitu di-clone:
- Tidak memakai database server (tanpa MySQL, PostgreSQL, atau SQLite).
- Tidak memakai backend server, API internet, atau kunci API pihak ketiga.
- Tidak butuh aplikasi eksternal tambahan di luar JDK dan Maven (tanpa FFmpeg, tanpa Python, tanpa library native tambahan).

Seluruh penyimpanan data memakai file lokal di folder pengguna Windows:
- Pengaturan aplikasi: `%USERPROFILE%\.orb\settings.json`
- File sementara Dropper: `%USERPROFILE%\.orb\dropper\`
- Folder default hasil screenshot: `%USERPROFILE%\Pictures\OrbScreenshots\`

## 5. Pengaturan dan cara kerja di Windows

### Prasyarat lingkungan Windows
Sebelum menjalankan proyek, pastikan dua perintah berikut berjalan di PowerShell atau Command Prompt:

```powershell
java -version
mvn -version
```

Jika salah satunya tidak dikenali, pastikan `JAVA_HOME` mengarah ke folder JDK 17+ dan folder `bin` milik JDK serta Maven sudah terdaftar di Environment Variables (`Path`) Windows.

### Integrasi fitur dengan sistem Windows
- Tombol melayang transparan: `OrbWindow` menggunakan `JWindow` dengan `setAlwaysOnTop(true)` dan latar transparan `new Color(0, 0, 0, 0)` agar bentuk bulat tampil rapi tanpa bingkai jendela Windows.
- Tangkapan layar: `CaptureMode` memanfaatkan `java.awt.Robot.createScreenCapture(...)`. Untuk pemilihan area, `ScreenSelectionOverlay` membuka dialog transparan setinggi layar penuh dengan tombol Escape untuk batal.
- Pantauan clipboard: `ClipboardWatcher` memakai `javax.swing.Timer` yang memeriksa `Toolkit.getDefaultToolkit().getSystemClipboard()` setiap 800 ms.
- Drag-and-drop dan buka file: `FileDropHelper` membungkus `java.awt.dnd.DropTarget` untuk menerima file yang ditarik dari File Explorer, dan `Desktop.getDesktop().open(...)` dipakai untuk membuka file dengan aplikasi bawaan Windows.

### Hal yang perlu diperhatikan di Windows
- Skala layar (DPI scaling): pada layar 125% atau 150%, ukuran koordinat `Robot` dan jendela Swing bisa sedikit bergeser pada sebagian konfigurasi monitor. Jika terjadi perbedaan posisi saat demo, jalankan dengan opsi `-Dsun.java2d.uiScale=1.0`.
- Jendela mode administrator: aplikasi Java biasa tidak dapat menimpa atau menerima klik di atas jendela Windows yang berjalan sebagai Administrator (seperti Task Manager mode admin). Untuk penggunaan harian dan demo UAS, cukup jalankan seperti biasa tanpa hak admin.
- Clipboard terkunci sementara: di Windows, aplikasi lain kadang mengunci clipboard selama beberapa milidetik saat proses copy berlangsung. `ClipboardWatcher` sudah mengabaikan kunci sementara ini, dan `ClipboardManager` membungkus kegagalan penulisan ulang menjadi `ClipboardAccessException`.

## 6. Perintah build dan jalan di Windows

Dari dalam folder `Orb`:

```powershell
# Kompilasi seluruh proyek
mvn compile

# Jalankan aplikasi utama
mvn exec:java

# Bersihkan hasil kompilasi lalu bangun ulang
mvn clean compile
```
