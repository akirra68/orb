package com.orb.ui.shell;

import com.orb.ui.components.CustomScrollPane;
import com.orb.ui.components.UIKit;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/**
 * Anggota 1: modal Quick Preview bersama (dipicu ikon mata di Clipboard maupun Dropper)
 * untuk preview Image, Text/Code, dan fallback External File (Open di aplikasi bawaan Windows).
 */
public final class QuickPreviewDialog {
    private static final int MODAL_WIDTH = 396;
    private static final Set<String> IMAGE_EXT = Set.of("png", "jpg", "jpeg", "gif", "bmp", "webp");
    private static final Set<String> TEXT_EXT = Set.of("txt", "md", "java", "json", "xml", "csv", "log", "yml", "yaml", "properties", "html", "css", "js");

    private QuickPreviewDialog() {
    }

    public static void showImage(String title, BufferedImage image, Runnable onSave) {
        boolean dark = ThemeManager.isDarkMode();
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel card = new UIKit.RoundedPanel(OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(364, 176));

        if (image != null) {
            Image scaled = scaleToFit(image, 344, 156);
            JLabel imgLbl = new JLabel(new ImageIcon(scaled));
            imgLbl.setHorizontalAlignment(JLabel.CENTER);
            card.add(imgLbl, BorderLayout.CENTER);
        } else {
            JLabel empty = UIKit.createMutedLabel("Image preview unavailable", dark);
            empty.setHorizontalAlignment(JLabel.CENTER);
            card.add(empty, BorderLayout.CENTER);
        }
        body.add(card, BorderLayout.CENTER);

        JButton copyBtn = UIKit.createSecondaryButton("Copy", dark);
        copyBtn.addActionListener(e -> {
            if (image != null) {
                copyImageToSystem(image);
                ToastManager.show(ToastManager.Type.INFO, "Copied to Clipboard", "Image is ready to paste");
            }
        });

        JButton saveBtn = UIKit.createPrimaryButton("Save", dark);
        saveBtn.addActionListener(e -> {
            if (onSave != null) {
                onSave.run();
            }
        });

        JPanel wrapper = wrapWithFooter(body, copyBtn, saveBtn, dark);
        ModalWindow dialog = new ModalWindow("eye", title, wrapper, MODAL_WIDTH);
        dialog.setVisible(true);
    }

    public static void showFile(Path filePath, Runnable onSaveCopy) {
        if (filePath == null || !Files.exists(filePath)) {
            ToastManager.show(ToastManager.Type.ERROR, "File Not Found", "Stored file is no longer available");
            return;
        }
        String fileName = filePath.getFileName().toString();
        String ext = extensionOf(fileName);

        if (IMAGE_EXT.contains(ext)) {
            try {
                BufferedImage img = javax.imageio.ImageIO.read(filePath.toFile());
                showImage(fileName, img, onSaveCopy);
                return;
            } catch (IOException ignored) {
                // Fallback ke external file view jika gambar gagal didecode
            }
        }

        if (TEXT_EXT.contains(ext)) {
            try {
                String content = Files.readString(filePath, StandardCharsets.UTF_8);
                showTextPreview(fileName, content, filePath);
                return;
            } catch (IOException ignored) {
                // Fallback ke external file view
            }
        }

        showExternalFallback(filePath, onSaveCopy);
    }

    private static void showTextPreview(String title, String content, Path filePath) {
        boolean dark = ThemeManager.isDarkMode();
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel card = new UIKit.RoundedPanel(OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 6));
        card.setPreferredSize(new Dimension(364, 176));

