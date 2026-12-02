package com.orb.ui.components;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Window;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Anggota 1: helper dialog pemilih file dan folder bawaan Windows 11.
 *
 * Menurunkan alwaysOnTop jendela modal Orb sementara selama dialog native terbuka
 * agar Windows File Explorer selalu muncul di atas modal, lalu memulihkannya di blok finally.
 */
public final class NativeFilePicker {
    private NativeFilePicker() {
    }

    public static List<File> pickFiles(Component parent, String title, boolean multiSelect) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        boolean prevTop = temporarilyLowerTop(owner);
        try {
            FileDialog dialog = createDialog(owner, title, FileDialog.LOAD);
            dialog.setMultipleMode(multiSelect);
            dialog.setVisible(true);
            File[] files = dialog.getFiles();
            dialog.dispose();
            if (files == null || files.length == 0) {
                return Collections.emptyList();
            }
            return Arrays.asList(files);
        } finally {
            restoreTop(owner, prevTop);
        }
    }

    public static File saveFile(Component parent, String title, String suggestedName) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        boolean prevTop = temporarilyLowerTop(owner);
        try {
            FileDialog dialog = createDialog(owner, title, FileDialog.SAVE);
            if (suggestedName != null && !suggestedName.isBlank()) {
                dialog.setFile(suggestedName);
            }
            dialog.setVisible(true);
            String dir = dialog.getDirectory();
            String file = dialog.getFile();
            dialog.dispose();
            if (dir == null || file == null) {
                return null;
            }
            return new File(dir, file);
        } finally {
            restoreTop(owner, prevTop);
        }
    }

    public static File pickFolder(Component parent, String currentPath) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        boolean prevTop = temporarilyLowerTop(owner);
        try {
            String safeInitial = "";
            if (currentPath != null && !currentPath.isBlank()) {
                File dir = new File(currentPath.trim());
                if (dir.isDirectory()) {
                    safeInitial = dir.getAbsolutePath().replace("'", "''");
                }
            }

            // Modern Windows 11 Explorer folder picker yang kompatibel dengan Windows PowerShell 5.1 (.NET Framework)
            String script = "Add-Type -AssemblyName System.Windows.Forms; "
                    + "[System.Windows.Forms.Application]::EnableVisualStyles(); "
                    + "$owner = New-Object System.Windows.Forms.Form; $owner.TopMost = $true; "
                    + "$d = New-Object System.Windows.Forms.OpenFileDialog; "
                    + "$d.Title = 'Select Screenshot Folder'; "
                    + "$d.ValidateNames = $false; "
                    + "$d.CheckFileExists = $false; "
                    + "$d.CheckPathExists = $true; "
                    + "$d.FileName = 'Select Folder'; "
                    + (safeInitial.isEmpty() ? "" : "$d.InitialDirectory = '" + safeInitial + "'; ")
                    + "if ($d.ShowDialog($owner) -eq [System.Windows.Forms.DialogResult]::OK) { "
                    + "  [System.IO.Path]::GetDirectoryName($d.FileName) "
                    + "}; $owner.Dispose()";

            Process proc = new ProcessBuilder("powershell.exe", "-NoProfile", "-STA", "-Command", script)
                    .redirectErrorStream(false)
                    .start();
            String stdout = new String(proc.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            int exit = proc.waitFor();
            if (exit == 0 && !stdout.isEmpty()) {
                File chosen = new File(stdout);
                if (chosen.isDirectory()) {
                    return chosen;
                }
            }
            return null;
        } catch (Exception ex) {
            JFileChooser chooser = new JFileChooser(currentPath);
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(parent) == JFileChooser.APPROVE_OPTION) {
                return chooser.getSelectedFile();
            }
            return null;
        } finally {
            restoreTop(owner, prevTop);
        }
    }

    private static boolean temporarilyLowerTop(Window owner) {
        if (owner == null) {
            return false;
        }
        boolean wasTop = owner.isAlwaysOnTop();
        if (wasTop) {
            owner.setAlwaysOnTop(false);
        }
        return wasTop;
    }

    private static void restoreTop(Window owner, boolean wasTop) {
        if (owner != null) {
            if (wasTop) {
                owner.setAlwaysOnTop(true);
            }
            owner.toFront();
        }
    }

    private static FileDialog createDialog(Window owner, String title, int mode) {
        if (owner instanceof Dialog d) {
            return new FileDialog(d, title, mode);
        }
        if (owner instanceof Frame f) {
            return new FileDialog(f, title, mode);
        }
        return new FileDialog((Frame) null, title, mode);
    }
}
