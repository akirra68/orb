package com.orb.core.utils;

import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Anggota 1: utilitas overlay layar penuh untuk memilih area persegi panjang dengan mouse.
 *
 * Peran file ini:
 * - Membuka JDialog semi-transparan setinggi layar agar pengguna dapat menarik kotak
 *   pilihan area dan mengembalikan koordinat Rectangle (atau Optional kosong jika menekan Escape).
 */
public final class ScreenSelectionOverlay {
    private ScreenSelectionOverlay() {
    }

    public static Optional<Rectangle> selectArea() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        AtomicReference<Rectangle> selectedArea = new AtomicReference<>();

        JDialog overlay = new JDialog((java.awt.Frame) null, true);
        overlay.setUndecorated(true);
        overlay.setAlwaysOnTop(true);
        overlay.setBounds(0, 0, screenSize.width, screenSize.height);
        overlay.setBackground(new Color(0, 0, 0, 90));
        overlay.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        AtomicReference<Point> startPoint = new AtomicReference<>();
        AtomicReference<Point> currentPoint = new AtomicReference<>();

        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Point start = startPoint.get();
                Point end = currentPoint.get();
                if (start != null && end != null) {
                    Rectangle rect = buildRect(start, end);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(255, 255, 255, 45));
                    g2.fillRect(rect.x, rect.y, rect.width, rect.height);
                    g2.setColor(new Color(88, 166, 255));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRect(rect.x, rect.y, rect.width, rect.height);
                    g2.dispose();
                }
            }
        };
        canvas.setOpaque(false);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPoint.set(e.getPoint());
                currentPoint.set(e.getPoint());
                canvas.repaint();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                currentPoint.set(e.getPoint());
                canvas.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Point start = startPoint.get();
                if (start != null) {
                    Rectangle rect = buildRect(start, e.getPoint());
                    if (rect.width >= 5 && rect.height >= 5) {
                        selectedArea.set(rect);
                    }
                }
                overlay.dispose();
            }
        };

        canvas.addMouseListener(mouseHandler);
        canvas.addMouseMotionListener(mouseHandler);
        overlay.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    selectedArea.set(null);
                    overlay.dispose();
                }
            }
        });

        overlay.setContentPane(canvas);
        overlay.setVisible(true);

        return Optional.ofNullable(selectedArea.get());
    }

    private static Rectangle buildRect(Point a, Point b) {
        int x = Math.min(a.x, b.x);
        int y = Math.min(a.y, b.y);
        int width = Math.abs(a.x - b.x);
        int height = Math.abs(a.y - b.y);
        return new Rectangle(x, y, width, height);
    }
}
