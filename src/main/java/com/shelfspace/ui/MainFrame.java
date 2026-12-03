package com.shelfspace.ui;

import com.shelfspace.components.HeaderPanel;
import com.shelfspace.components.Sidebar;
import com.shelfspace.model.User;
import com.shelfspace.service.AuthService;
import com.shelfspace.ui.auth.LoginDialog;
import com.shelfspace.ui.books.BooksPanel;
import com.shelfspace.ui.dashboard.DashboardPanel;
import com.shelfspace.ui.history.HistoryPanel;
import com.shelfspace.ui.loans.IssueReturnPanel;
import com.shelfspace.ui.members.MembersPanel;
import com.shelfspace.ui.reports.ReportsPanel;
import com.shelfspace.ui.settings.SettingsPanel;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;

public class MainFrame extends JFrame {

    private final User currentUser;
    private final Sidebar sidebar;
    private final HeaderPanel headerPanel;
    private final JPanel contentArea;
    private final CardLayout cardLayout;

    // View Panels
    private DashboardPanel dashboardPanel;
    private BooksPanel booksPanel;
    private MembersPanel membersPanel;
    private IssueReturnPanel issueReturnPanel;
    private HistoryPanel historyPanel;
    private ReportsPanel reportsPanel;
    private SettingsPanel settingsPanel;

    public MainFrame(User currentUser) {
        super("ShelfSpace — College Library Management System");
        this.currentUser = currentUser;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1024, 680));
        setLocationRelativeTo(null);

        // Sidebar
        sidebar = new Sidebar(currentUser, this::navigateTo);

        // Header
        headerPanel = new HeaderPanel(currentUser, this::confirmLogout);

        // Main Content Area with CardLayout
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(Theme.BG_MAIN);

        initPages();

        // Layout Assembly
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.add(headerPanel, BorderLayout.NORTH);
        rightContainer.add(contentArea, BorderLayout.CENTER);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(sidebar, BorderLayout.WEST);
        getContentPane().add(rightContainer, BorderLayout.CENTER);

        navigateTo(Sidebar.PAGE_OVERVIEW);
    }

    private void initPages() {
        dashboardPanel = new DashboardPanel(this::navigateTo);
        booksPanel = new BooksPanel(currentUser.getId());
        membersPanel = new MembersPanel(currentUser.getId());
        issueReturnPanel = new IssueReturnPanel(currentUser.getId());
        historyPanel = new HistoryPanel();
        reportsPanel = new ReportsPanel();
        settingsPanel = new SettingsPanel(currentUser.getId());

        contentArea.add(dashboardPanel, Sidebar.PAGE_OVERVIEW);
        contentArea.add(booksPanel, Sidebar.PAGE_BOOKS);
        contentArea.add(membersPanel, Sidebar.PAGE_MEMBERS);
        contentArea.add(issueReturnPanel, Sidebar.PAGE_ISSUE_RETURN);
        contentArea.add(historyPanel, Sidebar.PAGE_HISTORY);
        contentArea.add(reportsPanel, Sidebar.PAGE_REPORTS);
        contentArea.add(settingsPanel, Sidebar.PAGE_SETTINGS);
    }

    public void navigateTo(String page) {
        cardLayout.show(contentArea, page);
        sidebar.selectPage(page);

        switch (page) {
            case Sidebar.PAGE_OVERVIEW -> {
                headerPanel.setHeader("Library Overview", "Real-time key performance indicators, active loans, and urgent alerts");
                dashboardPanel.loadData();
            }
            case Sidebar.PAGE_BOOKS -> {
                headerPanel.setHeader("Catalog & Books", "Search, filter, edit, and organize physical titles and shelf locations");
                booksPanel.loadBooks();
            }
            case Sidebar.PAGE_MEMBERS -> {
                headerPanel.setHeader("Member Management", "Register students and faculty, manage accounts, and view borrowing histories");
                membersPanel.loadMembers();
            }
            case Sidebar.PAGE_ISSUE_RETURN -> {
                headerPanel.setHeader("Circulation Desk", "Issue available titles to active members and settle book returns with automated fines");
                issueReturnPanel.loadActiveLoansForReturn();
            }
            case Sidebar.PAGE_HISTORY -> {
                headerPanel.setHeader("Borrowing History", "Comprehensive audit log of all historical and active loan transactions");
                historyPanel.loadLoans();
            }
            case Sidebar.PAGE_REPORTS -> {
                headerPanel.setHeader("Library Analytics & Reports", "Exportable circulation analytics, overdue reports, and inventory summaries");
                reportsPanel.generateReport();
            }
            case Sidebar.PAGE_SETTINGS -> {
                headerPanel.setHeader("System Configuration", "Configure loan durations, daily fine assessments, and contact information");
                settingsPanel.loadSettings();
            }
        }
    }

    private void confirmLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to log out of ShelfSpace?",
                "Sign Out",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            AuthService.getInstance().logout();
            dispose();

            // Re-open login dialog
            LoginDialog loginDialog = new LoginDialog(null);
            loginDialog.setVisible(true);
            if (loginDialog.isAuthenticated()) {
                MainFrame frame = new MainFrame(loginDialog.getAuthenticatedUser());
                frame.setVisible(true);
            }
        }
    }
}
