package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/**
 * Anggota 1: kontrol segmen Light / Dark dengan ikon Lucide sun & moon persis Figma.
 */
public class SegmentedControl extends JPanel {
    private final boolean dark;
    private boolean darkSelected;
    private final SegmentButton lightBtn;
    private final SegmentButton darkBtn;
    private Consumer<Boolean> onSelectionChanged;

    public SegmentedControl(boolean initialDarkSelected, boolean dark) {
        this.dark = dark;
        this.darkSelected = initialDarkSelected;

        setOpaque(false);
        setLayout(new GridLayout(1, 2, 2, 0));
        setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        Dimension size = new Dimension(156, 30);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);

        this.lightBtn = new SegmentButton("Light", "sun", !initialDarkSelected);
        this.darkBtn = new SegmentButton("Dark", "moon", initialDarkSelected);

        lightBtn.addActionListener(e -> selectDark(false));
        darkBtn.addActionListener(e -> selectDark(true));

        add(lightBtn);
        add(darkBtn);
    }

    public boolean isDarkSelected() {
        return darkSelected;
    }

    public void setDarkSelected(boolean darkSelected) {
        this.darkSelected = darkSelected;
        lightBtn.setActive(!darkSelected);
        darkBtn.setActive(darkSelected);
        repaint();
    }

    public void setOnSelectionChanged(Consumer<Boolean> listener) {
        this.onSelectionChanged = listener;
    }

    private void selectDark(boolean chooseDark) {
        if (this.darkSelected == chooseDark) {
            return;
        }
        setDarkSelected(chooseDark);
        if (onSelectionChanged != null) {
            onSelectionChanged.accept(chooseDark);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(OrbTheme.hoverFill(dark));
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), OrbTheme.RADIUS_SM * 2f, OrbTheme.RADIUS_SM * 2f));
        g2.dispose();
        super.paintComponent(g);
    }

    private final class SegmentButton extends JButton {
        private final String iconName;
        private boolean active;

        SegmentButton(String label, String iconName, boolean active) {
            super(label);
            this.iconName = iconName;
            this.active = active;
            setFont(UIKit.labelFont());
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setIconTextGap(6);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            refreshStyle();
        }

        void setActive(boolean active) {
            this.active = active;
            refreshStyle();
            repaint();
        }

        private void refreshStyle() {
            Color fg = active ? OrbTheme.textPrimary(dark) : OrbTheme.textMuted(dark);
            setForeground(fg);
            setIcon(UIKit.icon(iconName, OrbTheme.ICON_XS, fg));
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(OrbTheme.surfaceCard(dark));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12f, 12f));
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
