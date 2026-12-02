package com.orb.core.contracts;

import com.orb.core.settings.AppSettings;

/**
 * Anggota 1: abstract class dasar untuk seluruh modul fitur di Orb.
 *
 * Peran file ini:
 * - Menyimpan atribut bersama (id, displayName, iconText, status aktif, dan referensi
 *   AppSettings) dengan enkapsulasi private agar subclass tidak mengulang kode dasar.
 * - Menyediakan implementasi bawaan untuk onAppStart() dan onAppShutdown() yang bisa
 *   dioverride jika suatu fitur butuh proses latar belakang atau pemuatan data awal.
 */
public abstract class AbstractFeatureModule implements FeatureModule {
    private final String id;
    private final String displayName;
    private final String iconText;
    private final AppSettings settings;
    private boolean enabled;

    protected AbstractFeatureModule(String id, String displayName, String iconText, AppSettings settings) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Id fitur tidak boleh kosong.");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("Nama fitur tidak boleh kosong.");
        }
        this.id = id;
        this.displayName = displayName;
        this.iconText = iconText == null ? "*" : iconText;
        this.settings = settings;
        this.enabled = settings == null || settings.isFeatureEnabled(id);
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getIconText() {
        return iconText;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (settings != null) {
            settings.setFeatureEnabled(id, enabled);
        }
    }

    protected AppSettings getSettings() {
        return settings;
    }

    @Override
    public void onAppStart() {
        // Implementasi bawaan kosong, boleh dioverride oleh subclass.
    }

    @Override
    public void onAppShutdown() {
        // Implementasi bawaan kosong, boleh dioverride oleh subclass.
    }
}
