package com.orb.features.example;

import com.orb.core.contracts.AbstractFeatureModule;
import com.orb.core.settings.AppSettings;
import com.orb.ui.components.UIKit;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * Anggota 1: contoh modul fitur sederhana sebagai referensi struktur pewarisan AbstractFeatureModule.
 */
public class ExampleFeature extends AbstractFeatureModule {
    public ExampleFeature(AppSettings settings) {
        super("example", "Example", "sparkles", settings);
    }

    @Override
    public JPanel createContentPanel() {
        boolean dark = ThemeManager.isDarkMode();
        JPanel panel = new JPanel(new BorderLayout(0, OrbTheme.SPACE_SM));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));
        panel.add(UIKit.createSectionLabel("Example Module", dark), BorderLayout.NORTH);
        panel.add(UIKit.createMutedLabel("Sample reference inheriting AbstractFeatureModule.", dark), BorderLayout.CENTER);
        return panel;
    }
}
