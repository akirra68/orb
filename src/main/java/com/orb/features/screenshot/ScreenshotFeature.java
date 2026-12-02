package com.orb.features.screenshot;

import com.orb.core.contracts.AbstractFeatureModule;
import com.orb.core.settings.AppSettings;
import com.orb.features.screenshot.service.ScreenshotService;
import com.orb.ui.panels.CapturePanel;

import javax.swing.JPanel;

/**
 * Anggota 2 (Modul Screenshot): pintu masuk modul Capture yang menghubungkan ScreenshotService
 * ke CapturePanel (di package com.orb.ui.panels).
 */
public class ScreenshotFeature extends AbstractFeatureModule {
    private final ScreenshotService service = new ScreenshotService();

    public ScreenshotFeature(AppSettings settings) {
        super("screenshot", "Capture", "scan-square", settings);
    }

    @Override
    public JPanel createContentPanel() {
        return new CapturePanel(service, getSettings());
    }
}
