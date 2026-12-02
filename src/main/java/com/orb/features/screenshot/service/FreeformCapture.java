package com.orb.features.screenshot.service;

import com.orb.core.utils.ScreenSelectionOverlay;
import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.AWTException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;

/**
 * Anggota 2 (Modul Screenshot) - Mode Capture ke-3: FreeformCapture.java
 *
 * Peran file ini:
 * Subclass ketiga dari CaptureMode (bersama FullscreenCapture dan RegionCapture) yang
 * memperlihatkan polymorphism penuh pada ScreenshotService.executeCapture(CaptureMode mode).
 *
 * Langkah pengerjaan di file ini:
 * 1. Minta area tangkapan layar dari ScreenSelectionOverlay.selectArea() (atau bentuk bebas
 *    jika ingin dikembangkan lebih lanjut).
 * 2. Jika hasil null (dibatalkan pengguna), lempar CaptureFailedException("Freeform capture cancelled.").
 * 3. Tangkap area bounding rectangle memakai createRobot().createScreenCapture(rect).
 * 4. Tangkap AWTException dan bungkus menjadi CaptureFailedException.
 */
public class FreeformCapture extends CaptureMode {
    @Override
    public String getModeName() {
        return "Freeform";
    }

    @Override
    public BufferedImage capture() throws CaptureFailedException {
        // todo: tangkap area freeform / pilihan layar memakai ScreenSelectionOverlay dan createRobot().
        throw new UnsupportedOperationException("Belum diimplementasikan: FreeformCapture.capture()");
    }
}
