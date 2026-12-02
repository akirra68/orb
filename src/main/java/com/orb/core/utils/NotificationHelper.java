package com.orb.core.utils;

import com.orb.ui.shell.ToastManager;

import javax.swing.JOptionPane;
import java.awt.Component;

/**
 * Anggota 1: helper notifikasi seragam yang meneruskan info/sukses/peringatan/error ke
 * ToastManager solid 304x56 sesuai desain Figma.
 */
public final class NotificationHelper {
    private NotificationHelper() {
    }

    public static void showSuccess(Component parent, String title, String message) {
        ToastManager.show(ToastManager.Type.SUCCESS, title, message);
    }

    public static void showInfo(Component parent, String title, String message) {
        ToastManager.show(ToastManager.Type.INFO, title, message);
    }

    public static void showWarning(Component parent, String title, String message) {
        ToastManager.show(ToastManager.Type.WARNING, title, message);
    }

    public static void showError(Component parent, String title, String message) {
        ToastManager.show(ToastManager.Type.ERROR, title, message);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        int result = JOptionPane.showConfirmDialog(
                parent,
                message,
                title,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        return result == JOptionPane.YES_OPTION;
    }
}
