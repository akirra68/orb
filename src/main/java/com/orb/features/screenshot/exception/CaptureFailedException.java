package com.orb.features.screenshot.exception;

import com.orb.core.exception.OrbException;

/**
 * Anggota 2 (Modul Screenshot) - File 1 dari 9: CaptureFailedException.java
 *
 * Peran file ini:
 * Custom checked exception khusus modul Screenshot. Exception ini dipakai untuk
 * membungkus kegagalan saat mengambil gambar layar (AWTException), saat pengguna
 * membatalkan pemilihan area snip, saat menyimpan file PNG (IOException), atau
 * saat gagal menyalin gambar ke clipboard sistem.
 *
 * Langkah pengerjaan di file ini:
 * File ini sudah selesai dan siap langsung dipakai oleh CaptureMode, FullscreenCapture,
 * RegionCapture, dan ScreenshotService. Kamu cukup membaca dua constructor di bawah ini
 * agar tahu cara melemparnya (hanya dengan pesan, atau pesan disertai cause error asli).
 *
 * Setelah membaca file ini, lanjut buka: model/ScreenshotRecord.java
 */
public class CaptureFailedException extends OrbException {
    public CaptureFailedException(String message) {
        super(message);
    }

    public CaptureFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
