package com.shelfspace.components;

import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.util.function.Consumer;

public class SearchBox extends JPanel {

    private final JTextField textField;
    private final JButton clearButton;
    private Consumer<String> onSearchCallback;

    public SearchBox(String placeholder) {
        setLayout(new BorderLayout(8, 0));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 10)
        ));
        setPreferredSize(new Dimension(280, 38));

        textField = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !(placeholder == null || placeholder.isEmpty())) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.TEXT_MUTED);
                    g2.setFont(Theme.FONT_BODY);
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(placeholder, 4, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            }
        };
        textField.setFont(Theme.FONT_BODY);
        textField.setBorder(BorderFactory.createEmptyBorder());
        textField.setOpaque(false);
        textField.setForeground(Theme.TEXT_PRIMARY);

        clearButton = new JButton("×");
        clearButton.setFont(Theme.FONT_SUBHEADER);
        clearButton.setForeground(Theme.TEXT_MUTED);
        clearButton.setBorderPainted(false);
        clearButton.setContentAreaFilled(false);
        clearButton.setFocusPainted(false);
        clearButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearButton.setVisible(false);
        clearButton.addActionListener(e -> {
            textField.setText("");
            if (onSearchCallback != null) onSearchCallback.accept("");
        });

        textField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { update(); }
            @Override
            public void removeUpdate(DocumentEvent e) { update(); }
            @Override
            public void changedUpdate(DocumentEvent e) { update(); }

            private void update() {
                boolean hasText = !textField.getText().trim().isEmpty();
                clearButton.setVisible(hasText);
                if (onSearchCallback != null) {
                    onSearchCallback.accept(textField.getText().trim());
                }
            }
        });

        add(textField, BorderLayout.CENTER);
        add(clearButton, BorderLayout.EAST);
    }

    public SearchBox() {
        this("Search...");
    }

    public String getText() {
        return textField.getText().trim();
    }

    public void setText(String text) {
        textField.setText(text);
    }

    public void setOnSearch(Consumer<String> callback) {
        this.onSearchCallback = callback;
    }

    public void addActionListener(ActionListener listener) {
        textField.addActionListener(listener);
    }
}
