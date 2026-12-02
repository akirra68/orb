package com.orb.core.contracts;

/**
 * Anggota 1: interface kecil khusus untuk service yang memiliki daftar data yang
 * bisa dikosongkan sekaligus.
 *
 * Peran file ini:
 * - Menerapkan Interface Segregation Principle (ISP) agar service yang hanya butuh
 *   operasi hapus massal tidak dipaksa mengimplementasikan kontrak simpan atau muat.
 */
public interface Clearable {
    void clearAll();
    int getItemCount();
}
