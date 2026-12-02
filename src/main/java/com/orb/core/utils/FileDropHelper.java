package com.orb.core.utils;

import javax.swing.JComponent;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.DnDConstants;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetAdapter;
import java.awt.dnd.DropTargetDropEvent;
import java.io.File;
import java.util.List;
import java.util.function.Consumer;

/**
 * Anggota 1: utilitas drag-and-drop file dari Windows File Explorer ke komponen Swing.
 *
 * Peran file ini:
 * - Membungkus DropTarget AWT agar komponen panel dapat menerima daftar file yang
 *   dijatuhkan pengguna cukup dengan satu panggilan enableFileDrop(...).
 */
public final class FileDropHelper {
    private FileDropHelper() {
    }

    @SuppressWarnings("unchecked")
    public static void enableFileDrop(JComponent target, Consumer<List<File>> onFilesDropped) {
        if (target == null || onFilesDropped == null) {
            throw new IllegalArgumentException("Komponen target dan callback tidak boleh null.");
        }

        new DropTarget(target, new DropTargetAdapter() {
            @Override
            public void drop(DropTargetDropEvent event) {
                try {
                    if (!event.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        event.rejectDrop();
                        return;
                    }
                    event.acceptDrop(DnDConstants.ACTION_COPY);
                    Object transferData = event.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (transferData instanceof List<?> rawList) {
                        List<File> files = (List<File>) rawList;
                        onFilesDropped.accept(files);
                    }
                    event.dropComplete(true);
                } catch (Exception ex) {
                    event.dropComplete(false);
                }
            }
        });
    }
}
