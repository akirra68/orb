package com.orb.ui.panels;

import com.orb.core.utils.NotificationHelper;
import com.orb.ui.components.CustomScrollPane;
import com.orb.ui.components.UIKit;
import com.orb.ui.shell.ModalWindow;
import com.orb.ui.theme.OrbTheme;
import com.orb.ui.theme.ThemeManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;

/**
 * Anggota 1: modal Edit Text untuk mengedit isi item teks Clipboard (dipicu ikon pencil
 * pada menu titik tiga), lengkap dengan text wrap otomatis, counter karakter, dan tombol Cancel / Save.
 */
public final class EditTextDialog {
    private EditTextDialog() {
    }

    public static void open(String initialText, Consumer<String> onSave) {
        boolean dark = ThemeManager.isDarkMode();
        final ModalWindow[] holder = new ModalWindow[1];

        JPanel body = new JPanel(new BorderLayout(0, OrbTheme.SPACE_MD));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(
                OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG, OrbTheme.SPACE_LG));

        UIKit.RoundedPanel areaBox = new UIKit.RoundedPanel(
                10, OrbTheme.surfaceInput(dark), OrbTheme.focusRing(dark));
        areaBox.setLayout(new BorderLayout());
        areaBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 6));
        areaBox.setPreferredSize(new Dimension(328, 108));

        JTextArea textArea = new JTextArea(initialText != null ? initialText : "");
        textArea.setOpaque(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setFont(UIKit.bodyFont());
        textArea.setForeground(OrbTheme.textPrimary(dark));
        textArea.setCaretColor(OrbTheme.textPrimary(dark));

        areaBox.add(new CustomScrollPane(textArea, dark), BorderLayout.CENTER);

        JLabel charCount = UIKit.createMutedLabel(textArea.getText().length() + " chars", dark);
        textArea.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                charCount.setText(textArea.getText().length() + " chars");
            }

            @Override
            public void insertUpdate(DocumentEvent e) { update(); }
            @Override
            public void removeUpdate(DocumentEvent e) { update(); }
            @Override
            public void changedUpdate(DocumentEvent e) { update(); }
        });

        JButton cancelBtn = UIKit.createSecondaryButton("Cancel", dark);
        JButton saveBtn = UIKit.createPrimaryButton("Save", dark);

        cancelBtn.addActionListener(e -> {
            if (holder[0] != null) {
                holder[0].dispose();
            }
        });

        saveBtn.addActionListener(e -> {
            String updated = textArea.getText();
            if (updated == null || updated.isBlank()) {
                NotificationHelper.showWarning(body, "Empty Text", "Text cannot be blank");
                return;
            }
            if (onSave != null) {
                onSave.accept(updated);
            }
            if (holder[0] != null) {
                holder[0].dispose();
            }
        });

        JPanel rightBtns = new JPanel();
        rightBtns.setOpaque(false);
        rightBtns.setLayout(new BoxLayout(rightBtns, BoxLayout.X_AXIS));
        rightBtns.add(cancelBtn);
        rightBtns.add(Box.createHorizontalStrut(OrbTheme.SPACE_SM));
        rightBtns.add(saveBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(charCount, BorderLayout.WEST);
        bottom.add(rightBtns, BorderLayout.EAST);

        body.add(areaBox, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);

        ModalWindow modal = new ModalWindow("pencil", "Edit Text", body, 360, true);
        holder[0] = modal;
        modal.setVisible(true);
    }
}
