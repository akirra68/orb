package com.orb.features.screenshot.service;

import com.orb.core.utils.ScreenSelectionOverlay;
import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Optional;

/**
 - Subclass dari CaptureMode utk menangani mode SS bebas (Freeform).
 - Memanfaatkan ScreenSelectionOverlay utk mengambil area pilihan user dan mengeksekusi
 - tangkapan layar resolusi penuh melalui helper class induk.
 */

public class FreeformCapture extends CaptureMode {
    private final Rectangle presetArea;

    public FreeformCapture() {
        this(null);
    }

    public FreeformCapture(Rectangle presetArea) {
        this.presetArea = (presetArea != null) ? new Rectangle(presetArea) : null;
    }

    @Override
    public String getModeName() {
        return "Freeform";
    }

    @Override
    public BufferedImage capture() throws CaptureFailedException {
        Optional<Rectangle> selectedArea = (presetArea != null)
                ? Optional.of(new Rectangle(presetArea))
                : ScreenSelectionOverlay.selectArea();

        Rectangle captureBounds = selectedArea.orElseThrow(
                () -> new CaptureFailedException("Freeform screen capture was cancelled by the user.")
        );
        return captureScreenArea(captureBounds);
    }
}
