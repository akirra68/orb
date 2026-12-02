package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Anggota 1: slider monokrom ramping (track 4px, thumb bulat bersih) sesuai Figma Slider.
 */
public class OrbSlider extends JSlider {
    public OrbSlider(int min, int max, int value, boolean dark) {
        super(min, max, value);
        setOpaque(false);
        setFocusable(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(240, 20));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        setUI(new SlimSliderUI(this, dark));
    }

    private static final class SlimSliderUI extends BasicSliderUI {
        private final boolean dark;

        SlimSliderUI(JSlider slider, boolean dark) {
            super(slider);
            this.dark = dark;
        }

        @Override
        protected Dimension getThumbSize() {
            return new Dimension(14, 14);
        }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int trackH = 4;
            int y = trackRect.y + (trackRect.height - trackH) / 2;
            g2.setColor(OrbTheme.activeFill(dark));
            g2.fill(new RoundRectangle2D.Float(trackRect.x, y, trackRect.width, trackH, trackH, trackH));

            int fillW = Math.max(0, thumbRect.x + thumbRect.width / 2 - trackRect.x);
            g2.setColor(OrbTheme.primaryButtonBg(dark));
            g2.fill(new RoundRectangle2D.Float(trackRect.x, y, fillW, trackH, trackH, trackH));
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = 14;
            int x = thumbRect.x + (thumbRect.width - size) / 2;
            int y = thumbRect.y + (thumbRect.height - size) / 2;
            g2.setColor(OrbTheme.primaryButtonBg(dark));
            g2.fill(new Ellipse2D.Float(x, y, size, size));
            g2.dispose();
        }
    }
}
