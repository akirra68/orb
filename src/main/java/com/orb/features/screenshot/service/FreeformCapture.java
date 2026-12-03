package com.orb.features.screenshot.service;

import com.orb.core.utils.ScreenSelectionOverlay;
import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.util.Optional;

/**
 - Subclass dari CaptureMode utk menangani mode SS bebas (Freeform).
 - Memanfaatkan ScreenSelectionOverlay utk mengambil area pilihan user, memvalidasi
 - dimensinya lewat helper class induk, lalu mengeksekusi capture dgn Robot.
 */

public class FreeformCapture extends CaptureMode {
    // attributes
    private final Rectangle presetArea;

    // constructors
    public FreeformCapture() {
        this(null);
    }

    public FreeformCapture(Rectangle presetArea) {
        this.presetArea = (presetArea != null) ? new Rectangle(presetArea) : null;
    }

    // mode identifier
    @Override
    public String getModeName() {
        return "Freeform";
    }

    // capture execution
    @Override
    public BufferedImage capture() throws CaptureFailedException {
        Optional<Rectangle> selectedArea = (presetArea != null)
                ? Optional.of(new Rectangle(presetArea))
                : ScreenSelectionOverlay.selectArea();

        Rectangle captureBounds = selectedArea.orElseThrow(
                () -> new CaptureFailedException("Freeform screen capture was cancelled by the user.")
        );

        validateArea(captureBounds);

        Robot robot = createRobot();
        return robot.createScreenCapture(captureBounds);
    }
}
