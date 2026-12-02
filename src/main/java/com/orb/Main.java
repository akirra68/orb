package com.orb;

import com.orb.core.exception.SettingsStorageException;
import com.orb.core.registry.FeatureRegistry;
import com.orb.core.settings.AppSettings;
import com.orb.core.settings.SettingsService;
import com.orb.features.clipboard.ClipboardFeature;
import com.orb.features.dropper.DropperFeature;
import com.orb.features.screenshot.ScreenshotFeature;
import com.orb.ui.shell.OrbWindow;
import com.orb.ui.theme.ThemeManager;

import javax.swing.SwingUtilities;

/**
 * Anggota 1: titik masuk utama aplikasi Orb.
 *
 * Memuat konfigurasi tersimpan lewat SettingsService, mendaftarkan seluruh modul fitur ke
 * FeatureRegistry melalui kontrak FeatureModule (polymorphism), menerapkan tema Solid
 * Monochrome, lalu menampilkan OrbWindow di Event Dispatch Thread Swing.
 */
public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");

        SettingsService settingsService = new SettingsService();
        try {
            settingsService.load();
        } catch (SettingsStorageException ex) {
            System.err.println("[Orb] Using default settings because config load failed: " + ex.getMessage());
        }

        AppSettings settings = settingsService.getSettings();
        FeatureRegistry registry = new FeatureRegistry();

        registry.register(new ScreenshotFeature(settings));
        registry.register(new ClipboardFeature(settings));
        registry.register(new DropperFeature(settings));

        SwingUtilities.invokeLater(() -> {
            ThemeManager.applyTheme(settings.isDarkMode());
            registry.startAll();

            OrbWindow orbWindow = new OrbWindow(settingsService, registry);
            orbWindow.setVisible(true);
        });
    }
}
