package com.orb.features.screenshot.service;

import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

/**
 - Subclass dari CaptureMode utk menangkap seluruh layar (Fullscreen).
 - Mengambil dimensi resolusi layar aktif melalui Toolkit dan mengeksekusi tangkapan layar
 - menggunakan objek Robot yang diwarisi dari class induk.
 */

public class FullscreenCapture extends CaptureMode {
    // mode identifier
    @Override
    public String getModeName() {
        return "Fullscreen";
    }

    // capture execution
    @Override
    public BufferedImage capture() throws CaptureFailedException {
        try {
            Dimension screenDimension = Toolkit.getDefaultToolkit().getScreenSize();
            Rectangle fullScreenArea = new Rectangle(0, 0, screenDimension.width, screenDimension.height);

            validateArea(fullScreenArea);

            Robot robot = createRobot();
            return robot.createScreenCapture(fullScreenArea);
        } catch (HeadlessException ex) {
            throw new CaptureFailedException("Unable to detect primary display dimensions in a headless environment.", ex);
        }
    }
}
