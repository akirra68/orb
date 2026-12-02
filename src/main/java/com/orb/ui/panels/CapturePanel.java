package com.orb.ui.panels;

import com.orb.core.settings.AppSettings;
import com.orb.core.utils.NotificationHelper;
import com.orb.features.screenshot.exception.CaptureFailedException;
import com.orb.features.screenshot.model.ScreenshotRecord;
import com.orb.features.screenshot.service.CaptureMode;
import com.orb.features.screenshot.service.FreeformCapture;
import com.orb.features.screenshot.service.FullscreenCapture;
import com.orb.features.screenshot.service.RegionCapture;
import com.orb.features.screenshot.service.ScreenshotService;
import com.orb.ui.components.SelectButton;
import com.orb.ui.components.UIKit;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Anggota 1: panel Capture solid (Ready state dengan dropdown Fullscreen / Rectangle / Freeform,
 * serta Preview & Markup state dengan alat Brush, PDF-style Text Highlight, Text note, Undo,
 * Copy, dan Save).
 *
 * Logika capture, penyimpanan PNG, dan salin clipboard didelegasikan ke ScreenshotService (Anggota 2).
 */
public class CapturePanel extends JPanel {
    private enum Tool { NONE, BRUSH, HIGHLIGHT, TEXT }

    private static final class MarkupItem {
        final Tool tool;
        final Color color;
        final float strokeWidth;
        final List<Point> points = new ArrayList<>();
        String text;

        MarkupItem(Tool tool, Color color, float strokeWidth) {
            this.tool = tool;
            this.color = color;
            this.strokeWidth = strokeWidth;
        }
    }

    private final ScreenshotService service;
    private final AppSettings settings;
    private final boolean dark;

    private final JPanel host;
    private final SelectButton modeSelect;
    private ScreenshotRecord activeRecord;
    private Tool activeTool = Tool.BRUSH;
    private final List<MarkupItem> markups = new ArrayList<>();

    public CapturePanel(ScreenshotService service, AppSettings settings) {
        this.service = service;
        this.settings = settings;
        this.dark = ThemeManager.isDarkMode();

        setOpaque(false);
        setLayout(new BorderLayout());

        List<SelectButton.Option> modes = List.of(
                new SelectButton.Option("fullscreen", "Fullscreen", "fullscreen"),
                new SelectButton.Option("rectangle", "Rectangle", "square-dashed"),
                new SelectButton.Option("freeform", "Freeform", "lasso")
        );
        this.modeSelect = new SelectButton(modes, modes.get(0), dark);

        this.host = new JPanel(new BorderLayout());
        this.host.setOpaque(false);
        add(host, BorderLayout.CENTER);

        showReadyView();
    }

    private void showReadyView() {
        host.removeAll();
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel dashed = new UIKit.RoundedPanel(
                OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        dashed.setDashedBorder(true);
        dashed.setLayout(new BoxLayout(dashed, BoxLayout.Y_AXIS));
        dashed.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        dashed.setPreferredSize(new Dimension(328, 176));
        dashed.setMaximumSize(new Dimension(Integer.MAX_VALUE, 176));
        dashed.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel icon = new JLabel(UIKit.icon("scan-square", 28, OrbTheme.textMuted(dark)));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel hint = UIKit.createMutedLabel("Choose a mode and capture your screen", dark);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        dashed.add(Box.createVerticalGlue());
        dashed.add(icon);
        dashed.add(Box.createVerticalStrut(10));
        dashed.add(hint);
        dashed.add(Box.createVerticalGlue());

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new BoxLayout(controls, BoxLayout.X_AXIS));
        controls.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton captureBtn = UIKit.createPrimaryButton("Capture", dark);
        captureBtn.addActionListener(e -> triggerCapture());

        controls.add(modeSelect);
        controls.add(Box.createHorizontalStrut(OrbTheme.SPACE_SM));
        controls.add(captureBtn);

        body.add(dashed);
        body.add(Box.createVerticalStrut(OrbTheme.SPACE_MD));
        body.add(controls);

        host.add(body, BorderLayout.CENTER);
        resizeOwnerModal(360);
        host.revalidate();
        host.repaint();
    }

