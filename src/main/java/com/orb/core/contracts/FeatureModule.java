package com.orb.core.contracts;

import javax.swing.JPanel;

/**
 * Anggota 1: kontrak utama (interface) untuk semua modul fitur di Orb.
 *
 * Peran file ini:
 * - Mendefinisikan perilaku standar yang harus dimiliki setiap fitur agar
 *   FeatureRegistry dan PopupMenuWindow dapat memanggilnya secara polimorfik
 *   tanpa bergantung pada class fitur konkret (prinsip DIP dan OCP).
 */
public interface FeatureModule {
    String getId();
    String getDisplayName();
    String getIconText();
    boolean isEnabled();
    void setEnabled(boolean enabled);
    JPanel createContentPanel();
    void onAppStart();
    void onAppShutdown();
}
