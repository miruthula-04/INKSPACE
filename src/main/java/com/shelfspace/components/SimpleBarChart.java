package com.shelfspace.components;

import com.shelfspace.ui.Theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

public class SimpleBarChart extends JPanel {

    private Map<String, Integer> data = new LinkedHashMap<>();
    private String chartTitle = "Activity";
    private Color barColor = Theme.ACCENT_PRIMARY;

    public SimpleBarChart(String title, Color barColor) {
        this.chartTitle = title;
        if (barColor != null) this.barColor = barColor;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(380, 220));
    }

    public SimpleBarChart(String title) {
        this(title, Theme.ACCENT_PRIMARY);
    }

    public void setData(Map<String, Integer> newData) {
        this.data = (newData != null) ? new LinkedHashMap<>(newData) : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Background & border
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, width, height, 10, 10);
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, width - 1, height - 1, 10, 10);

        // Title
        g2.setFont(Theme.FONT_SUBHEADER);
        g2.setColor(Theme.TEXT_PRIMARY);
        g2.drawString(chartTitle, 16, 26);

        if (data.isEmpty()) {
            g2.setFont(Theme.FONT_BODY);
            g2.setColor(Theme.TEXT_MUTED);
            String emptyMsg = "No data recorded for this period.";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(emptyMsg, (width - fm.stringWidth(emptyMsg)) / 2, height / 2);
            g2.dispose();
            return;
        }

        int maxVal = 1;
        for (int v : data.values()) {
            if (v > maxVal) maxVal = v;
        }

        int paddingLeft = 30;
        int paddingRight = 20;
        int paddingTop = 45;
        int paddingBottom = 35;

        int plotW = width - paddingLeft - paddingRight;
        int plotH = height - paddingTop - paddingBottom;

        // Draw light horizontal grid lines
        g2.setColor(Theme.ROW_ALT);
        for (int i = 0; i <= 4; i++) {
            int y = paddingTop + (plotH * i / 4);
            g2.drawLine(paddingLeft, y, width - paddingRight, y);
        }

        int count = data.size();
        int slotW = plotW / Math.max(1, count);
        int barW = Math.max(12, Math.min(36, slotW - 14));

        int index = 0;
        FontMetrics fm = g2.getFontMetrics(Theme.FONT_SMALL);
        FontMetrics fmBold = g2.getFontMetrics(Theme.FONT_SMALL_BOLD);

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            String label = entry.getKey();
            int val = entry.getValue();

            int barH = (int) (((double) val / maxVal) * (plotH - 20));
            int x = paddingLeft + (index * slotW) + ((slotW - barW) / 2);
            int y = paddingTop + plotH - barH;

            // Draw Bar
            g2.setColor(barColor);
            g2.fillRoundRect(x, y, barW, barH, 6, 6);

            // Draw Value
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(Theme.TEXT_PRIMARY);
            String valStr = String.valueOf(val);
            int valX = x + (barW - fmBold.stringWidth(valStr)) / 2;
            g2.drawString(valStr, valX, Math.max(paddingTop + 12, y - 4));

            // Draw Label
            g2.setFont(Theme.FONT_SMALL);
            g2.setColor(Theme.TEXT_SECONDARY);
            String shortLabel = label.length() > 9 ? label.substring(0, 8) + "…" : label;
            int lblX = x + (barW - fm.stringWidth(shortLabel)) / 2;
            g2.drawString(shortLabel, lblX, height - 12);

            index++;
        }

        g2.dispose();
    }
}
