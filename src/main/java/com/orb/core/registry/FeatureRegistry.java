package com.orb.core.registry;

import com.orb.core.contracts.FeatureModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Anggota 1: pengelola daftar seluruh modul fitur yang terdaftar di aplikasi Orb.
 *
 * Peran file ini:
 * - Menerapkan relasi aggregation terhadap objek FeatureModule.
 * - Menggunakan LinkedHashMap agar urutan tombol fitur di PopupMenuWindow konsisten
 *   dengan urutan registrasi.
 * - Melindungi koleksi internal dengan mengembalikan Collections.unmodifiableList.
 */
public class FeatureRegistry {
    private final Map<String, FeatureModule> features = new LinkedHashMap<>();

    public void register(FeatureModule module) {
        if (module == null) {
            throw new IllegalArgumentException("Modul fitur tidak boleh null.");
        }
        features.put(module.getId(), module);
    }

    public Optional<FeatureModule> getById(String id) {
        return Optional.ofNullable(features.get(id));
    }

    public List<FeatureModule> getAllFeatures() {
        return Collections.unmodifiableList(new ArrayList<>(features.values()));
    }

    public List<FeatureModule> getEnabledFeatures() {
        List<FeatureModule> active = new ArrayList<>();
        for (FeatureModule module : features.values()) {
            if (module.isEnabled()) {
                active.add(module);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public void startAll() {
        for (FeatureModule module : features.values()) {
            if (module.isEnabled()) {
                module.onAppStart();
            }
        }
    }

    public void shutdownAll() {
        for (FeatureModule module : features.values()) {
            module.onAppShutdown();
        }
    }
}
