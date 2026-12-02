package com.orb.ui.theme;

import java.awt.Color;

/**
 * Anggota 1: token warna Solid Monochrome (Light & Dark), skala jarak 4px, dan dimensi
 * komponen yang disinkronkan 1:1 dengan desain Figma Orb UI System.
 */
public final class OrbTheme {
    public static final String FONT_FAMILY = "Inter";

    // Skala jarak kelipatan 4px
    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 12;
    public static final int SPACE_LG = 16;
    public static final int SPACE_XL = 24;

    // Radius sudut kelipatan 4px
    public static final int RADIUS_SM = 8;
    public static final int RADIUS_MD = 12;
    public static final int RADIUS_LG = 16;

    // Dimensi shell & komponen utama
    public static final int HEADER_HEIGHT = 40;
    public static final int FOOTER_HEIGHT = 56;
    public static final int DOCK_HEIGHT = 64;
    public static final int DOCK_ITEM_WIDTH = 68;
    public static final int DOCK_ITEM_HEIGHT = 48;
    public static final int DOCK_GAP = 8;
    public static final int DOCK_PADDING = 20;

    public static final int TOAST_WIDTH = 304;
    public static final int TOAST_HEIGHT = 56;
    public static final int SCROLLBAR_WIDTH = 4;
    public static final float SCROLLBAR_IDLE_ALPHA = 0.30f;
    public static final float SCROLLBAR_ACTIVE_ALPHA = 0.50f;

    public static final int ICON_XS = 14;
    public static final int ICON_SM = 16;
    public static final int ICON_MD = 18;
    public static final int ICON_DOCK = 20;
    public static final int ICON_LG = 24;

    private OrbTheme() {
    }

    // Permukaan solid (100% opaque)
    public static Color surfaceModal(boolean dark) {
        return dark ? new Color(0x18, 0x1A, 0x1F) : new Color(0xF4, 0xF5, 0xF7);
    }

    public static Color surfaceCard(boolean dark) {
        return dark ? new Color(0x21, 0x24, 0x2C) : new Color(0xFF, 0xFF, 0xFF);
    }

    public static Color surfaceInput(boolean dark) {
        return dark ? new Color(0x13, 0x15, 0x1A) : new Color(0xFF, 0xFF, 0xFF);
    }

    // Border & divider solid 1px
    public static Color borderModal(boolean dark) {
        return dark ? new Color(0x2E, 0x33, 0x40) : new Color(0xD5, 0xDA, 0xE3);
    }

    public static Color borderSubtle(boolean dark) {
        return dark ? new Color(0x26, 0x2A, 0x35) : new Color(0xE2, 0xE6, 0xEE);
    }

    public static Color divider(boolean dark) {
        return dark ? new Color(0x2A, 0x2E, 0x39) : new Color(0xE4, 0xE7, 0xEE);
    }

    // Teks
    public static Color textPrimary(boolean dark) {
        return dark ? new Color(0xF2, 0xF4, 0xF8) : new Color(0x14, 0x17, 0x1F);
    }

    public static Color textMuted(boolean dark) {
        return dark ? new Color(0x9B, 0xA3, 0xB0) : new Color(0x5A, 0x62, 0x70);
    }

    public static Color textDisabled(boolean dark) {
        return dark ? new Color(0x58, 0x60, 0x6E) : new Color(0x9A, 0xA1, 0xAE);
    }

    // State interaksi
    public static Color hoverFill(boolean dark) {
        return dark ? new Color(0x2A, 0x2E, 0x3A) : new Color(0xEA, 0xED, 0xF3);
    }

    public static Color activeFill(boolean dark) {
        return dark ? new Color(0x34, 0x3A, 0x48) : new Color(0xE0, 0xE5, 0xEE);
    }

    public static Color disabledBg(boolean dark) {
        return dark ? new Color(0x1E, 0x21, 0x29) : new Color(0xEC, 0xEE, 0xF3);
    }

    public static Color focusRing(boolean dark) {
        return dark ? new Color(0x3B, 0x9E, 0xFF) : new Color(0x00, 0x71, 0xE3);
    }

    // Tombol utama
    public static Color primaryButtonBg(boolean dark) {
        return dark ? new Color(0xF2, 0xF4, 0xF8) : new Color(0x16, 0x18, 0x1D);
    }

    public static Color primaryButtonHover(boolean dark) {
        return dark ? new Color(0xDC, 0xE2, 0xEC) : new Color(0x2A, 0x2F, 0x3A);
    }

    public static Color primaryButtonFg(boolean dark) {
        return dark ? new Color(0x14, 0x16, 0x1B) : Color.WHITE;
    }

    // Sinyal warna (hanya dipakai pada ikon & border error)
    public static Color success(boolean dark) {
        return dark ? new Color(0x30, 0xD1, 0x58) : new Color(0x16, 0xA3, 0x4A);
    }

    public static Color warning(boolean dark) {
        return dark ? new Color(0xFF, 0xD6, 0x0A) : new Color(0xD9, 0x77, 0x06);
    }

    public static Color danger(boolean dark) {
        return dark ? new Color(0xFF, 0x45, 0x3A) : new Color(0xDC, 0x26, 0x26);
    }

    public static Color favorite(boolean dark) {
        return dark ? new Color(0xFA, 0xCC, 0x15) : new Color(0xCA, 0x8A, 0x04);
    }

    public static Color withAlpha(Color color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(255f * alpha)));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), a);
    }
}