    private void triggerCapture() {
        CaptureMode mode = switch (modeSelect.getSelectedOption().id()) {
            case "rectangle" -> new RegionCapture();
            case "freeform" -> new FreeformCapture();
            default -> new FullscreenCapture();
        };

        Window owner = SwingUtilities.getWindowAncestor(this);
        if (owner != null) {
            owner.setVisible(false);
        }

        SwingUtilities.invokeLater(() -> {
            try {
                ScreenshotRecord record = service.executeCapture(mode);
                this.activeRecord = record;
                this.markups.clear();
                showPreviewAndMarkupView();
                NotificationHelper.showSuccess(this, "Screenshot Captured", record.getResolutionLabel() + " px");
            } catch (CaptureFailedException ex) {
                NotificationHelper.showError(this, "Capture Failed", ex.getMessage());
            } catch (UnsupportedOperationException ex) {
                NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
            } finally {
                if (owner != null) {
                    owner.setVisible(true);
                    owner.toFront();
                }
            }
        });
    }

    private void showPreviewAndMarkupView() {
        host.removeAll();
        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        MarkupCanvas canvas = new MarkupCanvas(activeRecord.getImage());
        canvas.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Main markup + action pill toolbar
        UIKit.RoundedPanel toolbar = new UIKit.RoundedPanel(
                OrbTheme.RADIUS_MD, OrbTheme.surfaceCard(dark), OrbTheme.divider(dark));
        toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.X_AXIS));
        toolbar.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        toolbar.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton brushBtn = UIKit.createIconButton("brush", OrbTheme.ICON_SM, 28, dark, false);
        brushBtn.setToolTipText("Brush");
        brushBtn.addActionListener(e -> activeTool = Tool.BRUSH);

        JButton hiBtn = UIKit.createIconButton("highlighter", OrbTheme.ICON_SM, 28, dark, false);
        hiBtn.setToolTipText("Highlight");
        hiBtn.addActionListener(e -> activeTool = Tool.HIGHLIGHT);

        JButton textBtn = UIKit.createIconButton("type", OrbTheme.ICON_SM, 28, dark, false);
        textBtn.setToolTipText("Text");
        textBtn.addActionListener(e -> activeTool = Tool.TEXT);

        JButton undoBtn = UIKit.createIconButton("rotate-ccw", OrbTheme.ICON_SM, 28, dark, true);
        undoBtn.setToolTipText("Undo");
        undoBtn.addActionListener(e -> {
            if (!markups.isEmpty()) {
                markups.remove(markups.size() - 1);
                canvas.repaint();
            }
        });

        JButton copyBtn = UIKit.createIconButton("copy", OrbTheme.ICON_SM, 28, dark, false);
        copyBtn.setToolTipText("Copy");
        copyBtn.addActionListener(e -> handleCopyAnnotated(canvas));

        JButton saveBtn = UIKit.createIconButton("save", OrbTheme.ICON_SM, 28, dark, false);
        saveBtn.setToolTipText("Save");
        saveBtn.addActionListener(e -> handleSaveAnnotated(canvas));

        toolbar.add(brushBtn);
        toolbar.add(Box.createHorizontalStrut(4));
        toolbar.add(hiBtn);
        toolbar.add(Box.createHorizontalStrut(4));
        toolbar.add(textBtn);
        toolbar.add(Box.createHorizontalStrut(6));
        toolbar.add(undoBtn);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(copyBtn);
        toolbar.add(Box.createHorizontalStrut(4));
        toolbar.add(saveBtn);

        body.add(canvas);
        body.add(Box.createVerticalStrut(OrbTheme.SPACE_MD));
        body.add(toolbar);

        host.add(body, BorderLayout.CENTER);
        resizeOwnerModal(500);
        host.revalidate();
        host.repaint();
    }

    private void handleCopyAnnotated(MarkupCanvas canvas) {
        if (activeRecord == null) {
            return;
        }
        try {
            ScreenshotRecord annotated = new ScreenshotRecord(activeRecord.getModeName(), canvas.renderComposite());
            service.copyToClipboard(annotated);
            NotificationHelper.showInfo(this, "Copied to Clipboard", "Screenshot ready to paste");
        } catch (CaptureFailedException ex) {
            NotificationHelper.showError(this, "Copy Failed", ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
        }
    }

    private void handleSaveAnnotated(MarkupCanvas canvas) {
        if (activeRecord == null) {
            return;
        }
        try {
            ScreenshotRecord annotated = new ScreenshotRecord(activeRecord.getModeName(), canvas.renderComposite());
            Path folder = settings != null ? settings.getScreenshotFolderPath() : Path.of(System.getProperty("user.home"), "Pictures", "OrbScreenshots");
            Path saved = service.saveToFile(annotated, folder);
            NotificationHelper.showSuccess(this, "Screenshot Saved", saved.getFileName().toString());
        } catch (CaptureFailedException ex) {
            NotificationHelper.showError(this, "Save Failed", ex.getMessage());
        } catch (UnsupportedOperationException ex) {
            NotificationHelper.showWarning(this, "Service Pending", ex.getMessage());
        }
    }

    private void resizeOwnerModal(int innerWidth) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        if (owner != null) {
            owner.pack();
            owner.setSize(innerWidth, owner.getHeight());
        }
    }

    /**
     * Kanvas markup interaktif (Brush merah, Highlight kuning semi-transparan gaya PDF, dan Text note).
     */
    private final class MarkupCanvas extends JPanel {
        private final BufferedImage baseImage;
        private MarkupItem currentStroke;

        MarkupCanvas(BufferedImage baseImage) {
            this.baseImage = baseImage;
            setOpaque(false);
            setPreferredSize(new Dimension(468, 220));
            setMaximumSize(new Dimension(468, 220));
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (activeTool == Tool.TEXT) {
                        String note = JOptionPane.showInputDialog(MarkupCanvas.this, "Annotation text:", "Add Text", JOptionPane.PLAIN_MESSAGE);
                        if (note != null && !note.isBlank()) {
                            MarkupItem item = new MarkupItem(Tool.TEXT, OrbTheme.danger(dark), 1f);
                            item.points.add(e.getPoint());
                            item.text = note.trim();
                            markups.add(item);
                            repaint();
                        }
                        return;
                    }
                    if (activeTool == Tool.BRUSH || activeTool == Tool.HIGHLIGHT) {
                        Color c = activeTool == Tool.HIGHLIGHT
                                ? new Color(250, 204, 21, 115)
                                : OrbTheme.danger(dark);
                        float stroke = activeTool == Tool.HIGHLIGHT ? 14f : 2.5f;
                        currentStroke = new MarkupItem(activeTool, c, stroke);
                        currentStroke.points.add(e.getPoint());
                        markups.add(currentStroke);
                        repaint();
                    }
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (currentStroke != null) {
                        currentStroke.points.add(e.getPoint());
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    currentStroke = null;
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        BufferedImage renderComposite() {
            int w = Math.max(1, getWidth());
            int h = Math.max(1, getHeight());
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = out.createGraphics();
            paintCanvasContent(g2, w, h);
            g2.dispose();
            return out;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            paintCanvasContent(g2, getWidth(), getHeight());
            g2.dispose();
        }

        private void paintCanvasContent(Graphics2D g2, int w, int h) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, w, h, OrbTheme.RADIUS_MD * 2f, OrbTheme.RADIUS_MD * 2f);
            g2.setClip(clip);
            g2.setColor(OrbTheme.surfaceCard(dark));
            g2.fill(clip);

            if (baseImage != null) {
                g2.drawImage(baseImage, 0, 0, w, h, null);
            }

            for (MarkupItem m : markups) {
                g2.setColor(m.color);
                if (m.tool == Tool.TEXT && !m.points.isEmpty() && m.text != null) {
                    Point pt = m.points.get(0);
                    g2.setFont(UIKit.labelFont());
                    int tw = g2.getFontMetrics().stringWidth(m.text) + 12;
                    g2.setColor(OrbTheme.surfaceModal(dark));
                    g2.fill(new RoundRectangle2D.Float(pt.x, pt.y - 16, tw, 22, 12f, 12f));
                    g2.setColor(OrbTheme.borderModal(dark));
                    g2.draw(new RoundRectangle2D.Float(pt.x, pt.y - 16, tw, 22, 12f, 12f));
                    g2.setColor(OrbTheme.textPrimary(dark));
                    g2.drawString(m.text, pt.x + 6, pt.y - 1);
                } else if (m.points.size() > 1) {
                    int cap = m.tool == Tool.HIGHLIGHT ? BasicStroke.CAP_BUTT : BasicStroke.CAP_ROUND;
                    g2.setStroke(new BasicStroke(m.strokeWidth, cap, BasicStroke.JOIN_ROUND));
                    Path2D path = new Path2D.Float();
                    Point p0 = m.points.get(0);
                    path.moveTo(p0.x, p0.y);
                    for (int i = 1; i < m.points.size(); i++) {
                        Point p = m.points.get(i);
                        path.lineTo(p.x, p.y);
                    }
                    g2.draw(path);
                }
            }

            g2.setClip(null);
            g2.setColor(OrbTheme.divider(dark));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, OrbTheme.RADIUS_MD * 2f, OrbTheme.RADIUS_MD * 2f));
        }
    }
}
