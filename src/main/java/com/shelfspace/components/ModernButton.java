package com.shelfspace.components;

import com.shelfspace.ui.Theme;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernButton extends JButton {

    public enum ButtonType {
        PRIMARY, SECONDARY, DANGER, SUCCESS, OUTLINE
    }

    private final ButtonType type;
    private boolean hovered = false;
    private boolean pressed = false;

    public ModernButton(String text, ButtonType type) {
        super(text);
        this.type = type != null ? type : ButtonType.PRIMARY;
        setFont(Theme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 24, 38));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                repaint();
            }
        });
    }

    public ModernButton(String text) {
        this(text, ButtonType.PRIMARY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int arc = 8;

        Color bg;
        Color fg;
        Color border = null;

        switch (type) {
            case PRIMARY -> {
                bg = pressed ? Theme.ACCENT_HOVER.darker() : (hovered ? Theme.ACCENT_HOVER : Theme.ACCENT_PRIMARY);
                fg = Color.WHITE;
            }
            case SECONDARY -> {
                bg = pressed ? Theme.BORDER_DARK : (hovered ? Theme.ROW_ALT : Theme.BG_SURFACE);
                fg = Theme.TEXT_PRIMARY;
                border = Theme.BORDER_DARK;
            }
            case DANGER -> {
                bg = pressed ? Theme.DANGER.darker() : (hovered ? new Color(0xB9, 0x1C, 0x1C) : Theme.DANGER);
                fg = Color.WHITE;
            }
            case SUCCESS -> {
                bg = pressed ? Theme.SUCCESS.darker() : (hovered ? new Color(0x04, 0x78, 0x57) : Theme.SUCCESS);
                fg = Color.WHITE;
            }
            case OUTLINE -> {
                bg = pressed ? Theme.ACCENT_LIGHT : (hovered ? Theme.ACCENT_LIGHT : Color.WHITE);
                fg = Theme.ACCENT_PRIMARY;
                border = Theme.ACCENT_PRIMARY;
            }
            default -> {
                bg = Theme.ACCENT_PRIMARY;
                fg = Color.WHITE;
            }
        }

        if (!isEnabled()) {
            bg = Theme.BORDER;
            fg = Theme.TEXT_MUTED;
            border = null;
        }

        g2.setColor(bg);
        g2.fillRoundRect(0, 0, width, height, arc, arc);

        if (border != null) {
            g2.setColor(border);
            g2.drawRoundRect(0, 0, width - 1, height - 1, arc, arc);
        }

        g2.setFont(getFont());
        g2.setColor(fg);

        java.awt.FontMetrics fm = g2.getFontMetrics();
        int textX = (width - fm.stringWidth(getText())) / 2;
        int textY = (height + fm.getAscent() - fm.getDescent()) / 2;

        g2.drawString(getText(), textX, textY);
        g2.dispose();
    }
}
