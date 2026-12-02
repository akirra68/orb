package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

/**
 * Anggota 1: header modal seragam setinggi 40px (ikon + judul di kiri, tombol X muted di kanan,
 * garis divider 1px di bawah, dan mendukung drag untuk memindahkan modal).
 */
public class ModalHeader extends JPanel {
    private final boolean dark;
    private final JLabel titleLabel;
    private Point dragOffset;

    public ModalHeader(String iconName, String title, boolean dark, Runnable onClose) {
        this.dark = dark;
        setOpaque(false);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, OrbTheme.HEADER_HEIGHT));
        setMinimumSize(new Dimension(0, OrbTheme.HEADER_HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, OrbTheme.HEADER_HEIGHT));
        // Padding persis Figma: kiri 16px, kanan 10px (agar glyph X 16px di dalam tombol 28px jatuh di 16px)
        setBorder(BorderFactory.createEmptyBorder(0, OrbTheme.SPACE_LG, 0, 10));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.X_AXIS));

        JLabel iconLabel = new JLabel(UIKit.icon(iconName, OrbTheme.ICON_MD, OrbTheme.textPrimary(dark)));
        this.titleLabel = new JLabel(title);
        this.titleLabel.setFont(UIKit.headingFont());
        this.titleLabel.setForeground(OrbTheme.textPrimary(dark));

        left.add(iconLabel);
        left.add(Box.createHorizontalStrut(OrbTheme.SPACE_SM));
        left.add(titleLabel);

        JButton closeBtn = UIKit.createIconButton("x", OrbTheme.ICON_SM, 28, dark, true);
        closeBtn.setToolTipText("Close");
        closeBtn.addActionListener(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.X_AXIS));
        right.add(closeBtn);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.EAST);

        enableWindowDrag();
    }

    public void setTitleText(String text) {
        titleLabel.setText(text);
    }

    private void enableWindowDrag() {
        MouseAdapter dragger = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    dragOffset = e.getPoint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset == null) {
                    return;
                }
                Window w = SwingUtilities.getWindowAncestor(ModalHeader.this);
                if (w != null) {
                    Point screen = e.getLocationOnScreen();
                    w.setLocation(screen.x - dragOffset.x, screen.y - dragOffset.y);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragOffset = null;
            }
        };
        addMouseListener(dragger);
        addMouseMotionListener(dragger);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(OrbTheme.divider(dark));
        g.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
    }
}
