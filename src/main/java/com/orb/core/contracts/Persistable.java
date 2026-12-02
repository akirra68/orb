package com.orb.core.contracts;

import com.orb.core.exception.OrbException;

/**
 * Anggota 1: interface kecil khusus untuk service yang menyimpan dan memuat data ke disk.
 *
 * Peran file ini:
 * - Menerapkan Interface Segregation Principle (ISP) agar kontrak penyimpanan data
 *   terpisah jelas dari kontrak fitur UI maupun operasi hapus massal.
 */
public interface Persistable {
    void save() throws OrbException;
    void load() throws OrbException;
}
