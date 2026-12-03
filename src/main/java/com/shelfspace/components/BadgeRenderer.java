package com.shelfspace.components;

import com.shelfspace.ui.Theme;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class BadgeRenderer extends DefaultTableCellRenderer {

    private Color badgeBg = Theme.BG_SURFACE;
    private Color badgeFg = Theme.TEXT_PRIMARY;
    private Color badgeBorder = Theme.BORDER;

    public BadgeRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(Theme.FONT_SMALL_BOLD);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String text = (value != null) ? value.toString().trim() : "";
        label.setText(text);

        // Derive palette based on text
        switch (text.toUpperCase()) {
            case "AVAILABLE", "ACTIVE", "RETURNED", "PAID" -> {
                badgeBg = Theme.SUCCESS_BG;
                badgeFg = Theme.SUCCESS;
                badgeBorder = new Color(0xA7, 0xF3, 0xD0);
            }
            case "OVERDUE", "SUSPENDED", "OUT OF STOCK" -> {
                badgeBg = Theme.DANGER_BG;
                badgeFg = Theme.DANGER;
                badgeBorder = new Color(0xFE, 0xCD, 0xCD);
            }
            case "ISSUED", "PARTIALLY BORROWED", "INACTIVE" -> {
                badgeBg = Theme.WARNING_BG;
                badgeFg = Theme.WARNING;
                badgeBorder = new Color(0xFD, 0xE6, 0x8A);
            }
            case "ADMIN", "ADMINISTRATOR" -> {
                badgeBg = Theme.ACCENT_LIGHT;
                badgeFg = Theme.ACCENT_PRIMARY;
                badgeBorder = new Color(0xBF, 0xDB, 0xFE);
            }
            case "LIBRARIAN" -> {
                badgeBg = new Color(0xF1, 0xF5, 0xF9);
                badgeFg = Theme.TEXT_SECONDARY;
                badgeBorder = Theme.BORDER;
            }
            default -> {
                badgeBg = Theme.ROW_ALT;
                badgeFg = Theme.TEXT_SECONDARY;
                badgeBorder = Theme.BORDER;
            }
        }

        label.setOpaque(false);
        label.setPreferredSize(new Dimension(100, 24));
        return label;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int h = getHeight() - 10;
        int y = 5;
        int w = Math.min(getWidth() - 16, 120);
        int x = (getWidth() - w) / 2;
        int arc = 12;

        g2.setColor(badgeBg);
        g2.fillRoundRect(x, y, w, h, arc, arc);

        g2.setColor(badgeBorder);
        g2.drawRoundRect(x, y, w, h, arc, arc);

        g2.setFont(Theme.FONT_SMALL_BOLD);
        g2.setColor(badgeFg);

        java.awt.FontMetrics fm = g2.getFontMetrics();
        int strW = fm.stringWidth(getText());
        int textX = (getWidth() - strW) / 2;
        int textY = y + ((h + fm.getAscent() - fm.getDescent()) / 2);

        g2.drawString(getText(), textX, textY);
        g2.dispose();
    }
}
