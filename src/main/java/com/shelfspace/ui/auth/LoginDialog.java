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
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class LoginDialog extends JDialog {

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final ModernButton loginButton;
    private final JLabel errorLabel;
    private boolean authenticated = false;
    private User authenticatedUser;

    public LoginDialog(JFrame parent) {
        super(parent, "ShelfSpace — Sign In", true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Theme.BG_MAIN);
        setSize(440, 480);
        setResizable(false);
        setLocationRelativeTo(parent);

        // Header Panel (Branding)
        JPanel brandPanel = new JPanel();
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBackground(Theme.BG_SIDEBAR);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(28, 28, 24, 28));

        JLabel titleLabel = new JLabel("✦ SHELFSPACE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("A smarter way to manage knowledge.");
        subtitleLabel.setFont(Theme.FONT_BODY);
        subtitleLabel.setForeground(Theme.TEXT_MUTED);

        brandPanel.add(titleLabel);
        brandPanel.add(Box.createVerticalStrut(4));
        brandPanel.add(subtitleLabel);

        // Form Card
        JPanel formCard = new JPanel(new GridLayout(5, 1, 0, 8));
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(24, 32, 28, 32),
                Theme.CARD_BORDER
        ));

        // Username
        JPanel userPanel = new JPanel(new BorderLayout(0, 4));
        userPanel.setOpaque(false);
        JLabel userLbl = new JLabel("Username or Email");
        userLbl.setFont(Theme.FONT_SMALL_BOLD);
        userLbl.setForeground(Theme.TEXT_SECONDARY);
        usernameField = new JTextField();
        usernameField.setPreferredSize(new Dimension(280, 36));
        usernameField.setFont(Theme.FONT_BODY);
        userPanel.add(userLbl, BorderLayout.NORTH);
        userPanel.add(usernameField, BorderLayout.CENTER);

        // Password
        JPanel passPanel = new JPanel(new BorderLayout(0, 4));
        passPanel.setOpaque(false);
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(Theme.FONT_SMALL_BOLD);
        passLbl.setForeground(Theme.TEXT_SECONDARY);
        passwordField = new JPasswordField();
        passwordField.setPreferredSize(new Dimension(280, 36));
        passwordField.setFont(Theme.FONT_BODY);
        passPanel.add(passLbl, BorderLayout.NORTH);
        passPanel.add(passwordField, BorderLayout.CENTER);

        // Error message
        errorLabel = new JLabel(" ");
        errorLabel.setFont(Theme.FONT_SMALL);
        errorLabel.setForeground(Theme.DANGER);

        // Action button
        loginButton = new ModernButton("Sign In to Library", ModernButton.ButtonType.PRIMARY);
        loginButton.setPreferredSize(new Dimension(280, 40));
        loginButton.addActionListener(e -> performLogin());

        // Enter key submission
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        passwordField.addActionListener(e -> performLogin());

        // Demo credentials hint
        JLabel hintLabel = new JLabel("Default logins: admin / admin123  or  librarian / librarian123");
        hintLabel.setFont(Theme.FONT_SMALL);
        hintLabel.setForeground(Theme.TEXT_MUTED);
        hintLabel.setHorizontalAlignment(JLabel.CENTER);

        formCard.add(userPanel);
        formCard.add(passPanel);
        formCard.add(errorLabel);
        formCard.add(loginButton);
        formCard.add(hintLabel);

        add(brandPanel, BorderLayout.NORTH);
        add(formCard, BorderLayout.CENTER);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter both username and password.");
            return;
        }

        loginButton.setEnabled(false);
        loginButton.setText("Verifying...");
        errorLabel.setText(" ");

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return AuthService.getInstance().login(username, password);
            }

            @Override
            protected void done() {
                loginButton.setEnabled(true);
                loginButton.setText("Sign In to Library");
                try {
                    boolean success = get();
                    if (success) {
                        authenticated = true;
                        authenticatedUser = AuthService.getInstance().getCurrentUser();
                        dispose();
                    } else {
                        errorLabel.setText("Invalid credentials or account is inactive.");
                        passwordField.setText("");
                        passwordField.requestFocusInWindow();
                    }
                } catch (Exception ex) {
                    errorLabel.setText("Connection error: " + ex.getMessage());
                }
            }
        };
        worker.execute();
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
}
