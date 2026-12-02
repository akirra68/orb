package com.orb.core.exception;

/**
 * Anggota 1: parent class untuk seluruh custom checked exception di aplikasi Orb.
 *
 * Peran file ini:
 * - Menjadi induk hierarki exception sehingga setiap kesalahan proses utama dapat
 *   ditangkap secara terstruktur oleh layer service maupun UI.
 */
public class OrbException extends Exception {
    public OrbException(String message) {
        super(message);
    }

    public OrbException(String message, Throwable cause) {
        super(message, cause);
    }
}
