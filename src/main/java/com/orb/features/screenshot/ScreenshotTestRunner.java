package com.orb.features.screenshot;

import com.orb.features.screenshot.exception.CaptureFailedException;
import com.orb.features.screenshot.model.ScreenshotRecord;
import com.orb.features.screenshot.service.FullscreenCapture;
import com.orb.features.screenshot.service.RegionCapture;
import com.orb.features.screenshot.service.ScreenshotService;

import java.awt.Rectangle;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Anggota 2 (Modul Screenshot) - File 7 dari 9: ScreenshotTestRunner.java
 *
 * Peran file ini:
 * Program console kecil untuk mengetes tahap 1 (logika OOP modul Screenshot) secara mandiri
 * tanpa harus membuka seluruh aplikasi Orb.
 *
 * Cara menjalankan dari terminal di dalam folder Orb:
 *   mvn compile exec:java -Dexec.mainClass="com.orb.features.screenshot.ScreenshotTestRunner"
 *
 * Yang dianggap lulus pada tahap 1:
 * - FullscreenCapture berhasil menangkap layar dan mencetak resolusi (misal 1920 x 1080).
 * - RegionCapture dengan area preset (100, 100, 300, 200) berhasil menangkap sebagian layar.
 * - File PNG benar-benar tercipta di folder temp dan jumlah riwayat bertambah menjadi 2.
 *
 * Setelah tes ini lulus semua, lanjut buka tahap 2: ui/ScreenshotPanel.java
 */
public class ScreenshotTestRunner {
    public static void main(String[] args) {
        System.out.println("Menjalankan tes mandiri modul Screenshot...");
        ScreenshotService service = new ScreenshotService();

        try {
            ScreenshotRecord full = service.executeCapture(new FullscreenCapture());
            System.out.println("Fullscreen berhasil, resolusi: " + full.getResolutionLabel());

            ScreenshotRecord region = service.executeCapture(new RegionCapture(new Rectangle(100, 100, 300, 200)));
            System.out.println("Region snip berhasil, resolusi: " + region.getResolutionLabel());

            Path outDir = Paths.get(System.getProperty("java.io.tmpdir"), "orb-screenshot-test");
            Path saved = service.saveToFile(full, outDir);
            System.out.println("File PNG tersimpan di: " + saved);
            System.out.println("Total riwayat sesi (harus 2): " + service.getHistory().size());
        } catch (CaptureFailedException ex) {
            System.err.println("CaptureFailedException tertangkap: " + ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            System.out.println("Masih ada bagian yang belum diisi: " + ex.getMessage());
        }
    }
}
