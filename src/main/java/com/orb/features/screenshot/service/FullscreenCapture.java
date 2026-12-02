package com.orb.features.screenshot.service;

import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

/**
 * Anggota 2 (Modul Screenshot) - File 4 dari 9: FullscreenCapture.java
 *
 * Peran file ini:
 * Subclass dari CaptureMode untuk menangkap seluruh layar monitor utama.
 * Semua import yang dibutuhkan sudah tersedia di atas.
 *
 * Langkah pengerjaan di file ini:
 * 1. Pada method capture():
 *    - Ambil resolusi layar utama dengan Toolkit.getDefaultToolkit().getScreenSize().
 *    - Buat objek Rectangle fullRect = new Rectangle(0, 0, screenSize.width, screenSize.height).
 *    - Buat Robot lewat method warisan createRobot().
 *    - Panggil robot.createScreenCapture(fullRect) lalu kembalikan objek BufferedImage tersebut.
 * 2. Hapus baris throw new UnsupportedOperationException(...) setelah selesai menulis logika di atas.
 *
 * Setelah file ini selesai, lanjut buka: service/RegionCapture.java
 */
public class FullscreenCapture extends CaptureMode {
    @Override
    public String getModeName() {
        return "Fullscreen";
    }

    @Override
    public BufferedImage capture() throws CaptureFailedException {
        // todo: ambil ukuran layar penuh, buat Rectangle, lalu panggil createRobot().createScreenCapture(...).
        throw new UnsupportedOperationException("Belum diimplementasikan: FullscreenCapture.capture()");
    }
}
