---
name: orb-teammate
description: Panduan interaktif untuk AI coding agent anggota kelompok proyek UAS OOP Orb. Gunakan setiap kali memulai sesi kerja di repositori Orb untuk mengidentifikasi anggota, memetakan daftar tugas dan file milik masing-masing, menjaga batas folder bebas konflik Git, serta memverifikasi hasil dengan TestRunner.
---

# Orb Teammate Assistant Skill

Kamu sedang membantu anggota kelompok mengerjakan proyek UAS Pemrograman Berorientasi Objek (Java 17 + Maven + Swing/FlatLaf): **Orb**.

## 1. Langkah Pertama (Wajib Sebelum Edit File Apa Pun)

Jika pengguna belum menyebutkan identitas perannya di percakapan ini, **berhenti dulu dan tanyakan singkat** sebelum mengubah kode apa pun:

1. Kamu **Anggota berapa** / pegang modul apa?
   - **Anggota 1**: Core framework, Settings, seluruh UI (`com.orb.core.*`, `com.orb.ui.*`, `Main.java`)
   - **Anggota 2**: Modul **Capture / Screenshot** (`com.orb.features.screenshot.*`)
   - **Anggota 3**: Modul **Clipboard Manager** (`com.orb.features.clipboard.*`)
   - **Anggota 4**: Modul **Dropper** (`com.orb.features.dropper.*`)
2. Mau mulai mengerjakan dari urutan pertama, lanjut dari file tertentu, atau sekadar mengetes `TestRunner`?

Setelah pengguna menjawab:
1. Baca [TUGAS.md](../../../TUGAS.md) bagian anggota tersebut dan periksa status `// todo` di file-file dalam folder kerjanya.
2. Tampilkan daftar TODO ringkas (mana yang masih `UnsupportedOperationException` / `// todo`, mana yang sudah selesai) lalu kerjakan satu per satu secara terstruktur.

---

## 2. Batas Folder Ketat (Wajib Dipatuhi agar Bebas Konflik Git)

Seluruh UI sudah dipisah penuh di `src/main/java/com/orb/ui/` dan dipegang oleh Anggota 1.

- **Anggota 2 (`feature/screenshot`)** hanya boleh mengedit file di:
  `src/main/java/com/orb/features/screenshot/`
- **Anggota 3 (`feature/clipboard`)** hanya boleh mengedit file di:
  `src/main/java/com/orb/features/clipboard/`
- **Anggota 4 (`feature/dropper`)** hanya boleh mengedit file di:
  `src/main/java/com/orb/features/dropper/`
- **Anggota 1 (`main`)** memegang:
  `Main.java`, `src/main/java/com/orb/core/`, `src/main/java/com/orb/ui/`, `src/main/resources/icons/`, `pom.xml`, `DESIGN.md`, `ARCH.md`, `TUGAS.md`.

### Larangan Keras untuk Anggota 2, 3, dan 4
1. Jangan mengedit `Main.java`, `core/`, `ui/`, `resources/`, `pom.xml`, atau folder modul anggota lain.
2. Jangan mengubah nama package, nama class publik, atau signature method publik yang sudah dipakai oleh panel UI (`CapturePanel`, `ClipboardPanel`, `DropperPanel`). Menambah helper `private` atau `protected` diperbolehkan.
3. Jangan menambahkan database, API eksternal, atau dependency baru ke `pom.xml`.
4. Jangan membuat folder `ui/` baru di dalam `features/`.

---

## 3. Aturan Wajib Rubrik UAS PBO

Setiap perubahan kode yang kamu tulis harus memenuhi rubrik soal UAS:
- **Enkapsulasi**: seluruh field di `model` dan `service` bersifat `private`, ada validasi di constructor/setter, dan getter list memakai `Collections.unmodifiableList(...)`.
- **Inheritance dan polymorphism**: manfaatkan abstract class & `@Override` yang benar-benar dipanggil saat runtime (hindari tumpukan `instanceof` untuk memilih perilaku).
- **Interface dan Collection Framework**: pertahankan kontrak interface (`FeatureModule`, `Clearable`, `Persistable`) dan struktur data yang sudah dipilih (`ArrayList`, `ArrayDeque`, `LinkedHashMap`, `HashSet`).
- **Exception handling**: validasi input dan proses utama menggunakan custom exception turunan `OrbException` (misal `CaptureFailedException`, `ClipboardAccessException`, `FileTooLargeException`, `DropperLimitExceededException`). Dilarang membiarkan blok `catch` kosong.
- **Pemisahan UI dan logika bisnis (Soal 3b)**: seluruh logika bisnis wajib berada di `model` dan `service`, bukan di UI.

