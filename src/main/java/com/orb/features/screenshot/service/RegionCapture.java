package com.orb.features.screenshot.service;

import com.orb.core.utils.ScreenSelectionOverlay;
import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.util.Optional;

/**
 * Anggota 2 (Modul Screenshot) - File 5 dari 9: RegionCapture.java
 *
 * Peran file ini:
 * Subclass dari CaptureMode untuk menangkap area layar tertentu yang dipilih pengguna.
 * Overlay transparan untuk drag kotak sudah tersedia di helper ScreenSelectionOverlay.selectArea().
 *
 * Langkah pengerjaan di file ini:
 * 1. Pada method capture():
 *    - Tentukan area tangkapan: jika presetArea != null gunakan presetArea, jika null
 *      panggil ScreenSelectionOverlay.selectArea() yang mengembalikan Optional<Rectangle>.
 *    - Jika Optional kosong (pengguna menekan Escape atau membatalkan pilihan), lempar
 *      CaptureFailedException dengan pesan seperti "Pemilihan area dibatalkan pengguna."
 *    - Ambil Rectangle area, lalu validasi area.width > 0 dan area.height > 0. Jika tidak valid,
 *      lempar CaptureFailedException.
 *    - Panggil createRobot().createScreenCapture(area) dan kembalikan hasilnya.
 * 2. Hapus baris throw new UnsupportedOperationException(...) setelah implementasi selesai.
 *
 * Setelah file ini selesai, lanjut buka: service/ScreenshotService.java
 */
public class RegionCapture extends CaptureMode {
    private final Rectangle presetArea;

    public RegionCapture() {
        this(null);
    }

    public RegionCapture(Rectangle presetArea) {
        this.presetArea = presetArea;
    }

    @Override
    public String getModeName() {
        return "Region Snip";
    }

    @Override
    public BufferedImage capture() throws CaptureFailedException {
        // todo: ambil area dari presetArea atau ScreenSelectionOverlay.selectArea(), validasi, lalu capture via Robot.
        Optional<Rectangle> chosen = presetArea != null
                ? Optional.of(presetArea)
                : ScreenSelectionOverlay.selectArea();
        throw new UnsupportedOperationException("Belum diimplementasikan: RegionCapture.capture() (" + chosen.isPresent() + ")");
    }
}
