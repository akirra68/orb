package com.orb.features.screenshot.model;

import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Anggota 2 (Modul Screenshot) - File 2 dari 9: ScreenshotRecord.java
 *
 * Peran file ini:
 * Class model yang menyimpan satu hasil tangkapan layar beserta metadata waktunya.
 * File ini menerapkan enkapsulasi: seluruh field dibuat private, diberi validasi di
 * constructor, dan hanya diakses lewat getter atau setter yang terkendali.
 *
 * Langkah pengerjaan di file ini:
 * 1. Pada constructor ScreenshotRecord(String modeName, BufferedImage image):
 *    - Cek apakah modeName bernilai null atau kosong (modeName.isBlank()). Jika iya,
 *      lempar IllegalArgumentException dengan pesan yang jelas.
 *    - Cek apakah image bernilai null. Jika iya, lempar IllegalArgumentException.
 * 2. Pada method setSavedPath(Path savedPath):
 *    - Boleh tambahkan pengecekan jika savedPath != null baru disimpan.
 * 3. Pada method getResolutionLabel():
 *    - Kembalikan teks resolusi gambar seperti "1920 x 1080" memakai image.getWidth()
 *      dan image.getHeight().
 * 4. Pada method toString():
 *    - Format tampilan ringkas untuk daftar riwayat di JList, misalnya:
 *      "[Fullscreen] 1920 x 1080 (20:30:15)" dengan bantuan DateTimeFormatter("HH:mm:ss").
 *
 * Setelah file ini selesai, lanjut buka: service/CaptureMode.java
 */
public class ScreenshotRecord {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String id;
    private final String modeName;
    private final BufferedImage image;
    private final LocalDateTime capturedAt;
    private Path savedPath;

    public ScreenshotRecord(String modeName, BufferedImage image) {
        // todo: tambahkan validasi modeName tidak boleh kosong dan image tidak boleh null.
        this.id = UUID.randomUUID().toString();
        this.modeName = modeName;
        this.image = image;
        this.capturedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getModeName() {
        return modeName;
    }

    public BufferedImage getImage() {
        return image;
    }

    public LocalDateTime getCapturedAt() {
        return capturedAt;
    }

    public Path getSavedPath() {
        return savedPath;
    }

    public void setSavedPath(Path savedPath) {
        this.savedPath = savedPath;
    }

    public String getResolutionLabel() {
        // todo: kembalikan string resolusi gambar, misalnya "1920 x 1080".
        return image == null ? "0 x 0" : image.getWidth() + " x " + image.getHeight();
    }

    @Override
    public String toString() {
        // todo: rapikan teks ringkasan untuk ditampilkan di JList riwayat sesi.
        return "[" + modeName + "] " + getResolutionLabel() + " (" + capturedAt.format(TIME_FORMAT) + ")";
    }
}
