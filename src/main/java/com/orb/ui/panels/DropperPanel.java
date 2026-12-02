package com.orb.ui.panels;

import com.orb.core.exception.OrbException;
import com.orb.core.settings.AppSettings;
import com.orb.core.utils.FileDropHelper;
import com.orb.core.utils.NotificationHelper;
import com.orb.features.dropper.model.DropperItem;
import com.orb.features.dropper.service.DropperService;
import com.orb.ui.components.CustomScrollPane;
import com.orb.ui.components.ItemActionMenu;
import com.orb.ui.components.NativeFilePicker;
import com.orb.ui.components.TileCard;
import com.orb.ui.components.UIKit;
import com.orb.ui.shell.QuickPreviewDialog;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;

/**
 * Anggota 1: panel Dropper solid (Empty state dengan Browse, Drag Over state, dan Filled
 * state memakai grid tile kotak 3 kolom + menu titik 3 eye/copy/download/trash).
 *
 * Seluruh logika penyimpanan & validasi dipanggil lewat DropperService (Anggota 4).
 */
public class DropperPanel extends JPanel {
    private final DropperService service;
    private final AppSettings settings;
    private final boolean dark;
    private final JPanel container;

    public DropperPanel(DropperService service, AppSettings settings) {
        this.service = service;
        this.settings = settings;
        this.dark = ThemeManager.isDarkMode();

        setOpaque(false);
        setLayout(new BorderLayout());

        this.container = new JPanel(new BorderLayout());
        this.container.setOpaque(false);
        add(container, BorderLayout.CENTER);

        FileDropHelper.enableFileDrop(this, this::handleFilesAdded);
        rebuildView();
    }

    private void rebuildView() {
        container.removeAll();
        List<DropperItem> items = service.getItems();
        if (items.isEmpty()) {
            container.add(buildEmptyView(), BorderLayout.CENTER);
        } else {
            container.add(buildFilledView(items), BorderLayout.CENTER);
        }
        container.revalidate();
        container.repaint();
    }

    private JPanel buildEmptyView() {
        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel dropzone = new UIKit.RoundedPanel(
                OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        dropzone.setDashedBorder(true);
        dropzone.setLayout(new BoxLayout(dropzone, BoxLayout.Y_AXIS));
        dropzone.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        dropzone.setPreferredSize(new Dimension(328, 284));

        JLabel icon = new JLabel(UIKit.icon("inbox", 28, OrbTheme.textMuted(dark)));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = UIKit.createSectionLabel("Drop files here", dark);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        int maxFiles = settings != null ? settings.getDropperMaxFiles() : service.getMaxItems();
        int maxMb = settings != null ? settings.getDropperMaxSizeMb() : 5;
        JLabel sub = UIKit.createMutedLabel("Up to " + maxFiles + " files, " + maxMb + " MB each", dark);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton browseBtn = UIKit.createSecondaryButton("Browse", dark);
        browseBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        browseBtn.addActionListener(e -> chooseFiles());

        dropzone.add(Box.createVerticalGlue());
        dropzone.add(icon);
        dropzone.add(Box.createVerticalStrut(10));
        dropzone.add(title);
        dropzone.add(Box.createVerticalStrut(4));
        dropzone.add(sub);
        dropzone.add(Box.createVerticalStrut(14));
        dropzone.add(browseBtn);
        dropzone.add(Box.createVerticalGlue());

        body.add(dropzone, BorderLayout.CENTER);
        return body;
    }

    private JPanel buildFilledView(List<DropperItem> items) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        // Compact drop bar
        UIKit.RoundedPanel miniDrop = new UIKit.RoundedPanel(
                OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        miniDrop.setDashedBorder(true);
        miniDrop.setLayout(new BorderLayout(8, 0));
        miniDrop.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 8));
        miniDrop.setAlignmentX(Component.LEFT_ALIGNMENT);
        miniDrop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel dropHint = UIKit.createMutedLabel("Drop more files here", dark);
        JButton addBtn = UIKit.createSecondaryButton("Add", dark);
        addBtn.addActionListener(e -> chooseFiles());

        miniDrop.add(dropHint, BorderLayout.WEST);
        miniDrop.add(addBtn, BorderLayout.EAST);

        body.add(miniDrop);
        body.add(Box.createVerticalStrut(OrbTheme.SPACE_MD));

