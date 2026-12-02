package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Anggota 1: scroll pane custom dengan smooth inertial scrolling 60fps, thumb pill 4px
 * (idle 30%, aktif 50%) rapat tepi kanan, dan otomatis mengunci lebar konten agar pas viewport.
 */
public class CustomScrollPane extends JScrollPane {
    private static final double PIXELS_PER_NOTCH = 56.0;
    private static final double SMOOTH_FACTOR = 0.24;

    private double currentY = 0;
    private double targetY = 0;
    private final Timer smoothTimer;

    public CustomScrollPane(Component view, boolean dark) {
        super(wrapTrackWidth(view), VERTICAL_SCROLLBAR_AS_NEEDED, HORIZONTAL_SCROLLBAR_NEVER);
        setOpaque(false);
        getViewport().setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder());
        setViewportBorder(BorderFactory.createEmptyBorder());
        setWheelScrollingEnabled(false);

        JScrollBar vBar = getVerticalScrollBar();
        vBar.setOpaque(false);
        vBar.setUnitIncrement(16);
        vBar.setPreferredSize(new Dimension(6, Integer.MAX_VALUE));
        vBar.setUI(new ThinPillScrollBarUI(dark));

        this.smoothTimer = new Timer(16, e -> stepSmoothScroll());
        addMouseWheelListener(this::handleSmoothWheel);
    }

    private void handleSmoothWheel(MouseWheelEvent e) {
        JScrollBar vBar = getVerticalScrollBar();
        if (vBar == null || !vBar.isVisible()) {
            return;
        }
        int maxVal = Math.max(0, vBar.getMaximum() - vBar.getVisibleAmount());
        if (maxVal == 0) {
            return;
        }

        if (!smoothTimer.isRunning()) {
            currentY = vBar.getValue();
            targetY = currentY;
        }

        double delta = e.getPreciseWheelRotation() * PIXELS_PER_NOTCH;
        targetY = Math.max(0, Math.min(maxVal, targetY + delta));

        if (!smoothTimer.isRunning()) {
            smoothTimer.start();
        }
        e.consume();
    }

    private void stepSmoothScroll() {
        JScrollBar vBar = getVerticalScrollBar();
        int maxVal = Math.max(0, vBar.getMaximum() - vBar.getVisibleAmount());
        targetY = Math.max(0, Math.min(maxVal, targetY));

        double diff = targetY - currentY;
        if (Math.abs(diff) < 0.6) {
            currentY = targetY;
            vBar.setValue((int) Math.round(currentY));
            smoothTimer.stop();
        } else {
            currentY += diff * SMOOTH_FACTOR;
            vBar.setValue((int) Math.round(currentY));
        }
    }

    private static Component wrapTrackWidth(Component view) {
        if (view instanceof Scrollable) {
            return view;
        }
        return new WidthTrackingPanel(view);
    }

    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel(Component child) {
            super(new BorderLayout());
            setOpaque(false);
            add(child, BorderLayout.NORTH);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 48;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static final class ThinPillScrollBarUI extends BasicScrollBarUI {
        private final boolean dark;

        ThinPillScrollBarUI(boolean dark) {
            this.dark = dark;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return zeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return zeroButton();
        }

        private JButton zeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Tanpa track agar menyatu bersih dengan permukaan modal
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            float alpha = (isThumbRollover() || isDragging)
                    ? OrbTheme.SCROLLBAR_ACTIVE_ALPHA
                    : OrbTheme.SCROLLBAR_IDLE_ALPHA;
            g2.setColor(OrbTheme.withAlpha(OrbTheme.textMuted(dark), alpha));

            int w = OrbTheme.SCROLLBAR_WIDTH;
            int x = thumbBounds.x + Math.max(0, thumbBounds.width - w - 1);
            int y = thumbBounds.y + 4;
            int h = Math.max(24, thumbBounds.height - 8);
            g2.fill(new RoundRectangle2D.Float(x, y, w, h, w, w));
            g2.dispose();
        }
    }
}
