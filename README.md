# Orb

Orb adalah aplikasi utilitas desktop untuk Windows yang dibangun dengan Java 17, Maven, dan Swing (FlatLaf) untuk proyek UAS Pemrograman Berorientasi Objek.

## Panduan utama
- Baca [ARCH.md](ARCH.md) untuk memahami arsitektur aplikasi, framework, library, penyimpanan lokal, dan cara pengaturan di Windows.
- Baca [TUGAS.md](TUGAS.md) untuk melihat pembagian tugas 4 anggota, daftar file yang dipegang tiap orang, urutan pengerjaan, aturan coding dari lembar soal, dan jadwal sampai 18 Desember 2026.

## Menjalankan aplikasi
Pastikan JDK 17+ dan Apache Maven sudah terpasang di Windows, lalu jalankan perintah berikut dari dalam folder `Orb`:

```powershell
mvn compile
mvn exec:java
```

## Menjalankan pengetesan mandiri per modul
Setiap anggota bisa mengetes logika OOP di modulnya sendiri tanpa membuka aplikasi penuh:

```powershell
# Anggota 2 (Screenshot)
mvn compile exec:java -Dexec.mainClass="com.orb.features.screenshot.ScreenshotTestRunner"

# Anggota 3 (Clipboard)
mvn compile exec:java -Dexec.mainClass="com.orb.features.clipboard.ClipboardTestRunner"

# Anggota 4 (Dropper)
mvn compile exec:java -Dexec.mainClass="com.orb.features.dropper.DropperTestRunner"
```
