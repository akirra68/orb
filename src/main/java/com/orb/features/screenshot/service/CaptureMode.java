package com.orb.features.screenshot.service;

import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.AWTException;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;

/**
 * Class Abstract induk untuk seluruh mode Screenshot (inheritance dan polymorphism
 * dengan pola Strategy Pattern).
 * Menyediakan metode abstrak untuk eksekusi capture serta helper protektif untuk inisialisasi Robot
 * dan validasi dimensi area tangkapan bagi seluruh kelas turunannya.
 */

public abstract class CaptureMode {
    // abstract contracts
    public abstract String getModeName();

    public abstract BufferedImage capture() throws CaptureFailedException;

    // protected helpers
    protected Robot createRobot() throws CaptureFailedException {
        try {
            return new Robot();
        } catch (AWTException | SecurityException ex) {
            throw new CaptureFailedException("Failed to initialise the Robot system for screen capture.", ex);
        }
    }

    protected void validateArea(Rectangle area) throws CaptureFailedException {
        if (area == null || area.width <= 0 || area.height <= 0) {
            throw new CaptureFailedException("The dimensions of the screenshot area are invalid or empty.");
        }
    }

    // object representation
    @Override
    public String toString() {
        return getModeName();
    }
}
