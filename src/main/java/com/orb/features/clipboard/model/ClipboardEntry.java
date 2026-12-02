package com.orb.features.clipboard.model;

import java.awt.datatransfer.Transferable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Anggota 3 (Modul Clipboard) - File 2 dari 9: ClipboardEntry.java
 *
 * Peran file ini:
 * Abstract class induk untuk setiap item yang tercatat di riwayat clipboard (inheritance
 * dan polymorphism). Baik teks maupun gambar diperlakukan secara seragam oleh
 * ClipboardManager dan ClipboardPanel melalui 4 method abstract di bawah.
 *
 * Langkah pengerjaan di file ini:
 * Kerangka file ini sudah lengkap. Pahami keempat method abstract yang harus dioverride
 * oleh TextClipboardEntry dan ImageClipboardEntry:
 * 1. getTypeLabel(): label singkat jenis item ("Text" atau "Image").
 * 2. getPreviewText(): ringkasan pendek untuk ditampilkan di daftar riwayat.
 * 3. toTransferable(): mengubah isi item agar bisa dimasukkan kembali ke clipboard Windows.
 * 4. matchesQuery(String keyword): menentukan apakah item cocok dengan kata kunci pencarian.
 *
 * Setelah memahami file ini, lanjut buka: model/TextClipboardEntry.java
 */
public abstract class ClipboardEntry {
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final String id;
    private final LocalDateTime copiedAt;
    private boolean pinned;

    protected ClipboardEntry() {
        this.id = UUID.randomUUID().toString();
        this.copiedAt = LocalDateTime.now();
        this.pinned = false;
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getCopiedAt() {
        return copiedAt;
    }

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public abstract String getTypeLabel();

    public abstract String getPreviewText();

    public abstract Transferable toTransferable();

    public abstract boolean matchesQuery(String keyword);

    @Override
    public String toString() {
        String pinMark = pinned ? "[Pin] " : "";
        return pinMark + "[" + getTypeLabel() + "] " + getPreviewText() + " (" + copiedAt.format(TIME_FORMAT) + ")";
    }
}
