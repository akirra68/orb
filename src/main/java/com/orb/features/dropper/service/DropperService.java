package com.orb.features.dropper.service;

import com.orb.core.contracts.Clearable;
import com.orb.core.contracts.Persistable;
import com.orb.core.exception.OrbException;
import com.orb.core.settings.SettingsService;
import com.orb.features.dropper.exception.DropperLimitExceededException;
import com.orb.features.dropper.exception.FileTooLargeException;
import com.orb.features.dropper.model.DocumentDropperItem;
import com.orb.features.dropper.model.DropperItem;
import com.orb.features.dropper.model.GenericDropperItem;
import com.orb.features.dropper.model.ImageDropperItem;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Anggota 4 (Modul Dropper) - File 7 dari 10: DropperService.java
 *
 * Peran file ini:
 * Service utama yang menampung seluruh logika bisnis Dropper (SRP) sekaligus
 * mengimplementasikan dua interface: Clearable dan Persistable (ISP).
 * Semua import untuk salin file, hapus file, buka file Windows (Desktop), dan baca
 * folder (Files, Stream) sudah disiapkan lengkap di atas.
 *
 * Langkah pengerjaan di file ini:
 * 1. addFile(File sourceFile):
 *    - Validasi: jika sourceFile == null, !sourceFile.exists(), atau !sourceFile.isFile(),
 *      lempar new OrbException("File tidak valid atau bukan file biasa.").
 *    - Cek kapasitas: jika items.size() >= maxItems, lempar new DropperLimitExceededException(maxItems).
 *    - Cek ukuran: jika sourceFile.length() > maxFileSizeBytes, lempar new FileTooLargeException(...).
 *    - Buat folder storageFolder dengan Files.createDirectories(storageFolder).
 *    - Tentukan targetPath = storageFolder.resolve(sourceFile.getName()), lalu salin dengan
 *      Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING).
 *    - Buat objek subclass lewat createDropperItem(sourceFile.getName(), targetPath, sourceFile.length()).
 *    - Tambahkan ke list items, panggil save(), lalu kembalikan objek DropperItem tersebut.
 *    - Tangkap IOException lalu bungkus menjadi OrbException.
 * 2. openItem(String id):
 *    - Cari item memakai helper findById(id). Jika tidak ketemu, lempar OrbException.
 *    - Buka file dengan aplikasi bawaan Windows memakai Desktop.getDesktop().open(item.getStoredPath().toFile()).
 *    - Tangkap IOException lalu bungkus menjadi OrbException.
 * 3. exportItem(String id, Path destinationFile):
 *    - Cari item berdasarkan id dan validasi destinationFile != null.
 *    - Salin file dari item.getStoredPath() ke destinationFile memakai Files.copy(..., REPLACE_EXISTING).
 *    - Tangkap IOException lalu bungkus menjadi OrbException.
 * 4. removeItem(String id):
 *    - Cari item berdasarkan id. Jika ada, hapus file fisiknya memakai Files.deleteIfExists(item.getStoredPath()),
 *      lalu hapus dari list items dan kembalikan true.
 * 5. clearAll():
 *    - Hapus setiap file fisik milik item di items dengan Files.deleteIfExists(...), lalu panggil items.clear().
 * 6. load():
 *    - Jika Files.exists(storageFolder), baca seluruh file biasa di dalamnya memakai
 *      try (Stream<Path> stream = Files.list(storageFolder)) lalu masukkan ke items memakai
 *      createDropperItem(...) sampai batas maxItems agar isi keranjang tetap ada setelah restart.
 *
 * Setelah file ini selesai, lanjut buka dan jalankan: DropperTestRunner.java
 */
public class DropperService implements Clearable, Persistable {
    private static final Set<String> IMAGE_EXTENSIONS = new HashSet<>(Set.of("png", "jpg", "jpeg", "gif", "webp"));
    private static final Set<String> DOC_EXTENSIONS = new HashSet<>(Set.of("pdf", "doc", "docx", "txt", "xlsx", "pptx"));

    private final List<DropperItem> items = new ArrayList<>();
    private final Path storageFolder;
    private final int maxItems;
    private final long maxFileSizeBytes;

    public DropperService(int maxItems, long maxFileSizeBytes) {
        this(SettingsService.getAppDataDirectory().resolve("dropper"), maxItems, maxFileSizeBytes);
    }

    public DropperService(Path storageFolder, int maxItems, long maxFileSizeBytes) {
        if (maxItems < 1) {
            throw new IllegalArgumentException("Kapasitas maksimal Dropper minimal 1 file.");
        }
        if (maxFileSizeBytes < 1) {
            throw new IllegalArgumentException("Batas ukuran file Dropper harus lebih dari 0 byte.");
        }
        this.storageFolder = storageFolder;
        this.maxItems = maxItems;
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    public DropperItem addFile(File sourceFile) throws OrbException {
        // todo: validasi file, cek kapasitas & ukuran, salin ke storageFolder, buat DropperItem, lalu simpan ke list.
        throw new UnsupportedOperationException("Belum diimplementasikan: DropperService.addFile()");
    }

    protected DropperItem createDropperItem(String fileName, Path storedPath, long sizeBytes) {
        String ext = extractExtension(fileName);
        if (IMAGE_EXTENSIONS.contains(ext)) {
            return new ImageDropperItem(fileName, storedPath, sizeBytes);
        }
        if (DOC_EXTENSIONS.contains(ext)) {
            return new DocumentDropperItem(fileName, storedPath, sizeBytes);
        }
        return new GenericDropperItem(fileName, storedPath, sizeBytes);
    }

    public void openItem(String id) throws OrbException {
        // todo: cari item via findById(id), lalu buka memakai Desktop.getDesktop().open(...).
        throw new UnsupportedOperationException("Belum diimplementasikan: DropperService.openItem()");
    }

    public void copyItemToClipboard(String id) throws OrbException {
        // todo: cari item via findById(id), lalu salin file ke system clipboard memakai DataFlavor.javaFileListFlavor.
        throw new UnsupportedOperationException("Belum diimplementasikan: DropperService.copyItemToClipboard()");
    }

    public void exportItem(String id, Path destinationFile) throws OrbException {
        // todo: cari item via findById(id), lalu salin dari storedPath ke destinationFile.
        throw new UnsupportedOperationException("Belum diimplementasikan: DropperService.exportItem()");
    }

    public boolean removeItem(String id) throws OrbException {
        // todo: cari item via findById(id), hapus file fisik di storageFolder, lalu hapus dari list items.
        throw new UnsupportedOperationException("Belum diimplementasikan: DropperService.removeItem()");
    }

    public List<DropperItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public int getMaxItems() {
        return maxItems;
    }

    @Override
    public void clearAll() {
        // todo: hapus seluruh file fisik milik item di storageFolder, lalu kosongkan list items.
        items.clear();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public void save() throws OrbException {
        // File sudah tersalin langsung di storageFolder sehingga load() cukup membaca folder tersebut.
    }

    @Override
    public void load() throws OrbException {
        // todo: jika storageFolder ada, baca daftar file dengan Files.list(storageFolder) dan masukkan ke items.
    }

    protected Optional<DropperItem> findById(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        for (DropperItem item : items) {
            if (item.getId().equals(id)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    private String extractExtension(String fileName) {
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(dot + 1).toLowerCase();
    }
}
