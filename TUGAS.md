# Pembagian tugas proyek UAS OOP: Orb

Dokumen ini menjadi panduan kerja untuk keempat anggota kelompok dalam membangun aplikasi **Orb**. Struktur folder UI (`com.orb.ui.*`) dipisah total dari modul logika (`com.orb.features.*`) supaya tidak ada file yang tercampur dan bebas konflik Git.

Batas akhir pengumpulan UAS: **Jumat, 18 Desember 2026 pukul 23.59 WIB**.

## 1. Aturan coding dari lembar soal UAS

Seluruh anggota wajib memastikan kode di modulnya memenuhi syarat berikut:
- **Enkapsulasi**: seluruh atribut di class model dan service bersifat `private`, diberi validasi pada constructor atau setter, dan getter list memakai `Collections.unmodifiableList(...)`.
- **Inheritance dan polymorphism**: gunakan abstract class dan `@Override` yang benar-benar dipanggil saat aplikasi berjalan, bukan tumpukan `instanceof`.
- **Interface dan collection framework**: gunakan interface (`FeatureModule`, `Clearable`, `Persistable`) dan struktur data yang tepat (`LinkedHashMap`, `ArrayDeque`, `ArrayList`, `HashSet`).
- **Validasi input dan exception handling**: tangani kesalahan input maupun proses utama dengan custom exception turunan `OrbException`. Jangan biarkan blok `catch` kosong.
- **Pemisahan UI dan logika bisnis (aturan soal 3b)**: seluruh tampilan UI berada di package `com.orb.ui.*` dengan event handler tipis yang hanya memanggil method pada `service`, menangkap exception untuk ditampilkan lewat `NotificationHelper` (Toast), lalu memperbarui layar.
- **Pemahaman menyeluruh**: setiap anggota wajib memahami alur keseluruhan proyek saat presentasi (sesi bedah kode bersama pada 13 sampai 15 Desember 2026).

## 2. Pembagian folder dan branch Git

| Anggota | Fokus | Branch Git | Folder kerja |
| :--- | :--- | :--- | :--- |
| Anggota 1 | Core framework, Settings, seluruh UI (`theme`, `components`, `shell`, `panels`), integrasi | `main` | `Main.java`, `core/`, `ui/`, `resources/icons/` |
| Anggota 2 | Logika OOP modul Capture (Screenshot) | `feature/screenshot` | `src/main/java/com/orb/features/screenshot/` |
| Anggota 3 | Logika OOP modul Clipboard Manager | `feature/clipboard` | `src/main/java/com/orb/features/clipboard/` |
| Anggota 4 | Logika OOP modul Dropper | `feature/dropper` | `src/main/java/com/orb/features/dropper/` |

Aturan kerja Git:
1. Kerjakan file hanya di folder kerja milikmu sendiri.
2. Sebelum mulai ngoding setiap hari, jalankan `git pull origin main`.
3. Pastikan `TestRunner` modulmu lulus, lalu buka Pull Request ke `main`.

---

## 3. Tugas Anggota 1: Core framework, Settings, dan seluruh UI

- Branch: `main`
- Folder kerja: `Main.java`, `src/main/java/com/orb/core/`, `src/main/java/com/orb/ui/`

### Struktur package UI (terpisah total dari `features/`)
- `com.orb.ui.theme`: `OrbTheme` (token Solid Monochrome Light/Dark + grid 4px), `ThemeManager` (FlatLaf).
- `com.orb.ui.components`: `UIKit`, `ModalHeader`, `CustomScrollPane`, `ToggleSwitch`, `SegmentedControl`, `OrbSlider`, `SelectButton`, `TileCard`, `ItemActionMenu`.
- `com.orb.ui.shell`: `OrbWindow` (radial mist Orb + Solid Pill Dock), `ModalWindow`, `ToastManager`, `QuickPreviewDialog`.
- `com.orb.ui.panels`: `SettingsPanel`, `CapturePanel` (Ready + Markup), `ClipboardPanel` (5 tab + mixed layout), `EditTextDialog`, `DropperPanel` (Empty + 3-col tile grid).

### Checklist Anggota 1
- [x] Bangun core contracts, exception, registry, `AppSettings`, `SettingsService` (Gson JSON), dan utility helper.
- [x] Bangun seluruh UI Solid Monochrome + radial mist Orb sesuai `DESIGN.md` & Figma.
- [ ] Push starter proyek `Orb` ke GitHub dan bantu Anggota 2, 3, 4 menjalankan `mvn exec:java`.
- [ ] Review & merge Pull Request logika OOP (`model`, `service`, `exception`, `TestRunner`) dari Anggota 2, 3, dan 4.
- [ ] Uji menyeluruh semua fitur pada mode Light & Dark, hapus `ExampleFeature`, lalu finalisasi Class Diagram UML & laporan.

---

## 4. Tugas Anggota 2: Modul Capture (Logika OOP)

- Branch: `feature/screenshot`
- Folder kerja: `src/main/java/com/orb/features/screenshot/` (UI `CapturePanel` sudah disediakan di `com.orb.ui.panels`)

