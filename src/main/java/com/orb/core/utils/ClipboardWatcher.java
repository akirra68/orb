package com.orb.core.utils;

import javax.swing.Timer;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Anggota 1: utilitas pemantau clipboard sistem secara berkala di latar belakang.
 *
 * Peran file ini:
 * - Memeriksa isi clipboard Windows memakai Swing Timer agar aman pada thread UI.
 * - Mengirimkan teks atau gambar baru ke callback yang diberikan saat isi clipboard berubah.
 */
public class ClipboardWatcher {
    private final Timer timer;
    private final Consumer<String> onTextCopied;
    private final Consumer<Image> onImageCopied;

    private String lastText;
    private Image lastImage;

    public ClipboardWatcher(int intervalMs, Consumer<String> onTextCopied, Consumer<Image> onImageCopied) {
        this.onTextCopied = onTextCopied;
        this.onImageCopied = onImageCopied;
        this.timer = new Timer(Math.max(300, intervalMs), e -> pollClipboard());
    }

    public void start() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void stop() {
        if (timer.isRunning()) {
            timer.stop();
        }
    }

    private void pollClipboard() {
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            Transferable contents = clipboard.getContents(null);
            if (contents == null) {
                return;
            }

            if (contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                String text = (String) contents.getTransferData(DataFlavor.stringFlavor);
                if (text != null && !text.isBlank() && !Objects.equals(text, lastText)) {
                    lastText = text;
                    if (onTextCopied != null) {
                        onTextCopied.accept(text);
                    }
                }
            } else if (contents.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                Image image = (Image) contents.getTransferData(DataFlavor.imageFlavor);
                if (image != null && image != lastImage) {
                    lastImage = image;
                    if (onImageCopied != null) {
                        onImageCopied.accept(image);
                    }
                }
            }
        } catch (Exception ignored) {
            // Clipboard Windows kadang terkunci sesaat oleh aplikasi lain; dilewati sampai interval berikutnya.
        }
    }
}
