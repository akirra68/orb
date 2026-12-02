package com.orb.ui.components;

import com.orb.ui.theme.OrbTheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPopupMenu;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Anggota 1: popover menu vertikal khusus ikon (star/copy/pencil/eye/download/trash)
 * yang muncul saat tombol titik tiga pada item Clipboard atau Dropper diklik.
 */
public class ItemActionMenu extends JPopupMenu {
    public record ActionSpec(
            String iconName,
            String tooltip,
            boolean highlightGold,
            boolean dangerHover,
            Runnable action
    ) {
    }

    private final boolean dark;

    public ItemActionMenu(boolean dark, List<ActionSpec> actions) {
        this.dark = dark;
        setOpaque(false);
        putClientProperty("Popup.dropShadowPainted", false);
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        for (int i = 0; i < actions.size(); i++) {
            ActionSpec spec = actions.get(i);
            add(createActionButton(spec));
            if (i < actions.size() - 1) {
                add(Box.createVerticalStrut(2));
            }
        }
    }

    public static void showAt(JComponent anchor, boolean dark, List<ActionSpec> actions) {
        ItemActionMenu menu = new ItemActionMenu(dark, actions);
        menu.show(anchor, -8, anchor.getHeight() + 4);
        Window w = SwingUtilities.getWindowAncestor(menu);
        if (w != null && !(w instanceof javax.swing.JFrame) && !(w instanceof javax.swing.JDialog)) {
            w.setBackground(new Color(0, 0, 0, 0));
            if (w instanceof RootPaneContainer rpc) {
                if (rpc.getContentPane() instanceof JComponent cp) {
                    cp.setOpaque(false);
                }
                if (rpc.getRootPane() != null) {
                    rpc.getRootPane().setOpaque(false);
                }
            }
            w.repaint();
        }
    }

    private JButton createActionButton(ActionSpec spec) {
        JButton btn = new JButton() {
            private boolean hovered;

            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setToolTipText(spec.tooltip());
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                Dimension size = new Dimension(30, 30);
                setPreferredSize(size);
                setMinimumSize(size);
                setMaximumSize(size);
                refreshIcon(false);

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        refreshIcon(true);
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        refreshIcon(false);
                        repaint();
                    }
                });
                addActionListener(e -> {
                    setVisible(false);
                    if (spec.action() != null) {
                        spec.action().run();
                    }
                });
            }

            private void refreshIcon(boolean isHovered) {
                Color tint;
                if (spec.dangerHover() && isHovered) {
                    tint = OrbTheme.danger(dark);
                } else if (spec.highlightGold()) {
                    tint = OrbTheme.favorite(dark);
                } else {
                    tint = OrbTheme.textPrimary(dark);
                }
                setIcon(UIKit.icon(spec.iconName(), OrbTheme.ICON_SM, tint));
            }

            @Override
            protected void paintComponent(Graphics g) {
                if (hovered) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(OrbTheme.hoverFill(dark));
                    g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), OrbTheme.RADIUS_SM * 2f, OrbTheme.RADIUS_SM * 2f));
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, OrbTheme.RADIUS_MD * 2f, OrbTheme.RADIUS_MD * 2f);
        g2.setColor(OrbTheme.surfaceModal(dark));
        g2.fill(shape);
        g2.setColor(OrbTheme.borderModal(dark));
        g2.draw(shape);
        g2.dispose();
    }
}
