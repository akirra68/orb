package com.orb.features.screenshot.service;

import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.AWTException;
import java.awt.Robot;
import java.awt.image.BufferedImage;

/**
 * Anggota 2 (Modul Screenshot) - File 3 dari 9: CaptureMode.java
 *
 * Peran file ini:
 * Abstract class induk untuk seluruh mode tangkapan layar (inheritance dan polymorphism
 * dengan pola Strategy). Subclass seperti FullscreenCapture dan RegionCapture mewarisi
 * class ini dan mengisi method capture() sesuai cara tangkap masing-masing.
 *
 * Langkah pengerjaan di file ini:
 * File ini sudah memiliki kerangka lengkap. Pahami tiga bagian utamanya:
 * 1. getModeName(): abstract method untuk memberi label nama mode ("Fullscreen", "Region Snip").
 * 2. capture(): abstract method yang mengembalikan BufferedImage hasil tangkapan layar.
 * 3. createRobot(): helper protected yang membuat objek java.awt.Robot dan membungkus
 *    AWTException menjadi CaptureFailedException agar subclass tidak perlu mengulang try-catch.
 *
 * Setelah memahami file ini, lanjut buka: service/FullscreenCapture.java
 */
public abstract class CaptureMode {
    public abstract String getModeName();

    public abstract BufferedImage capture() throws CaptureFailedException;

    protected Robot createRobot() throws CaptureFailedException {
        try {
            return new Robot();
        } catch (AWTException ex) {
            throw new CaptureFailedException("Gagal menginisialisasi Robot untuk mengambil gambar layar.", ex);
        }
    }
}
