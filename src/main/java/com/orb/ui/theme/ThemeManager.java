package com.orb.ui.theme;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.fonts.inter.FlatInterFont;
import com.orb.ui.components.UIKit;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Window;

/**
 * Anggota 1: pengatur tema global aplikasi memakai FlatLaf Solid (Light & Dark)
 * dengan font Inter terbundel (persis Figma) dan fallback otomatis ke Segoe UI.
 */
public final class ThemeManager {
    private static boolean darkMode = true;
    private static boolean fontInstalled = false;

    private ThemeManager() {
    }

    public static boolean isDarkMode() {
        return darkMode;
    }

    public static void applyTheme(boolean dark) {
        if (!fontInstalled) {
            try {
                FlatInterFont.install();
                FlatLaf.setPreferredFontFamily(FlatInterFont.FAMILY);
                FlatLaf.setPreferredSemiboldFontFamily(FlatInterFont.FAMILY_SEMIBOLD);
                fontInstalled = true;
            } catch (Throwable ignored) {
                // Fallback otomatis ke Segoe UI bila font gagal dimuat
            }
        }

        darkMode = dark;
        if (dark) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }

        UIManager.put("defaultFont", UIKit.bodyFont());
        UIManager.put("Component.arc", OrbTheme.RADIUS_SM);
        UIManager.put("Button.arc", OrbTheme.RADIUS_SM);
        UIManager.put("TextComponent.arc", OrbTheme.RADIUS_SM);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.focusColor", OrbTheme.focusRing(dark));

        for (Window window : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
            window.repaint();
        }
    }
}
