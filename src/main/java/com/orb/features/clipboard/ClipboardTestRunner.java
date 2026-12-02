package com.orb.features.clipboard;

import com.orb.features.clipboard.exception.ClipboardAccessException;
import com.orb.features.clipboard.model.ClipboardEntry;
import com.orb.features.clipboard.model.TextClipboardEntry;
import com.orb.features.clipboard.service.ClipboardManager;

/**
 * Anggota 3 (Modul Clipboard) - File 7 dari 9: ClipboardTestRunner.java
 *
 * Peran file ini:
 * Program console kecil untuk mengetes tahap 1 (logika OOP modul Clipboard) secara mandiri
 * tanpa membuka seluruh aplikasi Orb.
 *
 * Cara menjalankan dari terminal di dalam folder Orb:
 *   mvn compile exec:java -Dexec.mainClass="com.orb.features.clipboard.ClipboardTestRunner"
 *
 * Yang dianggap lulus pada tahap 1:
 * - Saat maxHistory = 3 dan ditambahkan 4 item, total history tetap 3 dan item paling lama terbuang.
 * - Pencarian kata "Java" menemukan 1 item yang cocok.
 * - Salin ulang ke clipboard sistem berjalan tanpa error.
 *
 * Setelah tes ini lulus semua, lanjut buka tahap 2: ui/ClipboardPanel.java
 */
public class ClipboardTestRunner {
    public static void main(String[] args) {
        System.out.println("Menjalankan tes mandiri modul Clipboard...");
        ClipboardManager manager = new ClipboardManager(3);

        try {
            manager.addEntry(new TextClipboardEntry("Item pertama yang akan terbuang"));
            manager.addEntry(new TextClipboardEntry("Belajar Polymorphism di Java"));
            manager.addEntry(new TextClipboardEntry("Proyek UAS Orb"));
            manager.addEntry(new TextClipboardEntry("Item terbaru paling atas"));

            System.out.println("Jumlah riwayat (harus 3): " + manager.getItemCount());
            for (ClipboardEntry entry : manager.getHistory()) {
                System.out.println(" - " + entry);
            }

            System.out.println("Hasil pencarian kata 'Java' (harus 1): " + manager.search("Java").size());

            ClipboardEntry first = manager.getHistory().get(0);
            manager.copyBackToSystem(first);
            System.out.println("Berhasil menyalin ulang ke clipboard sistem.");
        } catch (ClipboardAccessException ex) {
            System.err.println("ClipboardAccessException tertangkap: " + ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            System.out.println("Masih ada bagian yang belum diisi: " + ex.getMessage());
        }
    }
}
