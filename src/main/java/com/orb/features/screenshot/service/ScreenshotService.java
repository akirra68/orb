package com.orb.features.screenshot.service;

import com.orb.features.screenshot.exception.CaptureFailedException;
import com.orb.features.screenshot.model.ScreenshotRecord;

import javax.imageio.ImageIO;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Anggota 2 (Modul Screenshot) - File 6 dari 9: ScreenshotService.java
 *
 * Peran file ini:
 * Service utama yang menampung seluruh logika bisnis modul Screenshot (SRP).
 * Semua import untuk simpan PNG (ImageIO, Files, DateTimeFormatter) dan salin ke
 * clipboard (Toolkit, Transferable, DataFlavor) sudah disiapkan di atas.
 *
 * Langkah pengerjaan di file ini:
 * 1. executeCapture(CaptureMode mode):
 *    - Validasi mode != null (jika null, lempar CaptureFailedException).
 *    - Panggil BufferedImage img = mode.capture(). Di sinilah polymorphism berjalan.
 *    - Buat objek ScreenshotRecord baru dengan mode.getModeName() dan img.
 *    - Tambahkan ke list history (boleh pakai history.add(0, record) agar yang terbaru di atas),
 *      lalu kembalikan record tersebut.
 * 2. saveToFile(ScreenshotRecord record, Path folder):
 *    - Validasi record != null dan folder != null (jika null, lempar CaptureFailedException).
 *    - Pastikan folder ada memakai Files.createDirectories(folder).
 *    - Buat nama file unik, contoh: "orb-shot-" + LocalDateTime.now().format(FILE_TIME) + ".png".
 *    - Simpan gambar dengan ImageIO.write(record.getImage(), "png", targetFile.toFile()).
 *    - Panggil record.setSavedPath(targetFile) lalu kembalikan targetFile.
 *    - Tangkap IOException lalu bungkus menjadi CaptureFailedException.
 * 3. copyToClipboard(ScreenshotRecord record):
 *    - Validasi record != null (jika null, lempar CaptureFailedException).
 *    - Buat objek Transferable yang mendukung DataFlavor.imageFlavor dan mengembalikan record.getImage().
 *    - Panggil Toolkit.getDefaultToolkit().getSystemClipboard().setContents(transferable, null).
 *    - Tangkap IllegalStateException lalu bungkus menjadi CaptureFailedException.
 * 4. deleteRecord(String id):
 *    - Cek id tidak kosong lalu hapus item yang cocok dari list history.
 *
 * Setelah file ini selesai, lanjut buka dan jalankan: ScreenshotTestRunner.java
 */
public class ScreenshotService {
    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    private final List<ScreenshotRecord> history = new ArrayList<>();

    public ScreenshotRecord executeCapture(CaptureMode mode) throws CaptureFailedException {
        // todo: validasi mode, panggil mode.capture(), simpan ScreenshotRecord ke history, lalu return.
        throw new UnsupportedOperationException("Belum diimplementasikan: ScreenshotService.executeCapture()");
    }

    public Path saveToFile(ScreenshotRecord record, Path folder) throws CaptureFailedException {
        // todo: buat folder jika belum ada, tulis file PNG via ImageIO.write, update savedPath, lalu return Path.
        throw new UnsupportedOperationException("Belum diimplementasikan: ScreenshotService.saveToFile()");
    }

    public void copyToClipboard(ScreenshotRecord record) throws CaptureFailedException {
        // todo: bungkus record.getImage() ke Transferable imageFlavor lalu kirim ke system clipboard.
        throw new UnsupportedOperationException("Belum diimplementasikan: ScreenshotService.copyToClipboard()");
    }

    public List<ScreenshotRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    public boolean deleteRecord(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return history.removeIf(item -> item.getId().equals(id));
    }
}
