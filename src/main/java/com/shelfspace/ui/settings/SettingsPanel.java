package com.shelfspace.ui.settings;

import com.shelfspace.components.ModernButton;
import com.shelfspace.config.AppConfig;
import com.shelfspace.config.DatabaseManager;
import com.shelfspace.model.AppSettings;
import com.shelfspace.service.SettingsService;
import com.shelfspace.ui.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;

public class SettingsPanel extends JPanel {

    private final SettingsService settingsService;
    private final Integer currentUserId;

    private JTextField libraryNameField;
    private JSpinner loanDurationSpinner;
    private JSpinner maxLoansSpinner;
    private JTextField finePerDayField;
    private JSpinner gracePeriodSpinner;
    private JTextField contactEmailField;
    private JTextField contactPhoneField;

    private JLabel dbStatusLabel;

    public SettingsPanel(Integer currentUserId) {
        this.settingsService = new SettingsService();
        this.currentUserId = currentUserId;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_MAIN);
        setBorder(Theme.PANEL_PADDING);

        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        mainContainer.setOpaque(false);

        // Section 1: Business Lending Rules
        JPanel rulesCard = new JPanel(new GridLayout(5, 1, 0, 10));
        rulesCard.setBackground(Color.WHITE);
        rulesCard.setBorder(BorderFactory.createCompoundBorder(
                Theme.CARD_BORDER,
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel rulesTitle = new JLabel("Library Circulation & Lending Rules");
        rulesTitle.setFont(Theme.FONT_HEADER);
        rulesTitle.setForeground(Theme.TEXT_PRIMARY);

        libraryNameField = new JTextField();
        libraryNameField.setFont(Theme.FONT_BODY);
        JPanel namePanel = createFieldPanel("Library / Institution Name", libraryNameField);

        JPanel numRow = new JPanel(new GridLayout(1, 3, 14, 0));
        numRow.setOpaque(false);

        loanDurationSpinner = new JSpinner(new SpinnerNumberModel(14, 1, 365, 1));
        loanDurationSpinner.setFont(Theme.FONT_BODY);
        numRow.add(createSpinnerPanel("Default Loan Duration (Days)", loanDurationSpinner));

        maxLoansSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
        maxLoansSpinner.setFont(Theme.FONT_BODY);
        numRow.add(createSpinnerPanel("Max Simultaneous Loans Per Patron", maxLoansSpinner));

        finePerDayField = new JTextField("1.50");
        finePerDayField.setFont(Theme.FONT_BODY);
        numRow.add(createFieldPanel("Daily Overdue Fine ($)", finePerDayField));

        gracePeriodSpinner = new JSpinner(new SpinnerNumberModel(2, 0, 30, 1));
        gracePeriodSpinner.setFont(Theme.FONT_BODY);
        JPanel gracePanel = createSpinnerPanel("Overdue Grace Period (Days)", gracePeriodSpinner);

        rulesCard.add(rulesTitle);
        rulesCard.add(namePanel);
        rulesCard.add(numRow);
        rulesCard.add(gracePanel);

        // Section 2: Contact Information
        JPanel contactCard = new JPanel(new GridLayout(3, 1, 0, 10));
        contactCard.setBackground(Color.WHITE);
        contactCard.setBorder(BorderFactory.createCompoundBorder(
                Theme.CARD_BORDER,
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel contactTitle = new JLabel("Library Contact Information");
        contactTitle.setFont(Theme.FONT_HEADER);
        contactTitle.setForeground(Theme.TEXT_PRIMARY);

        JPanel contactRow = new JPanel(new GridLayout(1, 2, 14, 0));
        contactRow.setOpaque(false);

        contactEmailField = new JTextField();
        contactEmailField.setFont(Theme.FONT_BODY);
        contactRow.add(createFieldPanel("Inquiries Email Address", contactEmailField));

        contactPhoneField = new JTextField();
        contactPhoneField.setFont(Theme.FONT_BODY);
        contactRow.add(createFieldPanel("Front-Desk Telephone", contactPhoneField));

        contactCard.add(contactTitle);
        contactCard.add(contactRow);

        // Section 3: Storage Engine & Database Info
        JPanel dbCard = new JPanel(new BorderLayout(0, 10));
        dbCard.setBackground(Color.WHITE);
        dbCard.setBorder(BorderFactory.createCompoundBorder(
                Theme.CARD_BORDER,
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel dbTitle = new JLabel("Database Persistence Engine");
        dbTitle.setFont(Theme.FONT_HEADER);
        dbTitle.setForeground(Theme.TEXT_PRIMARY);

        AppConfig cfg = AppConfig.getInstance();
        String engine = DatabaseManager.getInstance().getActiveEngineName();
        dbStatusLabel = new JLabel(String.format(
                "<html><b>Current Connected Engine:</b> %s<br/>" +
                "<b>Configured Host:</b> %s:%d | <b>Database Name:</b> %s | <b>User:</b> %s<br/>" +
                "<small style='color:#64748B;'>Connection parameters are securely loaded from <code>shelfspace.properties</code> or environment variables.</small></html>",
                engine, cfg.getDbHost(), cfg.getDbPort(), cfg.getDbName(), cfg.getDbUser()
        ));
        dbStatusLabel.setFont(Theme.FONT_BODY);

        dbCard.add(dbTitle, BorderLayout.NORTH);
        dbCard.add(dbStatusLabel, BorderLayout.CENTER);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);

        ModernButton reloadBtn = new ModernButton("Reload Defaults", ModernButton.ButtonType.SECONDARY);
        reloadBtn.setPreferredSize(new Dimension(140, 38));
        reloadBtn.addActionListener(e -> loadSettings());

        ModernButton saveBtn = new ModernButton("Save Configuration", ModernButton.ButtonType.PRIMARY);
        saveBtn.setPreferredSize(new Dimension(160, 38));
        saveBtn.addActionListener(e -> saveSettings());

        actions.add(reloadBtn);
        actions.add(saveBtn);

        mainContainer.add(rulesCard);
        mainContainer.add(Box.createVerticalStrut(16));
        mainContainer.add(contactCard);
        mainContainer.add(Box.createVerticalStrut(16));
        mainContainer.add(dbCard);
        mainContainer.add(Box.createVerticalStrut(20));
        mainContainer.add(actions);

        JScrollPane scroll = new JScrollPane(mainContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);

        add(scroll, BorderLayout.CENTER);

        loadSettings();
    }

    private JPanel createFieldPanel(String label, JTextField tf) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        p.add(l, BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        return p;
    }

    private JPanel createSpinnerPanel(String label, JSpinner spinner) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(Theme.FONT_SMALL_BOLD);
        l.setForeground(Theme.TEXT_SECONDARY);
        p.add(l, BorderLayout.NORTH);
        p.add(spinner, BorderLayout.CENTER);
        return p;
    }

    public void loadSettings() {
        AppSettings s = settingsService.getSettings();
        libraryNameField.setText(s.getLibraryName());
        loanDurationSpinner.setValue(s.getLoanDurationDays());
        maxLoansSpinner.setValue(s.getMaxLoansPerMember());
        finePerDayField.setText(s.getFinePerDay().toString());
        gracePeriodSpinner.setValue(s.getGracePeriodDays());
        contactEmailField.setText(s.getContactEmail());
        contactPhoneField.setText(s.getContactPhone());
    }

    private void saveSettings() {
        try {
            AppSettings s = new AppSettings();
            s.set(AppSettings.KEY_LIBRARY_NAME, libraryNameField.getText().trim());
            s.set(AppSettings.KEY_LOAN_DURATION_DAYS, String.valueOf(loanDurationSpinner.getValue()));
            s.set(AppSettings.KEY_MAX_LOANS_PER_MEMBER, String.valueOf(maxLoansSpinner.getValue()));

            BigDecimal fine = new BigDecimal(finePerDayField.getText().trim());
            s.set(AppSettings.KEY_FINE_PER_DAY, fine.setScale(2, java.math.RoundingMode.HALF_UP).toString());
            s.set(AppSettings.KEY_GRACE_PERIOD_DAYS, String.valueOf(gracePeriodSpinner.getValue()));
            s.set(AppSettings.KEY_CONTACT_EMAIL, contactEmailField.getText().trim());
            s.set(AppSettings.KEY_CONTACT_PHONE, contactPhoneField.getText().trim());

            settingsService.saveSettings(s, currentUserId);
            JOptionPane.showMessageDialog(this, "Library configuration successfully saved.", "Settings Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save settings: " + ex.getMessage(), "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
