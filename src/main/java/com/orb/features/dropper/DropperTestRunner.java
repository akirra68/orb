package com.orb.features.dropper;

import com.orb.core.exception.OrbException;
import com.orb.features.dropper.exception.DropperLimitExceededException;
import com.orb.features.dropper.exception.FileTooLargeException;
import com.orb.features.dropper.model.DropperItem;
import com.orb.features.dropper.service.DropperService;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Anggota 4 (Modul Dropper) - File 8 dari 10: DropperTestRunner.java
 *
 * Peran file ini:
 * Program console kecil untuk mengetes tahap 1 (logika OOP modul Dropper) secara mandiri
 * tanpa membuka seluruh aplikasi Orb.
 *
 * Cara menjalankan dari terminal di dalam folder Orb:
 *   mvn compile exec:java -Dexec.mainClass="com.orb.features.dropper.DropperTestRunner"
 *
 * Yang dianggap lulus pada tahap 1:
 * - File catatan (.txt) berhasil masuk sebagai DocumentDropperItem dengan badge [Doc].
 * - File besar (2 KB saat batas tes 1 KB) memicu FileTooLargeException dan tertangkap rapi.
 * - Penambahan file ke-3 saat batas tes 2 file memicu DropperLimitExceededException.
 *
 * Setelah tes ini lulus semua, lanjut buka tahap 2: ui/DropperPanel.java
 */
public class DropperTestRunner {
    public static void main(String[] args) throws Exception {
        System.out.println("Menjalankan tes mandiri modul Dropper...");
        Path tempStorage = Files.createTempDirectory("orb-dropper-test");
        DropperService service = new DropperService(tempStorage, 2, 1024);

        Path smallTxt = Files.createTempFile("catatan", ".txt");
        Files.writeString(smallTxt, "Halo Dropper!");

        Path smallPng = Files.createTempFile("gambar", ".png");
        Files.write(smallPng, new byte[128]);

        Path extraZip = Files.createTempFile("arsip", ".zip");
        Files.write(extraZip, new byte[128]);

        Path bigZip = Files.createTempFile("besar", ".zip");
        Files.write(bigZip, new byte[2048]);

        try {
            DropperItem docItem = service.addFile(smallTxt.toFile());
            System.out.println("Item 1 berhasil masuk: " + docItem);

            try {
                service.addFile(bigZip.toFile());
                System.err.println("Seharusnya melempar FileTooLargeException.");
            } catch (FileTooLargeException ex) {
                System.out.println("Tes FileTooLargeException lulus: " + ex.getMessage());
            }

            DropperItem imgItem = service.addFile(smallPng.toFile());
            System.out.println("Item 2 berhasil masuk: " + imgItem);

            try {
                service.addFile(extraZip.toFile());
                System.err.println("Seharusnya melempar DropperLimitExceededException.");
            } catch (DropperLimitExceededException ex) {
                System.out.println("Tes DropperLimitExceededException lulus: " + ex.getMessage());
            }
        } catch (OrbException ex) {
            System.err.println("OrbException tertangkap: " + ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            System.out.println("Masih ada bagian yang belum diisi: " + ex.getMessage());
        } finally {
            service.clearAll();
            Files.deleteIfExists(smallTxt);
            Files.deleteIfExists(smallPng);
            Files.deleteIfExists(extraZip);
            Files.deleteIfExists(bigZip);
            Files.deleteIfExists(tempStorage);
        }
    }
}