        // 3-column square tile grid (persis Clipboard)
        int rows = (int) Math.ceil(items.size() / 3.0);
        for (int r = 0; r < rows; r++) {
            JPanel rowPanel = new JPanel(new GridLayout(1, 3, OrbTheme.SPACE_SM, 0));
            rowPanel.setOpaque(false);
            rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

            for (int c = 0; c < 3; c++) {
                int idx = r * 3 + c;
                if (idx < items.size()) {
                    DropperItem item = items.get(idx);
                    rowPanel.add(createItemTile(item));
                } else {
                    JPanel spacer = new JPanel();
                    spacer.setOpaque(false);
                    rowPanel.add(spacer);
                }
            }
            body.add(rowPanel);
            if (r < rows - 1) {
                body.add(Box.createVerticalStrut(OrbTheme.SPACE_SM));
            }
        }

        CustomScrollPane scrollPane = new CustomScrollPane(body, dark);
        scrollPane.setPreferredSize(new Dimension(360, 260));
        wrapper.add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(OrbTheme.divider(dark));
                g.drawLine(0, 0, getWidth(), 0);
            }
        };
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_MD, OrbTheme.SPACE_LG, OrbTheme.SPACE_MD, OrbTheme.SPACE_LG));

        int remaining = Math.max(0, service.getMaxItems() - items.size());
        String slotText = remaining == 1 ? "1 slot remaining" : remaining + " slots remaining";
        JLabel statusLbl = UIKit.createMutedLabel(slotText, dark);

        JButton clearBtn = UIKit.createGhostButton("Clear", dark);
        clearBtn.addActionListener(e -> {
            service.clearAll();
            rebuildView();
            NotificationHelper.showInfo(this, "Dropper Cleared", "All stored files removed");
        });

        footer.add(statusLbl, BorderLayout.WEST);
        footer.add(clearBtn, BorderLayout.EAST);
        wrapper.add(footer, BorderLayout.SOUTH);

        return wrapper;
    }

    private TileCard createItemTile(DropperItem item) {
        String iconName = iconForItem(item);
        return new TileCard(
                iconName,
                item.getFileName(),
                dark,
                () -> QuickPreviewDialog.showFile(item.getStoredPath(), () -> exportItemWithDialog(item)),
                anchor -> ItemActionMenu.showAt(anchor, dark, List.of(
                        new ItemActionMenu.ActionSpec("eye", "Preview", false, false,
                                () -> QuickPreviewDialog.showFile(item.getStoredPath(), () -> exportItemWithDialog(item))),
                        new ItemActionMenu.ActionSpec("copy", "Copy", false, false,
                                () -> handleCopyItem(item)),
                        new ItemActionMenu.ActionSpec("download", "Save", false, false,
                                () -> exportItemWithDialog(item)),
                        new ItemActionMenu.ActionSpec("trash", "Remove", false, true,
                                () -> handleRemoveItem(item))
                ))
        );
    }

    private void chooseFiles() {
        List<File> files = NativeFilePicker.pickFiles(this, "Select Files", true);
        if (!files.isEmpty()) {
            handleFilesAdded(files);
        }
    }

    private void handleFilesAdded(List<File> files) {
        int added = 0;
        for (File f : files) {
            try {
                service.addFile(f);
                added++;
            } catch (OrbException ex) {
                NotificationHelper.showError(this, "Cannot Add File", ex.getMessage());
            } catch (UnsupportedOperationException ex) {
                NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
                return;
            }
        }
        if (added > 0) {
            rebuildView();
            NotificationHelper.showSuccess(this, "Added to Dropper", added + (added == 1 ? " file stored" : " files stored"));
        }
    }

    private void handleCopyItem(DropperItem item) {
        try {
            service.copyItemToClipboard(item.getId());
            NotificationHelper.showInfo(this, "Copied to Clipboard", item.getFileName());
        } catch (OrbException ex) {
            NotificationHelper.showError(this, "Copy Failed", ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
        }
    }

    private void exportItemWithDialog(DropperItem item) {
        File target = NativeFilePicker.saveFile(this, "Save Copy", item.getFileName());
        if (target != null) {
            try {
                service.exportItem(item.getId(), target.toPath());
                NotificationHelper.showSuccess(this, "File Saved", target.getName());
            } catch (OrbException ex) {
                NotificationHelper.showError(this, "Save Failed", ex.getMessage());
            } catch (UnsupportedOperationException ex) {
                NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
            }
        }
    }

    private void handleRemoveItem(DropperItem item) {
        try {
            service.removeItem(item.getId());
            rebuildView();
            NotificationHelper.showInfo(this, "Removed", item.getFileName());
        } catch (OrbException ex) {
            NotificationHelper.showError(this, "Remove Failed", ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
        }
    }

    private String iconForItem(DropperItem item) {
        String name = item.getFileName().toLowerCase();
        if (name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".gif") || name.endsWith(".webp")) {
            return "file-image";
        }
        if (name.endsWith(".zip") || name.endsWith(".rar") || name.endsWith(".7z") || name.endsWith(".tar")) {
            return "file-archive";
        }
        return "file-text";
    }
}
