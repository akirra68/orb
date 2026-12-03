package com.orb.features.screenshot.service;

import com.orb.core.utils.ScreenSelectionOverlay;
import com.orb.features.screenshot.exception.CaptureFailedException;

import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import java.util.Optional;

/**
 - Subclass dari CaptureMode utk menangkap area persegi tertentu (Region Snip) pilihan user.
 - Mendukung area preset via constructor overloading maupun seleksi interaktif melalui
 - ScreenSelectionOverlay, dilengkapi validasi dimensi sebelum eksekusi Robot.
 */

public class RegionCapture extends CaptureMode {
    // attributes
    private final Rectangle presetArea;

    // constructors
    public RegionCapture() {
        this(null);
    }

    public RegionCapture(Rectangle presetArea) {
        this.presetArea = (presetArea != null) ? new Rectangle(presetArea) : null;
    }

    // getter
    public Optional<Rectangle> getPresetArea() {
        return Optional.ofNullable(presetArea).map(Rectangle::new);
    }

    // mode identifier
    @Override
    public String getModeName() {
        return "Region Snip";
    }

    // capture execution
    @Override
    public BufferedImage capture() throws CaptureFailedException {
        Rectangle targetRegion = resolveTargetRegion();
        validateArea(targetRegion);

        Robot robot = createRobot();
        return robot.createScreenCapture(targetRegion);
    }

    // private helper to resolve preset or interactive selection
    private Rectangle resolveTargetRegion() throws CaptureFailedException {
        Optional<Rectangle> selection = (presetArea != null)
                ? Optional.of(new Rectangle(presetArea))
                : ScreenSelectionOverlay.selectArea();

        return selection.orElseThrow(
                () -> new CaptureFailedException("Region selection was cancelled by the user.")
        );
    }
}
