package com.orb.features.dropper;

import com.orb.core.contracts.AbstractFeatureModule;
import com.orb.core.exception.OrbException;
import com.orb.core.settings.AppSettings;
import com.orb.features.dropper.service.DropperService;
import com.orb.ui.panels.DropperPanel;

import javax.swing.JPanel;

/**
 * Anggota 4 (Modul Dropper): pintu masuk modul Dropper yang menghubungkan DropperService
 * ke DropperPanel (di package com.orb.ui.panels).
 */
public class DropperFeature extends AbstractFeatureModule {
    private final DropperService service;

    public DropperFeature(AppSettings settings) {
        super("dropper", "Dropper", "archive", settings);
        int maxFiles = settings != null ? settings.getDropperMaxFiles() : 5;
        long maxSizeBytes = settings != null ? settings.getDropperMaxSizeBytes() : 5L * 1024 * 1024;
        this.service = new DropperService(maxFiles, maxSizeBytes);
    }

    @Override
    public void onAppStart() {
        try {
            service.load();
        } catch (OrbException ex) {
            System.err.println("[Dropper] Failed to load stored files: " + ex.getMessage());
        }
    }

    @Override
    public JPanel createContentPanel() {
        return new DropperPanel(service, getSettings());
    }
}
