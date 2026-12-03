package com.shelfspace.ui.auth;

import com.shelfspace.components.ModernButton;
import com.shelfspace.model.User;
import com.shelfspace.service.AuthService;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

public class BootstrapAdminDialog extends JDialog {

    private final JTextField usernameField;
    private final JTextField fullNameField;
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private boolean initialized = false;

    public BootstrapAdminDialog(JFrame parent) {
        super(parent, "Initial Setup — Administrator Bootstrap", true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(480, 560);
        setResizable(false);
        setLocationRelativeTo(parent);

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(Theme.BG_SIDEBAR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));

        JLabel titleLbl = new JLabel("First-Run System Setup");
        titleLbl.setFont(Theme.FONT_TITLE);
        titleLbl.setForeground(Color.WHITE);

        JLabel descLbl = new JLabel("No administrator detected. Create your initial root administrator account.");
        descLbl.setFont(Theme.FONT_SMALL);
        descLbl.setForeground(Theme.TEXT_MUTED);

        headerPanel.add(titleLbl);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(descLbl);

        JPanel form = new JPanel(new GridLayout(6, 1, 0, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(20, 28, 20, 28),
                Theme.CARD_BORDER
        ));

        usernameField = createField(form, "Username", "admin");
        fullNameField = createField(form, "Full Name", "Library Director");
        emailField = createField(form, "College Email", "admin@college.edu");

        passwordField = new JPasswordField();
        passwordField.setFont(Theme.FONT_BODY);
        JPanel pPanel = new JPanel(new BorderLayout(0, 4));
        pPanel.setOpaque(false);
        JLabel pLbl = new JLabel("Password (min 6 characters)");
        pLbl.setFont(Theme.FONT_SMALL_BOLD);
        pPanel.add(pLbl, BorderLayout.NORTH);
        pPanel.add(passwordField, BorderLayout.CENTER);
        form.add(pPanel);

        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setFont(Theme.FONT_BODY);
        JPanel cpPanel = new JPanel(new BorderLayout(0, 4));
        cpPanel.setOpaque(false);
        JLabel cpLbl = new JLabel("Confirm Password");
        cpLbl.setFont(Theme.FONT_SMALL_BOLD);
        cpPanel.add(cpLbl, BorderLayout.NORTH);
        cpPanel.add(confirmPasswordField, BorderLayout.CENTER);
        form.add(cpPanel);

        ModernButton submitBtn = new ModernButton("Initialize Administrator Account", ModernButton.ButtonType.PRIMARY);
        submitBtn.setPreferredSize(new Dimension(280, 40));
        submitBtn.addActionListener(e -> submit());

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 28, 20, 28));
        footer.add(submitBtn, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    private JTextField createField(JPanel parent, String label, String placeholder) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_SECONDARY);
        JTextField tf = new JTextField(placeholder);
        tf.setPreferredSize(new Dimension(280, 34));
        tf.setFont(Theme.FONT_BODY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        parent.add(p);
        return tf;
    }

    private void submit() {
        String u = usernameField.getText().trim();
        String name = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String pass = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());

        if (pass.isEmpty() || !pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            User admin = AuthService.getInstance().bootstrapAdmin(u, pass, name, email);
            JOptionPane.showMessageDialog(this, "Administrator account created successfully! Please sign in.", "Welcome", JOptionPane.INFORMATION_MESSAGE);
            initialized = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Setup Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isInitialized() {
        return initialized;
    }
}