| Urutan | File | Yang perlu dikerjakan |
| :--- | :--- | :--- |
| 1 | `exception/CaptureFailedException.java` | Sudah siap, pelajari constructor exception |
| 2 | `model/ScreenshotRecord.java` | Tambah validasi constructor dan pastikan `getResolutionLabel()` benar |
| 3 | `service/CaptureMode.java` | Cek helper `createRobot()` dan kontrak abstract `capture()` |
| 4 | `service/FullscreenCapture.java` | Implementasikan tangkapan layar penuh memakai `Robot` |
| 5 | `service/RegionCapture.java` | Implementasikan tangkapan area persegi memakai `ScreenSelectionOverlay.selectArea()` |
| 6 | `service/FreeformCapture.java` | Implementasikan mode tangkapan bebas (subclass ke-3 dari `CaptureMode`) |
| 7 | `service/ScreenshotService.java` | Implementasikan `executeCapture`, `saveToFile` (PNG), `copyToClipboard`, dan `deleteRecord` |
| 8 | `ScreenshotTestRunner.java` | Jalankan lewat terminal sampai file PNG benar-benar terbuat |
| 9 | `ScreenshotFeature.java` | Sudah terhubung ke `CapturePanel`; uji lewat `mvn exec:java` |

Perintah tes:
```powershell
mvn compile exec:java -Dexec.mainClass="com.orb.features.screenshot.ScreenshotTestRunner"
```

---

## 5. Tugas Anggota 3: Modul Clipboard Manager (Logika OOP)

- Branch: `feature/clipboard`
- Folder kerja: `src/main/java/com/orb/features/clipboard/` (UI `ClipboardPanel` & `EditTextDialog` sudah disediakan di `com.orb.ui.panels`)

| Urutan | File | Yang perlu dikerjakan |
| :--- | :--- | :--- |
| 1 | `exception/ClipboardAccessException.java` | Sudah siap, pelajari constructor exception |
| 2 | `model/ClipboardEntry.java` | Sudah siap, pahami 4 method abstract yang dioverride subclass |
| 3 | `model/TextClipboardEntry.java` | Tambah validasi teks, preview maks 60 karakter, pencarian case-insensitive, dan `setText` untuk Edit Text |
| 4 | `model/ImageClipboardEntry.java` | Tambah validasi `image != null` dan pastikan preview serta pencarian berjalan |
| 5 | `model/SymbolCatalog.java` | Lengkapi daftar `Emojis`, `Arrows & Math`, dan `Kaomoji` di `LinkedHashMap` |
| 6 | `service/ClipboardManager.java` | Implementasikan `addEntry` (`ArrayDeque` + batas maksimal), `search`, `togglePin`, `updateTextEntry`, `removeEntry`, `copyBackToSystem`, `copyRawTextToSystem`, `clearAll` |
| 7 | `ClipboardTestRunner.java` | Jalankan lewat terminal untuk mengetes batas history, favorit, edit, dan pencarian |
| 8 | `ClipboardFeature.java` | Aktifkan `ClipboardWatcher` di `onAppStart()` agar Ctrl+C Windows otomatis tercatat |

Perintah tes:
```powershell
mvn compile exec:java -Dexec.mainClass="com.orb.features.clipboard.ClipboardTestRunner"
```

---

## 6. Tugas Anggota 4: Modul Dropper (Logika OOP)

- Branch: `feature/dropper`
- Folder kerja: `src/main/java/com/orb/features/dropper/` (UI `DropperPanel` & `QuickPreviewDialog` sudah disediakan di `com.orb.ui.panels` / `com.orb.ui.shell`)

| Urutan | File | Yang perlu dikerjakan |
| :--- | :--- | :--- |
| 1 | `exception/FileTooLargeException.java` | Sudah siap, pelajari pesan error |
| 2 | `exception/DropperLimitExceededException.java` | Sudah siap, pelajari pesan error |
| 3 | `model/DropperItem.java` | Tambah validasi constructor (`fileName`, `storedPath`, `fileSizeBytes`) |
| 4 | `model/ImageDropperItem.java` | Cek subclass kategori gambar |
| 5 | `model/DocumentDropperItem.java` | Cek subclass kategori dokumen |
| 6 | `model/GenericDropperItem.java` | Cek subclass kategori file umum |
| 7 | `service/DropperService.java` | Implementasikan `addFile`, `openItem`, `copyItemToClipboard`, `exportItem`, `removeItem`, `clearAll`, dan `load` |
| 8 | `DropperTestRunner.java` | Jalankan lewat terminal untuk mengetes penambahan file dan `FileTooLargeException` |
| 9 | `DropperFeature.java` | Sudah terhubung ke `DropperPanel`; uji lewat `mvn exec:java` |

Perintah tes:
```powershell
mvn compile exec:java -Dexec.mainClass="com.orb.features.dropper.DropperTestRunner"
```

---

## 7. Jadwal kerja (1 sampai 18 Desember 2026)

| Tanggal | Milestone | Target selesai |
| :--- | :--- | :--- |
| 1 sampai 3 Desember | Setup, UI final, dan onboarding | Push starter + seluruh UI solid ke GitHub, semua anggota clone repo dan jalankan `mvn exec:java` |
| 4 sampai 10 Desember | Implementasi logika OOP | Seluruh tugas `model`, `service`, dan `exception` Anggota 2, 3, 4 lulus `TestRunner` lalu Pull Request ke `main` |
| 11 sampai 12 Desember | Integrasi dan pengujian | Merge seluruh PR ke `main`, tes lengkap Light & Dark Mode, perbaiki bug integrasi |
| 13 sampai 15 Desember | Bedah kode, UML, dan laporan | Sesi bedah kode bersama, hapus `ExampleFeature`, susun Class Diagram UML & laporan UAS |
| 16 sampai 18 Desember | Finalisasi dan pengumpulan | Rekam demo / latihan sidang dan unggah ke LeADS sebelum 18 Desember 2026 pukul 23.59 WIB |
