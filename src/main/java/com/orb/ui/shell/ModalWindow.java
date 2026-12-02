package com.orb.ui.shell;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.SystemInfo;
import com.orb.ui.components.ModalHeader;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.event.KeyEvent;

/**
 * Anggota 1: jendela modal solid 100% opaque dengan sudut membulat anti-aliased & bayangan
 * native Windows 11 DWM (via FlatLaf FULL_WINDOW_CONTENT) agar sudut bebas gerigi dan
 * font Inter tetap tajam penuh dengan ClearType.
 */
public class ModalWindow extends JDialog {
    private final ModalHeader header;

    public ModalWindow(String iconName, String title, JPanel contentPanel, int width) {
        this(iconName, title, contentPanel, width, false);
    }

    public ModalWindow(String iconName, String title, JPanel contentPanel, int width, boolean modal) {
        super((Frame) null, "", modal);
        boolean dark = ThemeManager.isDarkMode();

        setAlwaysOnTop(true);
        setBackground(OrbTheme.surfaceModal(dark));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        if (SystemInfo.isWindows_11_orLater) {
            // Sudut membulat GPU-antialiased + drop shadow native Windows 11 + ClearType 100% tajam
            getRootPane().putClientProperty(FlatClientProperties.USE_WINDOW_DECORATIONS, true);
            getRootPane().putClientProperty(FlatClientProperties.FULL_WINDOW_CONTENT, true);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_TITLE, false);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_ICON, false);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_CLOSE, false);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_MAXIMIZE, false);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_SHOW_ICONIFFY, false);
            getRootPane().putClientProperty(FlatClientProperties.TITLE_BAR_HEIGHT, 0);
        } else {
            setUndecorated(true);
        }

        JPanel shell = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(OrbTheme.surfaceModal(dark));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        shell.setOpaque(true);
        shell.setBackground(OrbTheme.surfaceModal(dark));
        shell.setBorder(SystemInfo.isWindows_11_orLater
                ? BorderFactory.createEmptyBorder()
                : BorderFactory.createLineBorder(OrbTheme.borderModal(dark), 1));

        this.header = new ModalHeader(iconName, title, dark, this::dispose);
        shell.add(header, BorderLayout.NORTH);
        shell.add(contentPanel, BorderLayout.CENTER);

        setContentPane(shell);

        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        pack();
        hideFlatLafTitlePane();
        int finalH = Math.max(getHeight(), 180);
        setSize(new Dimension(width, finalH));
        setLocationRelativeTo(null);
    }

    /**
     * Memastikan FlatTitlePane bawaan FlatLaf tetap tersembunyi (bahkan setelah hide/show
     * saat Capture) sehingga tidak pernah muncul judul atau tombol X ganda, sambil tetap
     * mempertahankan sudut membulat & bayangan native Windows 11 DWM.
     */
    private void hideFlatLafTitlePane() {
        for (java.awt.Component c : getLayeredPane().getComponents()) {
            if (c.getClass().getSimpleName().contains("TitlePane")) {
                c.setVisible(false);
                c.setPreferredSize(new Dimension(0, 0));
            }
        }
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            hideFlatLafTitlePane();
        }
        super.setVisible(visible);
        if (visible) {
            hideFlatLafTitlePane();
        }
    }

    public ModalHeader getModalHeader() {
        return header;
    }
}
