package com.shelfspace;

import com.shelfspace.config.AppConfig;
import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.User;
import com.shelfspace.service.AuthService;
import com.shelfspace.ui.MainFrame;
import com.shelfspace.ui.Theme;
import com.shelfspace.ui.auth.BootstrapAdminDialog;
import com.shelfspace.ui.auth.LoginDialog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.SwingUtilities;

public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        logger.info("Initializing ShelfSpace — Premium Desktop Library Management System...");

        // 1. Initialize Modern FlatLaf Look and Feel
        Theme.initializeLookAndFeel();

        // 2. Initialize Database & Run Migrations
        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            logger.info("Persistence Engine initialized: {}", dbManager.getActiveEngineName());
        } catch (Exception ex) {
            logger.error("Database initialization failed: {}", ex.getMessage(), ex);
        }

        // 3. Launch UI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                AuthService authService = AuthService.getInstance();

                // Check for first-run bootstrap requirement
                if (!authService.hasAnyAdmin()) {
                    logger.info("First run detected: Launching Administrator Bootstrap Setup...");
                    BootstrapAdminDialog bootstrap = new BootstrapAdminDialog(null);
                    bootstrap.setVisible(true);
                    if (!bootstrap.isInitialized()) {
                        System.exit(0);
                    }
                }

                // Show Login Screen
                LoginDialog loginDialog = new LoginDialog(null);
                loginDialog.setVisible(true);

                if (loginDialog.isAuthenticated()) {
                    User user = loginDialog.getAuthenticatedUser();
                    logger.info("Starting session for user: {} (Role: {})", user.getUsername(), user.getRole());
                    MainFrame mainFrame = new MainFrame(user);
                    mainFrame.setVisible(true);
                } else {
                    logger.info("Authentication canceled or aborted. Exiting application.");
                    System.exit(0);
                }
            } catch (Exception e) {
                logger.error("Uncaught exception in main application loop: {}", e.getMessage(), e);
            }
        });
    }
}
