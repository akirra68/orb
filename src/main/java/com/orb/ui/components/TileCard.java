package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/**
 * Anggota 1: tile kartu kotak seragam (ikon 24px kiri atas, menu titik 3 kanan atas,
 * nama file terpotong di bawah) yang dipakai bersama oleh Clipboard dan Dropper.
 */
public class TileCard extends UIKit.RoundedPanel {
    private final boolean dark;
    private final JButton menuButton;

    public TileCard(
            String iconName,
            String label,
            boolean dark,
            Runnable onCardClick,
            Consumer<JButton> onMenuClick
    ) {
        super(OrbTheme.RADIUS_SM, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        this.dark = dark;

        setLayout(new BorderLayout(0, OrbTheme.SPACE_SM));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(92, 84));
        setMinimumSize(new Dimension(84, 84));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(UIKit.icon(iconName, OrbTheme.ICON_LG, OrbTheme.textPrimary(dark)));
        this.menuButton = UIKit.createIconButton("ellipsis-vertical", OrbTheme.ICON_SM, 22, dark, true);
        this.menuButton.setToolTipText("Actions");
        this.menuButton.addActionListener(e -> {
            if (onMenuClick != null) {
                onMenuClick.accept(menuButton);
            }
        });

        top.add(iconLabel, BorderLayout.WEST);
        top.add(menuButton, BorderLayout.EAST);

        JLabel nameLabel = new JLabel(truncate(label, 14));
        nameLabel.setFont(UIKit.captionFont());
        nameLabel.setForeground(OrbTheme.textPrimary(dark));
        nameLabel.setToolTipText(label);

        add(top, BorderLayout.NORTH);
        add(nameLabel, BorderLayout.SOUTH);

        MouseAdapter hoverAndClick = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBorderColor(OrbTheme.borderModal(dark));
                setFillColor(OrbTheme.hoverFill(dark));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setBorderColor(OrbTheme.divider(dark));
                setFillColor(OrbTheme.surfaceCard(dark));
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (onCardClick != null) {
                    onCardClick.run();
                }
            }
        };
        addMouseListener(hoverAndClick);
        nameLabel.addMouseListener(hoverAndClick);
        iconLabel.addMouseListener(hoverAndClick);
    }

    private static String truncate(String text, int maxChars) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() <= maxChars) {
            return trimmed;
        }
        return trimmed.substring(0, Math.max(1, maxChars - 3)) + "...";
    }
}
