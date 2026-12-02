package com.orb.core.exception;

/**
 * Anggota 1: custom exception ketika pembacaan atau penulisan file settings.json gagal.
 *
 * Peran file ini:
 * - Membungkus IOException dan JsonSyntaxException dari SettingsService agar layer UI
 *   dapat menampilkan pesan kesalahan yang jelas kepada pengguna.
 */
public class SettingsStorageException extends OrbException {
    public SettingsStorageException(String message) {
        super(message);
    }

    public SettingsStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
