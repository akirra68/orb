package com.orb.ui.shell;

import com.orb.ui.components.UIKit;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.geom.RoundRectangle2D;

/**
 * Anggota 1: notifikasi toast solid opaque 304x56 (ikon kiri & tombol X kanan top-aligned,
 * font ClearType tajam, warna sinyal hanya di ikon).
 */
public final class ToastManager {
    public enum Type {
        SUCCESS,
        WARNING,
        ERROR,
        INFO
    }

    private static final int AUTO_DISMISS_MS = 3200;
    private static JWindow activeToast;

    private ToastManager() {
    }

    public static void show(Type type, String title, String message) {
        Runnable task = () -> displayOnEdt(type, title, message);
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }

    private static void displayOnEdt(Type type, String title, String message) {
        if (activeToast != null) {
            activeToast.dispose();
            activeToast = null;
        }

        boolean dark = ThemeManager.isDarkMode();
        JWindow toast = new JWindow();
        toast.setAlwaysOnTop(true);
        toast.setBackground(OrbTheme.surfaceModal(dark));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(OrbTheme.surfaceModal(dark));
                g.fillRect(0, 0, getWidth(), getHeight());
            }

            @Override
            protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(OrbTheme.borderModal(dark));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, OrbTheme.RADIUS_MD * 2f, OrbTheme.RADIUS_MD * 2f));
                g2.dispose();
            }
        };
        root.setOpaque(true);
        root.setBackground(OrbTheme.surfaceModal(dark));
        root.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 8));

        // Ikon sinyal rata atas (top-aligned)
        JPanel iconWrap = new JPanel(new BorderLayout());
        iconWrap.setOpaque(false);
        iconWrap.setBorder(BorderFactory.createEmptyBorder(1, 0, 0, 10));
        iconWrap.add(new JLabel(UIKit.icon(iconFor(type), OrbTheme.ICON_MD, colorFor(type, dark))), BorderLayout.NORTH);

        // Judul & subtitle
        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title != null ? title : "");
        titleLbl.setFont(UIKit.sectionFont());
        titleLbl.setForeground(OrbTheme.textPrimary(dark));

        JLabel msgLbl = new JLabel(message != null ? message : "");
        msgLbl.setFont(UIKit.captionFont());
        msgLbl.setForeground(OrbTheme.textMuted(dark));

        textCol.add(titleLbl);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(msgLbl);

        // Tombol X rata atas (top-aligned)
        JPanel closeWrap = new JPanel(new BorderLayout());
        closeWrap.setOpaque(false);
        JButton closeBtn = UIKit.createIconButton("x", OrbTheme.ICON_XS, 22, dark, true);
        closeBtn.addActionListener(e -> toast.dispose());
        closeWrap.add(closeBtn, BorderLayout.NORTH);

        root.add(iconWrap, BorderLayout.WEST);
        root.add(textCol, BorderLayout.CENTER);
        root.add(closeWrap, BorderLayout.EAST);

        toast.setContentPane(root);
        toast.setSize(new Dimension(OrbTheme.TOAST_WIDTH, OrbTheme.TOAST_HEIGHT));
        toast.setShape(new RoundRectangle2D.Double(0, 0, OrbTheme.TOAST_WIDTH, OrbTheme.TOAST_HEIGHT, OrbTheme.RADIUS_MD * 2.0, OrbTheme.RADIUS_MD * 2.0));

        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration();
        Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(gc);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int tx = screen.width - insets.right - OrbTheme.TOAST_WIDTH - 16;
        int ty = screen.height - insets.bottom - OrbTheme.TOAST_HEIGHT - 16;
        toast.setLocation(tx, ty);
        toast.setVisible(true);
        activeToast = toast;

        Timer dismissTimer = new Timer(AUTO_DISMISS_MS, e -> {
            toast.dispose();
            if (activeToast == toast) {
                activeToast = null;
            }
        });
        dismissTimer.setRepeats(false);
        dismissTimer.start();
    }

    private static String iconFor(Type type) {
        return switch (type) {
            case SUCCESS -> "circle-check";
            case WARNING -> "alert-circle";
            case ERROR -> "circle-x";
            case INFO -> "clipboard";
        };
    }

    private static Color colorFor(Type type, boolean dark) {
        return switch (type) {
            case SUCCESS -> OrbTheme.success(dark);
            case WARNING -> OrbTheme.warning(dark);
            case ERROR -> OrbTheme.danger(dark);
            case INFO -> OrbTheme.textPrimary(dark);
        };
    }
}