        JTextArea area = new JTextArea(content);
        area.setEditable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UIKit.monoFont());
        area.setForeground(OrbTheme.textPrimary(dark));
        area.setCaretPosition(0);

        card.add(new CustomScrollPane(area, dark), BorderLayout.CENTER);
        body.add(card, BorderLayout.CENTER);

        JButton copyBtn = UIKit.createSecondaryButton("Copy", dark);
        copyBtn.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(content), null);
            ToastManager.show(ToastManager.Type.INFO, "Copied to Clipboard", "Text is ready to paste");
        });

        JButton openBtn = UIKit.createPrimaryButton("Open", dark);
        openBtn.addActionListener(e -> openExternal(filePath));

        JPanel wrapper = wrapWithFooter(body, copyBtn, openBtn, dark);
        ModalWindow dialog = new ModalWindow("eye", title, wrapper, MODAL_WIDTH);
        dialog.setVisible(true);
    }

    private static void showExternalFallback(Path filePath, Runnable onSaveCopy) {
        boolean dark = ThemeManager.isDarkMode();
        String fileName = filePath.getFileName().toString();
        String sizeText = formatSize(filePath.toFile());

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel card = new UIKit.RoundedPanel(OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        card.setPreferredSize(new Dimension(364, 176));

        JLabel iconLbl = new JLabel(UIKit.icon(iconForExt(extensionOf(fileName)), 32, OrbTheme.textPrimary(dark)));
        iconLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel metaLbl = UIKit.createSectionLabel(sizeText + "  |  Stored copy", dark);
        metaLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descLbl = UIKit.createMutedLabel("Inline preview is unavailable. Open with default app.", dark);
        descLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalGlue());
        card.add(iconLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(metaLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(descLbl);
        card.add(Box.createVerticalGlue());

        body.add(card, BorderLayout.CENTER);

        JButton saveBtn = UIKit.createSecondaryButton("Save", dark);
        saveBtn.addActionListener(e -> {
            if (onSaveCopy != null) {
                onSaveCopy.run();
            }
        });

        JButton openBtn = UIKit.createPrimaryButton("Open", dark);
        openBtn.addActionListener(e -> openExternal(filePath));

        JPanel wrapper = wrapWithFooter(body, saveBtn, openBtn, dark);
        ModalWindow dialog = new ModalWindow("eye", fileName, wrapper, MODAL_WIDTH);
        dialog.setVisible(true);
    }

    private static JPanel wrapWithFooter(JPanel body, JButton leftBtn, JButton rightBtn, boolean dark) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(OrbTheme.divider(dark));
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(OrbTheme.SPACE_MD, OrbTheme.SPACE_LG, OrbTheme.SPACE_MD, OrbTheme.SPACE_LG));
        footer.add(leftBtn, BorderLayout.WEST);
        footer.add(rightBtn, BorderLayout.EAST);

        wrapper.add(footer, BorderLayout.SOUTH);
        return wrapper;
    }

    private static void openExternal(Path filePath) {
        if (filePath == null || !Desktop.isDesktopSupported()) {
            ToastManager.show(ToastManager.Type.ERROR, "Unable to Open", "Desktop file launch is unavailable");
            return;
        }
        try {
            Desktop.getDesktop().open(filePath.toFile());
        } catch (IOException ex) {
            ToastManager.show(ToastManager.Type.ERROR, "Open Failed", ex.getMessage());
        }
    }

    private static void copyImageToSystem(BufferedImage image) {
        Transferable t = new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{DataFlavor.imageFlavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor flavor) {
                return DataFlavor.imageFlavor.equals(flavor);
            }

            @Override
            public Object getTransferData(DataFlavor flavor) {
                return image;
            }
        };
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(t, null);
    }

    private static Image scaleToFit(BufferedImage src, int maxW, int maxH) {
        double scale = Math.min((double) maxW / src.getWidth(), (double) maxH / src.getHeight());
        scale = Math.min(1.0, scale);
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
        return src.getScaledInstance(w, h, Image.SCALE_SMOOTH);
    }

    private static String extensionOf(String name) {
        int idx = name.lastIndexOf('.');
        return idx >= 0 ? name.substring(idx + 1).toLowerCase() : "";
    }

    private static String iconForExt(String ext) {
        if (IMAGE_EXT.contains(ext)) {
            return "file-image";
        }
        if ("zip".equals(ext) || "rar".equals(ext) || "7z".equals(ext)) {
            return "file-archive";
        }
        return "file-text";
    }

    private static String formatSize(File file) {
        long bytes = file.length();
        if (bytes < 1024) {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024) {
            return String.format("%.1f KB", bytes / 1024.0);
        }
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
}
