package com.shelfspace.components;

import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.User;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class HeaderPanel extends JPanel {

    private final JLabel titleLabel;
    private final JLabel subtitleLabel;
    private final Runnable onLogout;

    public HeaderPanel(User currentUser, Runnable onLogout) {
        this.onLogout = onLogout;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 28, 16, 28)
        ));
        setPreferredSize(new Dimension(800, 68));

        // Left: Title & Subtitle
        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        titleLabel = new JLabel("Overview");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.TEXT_PRIMARY);

        subtitleLabel = new JLabel("Real-time library metrics, circulation, and alerts");
        subtitleLabel.setFont(Theme.FONT_SMALL);
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(2));
        titlePanel.add(subtitleLabel);

        // Right: Database status pill & User action
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.X_AXIS));
        rightPanel.setOpaque(false);

        String engineName = DatabaseManager.getInstance().getActiveEngineName();
        boolean isH2 = DatabaseManager.getInstance().isFallbackH2Active();
        DbStatusPill dbPill = new DbStatusPill(engineName, isH2);

        ModernButton logoutBtn = new ModernButton("Log Out", ModernButton.ButtonType.SECONDARY);
        logoutBtn.setPreferredSize(new Dimension(86, 32));
        logoutBtn.setFont(Theme.FONT_SMALL_BOLD);
        logoutBtn.addActionListener(e -> {
            if (this.onLogout != null) this.onLogout.run();
        });

        rightPanel.add(dbPill);
        rightPanel.add(Box.createHorizontalStrut(14));
        rightPanel.add(logoutBtn);

        add(titlePanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.EAST);
    }

    public void setHeader(String title, String subtitle) {
        titleLabel.setText(title);
        subtitleLabel.setText(subtitle);
    }

    private static class DbStatusPill extends JPanel {
        private final String text;
        private final boolean isFallback;

        DbStatusPill(String text, boolean isFallback) {
            this.text = text;
            this.isFallback = isFallback;
            setOpaque(false);
            setPreferredSize(new Dimension(170, 28));
            setToolTipText("Active persistence storage engine");
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(isFallback ? Theme.WARNING_BG : Theme.SUCCESS_BG);
            g2.fillRoundRect(0, 0, w, h, 14, 14);

            g2.setColor(isFallback ? new Color(0xFD, 0xE6, 0x8A) : new Color(0xA7, 0xF3, 0xD0));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

            // Status light dot
            g2.setColor(isFallback ? Theme.WARNING : Theme.SUCCESS);
            g2.fillOval(10, (h - 8) / 2, 8, 8);

            // Text
            g2.setFont(Theme.FONT_SMALL_BOLD);
            g2.setColor(isFallback ? Theme.WARNING : Theme.SUCCESS);
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int strY = (h + fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, 24, strY);

            g2.dispose();
        }
    }
}
