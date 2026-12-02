package com.orb.features.clipboard.exception;

import com.orb.core.exception.OrbException;

/**
 * Anggota 3 (Modul Clipboard) - File 1 dari 9: ClipboardAccessException.java
 *
 * Peran file ini:
 * Custom checked exception khusus modul Clipboard. Exception ini dipakai ketika
 * clipboard sistem Windows sedang terkunci oleh aplikasi lain atau gagal ditulis ulang
 * saat pengguna menyalin item dari riwayat.
 *
 * Langkah pengerjaan di file ini:
 * File ini sudah selesai dan siap langsung dipakai oleh ClipboardManager dan ClipboardPanel.
 * Baca dua constructor di bawah ini agar tahu cara melemparnya dengan pesan atau cause.
 *
 * Setelah membaca file ini, lanjut buka: model/ClipboardEntry.java
 */
public class ClipboardAccessException extends OrbException {
    public ClipboardAccessException(String message) {
        super(message);
    }

    public ClipboardAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