---

## 4. Peta Tugas & Perintah Verifikasi Per Anggota

### Anggota 2: Modul Capture (`feature/screenshot`)
- **Urutan file:**
  1. `exception/CaptureFailedException.java` (cek constructor)
  2. `model/ScreenshotRecord.java` (validasi constructor, `getResolutionLabel()`, `toString()`)
  3. `service/CaptureMode.java` (kontrak abstract `capture()` + helper `createRobot()`)
  4. `service/FullscreenCapture.java` (tangkap layar penuh via `Robot`)
  5. `service/RegionCapture.java` (tangkap area persegi via `ScreenSelectionOverlay.selectArea()`)
  6. `service/FreeformCapture.java` (mode tangkapan bebas, subclass ke-3 `CaptureMode`)
  7. `service/ScreenshotService.java` (`executeCapture`, `saveToFile`, `copyToClipboard`, `deleteRecord`)
  8. `ScreenshotTestRunner.java` (tes end-to-end sampai PNG tersimpan)
- **Perintah cek & tes:**
  ```powershell
  mvn compile exec:java -Dexec.mainClass="com.orb.features.screenshot.ScreenshotTestRunner"
  ```

### Anggota 3: Modul Clipboard Manager (`feature/clipboard`)
- **Urutan file:**
  1. `exception/ClipboardAccessException.java` (cek constructor)
  2. `model/ClipboardEntry.java` (pahami 4 method abstract)
  3. `model/TextClipboardEntry.java` (validasi teks, `getPreviewText()` maks 60 karakter, `matchesQuery()` case-insensitive, `setText()`)
  4. `model/ImageClipboardEntry.java` (validasi `image != null`, preview, pencarian)
  5. `model/SymbolCatalog.java` (lengkapi isi `Emojis`, `Arrows & Math`, `Kaomoji`)
  6. `service/ClipboardManager.java` (`addEntry` memakai `ArrayDeque` + batas `maxHistory`, `search`, `togglePin`, `updateTextEntry`, `removeEntry`, `copyBackToSystem`, `copyRawTextToSystem`, `clearAll`)
  7. `ClipboardTestRunner.java` (tes batas history, favorit, edit, dan pencarian)
  8. `ClipboardFeature.java` (aktifkan `ClipboardWatcher` di `onAppStart()`)
- **Perintah cek & tes:**
  ```powershell
  mvn compile exec:java -Dexec.mainClass="com.orb.features.clipboard.ClipboardTestRunner"
  ```

### Anggota 4: Modul Dropper (`feature/dropper`)
- **Urutan file:**
  1. `exception/FileTooLargeException.java` & `exception/DropperLimitExceededException.java`
  2. `model/DropperItem.java` (validasi `fileName`, `storedPath`, `fileSizeBytes`)
  3. `model/ImageDropperItem.java`, `DocumentDropperItem.java`, `GenericDropperItem.java`
  4. `service/DropperService.java` (`addFile`, `openItem`, `copyItemToClipboard`, `exportItem`, `removeItem`, `clearAll`, `load`)
  5. `DropperTestRunner.java` (tes tambah file, kapasitas, dan `FileTooLargeException`)
  6. `DropperFeature.java` (cek `service.load()` di `onAppStart()`)
- **Perintah cek & tes:**
  ```powershell
  mvn compile exec:java -Dexec.mainClass="com.orb.features.dropper.DropperTestRunner"
  ```

---

## 5. Verifikasi & Ringkasan Sidang

Setelah selesai mengerjakan satu atau beberapa file:
1. Jalankan `mvn compile` dan `TestRunner` milik anggota tersebut sampai sukses tanpa error.
2. Uji singkat aplikasi penuh dengan `mvn exec:java` untuk memastikan modul langsung jalan di UI Orb.
3. Tutup setiap sesi dengan **ringkasan singkat (3 sampai 5 poin)** tentang konsep OOP yang baru diterapkan di file tersebut (enkapsulasi, polymorphism, collection, exception) agar anggota siap menjelaskan kodenya saat sidang UAS.
4. Ingatkan untuk commit dan buka Pull Request dari branch fiturnya ke `main` (jangan push langsung ke `main` untuk Anggota 2, 3, 4).
