package com.orb.features.dropper.model;

import java.nio.file.Path;

/**
 * Anggota 4 (Modul Dropper) - File 6 dari 10: GenericDropperItem.java
 *
 * Peran file ini:
 * Subclass DropperItem untuk jenis file umum di luar gambar dan dokumen (misalnya .zip, .mp3, .exe).
 *
 * Langkah pengerjaan di file ini:
 * File ini sudah selesai sebagai subclass ketiga DropperItem.
 *
 * Setelah mengecek file ini, lanjut buka: service/DropperService.java
 */
public class GenericDropperItem extends DropperItem {
    public GenericDropperItem(String fileName, Path storedPath, long fileSizeBytes) {
        super(fileName, storedPath, fileSizeBytes);
    }

    @Override
    public String getCategoryLabel() {
        return "File";
    }

    @Override
    public String getIconBadge() {
        return "[File]";
    }
}
