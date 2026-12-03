package com.shelfspace.ui;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Font;

public final class Theme {

    // Palette: Clean, Modern Editorial
    public static final Color BG_MAIN = new Color(0xF8, 0xFA, 0xFC); // Slate 50
    public static final Color BG_SURFACE = Color.WHITE;
    public static final Color BG_SIDEBAR = new Color(0x0F, 0x17, 0x2A); // Slate 900
    public static final Color BG_SIDEBAR_ACTIVE = new Color(0x1E, 0x29, 0x3B); // Slate 800
    public static final Color BG_SIDEBAR_HOVER = new Color(0x19, 0x24, 0x38);

    public static final Color ACCENT_PRIMARY = new Color(0x25, 0x63, 0xEB); // Royal Blue 600
    public static final Color ACCENT_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color ACCENT_LIGHT = new Color(0xEE, 0xF2, 0xFF);

    public static final Color TEXT_PRIMARY = new Color(0x0F, 0x17, 0x2A); // Slate 900
    public static final Color TEXT_SECONDARY = new Color(0x47, 0x55, 0x69); // Slate 600
    public static final Color TEXT_MUTED = new Color(0x94, 0xA3, 0xB8); // Slate 400
    public static final Color TEXT_SIDEBAR = new Color(0x94, 0xA3, 0xB8);
    public static final Color TEXT_SIDEBAR_ACTIVE = Color.WHITE;

    public static final Color SUCCESS = new Color(0x05, 0x96, 0x69); // Emerald 600
    public static final Color SUCCESS_BG = new Color(0xEC, 0xFD, 0xF5);
    public static final Color WARNING = new Color(0xD9, 0x77, 0x06); // Amber 600
    public static final Color WARNING_BG = new Color(0xFF, 0xFB, 0xEB);
    public static final Color DANGER = new Color(0xDC, 0x26, 0x26); // Rose 600
    public static final Color DANGER_BG = new Color(0xFE, 0xF2, 0xF2);

    public static final Color BORDER = new Color(0xE2, 0xE8, 0xF0); // Slate 200
    public static final Color BORDER_DARK = new Color(0xCB, 0xD5, 0xE1); // Slate 300
    public static final Color ROW_ALT = new Color(0xF8, 0xFA, 0xFC);
    public static final Color SELECTION = new Color(0xEE, 0xF2, 0xFF);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_STAT_VALUE = new Font("Segoe UI", Font.BOLD, 26);

    // Borders
    public static final Border CARD_BORDER = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 18, 16, 18)
    );

    public static final Border PANEL_PADDING = BorderFactory.createEmptyBorder(24, 28, 24, 28);

    private Theme() {}

    public static void initializeLookAndFeel() {
        try {
            FlatLightLaf.setup();

            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.innerFocusWidth", 0);
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", BORDER);
            UIManager.put("Table.rowHeight", 38);
            UIManager.put("Table.selectionBackground", SELECTION);
            UIManager.put("Table.selectionForeground", TEXT_PRIMARY);
            UIManager.put("TableHeader.bottomSeparatorColor", BORDER);
            UIManager.put("TableHeader.height", 36);
        } catch (Exception ignored) {}
    }
}
