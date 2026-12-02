package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Anggota 1: saklar toggle pill monokrom 36x20 sesuai komponen ToggleSwitch di Figma.
 */
public class ToggleSwitch extends JComponent {
    private final boolean dark;
    private boolean selected;
    private final List<Consumer<Boolean>> listeners = new ArrayList<>();

    public ToggleSwitch(boolean initialSelected, boolean dark) {
        this.selected = initialSelected;
        this.dark = dark;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Dimension size = new Dimension(36, 20);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (isEnabled() && contains(e.getPoint())) {
                    setSelected(!selected);
                }
            }
        });
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        if (this.selected == selected) {
            return;
        }
        this.selected = selected;
        repaint();
        for (Consumer<Boolean> listener : listeners) {
            listener.accept(selected);
        }
    }

    public void addChangeListener(Consumer<Boolean> listener) {
        listeners.add(listener);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        Color track = selected ? OrbTheme.primaryButtonBg(dark) : OrbTheme.activeFill(dark);
        Color knob = selected ? OrbTheme.primaryButtonFg(dark) : OrbTheme.surfaceCard(dark);

        g2.setColor(track);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));

        int knobSize = h - 4;
        int knobX = selected ? (w - knobSize - 2) : 2;
        g2.setColor(knob);
        g2.fill(new Ellipse2D.Float(knobX, 2, knobSize, knobSize));
        g2.dispose();
    }
}
